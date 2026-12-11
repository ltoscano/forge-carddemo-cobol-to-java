# prog-COTRTLIC (#14): COTRTLIC translated

Written, in `destination/transaction-types/` only: `online/COTRTLIC.java` (one class, paragraphs and names of
`COTRTLIC.cbl` in its order), its registration `META-INF/carddemo/programs/COTRTLIC`, and the marker
`destination/translated/COTRTLIC`. The SQL goes through `TransactionTypeTable` of the module (#11) on the task's
`ExecSql` (#102); the online pieces through the shared core (`CcWorkArea`, `Commarea`, `SymbolicMap`, `WsDateTime`,
`Functions`, `StringStatement`, `NumericEdit`, `Cics`). Nothing general written: the copybooks CSDB2RPY and
CSDB2RWY (priming query, DB2 message, the call of DSNTIAC) have one user, this program
(`grep -rn CSDB2RPY legacy/app`), so they are translated inside it.

Scenarios: 60 of 60 pass, 0 cannot be set up; they passed at the first quick run, before anything was changed.

Run: `tools/ci.sh --quick transaction-types COTRTLIC` on the committed tree (`ci: QUICK OK`, 25 translated programs,
490 tests, 0 problems) and `tools/protected_paths.py --base origin/main` (3 files, 0 protected). The full run is the
checks of the pull request.

Decisions (in the pull request): DSNTIAC's answer (return code 12, from its documented contract and the zeroed
message length), INITIALIZE of the saved rows under a FILLER group, `WS-IN-TYPE-CD = 0` compared as text.

Not verified by execution: everything about DB2 and DSNTIAC (no DB2 here); the DSNTIAC contract comes from
third-party documentation of the routine, IBM's page not retrieved.
