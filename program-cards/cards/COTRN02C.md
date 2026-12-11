# COTRN02C

`app/cbl/COTRN02C.cbl` · module `base` · 783 lines · family: **online**

## How it starts

- transactions: `CT02`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COTRN2A` (app/cbl/COTRN02C.cbl:541)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `CCXREF` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | cics | READ | CARD-XREF-RECORD | app/cbl/COTRN02C.cbl:611 |
| `CXACAIX` | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | cics | READ | CARD-XREF-RECORD | app/cbl/COTRN02C.cbl:578 |
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | STARTBR, READPREV, ENDBR, WRITE | TRAN-RECORD | app/cbl/COTRN02C.cbl:644, app/cbl/COTRN02C.cbl:675, app/cbl/COTRN02C.cbl:704, app/cbl/COTRN02C.cbl:713 |

## What it produces

- screens: `COTRN2A` (app/cbl/COTRN02C.cbl:522)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | STARTBR, READPREV, ENDBR, WRITE | TRAN-RECORD | app/cbl/COTRN02C.cbl:644, app/cbl/COTRN02C.cbl:675, app/cbl/COTRN02C.cbl:704, app/cbl/COTRN02C.cbl:713 |

## Control

- calls: `CSUTLDTC`
- dynamic calls: none
- XCTL: `COMEN01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CT02`
- other CICS commands: RETURN×2, XCTL×1

## Copybooks

`COCOM01Y`, `COTRN02`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVACT01Y`, `CVACT03Y`, `CVTRA05Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
