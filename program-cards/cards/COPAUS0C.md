# COPAUS0C

`app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl` · module `authorization-ims-db2-mq` · 1032 lines · family: **online**

## How it starts

- transactions: `CPVS`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL), `COPAUS0C` (XCTL), `COPAUS1C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: yes (segments not extracted)
- screens: `COPAU0A` (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:715)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ | ACCOUNT-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:869 |
| `CUSTDAT` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | cics | READ | CUSTOMER-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:920 |
| `CXACAIX` | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | cics | READ | CARD-XREF-RECORD | app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:818 |

## What it produces

- screens: `COPAU0A` (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:695), `COPAU0A` (app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:703)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`, `COPAUS0C`, `COPAUS1C`, `COSGN00C`
- LINK: none
- RETURN TRANSID: `CPVS`
- other CICS commands: RETURN×1, SYNCPOINT×1, XCTL×2

## Copybooks

`CIPAUDTY`, `CIPAUSMY`, `COCOM01Y`, `COPAU00`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCUS01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

- uses IMS (DL/I): segments read and written are not extracted
