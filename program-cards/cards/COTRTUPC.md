# COTRTUPC

`app/app-transaction-type-db2/cbl/COTRTUPC.cbl` · module `transaction-type-db2` · 1702 lines · family: **online**

## How it starts

- transactions: `CTTU`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL), `COTRTLIC` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:642)
- messages: none
- SQL: SELECT CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1475)

**Data**

none

## What it produces

- screens: `CCARD-NEXT-MAP` (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1433)
- messages: none
- SQL: UPDATE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1544), INSERT CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1597), DELETE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1627)
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`
- LINK: none
- RETURN TRANSID: `CTTU`
- other CICS commands: ABEND×1, HANDLE×2, RETURN×1, SEND×1, SYNCPOINT×4, XCTL×1

## Copybooks

`COCOM01Y`, `COTRTUP`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSETATY`, `CSSTRPFY`, `CSUSR01Y`, `CSUTLDWY`, `CVCRD01Y`, `DCLTRCAT` (not in the tree), `DCLTRTYP` (not in the tree), `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree), `SQLCA` (not in the tree)

## Not resolved by the extraction

nothing
