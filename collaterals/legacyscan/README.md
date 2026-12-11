# legacy-analysis (package `legacyscan`)

Static analysis of legacy repositories (COBOL/CICS/JCL/VSAM/MQ) in independent modules. **Interface: repo path + YAML configuration file in, JSON with a documented schema out.**
The code contains no names of a specific repo: conventions live in `configs/*.yaml`. Dependencies: Python >= 3.10, PyYAML, `rg` (ripgrep), optional `cobc` (GnuCOBOL) for the golden fixtures.

## Commands
```
cd tools/legacy-analysis
python3 -m legacyscan scan            --repo REPO --config CFG --out OUT   # deps.json + call-graph.txt rw-matrix.md jcl-steps.md inventory.txt copybook-usage.md
python3 -m legacyscan partition       --repo REPO --config CFG --out OUT [--param THETA_READ_SHARE=0.7]   # partition.json + partition-report.md (requires deps.json)
python3 -m legacyscan nondeterminism  --repo REPO --config CFG --out OUT   # nondeterminism.{raw.tsv,md,json}
python3 -m legacyscan test-groups     --repo REPO --config CFG --out OUT   # test-groups.json
python3 -m legacyscan golden          --repo REPO --config CFG --out OUT   # golden/<program>/ (cobc); exit 2 if cobc is missing
python3 -m legacyscan characterize    --repo REPO --config CFG --out OUT --golden-dir OUT/golden/<prog> --actual FILE   # exit 0 equal / 1 differences / 2 corrupted fixture
python3 -m legacyscan all             --repo REPO --config CFG --out OUT   # scan+partition+nondeterminism+test-groups
# command-line config override:  --set partition.messaging.enabled=false
python3 -m unittest discover -s tests -v                                   # tests on a synthetic repo
```

## Structure
`legacyscan/config.py` (config) - `plugins.py` (Extractor interface) - `cobolutil.py` (fixed format, COPY, field layout) - `extractors/{copybooks,cics_csd,cobol,jcl,controlm}.py` (parsers: COPY/INCLUDE, CALL, SELECT-ASSIGN, EXEC CICS, EXEC SQL, MQ API, JCL, CSD definitions, scheduler) - `graph.py` (dependency graph + R/W matrix) - `partition.py` (rules R0..R15) - `nondeterminism.py` - `testgroups.py` - `golden.py` - `charrun.py` (characterization runner) - `cli.py`. `schemas/` = output schemas. `configs/` = conventions.

## Configuration schema (see `configs/example-generic.yaml`, commented)
`name`, `encoding`; `modules[{id,root,in_scope,dirs{type:[subdir]}}]`; `cobol{extensions,copybook_extensions,fixed_format,layout_regex,system_copybook_prefixes,dynamic_target_tables{variable_regex,table_copybooks}}`;
`jcl{proc_suffix}`; `scheduler{controlm_extensions}`; `datasets{prefix,canon_suffix_regex}`; `partition{params,labels,shell{navigation,kernel,consumers},messaging{enabled,call_regex,only_modules,label}}`;
`nondeterminism{globs,patterns[{cat,regex}]}`; `test_groups{entry_program,max_path}`; `golden{demo{program,source_glob,copybook_dirs,case{record_layout,mask},input_dd{DD:{source,record_len,key_offset,key_len}}}}`; `extractors[{module,class,replace}]`.

## Output schemas
`schemas/deps.md`, `partition.md`, `test-groups.md`, `nondeterminism.md`, `golden.md`.

## Partition rules (same order of precedence as the code)
All deterministic: inputs sorted alphabetically, ties always broken by name. Parameters (defaults): `W_WRITE=3, W_DELETE=3, W_REWRITE=1, THETA_READ_SHARE=0.60, NAV_MIN_FANOUT=5, KERNEL_COPYBOOK_MIN_CONTEXTS=3`.
- **R0** perimeter = programs of the modules with `in_scope: true`. **R0b** (if `partition.messaging.enabled`) the programs that call the MQ API (`call_regex`) in the `only_modules` modules enter the perimeter and go to the messaging context, with precedence over everything.
- **R1** data entities = defined VSAM datasets (CSD DEFINE FILE or IDCAMS DEFINE CLUSTER) with a canonical name (`datasets.prefix` and `canon_suffix_regex` removed).
- **R2** accesses: every READ/WRITE/REWRITE/DELETE/STARTBR/READNEXT/READPREV (CICS or COBOL file) is linked to an entity via SELECT-ASSIGN/ddname->DSN of the JCL or via CICS FILE->CSD; CALLs propagate the accesses of the callee to the caller.
- **R3** writers of an entity = programs with WRITE/REWRITE/DELETE. **R4** subsumption: if writers(E) is a subset of writers(F) then E is absorbed into F (maximum Jaccard, then name; equal sets: the greater is absorbed into the lesser).
- **R5** a writer program goes to the context with the maximum score (WRITE=3, DELETE=3, REWRITE=1 per access), ties broken by name.
- **R6/R6b** entities without a writer: owner = context most voted by the readers already assigned with R5/R8 (ties broken by name); R6b after R8.
- **R7** no data access and XCTL to >= `NAV_MIN_FANOUT` distinct programs -> navigation context.
- **R8** read-only: read share per owner context; if the maximum share >= `THETA_READ_SHARE` and strictly dominant -> that context, otherwise **R8x** -> consumers context. A callee with a single caller is left to R12.
- **R9** a program that submits a job/PROC (EXEC CICS WRITEQ TD / submit) follows the COBOL programs executed by the job (majority vote).
- **R10** no data access, no map, no XCTL -> kernel. **R11** remainder -> consumers.
- **R12** callee (with its own accesses) follows the single assigned caller.
- **R13** copybook classification: system (system prefix), shared-kernel (>= `KERNEL_COPYBOOK_MIN_CONTEXTS` contexts), context-local.
- **R14** minimal contracts: for each context, published entities (owned) and consumed entities (read from other owners), fields from the copybook layouts.
- **R15** metric `M_domain = programs + outgoing XCTL edges + domain in/out edges` (shell contexts navigation/kernel excluded); eligible for the skeleton = non-shell context with at least one owned entity; choice = min `M_domain`, then min programs, then label.
- **Sensitivity**: full recomputation varying one parameter at a time (thresholds in `partition.py::_compute`, final section of the report).

## How to add an extractor / support for a new language or repo structure
1. New folder structure: a config with other `modules[].dirs` and extensions is enough.
2. New language (e.g. PL/I): create a class extending `legacyscan.plugins.Extractor` (`name`, `kind`, `extract_all(repo, cfg, ctx) -> dict`) that produces `programs[NAME]` with the same keys as the schema (at least `path, module, calls, calls_line, selects, file_io, cics, copies, mq, is_cics, loc`), and declare it in the config: `extractors: [{module: my_pkg.my_mod, class: PliExtractor, replace: cobol}]` (`replace` replaces the built-in extractor with that `name`; without `replace` it is added). `partition`/`testgroups` only read `deps.json`, so they do not change.
3. New sources of non-determinism: add patterns in `nondeterminism.patterns`.

## Reconciling with bc-method (another partitioner, `tools/bc-method/partition.py`)
`tools/bc-method/partition.py` and `legacyscan partition` are **independent implementations** (neither imports the other) with differently numbered rules. On CardDemo they agree on 26 of the 31 base programs; they differ on CBACT03C, CBACT04C, CBSTM03A, CBSTM03B, CBTRN02C: bc-method gathers them in a batch context (rule "batch that writes or touches several groups"), `legacyscan` assigns them to the data owner (R5/R8/R12). The rules were not changed to force agreement. To reconcile them:
1. **Mechanical comparison**: a script compares `partition.json` with the bc-method `contexts.json` and produces the table of differences (the mapping bc-context -> legacyscan-contexts is written by hand in the script, because the two use different labels and granularity). The script is not part of this repository; the outcome is documented in `docs/bounded-contexts.md`.
2. **Project choice to be made** (not technical): "batch as a context" (bc-method) or "batch follows the data owner" (legacyscan). In legacyscan the bc-method behaviour is obtained by adding a rule with precedence before R5 (via `extractors`/post-processing of `partition.json`, for example: every program without a CSD transaction that writes or touches more than one entity -> batch context); it is not implemented. This is open decision D1 (`docs/open-decisions.md`).
3. **Unification**: use the `legacyscan scan` extractor as the only source of `deps.json` and let both partitioners read `deps.json`, or port the bc-method rules as a second mode of `legacyscan partition` with a single numbering. Open decision (see `docs/bounded-contexts.md`, open point 5, and P1 in the bc-method document).
