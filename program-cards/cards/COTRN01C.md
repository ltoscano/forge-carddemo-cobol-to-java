# COTRN01C

`app/cbl/COTRN01C.cbl` · module `base` · 330 lines · family: **online**

## How it starts

- transactions: `CT01`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL), `COTRN00C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COTRN1A` (app/cbl/COTRN01C.cbl:232)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | cics | READ | TRAN-RECORD | app/cbl/COTRN01C.cbl:269 |

## What it produces

- screens: `COTRN1A` (app/cbl/COTRN01C.cbl:219)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`, `COSGN00C`, `COTRN00C`
- LINK: none
- RETURN TRANSID: `CT01`
- other CICS commands: RETURN×1, XCTL×1

## Copybooks

`COCOM01Y`, `COTRN01`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVTRA05Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
