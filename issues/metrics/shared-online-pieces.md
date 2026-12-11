# shared-online-pieces (issue #72): note of the work

Unit `shared-online-pieces`, context `shared-core`: what every online program needs besides the contracts, moved
out of `users` (the four drafts of issue #16) into the shared core and fitted to the 25 online programs. No program
translated; COSGN00C now uses the shared pieces and its four local copies are deleted.

- Written: package `org.carddemo.sharedcore.online` (`Commarea`, `CardDemoCommarea`, `SymbolicMap`, `SymbolicMaps`,
  `Cics`, `Dfhresp`, `Dfhbmsca`, `CcdaScreenTitle`, `CcdaCommonMessages`, `WsDateTime`, package-info), `codec.Functions`
  (FUNCTION UPPER-CASE, CURRENT-DATE), five methods in `codec.Text` (MOVE to a length, SPACES, LOW-VALUES and their
  tests): 1,126 lines with javadoc. The 21 symbolic maps (585 named fields) are a resource,
  `symbolic-maps.tsv`, written by `destination/shared-core/symbolic-maps.py` from `data/screens.json`. No new
  dependency.
- Behaviour kept: COSGN00C 14 of 14 scenarios, CBACT02C 2 of 2 recordings, users 17 integration tests, all unchanged.
- Proof: 18 new unit tests in 5 classes (`FunctionsAndTextTest`, `CommareaTest`, `CicsTest`, `SymbolicMapTest`,
  `WsDateTimeTest`), and `SymbolicMapsIT`, which checks all 585 fields of the resource against the 21 BMS copybooks
  under `legacy/app/**/cpy-bms/` (order, I and O pictures) and the CTRL of the 21 DFHMSD statements. With one expected
  value changed in each test class and one length changed in the resource, all at once: 6 of 6 classes failed;
  restored. The integration test found a defect of mine before the mutation run (it read the CTRL at the line of the
  map, not of the map set).
- Acceptance command: `tools/ci.sh COSGN00C` exit 0 on the committed branch; `tools/protected_paths.py --base
  origin/main`: 26 files changed, 0 protected.
- Checked on three online programs of other contexts: COTRN00C (list, transactions), COCRDUPC (update, cards),
  COPAUS1C (LINK, authorizations). What they need of this unit is there; what they need that no unit gives yet is
  listed in the pull request (CSMSG02Y and the abend routine, CSSTRPFY with CVCRD01Y, FUNCTION TRIM, LENGTH, NUMVAL).
- Decisions: in the pull request.
