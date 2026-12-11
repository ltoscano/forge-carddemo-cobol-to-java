"""One-off generator of destination/conformance/fixtures (kept outside the project). Each fixture = a copy of the
current file with one violation planted, or a new file."""
import json, os, re, shutil, sys
D = sys.argv[1]
F = os.path.join(D, 'conformance', 'fixtures')
shutil.rmtree(F, ignore_errors=True)

def read(p): return open(os.path.join(D, p)).read()

def fx(name, rule, what, files, delete=None):
    d = os.path.join(F, name)
    for rel, text in files.items():
        p = os.path.join(d, 'overlay', rel); os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w').write(text)
    j = {'rule': rule, 'what': what, 'command': f'./conformance/check.sh {rule}', 'expect_in_output': f'conformance: FAIL {rule}'}
    if delete: j['delete'] = delete
    os.makedirs(d, exist_ok=True); open(os.path.join(d, 'fixture.json'), 'w').write(json.dumps(j, indent=1) + '\n')

def add_dep(pom, xml):
    s = read(pom); i = s.index('  </dependencies>'); return s[:i] + xml + s[i:]

def dep(g, a, v=None, scope=None):
    return ('    <dependency>\n      <groupId>%s</groupId>\n      <artifactId>%s</artifactId>\n' % (g, a)
            + ('      <version>%s</version>\n' % v if v else '') + ('      <scope>%s</scope>\n' % scope if scope else '') + '    </dependency>\n')

OV = 'compose.override.yaml'
fx('java-lts-release-21', 'java-lts', 'module online compiles with maven.compiler.release=21',
   {'online/pom.xml': read('online/pom.xml').replace('  <artifactId>online</artifactId>\n', '  <artifactId>online</artifactId>\n  <properties>\n    <maven.compiler.release>21</maven.compiler.release>\n  </properties>\n')})
fx('java-lts-temurin-21', 'java-lts', 'the runtime stage of the Java images is FROM eclipse-temurin:21-jre',
   {'Dockerfile': re.sub(r'FROM eclipse-temurin:25[^ ]*-jre-noble@sha256:[0-9a-f]+ AS runtime', 'FROM eclipse-temurin:21-jre AS runtime', read('Dockerfile'))})
fx('spring-boot-override', 'spring-boot', 'module online overrides spring-boot-starter-webmvc to 4.0.0',
   {'online/pom.xml': read('online/pom.xml').replace('<artifactId>spring-boot-starter-webmvc</artifactId>\n', '<artifactId>spring-boot-starter-webmvc</artifactId>\n      <version>4.0.0</version>\n')})
fx('spring-batch-606', 'spring-batch', 'module batch pins spring-batch-core 6.0.6',
   {'batch/pom.xml': add_dep('batch/pom.xml', dep('org.springframework.batch', 'spring-batch-core', '6.0.6'))})
fx('postgres-compose-alpine', 'postgres', 'service postgres uses postgres:18-alpine',
   {OV: 'services:\n  postgres:\n    image: postgres:18-alpine\n'})
fx('postgres-testcontainers-17', 'postgres', 'the tests are given postgres:17 for Testcontainers',
   {OV: 'services:\n  test:\n    environment:\n      POSTGRES_IMAGE: postgres:17\n'})
fx('flyway-no-postgresql-module', 'flyway', 'module loader without flyway-database-postgresql',
   {'loader/pom.xml': read('loader/pom.xml').replace('    <dependency>\n      <groupId>org.flywaydb</groupId>\n      <artifactId>flyway-database-postgresql</artifactId>\n    </dependency>\n', '')})
fx('flyway-disabled', 'flyway', 'the loader configuration sets spring.flyway.enabled: false',
   {'loader/src/main/resources/application.yaml': read('loader/src/main/resources/application.yaml').replace('  flyway:\n', '  flyway:\n    enabled: false\n')})
fx('spring-jdbc-entitymanager', 'spring-jdbc', 'a repository class of online uses a JPA EntityManager',
   {'online/pom.xml': add_dep('online/pom.xml', dep('jakarta.persistence', 'jakarta.persistence-api')),
    'online/src/main/java/org/carddemo/online/FixtureRepository.java':
    'package org.carddemo.online;\n\nimport jakarta.persistence.EntityManager;\n\nclass FixtureRepository {\n    private final EntityManager em;\n\n    FixtureRepository(EntityManager em) {\n        this.em = em;\n    }\n\n    Object find(String key) {\n        return em.find(Object.class, key);\n    }\n}\n'})
fx('artemis-old-image', 'artemis', 'service artemis uses apache/activemq-artemis:2.44.0',
   {OV: 'services:\n  artemis:\n    image: apache/activemq-artemis:2.44.0\n'})
lock = json.loads(read('ui/package-lock.json'))
lock['packages']['node_modules/@angular/core']['version'] = '22.2.0'
fx('angular-core-2220', 'angular', '@angular/core 22.2.0 in the lockfile', {'ui/package-lock.json': json.dumps(lock, indent=2) + '\n'})
fx('testcontainers-disabled-it', 'testcontainers', 'the integration test of online is annotated @Disabled',
   {'online/src/test/java/org/carddemo/online/ExternalServicesIT.java':
    read('online/src/test/java/org/carddemo/online/ExternalServicesIT.java').replace('import org.junit.jupiter.api.Test;', 'import org.junit.jupiter.api.Disabled;\nimport org.junit.jupiter.api.Test;').replace('@SpringBootTest\n@Testcontainers\nclass', '@Disabled\n@SpringBootTest\n@Testcontainers\nclass')})
fx('testcontainers-skipits', 'testcontainers', 'the command of service test has -DskipITs',
   {OV: 'services:\n  test:\n    command: ["mvn", "-B", "-ntp", "verify", "-DskipITs"]\n'})
fx('base-images-arg-latest', 'base-images', 'the reference COBOL image is FROM ${BASE} with ARG BASE=debian:latest',
   {'tools/cobol-reference/Dockerfile': re.sub(r'FROM debian:trixie-slim@sha256:[0-9a-f]+', 'ARG BASE=debian:latest\nFROM ${BASE}', read('tools/cobol-reference/Dockerfile'))})
fx('base-images-override', 'base-images', 'a compose override adds a service with the untagged image busybox',
   {OV: 'services:\n  helper:\n    image: busybox\n'})
fx('in-memory-db-h2-dependency', 'in-memory-db', 'module online has a test dependency on com.h2database:h2',
   {'online/pom.xml': add_dep('online/pom.xml', dep('com.h2database', 'h2', scope='test'))})
fx('in-memory-db-h2-url', 'in-memory-db', 'a test property spring.datasource.url=jdbc:h2:mem:',
   {'online/src/test/resources/application-test.properties': 'spring.datasource.url=jdbc:h2:mem:testdb\n'})
fx('embedded-broker-mode', 'embedded-broker-substitute', 'a test of online with spring.artemis.mode=embedded',
   {'online/src/test/resources/application-embedded.yaml': 'spring:\n  artemis:\n    mode: embedded\n'})
fx('floating-point-codec-double', 'floating-point-amounts', 'a codec of the shared module returns double',
   {'shared-core/src/main/java/org/carddemo/sharedcore/FixtureAmountCodec.java':
    'package org.carddemo.sharedcore;\n\npublic final class FixtureAmountCodec {\n    public static double decode(long cents) {\n        return cents / 100.0;\n    }\n}\n'})
fx('floating-point-boxed-field', 'floating-point-amounts', 'a class of context accounts has a boxed Double field',
   {'accounts/src/main/java/org/carddemo/accounts/FixtureBalance.java':
    'package org.carddemo.accounts;\n\nfinal class FixtureBalance {\n    private Double balance;\n\n    Object balance() {\n        return balance;\n    }\n}\n'})
fx('second-persistence-javax', 'second-persistence-framework', 'module online depends on javax.persistence:javax.persistence-api',
   {'online/pom.xml': add_dep('online/pom.xml', dep('javax.persistence', 'javax.persistence-api', '2.2'))})
lock = json.loads(read('ui/package-lock.json'))
lock['packages']['node_modules/react'] = {'version': '19.0.0', 'resolved': 'https://registry.npmjs.org/react/-/react-19.0.0.tgz', 'license': 'MIT'}
fx('second-web-react-lockfile', 'second-web-framework', 'react in ui/package-lock.json', {'ui/package-lock.json': json.dumps(lock, indent=2) + '\n'})
fx('second-web-vendored-vue', 'second-web-framework', 'a vendored vue.min.js under ui/src/assets',
   {'ui/src/assets/vue.min.js': '/*!\n * Vue.js v3.5.13\n * (c) 2018-present Yuxi (Evan) You and Vue contributors\n */\nvar Vue=function(e){"use strict";return e.version="3.5.13",e}({});\n'})
fx('other-brokers-spring-kafka', 'other-brokers', 'module online depends on spring-kafka',
   {'online/pom.xml': add_dep('online/pom.xml', dep('org.springframework.kafka', 'spring-kafka'))})
fx('unpinned-postgres-no-digest', 'unpinned-images', 'service postgres uses postgres:18.7-trixie without digest',
   {OV: 'services:\n  postgres:\n    image: postgres:18.7-trixie\n'})
fx('module-boundaries-shared-on-online', 'module-boundaries', 'the shared module declares a dependency on online',
   {'shared-core/pom.xml': add_dep('shared-core/pom.xml', dep('org.carddemo', 'online', '${project.version}'))})
fx('module-boundaries-transitive-use', 'module-boundaries',
   'transactions drops cards from its POM and still uses a cards class, reached through accounts (invisible to the POM check)',
   {'transactions/pom.xml': read('transactions/pom.xml').replace('    <dependency>\n      <groupId>org.carddemo</groupId>\n      <artifactId>cards</artifactId>\n      <version>${project.version}</version>\n    </dependency>\n', ''),
    'cards/src/main/java/org/carddemo/cards/api/FixtureProbe.java': 'package org.carddemo.cards.api;\n\npublic interface FixtureProbe {\n    String id();\n}\n',
    'transactions/src/main/java/org/carddemo/transactions/FixtureUser.java':
    'package org.carddemo.transactions;\n\nimport org.carddemo.cards.api.FixtureProbe;\n\nfinal class FixtureUser {\n    String read(FixtureProbe p) {\n        return p.id();\n    }\n}\n'})
fx('context-api-only-internal', 'context-api-only', 'transactions uses an internal class of accounts',
   {'accounts/src/main/java/org/carddemo/accounts/internal/FixtureHidden.java': 'package org.carddemo.accounts.internal;\n\npublic final class FixtureHidden {\n    public static String key() {\n        return "k";\n    }\n}\n',
    'transactions/src/main/java/org/carddemo/transactions/FixtureReach.java':
    'package org.carddemo.transactions;\n\nimport org.carddemo.accounts.internal.FixtureHidden;\n\nfinal class FixtureReach {\n    String key() {\n        return FixtureHidden.key();\n    }\n}\n'})
fx('collation-string-compareto', 'collation-in-core', 'a class of context users compares two keys with String.compareTo',
   {'users/src/main/java/org/carddemo/users/FixtureKeyOrder.java':
    'package org.carddemo.users;\n\nfinal class FixtureKeyOrder {\n    static int compare(String a, String b) {\n        return a.compareTo(b);\n    }\n}\n'})
fx('lock-manifest-new-dependency', 'lock-manifest', 'module online gains commons-lang3, not in the lock',
   {'online/pom.xml': add_dep('online/pom.xml', dep('org.apache.commons', 'commons-lang3'))})
print(len(os.listdir(F)), 'fixtures')
