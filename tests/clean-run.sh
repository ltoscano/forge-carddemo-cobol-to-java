#!/usr/bin/env bash
# Step 8 of parity-tests-2-java: from a clean state, the earlier steps' tests and the conformance checks green, the
# two harnesses of the parity tests red for the planned reason only. Run from experiment-03/. Output: tests/clean-run.log
set -u
cd "$(dirname "$0")/../destination"
export LEGACY_HOST_DIR="$PWD/../legacy"
step() { echo; echo "### $*"; start=$(date +%s); }
took() { echo "--- exit $1, $(( $(date +%s) - start )) s"; }
step "docker compose --profile '*' down -v --remove-orphans; rm -rf */target target"
docker compose --profile '*' down -v --remove-orphans 2>&1 | tail -2; rm -rf */target target
echo "target directories left: $(ls -d */target target 2>/dev/null | wc -l | tr -d ' '); volumes carddemo_*: $(docker volume ls -q | grep -c '^carddemo_')"; took 0
step "docker compose build --no-cache"
docker compose build --no-cache > /tmp/clean-build.log 2>&1; rc=$?; tail -3 /tmp/clean-build.log; took $rc
step "docker compose up -d --wait"
docker compose up -d --wait > /tmp/clean-up.log 2>&1; rc=$?; tail -3 /tmp/clean-up.log; docker compose ps -a --format '{{.Service}} {{.Status}}'; took $rc
step "docker compose --profile test run --rm -T test   (unit and integration tests of every module, harness proofs included)"
docker compose --profile test run --rm -T test > /tmp/clean-test.log 2>&1; rc=$?
grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|Reactor Summary|SUCCESS \[|FAILURE \[|BUILD" /tmp/clean-test.log | grep -v "^\[INFO\] Tests run:.*in " | tail -24; took $rc
step "./conformance/check.sh"
./conformance/check.sh > /tmp/clean-conformance.log 2>&1; rc=$?; tail -4 /tmp/clean-conformance.log; took $rc
step "python3 ../.claude/skills/foundation-2-java/scripts/modules.py check (original script, original inputs)"
python3 ../.claude/skills/foundation-2-java/scripts/modules.py check --contexts ../bounded-contexts/contexts.json --stack ../foundation/stack.json --out .; took $?
step "the parity tests: mvn verify -Dtest=NONE -Dit.test='*Parity' (expected red, every test 'not translated yet')"
docker compose --profile test run --rm -T test mvn -B -ntp verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false -Dit.test='*Parity' -Dfailsafe.failIfNoSpecifiedTests=false > /tmp/clean-parity.log 2>&1; rc=$?
grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$" /tmp/clean-parity.log | tail -1
python3 ../tests/classify-failures.py parity-tests/target/failsafe-reports/TEST-org.carddemo.paritytests.ReferenceCasesParity.xml
python3 ../tests/classify-failures.py parity-tests/target/failsafe-reports/TEST-org.carddemo.paritytests.ScenariosParity.xml; took $rc
step "docker compose down (the stack started above)"
docker compose down 2>&1 | tail -1; took $?
