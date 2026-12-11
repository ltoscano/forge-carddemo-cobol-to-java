# COADM01C

`app/cbl/COADM01C.cbl` · module `base` · 288 lines · family: **online**

## How it starts

- transactions: `CA00`
- job steps: none
- called by: nobody
- control received from: `COSGN00C` (XCTL), `COTRTLIC` (XCTL), `COTRTUPC` (XCTL), `COUSR00C` (XCTL), `COUSR01C` (XCTL), `COUSR02C` (XCTL), `COUSR03C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COADM1A` (app/cbl/COADM01C.cbl:194)
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: `COADM1A` (app/cbl/COADM01C.cbl:182)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COSGN00C`, `COTRTLIC`, `COTRTUPC`, `COUSR00C`, `COUSR01C`, `COUSR02C`, `COUSR03C`
- LINK: none
- RETURN TRANSID: `CA00`
- other CICS commands: HANDLE×1, RETURN×2, XCTL×2

## Copybooks

`COADM01`, `COADM02Y`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
