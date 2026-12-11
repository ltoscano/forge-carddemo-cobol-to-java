# shared core: what the reviews of #28 and #36 owed (CSUTLDTC and CEEDAYS moved out of transactions; the paragraph Z-GET-DB2-FORMAT-TIMESTAMP)

*Unit `shared-date-routines` · context `shared-core` · module `destination/shared-core` · stage 0, place 4 in its context*

## What to do

Two reviews owed something to the shared core (rows AUPR1 and IC-R2 in `decision-log.md`); the step that opened wave 13 made them one small unit, as NW10-1 did for two gaps (NW13-1). Provide (1) and (2), and nothing else: no program is translated here.

**(1) CSUTLDTC and CEEDAYS, moved out of `transactions`.** The agent of #28 (`prog-COACTUPC`) stopped before translating: COACTUPC copies `CSUTLDPY` (`legacy/app/cbl/COACTUPC.cbl:4232`), whose paragraph `EDIT-DATE-LE` calls CSUTLDTC (`legacy/app/cpy/CSUTLDPY.cpy:293`, performed through `EDIT-DATE-CCYYMMDD` at `COACTUPC.cbl:1480, 1492, 1505, 1536`), and the module `accounts` may reach neither `transactions`, where CSUTLDTC was translated, nor any context but its data providers (`destination/conformance/modules/modules.py`, allowed edges). The review decided a shared unit (decisions AUPR1 and AUPR2 in `decision-log.md`, review `issues/reviews/prog-COACTUPC.md`); it also returns to what `suggested-destination-stack.md` (row LE `CEEDAYS`) asked, from which DC2 departed while CSUTLDTC had one calling context. **Move, do not rewrite**: nothing of CSUTLDTC's behaviour changes here.

**What moves**, from `destination/transactions/src/main/java/org/carddemo/transactions/programs/` to the shared core, package `org.carddemo.sharedcore.subprogram` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/subprogram/`; a new package for the legacy subprograms that several contexts CALL, kept apart from `org.carddemo.sharedcore.program`, which holds the contracts):
- `Csutldtc.java` (the translation of `legacy/app/cbl/CSUTLDTC.cbl`) and `Ceedays.java` (the Language Environment service CEEDAYS it calls), with only their package line and the imports changed; `Ceedays` may stay package-private beside `Csutldtc`;
- `CsutldtcTest.java`, from `destination/transactions/src/test/java/org/carddemo/transactions/programs/` to `destination/shared-core/src/test/java/org/carddemo/sharedcore/subprogram/`, with no test case and no expected value changed;
- the registration: today the line `org.carddemo.transactions.programs.Csutldtc` in `destination/transactions/src/main/resources/META-INF/services/org.carddemo.sharedcore.program.OnlineProgram`, the only line of that file, so the file goes. Register the moved class with one file `destination/shared-core/src/main/resources/META-INF/carddemo/programs/CSUTLDTC` holding its class name, as `org.carddemo.sharedcore.program.Programs` reads it (decision M72). `Programs` fails on two implementations of one name: there must be one.

**What changes where it is used**: `Corpt00c.java` (`destination/transactions/src/main/java/org/carddemo/transactions/programs/Corpt00c.java:120`, `new Csutldtc()`, and its import) uses the moved class. Nothing else in `transactions`. The empty marker `destination/translated/CSUTLDTC` stays: CSUTLDTC remains translated and must stay green. The two programs still to translate that call it, COACTUPC (#28, through CSUTLDPY) and COTRN02C (#39, `legacy/app/cbl/COTRN02C.cbl:393`), wait for this unit and will use the class from the shared core; its name, constructor and the way a caller passes LS-DATE, LS-DATE-FORMAT and LS-RESULT stay what CORPT00C uses today, a contract for them.

**Tests of (1).** No test or scenario is changed, added or removed, except `CsutldtcTest` moving with its package line. The shared core must keep depending on no module of ours (the conformance check `module-boundaries`); `Csutldtc` and `Ceedays` import only the shared core and the JDK today.

**(2) The paragraph Z-GET-DB2-FORMAT-TIMESTAMP.** The review of #36 (`prog-CBACT04C`) accepted `CBACT04C.db2FormatTimestampZ` (`destination/transactions/src/main/java/org/carddemo/transactions/batch/CBACT04C.java:540-550`), the translation of the paragraph Z-GET-DB2-FORMAT-TIMESTAMP, and owed it to the shared core before CBTRN02C, the other program that has it, is translated (decision IC-R2 in `decision-log.md`, review `issues/reviews/prog-CBACT04C.md`). The paragraph and the two records it uses are the same, statement for statement, in both programs: `legacy/app/cbl/CBACT04C.cbl:613-626` with `COBOL-TS` and `DB2-FORMAT-TS` at `:141-165`, and `legacy/app/cbl/CBTRN02C.cbl:692-705` with the same records at `:150-174` (compared by the step that opened wave 13 after removing the sequence numbers). Provide it once and make CBACT04C use it.

**What to provide**: a public static method `db2FormatTimestamp` in `org.carddemo.sharedcore.batch.BatchParagraphs` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/BatchParagraphs.java`), beside `displayIoStatus` and `abendProgram`, that returns the 26 characters of `DB2-FORMAT-TS` as the paragraph builds them from `FUNCTION CURRENT-DATE` (`Functions.currentDate`, read from the clock of the step, as CBACT04C does today): `YYYY-MM-DD-HH.MM.SS.hh0000`, where `hh` are the hundredths of `COB-MIL` moved to the `PIC 9(002)` field `DB2-MIL` and `0000` is `DB2-REST`. Document it in one paragraph with the source lines it mirrors, and add it to the list of the class documentation.

**Tests of (2).** One class, `org.carddemo.sharedcore.batch.Db2FormatTimestampTest`, each test shown failing once: a time with every field different (so that a field in the wrong place is seen), midnight, the last hundredth of a year, a time whose thousandths would round up if rounded (the hundredths are truncated, as `CURRENT-DATE` gives them), and the length 26. Expected values come from the paragraph and the layouts cited, never from what the new code answers.

**Where you may write.** In the shared core, anything (1) and (2) need. In `transactions`, only: for (1) the three moved files (deleted), the services file (deleted) and `Corpt00c.java` (its import); for (2) `batch/CBACT04C.java`, to replace its private method with the shared one. Other agents may be translating programs of `transactions` at the same time, and their units do not touch these files. CSUTLDTC, CORPT00C and CBACT04C are translated and green on `main` and must stay green with no change to any test (except `CsutldtcTest` moving). Three units wait for this one: prog-COACTUPC (#28, stopped, resuming on its branch) and prog-COTRN02C (#39) for (1), prog-CBTRN02C (#38) for (2); names and behaviour are a contract for them. The acceptance command fails before the work: it requires `CsutldtcTest` to have run green in the shared core, no `Csutldtc` or `Ceedays` left in `transactions`, `Db2FormatTimestampTest` to have run green and the private copy of CBACT04C to be gone.

## From what

- Legacy files covered: none named
- What the programs of each family have in common (copybooks, commands, data operations, paragraphs with the same text), with the programs that use each: `issues/common.json`. Provide for all of them, not for the one program at hand.

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh CSUTLDTC CORPT00C CBACT04C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.subprogram\.CsutldtcTest' .ci-test.log && test -f destination/shared-core/src/main/java/org/carddemo/sharedcore/subprogram/Csutldtc.java && test -f destination/shared-core/src/main/resources/META-INF/carddemo/programs/CSUTLDTC && test -z "$(git ls-files 'destination/transactions/*Csutldtc*' 'destination/transactions/*Ceedays*')" && ! git grep -q 'Csutldtc' -- destination/transactions/src/main/resources && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.Db2FormatTimestampTest' .ci-test.log && grep -qE 'public static String db2FormatTimestamp\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/BatchParagraphs.java && ! grep -q 'db2FormatTimestampZ' destination/transactions/src/main/java/org/carddemo/transactions/batch/CBACT04C.java

## Done when

```bash
tools/ci.sh CSUTLDTC CORPT00C CBACT04C && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.subprogram\.CsutldtcTest' .ci-test.log && test -f destination/shared-core/src/main/java/org/carddemo/sharedcore/subprogram/Csutldtc.java && test -f destination/shared-core/src/main/resources/META-INF/carddemo/programs/CSUTLDTC && test -z "$(git ls-files 'destination/transactions/*Csutldtc*' 'destination/transactions/*Ceedays*')" && ! git grep -q 'Csutldtc' -- destination/transactions/src/main/resources && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.sharedcore\.batch\.Db2FormatTimestampTest' .ci-test.log && grep -qE 'public static String db2FormatTimestamp\(' destination/shared-core/src/main/java/org/carddemo/sharedcore/batch/BatchParagraphs.java && ! grep -q 'db2FormatTimestampZ' destination/transactions/src/main/java/org/carddemo/transactions/batch/CBACT04C.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick shared-core <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #28 (prog-COACTUPC) stopped because accounts cannot reach CSUTLDTC, which lives in transactions and is called through CSUTLDPY (CSUTLDPY.cpy:293); the review of #36 owed Z-GET-DB2-FORMAT-TIMESTAMP to the shared core before CBTRN02C, its second user, is opened (decision-log.md, rows AUPR1, AUPR2, DC2, IC-R2, NW13-1)

- Before writing, read `destination/shared-core/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`shared-date-routines`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/shared-core/`, `destination/transactions/` (only to replace the local copies) and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change any module but those named in rule 2. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
