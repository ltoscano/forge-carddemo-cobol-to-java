# Review of the scenarios by this session

The scenarios are one reading of the source by another model (Codex). This file is a second reading of a sample,
by this session, made blind: per program the scenario with the most data changes (with none, the first by id) and one
more for every ten (`tests/sample.py`); readers of this session (Claude subagents) got only `given` and `when`
(`tests/review/blind/`), the source and the prompt `tests/review/reader-prompt.md`, and wrote their own outcome
(`tests/review/readings/`). `tests/compare-readings.py` compared the two outcomes on every item both state
(`tests/review/comparison.json`); every reading that differs was then judged by this session on the source
(`tests/review/classification.json`). An item a reader could not decide is not compared.

**Result: 139 scenarios read; 134 agrees; 2 disagrees; 3 not decided by the reader.**

A disagreement settled by the source for the scenario leaves the scenario as it is. A disagreement for the reader
would go back to the other model (step 5 of the skill) and, if held, be marked disputed: there is none.

| Program | Scenario | Data changes | Items compared | Verdict | What decides |
|---|---|---:|---:|---|---|
| CBEXPORT | export-all-types-in-file-and-key-order | 6 | 2 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBEXPORT | second-xref-write-fails-after-one-success | 1 | 2 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBIMPORT | unknown-types-write-padded-errors-and-truncate-sequence | 3 | 1 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBIMPORT | duplicate-business-key-appends-in-export-key-order | 2 | 1 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBIMPORT | error-write-failure-counts-and-continues | 2 | 1 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBPAUP0C | debug-processing-across-two-summaries | 2 | 1 | agrees | the same deletions (DLET written DELETE by the scenario); the reading also lists the checkpoint call as a data change |
| CBPAUP0C | delete-nonapproved-detail-and-zero-approved-summary | 2 | 1 | agrees | the same deletions (DLET written DELETE by the scenario); the reading also lists the checkpoint call as a data change |
| CBPAUP0C | clear-delete-qualification-for-next-detail | 1 | 1 | agrees | the same deletions (DLET written DELETE by the scenario); the reading also lists the checkpoint call as a data change |
| CBSTM03A | literal-report | 2 | 1 | agrees |  |
| CBSTM03A | accept-04-on-opens-first-read-and-closes | 0 | 2 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBSTM03A | account-close-fails | 0 | 1 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CBSTM03B | acctfile-close | 0 | 2 | agrees |  |
| CBSTM03B | acctfile-close-already-closed | 0 | 2 | agrees |  |
| CBSTM03B | acctfile-keyed-read-closed | 0 | 2 | agrees |  |
| CBSTM03B | acctfile-keyed-read-found | 0 | 3 | agrees | same value, described in words by the reading |
| CBSTM03B | acctfile-keyed-read-not-found | 0 | 2 | agrees |  |
| CBSTM03B | acctfile-open-input | 0 | 2 | agrees |  |
| COACCT01 | account-found | 0 | 0 | agrees |  |
| COACCT01 | account-not-found | 0 | 0 | agrees |  |
| COACCT01 | account-read-error | 0 | 0 | agrees |  |
| COACTUPC | save-account | 2 | 4 | agrees |  |
| COACTUPC | save-new-invalid-status | 2 | 4 | agrees |  |
| COACTUPC | account-changed-concurrently | 0 | 5 | not decided by the reader | the reading names the source of the value (a record area the blind given does not show) instead of a literal |
| COACTUPC | account-lock-fails | 0 | 4 | agrees |  |
| COACTUPC | account-not-found-continues | 0 | 7 | not decided by the reader | the reading names the source of the value (a record area the blind given does not show) instead of a literal |
| COACTUPC | account-other-error-continues | 0 | 5 | agrees |  |
| COACTUPC | account-rewrite-fails | 0 | 4 | agrees |  |
| COACTUPC | acrcycr-invalid | 0 | 4 | disagrees | 'Current Cycle Credit Limit' is 26 characters moved into X(25): 'Current Cycle Credit Limi'. The scenario's ERRMSG is what the source gives; the reading forgot the truncation. (app/cbl/COACTUPC.cbl:53 (WS-EDIT-VARIABLE-NAME PIC X(25)), :1515 (the 26-character literal), the message STRING) |
| COACTUPC | acrcycr-missing | 0 | 4 | disagrees | 'Current Cycle Credit Limit' is 26 characters moved into X(25): 'Current Cycle Credit Limi'. The scenario's ERRMSG is what the source gives; the reading forgot the truncation. (app/cbl/COACTUPC.cbl:53 (WS-EDIT-VARIABLE-NAME PIC X(25)), :1515 (the 26-character literal), the message STRING) |
| COACTUPC | acrcydb-invalid | 0 | 4 | agrees |  |
| COACTUPC | acrcydb-missing | 0 | 4 | agrees |  |
| COACTUPC | acrdlim-invalid | 0 | 4 | agrees |  |
| COACTUPC | acrdlim-missing | 0 | 4 | agrees |  |
| COACTUPC | acscity-missing | 0 | 4 | agrees |  |
| COACTUPC | acscity-nonalpha | 0 | 4 | agrees |  |
| COACTUPC | acsctry-missing | 0 | 4 | agrees |  |
| COACTUPC | acsctry-nonalpha | 0 | 4 | agrees |  |
| COACTVWC | account-found-customer-not-found | 0 | 8 | agrees |  |
| COACTVWC | account-found-customer-other-error | 0 | 8 | agrees |  |
| COACTVWC | account-other-error-survives-customer-not-found | 0 | 8 | agrees |  |
| COACTVWC | blank-account-overwrites-specific-prompt | 0 | 8 | agrees |  |
| COADM01C | blank-option-becomes-zero-and-is-rejected | 0 | 18 | agrees | same value, described in words by the reading |
| COADM01C | clear-with-mapfail | 0 | 15 | agrees |  |
| COBIL00C | confirmed-payment-ignores-inactive-status | 2 | 17 | agrees |  |
| COBIL00C | lowercase-confirmation-first-transaction | 2 | 16 | agrees |  |
| COBIL00C | startbr-not-found-continues-to-readprev | 2 | 16 | agrees |  |
| COBIL00C | startbr-other-error-continues-to-readprev | 2 | 16 | agrees |  |
| COBTUPDT | continue-after-errors-and-retain-message-tail | 2 | 5 | agrees |  |
| COBTUPDT | delete-existing-record | 1 | 2 | agrees |  |
| COBTUPDT | delete-other-positive-sqlcode | 1 | 2 | agrees |  |
| COCRDLIC | account-filter-skips-other-accounts | 0 | 19 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COCRDLIC | backward-loop-endfile-leaves-bottom-aligned-row | 0 | 17 | agrees |  |
| COCRDLIC | backward-page-discards-first-read-and-filters | 0 | 36 | agrees |  |
| COCRDLIC | backward-start-response-ignored-loop-error-reported | 0 | 14 | agrees |  |
| COCRDLIC | both-filters-match-one-card | 0 | 17 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COCRDSLC | both-missing-overrides-account-prompt | 0 | 15 | agrees |  |
| COCRDSLC | both-nonnumeric-account-message-wins | 0 | 15 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COCRDSLC | card-read-other-response | 0 | 15 | agrees |  |
| COCRDUPC | pf17-save-alias | 1 | 12 | agrees |  |
| COCRDUPC | pf5-saves-latest-received-values | 1 | 14 | agrees |  |
| COCRDUPC | save-no-change-still-rewrites | 1 | 13 | agrees |  |
| COCRDUPC | account-not-numeric | 0 | 9 | agrees |  |
| COCRDUPC | blank-name-and-other-invalid-details | 0 | 13 | agrees |  |
| CODATE01 | drain-zero-length-and-ordinary-requests | 0 | 1 | agrees |  |
| CODATE01 | error-close-failure-is-logged-and-retried | 0 | 1 | agrees |  |
| COMEN01C | blank-option-normalizes-to-zero | 0 | 24 | agrees | same cursor field, described in words by the reading |
| COMEN01C | entry-without-commarea | 0 | 1 | agrees |  |
| COMEN01C | entry-without-commarea-keeps-nonblank-destination | 0 | 1 | agrees |  |
| COPAUA0C | account-insufficient-inserts-declined-summary | 2 | 1 | agrees |  |
| COPAUA0C | approve-account-boundary-and-insert-new-summary | 2 | 1 | agrees |  |
| COPAUA0C | existing-summary-wins-and-tc-is-rescheduled | 2 | 1 | agrees |  |
| COPAUA0C | missing-account-with-summary-can-approve | 2 | 1 | agrees |  |
| COPAUS0C | account-not-found-continues | 0 | 25 | agrees | STRING into a field set to LOW-VALUES leaves U+0000 after the text: the reading gives the bytes, the scenario what the terminal shows (nulls are shown blank); the harness compares shown values with U+0000 as a space (P9) (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:195, :769-776) |
| COPAUS0C | account-system-error | 0 | 21 | agrees | STRING into a field set to LOW-VALUES leaves U+0000 after the text: the reading gives the bytes, the scenario what the terminal shows (nulls are shown blank); the harness compares shown values with U+0000 as a space (P9) (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:195, :769-776) |
| COPAUS0C | caller-entry-with-five-rows-and-lookahead | 0 | 57 | agrees |  |
| COPAUS0C | caller-entry-with-nonnumeric-account | 0 | 9 | agrees |  |
| COPAUS0C | customer-not-found-continues | 0 | 25 | agrees | STRING into a field set to LOW-VALUES leaves U+0000 after the text: the reading gives the bytes, the scenario what the terminal shows (nulls are shown blank); the harness compares shown values with U+0000 as a space (P9) (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:195, :769-776) |
| COPAUS1C | pf5-remove-confirmed-fraud | 1 | 31 | agrees |  |
| COPAUS1C | pf5-report-fraud-commits-returned-record | 1 | 31 | agrees |  |
| COPAUS1C | pf5-rereports-removed-fraud-and-accepts-fw | 1 | 31 | agrees |  |
| COPAUS1C | enter-declined-negative-amount-confirmed-fraud | 0 | 31 | agrees |  |
| COPAUS2C | duplicate-insert-updates-fraud-and-date-only | 1 | 5 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| COPAUS2C | duplicate-remove-updates-exact-composite-key | 1 | 5 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| CORPT00C | custom-confirmation-after-normalization | 0 | 18 | agrees | the JCL records written to the queue JOBS are the same; the reading puts them under data changes, the scenario under messages; the reading also lists a DISPLAY to the region log, which the scenario leaves out (app/cbl/CORPT00C.cbl (WRITEQ TD JOBS, DISPLAY)) |
| CORPT00C | custom-ignores-helper-message-2513 | 0 | 20 | agrees | the JCL records written to the queue JOBS are the same; the reading puts them under data changes, the scenario under messages; the reading also lists a DISPLAY to the region log, which the scenario leaves out (app/cbl/CORPT00C.cbl (WRITEQ TD JOBS, DISPLAY)) |
| CORPT00C | custom-normalized-reversed-range | 0 | 20 | agrees | the JCL records written to the queue JOBS are the same; the reading puts them under data changes, the scenario under messages; the reading also lists a DISPLAY to the region log, which the scenario leaves out (app/cbl/CORPT00C.cbl (WRITEQ TD JOBS, DISPLAY)) |
| CORPT00C | decline-clears-entire-form | 0 | 21 | agrees | the JCL records written to the queue JOBS are the same; the reading puts them under data changes, the scenario under messages; the reading also lists a DISPLAY to the region log, which the scenario leaves out (app/cbl/CORPT00C.cbl (WRITEQ TD JOBS, DISPLAY)) |
| COSGN00C | administrator-login | 0 | 6 | agrees |  |
| COSGN00C | both-credentials-spaces | 0 | 12 | agrees |  |
| COTRN00C | backward-probe-error-forces-page-one | 0 | 18 | agrees |  |
| COTRN00C | backward-read-error-after-one-row | 0 | 10 | agrees |  |
| COTRN00C | backward-startbr-not-found-still-attempts-discard | 0 | 9 | agrees |  |
| COTRN00C | blank-search-with-immediate-endfile | 0 | 12 | agrees |  |
| COTRN00C | exactly-ten-forward-records-report-bottom | 0 | 21 | agrees |  |
| COTRN01C | amount-loses-high-order-integer-digit | 0 | 24 | agrees |  |
| COTRN01C | clear-key-is-unsupported-even-after-mapfail | 0 | 10 | not decided by the reader | the reading marks the cursor undecidable (no length set to -1 on this path); the other items agree |
| COTRN01C | enter-alphabetic-id-and-zero-amount | 0 | 24 | agrees |  |
| COTRN02C | add-first-transaction-with-negative-amount | 1 | 30 | agrees |  |
| COTRN02C | add-transaction-after-last-id | 1 | 33 | agrees |  |
| COTRN02C | pf5-with-y-immediately-adds-copy | 1 | 31 | agrees |  |
| COTRN02C | transaction-id-overflows-sixteen-digits | 1 | 31 | agrees |  |
| COTRN02C | account-must-be-entirely-numeric | 0 | 3 | agrees |  |
| COTRN02C | account-not-found | 0 | 3 | agrees |  |
| COTRTLIC | delete-success-shows-old-row-then-clears-context | 1 | 30 | agrees |  |
| COTRTLIC | pf10-action-change-on-same-row-is-not-detected | 1 | 11 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COTRTLIC | update-despite-no-change-message | 1 | 10 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COTRTLIC | update-trims-and-writes-fifty-characters | 1 | 11 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COTRTLIC | backward-close-failure-after-full-page | 0 | 22 | agrees |  |
| COTRTLIC | backward-end-before-seven-rows | 0 | 12 | agrees |  |
| COTRTUPC | confirm-delete-with-pf16 | 1 | 9 | agrees |  |
| COTRTUPC | insert-after-update-not-found | 1 | 7 | agrees |  |
| COTRTUPC | update-existing | 1 | 8 | agrees |  |
| COTRTUPC | admin-entry | 0 | 13 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COTRTUPC | asterisk-key | 0 | 9 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COTRTUPC | blank-description | 0 | 9 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COUSR00C | browse-end-overwrites-invalid-selection-message | 0 | 12 | agrees |  |
| COUSR00C | enter-exactly-ten-records | 0 | 21 | agrees |  |
| COUSR00C | enter-forward-lookahead-error | 0 | 21 | agrees |  |
| COUSR00C | enter-found-short-page-clears-old-rows | 0 | 19 | agrees |  |
| COUSR00C | enter-readnext-endfile-before-any-record | 0 | 10 | agrees |  |
| COUSR01C | write-admin-with-short-credentials | 1 | 22 | agrees |  |
| COUSR01C | write-new-regular-user | 1 | 20 | agrees |  |
| COUSR02C | pf3-saves-and-transfers-to-caller | 1 | 21 | agrees |  |
| COUSR02C | save-all-fields-with-space-in-key | 1 | 14 | agrees |  |
| COUSR02C | save-first-name-only | 1 | 14 | agrees |  |
| COUSR02C | save-last-name-only | 1 | 14 | agrees |  |
| COUSR03C | pf5-delete-id-containing-spaces | 1 | 14 | agrees |  |
| COUSR03C | pf5-delete-self-without-fetch | 1 | 16 | agrees |  |
| COUSR03C | enter-empty-id | 0 | 14 | agrees |  |
| CSUTLDTC | bad-date-value | 0 | 4 | agrees | both put the halfword X'000A' (Vstring-length 10) at the start of TstDate: the scenario as the cp037 character of X'0A' (U+008E), the reading as an escape (app/cbl/CSUTLDTC.cbl:24-25, :122) |
| CSUTLDTC | bad-picture-string | 0 | 4 | agrees | both put the halfword X'000A' (Vstring-length 10) at the start of TstDate: the scenario as the cp037 character of X'0A' (U+008E), the reading as an escape (app/cbl/CSUTLDTC.cbl:24-25, :122) |
| DBUNLDGS | copy-roots-and-children-verbatim | 4 | 1 | agrees | the same records inserted in the two output files (named by PCB in the reading, by file in the scenario); one change per file against one per record |
| PAUDBLOD | load-root-then-child-verbatim | 2 | 1 | agrees |  |
| PAUDBLOD | child-insert-error-returns-sixteen | 0 | 1 | agrees | RETURN-CODE 16 by GOBACK in both; the comparison script took the paragraph name 9999-ABEND in the reading for an abend |
| PAUDBUNL | copy-roots-and-all-children | 5 | 1 | agrees | the same records (same bytes); one change per file in the reading, one per record in the scenario; the exit is RETURN-CODE 16 by GOBACK in both |
| PAUDBUNL | child-gb-fails-after-one-child | 2 | 1 | agrees | the reading lists files opened and left empty, or a rejected write, as data changes; the written records agree |
| COTRTLIC | backward-fetch-negative-error | 0 | 8 | agrees |  |
| COTRTUPC | blank-key | 0 | 9 | agrees | LOW-VALUES written as a word by the reading and as U+0000 by the scenario; a field left at LOW-VALUES is shown blank (P9) |
| COUSR00C | endbr-closes-short-first-entry-browse-between-sends | 0 | 59 | agrees |  |

## Disputed scenarios

None.

## Scenarios unusable after the second answer

They still fail the check (`tests/scenario-check.json`) after the other model was asked again with the lines of the check;
not repaired by hand. Their tests stay, red, and must not be used as acceptance until the hierarchical database has
its stores (D13).

| Program | Scenario | Problem |
|---|---|---|
| DBUNLDGS | copy-roots-and-children-verbatim | then.data_changes: store 'PASFILOP' is not a store or DD name of the legacy |
| DBUNLDGS | copy-roots-and-children-verbatim | then.data_changes: store 'PADFILOP' is not a store or DD name of the legacy |
| DBUNLDGS | copy-roots-and-children-verbatim | then.data_changes: store 'PADFILOP' is not a store or DD name of the legacy |
| DBUNLDGS | copy-roots-and-children-verbatim | then.data_changes: store 'PASFILOP' is not a store or DD name of the legacy |
| DBUNLDGS | child-gb-is-fatal | then.data_changes: store 'PASFILOP' is not a store or DD name of the legacy |
| DBUNLDGS | child-gsam-insert-fails | then.data_changes: store 'PASFILOP' is not a store or DD name of the legacy |
| PAUDBLOD | load-root-then-child-verbatim | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | load-root-then-child-verbatim | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | load-root-then-child-verbatim | then.data_changes: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | load-root-then-child-verbatim | then.data_changes: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | duplicate-root-is-not-replaced | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | root-insert-fw-returns-sixteen | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | duplicate-child-is-not-replaced | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | duplicate-child-is-not-replaced | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | child-insert-error-returns-sixteen | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | missing-parent-is-silently-skipped | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | missing-parent-is-silently-skipped | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | missing-parent-is-silently-skipped | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | invalid-packed-parent-key-is-silently-skipped | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | invalid-packed-parent-key-is-silently-skipped | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | negative-numeric-parent-key-is-used | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | negative-numeric-parent-key-is-used | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | root-read-error-displays-and-continues | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | child-read-error-displays-and-continues | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
| PAUDBLOD | child-read-error-displays-and-continues | given.data: store 'DDPAUTP0' is not a store or DD name of the legacy |
