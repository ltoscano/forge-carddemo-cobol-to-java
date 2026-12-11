Derived from source only. Platform copybooks `DFHAID` and `DFHBMSCA` are absent. Non-null COMMareas are full 218-byte areas; unspecified fields pass through unchanged.

Unless overridden, CICS commands succeed. For successful RECEIVE, `when.fields` and `given.receive.fields` specify returned data; other data fields contain spaces and control bytes contain LOW-VALUES. These are controlled fixtures. `\u0000` and `storage_hex` specify raw bytes.

Screen strings include literal padding; ERRMSG is 78 characters. `send_count` repeats the stated screen with the clock held fixed. Lookups use TRANSACT, dataset AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS, with READ UPDATE, LENGTH 350, KEYLENGTH 16. There are no file writes.

```json
{
  "program": "COTRN01C",
  "scenarios": [
    {
      "id": "no-commarea-sign-on",
      "purpose": "Start CT01 with EIBCALEN zero and transfer to sign-on; other uninitialized COMMarea bytes are platform dependent and omitted.",
      "label": "not verified by execution",
      "given": {"commarea": null},
      "when": {"aid": "ENTER", "map": "COTRN1A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COSGN00C", "commarea_length": 218},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:88-98",
        "app/cbl/COTRN01C.cbl:197-208"
      ]
    },
    {
      "id": "first-display-without-selection",
      "purpose": "Initialize a fresh view, without RECEIVE or file access.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "                ",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-USER-ID": "TEST0001"
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT01-TRN-SELECTED": "                ",
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-TO-PROGRAM": "COTRN01C",
            "CDEMO-USER-ID": "TEST0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "                ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                ",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-USER-ID": "TEST0001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98-109",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COTRN01.CPY:17-272"
      ]
    },
    {
      "id": "selected-record-found-on-entry",
      "purpose": "Fetch the incoming selection and send twice, as the source does; truncate long text and timestamps to map widths.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT01-TRNID-LAST": "0000000000000099",
          "CDEMO-CT01-PAGE-NUM": "00000002",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y"
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "0000000000000042",
            "fields": {
              "TRAN-ID": "0000000000000042",
              "TRAN-TYPE-CD": "01",
              "TRAN-CAT-CD": "0042",
              "TRAN-SOURCE": "POS       ",
              "TRAN-DESC": "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890",
              "TRAN-AMT": "+000001234.56",
              "TRAN-MERCHANT-ID": "000123456",
              "TRAN-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx",
              "TRAN-MERCHANT-CITY": "01234567890123456789012345678901234567890123456789",
              "TRAN-MERCHANT-ZIP": "12345-6789",
              "TRAN-CARD-NUM": "4000123412341234",
              "TRAN-ORIG-TS": "2022-06-09 23:59:58.123456",
              "TRAN-PROC-TS": "2022-06-10 00:00:01.654321"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
            "CDEMO-FROM-PROGRAM": "COTRN00C",
            "CDEMO-CT01-TRNID-FIRST": "0000000000000001",
            "CDEMO-CT01-TRNID-LAST": "0000000000000099",
            "CDEMO-CT01-PAGE-NUM": "00000002",
            "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
            "CDEMO-CT01-TRN-SEL-FLG": "Y"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "0000000000000042",
            "TRNID": "0000000000000042",
            "CARDNUM": "4000123412341234",
            "TTYPCD": "01",
            "TCATCD": "0042",
            "TRNSRC": "POS       ",
            "TDESC": "123456789012345678901234567890123456789012345678901234567890",
            "TRNAMT": "+00001234.56",
            "TORIGDT": "2022-06-09",
            "TPROCDT": "2022-06-10",
            "MID": "000123456",
            "MNAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcd",
            "MCITY": "0123456789012345678901234",
            "MZIP": "12345-6789",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT01-TRNID-LAST": "0000000000000099",
          "CDEMO-CT01-PAGE-NUM": "00000002",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98-109",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-282",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cpy/CVTRA05Y.cpy:4-18",
        "app/cpy-bms/COTRN01.CPY:55-138"
      ]
    },
    {
      "id": "selected-record-not-found-on-entry",
      "purpose": "A missing incoming selection sends the same error screen twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "9999999999999999"
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "9999999999999999",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT01-TRN-SELECTED": "9999999999999999"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "9999999999999999",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Transaction ID NOT found...                                                   "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "9999999999999999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98-109",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-288",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "selected-read-error-on-entry",
      "purpose": "An incoming selection with another READ error sends the lookup error twice, as the source does; numeric diagnostic formatting is platform dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "IOERR-ENTRY     "
        },
        "cics": {
          "READ": {
            "dataset": "TRANSACT",
            "response": "NOTOPEN",
            "resp": 19,
            "resp2": 60
          }
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT01-TRN-SELECTED": "IOERR-ENTRY     "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "IOERR-ENTRY     ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Unable to lookup Transaction...                                               "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "IOERR-ENTRY     "
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98-109",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-295",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "enter-space-id-keeps-received-details",
      "purpose": "Reject an all-space ID before clearing detail fields; resend the supplied detail bytes, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "receive": {
          "fields": {
            "TRNID": "OLD-TRANSACTION!",
            "CARDNUM": "4111111111111111",
            "TTYPCD": "99",
            "TCATCD": "9999",
            "TRNSRC": "OLD-SOURCE",
            "TDESC": "Old description                                             ",
            "TRNAMT": "+00000100.00",
            "TORIGDT": "2001-02-03",
            "TPROCDT": "2001-02-04",
            "MID": "987654321",
            "MNAME": "Old merchant                  ",
            "MCITY": "Old city                 ",
            "MZIP": "99999-9999"
          }
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "                "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "                ",
            "TRNID": "OLD-TRANSACTION!",
            "CARDNUM": "4111111111111111",
            "TTYPCD": "99",
            "TCATCD": "9999",
            "TRNSRC": "OLD-SOURCE",
            "TDESC": "Old description                                             ",
            "TRNAMT": "+00000100.00",
            "TORIGDT": "2001-02-03",
            "TPROCDT": "2001-02-04",
            "MID": "987654321",
            "MNAME": "Old merchant                  ",
            "MCITY": "Old city                 ",
            "MZIP": "99999-9999",
            "ERRMSG": "Tran ID can NOT be empty...                                                   "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:88-92",
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "enter-low-value-id-is-empty",
      "purpose": "Reject an all-LOW-VALUES ID before READ, even if the store contains that key; this avoids reaching its malformed numeric bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "fields": {
              "TRAN-ID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
              "TRAN-AMT": {"storage_hex": "0000000000000000000000"}
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "                ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Tran ID can NOT be empty...                                                   "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-174",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "enter-alphanumeric-id-negative-amount",
      "purpose": "Retain the ID's leading space and lowercase letters without numeric validation; display a negative amount with leading zeros.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": " abc-1          ",
            "fields": {
              "TRAN-ID": " abc-1          ",
              "TRAN-TYPE-CD": "RF",
              "TRAN-CAT-CD": "0007",
              "TRAN-SOURCE": "WEB       ",
              "TRAN-DESC": "Refund                                                                                              ",
              "TRAN-AMT": "-000000007.05",
              "TRAN-MERCHANT-ID": "000000123",
              "TRAN-MERCHANT-NAME": "SHOP                                              ",
              "TRAN-MERCHANT-CITY": "ROME                                              ",
              "TRAN-MERCHANT-ZIP": "00100     ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-09 23:59:58.123456",
              "TRAN-PROC-TS": "2022-06-10 00:00:01.654321"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": " abc-1          "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": " abc-1          ",
            "TRNID": " abc-1          ",
            "CARDNUM": "4000000000000001",
            "TTYPCD": "RF",
            "TCATCD": "0007",
            "TRNSRC": "WEB       ",
            "TDESC": "Refund                                                      ",
            "TRNAMT": "-00000007.05",
            "TORIGDT": "2022-06-09",
            "TPROCDT": "2022-06-10",
            "MID": "000000123",
            "MNAME": "SHOP                          ",
            "MCITY": "ROME                     ",
            "MZIP": "00100     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cpy/CVTRA05Y.cpy:4-17"
      ]
    },
    {
      "id": "enter-zero-and-unvalidated-dates",
      "purpose": "Display zero with a plus sign and copy the first ten timestamp bytes without date validation, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "ZERO            ",
            "fields": {
              "TRAN-ID": "ZERO            ",
              "TRAN-TYPE-CD": "  ",
              "TRAN-CAT-CD": "0000",
              "TRAN-SOURCE": "          ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": "+000000000.00",
              "TRAN-MERCHANT-ID": "000000000",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "                ",
              "TRAN-ORIG-TS": "not-a-date0000000000000000",
              "TRAN-PROC-TS": "abcdefghij1234567890123456"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "ZERO            "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "ZERO            ",
            "TRNID": "ZERO            ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "0000",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+00000000.00",
            "TORIGDT": "not-a-date",
            "TPROCDT": "abcdefghij",
            "MID": "000000000",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cpy/CVTRA05Y.cpy:10-17",
        "app/cpy-bms/COTRN01.CPY:97-114"
      ]
    },
    {
      "id": "enter-nine-integer-digit-amount",
      "purpose": "Drop the excess high-order integer digit when moving the record amount to the narrower edited picture, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "BIG             ",
            "fields": {
              "TRAN-ID": "BIG             ",
              "TRAN-TYPE-CD": "  ",
              "TRAN-CAT-CD": "0000",
              "TRAN-SOURCE": "          ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": "+123456789.01",
              "TRAN-MERCHANT-ID": "000000000",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "                ",
              "TRAN-ORIG-TS": "                          ",
              "TRAN-PROC-TS": "                          "
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "BIG             "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "BIG             ",
            "TRNID": "BIG             ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "0000",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+23456789.01",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "000000000",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cpy/CVTRA05Y.cpy:10",
        "app/cpy-bms/COTRN01.CPY:97-102"
      ]
    },
    {
      "id": "enter-record-not-found-clears-details",
      "purpose": "Clear every detail field before an unsuccessful lookup and retain the requested ID.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "receive": {
          "fields": {
            "TRNID": "OLD-TRANSACTION!",
            "CARDNUM": "4111111111111111",
            "TTYPCD": "99",
            "TCATCD": "9999",
            "TRNSRC": "OLD-SOURCE",
            "TDESC": "Old description                                             ",
            "TRNAMT": "+00000100.00",
            "TORIGDT": "2001-02-03",
            "TPROCDT": "2001-02-04",
            "MID": "987654321",
            "MNAME": "Old merchant                  ",
            "MCITY": "Old city                 ",
            "MZIP": "99999-9999"
          }
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "missing         ",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "missing         "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "missing         ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Transaction ID NOT found...                                                   "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-288",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "enter-read-other-response",
      "purpose": "Any READ response other than NORMAL or NOTFND clears details, shows the lookup error, and logs RESP/REAS; numeric DISPLAY formatting is platform dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "receive": {
          "fields": {
            "TRNID": "OLD-TRANSACTION!",
            "CARDNUM": "4111111111111111",
            "TTYPCD": "99",
            "TCATCD": "9999",
            "TRNSRC": "OLD-SOURCE",
            "TDESC": "Old description                                             ",
            "TRNAMT": "+00000100.00",
            "TORIGDT": "2001-02-03",
            "TPROCDT": "2001-02-04",
            "MID": "987654321",
            "MNAME": "Old merchant                  ",
            "MCITY": "Old city                 ",
            "MZIP": "99999-9999"
          }
        },
        "cics": {
          "READ": {
            "dataset": "TRANSACT",
            "response": "IOERR",
            "resp": 17,
            "resp2": 42
          }
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "IOERR-KEY       "}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "IOERR-KEY       ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Unable to lookup Transaction...                                               "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-295",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "pf3-without-caller-opens-menu",
      "purpose": "Default PF3 to COMEN01C and retain CDEMO-TO-TRANID, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-TO-PROGRAM": "COTRN01C"
        }
      },
      "when": {"aid": "PF3", "map": "COTRN1A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-TO-PROGRAM": "COMEN01C"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98",
        "app/cbl/COTRN01C.cbl:110-122",
        "app/cbl/COTRN01C.cbl:197-208",
        "app/cbl/COTRN01C.cbl:230-238",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf3-returns-to-saved-caller",
      "purpose": "Transfer to the saved caller with the complete COMMarea, changing only destination, source program/transaction, and context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-USER-ID": "TEST0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ADA                      ",
          "CDEMO-CUST-MNAME": "M                        ",
          "CDEMO-CUST-LNAME": "LOVELACE                 ",
          "CDEMO-ACCT-ID": "00000001234",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000123412341234",
          "CDEMO-LAST-MAP": "PREV001",
          "CDEMO-LAST-MAPSET": "SET0001",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT01-TRNID-LAST": "0000000000000099",
          "CDEMO-CT01-PAGE-NUM": "00000002",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y"
        }
      },
      "when": {"aid": "PF3", "map": "COTRN1A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN00C", "commarea_length": 218},
        "commarea": {
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-TO-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "TEST0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ADA                      ",
          "CDEMO-CUST-MNAME": "M                        ",
          "CDEMO-CUST-LNAME": "LOVELACE                 ",
          "CDEMO-ACCT-ID": "00000001234",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000123412341234",
          "CDEMO-LAST-MAP": "PREV001",
          "CDEMO-LAST-MAPSET": "SET0001",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT01-TRNID-LAST": "0000000000000099",
          "CDEMO-CT01-PAGE-NUM": "00000002",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:53-61",
        "app/cbl/COTRN01C.cbl:98",
        "app/cbl/COTRN01C.cbl:110-122",
        "app/cbl/COTRN01C.cbl:197-208",
        "app/cbl/COTRN01C.cbl:230-238",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf3-low-value-caller-opens-menu",
      "purpose": "Treat an all-LOW-VALUES caller as absent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                ",
          "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        }
      },
      "when": {"aid": "PF3", "map": "COTRN1A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "                ",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-FROM-TRANID": "CT01"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-122",
        "app/cbl/COTRN01C.cbl:197-208"
      ]
    },
    {
      "id": "pf5-browse-despite-receive-error",
      "purpose": "Ignore RECEIVE's MAPFAIL response and still transfer to the transaction browser, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-CT01-PAGE-NUM": "00000003"
        },
        "cics": {
          "RECEIVE": {
            "response": "MAPFAIL",
            "resp2": 0,
            "buffer": "platform-dependent"
          }
        }
      },
      "when": {"aid": "PF5", "map": "COTRN1A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN00C", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-PROGRAM": "COTRN00C",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-FROM-TRANID": "CT01"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-127",
        "app/cbl/COTRN01C.cbl:197-208",
        "app/cbl/COTRN01C.cbl:230-238"
      ]
    },
    {
      "id": "pf4-clears-map-but-retains-selection",
      "purpose": "Clear the input, details, and message while preserving the COMMarea selection and paging state, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-PAGE-NUM": "00000003"
        },
        "receive": {
          "fields": {
            "TRNID": "OLD-TRANSACTION!",
            "CARDNUM": "4111111111111111",
            "TTYPCD": "99",
            "TCATCD": "9999",
            "TRNSRC": "OLD-SOURCE",
            "TDESC": "Old description                                             ",
            "TRNAMT": "+00000100.00",
            "TORIGDT": "2001-02-03",
            "TPROCDT": "2001-02-04",
            "MID": "987654321",
            "MNAME": "Old merchant                  ",
            "MCITY": "Old city                 ",
            "MZIP": "99999-9999",
            "ERRMSG": "Old error                                                                     "
          }
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "PF4",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "0000000000000042"}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "                ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000042",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-PAGE-NUM": "00000003"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:88-92",
        "app/cbl/COTRN01C.cbl:110-124",
        "app/cbl/COTRN01C.cbl:301-326",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139"
      ]
    },
    {
      "id": "clear-is-an-invalid-key",
      "purpose": "CLEAR takes the unsupported-key branch even after MAPFAIL, as the source does; other map data and cursor are platform dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "cics": {
          "RECEIVE": {
            "response": "MAPFAIL",
            "resp2": 0,
            "buffer": "platform-dependent"
          }
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {"aid": "CLEAR", "map": "COTRN1A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-132",
        "app/cbl/COTRN01C.cbl:230-238",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/COTRN01.CPY:267-272"
      ]
    },
    {
      "id": "non-reentry-context-ignores-aid",
      "purpose": "Any context other than 1 is a fresh entry; an all-LOW-VALUES selection skips lookup, and PF3 is ignored, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "2",
          "CDEMO-CT01-TRN-SELECTED": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "clock": "2022-06-10 10:11:12"
      },
      "when": {"aid": "PF3", "map": "COTRN1A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:11:12",
            "TRNIDIN": "                ",
            "TRNID": "                ",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "            ",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CT01", "commarea_length": 218},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:98-109",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cpy/COCOM01Y.cpy:29-31"
      ]
    },
    {
      "id": "record-has-invalid-amount-bytes",
      "purpose": "Read invalid zoned-decimal amount bytes without validation, as the source does; numeric-conversion behavior, subsequent screen, COMMarea return, and exit are platform dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data": [
          {
            "store": "TRANSACT",
            "dataset": "AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS",
            "key": "BAD-AMOUNT      ",
            "fields": {
              "TRAN-ID": "BAD-AMOUNT      ",
              "TRAN-TYPE-CD": "  ",
              "TRAN-CAT-CD": "0000",
              "TRAN-SOURCE": "          ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": {"storage_hex": "0000000000000000000000"},
              "TRAN-MERCHANT-ID": "000000000",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "                ",
              "TRAN-ORIG-TS": "                          ",
              "TRAN-PROC-TS": "                          "
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:11:12"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {"TRNIDIN": "BAD-AMOUNT      "}
      },
      "then": {"data_changes": []},
      "evidence": [
        "app/cbl/COTRN01C.cbl:146-177",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cpy/CVTRA05Y.cpy:10"
      ]
    }
  ]
}
```

- No entirely uncovered paragraphs. RETURN-TO-PREV-SCREEN’s fallback at app/cbl/COTRN01C.cbl:199-200 is unreachable from MAIN-PARA: every caller supplies a nonblank destination before performing it.