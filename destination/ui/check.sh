#!/usr/bin/env bash
# The check of the terminal (issue ui-terminal, decision I6). Host needs Docker only. Run from anywhere:
#   destination/ui/check.sh
#   1. the ui image builds (Angular production build, as docker compose up builds it)
#   2. the replies: in the test container of Compose, every scenario of COSGN00C, COMEN01C and COUSR00C that states a
#      screen is run through the scenario harness of the parity tests with the translated program (check/ReplyDump.java,
#      compiled here against that module's test classes; nothing of the parity tests is changed). A program not
#      translated yet (not in destination/translated) gives no reply: its scenarios are listed as not compared.
#   3. check/check.ts, in the Node image of the ui build, judges the terminal's code (src/app/terminal/model.ts):
#      the shipped copy of data/screens.json, (a) the 21 maps against data/screens/<MAP>.txt, (b) the replies against
#      the screens the scenarios state, and a negative proof of each part.
# Exit 0 only if every comparison holds.
set -uo pipefail
UI="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(cd "$UI/../.." && pwd)"
PROGRAMS=(COSGN00C COMEN01C COUSR00C)
cd "$ROOT/destination"
export LEGACY_HOST_DIR="$ROOT/legacy"
# the same Compose project as tools/ci.sh for this working copy
export COMPOSE_PROJECT_NAME="${COMPOSE_PROJECT_NAME:-cd$(printf %s "$ROOT" | cksum | cut -d' ' -f1)}"
trap 'docker compose --profile "*" down -v > /dev/null 2>&1' EXIT
OUT="$UI/check/.out"
rm -rf "$OUT" && mkdir -p "$OUT"
echo "ui check: working copy $ROOT, Compose project $COMPOSE_PROJECT_NAME"

echo; echo "### 1/3 the ui image builds (docker compose build ui)"
docker compose build ui > "$OUT/build.log" 2>&1 || { tail -40 "$OUT/build.log"; echo "ui check: the ui image does not build"; exit 1; }
echo "built (log: destination/ui/check/.out/build.log)"

echo; echo "### 2/3 the replies of the translated programs (docker compose --profile test run test)"
docker compose --profile test run --rm -T test bash -c '
  set -e
  mvn -B -ntp -q -pl parity-tests -am -DskipTests test-compile dependency:build-classpath \
      -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=test
  CP="parity-tests/target/test-classes:parity-tests/target/classes:$(cat parity-tests/target/classpath.txt)"
  mkdir -p /tmp/dump
  javac -d /tmp/dump -cp "$CP" ui/check/ReplyDump.java
  java -cp "/tmp/dump:$CP" org.carddemo.paritytests.ReplyDump ui/check/.out/replies.json "$@"
' bash "${PROGRAMS[@]}" > "$OUT/replies.log" 2>&1 || { tail -40 "$OUT/replies.log"; echo "ui check: the replies could not be produced"; exit 1; }
grep '^ReplyDump:' "$OUT/replies.log"

echo; echo "### 3/3 the terminal against the drawings and the stated screens (node check/check.ts)"
NODE_IMAGE="$(sed -n 's/^FROM \(node:[^ ]*\) AS build$/\1/p' "$UI/Dockerfile")"   # the image of the ui build, pinned
[ -n "$NODE_IMAGE" ] || { echo "ui check: no Node image in destination/ui/Dockerfile"; exit 1; }
docker run --rm -v "$ROOT":/repo:ro "$NODE_IMAGE" node --disable-warning=MODULE_TYPELESS_PACKAGE_JSON \
    /repo/destination/ui/check/check.ts /repo /repo/destination/ui/check/.out/replies.json "${PROGRAMS[@]}"
