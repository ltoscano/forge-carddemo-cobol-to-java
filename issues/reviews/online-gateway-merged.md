# Review of #57 `online-gateway` (resumed after M62): merged

- **Checked**: `tools/queue.py review 57` (checks green, CLEAN, 18 files, 0 outside the unit, 0 missing; the dependency lock changed: two Flyway artifacts in test scope, said in the description); the description in full; the diff of `Region`, `FileStates`, `Terminals`, `Csd`, `RegionController`, `RegionConfiguration`; where `TerminalGatewayIT` takes its expected values; the issue against the pull request.
- **Found**: none of the programs' logic is in the module; the region gives every task the region's `FileStates` and one `TaskUnitOfWork` (M62). The test reads its expected values from the CSDs, CLOSEFIL/OPENFIL and the scenarios of COSGN00C at run time; no expected value or test input special-cased in the code. Eight mutations named, each turning it red (not re-run here).
- **Shared parts**: nothing written that another unit would write; the region is the single gateway, and it uses `TaskUnitOfWork`, `FileBarrier`, `Programs` of the shared core.
- **Deviation from the issue**: START is not carried out (abend ASRA). No legacy program issues `EXEC CICS START` (only STARTBR): accepted, GR2.
- **Gap found in the review**: a broker failure after the commit reaches the client as a 500 and leaves the terminal on its previous transaction, while the description says it is logged: recorded, owed to the first unit that puts a message (CORPT00C), GR3.
- **Done**: pull request #86 merged (`5ec2ceb`), issue #57 closed, branch deleted, label `in-review` removed; G1-G14 copied to `decision-log.md`; review rows GR2, GR3.
- **Agent's runs**: first 1590.1 s, 6.99 USD; resumed 766.5 s, 1.87 USD (claude-opus-5-5; `issues/metrics/online-gateway*.metrics.json`). Not measured: `docker compose up` of the product with the region (not run by the agent nor here).
- **Owed**: GR3; START, if a later translation needs it (GR2).
