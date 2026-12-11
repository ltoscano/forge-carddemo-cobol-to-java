Derived from source only. `DFHAID` and `DFHBMSCA` are referenced but absent from `legacy/`; scenarios therefore use semantic key and color names.

Present commareas are full-sized. Unspecified input fields use COBOL `INITIALIZE` defaults; unspecified record fields are spaces or numeric zero, including space-filled `FILLER`. Unmentioned commarea fields remain unchanged. Every entry with a commarea clears `CDEMO-CPVD-FRAUD-DATA` to 100 spaces. No persistent changes occur unless listed.

`responses` specifies ordered platform replies; other commands complete normally, with DL/I status `"  "`. Hex objects represent literal bytes. Failed reads leave their target buffers unchanged; scenarios that need residual numeric fields assume valid residual numeric storage and omit its platform-dependent values.

Every screen send uses map `COPAU1A`, mapset `COPAU01`, cursor `CARDNUM`, and these header values: `TRNNAME="CPVD"`, `PGMNAME="COPAUS1C"`, `TITLE01="      AWS Mainframe Modernization       "`, `TITLE02="              CardDemo                  "`, `CURDATE="06/10/22"`, `CURTIME="10:00:00"`. These are common assertions for every screen below. Screen `sends` and transfer arrays are chronological.

```json
{
  "program": "COPAUS1C",
  "scenarios": [
    {
      "id": "entry-without-commarea",
      "purpose": "Redirect a direct first entry to the summary program with an initialized commarea.",
      "label": "not verified by execution",
      "given": {
        "commarea": null
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COPAUS0C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CPVD",
          "CDEMO-FROM-PROGRAM": "COPAUS1C",
          "CDEMO-TO-TRANID": "    ",
          "CDEMO-TO-PROGRAM": "COPAUS0C",
          "CDEMO-USER-ID": "        ",
          "CDEMO-USER-TYPE": " ",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "000000000",
          "CDEMO-CUST-FNAME": "                         ",
          "CDEMO-CUST-MNAME": "                         ",
          "CDEMO-CUST-LNAME": "                         ",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-ACCT-STATUS": " ",
          "CDEMO-CARD-NUM": "0000000000000000",
          "CDEMO-LAST-MAP": "       ",
          "CDEMO-LAST-MAPSET": "       ",
          "CDEMO-CPVD-PAU-SEL-FLG": " ",
          "CDEMO-CPVD-PAU-SELECTED": "        ",
          "CDEMO-CPVD-PAUKEY-PREV-PG": [
            "        ", "        ", "        ", "        ", "        ",
            "        ", "        ", "        ", "        ", "        ",
            "        ", "        ", "        ", "        ", "        ",
            "        ", "        ", "        ", "        ", "        "
          ],
          "CDEMO-CPVD-PAUKEY-LAST": "        ",
          "CDEMO-CPVD-PAGE-NUM": 0,
          "CDEMO-CPVD-NEXT-PAGE-FLG": " ",
          "CDEMO-CPVD-AUTH-KEYS": [
            "        ", "        ", "        ", "        ", "        "
          ],
          "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:109-120",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:165-169",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:360-370",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "initial-detail-entry-ignores-aid",
      "purpose": "On initial detail entry, ignore PF3, read the selected authorization, format every detail field, commit the read unit of work, and establish reentry context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          },
          "CDEMO-CPVD-FRAUD-DATA": "previous fraud information"
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {
              "PA-ACCT-ID": "+00000000001"
            },
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-TYPE": "0100",
              "PA-CARD-EXPIRY-DATE": "2512",
              "PA-MESSAGE-TYPE": "010000",
              "PA-MESSAGE-SOURCE": "VISA  ",
              "PA-AUTH-ID-CODE": "ABC123",
              "PA-AUTH-RESP-CODE": "00",
              "PA-AUTH-RESP-REASON": "0000",
              "PA-PROCESSING-CODE": "001234",
              "PA-TRANSACTION-AMT": "+0000000999.99",
              "PA-APPROVED-AMT": "+0000000123.45",
              "PA-MERCHANT-CATAGORY-CODE": "5411",
              "PA-ACQR-COUNTRY-CODE": "840",
              "PA-POS-ENTRY-MODE": "05",
              "PA-MERCHANT-ID": "MERCHANT0000001",
              "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
              "PA-MERCHANT-CITY": "ABCDEFGHIJKLM",
              "PA-MERCHANT-STATE": "CA",
              "PA-MERCHANT-ZIP": "123456789",
              "PA-TRANSACTION-ID": "TXN000000000001",
              "PA-MATCH-STATUS": "P",
              "PA-AUTH-FRAUD": " ",
              "PA-FRAUD-RPT-DATE": "19990101"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF3",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "A",
            "AUTHRSN": "0000-APPROVED       ",
            "AUTHCD": "001234",
            "AUTHAMT": "      123.45",
            "POSEMD": "05  ",
            "AUTHSRC": "VISA      ",
            "MCCCD": "5411",
            "CRDEXP": "25/12",
            "AUTHTYP": "0100          ",
            "TRNID": "TXN000000000001",
            "AUTHMTC": "P",
            "AUTHFRD": "-         ",
            "MERNAME": "ABCDEFGHIJKLMNOPQRSTUV   ",
            "MERID": "MERCHANT0000001",
            "MERCITY": "ABCDEFGHIJKLM            ",
            "MERST": "CA",
            "MERZIP": "123456789 ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:171-177",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:291-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:431-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:557-559",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU01.cpy:224-344",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "enter-declined-negative-amount-confirmed-fraud",
      "purpose": "ENTER reloads from the commarea selection; display a negative approved amount, red decline response, and confirmed fraud date independently of screen input.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {
              "PA-ACCT-ID": "+00000000001"
            },
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "3100",
              "PA-APPROVED-AMT": "-0000000123.45",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220601"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {
          "CARDNUM": "9999999999999999"
        }
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "3100-INVALID CARD   ",
            "AUTHCD": "000000",
            "AUTHAMT": "-     123.45",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "F-20220601",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-183",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:208-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:295-356",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:398-405",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-53"
      ]
    },
    {
      "id": "unknown-reason-and-removed-fraud",
      "purpose": "Use the literal fallback reason, zero amount formatting, and removed fraud display; response code and reason remain independent as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {},
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "00",
              "PA-AUTH-RESP-REASON": "7777",
              "PA-AUTH-FRAUD": "R",
              "PA-FRAUD-RPT-DATE": "20220531"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "A",
            "AUTHRSN": "9999-ERROR          ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "R-20220531",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:308-328",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:344-350",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU01.cpy:248-260",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:50-53"
      ]
    },
    {
      "id": "nonnumeric-account-silently-rejected",
      "purpose": "Reject a nonnumeric account without a validation message or database call, leaving erased detail fields blank as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "ABCDEFGHIJK",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:208-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:377-387"
      ]
    },
    {
      "id": "space-selection-silently-rejected",
      "purpose": "Reject an all-space selection without a message or database call as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": "        "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          }
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CPVD-PAU-SELECTED": "        "
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:173-177",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:208-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357"
      ]
    },
    {
      "id": "low-value-selection-silently-rejected",
      "purpose": "Reject eight LOW-VALUES bytes without a message or database call as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "0000000000000000"
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:210-225",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357"
      ]
    },
    {
      "id": "zero-account-is-numeric",
      "purpose": "Accept account zero and attempt its database lookup; there is no positive-account validation as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000000"
            },
            "fields": {},
            "absent": true
          }
        ],
        "responses": [
          {
            "command": "SCHD",
            "PSB": "PSBPAUTB",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "ACCNTID": "00000000000",
            "DIBSTAT": "GE"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:211-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:436-464"
      ]
    },
    {
      "id": "pf3-returns-to-summary",
      "purpose": "Return to COPAUS0C, reset entry context, identify the originating program and transaction, and preserve navigation and customer information.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-TO-TRANID": "TEST",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          },
          "CDEMO-CPVD-PAGE-NUM": 3,
          "CDEMO-CPVD-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVD-FRAUD-DATA": "old fraud result"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COPAUS0C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CPVD",
          "CDEMO-FROM-PROGRAM": "COPAUS1C",
          "CDEMO-TO-TRANID": "TEST",
          "CDEMO-TO-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          },
          "CDEMO-CPVD-PAGE-NUM": 3,
          "CDEMO-CPVD-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:171-186",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:360-370"
      ]
    },
    {
      "id": "unhandled-pf1-reloads-and-reports-invalid-key",
      "purpose": "Treat PF1 as OTHER: reload the selected record before showing the exact invalid-key message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {},
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "00",
              "PA-AUTH-RESP-REASON": "0000"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "A",
            "AUTHRSN": "0000-APPROVED       ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "colors": {
            "AUTHRSP": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:193-197",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:208-227",
        "app/cpy/CSMSG01Y.cpy:20-21"
      ]
    },
    {
      "id": "unhandled-key-overwrites-read-error",
      "purpose": "Send the database error first, then replace it with the invalid-key message as the source does; the error flag still prevents detail population.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GP"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF2",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Details: Code:GP                             "
              }
            },
            {
              "fields": {
                "ERRMSG": "Invalid key pressed. Please see below...                                      "
              }
            }
          ],
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:193-197",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:210-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:478-487",
        "app/cpy/CSMSG01Y.cpy:20-21"
      ]
    },
    {
      "id": "pf8-displays-next-child",
      "purpose": "Position on the selected child, read the next child under that parent, update the selection, and display the insufficient-funds description.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "ACCNTID": "00000000001",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "PAUT9CTS": {
              "hex": "07766C000123456C"
            },
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123455C"
              },
              "PA-AUTH-ORIG-DATE": "220608",
              "PA-AUTH-ORIG-TIME": "010203",
              "PA-CARD-NUM": "5555555555554444",
              "PA-AUTH-RESP-CODE": "51",
              "PA-AUTH-RESP-REASON": "4100",
              "PA-AUTH-FRAUD": "X"
            }
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "5555555555554444",
            "AUTHDT": "06/08/22  ",
            "AUTHTM": "01:02:03  ",
            "AUTHRSP": "D",
            "AUTHRSN": "4100-INSUFFICNT FUND",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123455C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:268-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:60",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:319-350",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-506"
      ]
    },
    {
      "id": "pf8-next-ge",
      "purpose": "For next-child GE, retain the selection and send without ERASE; detail output comes from the RECEIVE buffer and is omitted as platform-dependent, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "GE"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": false,
          "fields": {
            "ERRMSG": "Already at the last Authorization...                                          "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:273-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:388-394",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:504-506"
      ]
    },
    {
      "id": "pf8-next-gb",
      "purpose": "For next-child GB, produce the same last-authorization outcome; omit detail output supplied by the platform RECEIVE buffer.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "GB"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": false,
          "fields": {
            "ERRMSG": "Already at the last Authorization...                                          "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:276-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:504-506",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:388-394"
      ]
    },
    {
      "id": "schedule-tc-terminates-and-reschedules-once",
      "purpose": "Recover from TC by TERM and one SCHD retry, then display the card-not-active reason.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "PSB": "PSBPAUTB",
            "DIBSTAT": "TC"
          },
          {
            "command": "TERM",
            "DIBSTAT": "  "
          },
          {
            "command": "SCHD",
            "PSB": "PSBPAUTB",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "4200"
            }
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "4200-CARD NOT ACTIVE",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:61",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:218-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:574-602"
      ]
    },
    {
      "id": "schedule-te-sends-error-but-continues-reading",
      "purpose": "A scheduling failure sends an error but does not stop GU/GNP; later successful reads do not clear the error flag, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "TE"
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  "
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while scheduling PSB: Code:TE                                   "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while scheduling PSB: Code:TE                                   "
              }
            }
          ],
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": " System error while scheduling PSB: Code:TE                                   "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:218-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:431-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:590-602"
      ]
    },
    {
      "id": "schedule-retry-tc-is-not-retried-again",
      "purpose": "A second TC is an error rather than another retry; reads continue and details remain unpopulated as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "TC"
          },
          {
            "command": "TERM",
            "DIBSTAT": "  "
          },
          {
            "command": "SCHD",
            "DIBSTAT": "TC"
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  "
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while scheduling PSB: Code:TC                                   "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while scheduling PSB: Code:TC                                   "
              }
            }
          ],
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": " System error while scheduling PSB: Code:TC                                   "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:433-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:580-602"
      ]
    },
    {
      "id": "summary-ge-has-no-not-found-message",
      "purpose": "GU GE suppresses the qualified child read but still attempts detail population without a not-found message; residual detail values are platform-dependent and omitted, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {},
            "absent": true
          }
        ],
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "GE"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:216-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:445-465"
      ]
    },
    {
      "id": "summary-gb-has-no-not-found-message",
      "purpose": "GU GB follows the same EOF branch without setting the error flag; omit platform-dependent residual detail values as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "GB"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:218-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:449-465"
      ]
    },
    {
      "id": "summary-error-still-reads-child",
      "purpose": "GU BA sends the summary error, then still executes the qualified child read because EOF remains false; successful child retrieval does not clear the error flag, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "BA"
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  "
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
              }
            }
          ],
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:41-43",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:218-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:452-489"
      ]
    },
    {
      "id": "selected-detail-ge-has-no-not-found-message",
      "purpose": "Qualified GNP GE sets EOF but does not set the error flag or a message; omit the platform-dependent residual details that population subsequently uses, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GE"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:216-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:465-488"
      ]
    },
    {
      "id": "selected-detail-gb-has-no-not-found-message",
      "purpose": "Qualified GNP GB sets EOF without a message or error flag; residual detail values are omitted because the platform supplies them, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GB"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:216-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:475-488"
      ]
    },
    {
      "id": "selected-detail-error-sends-twice",
      "purpose": "A qualified-child read error sends immediately and again after normal control resumes; no details are populated.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GP"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Details: Code:GP                             "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Details: Code:GP                             "
              }
            }
          ],
          "fields": {
            "CARDNUM": "                ",
            "AUTHDT": "          ",
            "AUTHTM": "          ",
            "AUTHRSP": " ",
            "AUTHRSN": "                    ",
            "AUTHCD": "      ",
            "AUTHAMT": "            ",
            "POSEMD": "    ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "     ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "          ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": " System error while reading Auth Details: Code:GP                             "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:181-183",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:218-227",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:478-487"
      ]
    },
    {
      "id": "next-detail-error-sends-twice",
      "purpose": "An unqualified next-child error sends immediately and again, using ERASE; detail fields are omitted because they remain platform RECEIVE-buffer data, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              }
            }
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "GP"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading next Auth: Code:GP                                "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading next Auth: Code:GP                                "
              }
            }
          ],
          "fields": {
            "ERRMSG": " System error while reading next Auth: Code:GP                                "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:190-192",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:273-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:507-516"
      ]
    },
    {
      "id": "pf5-report-fraud-commits-returned-record",
      "purpose": "Send action F and a toggled 200-byte record to COPAUS2C; on success replace the whole child with the returned record, including returned amount, merchant name, date, and filler.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {
              "PA-CUST-ID": "999999999"
            },
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "4300",
              "PA-FRAUD-RPT-DATE": "20220101"
            },
            "absent": false
          }
        ],
        "responses": [
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "S",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "4300",
                "PA-APPROVED-AMT": "+0000000042.75",
                "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220610",
                "FILLER": "ABCDEFGHIJKLMNOPQ"
              }
            }
          },
          {
            "command": "REPL PAUTDTL1",
            "DIBSTAT": "  "
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "F",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "4300",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220101",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "4300-ACCOUNT CLOSED ",
            "AUTHCD": "000000",
            "AUTHAMT": "       42.75",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "F-20220610",
            "MERNAME": "ABCDEFGHIJKLMNOPQRSTUV   ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "AUTH MARKED FRAUD...                                                          "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data_changes": [
          {
            "store": "PAUTDTL1",
            "operation": "UPDATE",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-TYPE": "    ",
              "PA-CARD-EXPIRY-DATE": "    ",
              "PA-MESSAGE-TYPE": "      ",
              "PA-MESSAGE-SOURCE": "      ",
              "PA-AUTH-ID-CODE": "      ",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "4300",
              "PA-PROCESSING-CODE": "000000",
              "PA-TRANSACTION-AMT": "+0000000000.00",
              "PA-APPROVED-AMT": "+0000000042.75",
              "PA-MERCHANT-CATAGORY-CODE": "    ",
              "PA-ACQR-COUNTRY-CODE": "   ",
              "PA-POS-ENTRY-MODE": "00",
              "PA-MERCHANT-ID": "               ",
              "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
              "PA-MERCHANT-CITY": "             ",
              "PA-MERCHANT-STATE": "  ",
              "PA-MERCHANT-ZIP": "         ",
              "PA-TRANSACTION-ID": "               ",
              "PA-MATCH-STATUS": " ",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220610",
              "FILLER": "ABCDEFGHIJKLMNOPQ"
            }
          }
        ],
        "output_contains": [
          "RPT DT: 20220610"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:62",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:93-104",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:520-538",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:557-559",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    },
    {
      "id": "pf5-remove-confirmed-fraud",
      "purpose": "Toggle F to R, send removal action, and commit the returned record; incoming LINK status/message bytes are omitted because the program does not initialize them.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data": [
          {
            "store": "PAUTSUM0",
            "key": {
              "ACCNTID": "00000000001"
            },
            "fields": {},
            "absent": false
          },
          {
            "store": "PAUTDTL1",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "4400",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220601"
            },
            "absent": false
          }
        ],
        "responses": [
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "S",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "4400",
                "PA-AUTH-FRAUD": "R",
                "PA-FRAUD-RPT-DATE": "20220610"
              }
            }
          },
          {
            "command": "REPL PAUTDTL1",
            "DIBSTAT": "  "
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "R",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "4400",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "R",
                "PA-FRAUD-RPT-DATE": "20220601",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "4400-EXCED DAILY LMT",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "R-20220610",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "AUTH FRAUD REMOVED...                                                         "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "data_changes": [
          {
            "store": "PAUTDTL1",
            "operation": "UPDATE",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-TYPE": "    ",
              "PA-CARD-EXPIRY-DATE": "    ",
              "PA-MESSAGE-TYPE": "      ",
              "PA-MESSAGE-SOURCE": "      ",
              "PA-AUTH-ID-CODE": "      ",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "4400",
              "PA-PROCESSING-CODE": "000000",
              "PA-TRANSACTION-AMT": "+0000000000.00",
              "PA-APPROVED-AMT": "+0000000000.00",
              "PA-MERCHANT-CATAGORY-CODE": "    ",
              "PA-ACQR-COUNTRY-CODE": "   ",
              "PA-POS-ENTRY-MODE": "00",
              "PA-MERCHANT-ID": "               ",
              "PA-MERCHANT-NAME": "                      ",
              "PA-MERCHANT-CITY": "             ",
              "PA-MERCHANT-STATE": "  ",
              "PA-MERCHANT-ZIP": "         ",
              "PA-TRANSACTION-ID": "               ",
              "PA-MATCH-STATUS": " ",
              "PA-AUTH-FRAUD": "R",
              "PA-FRAUD-RPT-DATE": "20220610",
              "FILLER": "                 "
            }
          }
        ],
        "output_contains": [
          "RPT DT: 20220610"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:63",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-255",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:264-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:522-538",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:50-54"
      ]
    },
    {
      "id": "pf5-rereports-removed-fraud-and-accepts-fw",
      "purpose": "Treat R as reportable again and accept FW at every DL/I success check; incoming LINK status/message bytes are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "FW"
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "FW"
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "FW",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "5100",
              "PA-AUTH-FRAUD": "R",
              "PA-FRAUD-RPT-DATE": "20220601"
            }
          },
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "S",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "5100",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220610"
              }
            }
          },
          {
            "command": "REPL PAUTDTL1",
            "DIBSTAT": "FW"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "F",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "5100",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220601",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "5100-CARD FRAUD     ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "F-20220610",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "AUTH MARKED FRAUD...                                                          "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "data_changes": [
          {
            "store": "PAUTDTL1",
            "operation": "UPDATE",
            "key": {
              "ACCNTID": "00000000001",
              "PAUT9CTS": {
                "hex": "07766C000123456C"
              }
            },
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-TYPE": "    ",
              "PA-CARD-EXPIRY-DATE": "    ",
              "PA-MESSAGE-TYPE": "      ",
              "PA-MESSAGE-SOURCE": "      ",
              "PA-AUTH-ID-CODE": "      ",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "5100",
              "PA-PROCESSING-CODE": "000000",
              "PA-TRANSACTION-AMT": "+0000000000.00",
              "PA-APPROVED-AMT": "+0000000000.00",
              "PA-MERCHANT-CATAGORY-CODE": "    ",
              "PA-ACQR-COUNTRY-CODE": "   ",
              "PA-POS-ENTRY-MODE": "00",
              "PA-MERCHANT-ID": "               ",
              "PA-MERCHANT-NAME": "                      ",
              "PA-MERCHANT-CITY": "             ",
              "PA-MERCHANT-STATE": "  ",
              "PA-MERCHANT-ZIP": "         ",
              "PA-TRANSACTION-ID": "               ",
              "PA-MATCH-STATUS": " ",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220610",
              "FILLER": "                 "
            }
          }
        ],
        "output_contains": [
          "RPT DT: 20220610"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:64",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:79-80",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-255",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:447-448",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:473-474",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:530-538",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:590-591"
      ]
    },
    {
      "id": "pf5-linked-application-failure",
      "purpose": "On normal LINK with non-success status, show its 50-byte message, roll back, skip REPL, and display the local toggled record rather than the returned record, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "5200",
              "PA-FRAUD-RPT-DATE": "20220101"
            }
          },
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "F",
              "WS-FRD-ACT-MSG": "12345678901234567890123456789012345678901234567890",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123455C"
                },
                "PA-APPROVED-AMT": "+0000000999.99",
                "PA-AUTH-FRAUD": "R",
                "PA-FRAUD-RPT-DATE": "20220610"
              }
            }
          },
          {
            "command": "CICS SYNCPOINT ROLLBACK"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "F",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "5200",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220101",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "5200-MERCHANT FRAUD ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "F-20220101",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "12345678901234567890123456789012345678901234567890                            "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:65",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:344-347",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
      ]
    },
    {
      "id": "pf5-link-platform-failure",
      "purpose": "A nonnormal LINK response rolls back without creating a message or REPL; display the locally toggled R even though nothing was persisted, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "5300",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220601"
            }
          },
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "PGMIDERR"
          },
          {
            "command": "CICS SYNCPOINT ROLLBACK"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "R",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "220609",
                "PA-AUTH-ORIG-TIME": "123456",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "5300",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "R",
                "PA-FRAUD-RPT-DATE": "20220601",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "5300-LOST CARD      ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "R-20220601",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:66",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
      ]
    },
    {
      "id": "pf5-replacement-failure-rolls-back",
      "purpose": "On REPL failure, roll back and send the tagging error twice; still copy the returned key into the main commarea, as the source does. Omit RECEIVE-buffer-dependent detail output.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-FRAUD": " ",
              "PA-FRAUD-RPT-DATE": "20220101"
            }
          },
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "S",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123455C"
                },
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220610"
              }
            }
          },
          {
            "command": "REPL PAUTDTL1",
            "DIBSTAT": "GP"
          },
          {
            "command": "CICS SYNCPOINT ROLLBACK"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRD-ACTION": "F",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                },
                "PA-AUTH-ORIG-DATE": "      ",
                "PA-AUTH-ORIG-TIME": "      ",
                "PA-CARD-NUM": "                ",
                "PA-AUTH-TYPE": "    ",
                "PA-CARD-EXPIRY-DATE": "    ",
                "PA-MESSAGE-TYPE": "      ",
                "PA-MESSAGE-SOURCE": "      ",
                "PA-AUTH-ID-CODE": "      ",
                "PA-AUTH-RESP-CODE": "  ",
                "PA-AUTH-RESP-REASON": "    ",
                "PA-PROCESSING-CODE": "000000",
                "PA-TRANSACTION-AMT": "+0000000000.00",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "    ",
                "PA-ACQR-COUNTRY-CODE": "   ",
                "PA-POS-ENTRY-MODE": "00",
                "PA-MERCHANT-ID": "               ",
                "PA-MERCHANT-NAME": "                      ",
                "PA-MERCHANT-CITY": "             ",
                "PA-MERCHANT-STATE": "  ",
                "PA-MERCHANT-ZIP": "         ",
                "PA-TRANSACTION-ID": "               ",
                "PA-MATCH-STATUS": " ",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220101",
                "FILLER": "                 "
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while FRAUD Tagging, ROLLBACK||GP                               "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while FRAUD Tagging, ROLLBACK||GP                               "
              }
            }
          ],
          "fields": {
            "ERRMSG": " System error while FRAUD Tagging, ROLLBACK||GP                               "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123455C"
          }
        },
        "data_changes": [],
        "output_contains": [
          "RPT DT: 20220610"
        ]
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:253-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:522-550",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
      ]
    },
    {
      "id": "receive-mapfail-does-not-stop-enter",
      "purpose": "Ignore RECEIVE MAPFAIL and continue ENTER processing, displaying the explicit 9000 description rather than the unknown-code fallback, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "CICS RECEIVE COPAU1A",
            "EIBRESP": "MAPFAIL"
          },
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "  ",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123456C"
              },
              "PA-AUTH-ORIG-DATE": "220609",
              "PA-AUTH-ORIG-TIME": "123456",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-RESP-CODE": "99",
              "PA-AUTH-RESP-REASON": "9000"
            }
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "4111111111111111",
            "AUTHDT": "06/09/22  ",
            "AUTHTM": "12:34:56  ",
            "AUTHRSP": "D",
            "AUTHRSN": "9000-UNKNOWN        ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:67",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:179-183",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:319-328",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:398-405"
      ]
    },
    {
      "id": "pf5-read-errors-do-not-prevent-link",
      "purpose": "Continue into fraud LINK after summary and detail errors, then show the linked failure message; omit unknown fraud-action, record bytes, and RECEIVE-buffer detail output, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "BA"
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GP"
          },
          {
            "command": "CICS LINK COPAUS2C",
            "EIBRESP": "NORMAL",
            "commarea": {
              "WS-FRD-UPDATE-STATUS": "F",
              "WS-FRD-ACT-MSG": "Fraud service rejected                            "
            }
          },
          {
            "command": "CICS SYNCPOINT ROLLBACK"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "transfer": [
          {
            "kind": "LINK",
            "program": "COPAUS2C",
            "commarea_name": "WS-FRAUD-DATA",
            "length": 272,
            "commarea": {
              "WS-FRD-ACCT-ID": "00000000001",
              "WS-FRD-CUST-ID": "000000123",
              "WS-FRAUD-AUTH-RECORD": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123456C"
                }
              }
            }
          },
          {
            "kind": "RETURN",
            "transid": "CPVD"
          }
        ],
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Summary: Code:BA                             "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Details: Code:GP                             "
              }
            },
            {
              "fields": {
                "ERRMSG": "Fraud service rejected                                                        "
              }
            }
          ],
          "fields": {
            "ERRMSG": "Fraud service rejected                                                        "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:436-487",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
      ]
    },
    {
      "id": "pf8-shorter-error-retains-previous-suffix",
      "purpose": "After a selected-child error, still read next; the shorter next-error STRING retains the previous ':GP' suffix as the source does. Omit platform RECEIVE-buffer detail output.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GP"
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "BA"
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "sends": [
            {
              "fields": {
                "ERRMSG": " System error while reading Auth Details: Code:GP                             "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading next Auth: Code:BA:GP                             "
              }
            },
            {
              "fields": {
                "ERRMSG": " System error while reading next Auth: Code:BA:GP                             "
              }
            }
          ],
          "fields": {
            "ERRMSG": " System error while reading next Auth: Code:BA:GP                             "
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:162-163",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:273-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:478-487",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:507-516"
      ]
    },
    {
      "id": "pf8-continues-after-selected-detail-not-found",
      "purpose": "A selected-child GE does not stop the unqualified next read; a subsequent success clears EOF and displays that record, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "DIBSTAT": "  "
          },
          {
            "command": "GU PAUTSUM0",
            "DIBSTAT": "  "
          },
          {
            "command": "GNP PAUTDTL1 WHERE PAUT9CTS",
            "DIBSTAT": "GE"
          },
          {
            "command": "GNP PAUTDTL1",
            "DIBSTAT": "FW",
            "fields": {
              "PA-AUTHORIZATION-KEY": {
                "hex": "07766C000123455C"
              },
              "PA-AUTH-ORIG-DATE": "220608",
              "PA-AUTH-ORIG-TIME": "010203",
              "PA-CARD-NUM": "5555555555554444",
              "PA-AUTH-RESP-CODE": "00",
              "PA-AUTH-RESP-REASON": "0000"
            }
          },
          {
            "command": "CICS SYNCPOINT"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "fields": {
            "CARDNUM": "5555555555554444",
            "AUTHDT": "06/08/22  ",
            "AUTHTM": "01:02:03  ",
            "AUTHRSP": "A",
            "AUTHRSN": "0000-APPROVED       ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "GREEN"
          }
        },
        "commarea": {
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123455C"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:273-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:475-477",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-506"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.