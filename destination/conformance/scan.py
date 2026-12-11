#!/usr/bin/env python3
"""Conformance checks that read files of the project. Run by conformance/check.sh in the python image of compose.yaml
(service `scan`), from the project root. Standard library only.

  scan.py --compose <compose-config.json> --host-root <project path on the host> [--maven] [--its] <rule-id> ...
  scan.py --print-lock          prints the normalised resolved dependencies (for lock/maven-dependencies.txt)

--maven says that the Maven build ran (resolved dependency lists and jars must exist); --its says that the
integration tests ran (failsafe reports must exist). For each rule asked it prints `PASS <id>` or
`FAIL <id>: <reason>` (one line per reason); exit 1 if any rule fails. A rule this script does not check prints
nothing: other parts of check.sh check it.
"""
import argparse
import glob
import io
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

NS = {'m': 'http://maven.apache.org/POM/4.0.0'}
PINNED = re.compile(r'^[a-z0-9]+(?:[._/-][a-z0-9]+)*:[A-Za-z0-9_][A-Za-z0-9._-]*@sha256:[0-9a-f]{64}$')
SKIP_DIRS = {'node_modules', 'target', '.git', 'dist', '.angular', 'fixtures', '.out'}

fails = {}


def fail(rule, reason):
    fails.setdefault(rule, []).append(reason)


# ------------------------------------------------------------------------------------------------ project files

def walk(top='.', pred=lambda p: True):
    for d, dirs, files in os.walk(top):
        dirs[:] = sorted(x for x in dirs if x not in SKIP_DIRS)
        for f in sorted(files):
            p = os.path.normpath(os.path.join(d, f))
            if pred(p):
                yield p


def modules():
    return re.findall(r'<module>\s*([^<\s]+)\s*</module>', open('pom.xml').read())


def lock_images():
    return {l.strip() for l in open('lock/images.txt') if l.strip() and not l.startswith('#')}


def resolved(require):
    """{module: [(group, artifact, type, classifier, version, scope)]} from target/resolved-dependencies.txt."""
    out = {}
    for m in modules():
        p = os.path.join(m, 'target', 'resolved-dependencies.txt')
        if not os.path.exists(p):
            if require:
                out[m] = None
            continue
        rows = []
        for line in open(p):
            tok = line.strip().split(' ')[0]
            parts = tok.split(':')
            if len(parts) == 5:
                g, a, t, v, s = parts; c = ''
            elif len(parts) == 6:
                g, a, t, c, v, s = parts
            else:
                continue
            if s in ('compile', 'provided', 'runtime', 'test', 'system'):
                rows.append((g, a, t, c, v, s))
        out[m] = rows
    return out


def lock_lines(res):
    """One line per module and resolved artifact (our own modules excluded): a dependency added to a module is a
    change of the lock even if another module already resolves the same artifact."""
    return {f"{m} {':'.join(x for x in (g, a, t, c, v, s) if x)}" for m, (g, a, t, c, v, s) in all_deps(res) if g != 'org.carddemo'}


def all_deps(res):
    return [(m, d) for m, rows in res.items() if rows for d in rows]


def flat_yaml(text):
    """Dotted keys of a simple Spring YAML file (mappings and scalars only), one list per document."""
    out, stack = [], []
    for raw in text.splitlines():
        if raw.strip() == '---':
            stack = []
            continue
        line = raw.split(' #')[0].rstrip()
        if not line.strip() or line.lstrip().startswith('#') or line.lstrip().startswith('- '):
            continue
        ind = len(line) - len(line.lstrip())
        key, _, val = line.strip().partition(':')
        while stack and stack[-1][0] >= ind:
            stack.pop()
        stack.append((ind, key.strip()))
        if val.strip():
            out.append(('.'.join(k for _, k in stack), val.strip().strip('"\'')))
    return out


def config_entries():
    """(file, key, value) for every Spring configuration file under src/ of every module."""
    out = []
    for p in walk('.', lambda p: '/src/' in '/' + p and re.search(r'/application[^/]*\.(ya?ml|properties)$', '/' + p)):
        text = open(p, encoding='utf-8', errors='replace').read()
        if p.endswith('.properties'):
            for line in text.splitlines():
                if '=' in line and not line.lstrip().startswith('#'):
                    k, _, v = line.partition('=')
                    out.append((p, k.strip(), v.strip()))
        else:
            out += [(p, k, v) for k, v in flat_yaml(text)]
    return out


def sources(pred=lambda p: True):
    return [p for p in walk('.', lambda p: '/src/' in '/' + p and p.endswith(('.java', '.yaml', '.yml', '.properties', '.xml', '.sql')) and pred(p))]


# ------------------------------------------------------------------------------------------------ images

def dockerfile_refs(path, args):
    """Image references of a Dockerfile: FROM and COPY --from, after ARG substitution; stage names skipped."""
    refs, stages, glob_args = [], set(), dict()
    try:
        lines = open(path).read().replace('\\\n', ' ').splitlines()
    except OSError as e:
        return [('<unreadable>', f'{path}: {e}')]
    seen_from = False
    for line in lines:
        s = line.strip()
        m = re.match(r'(?i)ARG\s+([A-Za-z_][A-Za-z0-9_]*)(?:=(\S*))?', s)
        if m and not seen_from:
            glob_args[m.group(1)] = args.get(m.group(1), (m.group(2) or '').strip('"\''))
            continue

        def sub(x):
            return re.sub(r'\$\{([A-Za-z_][A-Za-z0-9_]*)(?::-([^}]*))?\}|\$([A-Za-z_][A-Za-z0-9_]*)',
                          lambda g: glob_args.get(g.group(1) or g.group(3)) or (g.group(2) or ''), x)
        m = re.match(r'(?i)FROM\s+(?:--platform=\S+\s+)?(\S+)(?:\s+AS\s+(\S+))?', s)
        if m:
            seen_from = True
            ref = sub(m.group(1))
            if ref.lower() not in stages and ref != 'scratch':
                refs.append((ref, f'{path}: FROM {m.group(1)}'))
            if m.group(2):
                stages.add(m.group(2).lower())
            continue
        for f in re.findall(r'--from=(\S+)', s) if s.upper().startswith(('COPY', 'ADD')) else []:
            ref = sub(f)
            if ref.lower() not in stages and not ref.isdigit():
                refs.append((ref, f'{path}: {s.split()[0]} --from={f}'))
    return refs


def image_refs(compose, host_root):
    """Every image reference the project uses: (reference, where)."""
    refs, built = [], set()
    for name, svc in sorted((compose.get('services') or {}).items()):
        b = svc.get('build')
        if b:
            ctx = os.path.relpath(b.get('context', '.'), host_root) if os.path.isabs(b.get('context', '.')) else b.get('context', '.')
            df = os.path.normpath(os.path.join(ctx, b.get('dockerfile', 'Dockerfile')))
            built.add(df)
            refs += [(r, f'service {name}: {w}') for r, w in dockerfile_refs(df, {k: str(v) for k, v in (b.get('args') or {}).items()})]
            img = svc.get('image', '')
            if not re.fullmatch(r'carddemo-[a-z0-9-]+:local', img):
                refs.append((img or '<none>', f'service {name}: a built image must be named carddemo-<name>:local, got "{img}"'))
        elif svc.get('image'):
            refs.append((svc['image'], f'service {name}: image'))
        else:
            refs.append(('<none>', f'service {name}: neither image nor build'))
        for k, v in (svc.get('environment') or {}).items():
            if k.endswith('_IMAGE'):
                refs.append((str(v), f'service {name}: environment {k}'))
    for df in walk('.', lambda p: os.path.basename(p).startswith('Dockerfile')):
        if df not in built:
            refs += dockerfile_refs(df, {})
    for p in sources(lambda p: p.endswith('.java')):
        for lit in re.findall(r'(?:DockerImageName\.parse|new\s+\w*Container(?:<[^>]*>)?)\s*\(\s*"([^"]+)"', open(p).read()):
            refs.append((lit, f'{p}: image literal'))
    return refs


# ------------------------------------------------------------------------------------------------ jars

def packaged_classes():
    """(where, entry name) of every class in the application jars (nested libraries included) and in our classes."""
    for jar in sorted(glob.glob('*/target/*-exec.jar')):
        with zipfile.ZipFile(jar) as z:
            for n in z.namelist():
                if n.endswith('.class'):
                    yield jar, n.replace('BOOT-INF/classes/', '')
                elif n.startswith('BOOT-INF/lib/') and n.endswith('.jar'):
                    try:
                        with zipfile.ZipFile(io.BytesIO(z.read(n))) as inner:
                            for c in inner.namelist():
                                if c.endswith('.class'):
                                    yield f'{jar}!{n}', c
                    except zipfile.BadZipFile:
                        yield f'{jar}!{n}', '<not a zip>'
    for p in walk('.', lambda p: '/target/classes/' in '/' + p and p.endswith('.class')):
        yield p, p.split('target/classes/', 1)[1]


def jar_scan(prefixes, maven):
    """{rule: [hits]} for class-name prefixes in the packaged classes."""
    hits = {}
    if not maven:
        return hits
    if not glob.glob('*/target/*-exec.jar'):
        return {r: ['no application jar found: the build did not package'] for r in prefixes}
    for where, name in packaged_classes():
        for rule, pre in prefixes.items():
            if any(name.startswith(p) for p in pre):
                hits.setdefault(rule, []).append(f'{where}: {name}')
    return hits


# ------------------------------------------------------------------------------------------------ rules

def check_versions(res, rule, group, version, scope=None, present_in=(), artifact=None):
    for m, rows in res.items():
        if rows is None:
            fail(rule, f'module {m} has no resolved dependency list: the build did not reach it')
    for m, (g, a, t, c, v, s) in all_deps(res):
        if (g == group or (group.endswith('*') and g.startswith(group[:-1]))) and (artifact is None or a == artifact):
            if v != version:
                fail(rule, f'{m}: {g}:{a} resolved at {v}, expected {version}')
            if scope and s != scope:
                fail(rule, f'{m}: {g}:{a} in scope {s}, expected {scope} only')
    for m in present_in:
        rows = res.get(m) or []
        if not any(g == group and (artifact is None or a == artifact) for g, a, *_ in rows):
            fail(rule, f'module {m}: no {group}:{artifact or "*"} in its resolved dependencies')


def its_reports():
    suites = []
    for p in sorted(glob.glob('*/target/failsafe-reports/TEST-*.xml')):
        r = ET.parse(p).getroot()
        cases = [(c.get('classname'), c.get('name'), c.find('failure') is None and c.find('error') is None and c.find('skipped') is None)
                 for c in r.iter('testcase')]
        suites.append((p, r.get('name'), int(r.get('tests', 0)), int(r.get('skipped', 0)), int(r.get('failures', 0)) + int(r.get('errors', 0)), cases))
    return suites


def it_passed(suites, cls_suffix, method=None):
    for _, name, tests, skipped, bad, cases in suites:
        if name and name.endswith(cls_suffix):
            if method is None:
                return tests > 0 and skipped == 0 and bad == 0
            return any(n == method and ok for _, n, ok in cases)
    return False


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--compose'); ap.add_argument('--host-root', default='.')
    ap.add_argument('--maven', action='store_true'); ap.add_argument('--its', action='store_true')
    ap.add_argument('--print-lock', action='store_true')
    ap.add_argument('rules', nargs='*')
    a = ap.parse_args()

    if a.print_lock:
        res = resolved(True)
        missing = [m for m, rows in res.items() if rows is None]
        if missing:
            sys.exit(f'scan: no resolved dependency list for {missing}: run the build first')
        print('# Resolved Maven dependencies, per module: <module> group:artifact:type[:classifier]:version:scope.\n'
              '# Written by ./conformance/check.sh --write-lock; checked by rule lock-manifest.')
        for line in sorted(lock_lines(res)):
            print(line)
        return 0

    rules = set(a.rules)
    compose = json.load(open(a.compose)) if a.compose and os.path.exists(a.compose) else None
    res = resolved(a.maven) if a.maven else {}
    locked = lock_images()

    # --- images: base-images, unpinned-images, java-lts (runtime image), postgres, artemis
    if rules & {'base-images', 'unpinned-images', 'java-lts', 'postgres', 'artemis', 'testcontainers'}:
        if compose is None:
            for r in rules & {'base-images', 'unpinned-images', 'postgres', 'artemis', 'testcontainers'}:
                fail(r, 'the resolved Compose configuration is missing: docker compose config failed')
            refs = []
        else:
            refs = image_refs(compose, a.host_root)
        for ref, where in refs:
            if not PINNED.match(ref):
                fail('unpinned-images', f'{where}: "{ref}" is not name:tag@sha256:<digest>')
            if ref not in locked:
                fail('base-images', f'{where}: "{ref}" is not in lock/images.txt')
            if re.match(r'(docker\.io/)?(library/)?eclipse-temurin[:@]', ref) and not ref.startswith('eclipse-temurin:25.0.5.1_2-'):
                fail('java-lts', f'{where}: "{ref}" is not the pinned Java 25.0.5.1+2 image')
            if re.match(r'(docker\.io/)?(library/)?postgres[:@]', ref) and 'image literal' in where:
                fail('postgres', f'{where}: test code names its own PostgreSQL image "{ref}" instead of POSTGRES_IMAGE')
            if re.match(r'(docker\.io/)?apache/(activemq-)?artemis[:@]', ref) and 'image literal' in where:
                fail('artemis', f'{where}: test code names its own Artemis image "{ref}" instead of ARTEMIS_IMAGE')
        if compose is not None:
            svcs = compose.get('services') or {}
            pg = [l for l in locked if l.startswith('postgres:')]
            ar = [l for l in locked if l.startswith('apache/artemis:')]
            test_env = (svcs.get('test') or {}).get('environment') or {}
            if (svcs.get('postgres') or {}).get('image') not in pg:
                fail('postgres', f'service postgres uses "{(svcs.get("postgres") or {}).get("image")}", not the locked PostgreSQL 18.7 reference')
            if test_env.get('POSTGRES_IMAGE') != (svcs.get('postgres') or {}).get('image'):
                fail('postgres', f'service test passes POSTGRES_IMAGE="{test_env.get("POSTGRES_IMAGE")}", not the image of service postgres')
            if (svcs.get('artemis') or {}).get('image') not in ar:
                fail('artemis', f'service artemis uses "{(svcs.get("artemis") or {}).get("image")}", not the locked Artemis 2.57.0 reference')
            if test_env.get('ARTEMIS_IMAGE') != (svcs.get('artemis') or {}).get('image'):
                fail('artemis', f'service test passes ARTEMIS_IMAGE="{test_env.get("ARTEMIS_IMAGE")}", not the image of service artemis')
            cmd = ' '.join((svcs.get('test') or {}).get('command') or [])
            if not cmd:
                fail('testcontainers', 'service test has no command')
            for bad in ('skipITs', 'skipTests', 'maven.test.skip', '-Dit.test', '-Dtest=', 'failIfNoSpecifiedTests'):
                if bad in cmd:
                    fail('testcontainers', f'service test command skips or narrows tests: "{cmd}"')

    # --- java-lts: toolchains and compiler settings in POMs
    if 'java-lts' in rules:
        for p in walk('.', lambda p: os.path.basename(p) == 'toolchains.xml'):
            fail('java-lts', f'{p}: a toolchains file can compile with another JDK')
        for pom in ['pom.xml'] + [os.path.join(m, 'pom.xml') for m in modules()]:
            if not os.path.exists(pom):
                continue
            for el in ET.parse(pom).getroot().iter():
                tag = el.tag.split('}')[-1]
                if tag in ('release', 'source', 'target', 'maven.compiler.release', 'maven.compiler.source', 'maven.compiler.target', 'java.version') \
                        and (el.text or '').strip() not in ('25', '${java.version}', '${maven.compiler.release}'):
                    fail('java-lts', f'{pom}: <{tag}>{(el.text or "").strip()}</{tag}>')

    # --- spring-boot: resolved versions and overrides in POMs
    if 'spring-boot' in rules:
        if a.maven:
            check_versions(res, 'spring-boot', 'org.springframework.boot', '4.2.0')
        allow = [l.split() for l in open('conformance/version-overrides.allow') if l.strip() and not l.startswith('#')]
        props = {x[1] for x in allow if x[0] == 'property'}
        refs = {'${project.version}'} | {f'${{{p}}}' for p in props}
        for pom in ['pom.xml'] + [os.path.join(m, 'pom.xml') for m in modules()]:
            if not os.path.exists(pom):
                continue
            root = ET.parse(pom).getroot()
            for el in root.iter():
                tag = el.tag.split('}')[-1]
                if tag in ('dependency', 'plugin'):
                    v = el.find('m:version', NS)
                    if v is not None and (v.text or '').strip() not in refs:
                        ga = f"{el.findtext('m:groupId', '', NS)}:{el.findtext('m:artifactId', '', NS)}"
                        fail('spring-boot', f'{pom}: {ga} has <version>{v.text}</version>: versions come from the Spring Boot BOM or from a property in version-overrides.allow')
                    if (el.findtext('m:scope', '', NS) or '').strip() == 'import':
                        fail('spring-boot', f'{pom}: imports a BOM ({el.findtext("m:artifactId", "", NS)})')
            pr = root.find('m:properties', NS)
            for el in list(pr) if pr is not None else []:
                tag = el.tag.split('}')[-1]
                if tag.endswith('.version') and tag != 'java.version' and tag not in props:
                    fail('spring-boot', f'{pom}: property <{tag}> overrides a managed version and is not in version-overrides.allow')
            par = root.find('m:parent', NS)
            if pom == 'pom.xml' and (par is None or par.findtext('m:artifactId', '', NS) != 'spring-boot-starter-parent' or par.findtext('m:version', '', NS) != '4.2.0'):
                fail('spring-boot', 'pom.xml: parent is not spring-boot-starter-parent 4.2.0')

    if a.maven:
        if 'spring-batch' in rules:
            check_versions(res, 'spring-batch', 'org.springframework.batch', '6.1.0', present_in=['batch'], artifact=None)
        if 'postgres' in rules:
            check_versions(res, 'postgres', 'org.postgresql', '42.7.15', present_in=['online', 'batch', 'loader'], artifact='postgresql')
        if 'flyway' in rules:
            check_versions(res, 'flyway', 'org.flywaydb', '12.11.0', present_in=['loader'], artifact='flyway-core')
            check_versions(res, 'flyway', 'org.flywaydb', '12.11.0', present_in=['loader'], artifact='flyway-database-postgresql')
        if 'artemis' in rules:
            check_versions(res, 'artemis', 'org.apache.artemis', '2.57.0', present_in=['online'], artifact='artemis-jakarta-client')
            check_versions(res, 'artemis', 'org.apache.artemis', '2.57.0')
            for m, (g, a_, *_r) in all_deps(res):
                if g == 'org.apache.activemq':
                    fail('artemis', f'{m}: {g}:{a_} (old Artemis groupId)')
        if 'testcontainers' in rules:
            check_versions(res, 'testcontainers', 'org.testcontainers', '2.0.5', scope='test')
        if 'spring-jdbc' in rules:
            banned = ('jakarta.persistence', 'javax.persistence', 'org.hibernate', 'org.mybatis', 'org.jooq', 'org.jdbi', 'io.ebean', 'com.querydsl', 'org.eclipse.persistence')
            for m, (g, a_, *_r) in all_deps(res):
                if g.startswith(banned) or a_ in ('spring-orm', 'spring-data-jpa', 'spring-boot-starter-data-jpa', 'spring-boot-data-jpa'):
                    fail('spring-jdbc', f'{m}: data-access library {g}:{a_} besides Spring JDBC')
        if 'lock-manifest' in rules:
            if any(rows is None for rows in res.values()):
                fail('lock-manifest', 'some modules have no resolved dependency list')
            else:
                now = lock_lines(res)
                try:
                    lock = {l.strip() for l in open('lock/maven-dependencies.txt') if l.strip() and not l.startswith('#')}
                except OSError:
                    lock = set()
                    fail('lock-manifest', 'lock/maven-dependencies.txt is missing: write it with ./conformance/check.sh --write-lock')
                for x in sorted(now - lock):
                    fail('lock-manifest', f'resolved but not in the lock: {x}')
                for x in sorted(lock - now):
                    fail('lock-manifest', f'in the lock but not resolved: {x}')

    # --- packaged-class scans
    prefixes = {'in-memory-db': ['org/h2/', 'org/hsqldb/', 'org/apache/derby/', 'io/zonky/'],
                # the client jars hold a few interfaces in core/server; the broker itself is in impl/ and embedded/
                'embedded-broker-substitute': ['org/apache/activemq/artemis/core/server/impl/', 'org/apache/activemq/artemis/core/server/embedded/',
                                               'org/apache/activemq/artemis/core/server/ActiveMQServer.class', 'org/apache/activemq/artemis/core/server/ActiveMQServers.class'],
                'second-persistence-framework': ['jakarta/persistence/', 'javax/persistence/', 'org/hibernate/', 'org/mybatis/', 'org/jooq/'],
                'second-web-framework': ['org/springframework/web/reactive/', 'org/glassfish/jersey/', 'org/jboss/resteasy/'],
                'other-brokers': ['org/apache/kafka/', 'com/rabbitmq/', 'org/springframework/kafka/', 'org/springframework/amqp/']}
    asked = {r: p for r, p in prefixes.items() if r in rules}
    for rule, hits in jar_scan(asked, a.maven).items():
        for h in hits[:5]:
            fail(rule, f'packaged class {h}')
        if len(hits) > 5:
            fail(rule, f'... and {len(hits) - 5} more packaged classes')

    # --- configuration and source scans
    if 'in-memory-db' in rules:
        for p in sources():
            for u in sorted(set(re.findall(r'jdbc:(?:h2|hsqldb|derby):[^\s"\']*', open(p, errors='replace').read()))):
                fail('in-memory-db', f'{p}: in-memory database URL {u}')
    if 'embedded-broker-substitute' in rules:
        entries = config_entries()
        for p, k, v in entries:
            if k == 'spring.artemis.mode' and v != 'native':
                fail('embedded-broker-substitute', f'{p}: spring.artemis.mode={v}')
        for p in sources(lambda p: p.endswith('.java')):
            for v in re.findall(r'spring\.artemis\.mode\s*[=:]\s*(\w+)', open(p).read()):
                if v != 'native':
                    fail('embedded-broker-substitute', f'{p}: spring.artemis.mode={v}')
        for m in modules():
            pom = os.path.join(m, 'pom.xml')
            if os.path.exists(pom) and 'spring-boot-starter-artemis' in open(pom).read():
                if not any(p.startswith(m + '/src/main/') and k == 'spring.artemis.mode' and v == 'native' for p, k, v in entries):
                    fail('embedded-broker-substitute', f'{m}: uses Artemis but its main configuration does not set spring.artemis.mode=native')
    if 'flyway' in rules:
        for p, k, v in config_entries():
            if k == 'spring.flyway.enabled' and v.lower() == 'false':
                fail('flyway', f'{p}: spring.flyway.enabled=false')

    # --- ui: angular, second-web-framework
    if rules & {'angular', 'second-web-framework'}:
        try:
            lock = json.load(open('ui/package-lock.json'))
            pkgs = {k.split('node_modules/')[-1]: v.get('version') for k, v in lock.get('packages', {}).items() if 'node_modules/' in k}
        except (OSError, ValueError) as e:
            pkgs = None
            for r in rules & {'angular', 'second-web-framework'}:
                fail(r, f'ui/package-lock.json cannot be read: {e}')
        if pkgs is not None and 'angular' in rules:
            ng = {k: v for k, v in pkgs.items() if k.startswith('@angular/')}
            if not ng:
                fail('angular', 'no @angular/* package in ui/package-lock.json')
            for k, v in sorted(ng.items()):
                if v != '22.3.0':
                    fail('angular', f'ui/package-lock.json: {k} resolved at {v}, expected 22.3.0')
            pj = json.load(open('ui/package.json'))
            for sec in ('dependencies', 'devDependencies'):
                for k, v in (pj.get(sec) or {}).items():
                    if k.startswith('@angular/') and v != '22.3.0':
                        fail('angular', f'ui/package.json: {k} is "{v}", expected exactly "22.3.0"')
        if pkgs is not None and 'second-web-framework' in rules:
            for k in sorted(pkgs):
                if k in ('react', 'react-dom', 'vue', 'svelte', 'preact') or k.startswith(('@vue/', '@sveltejs/')):
                    fail('second-web-framework', f'ui/package-lock.json: {k} {pkgs[k]}')
            markers = re.compile(r'react-dom\.production|React\.createElement|__VUE__|Vue\.js v\d|vuejs\.org|svelte/internal|preactjs')
            for p in walk('ui', lambda p: p.startswith(('ui/src/', 'ui/public/')) and p.endswith(('.js', '.mjs', '.ts', '.html'))):
                if markers.search(open(p, errors='replace').read()):
                    fail('second-web-framework', f'{p}: runtime code of another UI framework')

    # --- module-boundaries: the module check of step 2
    if 'module-boundaries' in rules:
        r = subprocess.run([sys.executable, '-I', 'conformance/modules/modules.py', 'check', '--contexts', 'conformance/modules/contexts.json',
                            '--stack', 'conformance/modules/stack.json', '--out', '.'], capture_output=True, text=True)
        if r.returncode != 0:
            for line in (r.stdout + r.stderr).strip().splitlines():
                fail('module-boundaries', line.strip())

    # --- integration-test results: testcontainers, postgres, flyway
    if rules & {'testcontainers', 'postgres', 'flyway'}:
        if not a.its:
            for r in rules & {'testcontainers', 'postgres', 'flyway'}:
                fail(r, 'the integration tests were not run')
        else:
            suites = its_reports()
            total = sum(s[2] for s in suites)
            if 'testcontainers' in rules:
                if total == 0:
                    fail('testcontainers', 'zero integration tests ran (no failsafe report)')
                for p, name, tests, skipped, bad, _ in suites:
                    if skipped:
                        fail('testcontainers', f'{name}: {skipped} integration test(s) skipped')
                    if bad:
                        fail('testcontainers', f'{name}: {bad} integration test(s) failed')
                ran = {s[1] for s in suites}
                for p in walk('.', lambda p: '/src/test/java/' in '/' + p and p.endswith('IT.java')):
                    cls = p.split('src/test/java/', 1)[1][:-5].replace('/', '.')
                    if cls not in ran:
                        fail('testcontainers', f'{cls}: no report, the integration test did not run')
            if 'postgres' in rules and not it_passed(suites, '.ExternalServicesIT', 'reaches_the_real_database_postgresql_18_7'):
                fail('postgres', 'integration test reaches_the_real_database_postgresql_18_7 did not pass: the real database is not PostgreSQL 18.7')
            if 'flyway' in rules and not it_passed(suites, '.FlywayMigrationIT'):
                fail('flyway', 'integration test FlywayMigrationIT did not pass: migrations were not applied to the real database')

    checked = {'base-images', 'unpinned-images', 'java-lts', 'postgres', 'artemis', 'testcontainers', 'spring-boot', 'spring-batch', 'flyway',
               'spring-jdbc', 'lock-manifest', 'in-memory-db', 'embedded-broker-substitute', 'second-persistence-framework',
               'second-web-framework', 'other-brokers', 'angular', 'module-boundaries'}
    for r in sorted(rules & checked):
        if r in fails:
            for reason in fails[r]:
                print(f'FAIL {r}: {reason}')
        else:
            print(f'PASS {r}')
    return 1 if any(r in fails for r in rules) else 0


if __name__ == '__main__':
    sys.exit(main())
