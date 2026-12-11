# authorizations data: every DL/I call announced to the test hook (Responses), one rule for a forced DL/I answer

*Unit `authorizations-dli-responses` · context `authorizations` · module `destination/authorizations` · stage 3, place 1 in its context*

## What to do

The agent of #50 (`prog-PAUDBUNL`) stopped before writing code, and the review confirmed the stop (decision PDR1 in `decision-log.md`): the DL/I calls of the authorizations data are not announced to the test hook, so a translated program cannot be judged on the answers its scenarios force. Provide the announcement once, in the data package of `authorizations`, and nothing else.

**What is known.** `org.carddemo.sharedcore.program.Responses` (`destination/shared-core/src/main/java/org/carddemo/sharedcore/program/Responses.java`) is where a translated program announces every command whose answer it tests (decision PC1): `at(command, resource)` returns the answer a test forces, a `Forced(response, detail)`; outside tests it is `Responses.NONE`. A batch step carries it as `JobStep.responses()`, an online task as `Task.responses()`. SQL, CICS, MQ and batch files announce through the shared core; DL/I announces nowhere: nothing in `destination/authorizations/src/main/java/org/carddemo/authorizations/data/` names `Responses`. The DL/I calls are made there: `DliPcb` (GU, GN, GNP, REPL, DLET, ISRT on the segments PAUTSUM0 and PAUTDTL1), `BatchPsb.checkpoint()` (CHKP), `PsbScheduler.schedule(String)` and `terminate()` (EXEC DLI SCHD and TERM), all built through `Dbpautp0.batch(DataSource, Psb, UnitOfWork)` and `Dbpautp0.online(DataSource, UnitOfWork)`.

**What the scenarios force** (`given.responses` of `tests/scenarios/<PROGRAM>/scenarios.json`, as `command` and `resource`, counted by the step that opened wave 8): COPAUS0C SCHD PSBPAUTB 28, GU PAUTSUM0 26, GNP PAUTDTL1 48, TERM PSBPAUTB 2; COPAUS1C SCHD 25, GU PAUTSUM0 23, GNP PAUTDTL1 26, TERM 2, REPL PAUTDTL1 4; COPAUA0C SCHD 27, GU PAUTSUM0 15, ISRT PAUTSUM0 7, ISRT PAUTDTL1 11, REPL PAUTSUM0 6; PAUDBUNL GN PAUTSUM0 20, GNP PAUTDTL1 14; DBUNLDGS GN PAUTSUM0 11, GNP PAUTDTL1 6 (and ISRT on its two GSAM PCBs, out of this unit); PAUDBLOD GU PAUTSUM0 11, ISRT PAUTSUM0 4, ISRT PAUTDTL1 7; CBPAUP0C GN PAUTSUM0 4, GNP PAUTDTL1 2, DLET PAUTDTL1 1, DLET PAUTSUM0 1, CHKP RMAD0000 2. Read each program's `detail` keys before fixing the rule (PCB fields such as `PAUT-KEYFB`, an I/O area in hex).

**The rule to start from** is the one the translation of DBUNLDGS wrote locally (decisions DB3 and DB4; `destination/authorizations/src/main/java/org/carddemo/authorizations/batch/DBUNLDGS.java`, method `dli`, about line 241): a call is announced as (function, segment or PSB name as the source names it) before it takes effect; a forced status other than spaces is not performed, the status is the forced one and PCB fields named in `detail` fill the feedback the program reads; a forced status of spaces is performed and the database's answer kept, an I/O area given in `detail` not applied. If a runnable scenario of the seven programs contradicts this rule, stop and say which: do not bend the rule to one program.

**What to provide**: the hook in the data package (`DliPcb`, `BatchPsb`, `PsbScheduler`, through `Dbpautp0.batch` and `Dbpautp0.online` taking the step's or task's `Responses`; keep their present signatures, which `Dbpautp0IT` calls, as answering nothing), documented in one paragraph with PC1 and the rule; its tests in class `org.carddemo.authorizations.data.DliResponsesIT` against the real database, each shown failing once: a forced failure not performed (the database unchanged, the position kept), a forced normal answer performed, a field of `detail` read back from the PCB, `Responses.NONE` changing nothing. Then DBUNLDGS uses it and its local `dli` method is gone; the GSAM ISRT of DBUNLDGS stays where it is (the GSAM PCBs of DLIGSAMP belong to unit `batch-jobs-ims-db2`, `destination/authorizations/src/main/java/org/carddemo/authorizations/data/Dbpautp0.java:26`).

**Where you may write.** Only `destination/authorizations/`: its `data` package, its tests, and `batch/DBUNLDGS.java` to replace the local copy. Do not change an existing test of the context (add yours beside them): DBUNLDGS is translated and green on `main` and must stay green with no change to its tests. Six units wait for this one (PAUDBUNL #50, PAUDBLOD, CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C): its names and behaviour are a contract for them. The acceptance command fails before the work: it requires `DliResponsesIT` to have run green and the local `dli` method of DBUNLDGS to be gone.

## From what

- Legacy files covered: none named

## Depends on

- nothing

Do not start before these are merged.

## Tests

tools/ci.sh DBUNLDGS && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.authorizations\.data\.DliResponsesIT' .ci-test.log && ! grep -q 'Optional<byte\[\]> dli(' destination/authorizations/src/main/java/org/carddemo/authorizations/batch/DBUNLDGS.java

## Done when

```bash
tools/ci.sh DBUNLDGS && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.authorizations\.data\.DliResponsesIT' .ci-test.log && ! grep -q 'Optional<byte\[\]> dli(' destination/authorizations/src/main/java/org/carddemo/authorizations/batch/DBUNLDGS.java
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the agent of #50 stopped before writing code: no DL/I call of the authorizations data is announced to Responses (PC1), and seven programs force 341 DL/I answers in their scenarios (decision-log.md, rows PDR1, NW8-1)

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`authorizations-dli-responses`), one pull request that says `Closes #<this issue>`. Do not merge it.
2. Write only under `destination/authorizations/` and `destination/translated/<PROGRAM>`. If the build needs a
   new dependency, also `destination/lock/` through `./conformance/check.sh --write-lock`, and say so.
3. **Never change what judges you**: `legacy/`, `references/`, `tests/`, `data/`, `destination/parity-tests/`,
   `destination/conformance/`, `tools/`. The checks refuse a pull request that does.
4. Do not change `destination/shared-core/` or another context's module. Before writing anything that is not
   specific to this unit (another unit would need the same), look for it in the shared core and in your
   module. If it is missing, **do not write your own copy**: stop, comment on this issue with what is missing
   and why, label it `needs-attention`.
5. If the source contradicts a test, do not bend the code to the test nor the test to the code: stop, comment
   with the lines of the source and the name of the test, label `needs-attention`.
6. Amounts are `BigDecimal` with the scale of the picture; keys compare through the comparators of the shared
   core; no access to another context's tables.
7. In the pull request say: what you translated, the last lines of the acceptance command, every decision
   you took with its alternatives, what you wrote that is not specific to this unit (or "nothing"), and anything of the legacy behaviour that surprised you.
