# Review of #58 `batch-dataset-jobs`: merged

- **Checked**: `tools/queue.py review 58` (checks green on head `d244b00`, CLEAN, 16 files, 0 outside the unit, 0 missing; lock unchanged); the description in full; the main diff of `Catalog`, `GenerationDataGroup`, `JobRun`, `Idcams`, `Iebgener`, `Sdsf`; the head of `DatasetJobsIT` and the change to `JobRunnerIT`.
- **Found**: expected values are read by the test from `legacy/app/data/EBCDIC/*.PS` or typed from the JCL; no test name, path or expected value in the main code; the one destination choice asserted (SDSF with no region, DJ4) is labelled as such. Two mutation runs named by the agent (7 and 6 of 12 red), not re-run here.
- **Verified**: `DEFGDGB.jcl:24-40` (LIMIT(5) SCRATCH, `IF LASTCC=12`), `REPTFILE.jcl:22-28` (LIMIT(10), no SCRATCH); the SDSF client against `destination/online/api.yaml:84-101`.
- **Shared parts**: `utility/Iebgener.java` (assigned to this module by JRR3, kept for #59, #60) and `utility/Sdsf.java` (kept for #61) stay in the batch module, worked one unit at a time (I8): no repetition, no shared unit.
- **Parity given up**: none silent; DJ3 (a group no IDCAMS defined has no limit) and DJ4 (SDSF return codes) stated, DJ7 and DJ8 not verified on z/OS.
- **Done**: pull request #188 merged (`b839e21`), issue #58 closed, branch deleted; DJ1-DJ10 copied; review row DJR1.
- **Agent's run**: 1473 s (`issues/metrics/batch-dataset-jobs.md.metrics.json`); tokens and cost not measured by the run, to be attached from the workflow transcript.
- **Owed**: the sequential samples are not put on the `datasets` volume by anything in the product, so the refresh jobs fail with DATA SET NOT FOUND under `docker compose run`; said on #64 (`end-to-end`), with #61 as the likely provider.
