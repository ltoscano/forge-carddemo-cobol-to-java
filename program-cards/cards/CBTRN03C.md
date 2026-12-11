# CBTRN03C

`app/cbl/CBTRN03C.cbl` · module `base` · 649 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `TRANREPT`/STEP10R; `TRANREPT(proc)`/STEP10R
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
| `CARDXREF` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | CARD-XREF-RECORD | app/cbl/CBTRN03C.cbl:485 |
| `DATEPARM` | AWS.M2.CARDDEMO.DATEPARM | batch | READ | WS-DATEPARM-RECORD | app/cbl/CBTRN03C.cbl:221 |
| `TRANCATG` | AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS | batch | READ | TRAN-CAT-RECORD | app/cbl/CBTRN03C.cbl:505 |
| `TRANFILE` | AWS.M2.CARDDEMO.TRANSACT.DALY(+1) | batch | READ | TRAN-RECORD | app/cbl/CBTRN03C.cbl:249 |
| `TRANTYPE` | AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS | batch | READ | TRAN-TYPE-RECORD | app/cbl/CBTRN03C.cbl:495 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `TRANREPT` | AWS.M2.CARDDEMO.TRANREPT(+1) | batch | WRITE | - | app/cbl/CBTRN03C.cbl:345 |

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT03Y`, `CVTRA03Y`, `CVTRA04Y`, `CVTRA05Y`, `CVTRA07Y`

## Not resolved by the extraction

nothing
