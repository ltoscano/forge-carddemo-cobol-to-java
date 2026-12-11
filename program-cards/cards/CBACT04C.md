# CBACT04C

`app/cbl/CBACT04C.cbl` · module `base` · 652 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `INTCALC`/STEP15 PARM=`2022071800`
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: yes
- IMS: no
- screens: none
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ, REWRITE | ACCOUNT-RECORD | app/cbl/CBACT04C.cbl:373, app/cbl/CBACT04C.cbl:356 |
| `DISCGRP` | AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS | batch | READ | DIS-GROUP-RECORD | app/cbl/CBACT04C.cbl:416 |
| `TCATBALF` | AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS | batch | READ | TRAN-CAT-BAL-RECORD | app/cbl/CBACT04C.cbl:326 |
| `XREFFILE` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | CARD-XREF-RECORD | app/cbl/CBACT04C.cbl:394 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ, REWRITE | ACCOUNT-RECORD | app/cbl/CBACT04C.cbl:373, app/cbl/CBACT04C.cbl:356 |
| `TRANSACT` | AWS.M2.CARDDEMO.SYSTRAN(+1) | batch | WRITE | TRAN-RECORD | app/cbl/CBACT04C.cbl:500 |

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT01Y`, `CVACT03Y`, `CVTRA01Y`, `CVTRA02Y`, `CVTRA05Y`

## Not resolved by the extraction

nothing
