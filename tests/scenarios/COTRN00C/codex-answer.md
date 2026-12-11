These scenarios are derived from source, not execution. No files were modified. `DFHAID` and `DFHBMSCA` are unavailable under `legacy/`; AIDs are therefore named symbolically.

Fixture conventions: non-null commareas have the full expected length; unspecified fields contain spaces or numeric zeros. Unlisted commarea fields remain unchanged. Received map fields come from `given.screen`, overlaid by `when.fields`; remaining fields contain spaces. Every data entry supplies `TRAN-ID` from its key and, unless overridden, `TRAN-DESC="ABCDEFGHIJKLMNOPQRSTUVWXYZ"`, `TRAN-AMT="+000000001.00"`, and `TRAN-ORIG-TS="2022-06-09 01:02:03.123456"`. `TRANSACT` denotes `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS`.

Platform fixtures return NORMAL unless overridden: STARTBR positions at the search key or first greater fixture key; the first directional read includes the positioned record; reads beyond the fixture return ENDFILE; ENDBR succeeds. These are explicit test assumptions, including ENDBR succeeding after STARTBR NOTFND. `file_responses` overrides individual command calls.

Every SEND uses mapset `COTRN00`, cursor `TRNIDIN`, and the fixed-clock header: `TRNNAME="CT00"`, `PGMNAME="COTRN00C"`, `TITLE01="      AWS Mainframe Modernization       "`, `TITLE02="              CardDemo                  "`, `CURDATE="06/10/22"`, `CURTIME="10:00:00"`. Unlisted screen fields retain received values; ERRMSG defaults to 78 spaces. Freshly populated pages have blank unused row-data fields. `earlier_sends` lists ordered differences from the final SEND. Escaped nulls describe outgoing map bytes; terminal rendering and compiler-dependent diagnostic number formatting are omitted.

```json
{
  "program": "COTRN00C",
  "scenarios": [
    {
      "id": "no-commarea-transfers-to-sign-on",
      "purpose": "A direct CT00 entry transfers to sign-on; unspecified initial commarea bytes are omitted because the source does not establish them.",
      "label": "not verified by execution",
      "given": {
        "commarea": null
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C"
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:97-109",
        "app/cbl/COTRN00C.cbl:510-521"
      ]
    },
    {
      "id": "first-entry-builds-ten-rows-and-probes-next-page",
      "purpose": "Initial entry clears stale selection, formats amounts and dates, truncates descriptions and excess amount digits, and sends the completed page twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-PAGE-NUM": "00000007",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "EIBAID": "ENTER"
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000001",
            "fields": {
              "TRAN-AMT": "+000000123.45",
              "TRAN-DESC": "ABCDEFGHIJKLMNOPQRSTUVWXYZmore text"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000002",
            "fields": {
              "TRAN-AMT": "-000000012.34"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000003",
            "fields": {
              "TRAN-AMT": "+000000000.00"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000004",
            "fields": {
              "TRAN-AMT": "+123456789.01"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000005",
            "fields": {
              "TRAN-DESC": "Short"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000006",
            "fields": {
              "TRAN-ORIG-TS": "20AB-99-88 25:61:62.123456"
            }
          },
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"},
          {"store": "TRANSACT", "key": "0000000000000011"}
        ]
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT00-PAGE-NUM": "00000007",
            "CDEMO-CT00-NEXT-PAGE-FLG": "N",
            "CDEMO-CT00-TRN-SEL-FLG": "S",
            "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000123.45",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "-00000012.34",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000000.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+23456789.01",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "Short                     ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "99/88/AB",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00"
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:111-116",
        "app/cbl/COTRN00C.cbl:179-229",
        "app/cbl/COTRN00C.cbl:279-328",
        "app/cbl/COTRN00C.cbl:381-442",
        "app/cbl/COTRN00C.cbl:450-502",
        "app/cbl/COTRN00C.cbl:527-586",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-55",
        "app/cpy/CVTRA05Y.cpy:5-17",
        "app/cpy-bms/COTRN00.CPY:373-728"
      ]
    },
    {
      "id": "initial-entry-ignores-pf3-dispatch",
      "purpose": "Context zero processes ENTER even when EIBAID is PF3; a lookup error is sent twice and untouched map bytes remain LOW-VALUES, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRN01C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "EIBAID": "PF3",
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "IOERR"}
          ]
        }
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-PROGRAM": "COTRN01C",
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CT00-NEXT-PAGE-FLG": "N"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "TRNIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:111-124",
        "app/cbl/COTRN00C.cbl:206-229",
        "app/cbl/COTRN00C.cbl:281-283",
        "app/cbl/COTRN00C.cbl:612-618"
      ]
    },
    {
      "id": "numeric-search-includes-found-record-and-clears-old-rows",
      "purpose": "A found search key starts row one; a short page clears old row data but leaves the old last-ID marker, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-LAST": "0000000000000099",
          "CDEMO-CT00-TRN-SEL-FLG": "Q",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "PAGENUM": "00000002",
          "TRNID10": "0000000000000099",
          "TDATE10": "01/01/01",
          "TDESC10": "Old description           ",
          "TAMT010": "+00000099.00"
        },
        "data": [
          {"store": "TRANSACT", "key": "0000000000000020"}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "0000000000000020"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "0000000000000020"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000020",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID10": "                ",
            "TDATE10": "        ",
            "TDESC10": "                          ",
            "TAMT010": "            ",
            "ERRMSG": "You have reached the bottom of the page...                                    "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000020",
          "CDEMO-CT00-TRNID-LAST": "0000000000000099",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:179-225",
        "app/cbl/COTRN00C.cbl:285-326",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:450-502",
        "app/cbl/COTRN00C.cbl:639-645"
      ]
    },
    {
      "id": "blank-search-with-immediate-endfile",
      "purpose": "Blank search uses a LOW-VALUES browse key; immediate ENDFILE clears row data, leaves both ID markers stale, and returns page zero, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "PAGENUM": "00000002",
          "TRNID01": "0000000000000011"
        },
        "data": [],
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NORMAL"},
            {"command": "READNEXT", "call": 1, "response": "ENDFILE"}
          ]
        }
      },
      "when": {"aid": "ENTER", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002"}}
          ],
          "fields": {
            "PAGENUM": "00000000",
            "TRNIDIN": "                ",
            "TRNID01": "                ",
            "ERRMSG": "You have reached the bottom of the page...                                    "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:206-225",
        "app/cbl/COTRN00C.cbl:289-326",
        "app/cbl/COTRN00C.cbl:450-457",
        "app/cbl/COTRN00C.cbl:639-645"
      ]
    },
    {
      "id": "search-startbr-not-found-preserves-old-rows",
      "purpose": "STARTBR NOTFND displays a top-of-page message, preserves old rows and markers, still ends the browse, and sends page zero, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "PAGENUM": "00000002",
          "TRNID01": "0000000000000011"
        },
        "data": [
          {"store": "TRANSACT", "key": "9999999999999999", "absent": true}
        ],
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NOTFND"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "9999999999999999"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "9999999999999999"}}
          ],
          "fields": {
            "PAGENUM": "00000000",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "You are at the top of the page...                                             "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:209-225",
        "app/cbl/COTRN00C.cbl:281-326",
        "app/cbl/COTRN00C.cbl:605-611",
        "app/cbl/COTRN00C.cbl:692-696"
      ]
    },
    {
      "id": "search-startbr-error",
      "purpose": "A non-NORMAL, non-NOTFND STARTBR response stops browsing and preserves the search text; diagnostic number formatting is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002", "TRNID01": "0000000000000011"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "IOERR"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "0000000000000020"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "0000000000000020",
            "TRNID01": "0000000000000011",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:209-229",
        "app/cbl/COTRN00C.cbl:281-283",
        "app/cbl/COTRN00C.cbl:612-618"
      ]
    },
    {
      "id": "short-digit-search-is-not-numeric",
      "purpose": "Digits followed by spaces fail the full-field NUMERIC test; STARTBR still executes, but no read or ENDBR follows its NORMAL response, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NORMAL"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "123             "}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "123             ",
            "ERRMSG": "Tran ID must be Numeric ...                                                   "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:206-229",
        "app/cbl/COTRN00C.cbl:281-283",
        "app/cpy-bms/COTRN00.CPY:61-66"
      ]
    },
    {
      "id": "numeric-error-overwritten-by-startbr-not-found",
      "purpose": "After numeric validation sends its error, STARTBR NOTFND replaces the visible message; browsing remains blocked by the existing error flag, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NOTFND"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "BAD             "}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"ERRMSG": "Tran ID must be Numeric ...                                                   "}}
          ],
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "BAD             ",
            "ERRMSG": "You are at the top of the page...                                             "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:212-229",
        "app/cbl/COTRN00C.cbl:281-283",
        "app/cbl/COTRN00C.cbl:605-611"
      ]
    },
    {
      "id": "invalid-first-selection-wins-and-browsing-continues",
      "purpose": "The first nonblank selection wins over a later S; invalid selection neither stops browsing nor clears selection fields, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"},
          {"store": "TRANSACT", "key": "0000000000000005"},
          {"store": "TRANSACT", "key": "0000000000000006"},
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"},
          {"store": "TRANSACT", "key": "0000000000000011"}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {
          "TRNIDIN": "0000000000000001",
          "SEL0001": "X",
          "TRNID01": "0000000000000091",
          "SEL0002": "S",
          "TRNID02": "0000000000000092"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "SEL0001": "X",
            "SEL0002": "S",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "Invalid selection. Valid value is S                                           "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010",
          "CDEMO-CT00-TRN-SEL-FLG": "X",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000091"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:148-154",
        "app/cbl/COTRN00C.cbl:183-225",
        "app/cbl/COTRN00C.cbl:279-328",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:450-502"
      ]
    },
    {
      "id": "numeric-validation-replaces-unsent-selection-error",
      "purpose": "Invalid selection followed by invalid search shows only the numeric message because the selection-error SEND is commented out, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NORMAL"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {
          "SEL0008": "X",
          "TRNID08": "0000000000000098",
          "TRNIDIN": "BAD             "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "SEL0008": "X",
            "TRNID08": "0000000000000098",
            "TRNIDIN": "BAD             ",
            "ERRMSG": "Tran ID must be Numeric ...                                                   "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-TRN-SEL-FLG": "X",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000098"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:170-172",
        "app/cbl/COTRN00C.cbl:196-225",
        "app/cbl/COTRN00C.cbl:281-283"
      ]
    },
    {
      "id": "selection-with-empty-id-blocks-later-selection",
      "purpose": "An S on an empty first row prevents a later valid selection from being considered and falls through to search validation, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NORMAL"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {
          "SEL0001": "S",
          "TRNID01": "                ",
          "SEL0002": "S",
          "TRNID02": "0000000000000092",
          "TRNIDIN": "BAD             "
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "SEL0001": "S",
            "SEL0002": "S",
            "TRNID01": "                ",
            "TRNID02": "0000000000000092",
            "TRNIDIN": "BAD             ",
            "ERRMSG": "Tran ID must be Numeric ...                                                   "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000000",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:148-154",
        "app/cbl/COTRN00C.cbl:183-225"
      ]
    },
    {
      "id": "select-row-one-before-validating-search",
      "purpose": "Uppercase S selects row one before invalid search validation or file access; the first selection wins and the full commarea is passed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "data": [
          {"store": "TRANSACT", "key": "0000000000000091", "absent": true}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {
          "SEL0001": "S",
          "TRNID01": "0000000000000091",
          "SEL0002": "S",
          "TRNID02": "0000000000000092",
          "TRNIDIN": "BAD             "
        }
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000091"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:149-151",
        "app/cbl/COTRN00C.cbl:183-195",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "select-row-two-with-lowercase-s",
      "purpose": "LOW-VALUES in an earlier selection are ignored and lowercase s selects row two without normalizing the flag.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {
          "SEL0001": "\u0000",
          "SEL0002": "s",
          "TRNID02": "0000000000000092"
        }
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "s",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000092"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:149-154",
        "app/cbl/COTRN00C.cbl:183-195"
      ]
    },
    {
      "id": "select-row-three",
      "purpose": "S on row three passes TRNID03 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0003": "S", "TRNID03": "0000000000000093"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000093"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:155-157", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-four",
      "purpose": "S on row four passes TRNID04 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0004": "S", "TRNID04": "0000000000000094"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000094"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:158-160", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-five",
      "purpose": "S on row five passes TRNID05 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0005": "S", "TRNID05": "0000000000000095"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000095"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:161-163", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-six",
      "purpose": "S on row six passes TRNID06 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0006": "S", "TRNID06": "0000000000000096"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000096"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:164-166", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-seven",
      "purpose": "S on row seven passes TRNID07 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0007": "S", "TRNID07": "0000000000000097"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000097"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:167-169", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-eight",
      "purpose": "S on row eight passes TRNID08 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0008": "S", "TRNID08": "0000000000000098"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000098"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:170-172", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-nine",
      "purpose": "S on row nine passes TRNID09 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0009": "S", "TRNID09": "0000000000000099"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000099"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:173-175", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "select-row-ten",
      "purpose": "S on row ten passes TRNID10 to transaction details.",
      "label": "not verified by execution",
      "given": {"commarea": {"CDEMO-PGM-CONTEXT": "1"}},
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"SEL0010": "S", "TRNID10": "0000000000000100"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COTRN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CT00-TRN-SEL-FLG": "S",
          "CDEMO-CT00-TRN-SELECTED": "0000000000000100"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COTRN00C.cbl:176-178", "app/cbl/COTRN00C.cbl:183-195"]
    },
    {
      "id": "pf3-transfers-to-menu-despite-receive-failure",
      "purpose": "PF3 transfers to COMEN01C and preserves list state; RECEIVE MAPFAIL is ignored because its response is never tested, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020",
          "CDEMO-CT00-TRN-SEL-FLG": "Q",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "platform": {"RECEIVE": "MAPFAIL"}
      },
      "when": {"aid": "PF3", "map": "COTRN0A", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-FROM-TRANID": "CT00",
          "CDEMO-FROM-PROGRAM": "COTRN00C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-TO-TRANID": "CT01",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020",
          "CDEMO-CT00-TRN-SEL-FLG": "Q",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:118-124",
        "app/cbl/COTRN00C.cbl:510-521",
        "app/cbl/COTRN00C.cbl:554-562"
      ]
    },
    {
      "id": "unhandled-pf1-displays-invalid-key",
      "purpose": "An unhandled key displays the common invalid-key message without interpreting selection or search input.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRN-SEL-FLG": "Q",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"}
      },
      "when": {
        "aid": "PF1",
        "map": "COTRN0A",
        "fields": {
          "TRNIDIN": "BAD             ",
          "SEL0001": "S",
          "TRNID01": "0000000000000091"
        }
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "BAD             ",
            "SEL0001": "S",
            "TRNID01": "0000000000000091",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRN-SEL-FLG": "Q",
          "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:118-141",
        "app/cbl/COTRN00C.cbl:527-549",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/COTRN00.CPY:723-728"
      ]
    },
    {
      "id": "pf7-at-first-page-enables-next-page-without-browsing",
      "purpose": "PF7 at page one sends without ERASE and sets the next-page flag to Y even if it was N, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000001", "TRNID01": "0000000000000001"}
      },
      "when": {
        "aid": "PF7",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "BAD             "}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": false,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "BAD             ",
            "TRNID01": "0000000000000001",
            "ERRMSG": "You are already at the top of the page...                                     "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:234-252",
        "app/cbl/COTRN00C.cbl:541-548"
      ]
    },
    {
      "id": "pf8-with-no-next-page-does-not-browse",
      "purpose": "PF8 with next-page N sends the bottom message without ERASE and ignores invalid search input.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002", "TRNID01": "0000000000000011"}
      },
      "when": {
        "aid": "PF8",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "BAD             "}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": false,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "BAD             ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "You are already at the bottom of the page...                                  "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:257-274",
        "app/cbl/COTRN00C.cbl:541-548"
      ]
    },
    {
      "id": "pf8-skips-anchor-and-shows-short-next-page",
      "purpose": "PF8 honors the incoming Y flag, discards the anchor record, increments the page after a partial result, and leaves the old last-ID marker, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "PAGENUM": "00000002",
          "TRNID01": "0000000000000011",
          "TRNID10": "0000000000000020"
        },
        "data": [
          {"store": "TRANSACT", "key": "0000000000000020"},
          {"store": "TRANSACT", "key": "0000000000000021"}
        ]
      },
      "when": {
        "aid": "PF8",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "7777777777777777"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "7777777777777777"}}
          ],
          "fields": {
            "PAGENUM": "00000003",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000021",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID10": "                ",
            "ERRMSG": "You have reached the bottom of the page...                                    "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:97-111",
        "app/cbl/COTRN00C.cbl:257-268",
        "app/cbl/COTRN00C.cbl:285-326",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:639-645"
      ]
    },
    {
      "id": "pf8-endfile-on-discard-keeps-old-page",
      "purpose": "ENDFILE on PF8's preliminary read prevents row initialization and leaves the old page visible, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002", "TRNID01": "0000000000000011"},
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NORMAL"},
            {"command": "READNEXT", "call": 1, "response": "ENDFILE"}
          ]
        }
      },
      "when": {"aid": "PF8", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "You have reached the bottom of the page...                                    "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:257-268",
        "app/cbl/COTRN00C.cbl:285-326",
        "app/cbl/COTRN00C.cbl:639-645"
      ]
    },
    {
      "id": "pf8-error-on-discard-keeps-old-page",
      "purpose": "An error on PF8's preliminary read preserves rows and page number but clears next-page Y; diagnostic number formatting is omitted as platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002", "TRNID01": "0000000000000011"},
        "platform": {
          "file_responses": [
            {"command": "READNEXT", "call": 1, "response": "IOERR"}
          ]
        }
      },
      "when": {"aid": "PF8", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:285-326",
        "app/cbl/COTRN00C.cbl:646-652"
      ]
    },
    {
      "id": "forward-read-error-after-one-row-still-increments-page",
      "purpose": "A READNEXT error after one populated row produces a partial page and increments its number despite the error, as the source does; diagnostic number formatting is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-LAST": "0000000000000099"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "data": [{"store": "TRANSACT", "key": "0000000000000020"}],
        "platform": {
          "file_responses": [
            {"command": "READNEXT", "call": 2, "response": "IOERR"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "0000000000000020"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "0000000000000020"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000020",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000020",
          "CDEMO-CT00-TRNID-LAST": "0000000000000099",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:224-229",
        "app/cbl/COTRN00C.cbl:289-326",
        "app/cbl/COTRN00C.cbl:392-396",
        "app/cbl/COTRN00C.cbl:646-652"
      ]
    },
    {
      "id": "exactly-ten-forward-records-report-bottom",
      "purpose": "Ten records fill the page; ENDFILE on the extra probe displays the bottom message and disables the next page.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"},
          {"store": "TRANSACT", "key": "0000000000000005"},
          {"store": "TRANSACT", "key": "0000000000000006"},
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "0000000000000001"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "0000000000000001"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "You have reached the bottom of the page...                                    "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:297-326",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:639-645"
      ]
    },
    {
      "id": "forward-probe-error-keeps-full-page",
      "purpose": "An error on the extra forward probe preserves all ten rows and the incremented page number; diagnostic number formatting is omitted as platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"},
          {"store": "TRANSACT", "key": "0000000000000005"},
          {"store": "TRANSACT", "key": "0000000000000006"},
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"}
        ],
        "platform": {
          "file_responses": [
            {"command": "READNEXT", "call": 11, "response": "IOERR"}
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "0000000000000001"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000002", "TRNIDIN": "0000000000000001"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010",
          "CDEMO-CT00-TRN-SEL-FLG": " ",
          "CDEMO-CT00-TRN-SELECTED": "                "
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:297-326",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:646-652"
      ]
    },
    {
      "id": "pf7-full-previous-page-with-earlier-record",
      "purpose": "PF7 skips the current first record, fills rows in ascending display order, probes one earlier record, decrements the page, and retains search text.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000010"},
          {"store": "TRANSACT", "key": "0000000000000011"},
          {"store": "TRANSACT", "key": "0000000000000012"},
          {"store": "TRANSACT", "key": "0000000000000013"},
          {"store": "TRANSACT", "key": "0000000000000014"},
          {"store": "TRANSACT", "key": "0000000000000015"},
          {"store": "TRANSACT", "key": "0000000000000016"},
          {"store": "TRANSACT", "key": "0000000000000017"},
          {"store": "TRANSACT", "key": "0000000000000018"},
          {"store": "TRANSACT", "key": "0000000000000019"},
          {"store": "TRANSACT", "key": "0000000000000020"},
          {"store": "TRANSACT", "key": "0000000000000021"}
        ]
      },
      "when": {
        "aid": "PF7",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "7777777777777777"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "7777777777777777",
            "TRNID01": "0000000000000011",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000012",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000013",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000014",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000015",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000016",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000017",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000018",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000019",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000020",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00"
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:234-246",
        "app/cbl/COTRN00C.cbl:333-375",
        "app/cbl/COTRN00C.cbl:390-442"
      ]
    },
    {
      "id": "pf7-full-previous-page-at-top-forces-page-one",
      "purpose": "ENDFILE on the backward extra probe forces page one even when the incoming page was three, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"},
          {"store": "TRANSACT", "key": "0000000000000005"},
          {"store": "TRANSACT", "key": "0000000000000006"},
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"},
          {"store": "TRANSACT", "key": "0000000000000011"}
        ]
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000003"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "You have reached the top of the page...                                       "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:242-246",
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:673-679"
      ]
    },
    {
      "id": "pf7-partial-page-fills-bottom-and-keeps-page-number",
      "purpose": "A short backward page fills rows eight through ten, leaves the first-ID marker stale, and does not decrement the page number, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000004",
          "CDEMO-CT00-TRNID-LAST": "0000000000000013"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003", "TRNID01": "0000000000000004"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"}
        ]
      },
      "when": {
        "aid": "PF7",
        "map": "COTRN0A",
        "fields": {"TRNIDIN": "BAD             ", "SEL0008": "X"}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000003",
            "TRNIDIN": "BAD             ",
            "SEL0008": "X",
            "TRNID01": "                ",
            "TRNID08": "0000000000000001",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000002",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000003",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "You have reached the top of the page...                                       "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000004",
          "CDEMO-CT00-TRNID-LAST": "0000000000000003"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:234-246",
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:428-442",
        "app/cbl/COTRN00C.cbl:450-502",
        "app/cbl/COTRN00C.cbl:673-679"
      ]
    },
    {
      "id": "pf7-endfile-on-discard-preserves-old-page",
      "purpose": "ENDFILE on PF7's preliminary READPREV preserves the old row data and page number and leaves next-page Y, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003", "TRNID01": "0000000000000021"},
        "platform": {
          "file_responses": [
            {"command": "READPREV", "call": 1, "response": "ENDFILE"}
          ]
        }
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "0000000000000021",
            "ERRMSG": "You have reached the top of the page...                                       "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:242-246",
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:673-679"
      ]
    },
    {
      "id": "backward-read-error-after-one-row",
      "purpose": "A READPREV error after one row leaves only row ten populated, preserves the page number and stale first-ID marker, and retains next-page Y; diagnostic number formatting is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003", "TRNID01": "0000000000000021"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000020"},
          {"store": "TRANSACT", "key": "0000000000000021"}
        ],
        "platform": {
          "file_responses": [
            {"command": "READPREV", "call": 3, "response": "IOERR"}
          ]
        }
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "                ",
            "TRNID10": "0000000000000020",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:242-246",
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:437-442",
        "app/cbl/COTRN00C.cbl:680-686"
      ]
    },
    {
      "id": "backward-probe-error-forces-page-one",
      "purpose": "An error on the extra backward probe forces page one while retaining the full page and next-page Y, as the source does; diagnostic number formatting is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003"},
        "data": [
          {"store": "TRANSACT", "key": "0000000000000001"},
          {"store": "TRANSACT", "key": "0000000000000002"},
          {"store": "TRANSACT", "key": "0000000000000003"},
          {"store": "TRANSACT", "key": "0000000000000004"},
          {"store": "TRANSACT", "key": "0000000000000005"},
          {"store": "TRANSACT", "key": "0000000000000006"},
          {"store": "TRANSACT", "key": "0000000000000007"},
          {"store": "TRANSACT", "key": "0000000000000008"},
          {"store": "TRANSACT", "key": "0000000000000009"},
          {"store": "TRANSACT", "key": "0000000000000010"},
          {"store": "TRANSACT", "key": "0000000000000011"}
        ],
        "platform": {
          "file_responses": [
            {"command": "READPREV", "call": 12, "response": "IOERR"}
          ]
        }
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "earlier_sends": [
            {"fields": {"PAGENUM": "00000003"}}
          ],
          "fields": {
            "PAGENUM": "00000001",
            "TRNID01": "0000000000000001",
            "TDATE01": "06/09/22",
            "TDESC01": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT001": "+00000001.00",
            "TRNID02": "0000000000000002",
            "TDATE02": "06/09/22",
            "TDESC02": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT002": "+00000001.00",
            "TRNID03": "0000000000000003",
            "TDATE03": "06/09/22",
            "TDESC03": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT003": "+00000001.00",
            "TRNID04": "0000000000000004",
            "TDATE04": "06/09/22",
            "TDESC04": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT004": "+00000001.00",
            "TRNID05": "0000000000000005",
            "TDATE05": "06/09/22",
            "TDESC05": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT005": "+00000001.00",
            "TRNID06": "0000000000000006",
            "TDATE06": "06/09/22",
            "TDESC06": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT006": "+00000001.00",
            "TRNID07": "0000000000000007",
            "TDATE07": "06/09/22",
            "TDESC07": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT007": "+00000001.00",
            "TRNID08": "0000000000000008",
            "TDATE08": "06/09/22",
            "TDESC08": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT008": "+00000001.00",
            "TRNID09": "0000000000000009",
            "TDATE09": "06/09/22",
            "TDESC09": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT009": "+00000001.00",
            "TRNID10": "0000000000000010",
            "TDATE10": "06/09/22",
            "TDESC10": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "TAMT010": "+00000001.00",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000001",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000001",
          "CDEMO-CT00-TRNID-LAST": "0000000000000010"
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:390-442",
        "app/cbl/COTRN00C.cbl:680-686"
      ]
    },
    {
      "id": "backward-startbr-not-found-still-attempts-discard",
      "purpose": "STARTBR NOTFND sets EOF but does not set the error flag, so PF7 still attempts READPREV and ENDBR while preserving the old page, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003", "TRNID01": "0000000000000021"},
        "data": [{"store": "TRANSACT", "key": "0000000000000021"}],
        "platform": {
          "file_responses": [
            {"command": "STARTBR", "call": 1, "response": "NOTFND"},
            {"command": "READPREV", "call": 1, "response": "NORMAL", "key": "0000000000000021"}
          ]
        }
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "0000000000000021",
            "ERRMSG": "You are at the top of the page...                                             "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:242-246",
        "app/cbl/COTRN00C.cbl:335-374",
        "app/cbl/COTRN00C.cbl:605-611",
        "app/cbl/COTRN00C.cbl:670-672",
        "app/cbl/COTRN00C.cbl:692-696"
      ]
    },
    {
      "id": "pf8-empty-last-id-uses-high-values-and-can-replace-notfound-message",
      "purpose": "Blank last-ID uses HIGH-VALUES; after STARTBR NOTFND, PF8 still attempts READNEXT and can replace the message with a lookup error, as the source does; diagnostic number formatting is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "                "
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000002", "TRNID01": "0000000000000011"},
        "platform": {
          "file_responses": [
            {
              "command": "STARTBR",
              "call": 1,
              "RIDFLD_HEX": "ffffffffffffffffffffffffffffffff",
              "response": "NOTFND"
            },
            {"command": "READNEXT", "call": 1, "response": "INVREQ"}
          ]
        }
      },
      "when": {"aid": "PF8", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 3,
          "earlier_sends": [
            {"fields": {"ERRMSG": "You are at the top of the page...                                             "}},
            {"fields": {}}
          ],
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
          "CDEMO-CT00-TRNID-LAST": "                "
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:259-268",
        "app/cbl/COTRN00C.cbl:281-326",
        "app/cbl/COTRN00C.cbl:605-618",
        "app/cbl/COTRN00C.cbl:646-652"
      ]
    },
    {
      "id": "pf7-empty-first-id-startbr-error",
      "purpose": "Blank first-ID uses LOW-VALUES; a STARTBR error preserves the old page and the Y flag already set by PF7; diagnostic number formatting is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "                ",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {"PAGENUM": "00000003", "TRNID01": "0000000000000021"},
        "platform": {
          "file_responses": [
            {
              "command": "STARTBR",
              "call": 1,
              "RIDFLD_HEX": "00000000000000000000000000000000",
              "response": "IOERR"
            }
          ]
        }
      },
      "when": {"aid": "PF7", "map": "COTRN0A", "fields": {}},
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 1,
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "0000000000000021",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CT00"},
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "                ",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "output_contains": ["RESP:", "REAS:"],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:234-246",
        "app/cbl/COTRN00C.cbl:335-337",
        "app/cbl/COTRN00C.cbl:612-618"
      ]
    }
  ]
}
```

POPULATE-TRAN-DATA, `app/cbl/COTRN00C.cbl:443-444`: WHEN OTHER is unreachable because callers populate only indices 1–10.

INITIALIZE-TRAN-DATA, `app/cbl/COTRN00C.cbl:503-504`: WHEN OTHER is unreachable because both initialization loops use indices 1–10.

RETURN-TO-PREV-SCREEN, `app/cbl/COTRN00C.cbl:512-514`: the blank/LOW-VALUES destination fallback is unreachable through existing callers, which first assign COSGN00C or COMEN01C.

ENDBR-TRANSACT-FILE, `app/cbl/COTRN00C.cbl:692-696`: NORMAL completion is covered; non-NORMAL disposition cannot be determined because there is no RESP or application handler.

POPULATE-TRAN-DATA, `app/cbl/COTRN00C.cbl:383`: conversion of invalid numeric bytes in the supplied initial TRANSACT record is compiler/runtime-dependent; the source supplies no validation or error handler, so its resulting amount or termination cannot be specified.