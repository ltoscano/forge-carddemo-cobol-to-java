# Review of #6 `prog-COCRDUPC`: merged

- **Checked**: `tools/queue.py review 6` (both checks green on head `85f8c7f`, CLEAN, 5 files, 0 outside the unit, 0 missing); the description in full; the diff where it points: the commarea groups, `editName`, the REWRITE record (`cardUpdateRecord`), the failed RECEIVE, where CARDDAT comes from, literal values from the scenarios.
- **Found**: 47 of 47 scenarios green; CARDDAT through `task.files()` (M62); SYNCPOINT through `task.unitOfWork().commit()`. No expected value or test input in the code; no test, scenario or lock touched.
- **Shared parts**: the INSPECT CONVERTING of the 52 letters to spaces is written here and is needed again by COACTUPC (#28, `COACTUPC.cbl:1927, 2033`): merged and owed to next-wave before #28 opens (UPR1, as CW4). The commarea groups serve this program only.
- **Parity given up, stated**: the record stores CVV 0 where the legacy stores spaces after every save (UP2); letters in month/year make VALID-MONTH/VALID-YEAR false, not verified by execution (UP4).
- **Noted, not owed**: the failed-RECEIVE area is stated under `post_command_fields` here and `buffer_fields` in COCRDSLC; `Cics.area` takes the key, no wrong verdict.
- **Done**: pull request #104 merged (`8d8a600`), issue #6 closed, branch deleted, label `in-review` removed; U1-U6 copied as UP1-UP6; review row UPR1.
- **Agent's run**: 1048.8 s (`issues/metrics/prog-COCRDUPC.md.metrics.json`); tokens and cost attached from its transcript after the run.
- **Owed**: UPR1, before #28 opens. `main` not checked here: the loop checks it after the last review of the wave.
