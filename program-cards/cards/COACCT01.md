# COACCT01

`app/app-vsam-mq/cbl/COACCT01.cbl` · module `vsam-mq` · 620 lines · family: **online**

## How it starts

- transactions: `CDRA`
- job steps: none
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: none
- messages: MQGET (app/app-vsam-mq/cbl/COACCT01.cbl:352)
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ | ACCOUNT-RECORD | app/app-vsam-mq/cbl/COACCT01.cbl:396 |

## What it produces

- screens: none
- messages: MQPUT (app/app-vsam-mq/cbl/COACCT01.cbl:479), MQPUT (app/app-vsam-mq/cbl/COACCT01.cbl:516)
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: `MQCLOSE` (not in the tree), `MQGET` (not in the tree), `MQOPEN` (not in the tree), `MQPUT` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: RETRIEVE×1, RETURN×1, SYNCPOINT×1

## Copybooks

`CMQGMOV` (not in the tree), `CMQMDV` (not in the tree), `CMQODV` (not in the tree), `CMQPMOV` (not in the tree), `CMQTML` (not in the tree), `CMQV` (not in the tree), `CVACT01Y`

## Not resolved by the extraction

nothing
