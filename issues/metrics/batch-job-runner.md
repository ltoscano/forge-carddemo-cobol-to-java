# batch-job-runner (#44): stopped before writing

Checked: dependencies #43, #38 and #34 are closed. `main` is green on its last code commit (`486db88`).

Read: the issue, the contracts of `shared-core/.../program/`, decisions I8, P1, D17, D18, S3, S6, R12, I15
and I16, the 14 jobs, `app/proc/*`, both `REPROCT.ctl`, the oracle cases `CBTRN02C/posttran-step15` and
`CBTRN03C/tranrept-chain`, `ReferenceHarness` and the loader.

Stopped: REPRO from and into a KSDS needs a keyed file read and written as fixed-length cp037 records for
any table of `data/tables.json`. That applies to `TRANREPT.jcl:23-27`, `PRTCATBL.jcl:29-33`,
`TRANBKP.jcl:23-27`, `COMBTRAN.jcl:46-48` and `CREASTMT.JCL:59-61`, and SORT with a KSDS as SORTIN
(`CREASTMT.JCL:45`) needs the same. This code exists only in `loader` (`TableMap`, `RecordCodec`,
`KeyedFileLoader.load`/`unload`). `loader` is an application module, and the rule `module-boundaries` forbids
any module from using it (`ArchitectureTest.java:97`). Writing a copy in `batch` is what rule 4 of the issue
forbids. The proposed fix is a shared-core unit that moves the three classes into the shared core. The
options are in the comment on #44.

Written: nothing in the module. This note is the only file.
