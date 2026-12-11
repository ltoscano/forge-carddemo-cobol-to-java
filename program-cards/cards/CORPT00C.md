# CORPT00C

`app/cbl/CORPT00C.cbl` · module `base` · 649 lines · family: **online**

## How it starts

- transactions: `CR00`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `CORPT0A` (app/cbl/CORPT00C.cbl:598)
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: `CORPT0A` (app/cbl/CORPT00C.cbl:563), `CORPT0A` (app/cbl/CORPT00C.cbl:571)
- messages: none
- SQL: none
- jobs submitted: `TRANREPT`

**Data**

none

## Control

- calls: `CSUTLDTC`
- dynamic calls: none
- XCTL: `COMEN01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CR00`
- other CICS commands: RETURN×2, WRITEQ TD×1, XCTL×1

## Copybooks

`COCOM01Y`, `CORPT00`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVTRA05Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
