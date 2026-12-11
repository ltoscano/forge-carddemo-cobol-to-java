COPAUS2C requires a 272-byte commarea supplied by LINK. There is no screen, key handling, validation, or supported entry without linkage. SQLCA is platform-supplied and absent from `legacy/`; AUTHFRDS is supplied by `dcl/AUTHFRDS.dcl`.

Each scenario starts a fresh invocation: `given.commarea: null` means no prior invocation; `when.link.commarea` supplies the input. Omitted input fields contain spaces for alphanumeric fields and zeros for numeric fields, including the declared decimal scale. Returned commarea fields not listed remain unchanged. UPDATE changes only the columns listed; other rows and columns remain unchanged. Database changes describe this routine’s work before any caller commit or rollback.

CICS date formatting succeeds unless specified otherwise. DB2 responses are stipulated; two-digit authorization years resolve to 2022. Messages are literal 50-character values, including trailing spaces. Error-message expectations use numeric SQLSTATE values; alphabetic SQLSTATE conversion depends on the COBOL platform.

```json
{
  "program": "COPAUS2C",
  "scenarios": [
    {
      "id": "first-link-inserts-reported-fraud",
      "purpose": "First valid entry inserts every mapped value, derives time from the complemented key, ignores PA-AUTH-ORIG-TIME and PA-AUTH-DATE-9C, and uses separate CICS and DB2 dates as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "EIBAID": "ENTER"
        },
        "db2": {
          "CURRENT DATE": "2022-06-11",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": 0,
              "SQLSTATE": "00000"
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "absent": true
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "WS-ACCT-ID": "00012345678",
            "WS-CUST-ID": "001234567",
            "PA-AUTH-DATE-9C": "54321",
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-AUTH-ORIG-TIME": "235959",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-TYPE": "AUTH",
            "PA-CARD-EXPIRY-DATE": "2512",
            "PA-MESSAGE-TYPE": "010000",
            "PA-MESSAGE-SOURCE": "SOURCE",
            "PA-AUTH-ID-CODE": "ABC123",
            "PA-AUTH-RESP-CODE": "00",
            "PA-AUTH-RESP-REASON": "0000",
            "PA-PROCESSING-CODE": "001234",
            "PA-TRANSACTION-AMT": "0000000123.45",
            "PA-APPROVED-AMT": "0000000100.00",
            "PA-MERCHANT-CATAGORY-CODE": "5411",
            "PA-ACQR-COUNTRY-CODE": "840",
            "PA-POS-ENTRY-MODE": "07",
            "PA-MERCHANT-ID": "MERCHANT0000001",
            "PA-MERCHANT-NAME": "CORNER SHOP           ",
            "PA-MERCHANT-CITY": "ROME         ",
            "PA-MERCHANT-STATE": "RM",
            "PA-MERCHANT-ZIP": "001230000",
            "PA-TRANSACTION-ID": "TX0000000000001",
            "PA-MATCH-STATUS": "P",
            "PA-AUTH-FRAUD": "R",
            "PA-FRAUD-RPT-DATE": "01/01/20",
            "WS-FRD-ACTION": "F",
            "WS-FRD-UPDATE-STATUS": "F",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "R",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "ADD SUCCESS                                       "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "INSERT",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000",
              "AUTH_TYPE": "AUTH",
              "CARD_EXPIRY_DATE": "2512",
              "MESSAGE_TYPE": "010000",
              "MESSAGE_SOURCE": "SOURCE",
              "AUTH_ID_CODE": "ABC123",
              "AUTH_RESP_CODE": "00",
              "AUTH_RESP_REASON": "0000",
              "PROCESSING_CODE": "001234",
              "TRANSACTION_AMT": "0000000123.45",
              "APPROVED_AMT": "0000000100.00",
              "MERCHANT_CATAGORY_CODE": "5411",
              "ACQR_COUNTRY_CODE": "840",
              "POS_ENTRY_MODE": "0007",
              "MERCHANT_ID": "MERCHANT0000001",
              "MERCHANT_NAME": "CORNER SHOP           ",
              "MERCHANT_CITY": "ROME         ",
              "MERCHANT_STATE": "RM",
              "MERCHANT_ZIP": "001230000",
              "TRANSACTION_ID": "TX0000000000001",
              "MATCH_STATUS": "P",
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-11",
              "ACCT_ID": "00012345678",
              "CUST_ID": "001234567"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:74-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-139",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141-201",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-219",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
        "app/app-authorization-ims-db2-mq/dcl/AUTHFRDS.dcl:24-86"
      ]
    },
    {
      "id": "remove-action-inserts-when-row-is-absent",
      "purpose": "An R action still inserts an absent row, accepts signed and maximum amounts without validation, and decodes the midnight time boundary as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": 0,
              "SQLSTATE": "00000"
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000002",
              "AUTH_TS": "2022-06-10 00:00:00.000000"
            },
            "absent": true
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "999999999",
            "PA-AUTH-ORIG-DATE": "220610",
            "PA-CARD-NUM": "4000000000000002",
            "PA-TRANSACTION-AMT": "-0000000012.34",
            "PA-APPROVED-AMT": "9999999999.99",
            "PA-AUTH-FRAUD": "F",
            "WS-FRD-ACTION": "R",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "F",
          "WS-FRD-ACTION": "R",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "ADD SUCCESS                                       "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "INSERT",
            "key": {
              "CARD_NUM": "4000000000000002",
              "AUTH_TS": "2022-06-10 00:00:00.000000"
            },
            "fields": {
              "CARD_NUM": "4000000000000002",
              "AUTH_TS": "2022-06-10 00:00:00.000000",
              "AUTH_TYPE": "    ",
              "CARD_EXPIRY_DATE": "    ",
              "MESSAGE_TYPE": "      ",
              "MESSAGE_SOURCE": "      ",
              "AUTH_ID_CODE": "      ",
              "AUTH_RESP_CODE": "  ",
              "AUTH_RESP_REASON": "    ",
              "PROCESSING_CODE": "000000",
              "TRANSACTION_AMT": "-0000000012.34",
              "APPROVED_AMT": "9999999999.99",
              "MERCHANT_CATAGORY_CODE": "    ",
              "ACQR_COUNTRY_CODE": "   ",
              "POS_ENTRY_MODE": "0000",
              "MERCHANT_ID": "               ",
              "MERCHANT_NAME": "                      ",
              "MERCHANT_CITY": "             ",
              "MERCHANT_STATE": "  ",
              "MERCHANT_ZIP": "         ",
              "TRANSACTION_ID": "               ",
              "MATCH_STATUS": " ",
              "AUTH_FRAUD": "R",
              "FRAUD_RPT_DATE": "2022-06-10",
              "ACCT_ID": "00000000000",
              "CUST_ID": "000000000"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:80-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-139",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141-201",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-219",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:21-53",
        "app/app-authorization-ims-db2-mq/dcl/AUTHFRDS.dcl:55-86"
      ]
    },
    {
      "id": "unrecognised-action-and-terminal-key-are-not-validated",
      "purpose": "An unrecognised Q action and a nonnumeric card value are inserted unchanged; PF3 is ignored and the final millisecond of the day is decoded as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "EIBAID": "PF3"
        },
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": 0,
              "SQLSTATE": "00000"
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "NOT-A-CARD-00001",
              "AUTH_TS": "2022-06-10 23:59:59.999000"
            },
            "absent": true
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "764040000",
            "PA-AUTH-ORIG-DATE": "220610",
            "PA-CARD-NUM": "NOT-A-CARD-00001",
            "PA-AUTH-RESP-CODE": "05",
            "PA-POS-ENTRY-MODE": "99",
            "PA-MATCH-STATUS": "D",
            "PA-AUTH-FRAUD": "F",
            "WS-FRD-ACTION": "Q"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "F",
          "WS-FRD-ACTION": "Q",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "ADD SUCCESS                                       "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "INSERT",
            "key": {
              "CARD_NUM": "NOT-A-CARD-00001",
              "AUTH_TS": "2022-06-10 23:59:59.999000"
            },
            "fields": {
              "CARD_NUM": "NOT-A-CARD-00001",
              "AUTH_TS": "2022-06-10 23:59:59.999000",
              "AUTH_TYPE": "    ",
              "CARD_EXPIRY_DATE": "    ",
              "MESSAGE_TYPE": "      ",
              "MESSAGE_SOURCE": "      ",
              "AUTH_ID_CODE": "      ",
              "AUTH_RESP_CODE": "05",
              "AUTH_RESP_REASON": "    ",
              "PROCESSING_CODE": "000000",
              "TRANSACTION_AMT": "0000000000.00",
              "APPROVED_AMT": "0000000000.00",
              "MERCHANT_CATAGORY_CODE": "    ",
              "ACQR_COUNTRY_CODE": "   ",
              "POS_ENTRY_MODE": "0099",
              "MERCHANT_ID": "               ",
              "MERCHANT_NAME": "                      ",
              "MERCHANT_CITY": "             ",
              "MERCHANT_STATE": "  ",
              "MERCHANT_ZIP": "         ",
              "TRANSACTION_ID": "               ",
              "MATCH_STATUS": "D",
              "AUTH_FRAUD": "Q",
              "FRAUD_RPT_DATE": "2022-06-10",
              "ACCT_ID": "00000000000",
              "CUST_ID": "000000000"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:80-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:89-139",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141-219",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:24-52",
        "app/app-authorization-ims-db2-mq/dcl/AUTHFRDS.dcl:55-86"
      ]
    },
    {
      "id": "duplicate-insert-updates-fraud-and-date-only",
      "purpose": "SQLCODE -803 causes UPDATE by card and derived timestamp; replacement payload and account identifiers are ignored during UPDATE as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-11",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": -803,
              "SQLSTATE": "23505"
            },
            {
              "operation": "UPDATE",
              "SQLCODE": 0,
              "SQLSTATE": "00000",
              "rows_affected": 1
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_TYPE": "OLD ",
              "TRANSACTION_AMT": "0000000003.21",
              "APPROVED_AMT": "0000000001.00",
              "MERCHANT_NAME": "CORNER SHOP           ",
              "MATCH_STATUS": "M",
              "AUTH_FRAUD": "R",
              "FRAUD_RPT_DATE": "2020-01-01",
              "ACCT_ID": "00012345678",
              "CUST_ID": "001234567"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "WS-ACCT-ID": "99999999999",
            "WS-CUST-ID": "999999999",
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-TYPE": "NEW ",
            "PA-TRANSACTION-AMT": "9999999999.99",
            "PA-MERCHANT-NAME": "NEW MERCHANT          ",
            "PA-MATCH-STATUS": "D",
            "PA-AUTH-FRAUD": "R",
            "WS-FRD-ACTION": "F",
            "WS-FRD-UPDATE-STATUS": "F",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "R",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "UPDT SUCCESS                                      "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "UPDATE",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-11"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-139",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-204",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-232",
        "app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl:28",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:50-53"
      ]
    },
    {
      "id": "duplicate-remove-updates-exact-composite-key",
      "purpose": "Removing fraud marks the matching row R without deleting it; rows sharing only one key component remain unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": -803,
              "SQLSTATE": "23505"
            },
            {
              "operation": "UPDATE",
              "SQLCODE": 0,
              "SQLSTATE": "00000",
              "rows_affected": 1
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-01"
            },
            "absent": false
          },
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.788000"
            },
            "fields": {
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-02"
            },
            "absent": false
          },
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000002",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-03"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-FRAUD": "F",
            "WS-FRD-ACTION": "R"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "F",
          "WS-FRD-ACTION": "R",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "UPDT SUCCESS                                      "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "UPDATE",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "R",
              "FRAUD_RPT_DATE": "2022-06-10"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:80-82",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:101-114",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:137",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-204",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-232",
        "app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl:28"
      ]
    },
    {
      "id": "invalid-authorization-date-reports-insert-error",
      "purpose": "An invalid authorization date reaches DB2 without local validation; a nonduplicate INSERT error returns failure while retaining the newly assigned commarea report date as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": -180,
              "SQLSTATE": "22007",
              "rows_affected": 0
            }
          ]
        },
        "data": []
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "221332",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-FRAUD": "R",
            "PA-FRAUD-RPT-DATE": "01/01/20",
            "WS-FRD-ACTION": "F",
            "WS-FRD-UPDATE-STATUS": "S",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "R",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "F",
          "WS-FRD-ACT-MSG": " SYSTEM ERROR DB2: CODE:-000180, STATE: +000022007"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:55-56",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:83-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-114",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:170-172",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-219"
      ]
    },
    {
      "id": "positive-insert-response-is-failure",
      "purpose": "A stipulated positive nonzero INSERT response is handled as failure without UPDATE or retry, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": 100,
              "SQLSTATE": "02000",
              "rows_affected": 0
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "absent": true
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-CARD-NUM": "4000000000000001",
            "WS-FRD-ACTION": "F",
            "WS-FRD-UPDATE-STATUS": "S",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "F",
          "WS-FRD-ACT-MSG": " SYSTEM ERROR DB2: CODE:+000100, STATE: +000002000"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:55-56",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-114",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-219"
      ]
    },
    {
      "id": "update-error-preserves-last-two-message-characters",
      "purpose": "After duplicate INSERT, a negative UPDATE response returns failure; the 48-character STRING leaves the caller's final two message characters intact as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": -803,
              "SQLSTATE": "23505"
            },
            {
              "operation": "UPDATE",
              "SQLCODE": -911,
              "SQLSTATE": "40001",
              "rows_affected": 0
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "R",
              "FRAUD_RPT_DATE": "2020-01-01"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-FRAUD": "R",
            "WS-FRD-ACTION": "F",
            "WS-FRD-UPDATE-STATUS": "S",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "R",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "F",
          "WS-FRD-ACT-MSG": " UPDT ERROR DB2: CODE:-000911, STATE: +000040001wx"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:55-56",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:83-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-101",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-204",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-244"
      ]
    },
    {
      "id": "row-disappears-before-fallback-update",
      "purpose": "A row removed externally between duplicate INSERT and UPDATE produces SQLCODE +100; the routine reports failure without inserting again and preserves the message suffix as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": -803,
              "SQLSTATE": "23505"
            },
            {
              "operation": "UPDATE",
              "SQLCODE": 100,
              "SQLSTATE": "02000",
              "rows_affected": 0
            }
          ],
          "external_change_between_statements": {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "DELETE",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            }
          }
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000001",
              "AUTH_TS": "2022-06-09 12:34:56.789000"
            },
            "fields": {
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-01"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "876543210",
            "PA-AUTH-ORIG-DATE": "220609",
            "PA-CARD-NUM": "4000000000000001",
            "PA-AUTH-FRAUD": "F",
            "WS-FRD-ACTION": "R",
            "WS-FRD-UPDATE-STATUS": "S",
            "WS-FRD-ACT-MSG": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "06/10/22",
          "PA-AUTH-FRAUD": "F",
          "WS-FRD-ACTION": "R",
          "WS-FRD-UPDATE-STATUS": "F",
          "WS-FRD-ACT-MSG": " UPDT ERROR DB2: CODE:+000100, STATE: +000002000wx"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:55-56",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:83-86",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-101",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:199-204",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-244"
      ]
    },
    {
      "id": "formattime-error-does-not-stop-insert",
      "purpose": "With a stipulated FORMATTIME error that leaves its destination unchanged, the routine copies eight spaces into the commarea date and continues successfully using DB2 CURRENT DATE, as the source does; the platform response code is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "ASKTIME": {
            "outcome": "normal"
          },
          "FORMATTIME": {
            "outcome": "non-normal",
            "destination_unchanged": true
          }
        },
        "db2": {
          "CURRENT DATE": "2022-06-10",
          "responses": [
            {
              "operation": "INSERT",
              "SQLCODE": 0,
              "SQLSTATE": "00000"
            }
          ]
        },
        "data": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "key": {
              "CARD_NUM": "4000000000000003",
              "AUTH_TS": "2022-06-10 00:00:00.000000"
            },
            "absent": true
          }
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "PA-AUTH-TIME-9C": "999999999",
            "PA-AUTH-ORIG-DATE": "220610",
            "PA-CARD-NUM": "4000000000000003",
            "PA-FRAUD-RPT-DATE": "01/01/20",
            "WS-FRD-ACTION": "F"
          }
        }
      },
      "then": {
        "transfer": {
          "kind": "RETURN"
        },
        "commarea": {
          "PA-FRAUD-RPT-DATE": "        ",
          "WS-FRD-ACTION": "F",
          "WS-FRD-UPDATE-STATUS": "S",
          "WS-FRD-ACT-MSG": "ADD SUCCESS                                       "
        },
        "data_changes": [
          {
            "store": "CARDDEMO.AUTHFRDS",
            "operation": "INSERT",
            "key": {
              "CARD_NUM": "4000000000000003",
              "AUTH_TS": "2022-06-10 00:00:00.000000"
            },
            "fields": {
              "CARD_NUM": "4000000000000003",
              "AUTH_TS": "2022-06-10 00:00:00.000000",
              "AUTH_TYPE": "    ",
              "CARD_EXPIRY_DATE": "    ",
              "MESSAGE_TYPE": "      ",
              "MESSAGE_SOURCE": "      ",
              "AUTH_ID_CODE": "      ",
              "AUTH_RESP_CODE": "  ",
              "AUTH_RESP_REASON": "    ",
              "PROCESSING_CODE": "000000",
              "TRANSACTION_AMT": "0000000000.00",
              "APPROVED_AMT": "0000000000.00",
              "MERCHANT_CATAGORY_CODE": "    ",
              "ACQR_COUNTRY_CODE": "   ",
              "POS_ENTRY_MODE": "0000",
              "MERCHANT_ID": "               ",
              "MERCHANT_NAME": "                      ",
              "MERCHANT_CITY": "             ",
              "MERCHANT_STATE": "  ",
              "MERCHANT_ZIP": "         ",
              "TRANSACTION_ID": "               ",
              "MATCH_STATUS": " ",
              "AUTH_FRAUD": "F",
              "FRAUD_RPT_DATE": "2022-06-10",
              "ACCT_ID": "00000000000",
              "CUST_ID": "000000000"
            }
          }
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:59",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:91-139",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:141-201",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:218-219",
        "app/app-authorization-ims-db2-mq/dcl/AUTHFRDS.dcl:55-86"
      ]
    }
  ]
}
```

Uncovered paragraphs: none; MAIN-PARA and FRAUD-UPDATE are covered.