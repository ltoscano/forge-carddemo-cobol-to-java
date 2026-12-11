NOT SOUND

1. **[blocking] The CICS census is wrong, including transaction boundaries and updates.** I reran `python3 .claude/skills/pre-analysis-2-java/scripts/inventory.py legacy`: exit 0; stdout is byte-identical to `pre-analysis/inventory.json`. However, the script scans individual lines (`.claude/skills/pre-analysis-2-java/scripts/inventory.py:95`) and misses commands split after `EXEC CICS`. Normalizing fixed-format source across lines gives **240 commands**, also present in the saved legacyscan `deps.json`, rather than 207.

   | Count | Document | Reproduced | Source example missed |
   |---|---:|---:|---|
   | SYNCPOINT | 7 | 16 | `legacy/app/cbl/COACTUPC.cbl:952` |
   | REWRITE | 2 | 5 | `legacy/app/cbl/COACTUPC.cbl:4065` |
   | XCTL | 13 | 32 | `legacy/app/cbl/COMEN01C.cbl:184` |
   | ENDBR | 5 | 6 | `legacy/app/cbl/COCRDLIC.cbl:1375` |
   | HANDLE | 10 | 11 | `legacy/app/cbl/COADM01C.cbl:77` |

   **Correction:** fix the inventory scanner and all dependent counts, especially `suggested-destination-stack.md:95`, `:155`, `:156`, and the “covered” check at `:331`. Reconcile both extractors automatically.

2. **[important] Additional factual claims cannot be reproduced as written.**

   | Claim | Evidence and correction |
   |---|---|
   | 88 lines reference `DFHCOMMAREA` (`suggested-destination-stack.md:96`) | `rg -n DFHCOMMAREA legacy` produces **51 lines**. Replace 88, including its repetition at `:155`. |
   | `.INIT` contains 350 zero bytes (`:135`) | Reading the entire file gives **342 × `00`, seven × `F0`, one × `F1`**. Offsets 342–349 contain `F0 F0 F0 F0 F0 F1 F0 F0`. Correct the fixture description; examining only the first three `xxd` lines missed this. |
   | Non-determinism occurs in 14 categories (`:108`) | The saved JSON has **253 occurrences in 11 distinct categories**. Fourteen is the number of configured patterns, several sharing a category (`collaterals/legacyscan/configs/carddemo.yaml:69`). |
   | Ten SDSF steps perform file close/open (`:185`) | **Eight** do; two perform program/map `NEWCOPY`: `legacy/samples/jcl/BMSCMP.jcl:46`, `legacy/samples/jcl/CICCMP.jcl:49`. |
   | 21 screen programs are in `app/cbl` (`:76`) | There are **17 base screen programs**, four optional-module screen programs, three MQ programs, and the linked helper COPAUS2C. COPAUS2C receives a COMMAREA (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:73`). Rewrite the family description. |
   | 13 KSDS “definitions” (`:102`) | There are **13 distinct cluster names but 14 definition statements**: TRANSACT is defined in both `legacy/app/jcl/TRANFILE.jcl:49` and `legacy/app/jcl/TRANBKP.jcl:54`. Distinguish objects from occurrences. |

   **Correction:** replace these claims and make each count’s unit and scope explicit. The file-kind totals reproduce; that does not establish semantic completeness.

3. **[important] DB2 cursor behaviour is invented from unrelated text matches.** `suggested-destination-stack.md:109` reports eight lines containing `WITH HOLD`/`FOR UPDATE`, then `:171` requires preserving those cursor semantics. There are **zero SQL `WITH HOLD` clauses and zero SQL `FOR UPDATE` clauses**. The eight matches are comments or messages about updates. Both actual cursor declarations lack those clauses (`legacy/app/app-transaction-type-db2/cbl/COTRTLIC.cbl:338`, `:354`).

   **Correction:** remove the unsupported requirement. Extract SQL blocks before classifying clauses. Preserve actual predicates, ordering, isolation and error handling instead.

4. **[minor] The wait utility’s input contract is misstated.** The map calls it a `PARM` value and leaves its unit unverified (`suggested-destination-stack.md:179`). COBSWAIT reads **SYSIN**, and the job supplies `00003600`, explicitly documented as 36 seconds (`legacy/app/cbl/COBSWAIT.cbl:36`; `legacy/app/jcl/WAITSTEP.jcl:20`, `:25`).

   **Correction:** specify an eight-character SYSIN value in centiseconds and test parsing and conversion.

5. **[important] JES internal-reader submission from batch has no adequate counterpart.** The map covers CICS submission through `JOBS`, but treats IEBGENER as a copy tasklet. INTRDRJ1 copies a JCL member to `SYSOUT=(A,INTRDR)`, launching INTRDRJ2 (`legacy/app/jcl/INTRDRJ1.JCL:14`). A file copy does not preserve that behaviour.

   **Correction:** add the batch-to-job submission edge, its asynchronous execution contract, and the three FTP-test datasets used by `legacy/app/jcl/INTRDRJ2.JCL:9`. Alternatively, explicitly exclude this workflow.

6. **[minor] Some file types have neither a map entry nor an explicit disposition.** `pad.awk` is identified as a developer script, but the exclusion row names nine shell scripts, markers and zips; it does not explicitly dispose of AWK, the catalog snapshot, repository documentation or diagrams (`legacy/scripts/pad.awk:1`; `legacy/app/catlg/LISTCAT.txt:1`; `suggested-destination-stack.md:192`).

   **Correction:** add a complete manifest disposition: migrated, reference evidence, documentation retained, or excluded.

7. **[important] Retiring shell scripts would discard business orchestration.** They do more than submit arbitrary jobs. For example, the full-batch script orders refreshes, posting, interest calculation, backup, combination, index construction and reopening (`legacy/scripts/run_full_batch.sh:13`, `:47`, `:66`). The proposed “one flow per scheduler folder” does not establish coverage of these chains.

   **Correction:** inventory script-defined workflows separately, reconcile them with both scheduler exports, and map every workflow before retiring its script.

8. **[blocking] The CICS transaction counterpart changes recovery and visibility semantics.** Every supplied file definition has `RLSACCESS(NO)`, `READINTEG(UNCOMMITTED)` and `RECOVERY(NONE)`; see `legacy/app/csd/CARDDEMO.CSD:2`, `:3`, `:9`, with equivalent definitions for the other files. Yet the proposal treats SQL transactions and rollback as preserving the original (`suggested-destination-stack.md:156`).

   COACTUPC rewrites the account, then the customer, and requests rollback if the second rewrite fails (`legacy/app/cbl/COACTUPC.cbl:4065`, `:4085`, `:4099`). With the supplied nonrecoverable file definitions, assuming that rollback reverses both writes is unjustified. IBM distinguishes lock and recovery behaviour for recoverable and nonrecoverable files. [IBM READ processing](https://www.ibm.com/docs/en/cics-ts/6.x?topic=overview-read-request-processing)

   **Correction:** specify recovery, intermediate visibility and lock release per resource. Test failure after the first write and decide explicitly whether atomic PostgreSQL behaviour is a deliberate change.

9. **[blocking] IMS checkpoint support is required, not hypothetical.** The document says checkpoint/restart behaviour is “if used (not verified)” (`suggested-destination-stack.md:175`). CBPAUP0C invokes checkpoints according to configurable frequencies and handles checkpoint failure (`legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160`, `:201`, `:355`). The proposed DL/I API omits CHKP.

   The schema also needs the child’s unique sequence field, not merely an arbitrary twin-order column: `PAUT9CTS,SEQ,U` is declared at `legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:37`.

   **Correction:** add checkpoint commit/position/error semantics and both segment key constraints to the repository API, schema extractor and reference runtime.

10. **[important] Three different IMS interchange formats are insufficiently distinguished.** GSAM records are 100/200 bytes (`legacy/app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD:27`; `PADFLDBD.DBD:27`). PAUDBUNL’s child output is **206 bytes**, including a six-byte packed parent key (`legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:46`; `jcl/UNLDPADB.JCL:55`). DFSURGU0 produces a separate VB HD-unload format (`legacy/app/app-authorization-ims-db2-mq/jcl/DBPAUTP0.jcl:25`).

    **Correction:** define separate decoders, encoders and round-trip fixtures. A segment-layout parser alone cannot establish that the supplied HD unload is loadable.

11. **[important] MQ preservation omits observable message properties.** COPAUA0C explicitly sends nonpersistent replies with expiry 50, sets reply message type, clears reply destinations and preserves correlation bytes (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:744`). CODATE01 also assigns the original message ID (`legacy/app/app-vsam-mq/cbl/CODATE01.cbl:373`). These are absent from the map’s preservation contract.

    Selecting `CLIENT_ACKNOWLEDGE` alone also does not establish acknowledgment on receipt: Spring’s listener container normally acknowledges after successful listener execution. [Spring listener acknowledgment behaviour](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/jms/listener/AbstractMessageListenerContainer.html)

    **Correction:** specify TTL units, delivery mode, message type, binary identifier mapping and explicit early acknowledgment. Add crash tests before database work, after database work and before reply publication.

12. **[important] The browse counterpart incorrectly generalizes STARTBR to GTEQ.** The proposal uses `WHERE key >= ?` (`suggested-destination-stack.md:157`), but COBIL00C’s STARTBR does **not** specify GTEQ and has a NOTFND branch (`legacy/app/cbl/COBIL00C.cbl:443`, `:454`). COCRDLIC explicitly specifies GTEQ (`legacy/app/cbl/COCRDLIC.cbl:1129`).

    The AIX counterpart also proposes `(alternate key, primary key)` while its own preservation column says that order differs (`suggested-destination-stack.md:165`).

    **Correction:** implement command-specific positioning and duplicate ordering. Test missing starting keys, reversing direction, duplicate keys and index rebuilds.

13. **[important] Batch failure and completion semantics are conflated.** The proposed process exit code equals the legacy return code/abend, and any failure deletes abnormal-disposition outputs (`suggested-destination-stack.md:162`). But an application return code and an abend are different outcomes: CBPAUP0C returns 16 through GOBACK (`legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380`), while CBACT04C requests abend 999 (`legacy/app/cbl/CBACT04C.cbl:628`). A portable container process exit status cannot directly represent every mainframe abend code.

    Spring Batch chunk transactions can also change already-written effects: posting updates category balance, account and transaction data in sequence (`legacy/app/cbl/CBTRN02C.cbl:440`).

    **Correction:** retain structured legacy completion metadata separately from container exit status. Define normal versus abnormal DD disposition and failure effects at each write boundary.

14. **[important] The SORT contract omits numeric and editing semantics.** PRTCATBL uses `ZD` fields and an `EDIT=(TTTTTTTTT.TT)` output transformation (`legacy/app/jcl/PRTCATBL.jcl:47`, `:56`); TRANREPT sorts a ZD card number (`legacy/app/jcl/TRANREPT.jcl:41`). The map principally promises EBCDIC CH ordering and an unspecified byte comparator (`suggested-destination-stack.md:184`).

    **Correction:** inventory each control-card operation and preserve typed comparisons, numeric signs, editing, concatenated inputs and output lengths. Include executable utility reference cases.

15. **[important] Spring Security defaults do not preserve the supplied sign-on contract.** The legacy uppercases both user ID and password before comparison (`legacy/app/cbl/COSGN00C.cbl:132`). Its shown wrong-password branch redisplays the screen without a retry counter (`:241`). The map instead mentions unspecified “lockout behaviour” and omits password normalization (`suggested-destination-stack.md:190`). RACF also contains a group-membership operation beyond transaction authorization (`legacy/samples/jcl/RACFCMDS.jcl:29`).

    **Correction:** specify normalization, fixed-length comparison, failure messages, session/role behaviour and the disposition of RACF groups. Label stronger authentication or lockout as a behaviour change.

16. **[important] External effects and application topology remain unresolved.** FTP actually transfers to a remote destination in ASCII mode (`legacy/app/jcl/FTPJCL.JCL:36`, `:40`); leaving a file on a volume does not perform it. Likewise, text-only PDF comparison weakens the output contract (`suggested-destination-stack.md:187`). These are proposed changes, not preservation.

    CORPT00C submits a report asynchronously (`legacy/app/cbl/CORPT00C.cbl:517`), but the topology supplies neither an online-to-batch launcher interface nor online access to the datasets volume (`suggested-destination-stack.md:258`, `:262`). Host cron/CI also remains an unspecified external component (`:189`).

    **Correction:** name the deployable launch, scheduling and transfer mechanisms; specify credentials, parameters, failures and output ownership. Record PDF/layout and maintenance-window deviations explicitly.

17. **[blocking] Not every component has an image and a pinned version.** The reference image uses floating `debian:trixie-slim`; the analysis image has no Python tag; ripgrep is unversioned (`suggested-destination-stack.md:213`). Application images have base tags but no artifact identifiers. Compose, enforcement plugins, ArchUnit, and proposed parser/precompiler tooling lack complete version assignments.

    **Correction:** supply an image/artifact lock manifest covering runtime, build, analysis, reference and test infrastructure, with exact versions, image digests, platform and dependency locks. Resolve the explicit “not verified” entries before claiming a pinned stack.

18. **[important] Release verification is only partial; image and assembled-stack compatibility are unproved.** `pre-analysis/versions.md:3` contains a reported lookup, without saved registry responses or manifests. My independent checks established the following:

    | Components | What I could verify |
    |---|---|
    | Temurin 25.0.5.1+2 | Release exists. [Temurin releases](https://github.com/adoptium/temurin25-binaries/releases) |
    | Boot 4.2.0 / Java 25 / Maven 3.10.2 | Boot documents Java 17–27 and Maven ≥3.6.3; Maven lists 3.10.2. [Boot requirements](https://docs.spring.io/spring-boot/system-requirements.html), [Maven history](https://maven.apache.org/docs/history.html) |
    | Batch 6.1.0, Framework/JDBC/JMS 7.1.0, Artemis client 2.57.0, Flyway 12.11.0, Testcontainers 2.0.5, managed pgjdbc 42.7.14 | Listed in Boot 4.2.0’s managed coordinates. This verifies dependency management, not application execution. [Boot coordinates](https://docs.spring.io/spring-boot/appendix/dependency-versions/coordinates.html) |
    | PostgreSQL 18.7 | Release/support listing exists. [PostgreSQL versioning](https://www.postgresql.org/support/versioning/) |
    | pgjdbc 42.7.15 | Release exists; driver documentation supports PostgreSQL 8.4+ and Java 8+. The document’s claim that server versions are not stated is inaccurate. [pgjdbc downloads](https://jdbc.postgresql.org/download/), [release notes](https://jdbc.postgresql.org/changelogs/2026-11-23-42.7.15-release/) |
    | Artemis 2.57.0 / Testcontainers integration | Broker release exists; Testcontainers 2.0.5 explicitly adds support for `apache/artemis`. [Artemis download](https://artemis.apache.org/components/artemis/download/), [Testcontainers release](https://github.com/testcontainers/testcontainers-java/releases/tag/2.0.5) |
    | Angular / Node | Angular 22 supports Node 26; Node 26.13.1 exists. Exact Angular 22.3.0 package retrieval failed, although Angular’s documentation identifies itself as that build. [Angular compatibility](https://angular.dev/reference/versions), [Node release](https://nodejs.org/en/blog/release/v26.13.1) |
    | GnuCOBOL 3.2-3, PyYAML 6.0.4, PDFBox 3.0.8, nginx 1.30.6, SonarQube 26.11.0.134175 | Package/release listings exist. [Debian](https://sources.debian.org/src/gnucobol3/), [PyYAML](https://pypi.org/project/PyYAML/6.0.4/), [PDFBox](https://pdfbox.apache.org/download.html), [nginx](https://nginx.org/en/CHANGES-1.30), [SonarQube](https://github.com/SonarSource/sonarqube/releases/tag/26.11.0.134175) |
    | Flyway/PostgreSQL | Current documentation lists PostgreSQL 18 as verified, but does not establish that exact 12.11.0/18.7 combination was tested here. [Flyway PostgreSQL support](https://documentation.red-gate.com/fd/postgresql-database-277579325.html) |

    **Correction:** replace blanket “verified” labels with release-existence, documented-compatibility, registry-resolution and executed-integration statuses. Save exact evidence. None of the exact Docker tags was independently verified.

19. **[important] The clean-clone build claim is unsupported.** `suggested-destination-stack.md:266` promises `docker compose up --build`; `:271` runs `mvn verify` during image construction, including Testcontainers tests, while `:275` merely proposes host-socket access or a different CI arrangement. No Dockerfile, Compose file or successful build demonstrates that arrangement.

    **Correction:** define a concrete build/test execution path and verify it. A socket mounted into a running test container is not automatically available to Dockerfile build steps.

20. **[important] Recorded tool execution does not justify the coverage labels.** Evidence supports execution of the inventory, legacyscan `all`, golden and comparator commands. The unit log records **three synthetic tests** passing (`pre-analysis/collaterals/legacyscan/unittest.log:135`); the golden log records one program and 52 lines (`golden.log:1`); comparator logs record equality and one detected difference. Golden source/input/output hashes match the current files.

    However, “CICS inventory covered” accepts the wrong 207 total, and “non-determinism covered” has no completeness test (`suggested-destination-stack.md:331`, `:333`).

    **Correction:** distinguish “ran here” from “capability validated.” Require source-derived expected cases and missing/extra-result detection.

21. **[blocking] The executable-reference gap includes additional batch and assembler families.** The stated 30-program gap overlooks:

    - CBACT01C calling assembler COBDATFT (`legacy/app/cbl/CBACT01C.cbl:231`);
    - COBSWAIT calling assembler MVSWAIT (`legacy/app/cbl/COBSWAIT.cbl:38`);
    - CBSTM03A dereferencing z/OS control blocks (`legacy/app/cbl/CBSTM03A.CBL:266`).

    Neither assembler execution nor a reference adapter for these programs appears in the tooling plan. `cobc --list-system` contains none of COBDATFT, MVSWAIT, CEE3ABD or CEEDAYS. Error-path LE calls therefore need support too. Online programs combining CICS and SQL need a combined runtime/precompiler path, not independent CICS and DB2 candidates.

    **Correction:** add explicit executable-reference plans for these families and nested helpers. Expand the known support-gap count by at least those three batch programs. A source-derived stub and a source-derived Java implementation are not independent evidence of original-platform behaviour.

22. **[blocking] The comparator demonstrably passes corrupted output.** `collaterals/legacyscan/legacyscan/charrun.py:19` skips FILLER, and `:20` compares only declared field slices. Calling its `compare()` against the current CBACT02C fixture:

    - appending `CORRUPTION` to a data line returned `[]`;
    - changing a FILLER byte at offset 91 returned `[]`.

    Both mean equality. Runtime exit status and stderr are not compared either (`:35`).

    **Correction:** compare record lengths, filler and all unmasked bytes; distinguish text normalization from binary comparison; compare completion status and expected side effects. Add these negative cases before using parity results.

23. **[important] The golden runner can report tool success after program failure and ignores configured compiler flags.** It records `r.returncode` but unconditionally returns 0 (`collaterals/legacyscan/legacyscan/golden.py:82`, `:95`). Compilation at `:67` ignores the configured IBM dialect/flags (`collaterals/legacyscan/configs/carddemo.yaml:88`).

    **Correction:** apply and record compiler/runtime settings, validate expected completion status, capture stderr/output datasets, and distinguish a valid expected-failure fixture from an unsuccessful reference run.

24. **[important] The scheduler graph silently loses six job instances.** Parsing the supplied Control-M XML gives **15 JOB elements**, while saved `scheduler_jobs` contains **9 entries**. CLOSEFIL, WAITSTEP and OPENFIL each occur in three folders. The extractor keys solely by job name and overwrites prior instances (`collaterals/legacyscan/legacyscan/extractors/controlm.py:14`). It also discards negative OUTCOND actions and calendar/retry attributes.

    JCL extraction separately omits COND and inline control-card content (`collaterals/legacyscan/legacyscan/extractors/jcl.py:36`).

    **Correction:** key scheduler instances by folder and job identity; retain condition lifecycle, calendars, retries and cross-folder edges. Test all 15 instances and actual JCL branching.

25. **[important] Capability priorities lack enforceable prerequisites.** Section 7 lists proposed tools without clearly saying when equivalent evidence is indispensable.

    | Capabilities | Can migration proceed without the capability? |
    |---|---|
    | Inventory, COPY resolution, program/data/job graphs | Exploration can; complete scope and safe partitioning cannot. Manual equivalents must be exhaustive. |
    | Record layouts, schema extraction, BMS inventory | Implementation can start; trustworthy codecs, loaders and screen parity cannot finish. |
    | Non-determinism identification | Only if equivalent manual identification and controlled fixtures exist. |
    | Batch, DB2, CICS, IMS, MQ executable references | Code can be written; executable parity cannot be claimed without an independent reference or explicitly accepted weaker criterion. |
    | Reference validation against the real platform | A rules checklist cannot itself validate platform equivalence. |
    | Comparator/masks and loader round trips | Required for the stated parity and byte-preservation claims. |
    | Stack conformance checks | Required before claiming conformance; a specific checker product is replaceable. |

    **Correction:** attach an acceptance gate to each capability. Add utility/JCL references, assembler/LE support, fault injection, concurrency and restart tests. ProLeap, cb2xml, JRecord and SonarQube are replaceable implementation choices, not demonstrated necessities.

26. **[important] Every conformance rule needs a stronger executable definition.** The YAML at `suggested-destination-stack.md:355` contains descriptions, not implemented checks. Each rule is mechanically checkable only within a defined scope:

    | Rule | Command/check needed | How the proposed check can pass despite violation |
    |---|---|---|
    | `java-lts` | Enforcer plus compiler/toolchain and runtime inspection | Maven runs on 25 while another toolchain compiles, or deployed runtime differs. |
    | `spring-boot` | Parse effective POM **and resolved dependencies**, assert exact versions | `help:effective-pom` prints successfully despite an unwanted version; overrides bypass parent matching. |
    | `spring-batch` | Assert resolved artifact versions against the locked BOM | `dependency:tree` succeeds while displaying mismatches. |
    | `postgres` | Inspect resolved image digest/server version and exact driver version | Artifact allow-list accepts the wrong driver version; tag prefix accepts unintended variants. |
    | `flyway` | Assert both core and PostgreSQL module, versions and migration execution | Allowed dependencies are present while migrations never run or the required module is absent. |
    | `spring-jdbc` | Assert dependencies and actual data-access boundaries | Allow-list passes while application code uses another access mechanism. |
    | `artemis` | Assert broker digest/version and client coordinates/version | Prefix `2.57.0*` admits additional tags; client version is not asserted. |
    | `angular` | Validate lockfile/resolved packages at exact 22.3.0 | Checking only the major permits different versions; `npm ls` does not inherently reject two UI frameworks. |
    | `testcontainers` | Assert exact modules, versions, scopes and executed tests | Test-scope dependency exists while integration tests are skipped. |
    | `base-images` | Parse Dockerfiles and fully resolved Compose for all profiles; inspect manifests | ARGs, overrides, external stages and test/helper images evade a line scan. |
    | `in-memory-db` | Enforce all resolved dependencies and inspect test configuration | Shaded/copied drivers or externally configured substitutes evade coordinates. |
    | `embedded-broker-substitute` | Check resolved dependencies, constructors and test endpoints | Old group IDs, shading or direct server construction bypass the named bans/class. |
    | `floating-point-amounts` | Inspect all monetary computation paths and codecs | Boxed floating types, code outside scanned packages, or Angular arithmetic escape the scan. |
    | `second-persistence-framework` | Dependency and packaged-class scans | Old `javax.persistence` or shaded implementations evade the listed groups. |
    | `second-web-framework` | Resolved Java/npm dependency and bundle checks | Other framework coordinates or vendored browser code pass the named bans. |
    | `other-brokers` | Resolved/package scans and endpoint configuration checks | Shaded clients or an indirect service bridge evade dependency names. |
    | `unpinned-images` | Require locked digests and reject unresolved image variables | The same line scan accepts mutable named tags without establishing immutable content. |
    | `module-boundaries` | Assert allowed Maven dependency edges and bytecode dependencies | An unused forbidden POM dependency passes ArchUnit; an acyclic dependency can still point in the forbidden direction. |

    **Correction:** implement exact assertions, bind them to mandatory CI execution, and give each a negative fixture exercising its stated escape route.

27. **[important] The rules do not enforce the promised migration behaviour.** A project could pass all listed dependency rules while omitting programs, screens, checkpoints, numeric truncation, EBCDIC ordering or report submission entirely. Security, Maven/Node/nginx tooling versions and several proposed counterparts also lack corresponding rules (`suggested-destination-stack.md:194`, `:355`).

    **Correction:** add manifest completeness and behavioural acceptance gates linked to component-map rows. Keep architectural dependency checks separate from claims of functional preservation.

28. **[important] User confirmation cannot be substantiated from this folder.** The folder contains the document’s assertion of a preselection and the quoted answer “Proceed,” but no independent record of the question and answer (`suggested-destination-stack.md:27`, `:40`). That does not let this reviewer verify confirmation of Angular, Java 25, PostgreSQL-for-IMS, Compose or exclusions. Nevertheless, detailed rules appear under `approved:` (`:356`), including additional architectural prohibitions.

    Rejecting an IBM MQ reference container solely because it is not open source (`:305`) also introduces a constraint absent from the stated exclusions at `:37`.

    **Correction:** retain these as proposals until confirmation evidence is available; distinguish required constraints, confirmed selections, implementation suggestions and unresolved deviations. Do not promote N-marked counterparts or new prohibitions into approved rules.

What I could not check and why:

- **Exact image availability, digests, architectures and runtime compatibility:** Docker Hub/API requests failed; shell network lookup failed; Docker daemon access was denied. PostgreSQL, Artemis, Temurin, Maven, Node, nginx-unprivileged and SonarQube tags therefore remain independently unverified.
- **A complete assembled build or migration:** no destination implementation, Dockerfiles, Compose configuration or executable conformance suite exists.
- **Original-platform behaviour:** no accessible CICS/IMS/DB2/MQ platform or captured interaction traces were supplied. Code page, compiler defaults, concurrency, recovery outcomes and platform-specific output remain unverified.
- **Missing implementations:** COCRDSEC and TXT2PDF cannot be reconstructed or behaviourally checked from absent sources.
- **Historical provenance and decisions:** the archive has no Git metadata; prior user exchanges and raw version-query responses are absent. Exact registry publication dates, several support-end dates and “latest” assertions in `pre-analysis/versions.md` could not all be reproduced.
- **Further tool reruns:** unit, golden and characterization CLI runs write files, so I inspected their evidence and exercised read-only in-memory comparison functions instead.

No files were modified.