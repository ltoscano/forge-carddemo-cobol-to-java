```json
{
  "scenarios": [
    {
      "program": "COPAUA0C",
      "id": "existing-summary-wins-and-tc-is-rescheduled",
      "purpose": "TC causes TERM and a successful SCHD retry; the existing summary supplies exactly 100.00 of available credit and the request is approved. Successful GU and REPL update its limits, balance, count and amount. Forced FW on the detail ISRT performs no insert but is STATUS-OK, so the task commits the summary and returns without logging an error. The reply is the only message put and carries CORRELATION0000000000000, the first 24 characters of the supplied correlation id, saved in WS-SAVE-CORRELID PIC X(24) and moved to the reply descriptor.",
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
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 2, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
          {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "FW"},
          {"command": "CALL", "resource": "MQGET", "occurrence": 2, "response": 2, "detail": {"WS-REASON": 2033}},
          {"command": "CALL", "resource": "MQCLOSE", "occurrence": 1, "response": 0}
        ]
      },
      "when": {
        "message": {
          "queue": "REQUEST.Q",
          "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
        }
      },
      "then": {
        "transfer": {"kind": "RETURN"},
        "messages": [
          {
            "queue": "REPLY.Q",
            "length": 64,
            "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,",
            "body": null,
            "MQMD-CORRELID": "CORRELATION0000000000000"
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
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:45",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:85-93",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:293-309",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-339",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:410-414",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-631",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:741-766",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-838",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:913-932"
      ]
    }
  ],
  "notes": [
    "Changed only purpose, then and evidence. The expected reply MQMD-CORRELID is now CORRELATION0000000000000 (24 characters): WS-SAVE-CORRELID is PIC X(24) at COPAUA0C.cbl:45, receives the request correlation id at :411-412, and supplies the reply descriptor at :745. The 25-character input remains unchanged in given. Retained body:null so ScenarioHarness.compareMessages checks exactly one message put and its descriptor under M64; removing that key would hide the mismatch and weaken the no-error assertion. Preserved AAR3: spaces on SCHD occurrence 2, GU and REPL; FW on ISRT PAUTDTL1 performs no detail insert but is accepted as STATUS-OK; the summary update commits and no error is logged. The absence of a detail insert remains documentary because data_changes cannot assert absence."
  ]
}
```