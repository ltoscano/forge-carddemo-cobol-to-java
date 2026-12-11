# COPAUA0C

`app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl` · module `authorization-ims-db2-mq` · 1026 lines · family: **online**

## How it starts

- transactions: `CP00`
- job steps: none
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: no
- IMS: yes (segments not extracted)
- screens: none
- messages: MQGET (app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:400)
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ | ACCOUNT-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:525 |
| `CCXREF` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | cics | READ | CARD-XREF-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:477 |
| `CUSTDAT` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | cics | READ | CUSTOMER-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:573 |

## What it produces

- screens: none
- messages: MQPUT1 (app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:758)
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: `MQCLOSE` (not in the tree), `MQGET` (not in the tree), `MQOPEN` (not in the tree), `MQPUT1` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: ASKTIME×2, FORMATTIME×2, RETRIEVE×1, RETURN×2, SYNCPOINT×1, WRITEQ TD×1

## Copybooks

`CCPAUERY`, `CCPAURLY`, `CCPAURQY`, `CIPAUDTY`, `CIPAUSMY`, `CMQGMOV` (not in the tree), `CMQMDV` (not in the tree), `CMQODV` (not in the tree), `CMQPMOV` (not in the tree), `CMQTML` (not in the tree), `CMQV` (not in the tree), `CVACT01Y`, `CVACT03Y`, `CVCUS01Y`

## Not resolved by the extraction

- uses IMS (DL/I): segments read and written are not extracted
