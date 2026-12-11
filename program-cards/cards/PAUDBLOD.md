# PAUDBLOD

`app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL` · module `authorization-ims-db2-mq` · 369 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `LOADPADB`/STEP01 PARM=`BMP,PAUDBLOD,PSBPAUTB`
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: yes
- IMS: yes (segments not extracted)
- screens: none
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `INFILE1` | AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO | batch | READ | - | app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226 |
| `INFILE2` | AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO | batch | READ | - | app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: `CBLTDLI` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CIPAUDTY`, `CIPAUSMY`, `IMSFUNCS`, `PAUTBPCB`

## Not resolved by the extraction

- uses IMS (DL/I): segments read and written are not extracted
