# Adversarial review of COUSR02C (users, stratum read)

Base 9f79029. The program is online (CICS) and is judged by 33 scenarios, so no new input could be run on the legacy (step 3 skipped).
Three breaks were made in `Cousr02c.java`, one at a time, each tested with `tools/ci.sh --quick users COUSR02C`. **All three survived**: 0 caught, 3 survived.
- Decision (line 126): on first entry, a CDEMO-CU02-USR-SELECTED of LOW-VALUES is treated as a user id (the source rejects SPACES and LOW-VALUES, :99-100). The only scenario without a selection uses spaces.
- Value (line 322): CURTIME shows minutes and seconds swapped (:311-315). Every clock in the scenarios of COUSR02C is 10:00:00. Across the repository, 711 of the 750 scenario clocks have minute = second.
- Data (line 232): on PF5/PF3, the key of the READ UPDATE is folded to upper case, so a lower-case id reads and rewrites another user's record (:216-217, 358-366). Case sensitivity is tested on ENTER only.
A control change (the text of the "Please modify to update ..." message) was caught by 3 scenarios. This shows the runs compile and test the working copy.
What held: the 33 scenarios pin the messages, colours, cursor, order of sends, transfers, commarea, the four "one field changed" REWRITEs and the forced error responses.
What did not hold: the second alternative of a figurative-constant test, the time of day, and key case on the update path. The findings are three test holes; no translation defect was found.
