# References: report

*2026-11-29. Inputs: `data/` (`stores.py build ... --verify` passed), `program-cards/`, `decision-log.md`
(read up to D19). Reference image `carddemo-cobol-reference:local` (GnuCOBOL 3.2.0, Debian package 3.2-3),
options `-std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -ftraceall` (F10). Decisions taken
in this run: R1 to R15.*

## 1. What was recorded

35 cases for 8 programs: 7 made of legacy data, 28 constructed. Every case compiled, ended with the expected
status, and its two runs were identical (apart from the bytes declared volatile, R8).

| Program | Legacy-data cases | Constructed cases | Exit status (legacy / constructed) | Files written by the program (legacy data) | Statements: all / legacy data / only constructed / explained |
|---|---:|---:|---|---|---|
| CBACT01C | 1 | 1 | 0 / 99 | OUTFILE 50, ARRYFILE 50, VBRCFILE 100 records (R6) | 190 / 130 / 14 / 46 |
| CBACT02C | 1 | 1 | 0 / 99 | none (sysout only) | 63 / 34 / 14 / 15 |
| CBACT03C | 1 | 1 | 0 / 99 | none (sysout only) | 64 / 35 / 14 / 15 |
| CBCUS01C | 1 | 1 | 0 / 99 | none (sysout only) | 64 / 35 / 14 / 15 |
| CBTRN01C | 1 (S6 contract) | 7 | 0 / 0, 99 | none (sysout only) | 216 / 131 / 45 / 40 |
| CBTRN02C | 1 | 6 | 4 / 4, 99 | TRANFILE 262, DALYREJS 38, ACCTFILE 50, TCATBALF 100 | 339 / 226 / 41 / 72 |
| CBTRN03C | 0 (no sample, R12) | 11 | - / 0, 99 | TRANREPT (constructed chain) | 315 / 0 / 259 / 56 |
| COBSWAIT | 1 | 0 | 0 / - | none (sysout only) | 4 / 3 / 0 / 1 |
| **Total** | **7** | **28** | | | **1255 / 594 (47%) / 401 (32%) / 260 (21%)** |

Last line of `run --all`: `run: 35 cases, 35 ok, 0 failed`. Last line of `coverage` (exit 0):
`coverage: 8 sources with a reference; 1255 statements, 594 run by legacy data, 401 only by constructed cases,
260 not run; 11 programs without a reference by execution; 0 statements or programs with no reason given`.

The constructed cases reach: a missing input dataset for each program (20 cases, status 35, error display,
abend); the three rejection reasons the shipped data never gives (100, 101, 103: the 38 shipped rejections are
all 102, overlimit); a duplicated transaction id (status 22 on the master, abend after the account and the
category balance of that transaction were already rewritten); for CBTRN03C, an empty DATEPARM, a transaction
outside the dates, and an unknown card, type and category (status 23, abend).

**Clock** (R7): `COB_CURRENT_DATE=2022/06/10 23:00:00` for CBTRN02C, the evening of the day all 300 daily
transactions were taken (`DALYTRAN-ORIG-TS` 2022-06-10 19:27:53), inside the report range of TRANREPT, so that
the report chain finds the posted transactions. No other program that reads the clock has a case.

What the runs show about the legacy, recorded as it is: CBACT03C and CBCUS01C print each record twice
(`DISPLAY` at lines 78 and 96); CBTRN01C looks up the last transaction twice at end of file; CBTRN03C leaves its
reading loop at the first transaction outside the dates (`NEXT SENTENCE`, line 177) and then writes no totals;
CBACT01C does not close its three outputs (the runtime closes them at `STOP RUN`, with a warning); CBTRN02C
creates 50 category-balance records for type 03 category 0001, which the shipped file lacks.

## 2. What had to be decided

**Stubs** (`references/stubs/`, each with its source and limits in its header):

| Routine | Written from | What it does not do | Log |
|---|---|---|---|
| CEE3ABD | IBM's description of the LE service (two fullwords: code, timing) | no dump, no abend in a job log; the runtime closes files, z/OS would not with timing 0. Prints code and timing, exit status 99 | R2 |
| COBDATFT | `legacy/app/asm/COBDATFT.asm` | the 20-byte `CLC` against the literal pool (type '1', no caller) and the 25 bytes of literal pool after `INVALID INPUT` | R3 |
| MVSWAIT | `legacy/app/asm/MVSWAIT.asm` | does not wait; prints the delay it received (a line the original does not write) | R3 |

`CEEDAYS` has no stub: its only caller, CSUTLDTC, has no case (R4).

**Volatile field** (R8): `TRAN-PROC-TS` hundredths, offset 324 length 2 of the transaction master written by
CBTRN02C; declared in its three cases that write the master.

**Files the script does not handle**: EXPFILE of CBEXPORT and CBIMPORT (key not in the record): the programs
do not compile anyway (R4). `VBRCFILE` of CBACT01C, variable length, not flagged by the plan: kept with a note
in the case (R6).

**Class reasons** (`"*"` of `not-covered.json`, R9): failed READ, CLOSE and sequential WRITE; the
`MOVE 12 TO APPL-RESULT` line that goes with them; the branch of the status display for a status that is not
numeric or begins with 9; `STOP RUN`, never named by the trace (R10). Reasons by lines: failed OPEN OUTPUT
(CBACT01C, CBTRN02C, CBTRN03C), a WRITE after the key was found missing and two REWRITEs after a read
(CBTRN02C), CBTRN03C's error branches (its gaps start with statements run by other cases, so a class reason
cannot reach them), and `NEXT SENTENCE` (R10).

**Unexpected statuses or messages**: none unexplained. CBTRN02C ends with 4 on the shipped data (38
rejections); every constructed case ended with the status written in it before it ran. CBACT04C did not
compile in the run (a main program with `USING`): that became R5.

## 3. What has no reference by execution, and the limits of what has

**Batch programs without a case** (11 of 19; the reasons are in `missing-coverage.md`):

| Program | Reason | Log |
|---|---|---|
| CBACT04C | job PARM through `PROCEDURE DIVISION USING`: the reference compiler refuses it as a main program and the runner cannot add a driver (tool defect) | R5 |
| CBEXPORT, CBIMPORT | do not compile: `RECORD KEY` names a working-storage field, not a field of the file's record | R4 |
| CBSTM03A | reads z/OS control blocks from address 0; copybook CUSTREC does not compile (tabs, D1) | R4 |
| CBSTM03B | subprogram called only by CBSTM03A | R4 |
| CSUTLDTC | subprogram called only by online programs; its result is CEEDAYS's | R4 |
| CBPAUP0C, DBUNLDGS, PAUDBLOD, PAUDBUNL | IMS (`EXEC DLI` or calls to CBLTDLI) | plan |
| COBTUPDT | DB2 (`EXEC SQL`) | plan |

The 25 **online programs** (family `online` of the cards) are not run by this step (S9); their
tests will be derived from the source and labelled `not verified by execution`.

**Where the run here may differ from z/OS**:

- *Key order*: every keyed file read by a recorded program has keys of digits, the same order in EBCDIC and
  ASCII (`data/data-check.json`); the one file whose order differs, `EXPORT.DATA`, belongs to CBEXPORT and
  CBIMPORT, which have no case.
- *Clock*: fixed to the second (R7); the hundredths vary and are declared volatile (R8).
- *Abends*: status 99 of the stub, files closed by the runtime (R2); z/OS gives abend U999 and may lose the last
  buffered records of a sequential output.
- *Sorts done by utilities*: the SORT of TRANREPT is done by script, stable (R12).
- *Opening a loaded KSDS for output*: GnuCOBOL recreates it; z/OS is expected to refuse it (R11, not verified).
- *Variable-length records*: GnuCOBOL's prefix instead of an RDW (R6).
- *Arithmetic*: `-std=ibm` sets `arithmetic-osvs`; ARITH(COMPAT) is not verified (F10). The hand check below
  agrees with the recording.
- *Assembler routines*: replaced by stubs with declared limits (R3).

**Proofs of step 6**:

- *A changed byte*: in a scratch copy, byte 21 of the account master (record 1, `ACCT-CURR-BAL`, units of
  the integer part, X'F4' to X'F5', 194.00 to 195.00) was changed and `CBACT01C/readacct-step05` rerun: the
  hashes of all four outputs changed; in OUTFILE exactly one byte, offset 21.
- *A value worked out by hand*: CBTRN02C on the shipped data, account 00000000037, the only account with a
  single posted transaction (0000000614267358). `DALYTRAN-AMT` bytes `F0F0F0F0F0F0F1F3F2F8D8` = -132.88 (sign D
  in the last byte). Old `ACCT-CURR-BAL` `...F7F0C0` = 7.00. Lines 547-551: balance + amount = -125.88, and the
  amount is negative, so it goes to the cycle debit: 0.00 - 132.88 = -132.88; cycle credit unchanged. In the
  recorded ACCTFILE: balance `F0F0F0F0F0F0F0F1F2F5F8D8` (-125.88), cycle debit `...F1F3F2F8D8` (-132.88),
  cycle credit `...F0F0C0` (0.00). Equal.
- *Verbs never traced*: 21 verbs in the compiler's lists; STOP (COBSWAIT:40) and NEXT (CBTRN03C:177) are in
  no trace of the 35 cases. Their gaps are explained as a limit of the measurement (R10).

**Defects found**:

- *In the legacy*: CBEXPORT and CBIMPORT declare a record key outside the file's record (on top of D7: the
  cluster's key is one byte off); CBSTM03A's copybook does not compile (D1).
- *In the method's tools* (not changed during the run): `reference.py run` cannot pass a job PARM, although
  the plan flags `uses_parm` (R5, costs the interest program its reference); `reference.py plan` does not flag
  a variable-length file declared with a single record, and `run` translates the runtime's record prefixes
  with the data (R6); a class reason of `not-covered.json` is matched on the first statement of a gap, so a
  program with no legacy-data case (CBTRN03C) needs reasons by lines; `run --all` does not know that a
  constructed input made from another case's output (CBTRN03C from CBTRN02C) is stale when that case is rerun.

## 4. Commands

Every command, with its last line, is in `references/commands.md`. In short, from `experiment-03/`:

```bash
R=.claude/skills/legacy-references/scripts/reference.py
python3 .claude/skills/data-2-java/scripts/stores.py build ... --verify   # verify: stores.json matches the inputs and the decisions
python3 $R selftest --legacy legacy --stores data/stores.json --layouts data/layouts.json   # 12 samples ..., 0 different
python3 $R plan --legacy legacy --cards program-cards --stores data/stores.json --layouts data/layouts.json --out references
python3 $R run --legacy legacy --layouts data/layouts.json --out references --image carddemo-cobol-reference:local --all
#   run: 35 cases, 35 ok, 0 failed
python3 $R coverage --legacy legacy --out references
#   coverage: ... 0 statements or programs with no reason given
```

The scripts that make the constructed inputs are in their case folders and listed in `commands.md`. Nothing
was built or downloaded: the image was already there (to rebuild it:
`docker compose -f destination/compose.yaml --profile tools build cobol-reference`; to remove it:
`docker image rm carddemo-cobol-reference:local`). Duration and cost: `references/REPORT.md.metrics.json`.

## Addendum, 2026-11-29 (after the run, by the assistant)

The body above is as the run wrote it; its figures are those of the 35 cases of the run. After it, the four
tool defects of section 3 were fixed (`decision-log.md` M27) and CBACT04C got its reference (M28):

- **43 cases for 9 programs**: 9 made of legacy data, 34 constructed. `run --all`: `43 cases, 43 ok, 0 failed`.
  `coverage` (exit 0): `1549 statements, 786 run by legacy data, 442 only by constructed cases, 321 not run;
  10 programs without a reference by execution; 0 statements or programs with no reason given`.
- **CBACT04C**: 294 statements, 192 run by legacy data, 41 only by constructed cases, 61 explained. The case
  on the samples computes nothing (every category balance is zero); the case chained after the daily posting
  computes 49 interest amounts, one checked by hand (M28).
- **A defect of the legacy shown by execution**: the account of the last group of category balances is never
  rewritten with its interest (`CBACT04C.cbl:220` cannot run). A reference keeps it; the translation must too.
- `VBRCFILE` of CBACT01C is now kept as the runtime writes it (`as_is`), not translated with its prefixes.
- The five cases of CBTRN03C made from other cases' outputs are rebuilt by `--all` (`prepare`).

The generated `legacy-coverage.md` and `missing-coverage.md` are current; the table of section 1 is not.

