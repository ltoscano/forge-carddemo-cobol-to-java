# COBTUPDT

`app/app-transaction-type-db2/cbl/COBTUPDT.cbl` · module `transaction-type-db2` · 237 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `MNTTRDB2`/STEP1
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: none
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `INPFILE` | INPFILE | batch | READ | - | app/app-transaction-type-db2/cbl/COBTUPDT.cbl:101 |

## What it produces

- screens: none
- messages: none
- SQL: INSERT CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137), UPDATE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COBTUPDT.cbl:171), DELETE CARDDEMO.TRANSACTION_TYPE (app/app-transaction-type-db2/cbl/COBTUPDT.cbl:201)
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`DCLTRTYP` (not in the tree), `SQLCA` (not in the tree)

## Not resolved by the extraction

nothing
