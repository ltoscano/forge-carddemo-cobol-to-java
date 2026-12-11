# CBTRN02C

`app/cbl/CBTRN02C.cbl` · module `base` · 731 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `POSTTRAN`/STEP15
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
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ, REWRITE | ACCOUNT-RECORD | app/cbl/CBTRN02C.cbl:395, app/cbl/CBTRN02C.cbl:554 |
| `DALYTRAN` | AWS.M2.CARDDEMO.DALYTRAN.PS | batch | READ | DALYTRAN-RECORD | app/cbl/CBTRN02C.cbl:346 |
| `TCATBALF` | AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS | batch | READ, REWRITE, WRITE | TRAN-CAT-BAL-RECORD | app/cbl/CBTRN02C.cbl:474, app/cbl/CBTRN02C.cbl:528, app/cbl/CBTRN02C.cbl:510 |
| `XREFFILE` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | CARD-XREF-RECORD | app/cbl/CBTRN02C.cbl:383 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ, REWRITE | ACCOUNT-RECORD | app/cbl/CBTRN02C.cbl:395, app/cbl/CBTRN02C.cbl:554 |
| `DALYREJS` | AWS.M2.CARDDEMO.DALYREJS(+1) | batch | WRITE | REJECT-RECORD | app/cbl/CBTRN02C.cbl:451 |
| `TCATBALF` | AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS | batch | READ, REWRITE, WRITE | TRAN-CAT-BAL-RECORD | app/cbl/CBTRN02C.cbl:474, app/cbl/CBTRN02C.cbl:528, app/cbl/CBTRN02C.cbl:510 |
| `TRANFILE` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | batch | WRITE | TRAN-RECORD | app/cbl/CBTRN02C.cbl:564 |

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT01Y`, `CVACT03Y`, `CVTRA01Y`, `CVTRA05Y`, `CVTRA06Y`

## Not resolved by the extraction

nothing
