These are source-derived scenarios; no execution was possible. `DFHAID` and `DFHBMSCA` are platform copybooks absent from the tree. Platform abend codes and uninitialized commarea bytes are omitted where indeterminate.

Non-null commareas are full-length; unspecified fields contain spaces or numeric zeros and remain unchanged. RECEIVE fixtures supply space-padded stimulus fields over a blank buffer, with `receive_buffer` overriding specified fields. Responses are NORMAL unless specified. Screen values represent visible characters; BMS LOW-VALUES appear blank. `TRANSACT` denotes `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS`. All scenarios expect no persistent data changes, despite READ UPDATE.

```json
{
  "program": "COTRN01C",
  "scenarios": [
    {
      "id": "no-commarea-transfers-to-sign-on",
      "purpose": "Transfer directly to sign-on when EIBCALEN is zero; unspecified uninitialized commarea bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null
      },
      "when": {
        "link": {
          "commarea": null
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C"
        },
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
      "id": "initial-entry-without-selection",
      "purpose": "Display an empty transaction screen and set reentry context without reading TRANSACT.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-CT01-TRN-SELECTED": "                "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:94-109",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-225",
        "app/cbl/COTRN01C.cbl:243-262",
        "app/cpy/COCOM01Y.cpy:29-31",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COTRN01.CPY:145-272"
      ]
    },
    {
      "id": "initial-selection-found-and-sent-twice",
      "purpose": "Fetch the selected ID regardless of its selection flag, truncate long display fields, and send the same populated screen twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SEL-FLG": "N",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000001",
            "absent": false,
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "01",
              "TRAN-CAT-CD": "0042",
              "TRAN-SOURCE": "WEB       ",
              "TRAN-DESC": "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890",
              "TRAN-AMT": "+000000123.45",
              "TRAN-MERCHANT-ID": "000012345",
              "TRAN-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890abcdefghijklmn",
              "TRAN-MERCHANT-CITY": "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWX",
              "TRAN-MERCHANT-ZIP": "00100     ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2022-06-09 23:59:58.123456",
              "TRAN-PROC-TS": "2022-06-10 09:30:00.654321"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COTRN00C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-CT01-PAGE-NUM": "00000003",
            "CDEMO-CT01-TRN-SEL-FLG": "N",
            "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000000001",
            "TRNID": "0000000000000001",
            "CARDNUM": "4000000000000001",
            "TTYPCD": "01",
            "TCATCD": "0042",
            "TRNSRC": "WEB       ",
            "TDESC": "123456789012345678901234567890123456789012345678901234567890",
            "TRNAMT": "+00000123.45",
            "TORIGDT": "2022-06-09",
            "TPROCDT": "2022-06-10",
            "MID": "000012345",
            "MNAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234",
            "MCITY": "abcdefghijklmnopqrstuvwxy",
            "MZIP": "00100     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SEL-FLG": "N",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:99-109",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CVTRA05Y.cpy:4-18",
        "app/cpy-bms/COTRN01.CPY:55-144",
        "app/cpy/COTTL01Y.cpy:17-22"
      ]
    },
    {
      "id": "initial-selection-not-found-sends-twice",
      "purpose": "Show the selected-ID NOTFND error twice on initial entry, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-CT01-TRN-SELECTED": "0000000000009999"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000009999",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COTRN00C",
            "CDEMO-CT01-TRN-SELECTED": "0000000000009999"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000009999",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-CT01-TRN-SELECTED": "0000000000009999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:99-109",
        "app/cbl/COTRN01C.cbl:158-192",
        "app/cbl/COTRN01C.cbl:283-288",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "initial-selection-read-error-sends-twice",
      "purpose": "For an initial selected-ID READ response other than NORMAL or NOTFND, display one diagnostic and send the error screen twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
        },
        "cics_responses": {
          "READ TRANSACT": {
            "RESP": 17,
            "RESP2": 42
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 2,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000000001",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000001"
        },
        "output_contains": [
          "RESP:+000000017REAS:+000000042"
        ],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:43-44",
        "app/cbl/COTRN01C.cbl:99-109",
        "app/cbl/COTRN01C.cbl:158-192",
        "app/cbl/COTRN01C.cbl:269-296",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "enter-spaces-retains-received-details",
      "purpose": "Reject a space-only ID before clearing details, retaining existing received detail bytes as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "receive_buffer": {
          "TRNID": "0000000000000009",
          "CARDNUM": "4000000000000009",
          "TRNAMT": "+00000009.99"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "                "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "                ",
            "TRNID": "0000000000000009",
            "CARDNUM": "4000000000000009",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+00000009.99",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:88-92",
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-176",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "enter-low-values-is-empty",
      "purpose": "Treat sixteen LOW-VALUES as an empty ID without attempting a file lookup.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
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
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-176",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "enter-found-negative-amount",
      "purpose": "Display a negative amount with an explicit minus sign and leading zeros without changing the commarea selection.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000002",
            "absent": false,
            "fields": {
              "TRAN-ID": "0000000000000002",
              "TRAN-TYPE-CD": "02",
              "TRAN-CAT-CD": "0007",
              "TRAN-SOURCE": "WEB       ",
              "TRAN-DESC": "Description                                                                                         ",
              "TRAN-AMT": "-000000123.45",
              "TRAN-MERCHANT-ID": "000000007",
              "TRAN-MERCHANT-NAME": "Merchant                                          ",
              "TRAN-MERCHANT-CITY": "Rome                                              ",
              "TRAN-MERCHANT-ZIP": "00100     ",
              "TRAN-CARD-NUM": "4000000000000002",
              "TRAN-ORIG-TS": "2022-06-08 01:02:03.000000",
              "TRAN-PROC-TS": "2022-06-09 04:05:06.000000"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000002"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000000002",
            "TRNID": "0000000000000002",
            "CARDNUM": "4000000000000002",
            "TTYPCD": "02",
            "TCATCD": "0007",
            "TRNSRC": "WEB       ",
            "TDESC": "Description                                                 ",
            "TRNAMT": "-00000123.45",
            "TORIGDT": "2022-06-08",
            "TPROCDT": "2022-06-09",
            "MID": "000000007",
            "MNAME": "Merchant                      ",
            "MCITY": "Rome                     ",
            "MZIP": "00100     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:110-114",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CVTRA05Y.cpy:4-17",
        "app/cpy-bms/COTRN01.CPY:55-144"
      ]
    },
    {
      "id": "enter-alphabetic-id-and-zero-amount",
      "purpose": "Accept an alphabetic space-padded ID without numeric validation and display zero with a plus sign.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "ABC             ",
            "absent": false,
            "fields": {
              "TRAN-ID": "ABC             ",
              "TRAN-TYPE-CD": "00",
              "TRAN-CAT-CD": "0000",
              "TRAN-SOURCE": "          ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": "+000000000.00",
              "TRAN-MERCHANT-ID": "000000000",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "                ",
              "TRAN-ORIG-TS": "                          ",
              "TRAN-PROC-TS": "                          "
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "ABC             "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "ABC             ",
            "TRNID": "ABC             ",
            "CARDNUM": "                ",
            "TTYPCD": "00",
            "TCATCD": "0000",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+00000000.00",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:146-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CVTRA05Y.cpy:5-17",
        "app/cpy-bms/COTRN01.CPY:55-144"
      ]
    },
    {
      "id": "amount-loses-high-order-integer-digit",
      "purpose": "Truncate the ninth integer digit when moving the amount to the eight-digit edited picture, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000003",
            "absent": false,
            "fields": {
              "TRAN-ID": "0000000000000003",
              "TRAN-TYPE-CD": "01",
              "TRAN-CAT-CD": "0001",
              "TRAN-SOURCE": "          ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": "+123456789.12",
              "TRAN-MERCHANT-ID": "000000001",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "4000000000000003",
              "TRAN-ORIG-TS": "2022-06-09 00:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 00:00:00.000000"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000003"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000000003",
            "TRNID": "0000000000000003",
            "CARDNUM": "4000000000000003",
            "TTYPCD": "01",
            "TCATCD": "0001",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+23456789.12",
            "TORIGDT": "2022-06-09",
            "TPROCDT": "2022-06-10",
            "MID": "000000001",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:154-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CVTRA05Y.cpy:10",
        "app/cpy-bms/COTRN01.CPY:97-102"
      ]
    },
    {
      "id": "enter-not-found-clears-details",
      "purpose": "Clear received transaction details before the lookup and show NOTFND while retaining the requested ID.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "receive_buffer": {
          "TRNID": "0000000000000009",
          "CARDNUM": "4000000000000009",
          "TTYPCD": "09",
          "TCATCD": "0009",
          "TRNSRC": "OLD       ",
          "TDESC": "Old description",
          "TRNAMT": "+00000009.99",
          "TORIGDT": "2022-01-01",
          "TPROCDT": "2022-01-02",
          "MID": "000000009",
          "MNAME": "Old merchant",
          "MCITY": "Old city",
          "MZIP": "99999     "
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "MISSING         ",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "MISSING         "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "MISSING         ",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:146-176",
        "app/cbl/COTRN01C.cbl:269-288",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "enter-read-error-clears-details",
      "purpose": "For any READ response other than NORMAL or NOTFND, clear details, display the supplied response diagnostic, and show the lookup error.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "receive_buffer": {
          "TRNID": "0000000000000009",
          "TRNAMT": "+00000009.99"
        },
        "cics_responses": {
          "READ TRANSACT": {
            "RESP": 17,
            "RESP2": 42
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000001"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "0000000000000001",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "output_contains": [
          "RESP:+000000017REAS:+000000042"
        ],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:43-44",
        "app/cbl/COTRN01C.cbl:154-176",
        "app/cbl/COTRN01C.cbl:269-296",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy-bms/COTRN01.CPY:272"
      ]
    },
    {
      "id": "pf3-with-blank-caller",
      "purpose": "Default PF3 to COMEN01C and pass the commarea with caller metadata replaced and context reset.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-TO-PROGRAM": "STALEPGM",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000001"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COMEN01C"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-122",
        "app/cbl/COTRN01C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cbl/COTRN01C.cbl:53-61"
      ]
    },
    {
      "id": "pf3-with-low-values-caller",
      "purpose": "Treat a LOW-VALUES caller program as absent and transfer to COMEN01C.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "CDEMO-USER-ID": "USER0001"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COTRN1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COMEN01C"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:115-122",
        "app/cbl/COTRN01C.cbl:197-208"
      ]
    },
    {
      "id": "pf3-returns-to-recorded-caller",
      "purpose": "Use the recorded caller as PF3 destination before overwriting the caller fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000100",
          "CDEMO-CT01-TRNID-LAST": "0000000000000109",
          "CDEMO-CT01-PAGE-NUM": "00000010",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000105"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COTRN1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRN00C"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-TRNID-FIRST": "0000000000000100",
          "CDEMO-CT01-TRNID-LAST": "0000000000000109",
          "CDEMO-CT01-PAGE-NUM": "00000010",
          "CDEMO-CT01-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000105"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:53-61",
        "app/cbl/COTRN01C.cbl:115-122",
        "app/cbl/COTRN01C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf5-transfers-to-browse",
      "purpose": "Transfer to COTRN00C regardless of caller or typed transaction ID, preserving selection and paging information.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        }
      },
      "when": {
        "aid": "PF5",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000001"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRN00C"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CT01",
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-TO-TRANID": "KEEP",
          "CDEMO-TO-PROGRAM": "COTRN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-127",
        "app/cbl/COTRN01C.cbl:197-208"
      ]
    },
    {
      "id": "pf4-clears-screen-despite-receive-error",
      "purpose": "Ignore the RECEIVE response, clear all transaction fields and the message, but retain commarea selection and paging as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "receive_buffer": {
          "TRNID": "0000000000000009",
          "CARDNUM": "4000000000000009",
          "TTYPCD": "09",
          "TCATCD": "0009",
          "TRNSRC": "OLD       ",
          "TDESC": "Old description",
          "TRNAMT": "+00000009.99",
          "TORIGDT": "2022-01-01",
          "TPROCDT": "2022-01-02",
          "MID": "000000009",
          "MNAME": "Old merchant",
          "MCITY": "Old city",
          "MZIP": "99999     ",
          "ERRMSG": "Old error"
        },
        "cics_responses": {
          "RECEIVE COTRN1A": {
            "RESP": "MAPFAIL",
            "RESP2": 0
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000001"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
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
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT01-PAGE-NUM": "00000003",
          "CDEMO-CT01-TRN-SEL-FLG": "Y",
          "CDEMO-CT01-TRN-SELECTED": "0000000000000009"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-124",
        "app/cbl/COTRN01C.cbl:230-238",
        "app/cbl/COTRN01C.cbl:301-326",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262"
      ]
    },
    {
      "id": "unsupported-pf1-displays-invalid-key",
      "purpose": "Show the exact invalid-key message without validating the ID or clearing received details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "receive_buffer": {
          "TRNID": "0000000000000009",
          "TRNAMT": "+00000009.99",
          "ERRMSG": "Old error"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "                "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "TRNIDIN": "                ",
            "TRNID": "0000000000000009",
            "CARDNUM": "                ",
            "TTYPCD": "  ",
            "TCATCD": "    ",
            "TRNSRC": "          ",
            "TDESC": "                                                            ",
            "TRNAMT": "+00000009.99",
            "TORIGDT": "          ",
            "TPROCDT": "          ",
            "MID": "         ",
            "MNAME": "                              ",
            "MCITY": "                         ",
            "MZIP": "          ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:88-92",
        "app/cbl/COTRN01C.cbl:110-132",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/COTRN01.CPY:272",
        "app/bms/COTRN01.bms:85-90"
      ]
    },
    {
      "id": "clear-key-is-unsupported-even-after-mapfail",
      "purpose": "Treat CLEAR as an invalid key rather than PF4 clearing, ignoring MAPFAIL as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics_responses": {
          "RECEIVE COTRN1A": {
            "RESP": "MAPFAIL",
            "RESP2": 0
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "CLEAR",
        "map": "COTRN1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COTRN1A",
          "mapset": "COTRN01",
          "send_count": 1,
          "fields": {
            "TRNNAME": "CT01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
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
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "TRNIDIN"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:110-132",
        "app/cbl/COTRN01C.cbl:230-238",
        "app/cbl/COTRN01C.cbl:136-139",
        "app/cbl/COTRN01C.cbl:213-262",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/COTRN01.CPY:272",
        "app/bms/COTRN01.bms:85-90"
      ]
    },
    {
      "id": "record-has-invalid-amount-bytes",
      "purpose": "On the explicitly specified trapping runtime, let invalid amount bytes cause an uncaught numeric-data exception, as the source does; the platform abend code is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "runtime": {
          "invalid-display-numeric-move": "Raises a numeric-data exception at MOVE TRAN-AMT TO WS-TRAN-AMT; the exception terminates the task."
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000004",
            "absent": false,
            "fields": {
              "TRAN-ID": "0000000000000004",
              "TRAN-TYPE-CD": "01",
              "TRAN-CAT-CD": "0001",
              "TRAN-SOURCE": "WEB       ",
              "TRAN-DESC": "                                                                                                    ",
              "TRAN-AMT": {
                "bytes_hex": "E7E7E7E7E7E7E7E7E7E7E7",
                "encoding": "cp037"
              },
              "TRAN-MERCHANT-ID": "000000001",
              "TRAN-MERCHANT-NAME": "                                                  ",
              "TRAN-MERCHANT-CITY": "                                                  ",
              "TRAN-MERCHANT-ZIP": "          ",
              "TRAN-CARD-NUM": "4000000000000004",
              "TRAN-ORIG-TS": "2022-06-09 00:00:00.000000",
              "TRAN-PROC-TS": "2022-06-10 00:00:00.000000"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN1A",
        "fields": {
          "TRNIDIN": "0000000000000004"
        }
      },
      "then": {
        "exit": {
          "kind": "abnormal",
          "reason": "numeric-data exception",
          "screen_sent": false,
          "return_issued": false
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN01C.cbl:49",
        "app/cbl/COTRN01C.cbl:146-177",
        "app/cbl/COTRN01C.cbl:178-192",
        "app/cbl/COTRN01C.cbl:269-282",
        "app/cpy/CVTRA05Y.cpy:10"
      ]
    }
  ]
}
```

None. Every paragraph is covered; the fallback at `app/cbl/COTRN01C.cbl:199-200` is unreachable through the supplied entry flow because every caller of `RETURN-TO-PREV-SCREEN` first assigns a nonblank destination.