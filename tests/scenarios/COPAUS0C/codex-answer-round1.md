These are source-derived scenarios; none was executed. DFHAID and DFHBMSCA are platform copybooks absent from the permitted tree, so raw attribute bytes are not asserted. `hex` objects specify literal bytes.

Common fixture rules: clock is `2022-06-10 10:00:00`; unspecified commarea and record fields receive COBOL INITIALIZE values. Working-storage flags WS-IMS-PSB-SCHD-FLG and WS-PAUT-SMRY-SEG-FLG start as `"N"` by fixture, not by an inferred platform default. For key stimuli, RECEIVE returns the typed fields and space-filled unspecified data fields, with nonnegative lengths, unless overridden. Failed READs preserve explicitly stipulated record buffers.

Screen assertions describe SEND data. Unlisted fields retain their stipulated buffer contents; caller-entry buffers start LOW-VALUES. Every SEND includes the six header literals in `first-entry`. `sends` records successive SENDs; `syncpoint_before` denotes the preceding SYNCPOINT. Commarea assertions give changes; other fields retain their given values. All screen returns use CPVS. No file or database updates occur. COPAUS0C is assigned as a destination on first entry, but no reachable XCTL targets it; the COSGN00C fallback is also unreachable.

```json
{
  "program": "COPAUS0C",
  "scenarios": [
    {
      "id": "first-entry",
      "purpose": "Initialize an empty session and display the search screen; raw BMS attribute bytes are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {"commarea": null},
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "mapset": "COPAU00",
          "erase": true,
          "cursor": "ACCTID",
          "fields": {
            "TRNNAME": "CPVS",
            "PGMNAME": "COPAUS0C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CUST-ID": "000000000",
          "CDEMO-CARD-NUM": "0000000000000000",
          "CDEMO-CPVS-PAGE-NUM": 0,
          "CDEMO-CPVS-NEXT-PAGE-FLG": " ",
          "CDEMO-CPVS-PAU-SEL-FLG": " ",
          "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAUKEY-LAST": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:181-198",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:254-257",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:681-746",
        "app/cpy/COCOM01Y.cpy:19-47",
        "app/cpy/COTTL01Y.cpy:19-25"
      ]
    },
    {
      "id": "caller-entry-with-nonnumeric-account",
      "purpose": "A caller entry with a nonnumeric account displays no validation message and makes no data lookup, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 0,
          "CDEMO-ACCT-ID": "ABCDEFGHIJK",
          "CDEMO-CPVS-PAGE-NUM": 4,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": "OLDLAST1"
        }
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": 0,
            "CDEMO-ACCT-ID": "ABCDEFGHIJK",
            "CDEMO-CPVS-PAGE-NUM": 4,
            "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
            "CDEMO-CPVS-PAUKEY-LAST": "OLDLAST1"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "cursor": "ACCTID",
          "fields": {
            "ACCTID": "           ",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CPVS-PAGE-NUM": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:200-219",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357"
      ]
    },
    {
      "id": "caller-entry-with-five-rows-and-lookahead",
      "purpose": "Display account, customer, summary and five authorizations; the sixth is lookahead only, and arbitrary date/time components pass through as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 0,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N"
        },
        "data": [
          {
            "store": "CXACAIX",
            "dataset": "AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH",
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
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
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
            "dataset": "AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS",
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
            "store": "PAUTSUM0",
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
            "store": "PAUTDTL1",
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
            "store": "PAUTDTL1",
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
            "store": "PAUTDTL1",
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
            "store": "PAUTDTL1",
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
            "store": "PAUTDTL1",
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
            "store": "PAUTDTL1",
            "parent": "00000000001",
            "key": {"hex": "00001C000000006C"},
            "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}}
          }
        ],
        "responses": [
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "FW"},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "}
        ]
      },
      "when": {"link": {"commarea": {"CDEMO-PGM-CONTEXT": 0, "CDEMO-ACCT-ID": "00000000001", "CDEMO-CPVS-NEXT-PAGE-FLG": "N"}}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": true, "SEL0003": true, "SEL0004": true, "SEL0005": true},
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
            "TRNID02": "TXN000000000002 ",
            "PDATE02": "12/31/99",
            "PTIME02": "23:59:59",
            "PTYPE02": "CASH",
            "PAPRV02": "D",
            "PSTAT02": "D",
            "PAMT002": "        0.00",
            "TRNID03": "TXN000000000003 ",
            "PDATE03": "00/00/00",
            "PTIME03": "24:61:99",
            "PTYPE03": "TEST",
            "PAPRV03": "A",
            "PSTAT03": "E",
            "PAMT003": "-       1.25",
            "TRNID04": "TXN000000000004 ",
            "PDATE04": "06/10/22",
            "PTIME04": "10:00:04",
            "PTYPE04": "ABCD",
            "PAPRV04": "D",
            "PSTAT04": "M",
            "PAMT004": " 12345678.90",
            "TRNID05": "TXN000000000005 ",
            "PDATE05": "06/10/22",
            "PTIME05": "10:00:05",
            "PTYPE05": "    ",
            "PAPRV05": "A",
            "PSTAT05": "X",
            "PAMT005": "        7.00",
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
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000002C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": {"hex": "00001C000000003C"},
          "CDEMO-CPVS-AUTH-KEYS(4)": {"hex": "00001C000000004C"},
          "CDEMO-CPVS-AUTH-KEYS(5)": {"hex": "00001C000000005C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:202-219",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:415-454",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:522-605",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:750-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:828-831",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-45",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU00.cpy:55-192"
      ]
    },
    {
      "id": "zero-account-and-missing-summary",
      "purpose": "Accept all-zero account digits, clear the former selection, and render missing-summary totals as character zeros; stale paging keys and incoming next-page flag remain, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 3,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAU-SEL-FLG": "S",
          "CDEMO-CPVS-PAU-SELECTED": "OLDSEL01",
          "CDEMO-CPVS-PAUKEY-LAST": "OLDLAST1",
          "CDEMO-CPVS-AUTH-KEYS(5)": "OLDKEY05"
        },
        "data": [
          {"store": "CXACAIX", "key": "00000000000", "fields": {"XREF-ACCT-ID": "00000000000", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000000", "fields": {"ACCT-ID": "00000000000"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
          {"store": "PAUTSUM0", "key": "00000000000", "absent": true}
        ],
        "responses": [
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000000"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "ACCTID": "00000000000",
            "CUSTID": "000000001",
            "ADDR001": ",                        ",
            "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00",
            "CASHLIM": "     0.00",
            "APPRCNT": "000",
            "DECLCNT": "000",
            "CREDBAL": "000000000000",
            "CASHBAL": "000000000",
            "APPRAMT": "0000000000",
            "DECLAMT": "0000000000",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CUST-ID": "000000001",
          "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 0,
          "CDEMO-CPVS-PAU-SEL-FLG": " ",
          "CDEMO-CPVS-PAU-SELECTED": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:181-200",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:264-308",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:608-661",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:750-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:979-984"
      ]
    },
    {
      "id": "enter-blank-account",
      "purpose": "Reject a blank account before examining selections, retaining the former account and keys in the commarea, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 3,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-AUTH-KEYS(1)": "OLDKEY01"
        }
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "           ", "SEL0001": "S"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "cursor": "ACCTID",
          "fields": {
            "ACCTID": "           ",
            "ERRMSG": "Please enter Acct Id...                                                       "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {"CDEMO-CPVS-PAGE-NUM": 0},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:224-234",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:264-271",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:337-357"
      ]
    },
    {
      "id": "enter-nonnumeric-account",
      "purpose": "Reject an account containing a nondigit before a valid selection can transfer control.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"}
        }
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "0000000000X", "SEL0001": "S"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "cursor": "ACCTID",
          "fields": {
            "ACCTID": "           ",
            "ERRMSG": "Acct Id must be Numeric ...                                                   "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {"CDEMO-CPVS-PAGE-NUM": 0},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:228-234",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:273-280",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:337-357"
      ]
    },
    {
      "id": "unsupported-clear-key",
      "purpose": "CLEAR takes the unsupported-key path rather than clearing the application state, as the source does.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-PAGE-NUM": 2, "CDEMO-CPVS-NEXT-PAGE-FLG": "Y"}},
      "when": {"aid": "CLEAR", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "cursor": "ACCTID",
          "fields": {"ERRMSG": "Invalid key pressed. Please see below...                                      "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:224-249",
        "app/cpy/CSMSG01Y.cpy:19-23"
      ]
    },
    {
      "id": "pf3-forces-menu",
      "purpose": "PF3 replaces any incoming destination with COMEN01C and transfers the complete commarea without sending another screen.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y"
        }
      },
      "when": {"aid": "PF3", "map": "COPAU0A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:235-238",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:665-677"
      ]
    },
    {
      "id": "select-first-row-before-other-selections",
      "purpose": "The first nonblank selection wins; a newly typed account is passed with the old row key without refreshing data first, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 4,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000002C"}
        }
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000002", "SEL0001": "S", "SEL0002": "S"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COPAUS1C"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000002",
          "CDEMO-CPVS-PAU-SEL-FLG": "S",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000001C"},
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:283-325"
      ]
    },
    {
      "id": "select-second-row-lowercase",
      "purpose": "Accept lowercase s and pass the second saved authorization key.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000002C"}}},
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0002": "s"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COPAUS1C"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAU-SEL-FLG": "s",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000002C"},
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": ["app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:290-325"]
    },
    {
      "id": "select-third-row",
      "purpose": "Pass the third saved authorization key.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-AUTH-KEYS(3)": {"hex": "00001C000000003C"}}},
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0003": "S"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COPAUS1C"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAU-SEL-FLG": "S",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000003C"},
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": ["app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:294-325"]
    },
    {
      "id": "select-fourth-row",
      "purpose": "Pass the fourth saved authorization key.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-AUTH-KEYS(4)": {"hex": "00001C000000004C"}}},
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0004": "s"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COPAUS1C"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAU-SEL-FLG": "s",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000004C"},
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": ["app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:298-325"]
    },
    {
      "id": "select-fifth-row-with-stale-invisible-key",
      "purpose": "A received selection transfers using a stale saved key even when all displayed row data is blank, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CPVS-PAGE-NUM": 0,
          "CDEMO-CPVS-AUTH-KEYS(5)": {"hex": "00001C000000005C"}
        }
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0005": "S"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COPAUS1C"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAU-SEL-FLG": "S",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000005C"},
          "CDEMO-TO-PROGRAM": "COPAUS1C",
          "CDEMO-FROM-TRANID": "CPVS",
          "CDEMO-FROM-PROGRAM": "COPAUS0C",
          "CDEMO-PGM-CONTEXT": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:302-325",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:608-661"
      ]
    },
    {
      "id": "invalid-selection-still-refreshes-and-retains-string-tails",
      "purpose": "Invalid selection sets a message without setting the error flag; data still loads, selection text survives, and STRING retains old target suffixes, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000005C"}
        },
        "receive_fields": {
          "CNAME": "ZZZZZZZZZZZZZZZZZZZZZZZZZ",
          "ADDR001": "ZZZZZZZZZZZZZZZZZZZZZZZZZ",
          "ADDR002": "ZZZZZZZZZZZZZZZZZZZZZZZZZ"
        },
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001", "CUST-FIRST-NAME": "ANN", "CUST-MIDDLE-NAME": "B", "CUST-LAST-NAME": "LEE", "CUST-ADDR-LINE-1": "1 MAIN", "CUST-ADDR-LINE-2": "APT2", "CUST-ADDR-LINE-3": "ROME", "CUST-ADDR-STATE-CD": "RM", "CUST-ADDR-ZIP": "0010099999"}},
          {"store": "PAUTSUM0", "key": "00000000001", "fields": {"PA-ACCT-ID": "00000000001"}},
          {"store": "PAUTDTL1", "parent": "00000000001", "key": {"hex": "00001C000000001C"}, "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100000", "PA-AUTH-RESP-CODE": "00"}}
        ],
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0001": "X"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CNAME": "ANN B LEEZZZZZZZZZZZZZZZZ",
            "CUSTID": "000000001",
            "ADDR001": "1 MAIN,APT2ZZZZZZZZZZZZZZ",
            "ADDR002": "ROME,RM,00100ZZZZZZZZZZZZ",
            "CREDLIM": "        0.00",
            "CASHLIM": "     0.00",
            "APPRCNT": "000",
            "DECLCNT": "000",
            "CREDBAL": "        0.00",
            "CASHBAL": "     0.00",
            "APPRAMT": "     0.00 ",
            "DECLAMT": "     0.00 ",
            "SEL0001": "X",
            "PDATE01": "06/10/22",
            "PTIME01": "10:00:00",
            "PAPRV01": "A",
            "PAMT001": "        0.00",
            "ERRMSG": "Invalid selection. Valid value is S                                           "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000001",
          "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAU-SEL-FLG": "X",
          "CDEMO-CPVS-PAU-SELECTED": {"hex": "00001C000000005C"},
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:286-337",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:415-454",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:608-661",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:757-799"
      ]
    },
    {
      "id": "selection-with-blank-saved-key",
      "purpose": "A nonblank first selection with a blank saved key suppresses validation and prevents consideration of a later valid selection, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-AUTH-KEYS(1)": "        ",
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000002C"}
        },
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}},
          {"store": "PAUTSUM0", "key": "00000000001", "absent": true}
        ],
        "responses": [{"command": "SCHD", "DIBSTAT": "  "}, {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001", "SEL0001": "X", "SEL0002": "S"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": true,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001",
            "ADDR001": ",                        ",
            "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00",
            "CASHLIM": "     0.00",
            "APPRCNT": "000",
            "DECLCNT": "000",
            "CREDBAL": "000000000000",
            "CASHBAL": "000000000",
            "APPRAMT": "0000000000",
            "DECLAMT": "0000000000",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000001",
          "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAU-SEL-FLG": "X",
          "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAGE-NUM": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:285-332",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:800-806"
      ]
    },
    {
      "id": "pf7-at-top",
      "purpose": "PF7 on page one sends the top message without ERASE or data access; cursor location is omitted because RECEIVE replaced the earlier cursor length.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-PAGE-NUM": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "Y"}},
      "when": {"aid": "PF7", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": false,
          "fields": {"ERRMSG": "You are already at the top of the page...                                     "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:188-222",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:362-384",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:703-721"
      ]
    },
    {
      "id": "pf7-backward-retains-page-number",
      "purpose": "Backward paging includes the saved first row, then increments the decremented page number back to two; partial EOF retains next-page Y and stale keys, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": "OLDKEY03",
          "CDEMO-CPVS-AUTH-KEYS(4)": "OLDKEY04",
          "CDEMO-CPVS-AUTH-KEYS(5)": "OLDKEY05"
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000001C"}}, "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100001", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000002C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100002", "PA-AUTH-RESP-CODE": "05"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "PF7", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A",
          "erase": false,
          "syncpoint_before": true,
          "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": true, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "PDATE01": "06/10/22", "PTIME01": "10:00:01", "PAPRV01": "A", "PAMT001": "        0.00",
            "PDATE02": "06/10/22", "PTIME02": "10:00:02", "PAPRV02": "D", "PAMT002": "        0.00",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000002C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000002C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:365-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:488-505",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:608-661"
      ]
    },
    {
      "id": "pf7-reposition-not-found",
      "purpose": "A missing saved detail clears and protects the rows, leaves stale row keys, and retains the decremented page number because no first row is displayed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": "OLDKEY01"
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000001C"}}, "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "PF7", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {"ERRMSG": "                                                                              "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "0000000000000000"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:365-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:491-505"
      ]
    },
    {
      "id": "pf7-reposition-error",
      "purpose": "A backward reposition error is sent immediately and again at final return, both without ERASE.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"}
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000001C"}}, "DIBSTAT": "BA"}
        ]
      },
      "when": {"aid": "PF7", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {"ERRMSG": " System error while repos. AUTH Details: Code:BA                              "},
          "sends": [
            {"erase": false, "syncpoint_before": true, "fields": {"ERRMSG": " System error while repos. AUTH Details: Code:BA                              "}},
            {"erase": false, "syncpoint_before": false, "fields": {"ERRMSG": " System error while repos. AUTH Details: Code:BA                              "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "0000000000000000"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:365-379",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:424-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:506-516",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:684-708"
      ]
    },
    {
      "id": "pf8-without-last-key",
      "purpose": "With a blank last key and incoming next-page N, PF8 performs no database call and reports the bottom.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-PAGE-NUM": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N", "CDEMO-CPVS-PAUKEY-LAST": "        "}},
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": ["app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:388-411"]
    },
    {
      "id": "pf8-incoming-no-flag-despite-reposition-success",
      "purpose": "The copied incoming next-page N prevents paging even after successful reposition; the current list remains, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "receive_fields": {"TRNID01": "OLD ROW         "},
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "FW"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "fields": {
            "TRNID01": "OLD ROW         ",
            "ERRMSG": "You are already at the bottom of the page...                                  "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:181-200",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:391-411",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:499-505"
      ]
    },
    {
      "id": "pf8-forward-partial-page",
      "purpose": "Forward paging skips the repositioned last row, displays its successors, and retains incoming next-page Y after partial EOF, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": "OLDKEY03",
          "CDEMO-CPVS-AUTH-KEYS(4)": "OLDKEY04",
          "CDEMO-CPVS-AUTH-KEYS(5)": "OLDKEY05"
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}, "PA-TRANSACTION-ID": "TXN000000000006", "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100006", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000007C"}, "PA-TRANSACTION-ID": "TXN000000000007", "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100007", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": true, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "TRNID01": "TXN000000000006 ", "PDATE01": "06/10/22", "PTIME01": "10:00:06", "PAPRV01": "A", "PAMT001": "        0.00",
            "TRNID02": "TXN000000000007 ", "PDATE02": "06/10/22", "PTIME02": "10:00:07", "PAPRV02": "A", "PAMT002": "        0.00",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000007C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000007C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:391-407",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:458-472",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:543-566"
      ]
    },
    {
      "id": "pf8-next-yes-with-low-values-last-key",
      "purpose": "Incoming next-page Y with no last key attempts an unpositioned GNP without scheduling or reading a summary, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "0000000000000000"},
          "CDEMO-CPVS-AUTH-KEYS(1)": "OLDKEY01"
        },
        "responses": [{"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GB"}]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {"ERRMSG": "                                                                              "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:391-407",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:470-472"
      ]
    },
    {
      "id": "pf8-missing-summary-still-repositions",
      "purpose": "Summary GE does not stop PF8 repositioning; reposition GB then clears the page while preserving next-page Y and stale row keys, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000007C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": "OLDKEY01"
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000007C"}}, "DIBSTAT": "GB"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {"ERRMSG": "                                                                              "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {"CDEMO-CPVS-PAUKEY-LAST": {"hex": "0000000000000000"}},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:394-407",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:503-505",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:983-984"
      ]
    },
    {
      "id": "pf8-reposition-error-overwritten-by-bottom-message",
      "purpose": "With incoming next-page N, a reposition error appears in an ERASE send and is then replaced by the bottom message in a non-ERASE send, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "BA"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "},
          "sends": [
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": " System error while repos. AUTH Details: Code:BA                              "}},
            {"erase": false, "syncpoint_before": false, "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:184",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:394-410",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:506-516",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:684-708"
      ]
    },
    {
      "id": "detail-read-error-after-one-row",
      "purpose": "A detail GNP error preserves the displayed prefix and last successful key, sends the error immediately, and stops further detail reads.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": "OLDKEY02"
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100006", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "BA"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "PDATE01": "06/10/22", "PTIME01": "10:00:06", "PAPRV01": "A", "PAMT001": "        0.00",
            "ERRMSG": " System error while reading AUTH Details: Code:BA                             "
          },
          "sends": [
            {"erase": false, "syncpoint_before": true, "fields": {"PDATE01": "06/10/22", "PTIME01": "10:00:06", "PAPRV01": "A", "PAMT001": "        0.00", "ERRMSG": " System error while reading AUTH Details: Code:BA                             "}},
            {"erase": false, "syncpoint_before": false, "fields": {"PDATE01": "06/10/22", "PTIME01": "10:00:06", "PAPRV01": "A", "PAMT001": "        0.00", "ERRMSG": " System error while reading AUTH Details: Code:BA                             "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000006C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:404-407",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:424-452",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:473-483"
      ]
    },
    {
      "id": "lookahead-error-after-five-rows",
      "purpose": "A failing sixth GNP leaves five displayed rows but changes next-page to N and sends an error twice.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000007C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000008C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000009C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000010C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "BA"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": true, "SEL0003": true, "SEL0004": true, "SEL0005": true},
          "fields": {
            "PDATE01": "00/00/00", "PTIME01": "00:00:00", "PAPRV01": "D", "PAMT001": "        0.00",
            "PDATE02": "00/00/00", "PTIME02": "00:00:00", "PAPRV02": "D", "PAMT002": "        0.00",
            "PDATE03": "00/00/00", "PTIME03": "00:00:00", "PAPRV03": "D", "PAMT003": "        0.00",
            "PDATE04": "00/00/00", "PTIME04": "00:00:00", "PAPRV04": "D", "PAMT004": "        0.00",
            "PDATE05": "00/00/00", "PTIME05": "00:00:00", "PAPRV05": "D", "PAMT005": "        0.00",
            "ERRMSG": " System error while reading AUTH Details: Code:BA                             "
          },
          "sends": [
            {"erase": false, "syncpoint_before": true, "fields": {"ERRMSG": " System error while reading AUTH Details: Code:BA                             "}},
            {"erase": false, "syncpoint_before": false, "fields": {"ERRMSG": " System error while reading AUTH Details: Code:BA                             "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000010C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000007C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": {"hex": "00001C000000008C"},
          "CDEMO-CPVS-AUTH-KEYS(4)": {"hex": "00001C000000009C"},
          "CDEMO-CPVS-AUTH-KEYS(5)": {"hex": "00001C000000010C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:424-451",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:473-483",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:525-602"
      ]
    },
    {
      "id": "exactly-five-rows-and-end-of-database",
      "purpose": "A full five-row page followed by GB in lookahead sets next-page N without an error.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000006C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000007C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000008C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000009C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000010C"}, "PA-AUTH-ORIG-DATE": "000000", "PA-AUTH-ORIG-TIME": "000000"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GB"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": true, "SEL0003": true, "SEL0004": true, "SEL0005": true},
          "fields": {
            "PDATE01": "00/00/00", "PTIME01": "00:00:00", "PAPRV01": "D", "PAMT001": "        0.00",
            "PDATE02": "00/00/00", "PTIME02": "00:00:00", "PAPRV02": "D", "PAMT002": "        0.00",
            "PDATE03": "00/00/00", "PTIME03": "00:00:00", "PAPRV03": "D", "PAMT003": "        0.00",
            "PDATE04": "00/00/00", "PTIME04": "00:00:00", "PAPRV04": "D", "PAMT004": "        0.00",
            "PDATE05": "00/00/00", "PTIME05": "00:00:00", "PAPRV05": "D", "PAMT005": "        0.00",
            "ERRMSG": "                                                                              "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-CPVS-PAGE-NUM": 2,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-PREV-PG(2)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000010C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000006C"},
          "CDEMO-CPVS-AUTH-KEYS(2)": {"hex": "00001C000000007C"},
          "CDEMO-CPVS-AUTH-KEYS(3)": {"hex": "00001C000000008C"},
          "CDEMO-CPVS-AUTH-KEYS(4)": {"hex": "00001C000000009C"},
          "CDEMO-CPVS-AUTH-KEYS(5)": {"hex": "00001C000000010C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:424-451",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:466-472",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:525-602"
      ]
    },
    {
      "id": "summary-gb-is-an-error",
      "purpose": "GU summary GB is an error, unlike detail GB; processing continues to zero totals and clear the list after the immediate error send.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
        ],
        "responses": [
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GB"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000",
            "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000",
            "ERRMSG": " System error while reading AUTH Summary: Code:GB                             "
          },
          "sends": [
            {"erase": true, "syncpoint_before": true, "fields": {"CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ", "CREDLIM": "        0.00", "CASHLIM": "     0.00", "ERRMSG": " System error while reading AUTH Summary: Code:GB                             "}},
            {"erase": true, "syncpoint_before": false, "fields": {"APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000", "ERRMSG": " System error while reading AUTH Summary: Code:GB                             "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000001",
          "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAU-SEL-FLG": " ",
          "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAGE-NUM": 0
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:337-355",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:750-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:979-995"
      ]
    },
    {
      "id": "schedule-tc-terminates-and-retries",
      "purpose": "TC causes TERM and one SCHD retry; TERM status is ignored, and FW is accepted for scheduling, summary and reposition.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "TC"},
          {"command": "TERM", "DIBSTAT": "BA"},
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "FW"},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "FW"},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "FW"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "syncpoint_before": true, "cursor": "ACCTID",
          "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:79-85",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:394-410",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:969-982",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:1001-1018"
      ]
    },
    {
      "id": "schedule-failure-still-performs-gu-and-reposition",
      "purpose": "Scheduling TE sends an error but does not prevent GU or reposition; the error flag then suppresses page loading, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-NEXT-PAGE-FLG": "Y",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "TE"},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  "},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "  "}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {"ERRMSG": " System error while scheduling PSB: Code:TE                                   "},
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": " System error while scheduling PSB: Code:TE                                   "}},
            {"erase": false, "syncpoint_before": false, "fields": {"ERRMSG": " System error while scheduling PSB: Code:TE                                   "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:394-407",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:418-454",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:969-977",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:1017-1029"
      ]
    },
    {
      "id": "schedule-retry-failure-is-transient-with-next-no",
      "purpose": "A failed retry reports the retry status, still attempts GU and reposition, and ultimately replaces the scheduling message with the bottom message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N",
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000005C"}
        },
        "responses": [
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "TC"},
          {"command": "TERM", "DIBSTAT": "  "},
          {"command": "SCHD", "PSB": "PSBPAUTB", "DIBSTAT": "BA"},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"},
          {"command": "GNP", "segment": "PAUTDTL1", "where": {"PAUT9CTS": {"hex": "00001C000000005C"}}, "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "PF8", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": false, "cursor": "ACCTID",
          "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "},
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": " System error while scheduling PSB: Code:BA                                   "}},
            {"erase": false, "syncpoint_before": false, "fields": {"ERRMSG": "You are already at the bottom of the page...                                  "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:394-410",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:969-984",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:1007-1029"
      ]
    },
    {
      "id": "xref-not-found-continues-with-preserved-buffer",
      "purpose": "XREF NOTFND sends a message without setting the error flag; subsequent reads and detail display use stipulated preserved buffer values, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": 1,
          "CDEMO-CUST-ID": "000000002",
          "CDEMO-CARD-NUM": "4222222222222222",
          "CDEMO-CPVS-NEXT-PAGE-FLG": "N"
        },
        "initial_record_buffers": {
          "CARD-XREF-RECORD": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}
        },
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "absent": true},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
        ],
        "responses": [
          {"command": "READ CXACAIX", "RESP": 13, "RESP2": 80},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  ", "fields": {"PA-ACCT-ID": "00000000001"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100000", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "        0.00", "CASHBAL": "     0.00", "APPRAMT": "     0.00 ", "DECLAMT": "     0.00 ",
            "PDATE01": "06/10/22", "PTIME01": "10:00:00", "PAPRV01": "A", "PAMT001": "        0.00",
            "ERRMSG": "Account:00000000001 not found in XREF file. Resp:000000013 Reas:000000080     "
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Account:00000000001 not found in XREF file. Resp:000000013 Reas:000000080     "}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Account:00000000001 not found in XREF file. Resp:000000013 Reas:000000080     "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVS-PAGE-NUM": 1,
          "CDEMO-CPVS-PAU-SEL-FLG": " ",
          "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-355",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:817-845",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:868-869",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:918-920"
      ]
    },
    {
      "id": "xref-system-error",
      "purpose": "XREF OTHER sets the error flag but still performs account, customer and summary reads; the 78-byte map truncates the reason number, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CUST-ID": "000000002", "CDEMO-CARD-NUM": "4222222222222222", "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"CARD-XREF-RECORD": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
        "data": [
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
        ],
        "responses": [
          {"command": "READ CXACAIX", "RESP": 19, "RESP2": 42},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000",
            "ERRMSG": "Account:00000000001 System error while reading XREF file. Resp:000000019 Reas:"
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Account:00000000001 System error while reading XREF file. Resp:000000019 Reas:"}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Account:00000000001 System error while reading XREF file. Resp:000000019 Reas:"}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {"CDEMO-ACCT-ID": "00000000001", "CDEMO-CPVS-PAGE-NUM": 0, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        "},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:37",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:692",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:846-860",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU00.cpy:764"
      ]
    },
    {
      "id": "account-not-found-continues",
      "purpose": "ACCTDAT NOTFND does not set the error flag; stipulated preserved account limits are formatted and authorizations still load, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"ACCOUNT-RECORD": {"ACCT-CREDIT-LIMIT": "25.00", "ACCT-CASH-CREDIT-LIMIT": "-5.25"}},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "absent": true},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
        ],
        "responses": [
          {"command": "READ ACCTDAT", "RESP": 13, "RESP2": 80},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  ", "fields": {"PA-ACCT-ID": "00000000001"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100000", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "       25.00", "CASHLIM": "-    5.25",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "        0.00", "CASHBAL": "     0.00", "APPRAMT": "     0.00 ", "DECLAMT": "     0.00 ",
            "PDATE01": "06/10/22", "PTIME01": "10:00:00", "PAPRV01": "A", "PAMT001": "        0.00",
            "ERRMSG": "Account:00000000001 not found in ACCT file. Resp:000000013 Reas:000000080     "
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Account:00000000001 not found in ACCT file. Resp:000000013 Reas:000000080     "}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Account:00000000001 not found in ACCT file. Resp:000000013 Reas:000000080     "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001", "CDEMO-CUST-ID": "000000001", "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 1, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:868-895",
        "app/cpy/CVACT01Y.cpy:4-9"
      ]
    },
    {
      "id": "account-system-error",
      "purpose": "ACCTDAT OTHER sets the error flag but continues customer and summary retrieval; the displayed system message loses the reason digits, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"ACCOUNT-RECORD": {}},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ID": "000000001"}}
        ],
        "responses": [
          {"command": "READ ACCTDAT", "RESP": 19, "RESP2": 42},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000001", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000",
            "ERRMSG": "Account:00000000001 System error while reading ACCT file. Resp:000000019 Reas:"
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Account:00000000001 System error while reading ACCT file. Resp:000000019 Reas:"}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Account:00000000001 System error while reading ACCT file. Resp:000000019 Reas:"}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001", "CDEMO-CUST-ID": "000000001", "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 0, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:896-910",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:692"
      ]
    },
    {
      "id": "customer-not-found-continues",
      "purpose": "CUSTDAT NOTFND does not set the error flag; a preserved customer buffer supplies display data while commarea customer identity remains from XREF, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"CUSTOMER-RECORD": {"CUST-ID": "000000002"}},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}},
          {"store": "CUSTDAT", "key": "000000001", "absent": true}
        ],
        "responses": [
          {"command": "READ CUSTDAT", "RESP": 13, "RESP2": 80},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "  ", "fields": {"PA-ACCT-ID": "00000000001"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "  ", "fields": {"PA-AUTHORIZATION-KEY": {"hex": "00001C000000001C"}, "PA-AUTH-ORIG-DATE": "220610", "PA-AUTH-ORIG-TIME": "100000", "PA-AUTH-RESP-CODE": "00"}},
          {"command": "GNP", "segment": "PAUTDTL1", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": true, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000002", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "        0.00", "CASHBAL": "     0.00", "APPRAMT": "     0.00 ", "DECLAMT": "     0.00 ",
            "PDATE01": "06/10/22", "PTIME01": "10:00:00", "PAPRV01": "A", "PAMT001": "        0.00",
            "ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080      "
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080      "}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080      "}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001", "CDEMO-CUST-ID": "000000001", "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 1, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        ",
          "CDEMO-CPVS-PAUKEY-PREV-PG(1)": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-PAUKEY-LAST": {"hex": "00001C000000001C"},
          "CDEMO-CPVS-AUTH-KEYS(1)": {"hex": "00001C000000001C"}
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:829-831",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:918-946"
      ]
    },
    {
      "id": "customer-system-error",
      "purpose": "CUSTDAT OTHER sets the error flag, continues summary retrieval, and displays only the first reason digit because ERRMSG is 78 bytes, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"CUSTOMER-RECORD": {"CUST-ID": "000000002"}},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ID": "00000000001"}}
        ],
        "responses": [
          {"command": "READ CUSTDAT", "RESP": 19, "RESP2": 42},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000002", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000",
            "ERRMSG": "Customer:000000001 System error while reading CUST file. Resp:000000019 Reas:0"
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Customer:000000001 System error while reading CUST file. Resp:000000019 Reas:0"}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Customer:000000001 System error while reading CUST file. Resp:000000019 Reas:0"}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001", "CDEMO-CUST-ID": "000000001", "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 0, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-807",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:947-961",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:692",
        "app/app-authorization-ims-db2-mq/cpy-bms/COPAU00.cpy:764"
      ]
    },
    {
      "id": "later-shorter-error-retains-earlier-message-tail",
      "purpose": "A customer NOTFND STRING overwrites only its own length, retaining the preceding account-system-error suffix in WS-MESSAGE, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-CPVS-NEXT-PAGE-FLG": "N"},
        "initial_record_buffers": {"ACCOUNT-RECORD": {}, "CUSTOMER-RECORD": {"CUST-ID": "000000002"}},
        "data": [
          {"store": "CXACAIX", "key": "00000000001", "fields": {"XREF-ACCT-ID": "00000000001", "XREF-CUST-ID": "000000001", "XREF-CARD-NUM": "4111111111111111"}},
          {"store": "CUSTDAT", "key": "000000001", "absent": true}
        ],
        "responses": [
          {"command": "READ ACCTDAT", "RESP": 19, "RESP2": 42},
          {"command": "READ CUSTDAT", "RESP": 13, "RESP2": 80},
          {"command": "SCHD", "DIBSTAT": "  "},
          {"command": "GU", "segment": "PAUTSUM0", "DIBSTAT": "GE"}
        ]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {"ACCTID": "00000000001"}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "input_enabled": {"SEL0001": false, "SEL0002": false, "SEL0003": false, "SEL0004": false, "SEL0005": false},
          "fields": {
            "CUSTID": "000000002", "ADDR001": ",                        ", "ADDR002": ",  ,                     ",
            "CREDLIM": "        0.00", "CASHLIM": "     0.00",
            "APPRCNT": "000", "DECLCNT": "000", "CREDBAL": "000000000000", "CASHBAL": "000000000", "APPRAMT": "0000000000", "DECLAMT": "0000000000",
            "ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080 Reas:"
          },
          "sends": [
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Account:00000000001 System error while reading ACCT file. Resp:000000019 Reas:"}},
            {"erase": true, "syncpoint_before": false, "fields": {"ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080 Reas:"}},
            {"erase": true, "syncpoint_before": true, "fields": {"ERRMSG": "Customer:000000001 not found in CUST file. Resp:000000013 Reas:000000080 Reas:"}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {
          "CDEMO-ACCT-ID": "00000000001", "CDEMO-CUST-ID": "000000001", "CDEMO-CARD-NUM": "4111111111111111",
          "CDEMO-CPVS-PAGE-NUM": 0, "CDEMO-CPVS-PAU-SEL-FLG": " ", "CDEMO-CPVS-PAU-SELECTED": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:186",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:753-755",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:896-910",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:933-946",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:692"
      ]
    },
    {
      "id": "receive-error-is-not-checked",
      "purpose": "A nonnormal RECEIVE response has no dedicated handling; validation uses the stipulated returned buffer, as the source does. Without that platform fixture, field contents are undetermined.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": 1, "CDEMO-ACCT-ID": "00000000001", "CDEMO-CPVS-PAGE-NUM": 2},
        "responses": [{"command": "RECEIVE COPAU0A", "RESP": 36, "RESP2": 0, "fields": {"ACCTID": "           "}}]
      },
      "when": {"aid": "ENTER", "map": "COPAU0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COPAU0A", "erase": true, "cursor": "ACCTID",
          "fields": {"ACCTID": "           ", "ERRMSG": "Please enter Acct Id...                                                       "}
        },
        "transfer": {"kind": "RETURN", "transid": "CPVS"},
        "commarea": {"CDEMO-CPVS-PAGE-NUM": 0},
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:222-234",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:264-271",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:342-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:712-721"
      ]
    }
  ]
}
```

None: every executable paragraph has a scenario. Unreachable portions remain:

- MAIN-PARA — `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:238`: SEND after successful PF3 XCTL cannot execute.
- RETURN-TO-PREV-SCREEN — `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:668-670`: COSGN00C fallback cannot execute because its only caller first assigns COMEN01C.
- POPULATE-AUTH-LIST — `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:603-604`: WHEN OTHER cannot execute; callers populate only indices 1–5.
- INITIALIZE-AUTH-DATA — `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:658-659`: WHEN OTHER cannot execute; the loop evaluates only indices 1–5.