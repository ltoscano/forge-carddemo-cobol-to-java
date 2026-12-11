All scenarios are derived from source, without execution or file changes. `DFHAID` and `DFHBMSCA` are absent from the permitted tree; AIDs and colors therefore use symbolic names. `given.cics` specifies injected responses; unspecified commands complete normally. `response_one_of` groups responses with identical outcomes.

`screen.sends` lists SENDs in order; `count` repeats an identical SEND. Fields contain exact symbolic-map data, including escaped LOW-VALUES. Every SEND uses mapset `COBIL00`, ERASE and CURSOR, and additionally sets `TRNNAME="CB00"`, `PGMNAME="COBIL00C"`, `TITLE01="      AWS Mainframe Modernization       "`, `TITLE02="              CardDemo                  "`, `CURDATE="06/10/22"` and `CURTIME="10:00:00"`. `ERRMSG` is 78 characters, including the literal padding below. Ordinary RECEIVE fixtures have nonnegative field lengths and LOW-VALUES in attribute fillers. `given.screen` supplies existing protected fields returned by FSET.

Unlisted commarea fields pass through unchanged. REWRITE preserves all account bytes except the stated changes. Store names mean `ACCTDAT` / `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS`, `CXACAIX` / `AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH`, and `TRANSACT` / `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS`. Fault-injection sequences describe source continuation, without asserting that CICS guarantees those combinations. `prefix_only` records only the guaranteed observable prefix; purposes identify omitted platform-dependent results.

```json
{
  "program": "COBIL00C",
  "scenarios": [
    {
      "id": "no-commarea-sign-on",
      "purpose": "Zero-length commarea transfers to sign-on; uninitialized commarea fields passed to the platform are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COSGN00C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CB00",
          "CDEMO-FROM-PROGRAM": "COBIL00C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:107-109",
        "app/cbl/COBIL00C.cbl:273-284",
        "app/cpy/COCOM01Y.cpy:19-31"
      ]
    },
    {
      "id": "initial-entry-empty-screen",
      "purpose": "Entry from the menu initializes the map, changes context to reentry, and does not read an account.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-CB00-TRN-SELECTED": "                "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-CB00-TRN-SELECTED": "                "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
                "CURBAL": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
                "CONFIRM": "\u0000",
                "ERRMSG": "                                                                              "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-CB00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:111-122",
        "app/cbl/COBIL00C.cbl:146-149",
        "app/cbl/COBIL00C.cbl:289-301",
        "app/cbl/COBIL00C.cbl:319-338",
        "app/cpy-bms/COBIL00.CPY:55-78",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "initial-selection-truncated-to-account",
      "purpose": "As the source does, the first 11 characters of the 16-character selection become the account ID and the prompt is sent twice; cursor is omitted because both ACTIDIN and CONFIRM have length -1.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CB00-TRN-SELECTED": "1234567890199999"
        },
        "data": [
          {
            "store": "ACCTDAT",
            "key": "12345678901",
            "fields": {"ACCT-ID": "12345678901", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CB00-TRN-SELECTED": "1234567890199999"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "12345678901",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "\u0000",
                "ERRMSG": "Confirm to make a bill payment...                                             "
              }
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CB00-TRN-SELECTED": "1234567890199999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:64-72",
        "app/cbl/COBIL00C.cbl:112-122",
        "app/cbl/COBIL00C.cbl:169-194",
        "app/cbl/COBIL00C.cbl:236-242",
        "app/cbl/COBIL00C.cbl:345-358",
        "app/cpy-bms/COBIL00.CPY:55-72"
      ]
    },
    {
      "id": "initial-selection-account-not-found",
      "purpose": "The initial lookup sends its error before editing the undefined failed-read balance; later SEND or RETURN behavior is omitted because that numeric conversion depends on platform storage and runtime behavior.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
        },
        "data": [
          {"store": "ACCTDAT", "key": "00000000001", "absent": true}
        ],
        "cics": [
          {"command": "READ", "store": "ACCTDAT", "response": "NOTFND"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "prefix_only": true,
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
                "CONFIRM": "\u0000",
                "ERRMSG": "Account ID NOT found...                                                       "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:112-122",
        "app/cbl/COBIL00C.cbl:182-194",
        "app/cbl/COBIL00C.cbl:359-364",
        "app/cpy/CVACT01Y.cpy:4-7"
      ]
    },
    {
      "id": "empty-account-precedes-confirmation",
      "purpose": "An empty account is rejected before confirmation or any file access, even when confirmation is Y.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "           ", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "+0000000999.99",
                "CONFIRM": "Y",
                "ERRMSG": "Acct ID can NOT be empty...                                                   "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:124-127",
        "app/cbl/COBIL00C.cbl:156-169",
        "app/cbl/COBIL00C.cbl:197-244",
        "app/cpy-bms/COBIL00.CPY:55-78"
      ]
    },
    {
      "id": "positive-balance-awaits-confirmation",
      "purpose": "Blank confirmation reads the account with UPDATE, shows its signed balance, and requests confirmation without writing.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": " "}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": " ",
                "ERRMSG": "Confirm to make a bill payment...                                             "
              },
              "cursor": "CONFIRM"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:169-194",
        "app/cbl/COBIL00C.cbl:197-242",
        "app/cbl/COBIL00C.cbl:345-358",
        "app/cbl/COBIL00C.cbl:55-56",
        "app/cpy/CVACT01Y.cpy:5-7"
      ]
    },
    {
      "id": "zero-balance-cannot-be-paid",
      "purpose": "A zero balance is rejected even with affirmative confirmation, before XREF or transaction access.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000000.00"},
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000000.00",
                "CONFIRM": "Y",
                "ERRMSG": "You have nothing to pay...                                                    "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:173-177",
        "app/cbl/COBIL00C.cbl:193-211"
      ]
    },
    {
      "id": "negative-balance-cannot-be-paid",
      "purpose": "A negative balance is displayed with a minus sign and receives the same nothing-to-pay message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "-0000000001.00"},
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": " "}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "-0000000001.00",
                "CONFIRM": " ",
                "ERRMSG": "You have nothing to pay...                                                    "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:55-56",
        "app/cbl/COBIL00C.cbl:182-205",
        "app/cpy/CVACT01Y.cpy:7"
      ]
    },
    {
      "id": "invalid-confirmation-precedes-account-lookup",
      "purpose": "As the source does, invalid confirmation is shown before looking up even an absent account; later RETURN is omitted because the following balance edit uses an uninitialized numeric field.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "data": [
          {"store": "ACCTDAT", "key": "00000000001", "absent": true}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Q"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000999.99",
                "CONFIRM": "Q",
                "ERRMSG": "Invalid value. Valid values are (Y/N)...                                      "
              },
              "cursor": "CONFIRM"
            }
          ]
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:169-195",
        "app/cbl/COBIL00C.cbl:197-244",
        "app/cpy/CVACT01Y.cpy:4-7"
      ]
    },
    {
      "id": "decline-clears-without-lookup",
      "purpose": "Lowercase n takes the N/n decline branch and clears the screen without checking account existence; as the source does, a later undefined balance edit means RETURN is not asserted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {"store": "ACCTDAT", "key": "00000000001", "absent": true}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "n"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "                                                                              "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:178-194",
        "app/cbl/COBIL00C.cbl:197-244",
        "app/cbl/COBIL00C.cbl:552-566"
      ]
    },
    {
      "id": "pf4-clears-screen",
      "purpose": "PF4 clears account, balance, confirmation and message, preserving the commarea and making no file changes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
        },
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "                                                                              "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:136-137",
        "app/cbl/COBIL00C.cbl:146-149",
        "app/cbl/COBIL00C.cbl:552-566"
      ]
    },
    {
      "id": "pf3-defaults-to-main-menu",
      "purpose": "PF3 with a blank originating program transfers to COMEN01C and passes the modified commarea.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-FROM-TRANID": "CB00",
          "CDEMO-FROM-PROGRAM": "COBIL00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CB00-TRN-SELECTED": "0000000000199999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:128-135",
        "app/cbl/COBIL00C.cbl:273-284",
        "app/cpy/COCOM01Y.cpy:19-31"
      ]
    },
    {
      "id": "pf3-uses-originating-program",
      "purpose": "PF3 uses the supplied nonblank originating program, including COSGN00C, before replacing the FROM fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COBIL0A",
        "fields": {}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COSGN00C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CB00",
          "CDEMO-FROM-PROGRAM": "COBIL00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-USER-ID": "USER0001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:128-135",
        "app/cbl/COBIL00C.cbl:278-284"
      ]
    },
    {
      "id": "unsupported-pf1",
      "purpose": "An unsupported key shows the common invalid-key message without validating or changing the entered fields; cursor is omitted because no length is set to -1.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "ABCDEFGHIJK", "CONFIRM": "Q"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "ABCDEFGHIJK",
                "CURBAL": "+0000000999.99",
                "CONFIRM": "Q",
                "ERRMSG": "Invalid key pressed. Please see below...                                      "
              }
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:125-149",
        "app/cbl/COBIL00C.cbl:289-301",
        "app/cpy/CSMSG01Y.cpy:20-21"
      ]
    },
    {
      "id": "nonnumeric-account-reaches-not-found",
      "purpose": "As the source does, a nonblank alphabetic account has no numeric validation and reaches READ; subsequent editing of the undefined failed-read balance and RETURN are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "data": [
          {"store": "ACCTDAT", "key": "ABCDEFGHIJK", "absent": true}
        ],
        "cics": [
          {"command": "READ", "store": "ACCTDAT", "response": "NOTFND"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "ABCDEFGHIJK", "CONFIRM": " "}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "prefix_only": true,
          "sends": [
            {
              "fields": {
                "ACTIDIN": "ABCDEFGHIJK",
                "CURBAL": "+0000000999.99",
                "CONFIRM": " ",
                "ERRMSG": "Account ID NOT found...                                                       "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:158-184",
        "app/cbl/COBIL00C.cbl:193-194",
        "app/cbl/COBIL00C.cbl:345-364",
        "app/cpy/CVACT01Y.cpy:5"
      ]
    },
    {
      "id": "account-read-other-error",
      "purpose": "An account READ error logs diagnostics and sends its lookup error before any balance refresh; numeric diagnostic rendering, undefined balance conversion and later RETURN are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "cics": [
          {"command": "READ", "store": "ACCTDAT", "response": "IOERR"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "prefix_only": true,
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000999.99",
                "CONFIRM": "Y",
                "ERRMSG": "Unable to lookup Account...                                                   "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:173-177",
        "app/cbl/COBIL00C.cbl:193-194",
        "app/cbl/COBIL00C.cbl:345-372"
      ]
    },
    {
      "id": "confirmed-payment-ignores-inactive-status",
      "purpose": "Y directly pays the reread balance without requiring a prior prompt or active account; success is sent twice, and transaction filler survives INITIALIZE as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "screen": {"map": "COBIL0A", "fields": {"CURBAL": "+0000000999.99"}},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {
              "ACCT-ID": "00000000001",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CURR-BAL": "+0000000123.45",
              "ACCT-CREDIT-LIMIT": "+0000005000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+0000001000.00",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2030-01-02",
              "ACCT-REISSUE-DATE": "2021-01-02",
              "ACCT-CURR-CYC-CREDIT": "+0000000040.00",
              "ACCT-CURR-CYC-DEBIT": "+0000000070.00",
              "ACCT-ADDR-ZIP": "12345     ",
              "ACCT-GROUP-ID": "GROUP00001"
            },
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {
              "XREF-ACCT-ID": "00000000001",
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000001"
            },
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {
              "TRAN-ID": "0000000000000041",
              "FILLER": "abcdefghijklmnopqrst"
            },
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {
              "ACCT-ID": "00000000001",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CURR-BAL": "+0000000000.00",
              "ACCT-CREDIT-LIMIT": "+0000005000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+0000001000.00",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2030-01-02",
              "ACCT-REISSUE-DATE": "2021-01-02",
              "ACCT-CURR-CYC-CREDIT": "+0000000040.00",
              "ACCT-CURR-CYC-DEBIT": "+0000000070.00",
              "ACCT-ADDR-ZIP": "12345     ",
              "ACCT-GROUP-ID": "GROUP00001"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:173-177",
        "app/cbl/COBIL00C.cbl:193-242",
        "app/cbl/COBIL00C.cbl:249-267",
        "app/cbl/COBIL00C.cbl:345-358",
        "app/cbl/COBIL00C.cbl:410-422",
        "app/cbl/COBIL00C.cbl:443-453",
        "app/cbl/COBIL00C.cbl:474-486",
        "app/cbl/COBIL00C.cbl:501-505",
        "app/cbl/COBIL00C.cbl:512-532",
        "app/cbl/COBIL00C.cbl:560-566",
        "app/cpy/CVACT01Y.cpy:4-17",
        "app/cpy/CVTRA05Y.cpy:4-18",
        "app/cpy/CSDAT01Y.cpy:42-55"
      ]
    },
    {
      "id": "lowercase-confirmation-first-transaction",
      "purpose": "Lowercase y is affirmative and READPREV ENDFILE produces transaction 0000000000000001; transaction filler is omitted because ENDFILE supplies no record and INITIALIZE does not initialize FILLER.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "STARTBR", "store": "TRANSACT", "response": "NORMAL"},
          {"command": "READPREV", "store": "TRANSACT", "response": "ENDFILE"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000001.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000001",
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:173-177",
        "app/cbl/COBIL00C.cbl:210-242",
        "app/cbl/COBIL00C.cbl:249-267",
        "app/cbl/COBIL00C.cbl:487-488",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "transaction-amount-loses-leading-digit",
      "purpose": "As the source does, moving a ten-digit account balance into the nine-digit transaction amount truncates its leading digit and leaves a billion unpaid despite the success message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+1234567890.12"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+234567890.12",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+1000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:218-235",
        "app/cbl/COBIL00C.cbl:249-267",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVACT01Y.cpy:7",
        "app/cpy/CVTRA05Y.cpy:10"
      ]
    },
    {
      "id": "transaction-id-overflows-to-zero",
      "purpose": "As the source does, incrementing a sixteen-digit all-nines ID without ON SIZE ERROR leaves the low sixteen digits, producing an all-zero ID.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "9999999999999999",
            "fields": {"TRAN-ID": "9999999999999999", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          },
          {"store": "TRANSACT", "key": "0000000000000000", "absent": true}
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "9999999999999999"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000000.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000000",
            "fields": {
              "TRAN-ID": "0000000000000000",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:57",
        "app/cbl/COBIL00C.cbl:212-235",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVTRA05Y.cpy:5"
      ]
    },
    {
      "id": "duplicate-transaction-still-rewrites-account",
      "purpose": "As the source does, DUPKEY or DUPREC shows the duplicate error twice but still reduces and rewrites the account balance; the existing transaction is unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"},
          {"command": "WRITE", "store": "TRANSACT", "response_one_of": ["DUPKEY", "DUPREC"]}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Tran ID already exist...                                                      "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:210-242",
        "app/cbl/COBIL00C.cbl:379-389",
        "app/cbl/COBIL00C.cbl:533-539"
      ]
    },
    {
      "id": "transaction-write-other-error-still-rewrites-account",
      "purpose": "As the source does, an unsuccessful transaction WRITE still permits account REWRITE and repeats its error; platform diagnostic numbers are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"},
          {"command": "WRITE", "store": "TRANSACT", "response": "NOSPACE"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Unable to Add Bill pay Transaction...                                         "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": [
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:233-242",
        "app/cbl/COBIL00C.cbl:379-389",
        "app/cbl/COBIL00C.cbl:540-546"
      ]
    },
    {
      "id": "account-rewrite-not-found-after-success-send",
      "purpose": "As the source does, transaction success is displayed before account REWRITE; NOTFND then replaces it twice with an error that retains the success color GREEN.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"},
          {"command": "REWRITE", "store": "ACCTDAT", "response": "NOTFND"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Account ID NOT found...                                                       "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:233-242",
        "app/cbl/COBIL00C.cbl:379-395",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cbl/COBIL00C.cbl:560-566",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "account-rewrite-other-error-after-success-send",
      "purpose": "As the source does, a REWRITE error leaves the successful transaction, replaces the earlier success message with a GREEN update error twice, and logs diagnostics whose numeric rendering is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"},
          {"command": "REWRITE", "store": "ACCTDAT", "response": "IOERR"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Unable to Update Account...                                                   "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:233-242",
        "app/cbl/COBIL00C.cbl:379-403",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cbl/COBIL00C.cbl:560-566",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "xref-not-found-does-not-stop-payment",
      "purpose": "As the source does, XREF NOTFND sends an error but payment continues and overwrites it with success twice; TRAN-CARD-NUM is omitted because the failed READ supplies no defined card value.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {"store": "CXACAIX", "key": "00000000001", "absent": true},
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READ", "store": "CXACAIX", "response": "NOTFND"},
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Account ID NOT found...                                                       "
              },
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:208-242",
        "app/cbl/COBIL00C.cbl:410-428",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "xref-other-error-does-not-stop-payment",
      "purpose": "As the source does, another XREF error logs diagnostics and sends its error, then payment continues successfully; undefined TRAN-CARD-NUM and numeric diagnostic rendering are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000041",
            "fields": {"TRAN-ID": "0000000000000041", "FILLER": "abcdefghijklmnopqrst"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "READ", "store": "CXACAIX", "response": "IOERR"},
          {"command": "READPREV", "store": "TRANSACT", "response": "NORMAL", "key": "0000000000000041"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Unable to lookup XREF AIX file...                                             "
              },
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000042.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000",
              "FILLER": "abcdefghijklmnopqrst"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:208-242",
        "app/cbl/COBIL00C.cbl:429-436",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "startbr-not-found-continues-to-readprev",
      "purpose": "As the source does, STARTBR NOTFND does not stop READPREV, ENDBR or payment; injected ENDFILE permits a first transaction, whose undefined filler bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "STARTBR", "store": "TRANSACT", "response": "NOTFND"},
          {"command": "READPREV", "store": "TRANSACT", "response": "ENDFILE"},
          {"command": "ENDBR", "store": "TRANSACT", "response": "NORMAL"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Transaction ID NOT found...                                                   "
              },
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000001.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000001",
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:210-242",
        "app/cbl/COBIL00C.cbl:443-459",
        "app/cbl/COBIL00C.cbl:487-488",
        "app/cbl/COBIL00C.cbl:501-505",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "startbr-other-error-continues-to-readprev",
      "purpose": "As the source does, another STARTBR error logs and sends its error but does not stop later commands; injected ENDFILE leads to success, with undefined filler and diagnostic-number rendering omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "STARTBR", "store": "TRANSACT", "response": "IOERR"},
          {"command": "READPREV", "store": "TRANSACT", "response": "ENDFILE"},
          {"command": "ENDBR", "store": "TRANSACT", "response": "NORMAL"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Unable to lookup Transaction...                                               "
              },
              "cursor": "ACTIDIN"
            },
            {
              "count": 2,
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "Payment successful.  Your Transaction ID is 0000000000000001.                 "
              },
              "colors": {"ERRMSG": "GREEN"},
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": [
          {
            "store": "TRANSACT",
            "operation": "WRITE",
            "key": "0000000000000001",
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0002",
              "TRAN-SOURCE": "POS TERM  ",
              "TRAN-DESC": "BILL PAYMENT - ONLINE                                                                               ",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "BILL PAYMENT                                      ",
              "TRAN-MERCHANT-CITY": "N/A                                               ",
              "TRAN-MERCHANT-ZIP": "N/A       ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-10 10:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 10:00:00.000000"
            }
          },
          {
            "store": "ACCTDAT",
            "operation": "REWRITE",
            "key": "00000000001",
            "fields": {"ACCT-CURR-BAL": "+0000000000.00"}
          }
        ]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:210-242",
        "app/cbl/COBIL00C.cbl:460-467",
        "app/cbl/COBIL00C.cbl:487-488",
        "app/cbl/COBIL00C.cbl:501-505",
        "app/cbl/COBIL00C.cbl:523-532",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "readprev-other-error-before-invalid-id-conversion",
      "purpose": "READPREV failure logs and sends its error, then ENDBR is still executed as the source does; later outputs and writes are omitted because conversion and increment of the remaining HIGH-VALUES ID depend on runtime invalid-numeric behavior.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001", "ACCT-CURR-BAL": "+0000000123.45"},
            "absent": false
          },
          {
            "store": "CXACAIX",
            "key": "00000000001",
            "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CARD-NUM": "4000000000000001"},
            "absent": false
          }
        ],
        "cics": [
          {"command": "STARTBR", "store": "TRANSACT", "response": "NORMAL", "ridfld_unchanged": true},
          {"command": "READPREV", "store": "TRANSACT", "response": "IOERR", "ridfld_unchanged": true},
          {"command": "ENDBR", "store": "TRANSACT", "response": "NORMAL"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COBIL0A",
        "fields": {"ACTIDIN": "00000000001", "CONFIRM": "Y"}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "prefix_only": true,
          "sends": [
            {
              "fields": {
                "ACTIDIN": "00000000001",
                "CURBAL": "+0000000123.45",
                "CONFIRM": "Y",
                "ERRMSG": "Unable to lookup Transaction...                                               "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:212-219",
        "app/cbl/COBIL00C.cbl:474-496",
        "app/cbl/COBIL00C.cbl:501-505"
      ]
    },
    {
      "id": "receive-mapfail-still-handles-pf4",
      "purpose": "As the source does, RECEIVE MAPFAIL is not inspected; PF4 still initializes and sends a complete cleared screen.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "cics": [
          {"command": "RECEIVE", "map": "COBIL0A", "response": "MAPFAIL"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "COBIL0A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COBIL0A",
          "sends": [
            {
              "fields": {
                "ACTIDIN": "           ",
                "CURBAL": "              ",
                "CONFIRM": " ",
                "ERRMSG": "                                                                              "
              },
              "cursor": "ACTIDIN"
            }
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CB00"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COBIL00C.cbl:124-142",
        "app/cbl/COBIL00C.cbl:306-314",
        "app/cbl/COBIL00C.cbl:552-566"
      ]
    }
  ]
}
```

None: every named paragraph is covered. Within `RETURN-TO-PREV-SCREEN`, the defensive blank/LOW-VALUES target assignment at `app/cbl/COBIL00C.cbl:275-277` is unreachable through this program’s entry paths because every caller first supplies a nonblank target.