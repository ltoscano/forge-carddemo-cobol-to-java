# CBEXPORT

`app/cbl/CBEXPORT.cbl` · module `base` · 582 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `CBEXPORT`/STEP02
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
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ | - | app/cbl/CBEXPORT.cbl:329 |
| `CARDFILE` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | batch | READ | - | app/cbl/CBEXPORT.cbl:513 |
| `CUSTFILE` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | batch | READ | - | app/cbl/CBEXPORT.cbl:260 |
| `TRANSACT` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | batch | READ | - | app/cbl/CBEXPORT.cbl:448 |
| `XREFFILE` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | - | app/cbl/CBEXPORT.cbl:393 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `EXPFILE` | AWS.M2.CARDDEMO.EXPORT.DATA | batch | WRITE | EXPORT-RECORD | app/cbl/CBEXPORT.cbl:301 |

## Control

- calls: `CEE3ABD` (not in the tree)
- dynamic calls: none
- XCTL: none
- LINK: none
- RETURN TRANSID: none
- other CICS commands: none

## Copybooks

`CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCUS01Y`, `CVEXPORT`, `CVTRA05Y`

## Not resolved by the extraction

nothing
