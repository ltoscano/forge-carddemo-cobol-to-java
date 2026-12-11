# Commands run during the program-cards step

All commands run from `experiment-03/` unless a `cd` is shown. `legacy/` was never written. Nothing was installed:
the `.venv/` with PyYAML 6.0.4 was created by the pre-analysis (`pre-analysis/commands.md`, step 3).

## Step 2: independent census

```bash
python3 tools/inventory.py legacy --out program-cards/evidence/inventory.json
# -> inventory: 329 files; COBOL programs 44 {'batch': 11, 'batch-not-run-by-any-jcl': 2, 'online': 25,
#    'subprogram': 2, 'subprogram-not-called-in-tree': 4}; JCL 61; unknown extensions 7; unreadable 0
python3 -c "import json;d=json.load(open('program-cards/evidence/inventory.json'));print(sum(d['totals']['exec_cics_by_verb'].values()))"   # 240
```

## Step 3: extraction (rerun identically after every extractor change)

Configuration: `program-cards/evidence/legacyscan-config.yaml` (all four modules plus `samples/` in scope).

```bash
rm -rf program-cards/evidence/facts
(cd collaterals/legacyscan && ../../.venv/bin/python -m legacyscan scan --repo ../../legacy \
    --config ../../program-cards/evidence/legacyscan-config.yaml --out ../../program-cards/evidence/facts)
python3 -c "import json;d=json.load(open('program-cards/evidence/facts/deps.json'));print(len(d['programs']),len(d['jcl']),len(d['csd_transactions']),len(d['csd_files']),repr(d['commit']),len(d['scheduler_jobs']))"
# first run:  44 61 22 8 '67ee18dc...' (commit of the enclosing repository) 9
# final run:  44 61 25 8 ''  15
```

## Steps 4 and 5: build and check (rerun after every change)

```bash
S=.claude/skills/program-cards/scripts
rm -rf program-cards/cards
python3 $S/build_cards.py --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --out program-cards --notes program-cards/notes
python3 $S/check_cards.py --cards program-cards --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --legacy legacy \
    --accepted program-cards/accepted-differences.json --out program-cards/reconciliation.json
# first run: cards: 44 programs; graph 206 nodes, 578 edges; 30 unresolved items
#            check: 44 cards, 543 evidence references checked; failures 11 {'copybooks': 9, 'static-calls': 1, 'transactions': 1}
# final run: cards: 44 programs; graph 221 nodes, 607 edges; 15 unresolved items
#            check: 44 cards, 564 evidence references checked; failures 0 ; accepted differences 0
```

Source lines read to decide each cause (step 5):

```bash
cd legacy
rg -n 'CSSTRPFY|CSUTLDWY' app/cbl/COACTUPC.cbl                       # COPY 'CSUTLDWY' (166), COPY 'CSSTRPFY' (4199)
rg -n 'SQLCA|DCLTRTYP|AUTHFRDS|CSDB2R' app/app-transaction-type-db2/cbl/COTRTLIC.cbl app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl
rg -n 'CEEDAYS' app/cbl/CSUTLDTC.cbl                                  # 116: CALL "CEEDAYS"
rg -n -B1 -A3 'DEFINE TRANSACTION' app/app-*/csd/*                    # CRDDEMO2/CRDDEMOD: DEFINE in column 1
rg -n 'CALL +(FAIL|TO|FAILED)\b' app/app-authorization-ims-db2-mq/cbl/   # all inside DISPLAY literals
rg -n -A6 'DD +\*' app/app-transaction-type-db2/jcl/MNTTRDB2.jcl      # SYSTSIN: RUN PROGRAM(COBTUPDT)
rg -n 'PARM=' app/app-authorization-ims-db2-mq/jcl/*.{jcl,JCL}        # DFSRRC00 PARMs
sed -n 87,92p app/jcl/CREASTMT.JCL | cat -e                            # comment text after the continuation comma (90)
rg -n -i '\bDSNAME=' -g '*.{jcl,JCL,prc,PRC}' .                       # 6 lines in samples/
git -C . rev-parse --show-toplevel                                     # the enclosing repository, not legacy/
cd ..
```

## Step 5: extractor tests

```bash
cd collaterals/legacyscan
../../.venv/bin/python -m unittest discover -s tests -v     # final: Ran 12 tests ... OK (3 existing + 9 new)
# the new tests against a copy of the extractor taken before the changes (scratch directory, outside this folder):
cp -r legacyscan <scratch>/legacyscan-before                # taken before the first change
mkdir -p <scratch>/oldtool/tests && cp -r <scratch>/legacyscan-before <scratch>/oldtool/legacyscan
cp tests/test_extractors.py <scratch>/oldtool/tests/ && (cd <scratch>/oldtool && <experiment-03>/.venv/bin/python -m unittest tests.test_extractors)
# -> Ran 9 tests, FAILED (failures=7, errors=2): every new test fails on the old extractor
cd ../..
```

The diff of the extractor code is `program-cards/evidence/extractor-changes.diff` (from the pre-change copy). The schema
document `collaterals/legacyscan/schemas/deps.md` was also updated; it was not copied before the change, so it is not
in the diff.

## Step 6: can the check fail?

```bash
python3 $S/mutation_test.py --cards program-cards --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --legacy legacy --accepted program-cards/accepted-differences.json
# -> mutation test: 6 of 6 alterations caught
# a content alteration the mutation test does not try: copy the cards, empty COACTUPC outputs.data (ACCTDAT,
# CUSTDAT) and add a false SQL DELETE on NO_SUCH_TABLE, then run check_cards.py on the copy
cp -r program-cards <scratch>/mut
python3 -c "import json,sys;p=sys.argv[1]+'/cards/COACTUPC.json';c=json.load(open(p));c['outputs']['data']=[];c['outputs']['sql']=[{'verb':'DELETE','table':'NO_SUCH_TABLE','evidence':{'at':'app/cbl/COACTUPC.cbl:1','expect':'SQL'}}];json.dump(c,open(p,'w'))" <scratch>/mut
python3 $S/check_cards.py --cards <scratch>/mut --deps program-cards/evidence/facts/deps.json \
    --inventory program-cards/evidence/inventory.json --legacy legacy --accepted program-cards/accepted-differences.json
# -> failures 0, exit 0: the altered card is accepted
```

## Step 7: notes

```bash
cd legacy
rg -n 'ASSIGN TO' app/cbl/CBSTM03B.CBL app/cbl/CBTRN01C.cbl
rg -n "CALL 'CBSTM03B'" app/cbl/CBSTM03A.CBL
rg -n 'CBSTM03A|TRNXFILE|XREFFILE|CUSTFILE|ACCTFILE' app/jcl/CREASTMT.JCL
rg -n -i CBTRN01C . | grep -v app/cbl/CBTRN01C.cbl | wc -l              # 0
sed -n 28,45p app/jcl/POSTTRAN.jcl
cd ..
```

Then build and check again (commands of steps 4 and 5).

## Step 8: observations

Computed from the cards with a short inline Python script (stores with several writers, mixed online/batch writers,
stores not resolved to a dataset, programs nothing starts, programs that touch no data). Its output is copied into
section 3 of `REPORT.md`. The same facts can be read from `data-stores.md` and `index.md`.
