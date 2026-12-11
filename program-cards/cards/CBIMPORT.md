# CBIMPORT

`app/cbl/CBIMPORT.cbl` · module `base` · 487 lines · family: **batch**

## How it starts

- transactions: none
- job steps: `CBIMPORT`/STEP01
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
| `EXPFILE` | AWS.M2.CARDDEMO.EXPORT.DATA | batch | READ | EXPORT-RECORD | app/cbl/CBIMPORT.cbl:261 |

## What it produces

- screens: none
- messages: none
- SQL: none
- jobs submitted: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTOUT` | AWS.M2.CARDDEMO.ACCTDATA.IMPORT | batch | WRITE | - | app/cbl/CBIMPORT.cbl:341 |
| `CARDOUT` | not resolved | batch | WRITE | - | app/cbl/CBIMPORT.cbl:414 |
| `CUSTOUT` | AWS.M2.CARDDEMO.CUSTDATA.IMPORT | batch | WRITE | - | app/cbl/CBIMPORT.cbl:312 |
| `ERROUT` | AWS.M2.CARDDEMO.IMPORT.ERRORS | batch | WRITE | WS-ERROR-RECORD | app/cbl/CBIMPORT.cbl:439 |
| `TRNXOUT` | AWS.M2.CARDDEMO.TRANSACT.IMPORT | batch | WRITE | - | app/cbl/CBIMPORT.cbl:391 |
| `XREFOUT` | AWS.M2.CARDDEMO.CARDXREF.IMPORT | batch | WRITE | - | app/cbl/CBIMPORT.cbl:361 |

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

- DD name CARDOUT is not resolved to a dataset: no job step that runs this program defines it
