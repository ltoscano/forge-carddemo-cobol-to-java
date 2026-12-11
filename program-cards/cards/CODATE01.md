# CODATE01

`app/app-vsam-mq/cbl/CODATE01.cbl` · module `vsam-mq` · 524 lines · family: **online**

## How it starts

- transactions: `CDRD`
- job steps: none
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: none
- messages: MQGET (app/app-vsam-mq/cbl/CODATE01.cbl:301)
- SQL: none

**Data**

none

## What it produces

- screens: none
- messages: MQPUT (app/app-vsam-mq/cbl/CODATE01.cbl:383), MQPUT (app/app-vsam-mq/cbl/CODATE01.cbl:420)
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
- other CICS commands: ASKTIME×1, FORMATTIME×1, RETRIEVE×1, RETURN×1, SYNCPOINT×1

## Copybooks

`CMQGMOV` (not in the tree), `CMQMDV` (not in the tree), `CMQODV` (not in the tree), `CMQPMOV` (not in the tree), `CMQTML` (not in the tree), `CMQV` (not in the tree)

## Not resolved by the extraction

nothing
