`detail-insert-fails-after-summary` retains a one-line `platform` assumption about commit on normal RETURN; the other keys cannot express that transaction behavior.

```json
{
  "program": "COPAUA0C",
  "given": {
    "first-entry-empty-request-queue": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "retrieve-failure-does-not-stop-queue-open": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "INVREQ"},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2085}},
        {"command": "WRITEQ", "resource": "CSSL", "occurrence": 1, "response": "NORMAL"}
      ]
    },
    "request-queue-open-failure": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2058}}
      ]
    },
    "request-get-failure-is-labelled-cics": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2080}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "close-failure-is-warning": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2019}}
      ]
    },
    "approve-account-boundary-and-insert-new-summary": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00.000",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}, "absent": false},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001", "ACCT-ACTIVE-STATUS": "N", "ACCT-EXPIRAION-DATE": "2000-01-01", "ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000900.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}, "absent": false},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}, "absent": false},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q", "MQMD-CORRELID": "CORRELATION00000000000001"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "existing-summary-wins-and-tc-is-rescheduled": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00.123",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000000020.00", "ACCT-CURR-BAL": "+0000000020.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000005.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {
          "store": "IMS",
          "segment": "PAUTSUM0",
          "key": "00000000001",
          "parent": null,
          "fields": {
            "PA-ACCT-ID": "+00000000001",
            "PA-CUST-ID": "000000099",
            "PA-AUTH-STATUS": "S",
            "PA-ACCOUNT-STATUS": ["AA", "BB", "CC", "DD", "EE"],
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
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q", "MQMD-CORRELID": "CORRELATION00000000000001"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "TC"},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 2, "response": "FW"},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "FW"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "FW"},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "FW"},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "summary-insufficient-adds-previous-detail-amount": {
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
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000005000.00", "ACCT-CURR-BAL": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {
          "store": "IMS",
          "segment": "PAUTSUM0",
          "key": "00000000001",
          "parent": null,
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
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q", "MQMD-CORRELID": "CORRELATION00000000000002"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "account-insufficient-inserts-declined-summary": {
      "clock": "2022-06-10 10:00:00.000",
      "state": {
        "WS-REQUEST-MQ-FLG": "O",
        "WS-MSG-PROCESSED": 1,
        "WS-RESP-LENGTH": 64,
        "PA-TRANSACTION-AMT": "+0000000025.00",
        "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
      },
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000950.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-card-declines-and-skips-other-data": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "state": {
        "WS-PAUT-SMRY-SEG-FLG": " "
      },
      "data": [
        {"store": "CCXREF", "key": "4999999999999999", "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-card-can-use-stale-summary-and-approve": {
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
        {"store": "CCXREF", "key": "4999999999999999", "absent": true}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-customer-still-approves": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00.000",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "absent": true},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-customer-overrides-insufficient-reason": {
      "clock": "2022-06-10 10:00:00.000",
      "state": {
        "WS-REQUEST-MQ-FLG": "O",
        "WS-MSG-PROCESSED": 1,
        "WS-RESP-LENGTH": 64,
        "PA-TRANSACTION-AMT": "+0000000025.00",
        "W02-PUT-BUFFER(1:63)": "4000000000000001,TX0000000000000,090000,00,0000,         25.00,"
      },
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000950.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "absent": true},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "fields": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000950.00", "PA-DECLINED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-AMT": "+000000000.00"}}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-account-without-summary-still-inserts": {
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
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "absent": true},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": "NOTFND", "detail": {"ACCT-CREDIT-LIMIT": "+0000001500.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"}},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "missing-account-with-summary-can-approve": {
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
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "absent": true},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "fields": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000100.00", "PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000025.00"}}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": "NOTFND", "detail": {"ACCT-CREDIT-LIMIT": "+0000001500.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000300.00"}},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "negative-amount-is-approved": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00.000",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000900.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "short-request-keeps-previous-trailing-fields": {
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
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "fields": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000025.00", "PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000025.00"}}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "schedule-failure": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "BA"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "tc-reschedule-failure": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "TC"},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 2, "response": "TC"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "xref-read-error": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "CCXREF", "occurrence": 1, "response": 12, "detail": {"WS-REAS-CD": 34}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "account-read-error": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": 12, "detail": {"WS-REAS-CD": 34}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "customer-read-error": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00"}}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "CUSTDAT", "occurrence": 1, "response": 12, "detail": {"WS-REAS-CD": 34}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "summary-get-error": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "BA"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "reply-put-error-before-any-database-write": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000900.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2085}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "summary-insert-fails-after-reply": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000900.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "II"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "summary-replace-fails-after-reply": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000000.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "fields": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000001000.00", "PA-CREDIT-BALANCE": "+000000100.00", "PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000100.00"}}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "DA"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "detail-insert-fails-after-summary": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00.000",
      "data": [
        {"store": "CCXREF", "key": "4000000000000001", "fields": {"XREF-CARD-NUM": "4000000000000001", "XREF-CUST-ID": "000000001", "XREF-ACCT-ID": "00000000001"}},
        {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001000.00", "ACCT-CURR-BAL": "+0000000900.00", "ACCT-CASH-CREDIT-LIMIT": "+0000000200.00"}},
        {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
        {"store": "IMS", "segment": "PAUTSUM0", "key": "00000000001", "parent": null, "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
        {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II"},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ],
      "platform": "Normal CICS RETURN commits successful IMS changes."
    },
    "error-log-write-failure-is-ignored": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "state": {
        "WS-PAUT-SMRY-SEG-FLG": " "
      },
      "data": [
        {"store": "CCXREF", "key": "4999999999999999", "absent": true}
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "WRITEQ", "resource": "CSSL", "occurrence": 1, "response": "QIDERR"},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    },
    "critical-error-followed-by-close-warning": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
        {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "READ", "resource": "CCXREF", "occurrence": 1, "response": 12, "detail": {"WS-REAS-CD": 34}},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 2, "detail": {"WS-REASON": 2019}}
      ]
    },
    "processing-limit-stops-after-request-501": {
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
        {"store": "CCXREF", "key": "4999999999999999", "absent": true},
        {"store": "REQUEST.Q", "key": 2, "fields": {"body": "220610,100001,4999999999999999,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000502"}}
      ],
      "responses": [
        {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
        {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
        {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
        {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
      ]
    }
  }
}
```