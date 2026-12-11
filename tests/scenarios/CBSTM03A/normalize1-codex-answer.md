The PSA/TCB/TIOT control blocks require `platform`, so this scenario remains non-runnable.

```json
{
  "program": "CBSTM03A",
  "given": {
    "first-entry-empty-xref": {
      "commarea": null,
      "platform": "PSA_TCB_TIOT_address_chain=valid; TIOTNJOB=\"CREASTMT\"; TIOTJSTP=\"STEP040 \"; TIOT entries at 20-byte strides: [{\"TIO-LEN_hex\":\"14\",\"TIOCDDNM\":\"TRNXFILE\",\"UCB-ADDR_hex\":\"000001\",\"END-OF-TIOT\":false},{\"TIO-LEN_hex\":\"14\",\"TIOCDDNM\":\"HTMLFILE\",\"UCB-ADDR_hex\":\"000000\",\"END-OF-TIOT\":false},{\"TIO-LEN_hex\":\"14\",\"TIOCDDNM\":\"LASTDD  \",\"UCB-ADDR_hex\":\"000000\",\"END-OF-TIOT\":true}].",
      "data": [
        {
          "store": "TRNXFILE",
          "key": "00000000000000020000000000000001",
          "fields": {
            "TRNX-CARD-NUM": "0000000000000002",
            "TRNX-ID": "0000000000000001",
            "TRNX-AMT": "+000000000.00"
          }
        },
        {
          "store": "XREFFILE",
          "records": []
        },
        {
          "store": "STMTFILE",
          "fields": {
            "FD-STMTFILE-REC": "OLD                                                                             "
          }
        },
        {
          "store": "HTMLFILE",
          "fields": {
            "FD-HTMLFILE-REC": "OLD                                                                                                 "
          }
        }
      ]
    }
  }
}
```