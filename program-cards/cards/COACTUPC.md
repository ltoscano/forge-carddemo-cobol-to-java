# COACTUPC

`app/cbl/COACTUPC.cbl` · module `base` · 4236 lines · family: **online**

## How it starts

- transactions: `CAUP`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/cbl/COACTUPC.cbl:1040)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ, REWRITE | ACCOUNT-RECORD, ACCT-UPDATE-RECORD | app/cbl/COACTUPC.cbl:3703, app/cbl/COACTUPC.cbl:3894, app/cbl/COACTUPC.cbl:4065 |
| `CUSTDAT` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | cics | READ, REWRITE | CUSTOMER-RECORD, CUST-UPDATE-RECORD | app/cbl/COACTUPC.cbl:3753, app/cbl/COACTUPC.cbl:3921, app/cbl/COACTUPC.cbl:4085 |
| `CXACAIX` | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | cics | READ | CARD-XREF-RECORD | app/cbl/COACTUPC.cbl:3654 |

## What it produces

- screens: `CCARD-NEXT-MAP` (app/cbl/COACTUPC.cbl:3594)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ, REWRITE | ACCOUNT-RECORD, ACCT-UPDATE-RECORD | app/cbl/COACTUPC.cbl:3703, app/cbl/COACTUPC.cbl:3894, app/cbl/COACTUPC.cbl:4065 |
| `CUSTDAT` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | cics | READ, REWRITE | CUSTOMER-RECORD, CUST-UPDATE-RECORD | app/cbl/COACTUPC.cbl:3753, app/cbl/COACTUPC.cbl:3921, app/cbl/COACTUPC.cbl:4085 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`
- LINK: none
- RETURN TRANSID: `CAUP`
- other CICS commands: ABEND×1, HANDLE×2, RETURN×1, SEND×1, SYNCPOINT×2, XCTL×1

## Copybooks

`COACTUP`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSLKPCDY`, `CSMSG01Y`, `CSMSG02Y`, `CSSETATY`, `CSSTRPFY`, `CSUSR01Y`, `CSUTLDPY`, `CSUTLDWY`, `CVACT01Y`, `CVACT03Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
