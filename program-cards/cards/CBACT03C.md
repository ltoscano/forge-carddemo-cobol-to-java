# CBACT03C

`app/cbl/CBACT03C.cbl` · module `base` · 178 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `READXREF`/STEP05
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
| `XREFFILE` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | CARD-XREF-RECORD | app/cbl/CBACT03C.cbl:93 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT03Y`

## Not resolved by the extraction

nothing
