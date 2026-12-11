# Commands run in step 3 (foundation-2-java)

Every pull, build, installation and check of this step, in the order run, from the folder `experiment-03/`
unless it says `cd destination`. Host: Docker 29.9.2 (linux/arm64 engine), Docker Compose v5.6.1, Git, Python 3.
No JDK, Maven, Node or COBOL compiler of the host is used.

```bash
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
# verify: contexts.json matches the cards and the decisions
```

## Step 3: containers

Images pulled (each by digest; Docker's image store):

```bash
docker pull -q postgres:18.7-trixie@sha256:64c8b0d31e4ab6ea665e8426ea406a94bf52de3c05b3a4a8bf713704eefa9328
docker pull -q apache/artemis:2.57.0@sha256:e9e3b52cc887c571f5966dc4b9a5c179e2b686bedde90a687290e144ce4b02bc
docker pull -q maven:3.10.2-eclipse-temurin-25-noble@sha256:9a8540b74334f715df4d5da44c36e99e22b9baa3b60794b1eb217baeeff8a57b
#   Error response from daemon: no matching manifest for linux/arm64/v8 in the manifest list entries
#   (the index lists linux/amd64, linux/ppc64le, linux/s390x only: decision F3)
docker pull -q eclipse-temurin:25.0.5.1_2-jre-noble@sha256:2ec98aa522c472deadfd2b7c5b39bca680e33ef522a53a72f10789bdf89a6bb5
docker pull -q eclipse-temurin:25.0.5.1_2-jdk-noble@sha256:c7eef3dfeb81468533ea48c67bddaa8c7ca916454259e4d0d734d12bcff8e125
docker pull -q node:26.13.1-trixie-slim@sha256:abe7e5a82b61a8ef67b315b85497c9e65173387ccf2f4a029248184b8e020be5
docker pull -q nginxinc/nginx-unprivileged:1.30.6-alpine@sha256:f5116ed4606f3eb015dd4a8e28cb9b351476dc0ad4bc6e9f93b19cec130cdf03
docker pull -q debian:trixie-slim@sha256:8aa5a7bf5a1955bddbe7d74fcdd0b91ab30e74362a8b73af672b0481b35b44a0
docker pull -q python:3.15.2-slim-trixie@sha256:08a4c22c92b79ec821a7ad49768480039ee5b7accac3955228e75366e30abc8e
```

Maven 3.10.2 binary, checked once on the host against the SHA-512 published by Apache, then pinned by SHA-256 in
`destination/Dockerfile` (`ADD --checksum`):

```bash
curl -sSfL https://archive.apache.org/dist/maven/maven-3/3.10.2/binaries/apache-maven-3.10.2-bin.tar.gz.sha512
#   57d2db6b37e7582119137ade544557bba741b29e62109ef81539a2bdfd6d0e641fdd5d8edb014af1816d0510deac6fac8f347433b3a1aa36316ba85aa77b8119
curl -sSfLO https://archive.apache.org/dist/maven/maven-3/3.10.2/binaries/apache-maven-3.10.2-bin.tar.gz
shasum -a 512 -c   # apache-maven-3.10.2-bin.tar.gz: OK
shasum -a 256 apache-maven-3.10.2-bin.tar.gz
#   8ba13121794243e604dbca50439f6ae649ce602675a167129556fd502947b249
```

Plugin versions not given by the stack document, looked up on Maven Central (`maven-metadata.xml`, 2026-11-28):
extra-enforcer-rules 1.13.0, archunit-junit5 1.5.1 (latest releases); maven-enforcer-plugin 3.6.3 as managed
by `spring-boot-dependencies-4.2.0.pom` (decision F4).

GnuCOBOL package available for the pinned Debian base:

```bash
docker run --rm debian:trixie-slim@sha256:8aa5... sh -c 'apt-get update -qq && apt-cache policy gnucobol3'
#   Candidate: 3.2-3   (trixie/main arm64)
```

Empty Angular project at the pinned version (Node container; `--skip-install`, then exact pins and a lockfile):

```bash
cd destination
docker run --rm -v "$PWD":/w -w /w -e NG_CLI_ANALYTICS=false node:26.13.1-trixie-slim@sha256:abe7... \
  sh -c 'npx -y @angular/cli@22.3.0 new ui --skip-git --skip-install --defaults --ssr=false --style=css --interactive=false'
#   npm view @angular/core dist-tags: latest 22.3.0
# package.json: every @angular/* changed from ^22.3.0 to 22.3.0; placeholder page replaced by a one-line shell
docker run --rm -v "$PWD/ui":/w -w /w node:26.13.1-trixie-slim@sha256:abe7... \
  npm install --package-lock-only --ignore-scripts --no-audit --no-fund
#   package-lock.json: 455 packages, every @angular/* at 22.3.0
```

Build, test and run (first, partial runs; the clean-state run is in section 4 of the report):

```bash
docker compose --profile tools build build-tools
docker compose --profile tools run --rm build-tools mvn -B -ntp verify -DskipITs
#   1st: enforce (java-lts) failed: requireProperty java.version sees the JVM's system property 25.0.5.1 -> check removed
#   2nd: BUILD SUCCESS (13 modules)
docker compose --profile test run --rm test
#   1st: postgres:18.7-trixie is not a valid Docker image name (Testcontainers refuses tag+digest) -> digest only
#   2nd: Connection to 172.17.0.1:49158 refused (Testcontainers inside a container on Docker Desktop) -> host override
#   3rd: ExternalServicesIT 2, BatchContextIT 1, FlywayMigrationIT 1: BUILD SUCCESS
docker compose build && docker compose up -d --wait && docker compose ps
#   artemis, postgres, online, ui healthy; loader Exited (0) after "Successfully applied 1 migration"
#   online /actuator/health: {"db":UP, "jms":UP, ...,"status":"UP"}; online runs as uid 10001, ui as uid 101
docker compose run --rm batch    # exit 0, no job yet
```

## Steps 4-5: conformance checks and their proof

```bash
cd destination
./conformance/check.sh --write-lock      # lock/maven-dependencies.txt (rewritten after every reviewed dependency change)
./conformance/check.sh
#   1st full run: 20 pass, embedded-broker-substitute FAIL on interfaces of artemis-core-client in core/server
#   -> prefixes narrowed to core/server/impl, core/server/embedded, ActiveMQServer(s); then 21 rules, 0 failed
# (before that, a separate `mvn validate` phase failed: reactor modules cannot resolve at validate -> one Maven run
#  with -Denforcer.fail=false, violations attributed by execution id)
cd ..
python3 foundation/evidence/make_fixtures.py destination      # 30 fixtures from the files as they are (generator kept as evidence)
# first proof, on a frozen copy (rsync of destination/ without target, node_modules) before the core existed:
python3 .claude/skills/foundation-2-java/scripts/prove_checks.py --project <copy> --rules <copy>/conformance/rules.yaml \
  --fixtures <copy>/conformance/fixtures --baseline "./conformance/check.sh" --out <scratch>/prove-snap1.json
#   prove: 22 rules, 30 fixtures run, 29 caught, 1 missed, 1 other problems
#   missed: lock-manifest-new-dependency (the check passed: union lock) -> per-module lock (F18)
#   other problem: rule `manifest-completeness` has no fixture (not applicable yet)
```

## Step 6: the shared core

```bash
cd destination
docker compose --profile tools build cobol-reference           # installs gnucobol3=3.2-3 in the image
docker compose --profile tools run --rm -T cobol-reference --version     # cobc (GnuCOBOL) 3.2.0
docker compose --profile tools run --rm -T cobol-reference --help        # options on sign, truncation, collation
docker compose --profile tools run --rm -T --entrypoint sh cobol-reference -c \
  'grep -E "^(binary-|pretty-display|arithmetic-osvs|hostsign|move-ibm)" /usr/share/gnucobol/config/{default,ibm-strict}.conf'
./tools/cobol-reference/vectors.sh
#   386ab6e915668527733fe1b1698016c59d50d4026c1ac1a2a06caa2234067826  vectors.dat   (107 records of 136 bytes)
#   d894b46d96fa3c8f9c5b3b93b41e8b85f492a09d6ea9ec0c1537bb60f303caa5  collation.txt (256 pairs)
#   b556eb4dc37a06a4589673bcdab3d18803e4e2a60b4730f4a99d1157a738cb0f  collation-keys.txt
docker compose --profile tools run --rm -T build-tools mvn -B -ntp -q -pl shared-core test
#   1st: CodecRulesTest round trip failed at byte X'25' (JDK IBM037 not bijective) -> CodePage (F13)
#        ReferenceVectorsTest p-s4-4: expected 12345c but was 02345c (GnuCOBOL vs IBM) -> labelled (F13)
#        25 errors "No digits found": defect of the test's expression parser (negative literals) -> fixed
#   2nd: KeyedFileSemanticsTest 7, ReferenceVectorsTest 108, CollationVectorsTest 3, CodecRulesTest 7: all pass
# one byte changed in vector p-s9-1 (offset 7616+91, X'34' -> X'35'), test run, file restored from a copy:
docker compose --profile tools run --rm -T build-tools mvn -B -ntp -q -pl shared-core test -Dtest=ReferenceVectorsTest
#   Tests run: 108, Failures: 1 ... expected: "123556789c" but was: "123456789c"
shasum -a 256 shared-core/src/test/resources/vectors/vectors.dat     # 386ab6e9... (restored)
```

JDK charset check (pinned JDK image, scratch file `Cp.java` decoding all 256 bytes with IBM037):
`byte 25 -> U+000A -> 15`, `U+000A from [21, 37]`, `distinct chars: 255`.

## Steps 7-8

```bash
docker compose --profile tools run --rm -T build-tools mvn -B -ntp -q -DskipITs verify    # interfaces compile
./conformance/check.sh --write-lock && ./conformance/check.sh    # 21 rules checked, 0 failed, 1 not applicable yet
# clean state: foundation/evidence/clean-run.log (first attempt reused BuildKit layers: build 10 s; repeated with --no-cache)
python3 .claude/skills/foundation-2-java/scripts/prove_checks.py --project destination --rules destination/conformance/rules.yaml \
  --fixtures destination/conformance/fixtures --baseline "./conformance/check.sh" --out foundation/evidence/prove-checks.json
```
