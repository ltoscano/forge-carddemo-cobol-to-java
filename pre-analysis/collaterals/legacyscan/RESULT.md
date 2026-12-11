# legacyscan: what was tried and what was observed

Tool: `collaterals/legacyscan` (package `legacyscan`). Config used unchanged: `collaterals/legacyscan/configs/carddemo.yaml`
(it matches this tree: `legacy/app/...`). Python dependency installed in `.venv/` (PyYAML 6.0.4).

| Command (run from `collaterals/legacyscan/`) | Exit | Output |
| --- | --- | --- |
| `../../.venv/bin/python -m unittest discover -s tests -v` | 0 | `unittest.log` (synthetic repo, all tests pass) |
| `../../.venv/bin/python -m legacyscan all --repo ../../legacy --config configs/carddemo.yaml --out ../../pre-analysis/collaterals/legacyscan/all` | 0 | `all/` (deps.json, call-graph.txt, rw-matrix.md, jcl-steps.md, copybook-usage.md, inventory.txt, partition.*, nondeterminism.*, test-groups.json) |
| `../../.venv/bin/python -m legacyscan golden --repo ../../legacy --config configs/carddemo.yaml --out ../../pre-analysis/collaterals/legacyscan/golden-run` | 0 | `golden-run/golden/CBACT02C/` (expected.stdout 52 lines, manifest.json with sha256 of sources and inputs) |

## Checked by hand against the sources

- deps.json has 44 programs in 4 modules: matches the census (44 COBOL programs).
- CSD transactions: **22 found, 25 defined** (`rg -c 'DEFINE TRANSACTION'`: 18 + 2 + 2 + 3). Missing: CPVS, CP00
  (`app/app-authorization-ims-db2-mq/csd/CRDDEMO2.csd:49,59`) and CTTU (`app/app-transaction-type-db2/csd/CRDDEMOD.csd`).
  Cause read in `legacyscan/extractors/cics_csd.py`: the block delimiter is the regex lookahead `\n DEFINE ` (leading
  space); the optional modules' CSD files start `DEFINE` in column 1, so the first transaction's block swallows the rest
  of the file.
- CSD transaction CDV1 -> program COCRDSEC (`app/csd/CARDDEMO.CSD:211,390`): COCRDSEC is not in the tree. Reported
  correctly by the tool; a legacy fact.
- JCL: 48 jobs/procs parsed, the census has 61 JCL files: the 13 under `samples/` (9 jcl + 4 proc) are outside the
  config's module roots.
- JCL `PARM` is cut at the first comma: `CBPAUP0J` step shows `PARM=BMP`, the source is
  `PARM='BMP,CBPAUP0C,PSBPAUTB'` (`app/app-authorization-ims-db2-mq/jcl/CBPAUP0J.jcl:25`). The IMS batch programs
  started by `DFSRRC00` are therefore not linked to their jobs. Same for `DSN RUN PROGRAM(COBTUPDT)` under IKJEFT01
  (`app/app-transaction-type-db2/jcl/MNTTRDB2.jcl:30`): not linked.
- No DL/I or IMS-call extraction feeding the read/write matrix (deps has a `dli` flag only); SQL statements are
  extracted with table names (`COPAUS2C` INSERT `CARDDEMO.AUTHFRDS`).
- The reports are stamped "commit 67ee18d": that is the commit of the enclosing repository, not of the legacy
  (`legacy/` has no `.git`; the legacy is commit 59cc6c2 per `README.md`). Wrong provenance label.
- The partition perimeter is the `base` module only (`in_scope: false` for the three optional modules in the config),
  while this step's scope is the whole tree: the config would need the flags changed for the next step.
- golden: runs the legacy program with the **host** GnuCOBOL (`/opt/homebrew/bin/cobc`, 3.2.0) on the ASCII copy of the
  data, not in a container, and only for the one demo program configured (CBACT02C).

## Comparator (`characterize`) with a negative test

`characterize` looks for `deps.json` two levels above the golden directory (`legacyscan/charrun.py:32`), so the golden
run and the scan must share one `--out`. `deps.json` from `all/` was copied to `golden-run/` (no tool change).

| Run | Exit | Output |
| --- | --- | --- |
| actual = `expected.stdout` itself | 0 | `characterize: EQUAL` (`characterize-same.log`) |
| actual = `altered.stdout` (one character changed: `Aniya Von` -> `Aniya VoX`, record 1) | 1 | `1 differenze`, field `CARD-EMBOSSED-NAME`, record 1 (`characterize-altered.log`, `golden-run/golden/characterize-report.json`) |

The comparison is text-line based on a copybook layout (record length 150): suitable for DISPLAY output, not for
binary/packed records. The summary message is in Italian.

## Defects found by the adversarial review, confirmed by the author

- `characterize` accepts corrupted output: `compare()` on the CBACT02C fixture returns no difference for text appended
  to a record and for a changed FILLER byte (offset 91); exit status and stderr are not compared (`charrun.py:19-20,35`).
- `golden` returns 0 even when the legacy program fails (`golden.py:95`; the code is only recorded at `:82`) and does
  not pass the configured compiler flags (`carddemo.yaml:88`, `golden.py:67`).
- Control-M: the file has 15 `<JOB` elements, `scheduler_jobs` keeps 9 (jobs keyed by name, `extractors/controlm.py:14`);
  negative out-conditions, calendars and retries are dropped. JCL `COND` and in-stream control cards are not kept
  (`extractors/jcl.py:36`).
