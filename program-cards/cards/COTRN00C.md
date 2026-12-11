# COTRN00C

`app/cbl/COTRN00C.cbl` · module `base` · 699 lines · family: **online**

## How it starts

- transactions: `CT00`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL), `COTRN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COTRN0A` (app/cbl/COTRN00C.cbl:556)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | STARTBR, READNEXT, READPREV, ENDBR | TRAN-RECORD | app/cbl/COTRN00C.cbl:593, app/cbl/COTRN00C.cbl:626, app/cbl/COTRN00C.cbl:660, app/cbl/COTRN00C.cbl:694 |

## What it produces

- screens: `COTRN0A` (app/cbl/COTRN00C.cbl:534), `COTRN0A` (app/cbl/COTRN00C.cbl:542)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`, `COSGN00C`, `COTRN01C`
- LINK: none
- RETURN TRANSID: `CT00`
- other CICS commands: RETURN×1, XCTL×2

## Copybooks

`COCOM01Y`, `COTRN00`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVTRA05Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
