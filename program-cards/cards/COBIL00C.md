# COBIL00C

`app/cbl/COBIL00C.cbl` · module `base` · 572 lines · family: **online**

## How it starts

- transactions: `CB00`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COBIL0A` (app/cbl/COBIL00C.cbl:308)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ, REWRITE | ACCOUNT-RECORD | app/cbl/COBIL00C.cbl:345, app/cbl/COBIL00C.cbl:379 |
| `CXACAIX` | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | cics | READ | CARD-XREF-RECORD | app/cbl/COBIL00C.cbl:410 |
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | STARTBR, READPREV, ENDBR, WRITE | TRAN-RECORD | app/cbl/COBIL00C.cbl:443, app/cbl/COBIL00C.cbl:474, app/cbl/COBIL00C.cbl:503, app/cbl/COBIL00C.cbl:512 |

## What it produces

- screens: `COBIL0A` (app/cbl/COBIL00C.cbl:295)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ, REWRITE | ACCOUNT-RECORD | app/cbl/COBIL00C.cbl:345, app/cbl/COBIL00C.cbl:379 |
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | STARTBR, READPREV, ENDBR, WRITE | TRAN-RECORD | app/cbl/COBIL00C.cbl:443, app/cbl/COBIL00C.cbl:474, app/cbl/COBIL00C.cbl:503, app/cbl/COBIL00C.cbl:512 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CB00`
- other CICS commands: ASKTIME×1, FORMATTIME×1, RETURN×1, XCTL×1

## Copybooks

`COBIL00`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVACT01Y`, `CVACT03Y`, `CVTRA05Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
