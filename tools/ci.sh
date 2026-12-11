#!/usr/bin/env bash
# What must hold on every change, the same on a developer's machine and in the continuous integration.
# Host needs Docker and Python 3. Run from anywhere:  tools/ci.sh [--quick <module>] [<PROGRAM> ...]
#   1. unit and integration tests of every module, with the proofs of the parity harnesses   (must be green)
#   2. the conformance checks of the stack                                                    (must be green)
#   3. the parity tests (red for every program not translated yet), then the gate that judges them:
#      tools/parity_gate.py. With program names, the gate also requires those programs translated and green:
#      that is the acceptance command of their issue.
# --quick <module> is for whoever works on one unit, while working: step 1 runs only the tests of that module and
# of the modules it depends on, step 2 is skipped, step 3 is the same. It proves less: the full run is the one
# without --quick, which the continuous integration makes on every pull request and which decides (decision M67).
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
quick=""
if [ "${1:-}" = "--quick" ]; then
    quick="${2:-}"; shift 2 2>/dev/null || true
    [ -d "$ROOT/destination/$quick" ] && [ -n "$quick" ] || { echo "ci: --quick needs a module of destination/ (got '$quick')"; exit 2; }
fi
cd "$ROOT/destination"
export LEGACY_HOST_DIR="$ROOT/legacy"
# One Compose project per working copy, so that agents working at the same time in different copies do not
# share (or remove) each other's containers, networks and volumes.
export COMPOSE_PROJECT_NAME="${COMPOSE_PROJECT_NAME:-cd$(printf %s "$ROOT" | cksum | cut -d' ' -f1)}"
echo "ci: working copy $ROOT, Compose project $COMPOSE_PROJECT_NAME"
fail=0
step() { echo; echo "### $*"; }
# The disk of Docker: above 90% used the message broker of the tests refuses to work and a run hangs instead of
# failing (seen with two agents building at once, decision M46). Stop here, before anything is built, and say
# how to see what takes the space; freeing it is a decision of the user, never of this script.
used="$(docker run --rm alpine:3 df -P / 2>/dev/null | awk 'NR==2 {gsub("%","",$5); print $5}')"
if [ -z "$used" ]; then
    echo "ci: the free space of Docker's disk could not be measured (no alpine image and no network?): going on"
elif [ "$used" -ge "${CI_MAX_DISK_USED:-85}" ]; then
    echo "ci: FAILED: Docker's disk is ${used}% used (limit ${CI_MAX_DISK_USED:-85}%). See what takes the space with"
    echo "    docker system df        and free some (the user decides what); then run this again."
    exit 3
else
    echo "ci: Docker's disk is ${used}% used"
fi
if [ -n "$quick" ]; then
    step "1/3 QUICK: tests of module $quick and of what it depends on (mvn verify -pl $quick -am)"
    docker compose --profile test run --rm -T test mvn -B -ntp verify -pl "$quick" -am > "$ROOT/.ci-test.log" 2>&1 || fail=1
else
    step "1/4 tests of every module (docker compose --profile test run --rm -T test)"
    docker compose --profile test run --rm -T test > "$ROOT/.ci-test.log" 2>&1 || fail=1
fi
grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$|BUILD|FAILURE \[" "$ROOT/.ci-test.log" | tail -12
[ $fail = 1 ] && { echo "ci: the tests failed (log: .ci-test.log)"; tail -40 "$ROOT/.ci-test.log"; }
if [ -n "$quick" ]; then
    step "2/3 QUICK: conformance checks skipped (the checks of the pull request run them)"
else
    step "2/4 conformance checks (./conformance/check.sh)"
    ./conformance/check.sh > "$ROOT/.ci-conformance.log" 2>&1 || { fail=1; echo "ci: the conformance checks failed"; }
    tail -6 "$ROOT/.ci-conformance.log"
    # what failed, by name: the six lines above never show it (seen on #186 and on main after it, EER5)
    if [ $fail = 1 ]; then
        grep -E '^conformance: (FAIL|ERROR)|^FAIL ' "$ROOT/.ci-conformance.log" || true
        if [ -f conformance/.out/maven-its.log ]; then
            cp conformance/.out/maven-its.log "$ROOT/.ci-conformance-its.log"
            grep -E 'Tests run:.*(FAILURE|ERROR)|^\[ERROR\]|BUILD FAILURE' "$ROOT/.ci-conformance-its.log" | head -30 || true
        fi
    fi
fi
step "3/4 parity tests, then the gate"
# Reports of an earlier run must not be read as the reports of this one: a summary with failures left in a module
# (by step 1 of this run, or by a run before it) makes Maven stop there before the parity tests, and the gate would
# then judge the parity reports of the earlier run and could say OK (seen in the repetition of the breaks of
# CODATE01, 2026-12-03). With none left, a parity step that did not run leaves no report and the gate fails.
find . -type d -path '*/target/failsafe-reports' -prune -exec rm -rf {} + 2>/dev/null
docker compose --profile test run --rm -T test mvn -B -ntp verify -Dtest=NONE -Dsurefire.failIfNoSpecifiedTests=false \
    -Dit.test='*Parity' -Dfailsafe.failIfNoSpecifiedTests=false > "$ROOT/.ci-parity.log" 2>&1
grep -E "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$" "$ROOT/.ci-parity.log" | tail -1
args=(); for p in "$@"; do args+=(--program "$p"); done
python3 "$ROOT/tools/parity_gate.py" --reports parity-tests/target/failsafe-reports \
    --cannot-set-up "$ROOT/tests/cannot-set-up.json" --translated translated ${args[@]+"${args[@]}"} || fail=1
if [ -z "$quick" ]; then
    # The images `docker compose up` runs are built by no test above: a break of their build was seen only by
    # the end-to-end unit, at the very end (E2ER1). The full run builds them.
    step "4/4 the images of the product build (docker compose --profile batch build)"
    if docker compose --profile batch build > "$ROOT/.ci-images.log" 2>&1; then
        echo "ci: the images of the product build"
    else
        fail=1; echo "ci: the images of the product do not build (log: .ci-images.log)"
        grep -E 'ERROR|FAILURE|RULE |failed to solve' "$ROOT/.ci-images.log" | cut -c1-300 | head -20
    fi
fi
docker compose --profile '*' down -v > /dev/null 2>&1
echo
if [ -n "$quick" ]; then
    [ $fail = 0 ] && echo "ci: QUICK OK (module $quick only: not the acceptance; the full run decides)" || echo "ci: QUICK FAILED"
else
    [ $fail = 0 ] && echo "ci: OK" || echo "ci: FAILED"
fi
exit $fail
