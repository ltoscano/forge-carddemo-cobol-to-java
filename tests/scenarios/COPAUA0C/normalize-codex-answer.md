All eight starting states are expressible with the supplied keys. No files were modified; the other 22 scenarios are unchanged.

```json
{
 "program": "COPAUA0C",
 "scenarios": [
  {
   "id": "first-entry-empty-request-queue",
   "purpose": "First entry opens the retrieved queue and returns when no message is available; no screen or key handling exists.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "MQGET": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": null
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [],
    "data_changes": [],
    "exit": {
     "MQOPEN": {
      "queue": "REQUEST.Q",
      "options": "MQOO-INPUT-SHARED"
     },
     "MQGET": {
      "buffer_length": 500,
      "wait_interval": 5000,
      "options": [
       "MQGMO-NO-SYNCPOINT",
       "MQGMO-WAIT",
       "MQGMO-CONVERT",
       "MQGMO-FAIL-IF-QUIESCING"
      ]
     },
     "MQCLOSE_calls": 1,
     "DLI_SCHD_calls": 0,
     "DLI_TERM_calls": 0,
     "CICS_SYNCPOINT_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:220-246",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:255-271",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-344",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:389-417",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-977"
   ]
  },
  {
   "id": "retrieve-failure-does-not-stop-queue-open",
   "purpose": "A failed RETRIEVE is ignored as the source does; the uninitialized queue name and unassigned log bytes are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "INVREQ"
     },
     "MQOPEN": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2085
     },
     "CICS WRITEQ TD CSSL": {
      "EIBRESP": "NORMAL"
     }
    }
   },
   "when": {
    "message": {
     "queue": null,
     "body": null
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "operation": "WRITEQ TD",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "M",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002085",
       "ERR-MESSAGE": "REQ MQ OPEN ERROR                                 "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQOPEN_calls": 1,
     "MQGET_calls": 0,
     "MQCLOSE_calls": 0,
     "DLI_SCHD_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:233-244",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:257-282",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:955-977",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022",
    "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
   ]
  },
  {
   "id": "request-queue-open-failure",
   "purpose": "A request MQOPEN failure logs M001 and returns before reading; the unassigned event key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2058
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": null
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "M",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002058",
       "ERR-MESSAGE": "REQ MQ OPEN ERROR                                 "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQGET_calls": 0,
     "MQCLOSE_calls": 0,
     "DLI_SCHD_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:262-282",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-977",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022",
    "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
   ]
  },
  {
   "id": "request-get-failure-is-labelled-cics",
   "purpose": "MQGET errors other than no-message log subsystem C as the source does; the initially unassigned PA-CARD-NUM event key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "MQGET": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2080
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "message exceeding the 500-byte receive buffer"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M003",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "C",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002080",
       "ERR-MESSAGE": "FAILED TO READ REQUEST MQ                         "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQCLOSE_calls": 1,
     "DLI_SCHD_calls": 0,
     "CICS_SYNCPOINT_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:398-429",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022"
   ]
  },
  {
   "id": "close-failure-is-warning",
   "purpose": "An empty queue followed by MQCLOSE failure logs a warning and returns without retry; the unassigned event key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "MQGET": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2019
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": null
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M005",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "M",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002019",
       "ERR-MESSAGE": "FAILED TO CLOSE REQUEST MQ                        "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQCLOSE_calls": 1,
     "DLI_SCHD_calls": 0,
     "CICS_SYNCPOINT_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:416-417",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:955-977",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:996-1010"
   ]
  },
  {
   "id": "approve-account-boundary-and-insert-new-summary",
   "purpose": "Equality with available account credit approves even for an inactive, expired account; new summary balance starts at zero as the source does. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00.000",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-ID": "00000000001",
       "ACCT-ACTIVE-STATUS": "N",
       "ACCT-EXPIRAION-DATE": "2000-01-01",
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000900.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      },
      "absent": false
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      },
      "absent": false
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q",
      "MQMD-CORRELID": "CORRELATION00000000000001"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI ISRT PAUTSUM0": {
      "DIBSTAT": "  "
     },
     "DLI ISRT PAUTDTL1": {
      "DIBSTAT": "  "
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1220,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,",
      "MQMD-CORRELID": "CORRELATION00000000000001"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "+000000100.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-DECLINED-AUTH-CNT": "+0000",
       "PA-APPROVED-AUTH-AMT": "+000000100.00",
       "PA-DECLINED-AUTH-AMT": "+000000000.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1220",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000100.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1,
     "DLI_TERM_calls": 0,
     "MQCLOSE_calls": 1,
     "effect_order": [
      "MQPUT1",
      "DLI ISRT PAUTSUM0",
      "DLI ISRT PAUTDTL1",
      "CICS SYNCPOINT"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:354-379",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:438-465",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:660-731",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:741-765",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:857-919",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:332-342",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
    "app/cpy/CVACT01Y.cpy:4-17",
    "app/cpy/CVACT03Y.cpy:4-8",
    "app/cpy/CVCUS01Y.cpy:4-23"
   ]
  },
  {
   "id": "existing-summary-wins-and-tc-is-rescheduled",
   "purpose": "An existing summary supplies the credit decision, TC causes TERM then SCHD, FW counts as success, and account limits overwrite summary limits afterward. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00.123",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000000020.00",
       "ACCT-CURR-BAL": "+0000000020.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000005.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000099",
       "PA-AUTH-STATUS": "S",
       "PA-ACCOUNT-STATUS": [
        "AA",
        "BB",
        "CC",
        "DD",
        "EE"
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000300.00",
       "PA-CREDIT-BALANCE": "+000000900.00",
       "PA-CASH-BALANCE": "+000000050.00",
       "PA-APPROVED-AUTH-CNT": "+0002",
       "PA-DECLINED-AUTH-CNT": "+0003",
       "PA-APPROVED-AUTH-AMT": "+000000200.00",
       "PA-DECLINED-AUTH-AMT": "+000000075.00"
      }
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q",
      "MQMD-CORRELID": "CORRELATION00000000000001"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": [
      {
       "DIBSTAT": "TC"
      },
      {
       "DIBSTAT": "FW"
      }
     ],
     "DLI GU": {
      "DIBSTAT": "FW"
     },
     "DLI REPL": {
      "DIBSTAT": "FW"
     },
     "DLI ISRT PAUTDTL1": {
      "DIBSTAT": "FW"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,",
      "MQMD-CORRELID": "CORRELATION00000000000001"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "UPDATE",
      "key": "00000000001",
      "fields": {
       "PA-CREDIT-LIMIT": "+000000020.00",
       "PA-CASH-LIMIT": "+000000005.00",
       "PA-CREDIT-BALANCE": "+000001000.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0003",
       "PA-APPROVED-AUTH-AMT": "+000000300.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999876"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999876",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000100.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "DLI_SCHD_calls": 2,
     "DLI_TERM_calls": 1,
     "CICS_SYNCPOINT_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:85-93",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:293-309",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-631",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-828",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:857-919",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
   ]
  },
  {
   "id": "summary-insufficient-adds-previous-detail-amount",
   "purpose": "Decline uses summary credit and adds the preceding detail amount of 25.00, not the current 100.00, as the source does; reply text accumulates. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "PA-TRANSACTION-AMT": "+0000000025.00",
     "PA-CARD-NUM": "4000000000000001",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000005000.00",
       "ACCT-CURR-BAL": "+0000000000.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CREDIT-BALANCE": "+000000950.00",
       "PA-CASH-BALANCE": "+000000007.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000025.00",
       "PA-DECLINED-AUTH-CNT": "+0002",
       "PA-DECLINED-AUTH-AMT": "+000000010.00"
      }
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q", "MQMD-CORRELID": "CORRELATION00000000000002"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000001,100000,05,4100,          0.00,",
      "MQMD-CORRELID": "CORRELATION00000000000002"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "UPDATE",
      "key": "00000000001",
      "fields": {
       "PA-CREDIT-LIMIT": "+000005000.00",
       "PA-CASH-LIMIT": "+000000300.00",
       "PA-DECLINED-AUTH-CNT": "+0003",
       "PA-DECLINED-AUTH-AMT": "+000000035.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4100",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "D",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1,
     "DLI_TERM_calls": 0,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:46",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-690",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:698-731",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:756-765",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-828",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:34-47"
   ]
  },
  {
   "id": "account-insufficient-inserts-declined-summary",
   "purpose": "Absent summary falls back to account credit; a decline inserts a summary using the preceding detail amount, as the source does. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "PA-TRANSACTION-AMT": "+0000000025.00",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000950.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000001,100000,05,4100,          0.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "+000000000.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0000",
       "PA-DECLINED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000000.00",
       "PA-DECLINED-AUTH-AMT": "+000000025.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4100",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "D",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1,
     "DLI_TERM_calls": 0,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:630-631",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-706",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:874-919",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
   ]
  },
  {
   "id": "missing-card-declines-and-skips-other-data",
   "purpose": "With no retained found-summary flag, missing CCXREF declines with 3100 and skips all master and IMS record access; unassigned log codes and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "initial_WS-PAUT-SMRY-SEG-FLG": " ",
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4999999999999999",
      "absent": true
     }
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A001",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "4999999999999999    "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4999999999999999,TX0000000000001,100000,05,3100,          0.00,"
     }
    ],
    "data_changes": [],
    "exit": {
     "ACCTDAT_READ_calls": 0,
     "CUSTDAT_READ_calls": 0,
     "DLI_GU_calls": 0,
     "DLI_ISRT_calls": 0,
     "CICS_SYNCPOINT_calls": 1,
     "DLI_TERM_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:450-465",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:487-500",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-704",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:332-337",
    "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
   ]
  },
  {
   "id": "missing-card-can-use-stale-summary-and-approve",
   "purpose": "A missing card still approves from a retained found-summary flag and balance, as the source does; no IMS records are written. Unassigned log codes and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "WS-PAUT-SMRY-SEG-FLG": "Y",
     "PA-CREDIT-LIMIT": "+000001000.00",
     "PA-CREDIT-BALANCE": "+000000025.00",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4999999999999999",
      "absent": true
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A001",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "4999999999999999    "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4999999999999999,TX0000000000001,100000,00,0000,        100.00,"
     }
    ],
    "data_changes": [],
    "exit": {
     "ACCTDAT_READ_calls": 0,
     "CUSTDAT_READ_calls": 0,
     "DLI_GU_calls": 0,
     "DLI_ISRT_calls": 0,
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:441-465",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:490-500",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-698",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-731"
   ]
  },
  {
   "id": "missing-customer-still-approves",
   "purpose": "Missing CUSTDAT only warns; sufficient credit still approves and inserts using XREF-CUST-ID, as the source does. Unassigned log codes, filler, and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00.000",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000000.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "absent": true
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI ISRT PAUTSUM0": {
      "DIBSTAT": "  "
     },
     "DLI ISRT PAUTDTL1": {
      "DIBSTAT": "  "
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A003",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CUST NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "000000001           "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "+000000100.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-DECLINED-AUTH-CNT": "+0000",
       "PA-APPROVED-AUTH-AMT": "+000000100.00",
       "PA-DECLINED-AUTH-AMT": "+000000000.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000100.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:586-595",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-718",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:874-919",
    "app/cpy/CVCUS01Y.cpy:4-23",
    "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
   ]
  },
  {
   "id": "missing-customer-overrides-insufficient-reason",
   "purpose": "Missing customer takes precedence over insufficient funds in a decline reason, as the source does; declined totals use retained detail amount. Filler, unassigned log codes, and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "PA-TRANSACTION-AMT": "+0000000025.00",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000950.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "absent": true
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CREDIT-BALANCE": "+000000950.00",
       "PA-DECLINED-AUTH-CNT": "+0000",
       "PA-DECLINED-AUTH-AMT": "+000000000.00"
      }
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A003",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CUST NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "000000001           "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000001,100000,05,3100,          0.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "UPDATE",
      "key": "00000000001",
      "fields": {
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-DECLINED-AUTH-CNT": "+0001",
       "PA-DECLINED-AUTH-AMT": "+000000025.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "3100",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "D",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:586-595",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-706",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-828",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919"
   ]
  },
  {
   "id": "missing-account-without-summary-still-inserts",
   "purpose": "Missing account and summary decline with 3100 but still insert records, using retained account limits and prior detail amount as the source does. Filler, unassigned log codes, and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "ACCT-CREDIT-LIMIT": "+0000001500.00",
     "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00",
     "PA-TRANSACTION-AMT": "+0000000025.00",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "absent": true
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": "NOTFND", "detail": {"ACCT-CREDIT-LIMIT": "+0000001500.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A002",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "ACCT NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "00000000001         "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000001,100000,05,3100,          0.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001500.00",
       "PA-CASH-LIMIT": "+000000300.00",
       "PA-CREDIT-BALANCE": "+000000000.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0000",
       "PA-DECLINED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000000.00",
       "PA-DECLINED-AUTH-AMT": "+000000025.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "3100",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "D",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CUSTDAT_READ_calls": 1,
     "DLI_GU_calls": 1,
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:450-464",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:538-547",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-704",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919"
   ]
  },
  {
   "id": "missing-account-with-summary-can-approve",
   "purpose": "An existing summary allows approval despite missing ACCTDAT, then receives retained account limits as the source does. Filler, unassigned log codes, and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "ACCT-CREDIT-LIMIT": "+0000001500.00",
     "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00",
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "absent": true
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CREDIT-BALANCE": "+000000100.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000025.00"
      }
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": "NOTFND", "detail": {"ACCT-CREDIT-LIMIT": "+0000001500.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A002",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "ACCT NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "00000000001         "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "UPDATE",
      "key": "00000000001",
      "fields": {
       "PA-CREDIT-LIMIT": "+000001500.00",
       "PA-CASH-LIMIT": "+000000300.00",
       "PA-CREDIT-BALANCE": "+000000200.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0002",
       "PA-APPROVED-AUTH-AMT": "+000000125.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000100.00",
       "PA-APPROVED-AMT": "+0000000100.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:538-547",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-698",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-828",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:874-919"
   ]
  },
  {
   "id": "negative-amount-is-approved",
   "purpose": "No positive-amount validation exists: negative authorization reduces summary balances and approved totals, as the source does. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00.000",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000900.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI ISRT PAUTSUM0": {
      "DIBSTAT": "  "
     },
     "DLI ISRT PAUTDTL1": {
      "DIBSTAT": "  "
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,-50.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,-        50.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "-000000050.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-DECLINED-AUTH-CNT": "+0000",
       "PA-APPROVED-AUTH-AMT": "-000000050.00",
       "PA-DECLINED-AUTH-AMT": "+000000000.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220610",
       "PA-AUTH-ORIG-TIME": "100000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "100000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "-0000000050.00",
       "PA-APPROVED-AMT": "-0000000050.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000001",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:64-66",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:376-379",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-731",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
    "app/app-authorization-ims-db2-mq/cpy/CCPAURLY.cpy:19-24"
   ]
  },
  {
   "id": "short-request-keeps-previous-trailing-fields",
   "purpose": "A two-token request reuses all remaining request fields and amount, as the source does; it also appends the reply. Filler and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00.000",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 1,
     "WS-RESP-LENGTH": 64,
     "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,",
     "WS-TRANSACTION-AMT-AN": "25.00        ",
     "PA-RQ-AUTH-DATE": "220610",
     "PA-RQ-AUTH-TIME": "090000",
     "PA-RQ-CARD-NUM": "4000000000000001",
     "PA-RQ-AUTH-TYPE": "AUTH",
     "PA-RQ-CARD-EXPIRY-DATE": "1228",
     "PA-RQ-MESSAGE-TYPE": "010000",
     "PA-RQ-MESSAGE-SOURCE": "WEB   ",
     "PA-RQ-PROCESSING-CODE": "000000",
     "PA-RQ-TRANSACTION-AMT": "+0000000025.00",
     "PA-RQ-MERCHANT-CATAGORY-CODE": "5411",
     "PA-RQ-ACQR-COUNTRY-CODE": "840",
     "PA-RQ-POS-ENTRY-MODE": "01",
     "PA-RQ-MERCHANT-ID": "M1             ",
     "PA-RQ-MERCHANT-NAME": "SHOP                  ",
     "PA-RQ-MERCHANT-CITY": "ROME         ",
     "PA-RQ-MERCHANT-STATE": "RM",
     "PA-RQ-MERCHANT-ZIP": "00100    ",
     "PA-RQ-TRANSACTION-ID": "TX0000000000000"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000000.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CREDIT-BALANCE": "+000000025.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000025.00"
      }
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220611,110000"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 127,
      "body_prefix": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,4000000000000001,TX0000000000000,110000,00,0000,         25.00,"
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "UPDATE",
      "key": "00000000001",
      "fields": {
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "+000000050.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0002",
       "PA-APPROVED-AUTH-AMT": "+000000050.00"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "INSERT",
      "key": {
       "ACCNTID": "00000000001",
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999"
      },
      "fields": {
       "PA-AUTH-DATE-9C": "+77838",
       "PA-AUTH-TIME-9C": "+899999999",
       "PA-AUTH-ORIG-DATE": "220611",
       "PA-AUTH-ORIG-TIME": "110000",
       "PA-CARD-NUM": "4000000000000001",
       "PA-AUTH-TYPE": "AUTH",
       "PA-CARD-EXPIRY-DATE": "1228",
       "PA-MESSAGE-TYPE": "010000",
       "PA-MESSAGE-SOURCE": "WEB   ",
       "PA-AUTH-ID-CODE": "110000",
       "PA-AUTH-RESP-CODE": "00",
       "PA-AUTH-RESP-REASON": "0000",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000025.00",
       "PA-APPROVED-AMT": "+0000000025.00",
       "PA-MERCHANT-CATAGORY-CODE": "5411",
       "PA-ACQR-COUNTRY-CODE": "840",
       "PA-POS-ENTRY-MODE": "01",
       "PA-MERCHANT-ID": "M1             ",
       "PA-MERCHANT-NAME": "SHOP                  ",
       "PA-MERCHANT-CITY": "ROME         ",
       "PA-MERCHANT-STATE": "RM",
       "PA-MERCHANT-ZIP": "00100    ",
       "PA-TRANSACTION-ID": "TX0000000000000",
       "PA-MATCH-STATUS": "P",
       "PA-AUTH-FRAUD": " ",
       "PA-FRAUD-RPT-DATE": "        "
      }
     }
    ],
    "exit": {
     "CICS_SYNCPOINT_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:354-379",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:660-731",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-828",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:874-919",
    "app/app-authorization-ims-db2-mq/cpy/CCPAURQY.cpy:19-36"
   ]
  },
  {
   "id": "schedule-failure",
   "purpose": "An unsuccessful first SCHD logs I001 and stops without reading records or retrying BA; unassigned log fields are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "BA"
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "BA       ",
       "ERR-MESSAGE": "IMS SCHD FAILED                                   "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_SCHD_calls": 1,
     "DLI_TERM_calls": 0,
     "CCXREF_READ_calls": 0,
     "MQPUT1_calls": 0,
     "MQCLOSE_calls": 1,
     "CICS_SYNCPOINT_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:293-317",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:441-448",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-977",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "tc-reschedule-failure",
   "purpose": "TC gets exactly one TERM and reschedule; a second TC fails without another retry. Unassigned log fields are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": [
      {
       "DIBSTAT": "TC"
      },
      {
       "DIBSTAT": "TC"
      }
     ],
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "TC       ",
       "ERR-MESSAGE": "IMS SCHD FAILED                                   "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_SCHD_calls": 2,
     "DLI_TERM_calls": 1,
     "CCXREF_READ_calls": 0,
     "MQPUT1_calls": 0,
     "MQCLOSE_calls": 1,
     "CICS_SYNCPOINT_calls": 0
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:298-317",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-977",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "xref-read-error",
   "purpose": "A CCXREF response other than NORMAL or NOTFND is critical and prevents a reply.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "CICS READ CCXREF": {
      "WS-RESP-CD": 12,
      "WS-REAS-CD": 34
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "C001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "C",
       "ERR-CODE-1": "000000012",
       "ERR-CODE-2": "000000034",
       "ERR-MESSAGE": "FAILED TO READ XREF FILE                          ",
       "ERR-EVENT-KEY": "4000000000000001    "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "ACCTDAT_READ_calls": 0,
     "CUSTDAT_READ_calls": 0,
     "DLI_GU_calls": 0,
     "MQPUT1_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:475-512",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022"
   ]
  },
  {
   "id": "account-read-error",
   "purpose": "An ACCTDAT response other than NORMAL or NOTFND is critical and stops before customer access.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "CICS READ ACCTDAT": {
      "WS-RESP-CD": 12,
      "WS-REAS-CD": 34
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "C002",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "C",
       "ERR-CODE-1": "000000012",
       "ERR-CODE-2": "000000034",
       "ERR-MESSAGE": "FAILED TO READ ACCT FILE                          ",
       "ERR-EVENT-KEY": "00000000001         "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "CUSTDAT_READ_calls": 0,
     "DLI_GU_calls": 0,
     "MQPUT1_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:523-560",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022",
    "app/cpy/CVACT03Y.cpy:5-7"
   ]
  },
  {
   "id": "customer-read-error",
   "purpose": "A CUSTDAT response other than NORMAL or NOTFND is critical and stops before summary access.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000000.00"
      }
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "CICS READ CUSTDAT": {
      "WS-RESP-CD": 12,
      "WS-REAS-CD": 34
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "C003",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "C",
       "ERR-CODE-1": "000000012",
       "ERR-CODE-2": "000000034",
       "ERR-MESSAGE": "FAILED TO READ CUST FILE                          ",
       "ERR-EVENT-KEY": "000000001           "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_GU_calls": 0,
     "MQPUT1_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:571-608",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022"
   ]
  },
  {
   "id": "summary-get-error",
   "purpose": "A GU status other than spaces, FW, or GE logs I002 and stops; the unassigned detail-card event key and ERR-CODE-2 are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000000.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "BA"
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I002",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "BA       ",
       "ERR-MESSAGE": "IMS GET SUMMARY FAILED                            "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQPUT1_calls": 0,
     "DLI_ISRT_calls": 0,
     "DLI_REPL_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-639",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:986-1022"
   ]
  },
  {
   "id": "reply-put-error-before-any-database-write",
   "purpose": "Reply failure stops before either IMS write; the request was read without MQ syncpoint. The unassigned detail-card event key and unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000900.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2085
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "delivered": false,
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     },
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M004",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "M",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002085",
       "ERR-MESSAGE": "FAILED TO PUT ON REPLY MQ                         "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_ISRT_calls": 0,
     "DLI_REPL_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:389-391",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-464",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:753-778",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "summary-insert-fails-after-reply",
   "purpose": "Failed summary ISRT logs I003 after the reply is already sent; no detail is inserted. Unassigned event key, ERR-CODE-2, and reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000900.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI ISRT PAUTSUM0": {
      "DIBSTAT": "II"
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     },
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I003",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "II       ",
       "ERR-MESSAGE": "IMS UPDATE SUMRY FAILED                           "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_ISRT_PAUTSUM0_calls": 1,
     "DLI_ISRT_PAUTDTL1_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-464",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:790-791",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-846",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "summary-replace-fails-after-reply",
   "purpose": "Failed summary REPL logs I003 after the reply; no fallback ISRT or detail write occurs. Unassigned event key, ERR-CODE-2, and reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000000.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CREDIT-BALANCE": "+000000100.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-APPROVED-AUTH-AMT": "+000000100.00"
      }
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "  "
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI REPL": {
      "DIBSTAT": "DA"
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     },
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I003",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "DA       ",
       "ERR-MESSAGE": "IMS UPDATE SUMRY FAILED                           "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "DLI_REPL_calls": 1,
     "DLI_ISRT_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-464",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:813-846",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "detail-insert-fails-after-summary",
   "purpose": "Detail failure follows a successful summary command and reply; this fixture commits that summary on normal return. ERR-CODE-2, filler, and the unwritten reply byte are omitted; commit behavior is explicitly platform supplied.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00.000",
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000001"
      }
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-CREDIT-LIMIT": "+0000001000.00",
       "ACCT-CURR-BAL": "+0000000900.00",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"
      }
     },
     {
      "store": "CUSTDAT",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": "00000000001",
      "absent": true
     }
    ],
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "DLI GU": {
      "DIBSTAT": "GE"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "DLI ISRT PAUTSUM0": {
      "DIBSTAT": "  "
     },
     "DLI ISRT PAUTDTL1": {
      "DIBSTAT": "II"
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     },
     "normal_RETURN_commits_successful_IMS_changes": true
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,"
     },
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "I004",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "I",
       "ERR-CODE-1": "II       ",
       "ERR-MESSAGE": "IMS INSERT DETL FAILED                            ",
       "ERR-EVENT-KEY": "4000000000000001    "
      }
     }
    ],
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": "00000000001",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CUST-ID": "000000001",
       "PA-AUTH-STATUS": " ",
       "PA-ACCOUNT-STATUS": [
        "  ",
        "  ",
        "  ",
        "  ",
        "  "
       ],
       "PA-CREDIT-LIMIT": "+000001000.00",
       "PA-CASH-LIMIT": "+000000200.00",
       "PA-CREDIT-BALANCE": "+000000100.00",
       "PA-CASH-BALANCE": "+000000000.00",
       "PA-APPROVED-AUTH-CNT": "+0001",
       "PA-DECLINED-AUTH-CNT": "+0000",
       "PA-APPROVED-AUTH-AMT": "+000000100.00",
       "PA-DECLINED-AUTH-AMT": "+000000000.00"
      }
     }
    ],
    "exit": {
     "DLI_ISRT_PAUTDTL1_calls": 1,
     "CICS_SYNCPOINT_calls": 0,
     "CICS_SYNCPOINT_ROLLBACK_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-464",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:790-791",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-847",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:913-931",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1019-1022",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31"
   ]
  },
  {
   "id": "error-log-write-failure-is-ignored",
   "purpose": "A failed CSSL WRITEQ does not stop a warning path or produce another diagnostic, as the source does. Unassigned log codes and the unwritten reply byte are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CCXREF",
      "key": "4999999999999999",
      "absent": true
     }
    ],
    "platform": {
     "initial_WS-PAUT-SMRY-SEG-FLG": " ",
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "incoming_MQMD": {
      "MQMD-REPLYTOQ": "REPLY.Q"
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "CICS WRITEQ TD CSSL": {
      "EIBRESP": "QIDERR"
     },
     "MQPUT1": {
      "WS-COMPCODE": 0
     },
     "MQGET_after_stimulus": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2033
     },
     "MQCLOSE": {
      "WS-COMPCODE": 0
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "delivered": false,
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A001",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "4999999999999999    "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 64,
      "body_prefix": "4999999999999999,TX0000000000001,100000,05,3100,          0.00,"
     }
    ],
    "data_changes": [],
    "exit": {
     "CSSL_WRITEQ_calls": 1,
     "CICS_SYNCPOINT_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:490-500",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-704",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1001-1010"
   ]
  },
  {
   "id": "critical-error-followed-by-close-warning",
   "purpose": "A close warning overwrites the critical log level during termination and produces a second log with the retained event key, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "platform": {
     "CICS RETRIEVE": {
      "EIBRESP": "NORMAL",
      "MQTM-QNAME": "REQUEST.Q"
     },
     "MQOPEN": {
      "WS-COMPCODE": 0
     },
     "DLI SCHD": {
      "DIBSTAT": "  "
     },
     "CICS READ CCXREF": {
      "WS-RESP-CD": 12,
      "WS-REAS-CD": 34
     },
     "MQCLOSE": {
      "WS-COMPCODE": 2,
      "WS-REASON": 2019
     }
    }
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "C001",
       "ERR-LEVEL": "C",
       "ERR-SUBSYSTEM": "C",
       "ERR-CODE-1": "000000012",
       "ERR-CODE-2": "000000034",
       "ERR-MESSAGE": "FAILED TO READ XREF FILE                          ",
       "ERR-EVENT-KEY": "4000000000000001    "
      }
     },
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "M005",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "M",
       "ERR-CODE-1": "000000002",
       "ERR-CODE-2": "000002019",
       "ERR-MESSAGE": "FAILED TO CLOSE REQUEST MQ                        ",
       "ERR-EVENT-KEY": "4000000000000001    "
      }
     }
    ],
    "data_changes": [],
    "exit": {
     "MQPUT1_calls": 0,
     "CICS_SYNCPOINT_calls": 0,
     "DLI_TERM_calls": 1,
     "MQCLOSE_calls": 1
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:501-512",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:966-975",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
   ]
  },
  {
   "id": "processing-limit-stops-after-request-501",
   "purpose": "The limit tests greater than 500 after processing, so request 501 completes and request 502 remains queued. Oversized MQPUT1 is explicitly accepted by this platform fixture; payload bytes beyond the 200-byte buffer are omitted.",
   "label": "not verified by execution",
   "given": {
    "clock": "2022-06-10 10:00:00",
    "state": {
     "WS-REQUEST-MQ-FLG": "O",
     "WS-MSG-PROCESSED": 500,
     "WS-REQSTS-PROCESS-LIMIT": 500,
     "WS-MSG-LOOP-FLG": "N",
     "WS-MSG-AVAILABLE-FLG": "M",
     "WS-RESP-LENGTH": 201,
     "WS-PAUT-SMRY-SEG-FLG": "N"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4999999999999999",
      "absent": true
     },
     {
      "store": "REQUEST.Q",
      "key": 2,
      "fields": {
       "body": "220610,100001,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000502"
      }
     }
    ],
    "responses": [
     {"command": "MQGET", "resource": "REQUEST.Q", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
     {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
     {"command": "MQPUT1", "resource": "REPLY.Q", "occurrence": 1, "response": 0},
     {"command": "MQCLOSE", "resource": "REQUEST.Q", "occurrence": 1, "response": 0}
    ]
   },
   "when": {
    "message": {
     "queue": "REQUEST.Q",
     "body": "220610,100000,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000501"
    }
   },
   "then": {
    "transfer": {
     "kind": "RETURN"
    },
    "messages": [
     {
      "queue": "CSSL",
      "length": 122,
      "fields": {
       "ERR-DATE": "220610",
       "ERR-TIME": "100000",
       "ERR-APPLICATION": "CP00    ",
       "ERR-PROGRAM": "COPAUA0C",
       "ERR-LOCATION": "A001",
       "ERR-LEVEL": "W",
       "ERR-SUBSYSTEM": "A",
       "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ",
       "ERR-EVENT-KEY": "4999999999999999    "
      }
     },
     {
      "queue": "REPLY.Q",
      "length": 201
     }
    ],
    "data_changes": [],
    "exit": {
     "WS-MSG-PROCESSED": 501,
     "WS-MSG-LOOP-FLG": "E",
     "CICS_SYNCPOINT_calls": 1,
     "MQGET_calls_after_stimulus": 0,
     "MQCLOSE_calls": 1,
     "DLI_TERM_calls": 0,
     "remaining_request_body": "220610,100001,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000502"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:40-46",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:108",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-344",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-731",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:756-765",
    "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-961"
   ]
  }
 ]
}
```