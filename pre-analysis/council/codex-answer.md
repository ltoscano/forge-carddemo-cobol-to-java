1. **S1 — DISAGREE.** Revise by exception. Approval does not establish technical correctness. For example, `suggested-destination-stack.md:186` accepts moving the reply message ID into another property, although `legacy/app/app-vsam-mq/cbl/CODATE01.cbl:373` explicitly sets that ID. That changes program-defined behaviour. Blanket approval conceals such contradictions.

2. **S2 — AGREE.** The schema fits the actual hierarchy and unique sequence fields (`legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:28–37`). Keep the repository limited to operations actually used. Include checkpoint semantics: `legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355` executes CHKP. JSONB does not inherently prevent ordered segment comparison; that rejection argument is false.

3. **S3 — DISAGREE.** Choose comparisons by operation and field type: EBCDIC bytes for character keys, numeric comparison for numeric SORT fields. `legacy/app/jcl/PRTCATBL.jcl:47–52` explicitly mixes ZD and CH. One cp037 comparator for everything contradicts those cards. The reference must execute with the correct comparisons; rearranging its final output cannot repair different execution paths.

4. **S4 — AGREE.** An internal trigger is sufficient. Preserve logical run dates, dependency conditions and their removal, rather than reducing everything to cron expressions (`legacy/app/scheduler/CardDemo.controlm:9–11`). Timer and command launches need a common policy preventing duplicate execution.

5. **S5 — DISAGREE.** Choose a file-scoped maintenance barrier. PostgreSQL does not make an entire refresh chain atomic. Removing exclusion permits mixed dataset generations, overwritten online edits and interleaving between posting’s three updates (`legacy/app/cbl/CBTRN02C.cbl:440–442`). The explicit closure commands are in `legacy/app/jcl/CLOSEFIL.jcl:26–30`. This changes successful business execution, beyond removing a storage restriction.

6. **S6 — DISAGREE.** Migrate it, but define a complete, explicit launch contract. POSTTRAN lacks CUSTFILE and CARDFILE (`legacy/app/jcl/POSTTRAN.jcl:28–42`); CBTRN01C opens both and abends if unavailable (`legacy/app/cbl/CBTRN01C.cbl:273`, `:309`). The proposed borrowed bindings cannot run it successfully.

7. **S7 — AGREE.** Do not invent business functionality for absent source. Retain the excluded transaction in the migration manifest: `legacy/app/csd/CARDDEMO.CSD:388–390` defines an enabled transaction. An exclusion must remain traceable even when no destination route exists.

8. **S8 — DISAGREE.** Choose owner-confirmed encoding **and reconciliation of fixture versions**. The copies already disagree in content: `legacy/app/data/ASCII/discgrp.txt:34` contains `00000{`, while the EBCDIC counterpart’s record 34, byte offset 1650, decodes under cp037 as `00150{`. Account record 49 also has different group IDs. The proposed gate blocks loading; changing code pages cannot reconcile different digits.

9. **S9 — DISAGREE.** Choose hybrid evidence: executable references where feasible, focused platform probes, existing captured outputs, and explicitly unverified source-derived expectations elsewhere. The categories also omit CBSTM03A’s treatment: it dereferences PSA/TCB/TIOT (`legacy/app/cbl/CBSTM03A.CBL:266–268`). Assembler stubs do not solve that. A second model supplies another interpretation, not independent execution evidence.

10. **S10 — AGREE.** Hashing alone cannot preserve retrieving the original value (`legacy/app/cbl/COUSR02C.cbl:169`). Preserve the actual asymmetry: sign-on uppercases entered credentials, while maintenance stores the entered password directly (`legacy/app/cbl/COUSR02C.cbl:228`). Uppercasing stored passwords would silently change authentication behaviour.

11. **S11 — DISAGREE.** Choose insertion order **with rebuild semantics**, verified against a reference. A lifetime row sequence misses subsequent BLDINDEX operations (`legacy/app/jcl/TRANIDX.jcl:52`; `legacy/scripts/run_full_batch.sh:62`). Even under the proposal’s own assumption that rebuilding establishes primary-key order, initial-load-only sequencing gives different duplicate pagination after a rebuild.

12. **S12 — DISAGREE.** Ask for compiler listings or installation options once per build family; retain a provisional profile only if unavailable. Omitted options do not prove installation defaults. `legacy/samples/proc/BUILDBAT.prc:35–36` specifies neither truncation nor arithmetic behaviour; `suggested-destination-stack.md:163` explicitly identifies their observable consequences.

13. **S13 — AGREE.** RECOVERY(NONE) is exactly the configuration exception the principle permits (`legacy/app/csd/CARDDEMO.CSD:9`). But “only failure paths” is false: `READINTEG(UNCOMMITTED)` at line 3 also affects concurrent visibility. Record and test that difference too.

14. **S14 — DISAGREE.** Allow focused MQ reference tests. The source requests syncpoint, conversion and waiting (`legacy/app/app-vsam-mq/cbl/CODATE01.cbl:296–299`); it does not define their implementation. One broker fixture is much lighter than a COBOL emulator and tests assumptions that source-derived cases merely repeat.

15. **S15 — DISAGREE.** Perform FTP through configured infrastructure and preserve its completion/failure outcome. Writing a volume file does not execute the explicit PUT (`legacy/app/jcl/FTPJCL.JCL:36–40`). For PDF, obtain representative originals and compare rendered layout; otherwise declare layout parity unresolved. Missing converter source (`legacy/app/jcl/TXT2PDF1.JCL:31`) does not make layout a configuration artefact.

16. **S16 — DISAGREE on the evidence.** Choose accurate provenance without another confirmation ritual. The checked-in log records context approvals (`decision-log.md:43–54`), not the claimed stack reapproval; `suggested-destination-stack.md:3` still says awaiting approval. Accept the supplied confirmation, but do not claim an audit record that is absent.

**Most dangerous: S5**, because it introduces new business interleavings; **S9**, because interpreted expectations can certify the same misunderstanding twice; **S15**, because it explicitly removes delivery and abandons an observable artefact contract.