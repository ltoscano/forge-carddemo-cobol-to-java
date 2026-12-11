# COUSR00C

`app/cbl/COUSR00C.cbl` · module `base` · 695 lines · family: **online**

## How it starts

- transactions: `CU00`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COUSR0A` (app/cbl/COUSR00C.cbl:551)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | STARTBR, READNEXT, READPREV, ENDBR | SEC-USER-DATA | app/cbl/COUSR00C.cbl:588, app/cbl/COUSR00C.cbl:621, app/cbl/COUSR00C.cbl:655, app/cbl/COUSR00C.cbl:689 |

## What it produces

- screens: `COUSR0A` (app/cbl/COUSR00C.cbl:529), `COUSR0A` (app/cbl/COUSR00C.cbl:537)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COSGN00C`, `COUSR02C`, `COUSR03C`
- LINK: none
- RETURN TRANSID: `CU00`
- other CICS commands: RETURN×1, XCTL×3

## Copybooks

`COCOM01Y`, `COTTL01Y`, `COUSR00`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
