# CBSTM03A

`app/cbl/CBSTM03A.CBL` · module `base` · 924 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `CREASTMT`/STEP040
- called by: nobody
- control received from: nobody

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
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `HTMLFILE` | AWS.M2.CARDDEMO.STATEMNT.HTML | batch | WRITE | HTML-ADDR-LN, HTML-BSIC-LN, HTML-FIXED-LN, HTML-L11, HTML-TRAN-LN | app/cbl/CBSTM03A.CBL:440 |
| `STMTFILE` | AWS.M2.CARDDEMO.STATEMNT.PS | batch | WRITE | ST-LINE0, ST-LINE1, ST-LINE10, ST-LINE11, ST-LINE12, ST-LINE13, ST-LINE14, ST-LINE14A, ST-LINE15, ST-LINE2, ST-LINE3, ST-LINE4, ST-LINE5, ST-LINE6, ST-LINE7, ST-LINE8, ST-LINE9 | app/cbl/CBSTM03A.CBL:435 |

## Control

- calls: `CBSTM03B`, `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`COSTM01`, `CUSTREC`, `CVACT01Y`, `CVACT03Y`

## Not resolved by the extraction

nothing
