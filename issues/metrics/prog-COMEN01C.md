# prog-COMEN01C (issue #9): translated, green

COMEN01C (`legacy/app/cbl/COMEN01C.cbl`, 308 lines) translated into
`destination/no-shared-data/src/main/java/org/carddemo/noshareddata/programs/Comen01c.java` (366 lines), registered as
an `OnlineProgram`, listed in `destination/translated/COMEN01C`. `tools/ci.sh COMEN01C` on a clean commit: 21
scenarios, 19 passed, 2 cannot be set up (excused by the issue), 0 failed; conformance 21 rules, 0 failed.
Green at the first run of the tests; no stop.

Decisions (detailed in the pull request): D1 the out-of-range subscript of `CDEMO-MENU-OPT-USRTYPE(WS-OPTION)`
(`COMEN01C.cbl:136-137`); D2 what `INQUIRE PROGRAM` answers when no test forces it (`:148-152`); D3 a condition of
XCTL, which the source does not handle, is refused as in COADM01C.

Written that is not specific to this unit: nothing.
