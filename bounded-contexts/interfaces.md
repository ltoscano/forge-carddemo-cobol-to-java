# Interfaces between contexts

Each row is a place where programs of one context use data owned by another: in the destination, a call
to an interface of the provider instead of direct access.

| Consumer | Provider | Entity | Kind | Programs | Evidence |
|---|---|---|---|---|---|
| `accounts` | `cards` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | read | CBSTM03B, COACTUPC, COACTVWC | app/cbl/CBSTM03B.CBL:165, app/cbl/COACTUPC.cbl:3654, app/cbl/COACTVWC.cbl:727 |
| `authorizations` | `accounts` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | read | COPAUA0C, COPAUS0C | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:525, app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:869 |
| `authorizations` | `accounts` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | read | COPAUA0C, COPAUS0C | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:573, app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:920 |
| `authorizations` | `cards` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | read | COPAUA0C, COPAUS0C | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:477, app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:818 |
| `export-import` | `accounts` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | read | CBEXPORT | app/cbl/CBEXPORT.cbl:329 |
| `export-import` | `accounts` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | read | CBEXPORT | app/cbl/CBEXPORT.cbl:260 |
| `export-import` | `cards` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | read | CBEXPORT | app/cbl/CBEXPORT.cbl:513 |
| `export-import` | `cards` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | read | CBEXPORT | app/cbl/CBEXPORT.cbl:393 |
| `export-import` | `transactions` | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | read | CBEXPORT | app/cbl/CBEXPORT.cbl:448 |
| `transactions` | `accounts` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | read | CBACT04C, CBTRN01C, CBTRN02C, COBIL00C | app/cbl/CBACT04C.cbl:373, app/cbl/CBTRN01C.cbl:243, app/cbl/CBTRN02C.cbl:395 ... |
| `transactions` | `accounts` | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | write | CBACT04C, CBTRN02C, COBIL00C | app/cbl/CBACT04C.cbl:356, app/cbl/CBTRN02C.cbl:554, app/cbl/COBIL00C.cbl:379 |
| `transactions` | `accounts` | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | read | CBTRN01C | app/cbl/CBTRN01C.cbl:273 |
| `transactions` | `cards` | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | read | CBTRN01C | app/cbl/CBTRN01C.cbl:309 |
| `transactions` | `cards` | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | read | CBACT04C, CBTRN01C, CBTRN02C, CBTRN03C, COBIL00C, COTRN02C | app/cbl/CBACT04C.cbl:394, app/cbl/CBTRN01C.cbl:229, app/cbl/CBTRN02C.cbl:383 ... |

## Transfers of control between contexts

| From | To | Count |
|---|---|---:|
| `accounts` | `no-shared-data` | 2 |
| `authorizations` | `no-shared-data` | 1 |
| `authorizations` | `users` | 1 |
| `cards` | `no-shared-data` | 3 |
| `no-shared-data` | `accounts` | 2 |
| `no-shared-data` | `authorizations` | 1 |
| `no-shared-data` | `cards` | 3 |
| `no-shared-data` | `transaction-types` | 2 |
| `no-shared-data` | `transactions` | 5 |
| `no-shared-data` | `users` | 6 |
| `transaction-types` | `no-shared-data` | 2 |
| `transactions` | `no-shared-data` | 5 |
| `transactions` | `users` | 5 |
| `users` | `no-shared-data` | 6 |
