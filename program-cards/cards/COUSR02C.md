# COUSR02C

`app/cbl/COUSR02C.cbl` · module `base` · 414 lines · family: **online**

## How it starts

- transactions: `CU02`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL), `COUSR00C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `COUSR2A` (app/cbl/COUSR02C.cbl:285)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | READ, REWRITE | SEC-USER-DATA | app/cbl/COUSR02C.cbl:322, app/cbl/COUSR02C.cbl:360 |

## What it produces

- screens: `COUSR2A` (app/cbl/COUSR02C.cbl:272)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `USRSEC` | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | cics | READ, REWRITE | SEC-USER-DATA | app/cbl/COUSR02C.cbl:322, app/cbl/COUSR02C.cbl:360 |

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CU02`
- other CICS commands: RETURN×1, XCTL×1

## Copybooks

`COCOM01Y`, `COTTL01Y`, `COUSR02`, `CSDAT01Y`, `CSMSG01Y`, `CSUSR01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
