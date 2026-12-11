# Data: report

*2026-11-29. Inputs: `bounded-contexts/` (verify passed: `contexts.json matches the cards and the decisions`),
`program-cards/`, `destination/` (foundation report of 2026-11-28/29 and its addendum), `decision-log.md` (rows
read up to M24, C10, S16, F18). Decisions taken in this run: D1-D19.*

## 1. What was produced

| Output | Content |
|---|---|
| `data/layouts.json` | 525 records (87 from copybooks, 438 from programs), 10,580 fields. **Compiler check**: 86 copybook records compared with GnuCOBOL's `LENGTH OF`, **0 different**; 1 copybook not compiled on its own (`CUSTREC`, D1) |
| `data/stores.json` | 35 data entities: 32 files, 2 DB2 tables, 1 hierarchical database. Files: 31 with a layout (23 field layouts, 8 `text`), 12 with sample data, 12 keyed; **1 open** (`PAUTDB.CHILD.FILEO`, D5) |
| `data/decisions.json` | 18 store decisions, each with its reason and source lines |
| `data/data-check.json` | 12 samples decoded: 11 regular, 1 irregular by fact (the transaction master's record of low values, D12, D15) |
| `data/screens.json` | 21 map sets, 21 maps, 1,166 fields (585 named, 164 input); the two counts agree |
| `data/tables.json` + `V2__keyed_files.sql` | 12 tables, 90 columns, in 5 schemas; 0 keyed files not generated |
| `V3__legacy_sql_tables.sql` | 3 DB2 tables copied from their DDL (D14) |
| `V4__keyed_files_irregular_data.sql` | `filler_bytes` on 10 tables (D16); 3 columns of the transaction master nullable (D15) |
| `destination/loader` | `TableMap`, `RecordCodec`, `KeyedFileLoader`, `LoaderApplication` (`load`, `unload`), `RoundTripIT` (14 tests); in the shared core `ColumnText` and its test |

Last line printed by each script:

```
layouts: 525 records (87 from copybooks), 10580 fields; 1 records with redefinitions that change how bytes are read; 47 records flagged; 8 problems -> data/layouts.json
compare: 86 records compared with the compiler, 0 different; 1 copybooks not compiled on their own: CUSTREC
stores: 35 entities, 32 files: 31 with a layout, 12 with sample data, 1 with something open -> data/stores.json
check: 12 samples checked, 1 failed; 20 files have no sample data in the legacy
screens: 21 members, 21 map sets, 21 maps, 1166 fields (585 named, 164 input); 0 members with a problem -> data/screens.json
schema: 12 tables, 90 columns, in 5 schemas; 0 keyed files not generated -> destination/loader/src/main/resources/db/migration/V2__keyed_files.sql, data/tables.json
```

**Problems and flags of the layouts, left alone, and why.** The 8 "copybook not found" are system copybooks
(`CMQGMOV`, `CMQMDV`, `CMQODV`, `CMQPMOV`, `CMQTML`, `CMQV` of IBM MQ; `DFHAID`, `DFHBMSCA` of CICS): they describe
working storage of MQ and CICS programs, never a data file. The 47 flagged records are all program records (no
copybook record is flagged), and none is the layout of a store: 23 with `OCCURS DEPENDING ON`, 24 with an item
without picture (index, pointer), 21 tables too large to expand (some records carry more than one flag). The one
record whose redefinitions change how bytes are read is `CVEXPORT:EXPORT-RECORD`: handled by a discriminator (D7).

## 2. What had to be decided

| Store | What was open | Decided | Log |
|---|---|---|---|
| `ACCTDATA.ARRYPS`, `ACCTDATA.PSCOMP` | layout | the FD records of CBACT01C (COMP-3 inside) | D2 |
| `ACCTDATA.VBPS` | layout | text (variable, two records told apart by length) | D2 |
| `STATEMNT.PS`, `STATEMNT.HTML` | layout | text | D3 |
| `TRXFL.VSAM.KSDS` | layout | `COSTM01:TRNX-RECORD` | D4 |
| `PAUTDB.ROOT.FILEO` | layout | `CIPAUSMY` | D5 |
| `PAUTDB.CHILD.FILEO` | layout | **left open**: packed key + CIPAUDTY in an X(200), a composition the script cannot describe | D5 |
| 4 `*.IMPORT` files and `CARDOUT` | layout | the copybooks in the FDs of CBIMPORT | D6 |
| `IMPORT.ERRORS` | layout | text | D6 |
| `EXPORT.DATA` | discriminator; also sample, key, columns | `EXPORT-REC-TYPE`; `EXPORT.DATA.PS`; key at 27 (the program's), not 28 (the cluster's); variant area as bytea | D7 |
| `INPFILE` | layout | text | D8 |
| `DALYREJS(+1)` | layout | text | D9 |
| `DATEPARM`, `TRANREPT(+1)` | layout | text | D10 |
| `TRANSACT.VSAM.KSDS` | (not open; sample is a record of low values) | kept as the job loads it, carried by D15 and D16 | D12 |

Outside the stores: the `CUSTREC` defect (D1), the unused data files (D11), the IMS database (D13), the DB2
tables (D14), the loader's shape and the unload order (D17, D18), the planted defect of the round trip (D19).

**What the data check found.** All 11 keyed samples have unique keys in ascending EBCDIC byte order; for the 10 with
character or zoned keys the order is the same in ASCII (`key_order_same_in_ascii`; for `EXPORT.DATA` the flag is
false only because its key is binary, which a character translation does not apply to). Every signed zoned field
has sign C (352 fields), every unsigned one sign F, so the codec writes them back as they are. Two irregular facts:

- the **transaction master's only sample record** (`DALYTRAN.PS.INIT`, loaded by `TRANFILE.jcl:70-74`) is X'00' in
  every field except the last 8 bytes of its FILLER (`00000100`): 3 numeric fields not a number (`TRAN-CAT-CD`,
  `TRAN-AMT`, `TRAN-MERCHANT-ID`), 11 character fields not text. Not repaired: text columns hold U+2400 for
  X'00', the numeric columns NULL (D15); the check keeps exiting 1 on this file, which is the fact it reports;
- `EXPORT.DATA`: X'00' in `EXP-ACCT-ADDR-ZIP` and `EXP-ACCT-GROUP-ID` of 2 account records, inside the variant
  area that the table keeps as bytes (D7): nothing else to decide.

## 3. Round trip, and what is not there

| File (sample) | Table | Records | Rows loaded | Unload identical |
|---|---|---|---|---|
| `ACCTDATA.PS` | `accounts.acctdata` | 50 | 50 | yes |
| `CUSTDATA.PS` | `accounts.custdata` | 50 | 50 | yes |
| `CARDDATA.PS` | `cards.carddata` | 50 | 50 | yes |
| `CARDXREF.PS` | `cards.cardxref` | 50 | 50 | yes |
| `EXPORT.DATA.PS` | `export_import.export` | 500 | 500 | yes |
| `DISCGRP.PS` | `transactions.discgrp` | 51 | 51 | yes |
| `TCATBALF.PS` | `transactions.tcatbalf` | 50 | 50 | yes |
| `TRANCATG.PS` | `transactions.trancatg` | 18 | 18 | yes |
| `DALYTRAN.PS.INIT` | `transactions.transact` | 1 | 1 | yes |
| `TRANTYPE.PS` | `transactions.trantype` | 7 | 7 | yes |
| `USRSEC.PS` | `users.usrsec` | 10 | 10 | yes |

11 of 11 tables with a sample round-trip, against PostgreSQL 18.7 in the test service (`RoundTripIT`), and again
from the running stack of `docker compose up` for two of them (section 4). The twelfth sample, `DALYTRAN.PS`
(300 records), is a sequential input file: it stays a file, has no table, and is covered by the data check only.
What the FILLER held in the samples (D16): spaces in `acctdata`, `custdata`, `carddata`, `cardxref` (and the
daily file); character zeros in `discgrp`, `tcatbalf`, `trancatg`, `trantype`; low values and `00000100` in
`transact`. The unloader writes back the bytes kept in `filler_bytes`; `export` and `usrsec` have no FILLER.

**Each check failed once on a planted defect** (in copies in the session's scratch folder, never in `legacy/`):

| Check | Planted defect | Result | Evidence |
|---|---|---|---|
| data check (`stores.py check`) | `ACCTDATA.PS` record 2, a digit of `ACCT-ID` X'F0' changed to X'C1' | exit 1: `FAIL numeric fields with bytes that are not a number: ACCT-ID; keys are not in ascending EBCDIC byte order` | `data/evidence/planted-data-check.log` |
| comparison with the compiler | `CVACT01Y:ACCOUNT-RECORD` length 300 changed to 301 in a copy of `layouts.json` | exit 1: `DIFFERENT CVACT01Y:ACCOUNT-RECORD: layouts 301 bytes, compiler 300` | `data/evidence/planted-compiler-compare.log` |
| round trip (`RoundTripIT`, whole suite, legacy mounted from the copy) | `DISCGRP.PS` record 1, sign of `DIS-INT-RATE` C changed to F (D19) | exit 1: only case 6 (`transactions.discgrp`) failed, unload differs at that byte | `data/evidence/planted-round-trip.log` |

The same kind of defect is a permanent test (`a_byte_changed_in_a_copy_of_a_sample_is_caught`, on `ACCTDATA`).
What the round trip cannot catch, by construction: a changed character in a text field is different data and
round-trips correctly (D19).

**What is missing.**

- **Files without sample data** (20): the three outputs of CBACT01C, the two statement files, `TRXFL` (built by a
  sort from the transaction master), the two IMS unload files, the six outputs of CBIMPORT, `INPFILE`, the reject
  file, `DATEPARM`, the report, `SYSTRAN(+1)`, `TRANSACT.DALY(+1)`. All are written by a program or a job step, so
  their reference is what the legacy run produces (next step), except `INPFILE` and `DATEPARM`, which are inputs
  nobody ships: a case must write them.
- **Keyed file without sample**: `accounts.trxfl`, table generated, nothing to load.
- **Not generated as tables**: none of the keyed files. The **IMS database** waits for its own step (D13); the DB2
  tables have no file sample and their INSERTed rows are not loaded (D14).
- **Left open**: the layout of `PAUTDB.CHILD.FILEO` (D5).
- **Defects in the inputs**: the stores miss `TRANSACTION_TYPE_CATEGORY`, which no program reads but whose foreign
  key COTRTUPC depends on (D14); `CBEXPORT.jcl:32` defines the export cluster's key one byte off the programs'
  RECORD KEY (D7), a legacy defect to check when the references step runs CBEXPORT/CBIMPORT.
- **Defect in the method's tools** (not changed in this run): `layouts.py` expands tabs to 8 columns and gives a
  12-byte `CUSTREC` without saying so; the compiler check reports it only as "not compiled" (D1). Suggested fix:
  flag a data description cut at column 72, or expand tabs to the width the source was written with.
- **For the next steps**: the PostgreSQL implementation of `KeyedFile` must use `ColumnText` and the NULL rule of
  D15, and must not take key order from SQL: the generated columns are `COLLATE "C"`, code-point order, which is
  not EBCDIC order in general (it happens to agree on every key of these samples). The unloader sorts in memory
  (D18). `prove_checks.py` on a copy of `destination/` alone now needs `LEGACY_HOST_DIR` pointing at the legacy, or
  `RoundTripIT` fails in the baseline (not run in this step).

## 4. Commands

The clean-state run, `data/evidence/clean-run.sh` (output: `data/evidence/clean-run.log`), from `experiment-03/`:

| Command | Last line | Time |
|---|---|---|
| `docker compose --profile '*' down -v --remove-orphans`, then every `target/` removed (in `destination/`) | `target directories left: 0`, `volumes carddemo_*: 0` | 1 s |
| `docker compose build --no-cache` | `Image carddemo-loader:local Built` (online, ui too) | 28 s |
| `docker compose up -d --wait` | exit 0; loader `Exited (0)`, postgres, artemis, online, ui `healthy` | 24 s |
| `docker compose run --rm -v .../data/evidence/unload:/out loader unload transactions.transact /out/transact.unl` (and `accounts.acctdata`) | exit 0 | 2 s, 1 s |
| `cmp` of both unloads with `DALYTRAN.PS.INIT` and `ACCTDATA.PS` | `unloads from the running stack identical to the legacy files` | 0 s |
| `docker compose --profile test run --rm -T test` | `BUILD SUCCESS` (shared-core 128, loader 15 integration tests of which `RoundTripIT` 14, online 2, batch 1, architecture 8) | 52 s |
| `./conformance/check.sh` | `conformance: 21 rules checked, 0 failed, 1 not applicable yet` | 39 s |
| `partition.py --cards program-cards --out bounded-contexts --decisions bounded-contexts/decisions.json --verify` | `verify: contexts.json matches the cards and the decisions` | 0 s |
| `stores.py build ... --decisions data/decisions.json --verify` | `verify: stores.json matches the inputs and the decisions` | 0 s |
| `schema.py ... --sql destination/loader/src/main/resources/db/migration/V2__keyed_files.sql --map data/tables.json --verify` | `verify: tables match the stores and the layouts` | 0 s |
| `cmp data/tables.json destination/loader/src/main/resources/tables.json` | `packaged tables.json identical to data/tables.json` | 0 s |
| `stores.py check ...` | `check: 12 samples checked, 1 failed; ...`, exit 1: the low-values record of the transaction master (section 2, D15) | 0 s |

The script keeps only the last lines of each command, which cut the loader's own lines from the `up` step; the first
load was repeated alone on a fresh volume (`docker compose run --rm -T loader load` after `down -v`,
`data/evidence/first-load.log`): 11 tables loaded with the counts of section 3, `accounts.trxfl: no sample data in
the legacy`, exit 0; a second `load` reports `already holds 50 rows, left as it is`. The stack was then stopped
(`docker compose down -v`).

**Built or downloaded**: nothing downloaded; the project images were rebuilt from the BuildKit cache and the volume
`carddemo_m2` of the foundation (`data/commands.md`). Remove: `cd destination && docker compose --profile '*' down -v`
for containers and volumes; images as in `foundation/REPORT.md` section 4. The planted copies were in the
session's scratch folder, outside this folder.

**Rerun the step's scripts** (from `experiment-03/`, `S=.claude/skills/data-2-java/scripts`):

```bash
python3 $S/layouts.py --legacy legacy --out data/layouts.json
python3 $S/layouts.py --legacy legacy --out data/layouts.json --compare-with-compiler carddemo-cobol-reference:local
python3 $S/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json --cards program-cards \
    --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json
python3 $S/stores.py check --legacy legacy --stores data/stores.json --layouts data/layouts.json --out data/data-check.json
python3 $S/screens.py --legacy legacy --out data/screens.json
python3 $S/schema.py --stores data/stores.json --layouts data/layouts.json \
    --sql destination/loader/src/main/resources/db/migration/V2__keyed_files.sql --map data/tables.json
cp data/tables.json destination/loader/src/main/resources/tables.json
```
