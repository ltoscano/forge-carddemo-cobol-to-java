# Bounded contexts

| Context | Programs | Families | Lines | Entities owned | Uses others (R/W) | Used by others (R/W) |
|---|---:|---|---:|---:|---|---|
| `accounts` | 7 | batch 3, online 3, subprogram 1 | 7559 | 8 | 1/0 | 6/1 |
| `authorizations` (provisional) | 8 | batch 4, online 4 | 4344 | 4 | 3/0 | 0/0 |
| `cards` | 5 | batch 2, online 3 | 4262 | 2 | 0/0 | 6/0 |
| `export-import` | 2 | batch 2 | 1069 | 7 | 5/0 | 0/0 |
| `no-shared-data` | 4 | batch 1, online 3 | 1161 | 0 | 0/0 | 0/0 |
| `transaction-types` | 3 | batch 1, online 2 | 4037 | 2 | 0/0 | 0/0 |
| `transactions` | 10 | batch 3, batch-not-run-by-any-jcl 1, online 5, subprogram 1 | 5716 | 11 | 4/1 | 1/0 |
| `users` | 5 | online 5 | 2027 | 1 | 0/0 | 0/0 |

## Order

1. `cards`; `no-shared-data`; `transaction-types`; `users`
2. `accounts`
3. `authorizations`; `transactions`
4. `export-import`

## `accounts`

Anchor: AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS

| Program | Family | Why here |
|---|---|---|
| CBACT01C | batch | P2 reads most in this context |
| CBCUS01C | batch | P2 reads most in this context |
| CBSTM03A | batch | P4 touches no shared data itself; follows the programs it calls |
| CBSTM03B | subprogram | P2 reads most in this context |
| COACCT01 | online | P2 reads most in this context |
| COACTUPC | online | P1 writes most in this context |
| COACTVWC | online | P2 reads most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.ACCTDATA.ARRYPS | ARRYFILE | CBACT01C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.ACCTDATA.PSCOMP | OUTFILE | CBACT01C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.ACCTDATA.VBPS | VBRCFILE | CBACT01C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | ACCTDAT, ACCTFILE | CBACT04C, CBTRN02C, COACTUPC, COBIL00C | CBACT01C, CBEXPORT, CBSTM03B, CBTRN01C, COACCT01, COACTVWC, COPAUA0C, COPAUS0C | E3 anchor |
| AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | CUSTDAT, CUSTFILE | COACTUPC | CBCUS01C, CBEXPORT, CBSTM03B, CBTRN01C, COACTVWC, COPAUA0C, COPAUS0C | E2 writers are a subset of the writers of AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS |
| AWS.M2.CARDDEMO.STATEMNT.HTML | HTMLFILE | CBSTM03A | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.STATEMNT.PS | STMTFILE | CBSTM03A | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS | TRNXFILE | - | CBSTM03B | E4 written by no program; owner is the context with most reader programs |

## `authorizations`

Anchor: hierarchical database (segments not extracted)

| Program | Family | Why here |
|---|---|---|
| CBPAUP0C | batch | P1 writes most in this context |
| COPAUA0C | online | P1 writes most in this context |
| COPAUS0C | online | P1 writes most in this context |
| COPAUS1C | online | P1 writes most in this context |
| COPAUS2C | online | P4 touches no shared data; follows the programs that call it |
| DBUNLDGS | batch | P1 writes most in this context |
| PAUDBLOD | batch | P1 writes most in this context |
| PAUDBUNL | batch | P1 writes most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO | INFILE2, OUTFIL2 | PAUDBUNL | PAUDBLOD | E2 writers are a subset of the writers of hierarchical database (segments not extracted) |
| AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO | INFILE1, OUTFIL1 | PAUDBUNL | PAUDBLOD | E2 writers are a subset of the writers of hierarchical database (segments not extracted) |
| hierarchical database (segments not extracted) | IMS | CBPAUP0C, COPAUA0C, COPAUS0C, COPAUS1C, DBUNLDGS, PAUDBLOD, PAUDBUNL | - | E3 anchor |
| table CARDDEMO.AUTHFRDS | CARDDEMO.AUTHFRDS | COPAUS2C | - | E1 private output of its only writer |

## `cards`

Anchor: AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS

| Program | Family | Why here |
|---|---|---|
| CBACT02C | batch | P2 reads most in this context |
| CBACT03C | batch | P2 reads most in this context |
| COCRDLIC | online | P2 reads most in this context |
| COCRDSLC | online | P2 reads most in this context |
| COCRDUPC | online | P1 writes most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | CARDAIX, CARDDAT, CARDFILE | COCRDUPC | CBACT02C, CBEXPORT, CBTRN01C, COCRDLIC, COCRDSLC | E3 anchor |
| AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | CARDXREF, CCXREF, CXACAIX, XREFFILE | - | CBACT03C, CBACT04C, CBEXPORT, CBSTM03B, CBTRN01C, CBTRN02C, CBTRN03C, COACTUPC, COACTVWC, COBIL00C, COPAUA0C, COPAUS0C, COTRN02C | owner fixed by decision: Decision C1, approved by the user on 2026-11-28. No program writes the card cross-reference; it maps card number to account and customer (legacy/app/cpy/CVACT03Y.cpy) and is loaded by its own job next to the card data (legacy/app/jcl/XREFFILE.jcl). The rule (vote among 12 reader programs) changes owner when one program is moved. |

## `export-import`

Anchor: AWS.M2.CARDDEMO.EXPORT.DATA

| Program | Family | Why here |
|---|---|---|
| CBEXPORT | batch | P1 writes most in this context |
| CBIMPORT | batch | P2 reads most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.ACCTDATA.IMPORT | ACCTOUT | CBIMPORT | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.CARDXREF.IMPORT | XREFOUT | CBIMPORT | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.CUSTDATA.IMPORT | CUSTOUT | CBIMPORT | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.EXPORT.DATA | EXPFILE | CBEXPORT | CBIMPORT | E3 anchor |
| AWS.M2.CARDDEMO.IMPORT.ERRORS | ERROUT | CBIMPORT | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.TRANSACT.IMPORT | TRNXOUT | CBIMPORT | - | E1 private output of its only writer |
| CARDOUT | CARDOUT | CBIMPORT | - | E1 private output of its only writer |

## `no-shared-data`

Anchor: none

| Program | Family | Why here |
|---|---|---|
| COADM01C | online | P5 touches no shared data and is not called from a single context |
| COBSWAIT | batch | P5 touches no shared data and is not called from a single context |
| CODATE01 | online | P5 touches no shared data and is not called from a single context |
| COMEN01C | online | P5 touches no shared data and is not called from a single context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|

## `transaction-types`

Anchor: table CARDDEMO.TRANSACTION_TYPE

| Program | Family | Why here |
|---|---|---|
| COBTUPDT | batch | P1 writes most in this context |
| COTRTLIC | online | P1 writes most in this context |
| COTRTUPC | online | P1 writes most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| INPFILE | INPFILE | - | COBTUPDT | E4 written by no program; owner is the context with most reader programs |
| table CARDDEMO.TRANSACTION_TYPE | CARDDEMO.TRANSACTION_TYPE | COBTUPDT, COTRTLIC, COTRTUPC | - | E3 anchor |

## `transactions`

Anchor: AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS

| Program | Family | Why here |
|---|---|---|
| CBACT04C | batch | moved by decision: Decision C2, approved by the user on 2026-11-28. Interest calculation is the only program of accounts that reads transaction data (category balances, legacy/app/cbl/CBACT04C.cbl:326) and its output is merged into the transaction master by the daily cycle (legacy/app/jcl/COMBTRAN.jcl:24-46). With C1 this removes the cycle between accounts and transactions. |
| CBTRN01C | batch-not-run-by-any-jcl | moved by decision: Decision S6 (2026-11-28, assistant by delegation, after council with Codex). No job starts it; scope is everything, so it is migrated as a job without schedule. It validates the daily transaction input that CBTRN02C posts (legacy/app/cbl/CBTRN01C.cbl:203,229,243). Its dataset bindings are an assumption, not proven by any job. |
| CBTRN02C | batch | P1 writes most in this context; also writes in AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS |
| CBTRN03C | batch | moved by decision: Decision C5, approved by the user on 2026-11-28. The transaction report reads a sorted copy of the transaction master made by utility steps (legacy/app/jcl/TRANREPT.jcl:27-55); the rule placed it in accounts only through reference data that no program writes. |
| COBIL00C | online | P1 writes most in this context; also writes in AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS |
| CORPT00C | online | moved by decision: Decision C5, approved by the user on 2026-11-28. The screen touches no data and submits job TRANREPT, which runs CBTRN03C; it goes with the report it starts. |
| COTRN00C | online | P2 reads most in this context |
| COTRN01C | online | P2 reads most in this context |
| COTRN02C | online | P1 writes most in this context |
| CSUTLDTC | subprogram | P4 touches no shared data; follows the programs that call it |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.DALYREJS(+1) | DALYREJS | CBTRN02C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.DALYTRAN.PS | DALYTRAN | - | CBTRN01C, CBTRN02C | E4 written by no program; owner is the context with most reader programs |
| AWS.M2.CARDDEMO.DATEPARM | DATEPARM | - | CBTRN03C | E4 written by no program; owner is the context with most reader programs |
| AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS | DISCGRP | - | CBACT04C | E4 written by no program; owner is the context with most reader programs |
| AWS.M2.CARDDEMO.SYSTRAN(+1) | TRANSACT | CBACT04C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS | TCATBALF | CBTRN02C | CBACT04C | E2 writers are a subset of the writers of AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS |
| AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS | TRANCATG | - | CBTRN03C | E4 written by no program; owner is the context with most reader programs |
| AWS.M2.CARDDEMO.TRANREPT(+1) | TRANREPT | CBTRN03C | - | E1 private output of its only writer |
| AWS.M2.CARDDEMO.TRANSACT.DALY(+1) | TRANFILE | - | CBTRN03C | E4 written by no program; owner is the context with most reader programs |
| AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | TRANFILE, TRANSACT | CBTRN02C, COBIL00C, COTRN02C | CBEXPORT, CBTRN01C, COTRN00C, COTRN01C | E3 anchor |
| AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS | TRANTYPE | - | CBTRN03C | E4 written by no program; owner is the context with most reader programs |

## `users`

Anchor: AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS

| Program | Family | Why here |
|---|---|---|
| COSGN00C | online | P2 reads most in this context |
| COUSR00C | online | P2 reads most in this context |
| COUSR01C | online | P1 writes most in this context |
| COUSR02C | online | P1 writes most in this context |
| COUSR03C | online | P1 writes most in this context |

| Entity | Names used | Writers | Readers only | Why here |
|---|---|---|---|---|
| AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | USRSEC | COUSR01C, COUSR02C, COUSR03C | COSGN00C, COUSR00C | E3 anchor |
