#!/usr/bin/env bash
# Conformance checks of the destination stack (rules in conformance/rules.yaml). Host needs Docker only.
#
#   ./conformance/check.sh                 every rule; exit 0 only if every applicable rule passes
#   ./conformance/check.sh <rule-id> ...   only these rules (and only the phases they need)
#   ./conformance/check.sh --write-lock    rewrite lock/maven-dependencies.txt from the resolved dependencies
#
# Phases, all in containers of compose.yaml: (1) resolved Compose config of every profile; (2) one Maven clean
# verify without integration tests: enforcer executions (execution id = rule id) in report mode, unit and
# architecture tests, and the resolved dependency list of every module; (3) the integration tests, with the command of service `test` as
# declared; (4) conformance/scan.py. A rule fails if any phase names it. A phase that fails without naming a rule
# fails the run. Outputs of the run: conformance/.out/ (deleted at the start of every run).
set -uo pipefail
cd "$(dirname "$0")/.."
OUT=conformance/.out
rm -rf "$OUT" && mkdir -p "$OUT"
DC="docker compose --profile tools --profile test"

all=$(grep -E '^[[:space:]]*-[[:space:]]+id:' conformance/rules.yaml | sed -E 's/^[[:space:]]*-[[:space:]]+id:[[:space:]]*//')
na=$(awk '/^[[:space:]]*- id:/{id=$3} /^[[:space:]]*check: "not applicable before/{print id}' conformance/rules.yaml)

write_lock=0
if [ "${1:-}" = "--write-lock" ]; then write_lock=1; shift; fi
if [ $# -gt 0 ]; then selected="$*"; else selected=$(for r in $all; do echo "$na" | grep -qx -- "$r" || echo "$r"; done); fi
for r in $selected; do
  echo "$all" | grep -qx -- "$r" || { echo "conformance: unknown rule '$r'"; exit 2; }
  if echo "$na" | grep -qx -- "$r"; then echo "conformance: rule $r is not applicable yet (see rules.yaml): cannot be checked"; exit 2; fi
done

has() { for r in $selected; do for x in "$@"; do [ "$r" = "$x" ] && return 0; done; done; return 1; }
MAVEN_RULES="java-lts spring-boot spring-batch postgres flyway spring-jdbc artemis testcontainers in-memory-db embedded-broker-substitute floating-point-amounts second-persistence-framework second-web-framework other-brokers module-boundaries context-api-only collation-in-core lock-manifest"
IT_RULES="testcontainers postgres flyway"
need_maven=0; need_its=0
has $MAVEN_RULES && need_maven=1
has $IT_RULES && need_its=1
[ $write_lock = 1 ] && need_maven=1

failed=""          # "rule|reason" lines
note() { failed="$failed$1|$2"$'\n'; }
broken=""          # phases that failed without naming a rule

echo "conformance: rules: $(echo $selected | wc -w | tr -d ' ') selected; phases: compose$([ $need_maven = 1 ] && echo ', maven')$([ $need_its = 1 ] && echo ', integration tests'), scan"

# (1) resolved Compose configuration, every profile (compose.override.yaml included if present)
if ! docker compose --profile '*' config --format json > "$OUT/compose-config.json" 2> "$OUT/compose-config.err"; then
  broken="$broken compose-config"; cat "$OUT/compose-config.err"; rm -f "$OUT/compose-config.json"
fi

if [ $need_maven = 1 ]; then
  # (2)+(3) one Maven run: enforcer executions report instead of stopping the build (-Denforcer.fail=false), so
  # that compilation, unit and architecture tests and the resolved dependency lists are produced as well.
  echo "conformance: maven clean verify (enforcer, unit and architecture tests) and dependency:list ..."
  $DC run --rm -T build-tools mvn -B -ntp -fae -Denforcer.fail=false clean verify -DskipITs \
      dependency:list -DoutputFile=target/resolved-dependencies.txt > "$OUT/maven-build.log" 2>&1
  rc=$?
  # an enforcer violation is a WARNING "Rule <n>: ... failed" after the line "--- enforcer:<v>:enforce (<id>) @ <module> ---"
  ids=$(awk '/--- enforcer:[^ ]+:enforce \(/{match($0,/enforce \([a-z0-9-]+\)/); id=substr($0,RSTART+9,RLENGTH-10); }
             /--- / && !/--- enforcer:/{id=""} /\[WARNING\] Rule [0-9]+: .* failed/{if(id!="") print id}' "$OUT/maven-build.log" | sort -u)
  for id in $ids; do
    note "$id" "maven-enforcer execution '$id' reported a violation"
    awk -v id="$id" '/--- enforcer:[^ ]+:enforce \(/{on=index($0,"("id")")>0} /--- / && !/--- enforcer:/{on=0} on && /\[WARNING\]/' "$OUT/maven-build.log" | head -6 | sed 's/^/    /'
  done
  rids=$(grep -oE 'RULE [a-z0-9-]+:' "$OUT/maven-build.log" | sed -E 's/RULE ([a-z0-9-]+):/\1/' | sort -u)
  for id in $rids; do
    note "$id" "$(grep -m1 -oE "RULE $id:[^]]*" "$OUT/maven-build.log")"
    grep -A12 -m1 "RULE $id:" "$OUT/maven-build.log" | sed -n '2,12p' | sed 's/^/    /'
  done
  if [ $rc -ne 0 ] && [ -z "$rids" ]; then broken="$broken maven-build"; grep -E '^\[ERROR\]' "$OUT/maven-build.log" | head -15; fi
fi

if [ $write_lock = 1 ]; then
  if $DC run --rm -T scan conformance/scan.py --print-lock > "$OUT/lock.txt"; then
    mv "$OUT/lock.txt" lock/maven-dependencies.txt; echo "conformance: lock/maven-dependencies.txt rewritten: review the diff"; exit 0
  else echo "conformance: lock not written"; exit 1; fi
fi

if [ $need_its = 1 ]; then
  # (3) the integration tests, exactly as service `test` declares them
  echo "conformance: integration tests (service test, real PostgreSQL and Artemis) ..."
  $DC run --rm -T test > "$OUT/maven-its.log" 2>&1
  echo "conformance: integration tests exit $?"
fi

# (4) file scans
flags=""; [ $need_maven = 1 ] && flags="$flags --maven"; [ $need_its = 1 ] && flags="$flags --its"
$DC run --rm -T scan conformance/scan.py --compose "$OUT/compose-config.json" --host-root "$PWD" $flags $selected > "$OUT/scan.log" 2>&1
rc=$?
cat "$OUT/scan.log"
while IFS= read -r line; do
  case "$line" in FAIL\ *) r=${line#FAIL }; note "${r%%:*}" "${r#*: }";; esac
done < "$OUT/scan.log"
if [ $rc -ne 0 ] && ! grep -q '^FAIL ' "$OUT/scan.log"; then broken="$broken scan"; fi

# summary
n=0; nf=0
for r in $selected; do
  n=$((n+1))
  if printf '%s' "$failed" | grep -q "^$r|"; then nf=$((nf+1)); echo "conformance: FAIL $r"; else echo "conformance: pass $r"; fi
done
for r in $na; do echo "conformance: not applicable yet: $r (see rules.yaml)"; done
for p in $broken; do echo "conformance: ERROR phase $p failed without naming a rule (see $OUT/)"; done
echo "conformance: $n rules checked, $nf failed, $(echo $na | wc -w | tr -d ' ') not applicable yet$([ -n "$broken" ] && echo ", phases broken:$broken")"
[ $nf -eq 0 ] && [ -z "$broken" ]
