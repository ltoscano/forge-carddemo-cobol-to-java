# authorizations data: a DL/I status the EXEC DLI command interface does not return ends the program as IMS does

*Unit `authorizations-dli-command-statuses` · context `authorizations` · module `destination/authorizations` · stage 3, place 2 in its context*

## What to do

The council held on the IMS behaviour of CBPAUP0C (decision AUR3 in `decision-log.md`; prompt, full answer and log in `tests/scenarios/CBPAUP0C/council-aur2/`) found that a program using EXEC DLI commands does not receive every DL/I status: IBM's topic *Specifying the DL/I interface block (DIB)* (IMS Application Programming; https://www.ibm.com/docs/en/ims/15.5.0?topic=elements-specifying-dli-interface-block-dib) lists the statuses returned in DIBSTAT, and for any other status the program is ended by IMS: "Batch BMP programs abend with abend 1041", the changes since the last commit point backed out. A program that calls `CBLTDLI` receives every status in its PCB. AUR3 owed this rule to the data package of `authorizations`, written once, with or after `authorizations-dli-responses` (NW9-2). Provide it, and nothing else.

**Who is concerned.** EXEC DLI callers: CBPAUP0C (batch BMP; `legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl`), COPAUA0C, COPAUS0C, COPAUS1C (CICS online). `CBLTDLI` callers, which keep receiving every status: DBUNLDGS (translated), PAUDBLOD, PAUDBUNL. Count each program's EXEC DLI commands from its source before writing (AUR3 counted 5, 8, 6 and 7).

**What to provide**, in `destination/authorizations/src/main/java/org/carddemo/authorizations/data/`, over the hook of `authorizations-dli-responses` (read its merged code and its issue first; do not change its rule for forced answers): a way for an EXEC DLI caller to obtain the data access (a PCB, the PSB scheduling) in command mode, where (1) a status in IBM's returnable list reaches the program as today; (2) any other status, whether the database answered it or a test forced it, ends the program: in batch with `org.carddemo.sharedcore.program.Abend` and code U1041, after backing out what the unit of work did since the last checkpoint (`BatchPsb.checkpoint()`); online with the abend IBM documents for a CICS program in the same topic, after a rollback of the task's unit of work. Take the returnable list and the online abend from IBM's topic and cite it in the documentation, with the sentence quoted; `DliStatus` (`data/DliStatus.java`) names the statuses the module knows. If the topic cannot be read, or says something else than the council quoted, stop and say so rather than choose. The `CBLTDLI` access stays as it is, and so do the present signatures of `Dbpautp0.batch` and `Dbpautp0.online`, which `Dbpautp0IT` and DBUNLDGS call.

**Tests.** Class `org.carddemo.authorizations.data.DliCommandStatusesIT`, against the real database, each test shown failing once: in command mode a returnable status (GE on a GU of a key not there) reaches the caller; a DLET with no preceding get (DJ) ends a batch caller with U1041 and the child segment deleted before it since the last checkpoint is back; the same forced through `Responses` ends it the same way; the same DLET through the `CBLTDLI` access returns DJ. Expected outcomes come from IBM's sentences cited, never from what the new code answers.

**Where you may write.** Only `destination/authorizations/`: its `data` package and its tests. Do not change an existing test of the context; DBUNLDGS must stay green with no change to its tests. Four units wait for this one (prog-CBPAUP0C, prog-COPAUA0C, prog-COPAUS0C, prog-COPAUS1C): its names and behaviour are a contract for them. Not verified by execution on either side: there is no IMS here; say so in the documentation. The acceptance command fails before the work: it requires `DliCommandStatusesIT` to have run green.

## From what

- Legacy files covered: none named

## Depends on

- `authorizations-dli-responses`: authorizations data: every DL/I call announced to the test hook (Responses), one rule for a forced DL/I answer

Do not start before these are merged.

## Tests

tools/ci.sh DBUNLDGS && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.authorizations\.data\.DliCommandStatusesIT' .ci-test.log

## Done when

```bash
tools/ci.sh DBUNLDGS && grep -qE 'Tests run: [1-9][0-9]*, Failures: 0, Errors: 0, Skipped: [0-9]+, .* in org\.carddemo\.authorizations\.data\.DliCommandStatusesIT' .ci-test.log
```

exits 0, on a clean checkout of your branch. For a program, the checks of your pull request run it in full and
decide; while working use the quick run, `tools/ci.sh --quick authorizations <PROGRAM>` (your module only). For a program, add an empty file
`destination/translated/<PROGRAM>` in the same pull request: from then on its tests must stay green.

## What is known

- Why this unit exists: the council on IMS in CBPAUP0C found that a program using EXEC DLI commands never receives a status like DJ: IMS ends it (U1041 in batch); four programs of the module use EXEC DLI and would each write that rule (decision-log.md, rows AUR3, NW9-2)

- Before writing, read `destination/authorizations/CONTEXT.md`, the contracts in
  `destination/shared-core/src/main/java/org/carddemo/sharedcore/program/`, and the rows of `decision-log.md`
  listed above. The legacy behaviour is the specification, oddities included: do not improve it.

## Rules for whoever takes this issue

1. One issue, one branch (`authorizations-dli-command-statuses`), one pull request that says `Closes #<this issue>`. Do not merge it.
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
