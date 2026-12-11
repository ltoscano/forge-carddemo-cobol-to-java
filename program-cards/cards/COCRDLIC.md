# COCRDLIC

`app/cbl/COCRDLIC.cbl` · module `base` · 1459 lines · family: **online**

## How it starts

- transactions: `CCLI`
- job steps: none
- called by: nobody
- control received from: `COCRDLIC` (XCTL), `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/cbl/COCRDLIC.cbl:963)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `CARDDAT` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | cics | STARTBR, READNEXT, ENDBR, READPREV | CARD-RECORD | app/cbl/COCRDLIC.cbl:1129, app/cbl/COCRDLIC.cbl:1146, app/cbl/COCRDLIC.cbl:1197, app/cbl/COCRDLIC.cbl:1258 |

## What it produces

- screens: `LIT-THISMAP` (app/cbl/COCRDLIC.cbl:939)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COMEN01C`
- LINK: none
- RETURN TRANSID: `CCLI`
- other CICS commands: RETURN×3, SEND TEXT×2, XCTL×3

## Copybooks

`COCOM01Y`, `COCRDLI`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
