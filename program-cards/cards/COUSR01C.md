# COUSR01C

`app/cbl/COUSR01C.cbl` · module `base` · 299 lines · family: **online**

## How it starts

- transactions: `CU01`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COUSR1A` (app/cbl/COUSR01C.cbl:203)
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: `COUSR1A` (app/cbl/COUSR01C.cbl:190)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | WRITE | SEC-USER-DATA | app/cbl/COUSR01C.cbl:240 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CU01`
- other CICS commands: RETURN×1, XCTL×1

## Copybooks

`COCOM01Y`, `COTTL01Y`, `COUSR01`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
