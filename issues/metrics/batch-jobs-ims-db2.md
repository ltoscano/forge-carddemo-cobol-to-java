# batch-jobs-ims-db2 (#60): note of the work

The jobs of the IMS and DB2 modules in the batch runner: CBPAUP0J, DBPAUTP0, LOADPADB, UNLDGSAM, UNLDPADB (under
the region controller DFSRRC00, `runner/ImsRegion.java`), MNTTRDB2 and TRANEXTR (TSO in batch with DSN RUN,
`utility/Tso.java`; DSNTIAUL, `utility/Dsntiaul.java`). The GSAM databases are the DDs of UNLDGSAM with the record of
their DBD. Test: `ImsDb2JobsIT`, 9 tests, each shown failing on a wrong expected value.

What took time: reading what the translations of the IMS programs decided (AU2, AU3, AUR3, PUD9), which decides what
the purge can do on the sample (it stops at the root of blanks, or abends U1041 when a summary empties) and makes the
periodic checkpoint impossible to assert in a run that ends. The first run of the test showed PUD9 at job level.

Decisions in the pull request: IJ1-IJ6. Owed to someone else: none required; if DBPAUTP0 must run in the product, the
HD unload of the loader has to be reachable from `batch` (IJ3).
