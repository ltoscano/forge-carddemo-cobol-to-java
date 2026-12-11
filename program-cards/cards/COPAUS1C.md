# COPAUS1C

`app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl` · module `authorization-ims-db2-mq` · 604 lines · family: **online**

## How it starts

- transactions: `CPVD`
- job steps: none
- called by: nobody
- control received from: `COPAUS0C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: yes (segments not extracted)
- screens: `COPAU1A` (app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:400)
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: `COPAU1A` (app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:381), `COPAU1A` (app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:389)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COPAUS0C`
- LINK: `COPAUS2C`
- RETURN TRANSID: `CPVD`
- other CICS commands: LINK×1, RETURN×1, SYNCPOINT×2, XCTL×1

## Copybooks

`CIPAUDTY`, `CIPAUSMY`, `COCOM01Y`, `COPAU01`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

- uses IMS (DL/I): segments read and written are not extracted
