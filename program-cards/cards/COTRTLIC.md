# COTRTLIC

`app/app-transaction-type-db2/cbl/COTRTLIC.cbl` · module `transaction-type-db2` · 2098 lines · family: **online**

## How it starts

- transactions: `CTLI`
- job steps: none
- called by: nobody
- control received from: `COADM01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:931)
- messages: none
- SQL: DECLARE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:338), DECLARE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:354), FETCH (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1626), FETCH (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1661), FETCH (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1753), SELECT CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1803), OPEN (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1943), CLOSE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1971), OPEN (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1998), CLOSE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2027)

**Data**

none

## What it produces

- screens: `LIT-THISMAP` (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1588)
- messages: none
- SQL: UPDATE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1846), DELETE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1900)
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COADM01C`, `COTRTUPC`
- LINK: none
- RETURN TRANSID: `CTLI`
- other CICS commands: RETURN×3, SEND TEXT×2, SYNCPOINT×3, XCTL×2

## Copybooks

`COCOM01Y`, `COTRTLI`, `COTTL01Y`, `CSDAT01Y`, `CSDB2RPY`, `CSDB2RWY`, `CSMSG01Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `DCLTRTYP` (not in the tree), `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree), `SQLCA` (not in the tree)

## Not resolved by the extraction

nothing
