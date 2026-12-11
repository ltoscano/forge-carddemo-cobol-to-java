# CBTRN01C

`app/cbl/CBTRN01C.cbl` · module `base` · 494 lines · family: **batch-not-run-by-any-jcl**

## How it starts

- transactions: none
- job steps: none
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: none
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTFILE` | not resolved | batch | READ | - | app/cbl/CBTRN01C.cbl:243 |
| `CARDFILE` | not resolved | batch | OPEN | - | app/cbl/CBTRN01C.cbl:309 |
| `CUSTFILE` | not resolved | batch | OPEN | - | app/cbl/CBTRN01C.cbl:273 |
| `DALYTRAN` | not resolved | batch | READ | DALYTRAN-RECORD | app/cbl/CBTRN01C.cbl:203 |
| `TRANFILE` | not resolved | batch | OPEN | - | app/cbl/CBTRN01C.cbl:345 |
| `XREFFILE` | not resolved | batch | READ | - | app/cbl/CBTRN01C.cbl:229 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCUS01Y`, `CVTRA05Y`, `CVTRA06Y`

## Not resolved by the extraction

- DD name ACCTFILE is not resolved to a dataset: no job step that runs this program defines it
- DD name CARDFILE is not resolved to a dataset: no job step that runs this program defines it
- DD name CUSTFILE is not resolved to a dataset: no job step that runs this program defines it
- DD name DALYTRAN is not resolved to a dataset: no job step that runs this program defines it
- DD name TRANFILE is not resolved to a dataset: no job step that runs this program defines it
- DD name XREFFILE is not resolved to a dataset: no job step that runs this program defines it
- nothing in the extracted facts starts this program (no transaction, job step, CALL or transfer of control): find how it is started, or record it as unreferenced

## Notes written by a model (not extracted)

## Resolved by reading the source
- "nothing in the extracted facts starts this program ...": confirmed unreferenced. No JCL member, procedure,
  scheduler entry, CSD definition, script or other program names it: `rg -n -i CBTRN01C legacy` returns only lines of
  `app/cbl/CBTRN01C.cbl` itself.

## Still unknown
- "DD name DALYTRAN is not resolved ...", "DD name XREFFILE ...", "DD name ACCTFILE ...": no job runs CBTRN01C, so no
  JCL binds its DD names (`app/cbl/CBTRN01C.cbl:29`, `:40`, `:52`) to datasets. Looked for: any step with
  `PGM=CBTRN01C` or a launcher naming it; none. The same three DD names are bound in job POSTTRAN for program
  CBTRN02C (`app/jcl/POSTTRAN.jcl:30-31`, `:32-33`, `:39-40`, to AWS.M2.CARDDEMO.DALYTRAN.PS,
  CARDXREF.VSAM.KSDS and ACCTDATA.VSAM.KSDS). That is a hint about what CBTRN01C would read if it were run, not
  evidence of what it reads.
