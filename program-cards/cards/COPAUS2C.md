# COPAUS2C

`app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl` · module `authorization-ims-db2-mq` · 244 lines · family: **online**

## How it starts

- transactions: none
- job steps: none
- called by: nobody
- control received from: `COPAUS1C` (LINK)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: none
- messages: none
- SQL: none

**Data**

none

## What it produces

- screens: none
- messages: none
- SQL: INSERT CARDDEMO.AUTHFRDS (app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141), UPDATE CARDDEMO.AUTHFRDS (app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:222)
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: ASKTIME×1, FORMATTIME×1, RETURN×1

## Copybooks

`AUTHFRDS` (not in the tree), `CIPAUDTY`, `SQLCA` (not in the tree)

## Not resolved by the extraction

nothing
