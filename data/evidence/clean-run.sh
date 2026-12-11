#!/bin/bash
# Clean-state run of the data step (step 7). Run from experiment-03/. Each command is printed with its exit
# status and the last lines of its output; the full output is in data/evidence/clean-run.log.
set -u
OUT=${1:-data/evidence/unload}
mkdir -p "$OUT"; chmod 777 "$OUT"
step() { echo; echo "### $*"; local t0=$SECONDS; "$@" > /tmp/step.out 2>&1; local rc=$?; tail -n 4 /tmp/step.out; echo "### exit $rc, $((SECONDS - t0)) s"; }
cd destination
step docker compose --profile '*' down -v --remove-orphans
step bash -c 'find . -name target -type d -prune -exec rm -rf {} + ; echo "target directories left: $(find . -name target -type d | wc -l)"; echo "volumes carddemo_*: $(docker volume ls -q --filter name=carddemo_ | wc -l)"'
step docker compose build --no-cache
step docker compose up -d --wait
step bash -c 'docker compose logs loader | grep "loader:"; docker compose ps -a --format "{{.Service}} {{.State}} {{.Status}}"'
step docker compose run --rm -v "$PWD/../$OUT:/out" loader unload transactions.transact /out/transact.unl
step docker compose run --rm -v "$PWD/../$OUT:/out" loader unload accounts.acctdata /out/acctdata.unl
step bash -c "cmp ../$OUT/transact.unl ../legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT && cmp ../$OUT/acctdata.unl ../legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS && echo 'unloads from the running stack identical to the legacy files'"
step docker compose --profile test run --rm -T test
step ./conformance/check.sh
cd ..
S=.claude/skills/data-2-java/scripts
step python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
step python3 $S/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json --cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify
step python3 $S/schema.py --stores data/stores.json --layouts data/layouts.json --sql destination/loader/src/main/resources/db/migration/V2__keyed_files.sql --map data/tables.json --verify
step bash -c 'cmp data/tables.json destination/loader/src/main/resources/tables.json && echo "packaged tables.json identical to data/tables.json"'
step python3 $S/stores.py check --legacy legacy --stores data/stores.json --layouts data/layouts.json --out data/data-check.json
step bash -c 'cd destination && docker compose down'
