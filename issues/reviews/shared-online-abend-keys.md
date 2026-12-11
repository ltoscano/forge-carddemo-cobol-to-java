# Review of #85 `shared-online-abend-keys`: merged

- **Checked**: `tools/queue.py review 85` (checks green, CLEAN, 15 files, 0 outside the unit, 0 missing); the description in full; the diff of `Functions`, `AbendRoutine`, `SymbolicMap`, `COCRDSLC`; the issue against the pull request.
- **Verified on the source**: no TRIM with LEADING/TRAILING in `legacy/app` (SA1); every FUNCTION LENGTH of a reference modification is wrapped in TRIM (`COACTUPC.cbl:1930-1933`, `COTRTUPC.cbl:882-885`, `COTRTLIC.cbl:1214-1217`), so SA4 gives up nothing; `csSetAty` matches `CSSETATY.cpy:17-27`; the COTRTUPC form moves '9999' to ABEND-CODE and abends with it, as `COTRTUPC.cbl:1675-1698`.
- **Found**: expected values of the functions come from a COBOL run in the reference image (87 inputs, command in the pull request); twelve mutations named, each turning a test red (not re-run here). COCRDSLC changes only in imports and one call; no test, scenario or reference touched. The pathfinder package is gone.
- **Shared parts**: the unit is the shared part; it builds nothing no program uses (TRIM LEADING/TRAILING left out for that reason).
- **Parity given up**: none beyond the reference runtime's reading of invalid NUMVAL text and of TRIM of blanks (length 0), which is what the parity tests judge by (SA2).
- **Done**: pull request #88 merged, issue #85 closed, branch deleted; SA1-SA9 copied to `decision-log.md`. No decision of the review's own.
- **Agent's run**: 1169.7 s, 4.99 USD (claude-opus-5-5; `issues/metrics/shared-online-abend-keys.md.metrics.json`).
- **Owed**: nothing for this unit; its eleven dependents are now unblocked by the merge.
