# Commands of the references step

Run from `experiment-03/`. Nothing was installed, built or downloaded in this run: the reference compiler
image `carddemo-cobol-reference:local` was already on the host, built by the foundation step from
`destination/tools/cobol-reference/Dockerfile` (GnuCOBOL 3.2-3 on the digest-pinned Debian trixie base),
service `cobol-reference` of the Compose project `carddemo`. To rebuild it:
`docker compose -f destination/compose.yaml --profile tools build cobol-reference`; to remove it:
`docker image rm carddemo-cobol-reference:local`.

```bash
R=.claude/skills/legacy-references/scripts/reference.py
# 1. the data step verifies
python3 .claude/skills/data-2-java/scripts/stores.py build --legacy legacy --contexts bounded-contexts/contexts.json \
    --cards program-cards --layouts data/layouts.json --out data/stores.json --decisions data/decisions.json --verify
#    -> verify: stores.json matches the inputs and the decisions
# 2. translation round trip and plan
python3 $R selftest --legacy legacy --stores data/stores.json --layouts data/layouts.json
#    -> selftest: 12 samples translated to the run code page and back, 0 different
python3 $R plan --legacy legacy --cards program-cards --stores data/stores.json --layouts data/layouts.json --out references
#    -> plan: 19 batch programs and subprograms; 14 can be run off the mainframe, 5 cannot; 13 need a stub; 2 files with a problem
# 3. inputs written for the constructed cases (each script says which records and fields it changes)
python3 references/cases/COBSWAIT/waitstep-wait/make_stdin.py .
python3 references/cases/CBTRN01C/unknown-card-and-account/make_inputs.py
python3 references/cases/CBTRN02C/validation-rejects/make_inputs.py
python3 references/cases/CBTRN02C/duplicate-tran-id/make_inputs.py
#    the next one reads the outputs of CBTRN02C/posttran-step15: run that case first; it changes 2 volatile
#    bytes per record at every run, so rerun this script only on purpose, then the cases of CBTRN03C
python3 references/cases/CBTRN03C/tranrept-chain/make_inputs.py
for c in date-outside-range unknown-card unknown-type unknown-category; do python3 references/cases/CBTRN03C/$c/make_inputs.py; done
#    the cases invented by the adversarial review (step 9) that the legacy and the translation answer the same,
#    promoted on 2026-12-03 (14 cases; each script says which records and fields it changes)
for c in temp-bal-overflow add-overflow boundaries empty-dalytran create-then-update; do python3 references/cases/CBTRN02C/$c/make_inputs.py; done
python3 references/cases/CBTRN02C/xref-customer-differs/make_inputs.py    # built after the review, for its break 3 (#212)
for c in large-delay largest-delay zero-delay two-cards; do python3 references/cases/COBSWAIT/$c/make_stdin.py .; done
for c in empty-file one-record-largest-values; do python3 references/cases/CBACT03C/$c/make_inputs.py; done
for c in empty-file one-record-largest-key key-zero-and-leading-spaces; do python3 references/cases/CBCUS01C/$c/make_inputs.py; done
# 4. every case, twice each, in the container (35 cases, about 1 minute on this host)
python3 $R run --legacy legacy --layouts data/layouts.json --out references --image carddemo-cobol-reference:local --all
#    -> run: 35 cases, 35 ok, 0 failed
# 5. coverage
python3 $R coverage --legacy legacy --out references
#    -> coverage (62 cases, 2026-12-03): 9 sources with a reference; 1549 statements, 786 run by legacy data, 442 only by constructed cases,
#       321 not run; 10 programs without a reference by execution; 0 statements or programs with no reason given
```

Compile check of the programs left without a reference (step 3), in a scratch folder holding copies of the
sources and of every copybook of the tree:

```bash
docker run --rm --network none -v <scratch>:/w -w /w carddemo-cobol-reference:local -fsyntax-only \
    -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -I /w/cpy /w/<SOURCE>
#    CBEXPORT.cbl:68 and CBIMPORT.cbl:40: error: 'EXPORT-SEQUENCE-NUM' is not defined
#    CBSTM03A.CBL: CUSTREC.CPY:6: error: unbalanced parentheses
```

Proof of step 6 (a changed byte changes the outputs) was run in a scratch copy of `references/` (plan, stubs,
one case `CBACT01C/byte-changed` with a copy of the account master whose byte 21 is changed from X'F4' to X'F5'),
with the same `run` command and `--out <scratch>`; nothing of it is kept in `references/`.
