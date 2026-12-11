# prog-COACTVWC (issue #27): stopped, needs-attention

**Done.** Dependencies #21, #1, #98, #85, #72 and #120 were closed. The last CI run on `main` (`19810ee`) was a success.

**Translated.** `legacy/app/cbl/COACTVWC.cbl` (941 lines) became
`destination/accounts/src/main/java/org/carddemo/accounts/online/COACTVWC.java` (693 lines). The program is registered
by `destination/accounts/src/main/resources/META-INF/carddemo/programs/COACTVWC`. The translation follows the shape of
COCRDSLC.

**Result of `tools/ci.sh --quick accounts COACTVWC`.** Module tests: BUILD SUCCESS. Gate:
`COACTVWC: 34 tests, 27 passed, 4 cannot be set up, 3 failed`.

**Why it stopped.** Three scenarios fail: `account-found-customer-not-found`, `account-found-customer-other-error` and
`zero-customer-id-is-used-without-validation`. Each expects blank account details for ACCTDAT key `00000000001`. Under
decision P10, the harness builds that row from the legacy sample record (status Y, balance +194.00, open date
2014-11-20, and so on). The source shows the record it read (`COACTVWC.cbl:471-490`). The translation shows the sample's
values, and the scenarios expect blanks. Nothing was bent. `destination/translated/COACTVWC` was not added. The facts are
in the comment on issue #27.

**What would unblock it.** One of two changes to the scenarios (protected): a key that is not in the sample, or the
expected blanks stated in `given`. The translation should then need no change.

**Not specific to this unit.** Nothing was written.
