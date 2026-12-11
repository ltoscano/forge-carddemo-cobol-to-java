# COSGN00C

`app/cbl/COSGN00C.cbl` · module `base` · 260 lines · family: **online**

## How it starts

- transactions: `CC00`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL), `COBIL00C` (XCTL), `COMEN01C` (XCTL), `COPAUS0C` (XCTL), `CORPT00C` (XCTL), `COTRN00C` (XCTL), `COTRN01C` (XCTL), `COTRN02C` (XCTL), `COUSR00C` (XCTL), `COUSR01C` (XCTL), `COUSR02C` (XCTL), `COUSR03C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COSGN0A` (app/cbl/COSGN00C.cbl:110)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | READ | SEC-USER-DATA | app/cbl/COSGN00C.cbl:211 |

## What it produces

- screens: `COSGN0A` (app/cbl/COSGN00C.cbl:151)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COMEN01C`
- LINK: none
- RETURN TRANSID: `CC00`
- other CICS commands: ASSIGN×2, RETURN×2, SEND TEXT×1, XCTL×2

## Copybooks

`COCOM01Y`, `COSGN00`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
