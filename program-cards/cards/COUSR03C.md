# COUSR03C

`app/cbl/COUSR03C.cbl` · module `base` · 359 lines · family: **online**

## How it starts

- transactions: `CU03`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL), `COUSR00C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COUSR3A` (app/cbl/COUSR03C.cbl:232)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | READ, DELETE | SEC-USER-DATA | app/cbl/COUSR03C.cbl:269, app/cbl/COUSR03C.cbl:307 |

## What it produces

- screens: `COUSR3A` (app/cbl/COUSR03C.cbl:219)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | READ, DELETE | SEC-USER-DATA | app/cbl/COUSR03C.cbl:269, app/cbl/COUSR03C.cbl:307 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CU03`
- other CICS commands: RETURN×1, XCTL×1

## Copybooks

`COCOM01Y`, `COTTL01Y`, `COUSR03`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
