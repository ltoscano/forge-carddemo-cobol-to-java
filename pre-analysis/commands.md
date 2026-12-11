# Commands run during the pre-analysis

All commands run from the `experiment-03/` folder unless a `cd legacy` is shown. `legacy/` was never written.

## Step 1: census

```bash
python3 tools/run_metrics.py start pre-analysis-2-java
python3 .claude/skills/pre-analysis-2-java/scripts/inventory.py legacy --out pre-analysis/inventory.json
# -> inventory: 329 files; COBOL programs 44 {'batch': 11, 'batch-not-run-by-any-jcl': 2, 'online': 25,
#    'subprogram': 2, 'subprogram-not-called-in-tree': 4}; JCL 61; unknown extensions 7; unreadable 0
```

Follow-up checks on what the script could not settle (all read-only, run with `cd legacy`):

```bash
# unknown extensions
cat scripts/pad.awk; head -20 scripts/compile_batch.jcl.template
wc -c scripts/markers/*                      # 45 files, 0 bytes in total
xxd app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT | head -3   # 350 bytes of X'00'
unzip -l samples/m2/mf/CardDemo_runtime.zip  # Micro Focus runtime catalog, CSD, XA switch modules
cat .gitignore
# how the "not run / not called" programs are started
rg -n -i 'CBPAUP0C|DBUNLDGS|PAUDBLOD|PAUDBUNL|COBTUPDT|CBTRN01C' --glob '!*.cbl' --glob '!*.CBL' -g '!scripts/markers/*'
rg -n 'CBTRN01C' .
# dynamic-call markers
sed -n '289,292p' app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL
sed -n '304,310p' app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL
# services and utilities
rg -n 'COBDATFT|MVSWAIT|CEEDAYS' --glob '*.{cbl,CBL}'
rg -n -A4 'WRITEQ|INQUIRE' --glob '*.{cbl,CBL}'
rg -n -i -B2 -A6 'PGM=SDSF' app/jcl/CLOSEFIL.jcl
sed -n 20,45p app/jcl/FTPJCL.JCL
rg -n -i 'NUMBERED|NONINDEXED' . -g '*.{jcl,JCL}'
rg -n -i 'GENERATIONDATAGROUP|\(\+1\)|\(0\)' -g '*.{jcl,JCL,prc}' . | wc -l     # 38
rg -n 'DSNTEP4|DSNTIAUL|DSNTIAD' -g '*.{jcl,JCL}' .
rg -n -c 'DEFINE TRANSACTION' app/csd/CARDDEMO.CSD app/app-*/csd/*       # 18 + 2 + 2 + 3 = 25
rg -n -c 'DEFINE FILE' app/csd/CARDDEMO.CSD app/app-*/csd/*              # 8 (base CSD only)
rg -n -i 'DEFINE (TDQUEUE|TSMODEL|LIBRARY|MAPSET|DB2|MQCONN)' app/csd/CARDDEMO.CSD app/app-*/csd/*
# units of work in the optional modules
rg -n 'MQGMO-|MQPMO-|SYNCPOINT|LINK|XCTL' app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl \
   app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl app/app-vsam-mq/cbl/CODATE01.cbl
rg -n "CARD.DEMO|'.*\.QUEUE|QUEUE'" app/app-vsam-mq app/app-authorization-ims-db2-mq -g '*.{cbl,csd,md}'
# IMS and scheduler
rg -n 'ACCESS=|DBD +NAME|SEGM +NAME|LCHILD|XDFLD' app/app-authorization-ims-db2-mq/ims
rg -n 'PCB +TYPE|PROCOPT' app/app-authorization-ims-db2-mq/ims/*.{psb,PSB}
grep -o -i 'JOBNAME="[A-Z0-9]*"' app/scheduler/CardDemo.controlm | sort -u
```

Environment checks for step 2:

```bash
command -v codex && codex --version     # codex-cli 0.172.0
docker version --format '{{.Server.Version}}'   # 29.9.2
command -v rg; python3 --version        # ripgrep present; Python 3.15.2
```

## Step 3: collaterals

```bash
python3 -c "import yaml"                         # ModuleNotFoundError: PyYAML missing
python3 -m venv .venv && .venv/bin/pip install -q pyyaml     # PyYAML 6.0.4 into experiment-03/.venv (git-ignored)
cd collaterals/legacyscan
../../.venv/bin/python -m unittest discover -s tests -v > ../../pre-analysis/collaterals/legacyscan/unittest.log 2>&1
../../.venv/bin/python -m legacyscan all --repo ../../legacy --config configs/carddemo.yaml \
    --out ../../pre-analysis/collaterals/legacyscan/all > ../../pre-analysis/collaterals/legacyscan/all.log 2>&1
../../.venv/bin/python -m legacyscan golden --repo ../../legacy --config configs/carddemo.yaml \
    --out ../../pre-analysis/collaterals/legacyscan/golden-run > ../../pre-analysis/collaterals/legacyscan/golden.log 2>&1
cd ../..
rg -n -A3 'DEFINE TRANSACTION' legacy/app/app-authorization-ims-db2-mq/csd/CRDDEMO2.csd
rg -n 'COCRDSEC' legacy
```
Findings: `pre-analysis/collaterals/legacyscan/RESULT.md`.

## Step 4: semantics to preserve (run with `cd legacy`)

```bash
G='*.{cbl,CBL,cpy,CPY}'
for p in 'ON SIZE ERROR' '\bROUNDED\b' 'COMP-3' 'REDEFINES' 'OCCURS .*DEPENDING' '\bOCCURS\b' 'RECORDING MODE' \
  'READ.*\bUPDATE\b|^\s+UPDATE\s*$' 'HANDLE ABEND' '\bALTER\b' 'SET ADDRESS OF|POINTER' 'FUNCTION ' 'INSPECT ' \
  'EXEC SQL +DECLARE|DECLARE .* CURSOR' 'WITH HOLD|FOR UPDATE'; do
  printf '%-40s %s\n' "$p" "$(rg -n -i -e "$p" -g "$G" . | wc -l | tr -d ' ')"; done
# -> ON SIZE ERROR 0; ROUNDED 0; COMP-3 49 (lines, incl. comments/copybooks); REDEFINES 740; OCCURS..DEPENDING 21;
#    OCCURS 51; RECORDING MODE 10; READ..UPDATE 9 (6 files); HANDLE ABEND 10; ALTER 5; SET ADDRESS OF|POINTER 10;
#    FUNCTION 292; INSPECT 21; DECLARE CURSOR 2; WITH HOLD|FOR UPDATE 8
rg -n -i 'SORT FIELDS|ALTSEQ|INCLUDE COND|OUTREC|SUM FIELDS' -g '*.{jcl,JCL,ctl,prc}' .
rg -n -i '\bALTER\b|SET ADDRESS OF' -g '*.{cbl,CBL}' .
rg -n -i 'OCCURS .*DEPENDING' -g '*.{cbl,CBL,cpy,CPY}' .
rg -n -i 'SYMNAMES' -g '*.{jcl,JCL,prc}' .
rg -l -i 'READ.*\bUPDATE\b|^\s+UPDATE\s*$' -g '*.{cbl,CBL}' .
rg -n 'NAME\(' app/jcl/ESDSRRDS.jcl
rg -n 'DFSURGU0|DFSRRC00' -g '*.{jcl,JCL}' .
rg -n -i 'INTRDR|JOBS' app/csd/CARDDEMO.CSD
rg -c 'DFHMDF' app/bms/*.bms app/app-*/bms/*.bms | awk -F: '{s+=$2} END {print s}'   # 1166 map fields
sed -n 20,40p app/jcl/TXT2PDF1.JCL
```

```bash
# comparator, positive and negative test (from collaterals/legacyscan)
E=../../pre-analysis/collaterals/legacyscan; G=$E/golden-run/golden/CBACT02C
cp $E/all/deps.json $E/golden-run/deps.json
../../.venv/bin/python -m legacyscan characterize --repo ../../legacy --config configs/carddemo.yaml --out $E/golden-run --golden-dir $G --actual $G/expected.stdout   # exit 0 EQUAL
sed 's/Aniya Von/Aniya VoX/' $G/expected.stdout > $E/altered.stdout
../../.venv/bin/python -m legacyscan characterize --repo ../../legacy --config configs/carddemo.yaml --out $E/golden-run --golden-dir $G --actual $E/altered.stdout     # exit 1, 1 difference
rg -n -i 'COPY +\w+ +REPLACING|REPLACING ==' -g '*.{cbl,CBL,cpy,CPY}' legacy     # COACTUPC.cbl:3208.. COPY CSSETATY REPLACING
rg -c -i 'EXEC SQL +INCLUDE' -g '*.{cbl,CBL}' legacy
rg -n -i 'UNIQUEKEY|NONUNIQUEKEY|UPGRADE' legacy/app/jcl/CARDFILE.jcl legacy/app/jcl/XREFFILE.jcl legacy/app/jcl/TRANIDX.jcl  # all 3 AIX NONUNIQUEKEY UPGRADE
```

## Step 10: adversarial review

```bash
codex exec -s read-only -o pre-analysis/review/review-1.md "$(cat pre-analysis/review/prompt.md)" < /dev/null \
  > pre-analysis/review/review-1.log 2>&1
```

## Step 10: verification of the reviewer's findings (by the author)

```bash
# 1: CICS verbs across lines, from legacyscan deps.json (240) vs inventory.py (207, single-line scan)
python3 -c "import json,collections;d=json.load(open('pre-analysis/collaterals/legacyscan/all/deps.json'));c=collections.Counter(x['verb'] for v in d['programs'].values() for x in v.get('cics',[]));print(sum(c.values()),c.most_common())"
cd legacy
rg -n DFHCOMMAREA . | wc -l                                            # 51
xxd -s 336 app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT            # ends F0F0F0F0F0F1F0F0
rg -n -i 'WITH HOLD|FOR UPDATE' -g '*.{cbl,CBL,cpy,CPY}' .            # comments and messages only
sed -n 18,26p app/jcl/WAITSTEP.jcl; sed -n 30,38p app/cbl/COBSWAIT.cbl # SYSIN, centiseconds
sed -n 1,12p app/csd/CARDDEMO.CSD                                      # RECOVERY(NONE) READINTEG(UNCOMMITTED)
sed -n 155,162p app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl      # checkpoint frequency
sed -n 37p app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd           # PAUT9CTS,SEQ,U
grep -c '<JOB ' app/scheduler/CardDemo.controlm                         # 15
rg -n -i 'INTRDR' -g '*.{jcl,JCL}' .                                   # INTRDRJ1 -> INTRDRJ2
sed -n 443,456p app/cbl/COBIL00C.cbl                                   # STARTBR without GTEQ, NOTFND branch
sed -n 130,136p app/cbl/COSGN00C.cbl                                   # UPPER-CASE user id and password
cd ../collaterals/legacyscan
# 22: comparator compare() on the CBACT02C fixture: appended text -> [], FILLER byte changed -> [] (both "equal")
sed -n 64,95p legacyscan/golden.py; sed -n 10,17p legacyscan/extractors/controlm.py
cd ../..
# 17: image tags resolved to digests (registry manifests only, nothing pulled)
for t in postgres:18.7-trixie apache/artemis:2.57.0 eclipse-temurin:25.0.5.1_2-jre-noble eclipse-temurin:25.0.5.1_2-jdk-noble \
  maven:3.10.2-eclipse-temurin-25-noble node:26.13.1-trixie-slim nginxinc/nginx-unprivileged:1.30.6-alpine \
  sonarqube:26.11.0.134175-community debian:trixie-slim python:3.15.2-slim-trixie; do
  docker buildx imagetools inspect "$t" | awk '/^Digest:/{print $2}'; done      # -> pre-analysis/image-digests.txt
```
