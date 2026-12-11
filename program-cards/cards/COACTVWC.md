# COACTVWC

`app/cbl/COACTVWC.cbl` · module `base` · 941 lines · family: **online**

## How it starts

- transactions: `CAVW`
- job steps: none
- called by: nobody
- control received from: `COMEN01C` (XCTL)

## What it receives

- parameters through LINKAGE: no
- IMS: no
- screens: `LIT-THISMAP` (app/cbl/COACTVWC.cbl:611)
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTDAT` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | cics | READ | ACCOUNT-RECORD | app/cbl/COACTVWC.cbl:776 |
| `CUSTDAT` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | cics | READ | CUSTOMER-RECORD | app/cbl/COACTVWC.cbl:826 |
| `CXACAIX` | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | cics | READ | CARD-XREF-RECORD | app/cbl/COACTVWC.cbl:727 |

## What it produces

- screens: `CCARD-NEXT-MAP` (app/cbl/COACTVWC.cbl:583)
- messages: none
- SQL: none
- jobs submitted: none

**Data**

none

## Control

- calls: none
- dynamic calls: none
- XCTL: `COMEN01C`
- LINK: none
- RETURN TRANSID: `CAVW`
- other CICS commands: ABEND×1, HANDLE×2, RETURN×3, SEND×1, SEND TEXT×2, XCTL×1

## Copybooks

`COACTVW`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID` (not in the tree), `DFHBMSCA` (not in the tree)

## Not resolved by the extraction

nothing
