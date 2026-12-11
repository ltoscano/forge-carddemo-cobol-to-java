# PAUDBUNL

`app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL` · module `authorization-ims-db2-mq` · 317 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `UNLDPADB`/STEP01 PARM=`DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N`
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

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `OUTFIL1` | AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO | batch | WRITE | - | app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:233 |
| `OUTFIL2` | AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO | batch | WRITE | - | app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:271 |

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
