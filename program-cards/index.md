# Program cards

| Program | Family | Module | Starts | Reads | Writes | Unresolved |
|---|---|---|---|---|---|---:|
| [CBACT01C](cards/CBACT01C.md) | batch | base | READACCT | ACCTFILE | ARRYFILE, OUTFILE, VBRCFILE | 0 |
| [CBACT02C](cards/CBACT02C.md) | batch | base | READCARD | CARDFILE | - | 0 |
| [CBACT03C](cards/CBACT03C.md) | batch | base | READXREF | XREFFILE | - | 0 |
| [CBACT04C](cards/CBACT04C.md) | batch | base | INTCALC | ACCTFILE, DISCGRP, TCATBALF, XREFFILE | ACCTFILE, TRANSACT | 0 |
| [CBCUS01C](cards/CBCUS01C.md) | batch | base | READCUST | CUSTFILE | - | 0 |
| [CBEXPORT](cards/CBEXPORT.md) | batch | base | CBEXPORT | ACCTFILE, CARDFILE, CUSTFILE, TRANSACT, XREFFILE | EXPFILE | 0 |
| [CBIMPORT](cards/CBIMPORT.md) | batch | base | CBIMPORT | EXPFILE | ACCTOUT, CARDOUT, CUSTOUT, ERROUT, TRNXOUT, XREFOUT | 1 |
| [CBPAUP0C](cards/CBPAUP0C.md) | batch | authorization-ims-db2-mq | CBPAUP0J | - | - | 1 |
| [CBSTM03A](cards/CBSTM03A.md) | batch | base | CREASTMT | - | HTMLFILE, STMTFILE | 0 |
| [CBSTM03B](cards/CBSTM03B.md) | subprogram | base | called | ACCTFILE, CUSTFILE, TRNXFILE, XREFFILE | - | 0 |
| [CBTRN01C](cards/CBTRN01C.md) | batch-not-run-by-any-jcl | base | - | ACCTFILE, CARDFILE, CUSTFILE, DALYTRAN, TRANFILE, XREFFILE | - | 7 |
| [CBTRN02C](cards/CBTRN02C.md) | batch | base | POSTTRAN | ACCTFILE, DALYTRAN, TCATBALF, XREFFILE | ACCTFILE, DALYREJS, TCATBALF, TRANFILE | 0 |
| [CBTRN03C](cards/CBTRN03C.md) | batch | base | TRANREPT, TRANREPT(proc) | CARDXREF, DATEPARM, TRANCATG, TRANFILE, TRANTYPE | TRANREPT | 0 |
| [COACCT01](cards/COACCT01.md) | online | vsam-mq | CDRA | ACCTDAT | - | 0 |
| [COACTUPC](cards/COACTUPC.md) | online | base | CAUP | ACCTDAT, CUSTDAT, CXACAIX | ACCTDAT, CUSTDAT | 0 |
| [COACTVWC](cards/COACTVWC.md) | online | base | CAVW | ACCTDAT, CUSTDAT, CXACAIX | - | 0 |
| [COADM01C](cards/COADM01C.md) | online | base | CA00 | - | - | 0 |
| [COBIL00C](cards/COBIL00C.md) | online | base | CB00 | ACCTDAT, CXACAIX, TRANSACT | ACCTDAT, TRANSACT | 0 |
| [COBSWAIT](cards/COBSWAIT.md) | batch | base | WAITSTEP | - | - | 0 |
| [COBTUPDT](cards/COBTUPDT.md) | batch | transaction-type-db2 | MNTTRDB2 | INPFILE | - | 0 |
| [COCRDLIC](cards/COCRDLIC.md) | online | base | CCLI | CARDDAT | - | 0 |
| [COCRDSLC](cards/COCRDSLC.md) | online | base | CCDL | CARDAIX, CARDDAT | - | 0 |
| [COCRDUPC](cards/COCRDUPC.md) | online | base | CCUP | CARDDAT | CARDDAT | 0 |
| [CODATE01](cards/CODATE01.md) | online | vsam-mq | CDRD | - | - | 0 |
| [COMEN01C](cards/COMEN01C.md) | online | base | CM00 | - | - | 0 |
| [COPAUA0C](cards/COPAUA0C.md) | online | authorization-ims-db2-mq | CP00 | ACCTDAT, CCXREF, CUSTDAT | - | 1 |
| [COPAUS0C](cards/COPAUS0C.md) | online | authorization-ims-db2-mq | CPVS | ACCTDAT, CUSTDAT, CXACAIX | - | 1 |
| [COPAUS1C](cards/COPAUS1C.md) | online | authorization-ims-db2-mq | CPVD | - | - | 1 |
| [COPAUS2C](cards/COPAUS2C.md) | online | authorization-ims-db2-mq | called | - | - | 0 |
| [CORPT00C](cards/CORPT00C.md) | online | base | CR00 | - | - | 0 |
| [COSGN00C](cards/COSGN00C.md) | online | base | CC00 | USRSEC | - | 0 |
| [COTRN00C](cards/COTRN00C.md) | online | base | CT00 | TRANSACT | - | 0 |
| [COTRN01C](cards/COTRN01C.md) | online | base | CT01 | TRANSACT | - | 0 |
| [COTRN02C](cards/COTRN02C.md) | online | base | CT02 | CCXREF, CXACAIX, TRANSACT | TRANSACT | 0 |
| [COTRTLIC](cards/COTRTLIC.md) | online | transaction-type-db2 | CTLI | - | - | 0 |
| [COTRTUPC](cards/COTRTUPC.md) | online | transaction-type-db2 | CTTU | - | - | 0 |
| [COUSR00C](cards/COUSR00C.md) | online | base | CU00 | USRSEC | - | 0 |
| [COUSR01C](cards/COUSR01C.md) | online | base | CU01 | - | USRSEC | 0 |
| [COUSR02C](cards/COUSR02C.md) | online | base | CU02 | USRSEC | USRSEC | 0 |
| [COUSR03C](cards/COUSR03C.md) | online | base | CU03 | USRSEC | USRSEC | 0 |
| [CSUTLDTC](cards/CSUTLDTC.md) | subprogram | base | called | - | - | 0 |
| [DBUNLDGS](cards/DBUNLDGS.md) | batch | authorization-ims-db2-mq | UNLDGSAM | - | - | 1 |
| [PAUDBLOD](cards/PAUDBLOD.md) | batch | authorization-ims-db2-mq | LOADPADB | INFILE1, INFILE2 | - | 1 |
| [PAUDBUNL](cards/PAUDBUNL.md) | batch | authorization-ims-db2-mq | UNLDPADB | - | OUTFIL1, OUTFIL2 | 1 |
