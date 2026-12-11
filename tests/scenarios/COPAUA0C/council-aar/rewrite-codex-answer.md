```json
{
  "scenarios": [
    {
      "program": "COPAUA0C",
      "id": "existing-summary-wins-and-tc-is-rescheduled",
      "purpose": "TC causes TERM and a successful SCHD retry; the existing summary supplies exactly 100.00 of available credit and the request is approved. Successful GU and REPL update its limits, balance, count and amount. Forced FW on the detail ISRT performs no insert but is STATUS-OK, so the task commits the summary and returns without logging an error.",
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
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:326-339",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-631",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-838",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:913-932"
      ]
    },
    {
      "program": "COPAUS0C",
      "id": "caller-entry-with-five-rows-and-lookahead",
      "purpose": "Display five rows while forced FW on the second GNP leaves the first detail in the I/O area and does not advance position. STATUS-OK accepts it, so rows 1 and 2 repeat the first authorization, rows 3 through 5 show authorizations 2 through 4, and the sixth GNP reads authorization 5 only for lookahead. The last displayed key is 4 and next-page is Y.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 0,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {
              "XREF-ACCT-ID": "00000000001",
              "XREF-CUST-ID": "000000001",
              "XREF-CARD-NUM": "4111111111111111"
            },
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {
              "ACCT-ID": "00000000001",
              "ACCT-ACTIVE-STATUS": "Y",
              "ACCT-CREDIT-LIMIT": "5000.00",
              "ACCT-CASH-CREDIT-LIMIT": "1000.00"
            },
            "absent": false
          },
          {
            "store": "CUSTDAT",
            "key": "000000001",
            "fields": {
              "CUST-ID": "000000001",
              "CUST-FIRST-NAME": "ANN",
              "CUST-MIDDLE-NAME": "B",
              "CUST-LAST-NAME": "ABCDEFGHIJKLMNOPQRS",
              "CUST-ADDR-LINE-1": "123456789012",
              "CUST-ADDR-LINE-2": "ABCDEFGHIJKL",
              "CUST-ADDR-LINE-3": "ABCDEFGHIJKLMNOP",
              "CUST-ADDR-STATE-CD": "RM",
              "CUST-ADDR-ZIP": "0010099999",
              "CUST-PHONE-NUM-1": "123456789012345"
            },
            "absent": false
          },
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": "00000000001",
            "fields": {
              "PA-ACCT-ID": "00000000001",
              "PA-CREDIT-LIMIT": "9999.99",
              "PA-CASH-LIMIT": "999.99",
              "PA-CREDIT-BALANCE": "-12.34",
              "PA-CASH-BALANCE": "0.00",
              "PA-APPROVED-AUTH-CNT": 12,
              "PA-DECLINED-AUTH-CNT": 3,
              "PA-APPROVED-AUTH-AMT": "25.50",
              "PA-DECLINED-AUTH-AMT": "0.00"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000001C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"},
              "PA-TRANSACTION-ID": "TXN000000000001",
              "PA-AUTH-ORIG-DATE": "220610",
              "PA-AUTH-ORIG-TIME": "100001",
              "PA-AUTH-TYPE": "PURC",
              "PA-AUTH-RESP-CODE": "00",
              "PA-MATCH-STATUS": "P",
              "PA-TRANSACTION-AMT": "999.99",
              "PA-APPROVED-AMT": "25.50"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000002C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000002C"},
              "PA-TRANSACTION-ID": "TXN000000000002",
              "PA-AUTH-ORIG-DATE": "991231",
              "PA-AUTH-ORIG-TIME": "235959",
              "PA-AUTH-TYPE": "CASH",
              "PA-AUTH-RESP-CODE": "05",
              "PA-MATCH-STATUS": "D",
              "PA-TRANSACTION-AMT": "999.99",
              "PA-APPROVED-AMT": "0.00"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000003C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000003C"},
              "PA-TRANSACTION-ID": "TXN000000000003",
              "PA-AUTH-ORIG-DATE": "000000",
              "PA-AUTH-ORIG-TIME": "246199",
              "PA-AUTH-TYPE": "TEST",
              "PA-AUTH-RESP-CODE": "00",
              "PA-MATCH-STATUS": "E",
              "PA-APPROVED-AMT": "-1.25"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000004C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000004C"},
              "PA-TRANSACTION-ID": "TXN000000000004",
              "PA-AUTH-ORIG-DATE": "220610",
              "PA-AUTH-ORIG-TIME": "100004",
              "PA-AUTH-TYPE": "ABCD",
              "PA-AUTH-RESP-CODE": "XX",
              "PA-MATCH-STATUS": "M",
              "PA-APPROVED-AMT": "12345678.90"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000005C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000005C"},
              "PA-TRANSACTION-ID": "TXN000000000005",
              "PA-AUTH-ORIG-DATE": "220610",
              "PA-AUTH-ORIG-TIME": "100005",
              "PA-AUTH-TYPE": "    ",
              "PA-AUTH-RESP-CODE": "00",
              "PA-MATCH-STATUS": "X",
              "PA-APPROVED-AMT": "7.00"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000006C"},
            "fields": {
              "PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}
            }
          }
        ],
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"where": {"ACCNTID": "00000000001"}}},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 2, "response": "FW"},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 3, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 4, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 5, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 6, "response": "  "}
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": 0,
            "CDEMO-ACCT-ID": "00000000001",
            "CDEMO-CPVS-NEXT-PAGE-FLG": "N"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {
            "SEL0001": true,
            "SEL0002": true,
            "SEL0003": true,
            "SEL0004": true,
            "SEL0005": true
          },
          "fields": {
            "ACCTID": "00000000001",
            "CNAME": "ANN B ABCDEFGHIJKLMNOPQRS",
            "CUSTID": "000000001",
            "ADDR001": "123456789012,ABCDEFGHIJKL",
            "ADDR002": "ABCDEFGHIJKLMNOP,RM,00100",
            "PHONE1": "1234567890123",
            "CREDLIM": "     5000.00",
            "CASHLIM": "  1000.00",
            "APPRCNT": "012",
            "DECLCNT": "003",
            "CREDBAL": "-      12.34",
            "CASHBAL": "     0.00",
            "APPRAMT": "    25.50 ",
            "DECLAMT": "     0.00 ",
            "TRNID01": "TXN000000000001 ",
            "PDATE01": "06/10/22",
            "PTIME01": "10:00:01",
            "PTYPE01": "PURC",
            "PAPRV01": "A",
            "PSTAT01": "P",
            "PAMT001": "       25.50",
            "TRNID02": "TXN000000000001 ",
            "PDATE02": "06/10/22",
            "PTIME02": "10:00:01",
            "PTYPE02": "PURC",
            "PAPRV02": "A",
            "PSTAT02": "P",
            "PAMT002": "       25.50",
            "TRNID03": "TXN000000000002 ",
            "PDATE03": "12/31/99",
            "PTIME03": "23:59:59",
            "PTYPE03": "CASH",
            "PAPRV03": "D",
            "PSTAT03": "D",
            "PAMT003": "        0.00",
            "TRNID04": "TXN000000000003 ",
            "PDATE04": "00/00/00",
            "PTIME04": "24:61:99",
            "PTYPE04": "TEST",
            "PAPRV04": "A",
            "PSTAT04": "E",
            "PAMT004": "-       1.25",
            "TRNID05": "TXN000000000004 ",
            "PDATE05": "06/10/22",
            "PTIME05": "10:00:04",
            "PTYPE05": "ABCD",
            "PAPRV05": "D",
            "PSTAT05": "M",
            "PAMT005": " 12345678.90",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CUST-ID": "000000001",
          "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000004C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": {"hex": "00001C000000002C"},
          "CDEMO-CPVS-AUTH-KEYS(4)": {"hex": "00001C000000003C"},
          "CDEMO-CPVS-AUTH-KEYS(5)": {"hex": "00001C000000004C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:79-85",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:202-219",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:415-484",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:522-605",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:750-807",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-45",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU00.cpy:55-192"
      ]
    },
    {
      "program": "COPAUS0C",
      "id": "pf8-incoming-no-flag-despite-reposition-success",
      "purpose": "Forced FW on the qualified reposition GNP performs no read and leaves the saved key in the detail I/O area; STATUS-OK accepts it without an error. Incoming next-page N still prevents paging, so the old row and navigation key remain and the bottom-of-page message is sent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "map": "COPAU0A",
          "fields": {"TRNID01": "OLD ROW         "}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "FW"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": false,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "fields": {
            "TRNID01": "OLD ROW         ",
            "ERRMSG": "You are already at the bottom of the page...                                  "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:79-85",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:181-200",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:388-411",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:488-517",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:969-982"
      ]
    },
    {
      "program": "COPAUS0C",
      "id": "schedule-tc-terminates-and-retries",
      "purpose": "TC triggers TERM, whose BA is ignored, then a performed SCHD retry and GU return spaces. Forced FW on the qualified reposition GNP performs no read and leaves the saved key in the I/O area, but STATUS-OK accepts it. Incoming next-page N prevents paging, so the saved navigation key remains and the bottom-of-page message is sent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "clock": "2022-06-10 10:00:00",
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "TC"},
          {"command": "TERM", "resource": "PSBPAUTB", "occurrence": 1, "response": "BA"},
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 2, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "FW", "detail": {"where": {"PAUT9CTS": {"hex": "00001C000000005C"}}}}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": false,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "fields": {
            "ERRMSG": "You are already at the bottom of the page...                                  "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:79-85",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:388-411",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:488-517",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:969-982",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:1001-1018"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "pf8-continues-after-selected-detail-not-found",
      "purpose": "A selected-child GE sets EOF, but PF8 still issues the unqualified next GNP. Its forced FW performs no read and ignores detail.fields; STATUS-OK clears EOF, so the program retains and returns the original selected key and sends an erased map without an error. Other detail fields depend on uninitialized storage and are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "GE"},
          {
            "command": "GNP",
            "resource": "PAUTDTL1",
            "occurrence": 2,
            "response": "FW",
            "detail": {
              "fields": {
                "PA-AUTHORIZATION-KEY": {"hex": "07766C000123455C"},
                "PA-AUTH-ORIG-DATE": "220608",
                "PA-AUTH-ORIG-TIME": "010203",
                "PA-CARD-NUM": "5555555555554444",
                "PA-AUTH-RESP-CODE": "00",
                "PA-AUTH-RESP-REASON": "0000"
              }
            }
          },
          {"command": "SYNCPOINT", "occurrence": 1, "response": "NORMAL"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "cursor": "CARDNUM",
          "fields": {
            "TRNNAME": "CPVD",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COPAUS1C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVD"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"},
          "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:80-84",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:141-146",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:159-163",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:171-192",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:268-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:436-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-506",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    },
    {
      "program": "CBPAUP0C",
      "id": "summary-delete-fails-after-count-becomes-negative",
      "purpose": "The expired approved detail reduces the buffered approved count to -0001 and amount to -000000010.25 and is deleted. After the next GNP ends the child loop, the nonpositive approved count triggers summary DLET. Its forced GP causes EXEC DLI to abend U1041 before the failure DISPLAY or 9999-ABEND; no checkpoint has occurred, so the child deletion is backed out and both database records survive unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000000.00",
              "PA-DECLINED-AUTH-CNT": "+0002",
              "PA-DECLINED-AUTH-AMT": "+000000050.00"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+00000000001",
              "PA-AUTH-DATE-9C": "+77843",
              "PA-AUTH-TIME-9C": "+000000001"
            },
            "fields": {
              "PA-AUTH-RESP-CODE": "00",
              "PA-APPROVED-AMT": "+0000000010.25"
            }
          }
        ],
        "responses": [
          {"command": "DLET", "resource": "PAUTSUM0", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTSUM0",
            "FROM": {
              "PA-ACCT-ID": "+00000000001",
              "PA-APPROVED-AUTH-CNT": "-0001",
              "PA-APPROVED-AUTH-AMT": "-000000010.25",
              "PA-DECLINED-AUTH-CNT": "+0002",
              "PA-DECLINED-AUTH-AMT": "+000000050.00"
            }
          }
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " "
        ],
        "exit": {"kind": "ABEND", "ABCODE": "U1041"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-194",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-293",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:331-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:35"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "unhandled-key-overwrites-read-error",
      "purpose": "The selected-detail GNP forced to GP causes EXEC DLI to roll back the task, release the PSB and abend DHGP before returning DIBSTAT. No map is sent, and neither the detail-error branch nor the invalid-key message, syncpoint or RETURN is reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF2", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": null,
        "messages": [],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-197",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:210-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-469"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "selected-detail-error-sends-twice",
      "purpose": "The qualified selected-detail GNP forced to GP causes task rollback, PSB release and abend DHGP before the program tests DIBSTAT. Neither error-map send nor the later syncpoint, population, send or RETURN is reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": null,
        "messages": [],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-183",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:210-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-469"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "next-detail-error-sends-twice",
      "purpose": "After the selected-detail read succeeds, GP on the unqualified next GNP causes task rollback, PSB release and abend DHGP before DIBSTAT is tested. No map is sent, and no explicit syncpoint or RETURN is reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "  ", "detail": {"fields": {"PA-AUTHORIZATION-KEY": {"hex": "07766C000123456C"}}}},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 2, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": null,
        "messages": [],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-192",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:268-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-498"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "pf5-replacement-failure-rolls-back",
      "purpose": "PF5 reads the selected detail, toggles fraud and completes LINK successfully; the returned fraud record is moved to the detail area and its report date is displayed. GP on REPL then causes task rollback, PSB release and abend DHGP before the program can issue its rollback, select the returned key, send a map or RETURN.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {
            "command": "GNP",
            "resource": "PAUTDTL1",
            "occurrence": 1,
            "response": "  ",
            "detail": {
              "fields": {
                "PA-AUTHORIZATION-KEY": {"hex": "07766C000123456C"},
                "PA-AUTH-FRAUD": " ",
                "PA-FRAUD-RPT-DATE": "20220101"
              }
            }
          },
          {
            "command": "LINK",
            "resource": "COPAUS2C",
            "occurrence": 1,
            "response": "NORMAL",
            "detail": {
              "commarea": {
                "WS-FRD-UPDATE-STATUS": "S",
                "WS-FRAUD-AUTH-RECORD": {
                  "PA-AUTHORIZATION-KEY": {"hex": "07766C000123455C"},
                  "PA-AUTH-FRAUD": "F",
                  "PA-FRAUD-RPT-DATE": "20220610"
                }
              }
            }
          },
          {"command": "REPL", "resource": "PAUTDTL1", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF5", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": null,
        "messages": [],
        "data_changes": [],
        "output_contains": ["RPT DT: 20220610"],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-189",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:520-550",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "pf5-read-errors-do-not-prevent-link",
      "purpose": "BA on the summary GU reaches the program and sends one summary-error map. EOF remains N, so the selected-detail GNP is still issued; its GP causes task rollback, PSB release and abend DHGP before any detail-error send, fraud toggle, LINK, explicit rollback or RETURN. The earlier BA map remains visible.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "BA"},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF5", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "cursor": "CARDNUM",
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
              }
            }
          ],
          "fields": {
            "TRNNAME": "CPVD",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COPAUS1C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
          }
        },
        "messages": [],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:37-43",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-189",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-469"
      ]
    },
    {
      "program": "COPAUS1C",
      "id": "pf8-shorter-error-retains-previous-suffix",
      "purpose": "GP on the selected-detail GNP causes task rollback, PSB release and abend DHGP before DIBSTAT is tested. No map is sent; the second GNP, its BA response, the shorter STRING, explicit syncpoint and RETURN are never reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {"hex": "07766C000123456C"}
        },
        "responses": [
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "GNP", "resource": "PAUTDTL1", "occurrence": 1, "response": "GP"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "COPAU1A", "fields": {}},
      "then": {
        "screen": null,
        "messages": [],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHGP"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-192",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:268-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-469",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-516"
      ]
    },
    {
      "program": "COPAUA0C",
      "id": "summary-replace-fails-after-reply",
      "purpose": "The approved reply is put with MQPMO-NO-SYNCPOINT before the summary REPL. Forced DA on REPL causes task rollback, PSB release and abend DHDA before DIBSTAT is tested. The reply survives; no database change, CSSL error log, detail write, MQCLOSE or RETURN follows.",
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
            "parent": null,
            "fields": {
              "PA-ACCT-ID": "+00000000001",
              "PA-CREDIT-LIMIT": "+000001000.00",
              "PA-CREDIT-BALANCE": "+000000100.00",
              "PA-APPROVED-AUTH-CNT": "+0001",
              "PA-APPROVED-AUTH-AMT": "+000000100.00"
            }
          }
        ],
        "responses": [
          {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "REQUEST.Q"}},
          {"command": "CALL", "resource": "MQOPEN", "occurrence": 1, "response": 0},
          {"command": "CALL", "resource": "MQGET", "occurrence": 1, "response": 0, "detail": {"MQMD-REPLYTOQ": "REPLY.Q"}},
          {"command": "SCHD", "resource": "PSBPAUTB", "occurrence": 1, "response": "  "},
          {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  "},
          {"command": "CALL", "resource": "MQPUT1", "occurrence": 1, "response": 0},
          {"command": "REPL", "resource": "PAUTSUM0", "occurrence": 1, "response": "DA"}
        ]
      },
      "when": {
        "message": {
          "queue": "REQUEST.Q",
          "body": "220610,100000,4000000000000001,AUTH,1228,010000,WEB,000000,100.00,5411,840,01,M1,SHOP,ROME,RM,00100,TX0000000000001"
        }
      },
      "then": {
        "screen": null,
        "messages": [
          {
            "queue": "REPLY.Q",
            "length": 64,
            "body_prefix": "4000000000000001,TX0000000000001,100000,00,0000,        100.00,",
            "body": null
          }
        ],
        "data_changes": [],
        "exit": {"kind": "ABEND", "ABCODE": "DHDA"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:459-465",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:619-631",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:665-695",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:710-766",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:801-828",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:835-846",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:940-961",
        "app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:1001-1022"
      ]
    }
  ],
  "notes": [
    "COPAUA0C existing-summary-wins-and-tc-is-rescheduled: SCHD occurrence 2, GU and REPL become spaces; ISRT PAUTDTL1 keeps FW, so only the summary update survives and no detail is inserted or error logged. body:null makes compareMessages check exactly one reply; removing FW from STATUS-OK would add a CSSL message and fail that check. The absence of an insert is stated but cannot itself be asserted by data_changes.",
    "COPAUS0C caller-entry-with-five-rows-and-lookahead: GNP PAUTDTL1 occurrence 2 keeps FW; its unchanged I/O area and position are visible as duplicate first rows and keys, last displayed key 4, and lookahead at authorization 5. Rejecting FW would stop population and fail these expectations.",
    "COPAUS0C pf8-incoming-no-flag-despite-reposition-success: qualified GNP occurrence 1 keeps FW and retrieves nothing; incoming N leaves the old row and navigation unchanged. Coverage limit: these final values do not distinguish non-performance or FW rejection, because the error branch's intermediate map is overwritten and compareScreen ignores sends; no permitted rewrite of this fixed fixture can satisfy the requested mutation check.",
    "COPAUS0C schedule-tc-terminates-and-retries: SCHD occurrence 2 and GU become spaces; qualified GNP occurrence 1 keeps FW and retrieves nothing, while TERM BA remains ignored. Coverage limit: incoming N produces the same final bottom message and navigation after FW rejection, and compareScreen ignores intermediate sends, so the requested mutation check requires an input or harness change outside this rewrite.",
    "COPAUS1C pf8-continues-after-selected-detail-not-found: unqualified GNP occurrence 2 keeps FW; detail.fields is ignored, EOF is cleared through STATUS-OK, and the original selected key 07766C000123456C remains instead of the supplied 07766C000123455C. Uninitialized detail values and their dependent color are omitted; rejecting FW would produce an error message and fail the blank ERRMSG expectation.",
    "CBPAUP0C summary-delete-fails-after-count-becomes-negative: summary DLET GP ends the step with U1041 before the program's failure displays; retain the operation-only messages and five initialization log expectations, remove the backed-out child deletion, and leave responses unchanged.",
    "COPAUS1C unhandled-key-overwrites-read-error: selected-detail GP causes DHGP before either map send or invalid-key processing; expect no screen or returned commarea, and remove only the unreachable SYNCPOINT response.",
    "COPAUS1C selected-detail-error-sends-twice: selected-detail GP causes DHGP before either error-map send; expect no screen or returned commarea, and remove only the unreachable SYNCPOINT response.",
    "COPAUS1C next-detail-error-sends-twice: next-detail GP causes DHGP after the selected read but before any map send; preserve the first GNP response and its fields, and remove only the unreachable SYNCPOINT response.",
    "COPAUS1C pf5-replacement-failure-rolls-back: retain the completed LINK response and the pre-REPL report-date display; REPL GP causes DHGP with no map or returned transfer/commarea, and only the explicit rollback SYNCPOINT response is removed. Online output_contains remains documentary because the harness does not compare it.",
    "COPAUS1C pf5-read-errors-do-not-prevent-link: summary BA sends the one surviving summary-error map; selected-detail GP then causes DHGP before LINK, so remove exactly the LINK and rollback SYNCPOINT responses and omit transfer/commarea.",
    "COPAUS1C pf8-shorter-error-retains-previous-suffix: the first GNP GP causes DHGP with no map; remove exactly the unreachable second GNP BA and SYNCPOINT responses, with no suffix construction or returned commarea.",
    "COPAUA0C summary-replace-fails-after-reply: REPL DA causes DHDA before I003 logging or cleanup; the earlier NO-SYNCPOINT reply survives, no database change survives, and only the unreachable MQCLOSE response is removed. body:null makes compareMessages assert exactly one reply without assuming the unwritten body byte."
  ]
}
```