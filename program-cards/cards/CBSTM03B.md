# CBSTM03B

`app/cbl/CBSTM03B.CBL` · module `base` · 230 lines · family: **subprogram**

## How it starts

- transactions: none
- job steps: none
- called by: `CBSTM03A`
- control received from: nobody

## What it receives

- parameters through LINKAGE: yes
- IMS: no
- screens: none
- messages: none
- SQL: none

**Data**

| Store | Dataset | Access | Operations | Records | Evidence |
|---|---|---|---|---|---|
| `ACCTFILE` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | batch | READ | LK-M03B-FLDT | app/cbl/CBSTM03B.CBL:215 |
| `CUSTFILE` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | batch | READ | LK-M03B-FLDT | app/cbl/CBSTM03B.CBL:190 |
| `TRNXFILE` | AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS | batch | READ | LK-M03B-FLDT | app/cbl/CBSTM03B.CBL:141 |
| `XREFFILE` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | batch | READ | LK-M03B-FLDT | app/cbl/CBSTM03B.CBL:165 |

## What it produces

- screens: none
- messages: none
- SQL: none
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

none

## Not resolved by the extraction

nothing

## Notes written by a model (not extracted)

## Resolved by reading the source
- "DD name TRNXFILE is not resolved to a dataset: no job step that runs this program defines it": AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS, because CBSTM03B is a subprogram whose only caller is CBSTM03A (`app/cbl/CBSTM03A.CBL:351`, and the census lists no other caller), it opens the file in its caller's job step (`SELECT TRNX-FILE ASSIGN TO TRNXFILE`, `app/cbl/CBSTM03B.CBL:31`), and the only step that runs CBSTM03A, CREASTMT STEP040 (`app/jcl/CREASTMT.JCL:79`), defines `TRNXFILE` with that dataset (`app/jcl/CREASTMT.JCL:83`).
- "DD name XREFFILE is not resolved ...": AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS, same reasoning: `app/cbl/CBSTM03B.CBL:37`, `app/jcl/CREASTMT.JCL:84`.
- "DD name ACCTFILE is not resolved ...": AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS, same reasoning: `app/cbl/CBSTM03B.CBL:49`, `app/jcl/CREASTMT.JCL:85`.
- "DD name CUSTFILE is not resolved ...": AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS, same reasoning: `app/cbl/CBSTM03B.CBL:43`, `app/jcl/CREASTMT.JCL:86`.

## Still unknown
- Nothing for the items above. The card builder resolves DD names only through the job steps that run the program
  itself, never through the step of a caller, so these four stay listed as unresolved on the extracted part of the card.
