COPAUA0C is an MQ consumer, despite its “online” classification: it has no maps, AID handling, or transfers to other programs. `body: null` below means CP00 is triggered but its request queue is empty.

All eight supplied application copybooks were read. The referenced IBM copybooks CMQODV, CMQMDV, CMQV, CMQTML, CMQPMOV, and CMQGMOV are absent from `legacy/`; their constants remain symbolic. Unless overridden, the platform fixture supplies `MQTM-QNAME = AUTH.REQUEST`, successful MQ calls, successful DL/I statuses `"  "`, and no further messages after those specified. Request MQMD values are `REPLYTOQ = AUTH.REPLY` and `CORRELID = ABCDEFGHIJKLMNOPQRSTUVWX`. Unspecified fields in fixture records are spaces for alphanumeric fields and valid numeric zero for numeric fields. Failed reads leave their target unchanged.

`history` describes an already running CP00 task immediately before the stimulus. Reply `body_prefix` excludes bytes the source does not initialize. `data_changes` records successful database command images in order; durability after a later fatal error depends on platform transaction handling. Signed numeric strings show the picture’s digits and scale, rather than their packed or overpunched byte encoding.

```json
{
  "program": "COPAUA0C",
  "scenarios": [
    {
      "id": "first-entry-empty-request-queue",
      "purpose": "First entry opens and waits on the triggered queue, then returns when no message is available; initial PSB flag is platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 00:00:00",
        "platform": {
          "RETRIEVE": {"EIBRESP": "NORMAL", "MQTM-QNAME": "AUTH.REQUEST"},
          "MQGET": {"completion": "not MQCC-OK", "reason": "MQRC-NO-MSG-AVAILABLE"}
        }
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": null}},
      "then": {
        "messages": [],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": [
          "MQOPEN AUTH.REQUEST with MQOO-INPUT-SHARED and connection handle 0",
          "MQGET buffer length 500; wait interval 5000; options MQGMO-NO-SYNCPOINT + MQGMO-WAIT + MQGMO-CONVERT + MQGMO-FAIL-IF-QUIESCING",
          "MQGET resets MSGID to MQMI-NONE, CORRELID to MQCI-NONE, FORMAT to MQFMT-STRING",
          "MQCLOSE request handle with MQCO-NONE",
          "No CICS SYNCPOINT"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:220-246",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:255-271",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:386-418",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-975"
      ]
    },
    {
      "id": "approve-account-boundary-and-insert-new-summary",
      "purpose": "Approve equality with account availability, ignore inactive/expired data, and initialize the new summary balance from the authorization alone, as the source does; uninitialized filler and reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 00:00:00",
        "data": [
          {
            "store": "CCXREF",
            "dataset": "AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS",
            "key": "4000000000000001",
            "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"},
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "fields": {
              "ACCT-ID": "00000000001",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CREDIT-LIMIT": "+0000001000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00",
              "ACCT-CURR-BAL": "+0000000950.00",
              "ACCT-EXPIRAION-DATE": "2000-01-01"
            },
            "absent": false
          },
          {"store": "CUSTDAT", "dataset": "AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000001", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {
        "message": {
          "queue": "AUTH.REQUEST",
          "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"
        }
      },
      "then": {
        "messages": [
          {
            "operation": "MQPUT1",
            "queue": "AUTH.REPLY",
            "length": 64,
            "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
            "fields": {
              "MQMD-MSGTYPE": "MQMT-REPLY",
              "MQMD-CORRELID": "ABCDEFGHIJKLMNOPQRSTUVWX",
              "MQMD-REPLYTOQ": "                                                ",
              "MQMD-REPLYTOQMGR": "                                                ",
              "MQMD-PERSISTENCE": "MQPER-NOT-PERSISTENT",
              "MQMD-EXPIRY": 50,
              "MQMD-FORMAT": "MQFMT-STRING"
            }
          }
        ],
        "data_changes": [
          {
            "store": "PAUTSUM0",
            "operation": "INSERT",
            "key": "+00000000001",
            "fields": {
              "PA-ACCT-ID": "+00000000001",
              "PA-CUST-ID": "000000001",
              "PA-AUTH-STATUS": " ",
              "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
              "PA-CREDIT-LIMIT": "+000001000.00",
              "PA-CASH-LIMIT": "+000000200.00",
              "PA-CREDIT-BALANCE": "+000000050.00",
              "PA-CASH-BALANCE": "+000000000.00",
              "PA-APPROVED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000050.00",
              "PA-DECLINED-AUTH-AMT": "+000000000.00"
            }
          },
          {
            "store": "PAUTDTL1",
            "operation": "INSERT",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"},
            "fields": {
              "PA-AUTH-DATE-9C": "+77838",
              "PA-AUTH-TIME-9C": "+999999999",
              "PA-AUTH-ORIG-DATE": "991231",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4000000000000001",
              "PA-AUTH-TYPE": "SALE",
              "PA-CARD-EXPIRY-DATE": "0120",
              "PA-MESSAGE-TYPE": "010000",
              "PA-MESSAGE-SOURCE": "POS001",
              "PA-AUTH-ID-CODE": "123456",
              "PA-AUTH-RESP-CODE": "00",
              "PA-AUTH-RESP-REASON": "0000",
              "PA-PROCESSING-CODE": "000000",
              "PA-TRANSACTION-AMT": "+0000000050.00",
              "PA-APPROVED-AMT": "+0000000050.00",
              "PA-MERCHANT-CATAGORY-CODE": "5411",
              "PA-ACQR-COUNTRY-CODE": "840",
              "PA-POS-ENTRY-MODE": "01",
              "PA-MERCHANT-ID": "MERCHANT0000001",
              "PA-MERCHANT-NAME": "SHOP                  ",
              "PA-MERCHANT-CITY": "ROME         ",
              "PA-MERCHANT-STATE": "RM",
              "PA-MERCHANT-ZIP": "000001234",
              "PA-TRANSACTION-ID": "TX0000000000001",
              "PA-MATCH-STATUS": "P",
              "PA-AUTH-FRAUD": " ",
              "PA-FRAUD-RPT-DATE": "        "
            }
          }
        ],
        "exit": "CICS RETURN",
        "output_contains": [
          "SCHD PSBPAUTB",
          "CCXREF READ key length 16, record length 50",
          "ACCTDAT READ key length 11, record length 300",
          "CUSTDAT READ key length 9, record length 500",
          "GU PAUTSUM0 using PCB 1 and ACCNTID +00000000001",
          "MQPUT1 precedes summary INSERT, which precedes detail INSERT",
          "PAUTSUM0 command image length 100; PAUTDTL1 SEGLENGTH 200",
          "One CICS SYNCPOINT after both INSERT commands",
          "No DLI TERM at ordinary completion after the SYNCPOINT",
          "MQCLOSE request handle"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-343",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:354-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:438-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-731",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:741-765",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-835",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:857-919",
        "app/app-authorization-ims-db2-mq/cpy/CCPAURQY.cpy:19-36",
        "app/app-authorization-ims-db2-mq/cpy/CCPAURLY.cpy:19-24",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
        "app/cpy/CVACT01Y.cpy:4-17",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVCUS01Y.cpy:4-28"
      ]
    },
    {
      "id": "existing-summary-wins-and-tc-is-rescheduled",
      "purpose": "Use summary availability at equality despite zero account availability, retry TC once, accept FW throughout, and preserve summary identity/status fields, as the source does; initial detail filler and reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000001000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {
            "store": "PAUTSUM0",
            "key": "+00000000001",
            "fields": {
              "PA-ACCT-ID": "+00000000001",
              "PA-CUST-ID": "000000999",
              "PA-AUTH-STATUS": "X",
              "PA-ACCOUNT-STATUS": ["A1", "B2", "C3", "D4", "E5"],
              "PA-CREDIT-LIMIT": "+000000300.00",
              "PA-CASH-LIMIT": "+000000020.00",
              "PA-CREDIT-BALANCE": "+000000250.00",
              "PA-CASH-BALANCE": "+000000009.00",
              "PA-APPROVED-AUTH-CNT": "+0002",
              "PA-DECLINED-AUTH-CNT": "+0004",
              "PA-APPROVED-AUTH-AMT": "+000000025.00",
              "PA-DECLINED-AUTH-AMT": "+000000040.00"
            },
            "absent": false
          }
        ],
        "platform": {
          "SCHD": [{"DIBSTAT": "TC"}, {"DIBSTAT": "FW"}],
          "GU PAUTSUM0": {"DIBSTAT": "FW"},
          "REPL PAUTSUM0": {"DIBSTAT": "FW"},
          "ISRT PAUTDTL1": {"DIBSTAT": "FW"}
        }
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"}],
        "data_changes": [
          {
            "store": "PAUTSUM0", "operation": "UPDATE", "key": "+00000000001",
            "fields": {
              "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000999",
              "PA-AUTH-STATUS": "X", "PA-ACCOUNT-STATUS": ["A1", "B2", "C3", "D4", "E5"],
              "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
              "PA-CREDIT-BALANCE": "+000000300.00", "PA-CASH-BALANCE": "+000000000.00",
              "PA-APPROVED-AUTH-CNT": "+0003", "PA-DECLINED-AUTH-CNT": "+0004",
              "PA-APPROVED-AUTH-AMT": "+000000075.00", "PA-DECLINED-AUTH-AMT": "+000000040.00"
            }
          },
          {
            "store": "PAUTDTL1", "operation": "INSERT",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"},
            "fields": {
              "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999",
              "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4000000000000001", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
              "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001",
              "PA-AUTH-ID-CODE": "123456", "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000",
              "PA-PROCESSING-CODE": "000000", "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000050.00",
              "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
              "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ",
              "PA-MERCHANT-CITY": "ROME         ", "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234",
              "PA-TRANSACTION-ID": "TX0000000000001", "PA-MATCH-STATUS": "P",
              "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
            }
          }
        ],
        "exit": "CICS RETURN",
        "output_contains": ["SCHD PSBPAUTB, TERM, SCHD PSBPAUTB in that order", "No CSSL error record", "One CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:85-94",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:292-317",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:626-640",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-838",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-923",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    },
    {
      "id": "summary-insufficient-adds-previous-detail-amount",
      "purpose": "Decline one cent above summary availability and add the prior detail amount 50.00 to the declined total instead of the current 50.01, as the source does; preserved filler and reply byte 127 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1,
          "WS-MSG-PROCESSED": 1,
          "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002",
            "PA-CREDIT-LIMIT": "+000000300.00", "PA-CASH-LIMIT": "+000000020.00",
            "PA-CREDIT-BALANCE": "+000000250.00", "PA-CASH-BALANCE": "+000000009.00",
            "PA-APPROVED-AUTH-CNT": "+0002", "PA-DECLINED-AUTH-CNT": "+0004",
            "PA-APPROVED-AUTH-AMT": "+000000025.00", "PA-DECLINED-AUTH-AMT": "+000000040.00"
          }, "absent": false}
        ]
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.01,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [{"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,4100,          0.00,"}],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "UPDATE", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002",
            "PA-AUTH-STATUS": " ", "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000250.00", "PA-CASH-BALANCE": "+000000009.00",
            "PA-APPROVED-AUTH-CNT": "+0002", "PA-DECLINED-AUTH-CNT": "+0005",
            "PA-APPROVED-AUTH-AMT": "+000000025.00", "PA-DECLINED-AUTH-AMT": "+000000090.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999",
            "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456", "PA-CARD-NUM": "4000000000000002",
            "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120", "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001",
            "PA-AUTH-ID-CODE": "123456", "PA-AUTH-RESP-CODE": "05", "PA-AUTH-RESP-REASON": "4100", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.01", "PA-APPROVED-AMT": "+0000000000.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000002",
            "PA-MATCH-STATUS": "D", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["One additional CICS SYNCPOINT", "No CSSL error record", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-706",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:720-731",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-835",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:885-905",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:23-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-47"
      ]
    },
    {
      "id": "account-insufficient-inserts-declined-summary",
      "purpose": "Without a summary, decline one cent above account availability and initialize declined totals using the prior detail amount, as the source does; filler and reply byte 127 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000000950.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.01,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [{"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,4100,          0.00,"}],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000000.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001",
            "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000050.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000002", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "05", "PA-AUTH-RESP-REASON": "4100", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.01", "PA-APPROVED-AMT": "+0000000000.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000002",
            "PA-MATCH-STATUS": "D", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:630-631",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-706",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    },
    {
      "id": "missing-customer-still-approves",
      "purpose": "A missing customer logs a warning but does not itself decline authorization, as the source does; initial error-code fields, filler, and reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "absent": true},
          {"store": "PAUTSUM0", "key": "+00000000001", "absent": true}
        ],
        "platform": {"CUSTDAT READ": {"RESP": "NOTFND"}, "GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A003", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CUST NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "000000001           "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"}
        ],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000001", "fields": {
            "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000050.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
            "PA-APPROVED-AUTH-AMT": "+000000050.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000001", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000050.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000001",
            "PA-MATCH-STATUS": "P", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["GU PAUTSUM0 still occurs after CUSTDAT NOTFND", "One CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:450-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:583-595",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-704",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1009",
        "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
      ]
    },
    {
      "id": "missing-customer-overrides-insufficient-reason",
      "purpose": "When funds also cause a decline, missing customer selects 3100 before 4100, as the source does; prior detail supplies the declined total, and filler/error-code/reply-tail bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "fields": {"ACCT-CREDIT-LIMIT": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000000.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000002", "absent": true},
          {"store": "PAUTSUM0", "key": "+00000000002", "absent": true}
        ],
        "platform": {"CUSTDAT READ": {"RESP": "NOTFND"}, "GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A003", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CUST NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "000000002           "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,3100,          0.00,"}
        ],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000000000.00", "PA-CASH-LIMIT": "+000000000.00",
            "PA-CREDIT-BALANCE": "+000000000.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001",
            "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000050.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000002", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "05", "PA-AUTH-RESP-REASON": "3100", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000000.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000002",
            "PA-MATCH-STATUS": "D", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:586-595",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-706",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
        "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
      ]
    },
    {
      "id": "missing-account-without-summary-still-inserts",
      "purpose": "Missing account declines 3100 but still reads customer/summary and inserts both segments using stale account limits and the previous detail amount, as the source does; filler/error-code/reply-tail bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "ACCOUNT-RECORD": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"},
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "absent": true},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "absent": true}
        ],
        "platform": {"ACCTDAT READ": {"RESP": "NOTFND"}, "GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A002", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "ACCT NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "00000000002         "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,3100,          0.00,"}
        ],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000000.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001",
            "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000050.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000002", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "05", "PA-AUTH-RESP-REASON": "3100", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000000.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000002",
            "PA-MATCH-STATUS": "D", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["CUSTDAT READ and GU PAUTSUM0 occur despite ACCTDAT NOTFND", "One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:450-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:538-547",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-704",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919"
      ]
    },
    {
      "id": "missing-account-with-summary-can-approve",
      "purpose": "An existing funded summary allows approval despite missing account; stale account limits overwrite the summary, as the source does; filler/error-code/reply-tail bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "ACCOUNT-RECORD": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"},
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "absent": true},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "fields": {"PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-CREDIT-LIMIT": "+000000100.00", "PA-CREDIT-BALANCE": "+000000000.00"}, "absent": false}
        ],
        "platform": {"ACCTDAT READ": {"RESP": "NOTFND"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A002", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "ACCT NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "00000000002         "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,         50.00,"}
        ],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "UPDATE", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000050.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
            "PA-APPROVED-AUTH-AMT": "+000000050.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000002", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000050.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000002",
            "PA-MATCH-STATUS": "P", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:538-547",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-704",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:810-828",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919"
      ]
    },
    {
      "id": "missing-xref-declines-after-prior-summary-not-found",
      "purpose": "With the carried summary-found flag N, missing card declines 3100 and skips all other reads and writes, as the source does; error-code fields and reply byte 127 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "WS-PAUT-SMRY-SEG-FLG": "N",
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"
        },
        "data": [{"store": "CCXREF", "key": "4000000000000002", "absent": true}],
        "platform": {"CCXREF READ": {"RESP": "NOTFND"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,3100,          0.00,"}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No ACCTDAT READ, CUSTDAT READ, GU, REPL, or ISRT for this request", "One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:441-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:475-500",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-704",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-731",
        "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
      ]
    },
    {
      "id": "missing-xref-can-use-stale-summary-and-approve",
      "purpose": "Missing card can approve from a previous account's summary because the summary flag is not reset, as the source does; no database write follows, and error-code/reply-tail bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64, "WS-PAUT-SMRY-SEG-FLG": "Y",
          "PENDING-AUTH-SUMMARY": {"PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000050.00"},
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"
        },
        "data": [{"store": "CCXREF", "key": "4000000000000002", "absent": true}],
        "platform": {"CCXREF READ": {"RESP": "NOTFND"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,         50.00,"}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No ACCTDAT READ, CUSTDAT READ, GU, REPL, or ISRT for this request", "One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:441-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:490-500",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695"
      ]
    },
    {
      "id": "negative-amount-is-approved",
      "purpose": "NUMVAL accepts the signed amount and approval reduces balance and approved total, as the source does; there is no positive-amount validation, and initial filler/reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000000.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000001", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,-5.25,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         -5.25,"}],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000001", "fields": {
            "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000000000.00", "PA-CASH-LIMIT": "+000000000.00",
            "PA-CREDIT-BALANCE": "-000000005.25", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
            "PA-APPROVED-AUTH-AMT": "-000000005.25", "PA-DECLINED-AUTH-AMT": "+000000000.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000001", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "-0000000005.25", "PA-APPROVED-AMT": "-0000000005.25",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000001",
            "PA-MATCH-STATUS": "P", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["One CICS SYNCPOINT", "No CSSL error record", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:354-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:673-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:720-731",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919"
      ]
    },
    {
      "id": "short-request-keeps-previous-trailing-fields",
      "purpose": "A nine-token request keeps prior merchant and transaction fields and accepts zero, as the source does; preserved filler and reply byte 127 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "PENDING-AUTH-REQUEST": {
            "PA-RQ-MERCHANT-CATAGORY-CODE": "5411", "PA-RQ-ACQR-COUNTRY-CODE": "840", "PA-RQ-POS-ENTRY-MODE": "01",
            "PA-RQ-MERCHANT-ID": "MERCHANT0000001", "PA-RQ-MERCHANT-NAME": "SHOP                  ",
            "PA-RQ-MERCHANT-CITY": "ROME         ", "PA-RQ-MERCHANT-STATE": "RM",
            "PA-RQ-MERCHANT-ZIP": "000001234", "PA-RQ-TRANSACTION-ID": "TX0000000000001"
          }
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "fields": {"ACCT-CREDIT-LIMIT": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000000.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00"}},
      "then": {
        "messages": [{"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000001,123456,00,0000,          0.00,"}],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000002", "fields": {
            "PA-ACCT-ID": "+00000000002", "PA-CUST-ID": "000000002", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000000000.00", "PA-CASH-LIMIT": "+000000000.00",
            "PA-CREDIT-BALANCE": "+000000000.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
            "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
          }},
          {"store": "PAUTDTL1", "operation": "INSERT", "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999"}, "fields": {
            "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
            "PA-CARD-NUM": "4000000000000002", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
            "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
            "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000", "PA-PROCESSING-CODE": "000000",
            "PA-TRANSACTION-AMT": "+0000000000.00", "PA-APPROVED-AMT": "+0000000000.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
            "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000001",
            "PA-MATCH-STATUS": "P", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": ["No validation message for missing tokens", "One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:351-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:660-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-833",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:877-919",
        "app/app-authorization-ims-db2-mq/cpy/CCPAURQY.cpy:19-36"
      ]
    },
    {
      "id": "overlong-tokens-truncate-and-extra-token-is-ignored",
      "purpose": "UNSTRING truncates overlong receivers and ignores a nineteenth token without validation, as the source does; the forced subsequent read failure exposes parsed card lookup, while later outputs are not reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"CCXREF READ": {"RESP": 12, "RESP2": 34}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231EXTRA,123456EXTRA,4000000000000001EXTRA,SALEEXTRA,0120EXTRA,010000EXTRA,POS001EXTRA,000000,50.00,5411EXTRA,840EXTRA,01,MERCHANT0000001EXTRA,SHOP,ROME,RM,000001234EXTRA,TX0000000000001EXTRA,IGNORED"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "C001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "C",
          "ERR-CODE-1": "000000012", "ERR-CODE-2": "000000034",
          "ERR-MESSAGE": "FAILED TO READ XREF FILE                          ", "ERR-EVENT-KEY": "4000000000000001    "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["CCXREF READ uses key 4000000000000001 and key length 16", "No MQPUT1", "DLI TERM", "MQCLOSE request handle", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:354-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:475-512",
        "app/app-authorization-ims-db2-mq/cpy/CCPAURQY.cpy:19-36"
      ]
    },
    {
      "id": "request-queue-open-fails",
      "purpose": "A failed request MQOPEN logs M001 and terminates; initial event key and initial PSB flag are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"MQOPEN": {"completion": 2, "reason": 2085}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": null}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "M001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "M",
          "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002085",
          "ERR-MESSAGE": "REQ MQ OPEN ERROR                                 "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No MQGET", "No MQPUT1", "No MQCLOSE because request-open flag remains C", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:119-121",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:255-282",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:943-975",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022",
        "app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy:19-40"
      ]
    },
    {
      "id": "retrieve-failure-is-not-logged",
      "purpose": "Failed RETRIEVE does not assign a request queue or inspect the supplied commarea, as the source does; the resulting MQOPEN queue name and initial event key are undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"LK-COMMAREA": "IGNORED"},
        "clock": "2022-06-10 00:00:00",
        "platform": {
          "RETRIEVE": {"EIBRESP": "NOTFND"},
          "MQOPEN": {"completion": 2, "reason": 2085}
        }
      },
      "when": {"link": {"commarea": {"LK-COMMAREA": "IGNORED"}}},
      "then": {
        "commarea": {"LK-COMMAREA": "IGNORED"},
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "M001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "M",
          "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002085",
          "ERR-MESSAGE": "REQ MQ OPEN ERROR                                 "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["MQOPEN is attempted despite RETRIEVE NOTFND", "No separate RETRIEVE diagnostic", "No MQGET", "No MQCLOSE"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:214-246",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:257-282",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
      ]
    },
    {
      "id": "request-get-fails-with-other-reason",
      "purpose": "A nonempty-error MQGET logs M003 under subsystem CICS rather than MQ, as the source does; initial detail card/event key is undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"MQGET": {"completion": 2, "reason": 2195}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": null}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "M003", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "C",
          "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002195",
          "ERR-MESSAGE": "FAILED TO READ REQUEST MQ                         "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No SCHD", "No file READ", "No MQPUT1", "MQCLOSE request handle", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:400-429",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "schedule-ba-is-fatal-without-retry",
      "purpose": "BA is named as a retry condition but SCHD does not retry it, as the source does; initial error code 2, event key, and PSB flag are undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"SCHD": [{"DIBSTAT": "BA"}]}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "I001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "BA       ",
          "ERR-MESSAGE": "IMS SCHD FAILED                                   "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["Exactly one SCHD PSBPAUTB", "No CCXREF READ", "No MQPUT1", "MQCLOSE request handle", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:85-97",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:292-317",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:441-448",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "schedule-tc-retry-fails",
      "purpose": "TC causes TERM and one reschedule; a failing second SCHD is logged using its status with no third attempt, as the source does; initial code 2 and event key are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"SCHD": [{"DIBSTAT": "TC"}, {"DIBSTAT": "TE"}]}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "I001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "TE       ",
          "ERR-MESSAGE": "IMS SCHD FAILED                                   "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["SCHD PSBPAUTB, TERM, SCHD PSBPAUTB in that order", "No third SCHD", "No CCXREF READ", "No MQPUT1", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:292-317",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1022"
      ]
    },
    {
      "id": "xref-read-error-and-term-status-ignored",
      "purpose": "A CCXREF response other than NORMAL or NOTFND is fatal; a failing cleanup TERM receives no additional handling, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {"CCXREF READ": {"RESP": 12, "RESP2": 34}, "TERM": {"DIBSTAT": "BA"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "C001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "C",
          "ERR-CODE-1": "000000012", "ERR-CODE-2": "000000034",
          "ERR-MESSAGE": "FAILED TO READ XREF FILE                          ", "ERR-EVENT-KEY": "4000000000000001    "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No ACCTDAT READ or CUSTDAT READ", "No MQPUT1", "One cleanup DLI TERM", "MQCLOSE request handle", "No CICS SYNCPOINT", "No additional log for TERM status BA"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:475-512",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-947",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "account-read-error-then-close-warning",
      "purpose": "Account read failure terminates; cleanup close failure overwrites the log level with warning and retains the account event key, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [{"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false}],
        "platform": {"ACCTDAT READ": {"RESP": 12, "RESP2": 34}, "MQCLOSE": {"completion": 2, "reason": 2019}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "C002", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "C",
            "ERR-CODE-1": "000000012", "ERR-CODE-2": "000000034",
            "ERR-MESSAGE": "FAILED TO READ ACCT FILE                          ", "ERR-EVENT-KEY": "00000000001         "
          }},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "M005", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "M",
            "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002019",
            "ERR-MESSAGE": "FAILED TO CLOSE REQUEST MQ                        ", "ERR-EVENT-KEY": "00000000001         "
          }}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No CUSTDAT READ or GU", "No MQPUT1", "DLI TERM before MQCLOSE", "Exactly one MQCLOSE attempt", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:523-560",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-975",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "customer-read-error",
      "purpose": "A customer read response other than NORMAL or NOTFND is fatal before summary lookup.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}, "absent": false}
        ],
        "platform": {"CUSTDAT READ": {"RESP": 12, "RESP2": 34}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "C003", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "C",
          "ERR-CODE-1": "000000012", "ERR-CODE-2": "000000034",
          "ERR-MESSAGE": "FAILED TO READ CUST FILE                          ", "ERR-EVENT-KEY": "000000001           "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No GU", "No MQPUT1", "DLI TERM", "MQCLOSE request handle", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:571-608",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-947",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "summary-get-error",
      "purpose": "GU statuses other than spaces, FW, or GE are fatal; initial code 2 and the not-yet-populated detail card event key are undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GB"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "I002", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "GB       ",
          "ERR-MESSAGE": "IMS GET SUMMARY FAILED                            "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["GU PAUTSUM0 uses ACCNTID +00000000001 and PCB 1", "No MQPUT1", "No REPL or ISRT", "DLI TERM", "MQCLOSE request handle", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:85-94",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-639",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "reply-put-error-before-any-database-write",
      "purpose": "MQPUT1 failure terminates before database writes and logs the previous detail's card rather than the current request card, as the source does; reply byte 127 is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64,
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,",
          "PENDING-AUTH-DETAILS": {"PA-CARD-NUM": "4000000000000001", "PA-TRANSACTION-AMT": "+0000000050.00"}
        },
        "data": [
          {"store": "CCXREF", "key": "4000000000000002", "fields": {"XREF-CARD-NUM": "4000000000000002", "XREF-ACCT-ID": "00000000002", "XREF-CUST-ID": "000000002"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000002", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000002", "fields": {"CUST-ID": "000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000002", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}, "MQPUT1": {"completion": 2, "reason": 2085}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "result": "failed", "length": 127, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,         50.00,"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "M004", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "M",
            "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002085",
            "ERR-MESSAGE": "FAILED TO PUT ON REPLY MQ                         ", "ERR-EVENT-KEY": "4000000000000001    "
          }}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["No summary write or detail INSERT", "No additional CICS SYNCPOINT", "DLI TERM", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:738-778",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:879",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "summary-insert-fails-after-reply",
      "purpose": "A failed root INSERT logs I003 after an approval has already been sent, and prevents detail insertion, as the source does; initial code 2, event key, filler, and reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000001", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}, "ISRT PAUTSUM0": {"DIBSTAT": "II"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "I003", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "II       ",
            "ERR-MESSAGE": "IMS UPDATE SUMRY FAILED                           "
          }}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": [
          {
            "command": "ISRT PAUTSUM0", "result": "II", "fields": {
              "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-AUTH-STATUS": " ",
              "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
              "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
              "PA-CREDIT-BALANCE": "+000000050.00", "PA-CASH-BALANCE": "+000000000.00",
              "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000050.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
            }
          },
          "No PAUTDTL1 INSERT", "No CICS SYNCPOINT", "DLI TERM", "MQCLOSE request handle", "No explicit rollback command"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:790-791",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-846",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "summary-replace-fails-after-reply",
      "purpose": "A failed REPL follows an already sent approval and uses the same I003 failure path; initial code 2, detail event key, filler, and reply byte 64 are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000001", "fields": {"PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-CREDIT-LIMIT": "+000001000.00"}, "absent": false}
        ],
        "platform": {"REPL PAUTSUM0": {"DIBSTAT": "DJ"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "I003", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "DJ       ",
            "ERR-MESSAGE": "IMS UPDATE SUMRY FAILED                           "
          }}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": [
          {
            "command": "REPL PAUTSUM0", "result": "DJ", "fields": {
              "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-AUTH-STATUS": " ",
              "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
              "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
              "PA-CREDIT-BALANCE": "+000000050.00", "PA-CASH-BALANCE": "+000000000.00",
              "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000050.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
            }
          },
          "No PAUTDTL1 INSERT", "No CICS SYNCPOINT", "DLI TERM", "MQCLOSE request handle"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:620-624",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:790-846",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022"
      ]
    },
    {
      "id": "detail-insert-fails-after-summary",
      "purpose": "Detail insertion failure occurs after the reply and successful summary write; the error key now contains the current card, as the source does; initial code 2, filler, reply byte 64, and final database durability are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "data": [
          {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001"}, "absent": false},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00", "ACCT-CURR-BAL": "+0000000000.00"}, "absent": false},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": "+00000000001", "absent": true}
        ],
        "platform": {"GU PAUTSUM0": {"DIBSTAT": "GE"}, "ISRT PAUTDTL1": {"DIBSTAT": "GP"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000001,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000001"}},
      "then": {
        "messages": [
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 64, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "I004", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "I", "ERR-CODE-1": "GP       ",
            "ERR-MESSAGE": "IMS INSERT DETL FAILED                            ", "ERR-EVENT-KEY": "4000000000000001    "
          }}
        ],
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "INSERT", "key": "+00000000001", "fields": {
            "PA-ACCT-ID": "+00000000001", "PA-CUST-ID": "000000001", "PA-AUTH-STATUS": " ",
            "PA-ACCOUNT-STATUS": ["  ", "  ", "  ", "  ", "  "],
            "PA-CREDIT-LIMIT": "+000001000.00", "PA-CASH-LIMIT": "+000000200.00",
            "PA-CREDIT-BALANCE": "+000000050.00", "PA-CASH-BALANCE": "+000000000.00",
            "PA-APPROVED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-CNT": "+0000",
            "PA-APPROVED-AUTH-AMT": "+000000050.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"
          }}
        ],
        "exit": "CICS RETURN",
        "output_contains": [
          {
            "command": "ISRT PAUTDTL1", "result": "GP", "parent": "+00000000001", "SEGLENGTH": 200,
            "fields": {
              "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+999999999", "PA-AUTH-ORIG-DATE": "991231", "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4000000000000001", "PA-AUTH-TYPE": "SALE", "PA-CARD-EXPIRY-DATE": "0120",
              "PA-MESSAGE-TYPE": "010000", "PA-MESSAGE-SOURCE": "POS001", "PA-AUTH-ID-CODE": "123456",
              "PA-AUTH-RESP-CODE": "00", "PA-AUTH-RESP-REASON": "0000", "PA-PROCESSING-CODE": "000000",
              "PA-TRANSACTION-AMT": "+0000000050.00", "PA-APPROVED-AMT": "+0000000050.00",
              "PA-MERCHANT-CATAGORY-CODE": "5411", "PA-ACQR-COUNTRY-CODE": "840", "PA-POS-ENTRY-MODE": "01",
              "PA-MERCHANT-ID": "MERCHANT0000001", "PA-MERCHANT-NAME": "SHOP                  ", "PA-MERCHANT-CITY": "ROME         ",
              "PA-MERCHANT-STATE": "RM", "PA-MERCHANT-ZIP": "000001234", "PA-TRANSACTION-ID": "TX0000000000001",
              "PA-MATCH-STATUS": "P", "PA-AUTH-FRAUD": " ", "PA-FRAUD-RPT-DATE": "        "
            }
          },
          "No CICS SYNCPOINT", "No explicit rollback command", "DLI TERM", "MQCLOSE request handle"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:790-846",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:857-931",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:983-1022",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    },
    {
      "id": "close-failure-on-empty-queue-is-warning",
      "purpose": "A normal end with MQCLOSE failure logs warning M005 and still returns without retry; initial event key and PSB flag are undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {
          "MQGET": {"completion": "not MQCC-OK", "reason": "MQRC-NO-MSG-AVAILABLE"},
          "MQCLOSE": {"completion": 2, "reason": 2019}
        }
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": null}},
      "then": {
        "messages": [{"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
          "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
          "ERR-LOCATION": "M005", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "M",
          "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002019",
          "ERR-MESSAGE": "FAILED TO CLOSE REQUEST MQ                        "
        }}],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["Exactly one MQCLOSE attempt", "No MQPUT1", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:220-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:416-417",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:953-975",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1008-1009"
      ]
    },
    {
      "id": "failed-error-log-write-is-not-retried",
      "purpose": "WRITEQ TD NOHANDLE failure does not prevent the critical termination path, as the source does; initial event key and PSB flag are undefined and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "platform": {
          "MQOPEN": {"completion": 2, "reason": 2085},
          "WRITEQ TD CSSL": {"EIBRESP": "QIDERR"}
        }
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": null}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "result": "failed", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "M001", "ERR-LEVEL": "C", "ERR-SUBSYSTEM": "M",
            "ERR-CODE-1": "000000002", "ERR-CODE-2": "000002085",
            "ERR-MESSAGE": "REQ MQ OPEN ERROR                                 "
          }}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["Exactly one WRITEQ TD attempt", "No delivered CSSL record", "No MQGET", "No MQCLOSE", "No CICS SYNCPOINT"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:273-282",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1001-1022"
      ]
    },
    {
      "id": "reply-routing-is-read-from-each-request",
      "purpose": "Each successful MQGET replaces reply queue and saved correlation ID; the next reply still contains earlier response text, as the source does; reply byte 127 is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 1, "WS-MSG-PROCESSED": 1, "WS-RESP-LENGTH": 64, "WS-PAUT-SMRY-SEG-FLG": "N",
          "WS-REPLY-QNAME": "AUTH.REPLY",
          "WS-SAVE-CORRELID": "ABCDEFGHIJKLMNOPQRSTUVWX",
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,"
        },
        "data": [{"store": "CCXREF", "key": "4000000000000002", "absent": true}],
        "platform": {
          "MQGET": {"completion": "MQCC-OK", "MQMD-REPLYTOQ": "OTHER.REPLY", "MQMD-CORRELID": "ZYXWVUTSRQPONMLKJIHGFEDC"},
          "CCXREF READ": {"RESP": "NOTFND"}
        }
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,50.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "OTHER.REPLY", "length": 127,
            "fields": {"MQMD-CORRELID": "ZYXWVUTSRQPONMLKJIHGFEDC"},
            "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,05,3100,          0.00,"
          }
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["One additional CICS SYNCPOINT", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:410-414",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-731",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:741-765"
      ]
    },
    {
      "id": "reply-buffer-overflows-on-fourth-response",
      "purpose": "The response pointer is never reset: the third send requests 190 bytes, the fourth truncates the STRING and requests 201 bytes from a 200-byte buffer, and the fifth repeats it, as the source does; extra platform memory bytes and error-code fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 2, "WS-MSG-PROCESSED": 2, "WS-RESP-LENGTH": 127, "WS-PAUT-SMRY-SEG-FLG": "Y",
          "PENDING-AUTH-SUMMARY": {"PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000050.00"},
          "W02-PUT-BUFFER-prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,"
        },
        "data": [{"store": "CCXREF", "key": "4000000000000002", "absent": true}],
        "following_messages": [
          {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"},
          {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}
        ],
        "platform": {"CCXREF READ": {"RESP": "NOTFND"}, "MQPUT1": {"completion": "MQCC-OK"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 190, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 201, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,40000000000"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 201, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,40000000000"}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": ["Three additional CICS SYNCPOINT commands", "No overflow diagnostic or buffer reset", "MQCLOSE request handle"]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:46",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:108",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-343",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:490-500",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:720-731",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:756-765"
      ]
    },
    {
      "id": "limit-processes-request-501-and-leaves-502",
      "purpose": "The greater-than check permits request 501 and then stops without reading request 502, as the source does; the already-overflowed reply's byte 201 and error-code fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null, "clock": "2022-06-10 00:00:00",
        "history": {
          "completed_requests": 499, "WS-MSG-PROCESSED": 499, "WS-RESP-LENGTH": 201, "WS-PAUT-SMRY-SEG-FLG": "Y",
          "PENDING-AUTH-SUMMARY": {"PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000050.00"},
          "W02-PUT-BUFFER": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,40000000000"
        },
        "data": [{"store": "CCXREF", "key": "4000000000000002", "absent": true}],
        "following_messages": [
          {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"},
          {"queue": "AUTH.REQUEST", "body": "REQUEST-502"}
        ],
        "platform": {"CCXREF READ": {"RESP": "NOTFND"}, "MQPUT1": {"completion": "MQCC-OK"}}
      },
      "when": {"message": {"queue": "AUTH.REQUEST", "body": "991231,123456,4000000000000002,SALE,0120,010000,POS001,000000,0.00,5411,840,01,MERCHANT0000001,SHOP,ROME,RM,000001234,TX0000000000002"}},
      "then": {
        "messages": [
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 201, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,40000000000"},
          {"operation": "WRITEQ TD", "queue": "CSSL", "length": 122, "fields": {
            "ERR-DATE": "220610", "ERR-TIME": "000000", "ERR-APPLICATION": "CP00    ", "ERR-PROGRAM": "COPAUA0C",
            "ERR-LOCATION": "A001", "ERR-LEVEL": "W", "ERR-SUBSYSTEM": "A",
            "ERR-MESSAGE": "CARD NOT FOUND IN XREF                            ", "ERR-EVENT-KEY": "4000000000000002    "
          }},
          {"operation": "MQPUT1", "queue": "AUTH.REPLY", "length": 201, "body_prefix": "4000000000000001,TX0000000000001,123456,00,0000,         50.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,4000000000000002,TX0000000000002,123456,00,0000,          0.00,40000000000"}
        ],
        "data_changes": [],
        "exit": "CICS RETURN",
        "output_contains": [
          "Exactly two additional requests are processed",
          "Exactly two additional CICS SYNCPOINT commands",
          "WS-MSG-PROCESSED reaches 501",
          "No MQGET after processing request 501",
          "AUTH.REQUEST retains body REQUEST-502",
          "No new START or RETURN TRANSID is issued",
          "MQCLOSE request handle"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:40-46",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-344",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:450-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:722-765",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-975"
      ]
    }
  ]
}
```

6000-MAKE-DECISION, app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:707-716 — Reasons `4200`, `4300`, `5100`, `5200`, and `9000` have no reachable source-controlled outcome: the corresponding decline conditions are never set, and reachable declines select `3100` or `4100` first. No whole executable paragraph is uncovered.