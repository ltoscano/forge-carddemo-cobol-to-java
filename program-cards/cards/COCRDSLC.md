# COCRDSLC

`app/cbl/COCRDSLC.cbl` · module `base` · 887 lines · family: **online**

## How it starts

- transactions: `CCDL`
- job steps: none
- called by: nobody
- control received from: `COCRDLIC` (XCTL), `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/cbl/COCRDSLC.cbl:597)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `CARDAIX` | AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.PATH | cics | READ | CARD-RECORD | app/cbl/COCRDSLC.cbl:783 |
| `CARDDAT` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | cics | READ | CARD-RECORD | app/cbl/COCRDSLC.cbl:742 |

## What it produces

- screens: `CCARD-NEXT-MAP` (app/cbl/COCRDSLC.cbl:569)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`
- LINK: none
- RETURN TRANSID: `CCDL`
- other CICS commands: ABEND×1, HANDLE×2, RETURN×3, SEND×1, SEND TEXT×2, XCTL×1

## Copybooks

`COCOM01Y`, `COCRDSL`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
