# prog-COCRDSLC (issue #4): translated, green; pathfinder

COCRDSLC (`legacy/app/cbl/COCRDSLC.cbl`, 887 lines) translated into
`destination/cards/src/main/java/org/carddemo/cards/online/COCRDSLC.java` (612 lines), registered as an
`OnlineProgram`, listed in `destination/translated/COCRDSLC`. `tools/ci.sh COCRDSLC` on a clean commit: 28 scenarios,
25 passed, 3 cannot be set up (excused by the issue: uninitialised working storage), 0 failed; conformance 21 rules,
0 failed; `tools/protected_paths.py`: 7 files changed, 0 protected. Green at the first run of the tests; no stop.

Pathfinder pieces, in `destination/cards/src/main/java/org/carddemo/cards/online/pathfinder/` (310 lines, 9 unit
tests): `CcWorkArea` (CVCRD01Y with YYYY-STORE-PFKEY of CSSTRPFY), `AbendData` (CSMSG02Y), `AbendRoutine` (HANDLE
ABEND, ABEND-ROUTINE, the forced answer `ABEND`). The text functions TRIM, LENGTH, NUMVAL, NUMVAL-C and TEST-NUMVAL
were not written: COCRDSLC uses none of them.

Decisions (detailed in the pull request): D1 the pre-copy test reads new working storage; D2 a task started without a
key matches no WHEN of YYYY-STORE-PFKEY; D3 `CC-ACCT-ID-N EQUAL ZEROS` on non-digits is false; D4 only an abend forced
at a command goes to ABEND-ROUTINE; D5 paragraphs nothing performs are not translated; D6 CARDDAT is read without a
file barrier; D7 the forced RECEIVE failure states its area under `buffer_fields`.

The mark of step 2 (reading) was written after the reading had started, during the baseline run of step 1.
