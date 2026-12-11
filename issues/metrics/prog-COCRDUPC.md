# prog-COCRDUPC (issue #6): translated, green

COCRDUPC (`legacy/app/cbl/COCRDUPC.cbl`, 1560 lines) translated into
`destination/cards/src/main/java/org/carddemo/cards/online/COCRDUPC.java`, registered as an `OnlineProgram`, listed
in `destination/translated/COCRDUPC`. `tools/ci.sh --quick cards COCRDUPC` on a clean commit: 47 scenarios, 47
passed, 0 cannot be set up, 0 failed; `./conformance/check.sh`: 21 rules, 0 failed; `tools/protected_paths.py`:
3 files changed, 0 protected. Green at the first run of the tests; no stop. The full run is left to the checks of the
pull request.

Written that is not specific to the unit (listed in the pull request): the group view of the program's own commarea
area (private), and a five-line INSPECT CONVERTING of letters to spaces, which COACTUPC also uses.

Decisions (detailed in the pull request): U1 commarea groups handled in the program; U2 the REWRITE stores the CVV
bytes read as 0; U3 the FILLER of CARD-UPDATE-RECORD stays as stored (K4); U4 VALID-MONTH / VALID-YEAR on a
character other than a digit, space or LOW-VALUE is false; U5 INSPECT CONVERTING written in the program; U6 the
failed RECEIVE states its area under `post_command_fields`.
