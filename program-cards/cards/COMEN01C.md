# COMEN01C

`app/cbl/COMEN01C.cbl` · module `base` · 308 lines · family: **online**

## How it starts

- transactions: `CM00`
- job steps: none
- called by: nobody
- control received from: `COACTUPC` (XCTL), `COACTVWC` (XCTL), `COBIL00C` (XCTL), `COCRDLIC` (XCTL), `COCRDSLC` (XCTL), `COCRDUPC` (XCTL), `COPAUS0C` (XCTL), `CORPT00C` (XCTL), `COSGN00C` (XCTL), `COTRN00C` (XCTL), `COTRN01C` (XCTL), `COTRN02C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COMEN1A` (app/cbl/COMEN01C.cbl:227)
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: `COMEN1A` (app/cbl/COMEN01C.cbl:215)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COACTUPC`, `COACTVWC`, `COBIL00C`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COPAUS0C`, `CORPT00C`, `COSGN00C`, `COTRN00C`, `COTRN01C`, `COTRN02C`
- LINK: none
- RETURN TRANSID: `CM00`
- other CICS commands: INQUIRE×1, RETURN×1, XCTL×3

## Copybooks

`COCOM01Y`, `COMEN01`, `COMEN02Y`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
