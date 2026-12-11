# CBACT01C

`app/cbl/CBACT01C.cbl` · module `base` · 430 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `READACCT`/STEP05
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
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ | ACCOUNT-RECORD | app/cbl/CBACT01C.cbl:166 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ARRYFILE` | AWS.M2.CARDDEMO.ACCTDATA.ARRYPS | batch | WRITE | - | app/cbl/CBACT01C.cbl:264 |
| `OUTFILE` | AWS.M2.CARDDEMO.ACCTDATA.PSCOMP | batch | WRITE | - | app/cbl/CBACT01C.cbl:243 |
| `VBRCFILE` | AWS.M2.CARDDEMO.ACCTDATA.VBPS | batch | WRITE | - | app/cbl/CBACT01C.cbl:290 |

## Control

- calls: `CEE3ABD` (not in the tree), `COBDATFT` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CODATECN`, `CVACT01Y`

## Not resolved by the extraction

nothing
