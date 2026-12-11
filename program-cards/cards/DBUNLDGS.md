# DBUNLDGS

`app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL` · module `authorization-ims-db2-mq` · 366 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `UNLDGSAM`/STEP01 PARM=`DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N`
- called by: nobody
- control received from: nobody

## What it receives

- parameters through LINKAGE: yes
- IMS: yes (segments not extracted)
- screens: none
- messages: none
- SQL: none

**Data**

none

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

`CIPAUDTY`, `CIPAUSMY`, `IMSFUNCS`, `PADFLPCB`, `PASFLPCB`, `PAUTBPCB`

## Not resolved by the extraction

- uses IMS (DL/I): segments read and written are not extracted
