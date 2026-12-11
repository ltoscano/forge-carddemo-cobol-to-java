# Adversarial review of COTRTLIC (transaction-types, stratum "read")

Base 9f79029: `tools/ci.sh --quick transaction-types COTRTLIC` green, 60 of 60 scenarios. Three breaks were made in the translation, one at a time, where the scenarios looked thin. **All three survived** (60 of 60 still green). A control change to an info message turned 30 of 60 red, so the harness does read the working copy.

- **Decision, survived.** 1210-EDIT-ARRAY walked the rows from 1 to 7 instead of 7 to 1 (COTRTLIC.cbl:1017-1023). With D on two rows, WS-CA-ROW-SELECTED should be the lowest row, and the break gives the highest. No scenario has two valid actions.
- **Value, survived.** The -911 message of 9200-UPDATE-RECORD was changed to "Update failed with". The scenario update-deadlock states the right text, but only in `output_contains`, and the harness does not compare that for an online program. 14 COTRTLIC scenarios state their error text only this way.
- **Data, survived.** UPDATE wrote TR_DESCRIPTION without the trailing blanks that the source writes (VARCHAR length 12 instead of 50, COTRTLIC.cbl:1843-1844). The scenario states 50 characters, but `ScenarioHarness.sqlEquals` strips the text before comparing it.

Findings: three test holes. Two are in the shared scenario harness: online `output_contains` strings are not compared, and VARCHAR length is ignored. One is in the COTRTLIC scenarios: no case has two valid actions. No defect of the translation was found. Invented inputs were not run because the legacy (CICS and DB2) cannot run here.
