# COCRDUPC

`app/cbl/COCRDUPC.cbl` · module `base` · 1560 lines · family: **online**

## How it starts

- transactions: `CCUP`
- job steps: none
- called by: nobody
- control received from: `COCRDLIC` (XCTL), `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/cbl/COCRDUPC.cbl:579)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `CARDDAT` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | cics | READ, REWRITE | CARD-RECORD, CARD-UPDATE-RECORD | app/cbl/COCRDUPC.cbl:1382, app/cbl/COCRDUPC.cbl:1427, app/cbl/COCRDUPC.cbl:1477 |

## What it produces

- screens: `CCARD-NEXT-MAP` (app/cbl/COCRDUPC.cbl:1329)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `CARDDAT` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | cics | READ, REWRITE | CARD-RECORD, CARD-UPDATE-RECORD | app/cbl/COCRDUPC.cbl:1382, app/cbl/COCRDUPC.cbl:1427, app/cbl/COCRDUPC.cbl:1477 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`
- LINK: none
- RETURN TRANSID: `CCUP`
- other CICS commands: ABEND×1, HANDLE×2, RETURN×1, SEND×1, SYNCPOINT×1, XCTL×1

## Copybooks

`COCOM01Y`, `COCRDUP`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
