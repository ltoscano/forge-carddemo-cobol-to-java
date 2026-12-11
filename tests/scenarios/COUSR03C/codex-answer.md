These are source-derived scenarios; none was executed. `USRSEC` denotes `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS`, with 80-byte records and eight-byte keys.

Fixture conventions: non-null commareas contain 194 bytes; unspecified alphanumeric fields are spaces, numeric fields are zero, and `CDEMO-CU03-NEXT-PAGE-FLG` is `"N"`. Unlisted returned commarea fields remain unchanged. `cics_responses` supplies ordered command responses; all listed commands must occur, with no additional file commands. RECEIVE fixtures supply the stated fields, nonnegative field lengths, and zero extended attributes.

Every screen SEND uses ERASE, CURSOR, and the map’s ALARM/FREEKB controls. `earlier_sends` precede the final screen and inherit its values except for explicit overrides. `sent_low_values` identifies fields sent as low-values that display blank. `cursor_requests` records simultaneous negative-length requests; the resulting platform-selected cursor is omitted. Messages below contain literal padding to 78 characters; the working message buffer is 80 characters.

IBM copybooks `DFHAID` and `DFHBMSCA` are absent from the allowed tree, so raw platform constants and numeric diagnostic rendering are unspecified. The fallback assignment at program lines 199–200 cannot be reached through the existing callers because each supplies a nonblank target.

```json
{
  "program": "COUSR03C",
  "scenarios": [
    {
      "id": "no-commarea-sign-on",
      "purpose": "Transfer directly to sign-on; untouched commarea bytes have no source-defined initial values and are omitted.",
      "label": "not verified by execution",
      "given": {"commarea": null},
      "when": {"link": {"commarea": {}}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COSGN00C"},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:84-94",
        "app/cbl/COUSR03C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "initial-empty-selection",
      "purpose": "First entry with a commarea initializes reentry context and displays an empty deletion screen.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU03-USR-SELECTED": "        "
        },
        "clock": "2022-06-10 10:00:00",
        "cics_responses": []
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU03-USR-SELECTED": "        "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "                                                                              "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN",
          "sent_low_values": ["USRIDIN", "FNAME", "LNAME", "USRTYPE"]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:84-105",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "initial-selected-user-found",
      "purpose": "As the source does, auto-fetch sends blank details, then populated details, then an identical populated screen.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU03-USR-SELECTED": "USER0001"
        },
        "data": [{
          "store": "USRSEC",
          "key": "USER0001",
          "fields": {
            "SEC-USR-ID": "USER0001",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{
          "command": "READ UPDATE",
          "store": "USRSEC",
          "key": "USER0001",
          "length": 80,
          "keylength": 8,
          "resp": "NORMAL",
          "resp2": 0
        }]
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU03-USR-SELECTED": "USER0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USRTYPE": "U",
            "ERRMSG": "Press PF5 key to delete this user ...                                         "
          },
          "colors": {"ERRMSG": "NEUTRAL"},
          "cursor": "USRIDIN",
          "earlier_sends": [
            {"fields": {"FNAME": "                    ", "LNAME": "                    ", "USRTYPE": " "}},
            {"fields": {}}
          ]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:95-105",
        "app/cbl/COUSR03C.cbl:134-169",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "initial-selected-user-missing",
      "purpose": "As the source does, an unsuccessful auto-fetch sends the same not-found screen twice.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU03-USR-SELECTED": "USER0001"
        },
        "data": [{"store": "USRSEC", "key": "USER0001", "absent": true}],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{
          "command": "READ UPDATE",
          "store": "USRSEC",
          "key": "USER0001",
          "length": 80,
          "keylength": 8,
          "resp": "NOTFND",
          "resp2": 0
        }]
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU03-USR-SELECTED": "USER0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN",
          "earlier_sends": [{"fields": {}}]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:95-105",
        "app/cbl/COUSR03C.cbl:134-169",
        "app/cbl/COUSR03C.cbl:267-292",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "initial-selected-lookup-error",
      "purpose": "As the source does, send the lookup error twice; numeric DISPLAY rendering and the cursor chosen from two requests are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU03-USR-SELECTED": "USER0001"
        },
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{
          "command": "READ UPDATE",
          "store": "USRSEC",
          "key": "USER0001",
          "length": 80,
          "keylength": 8,
          "resp": "IOERR",
          "resp2": 0
        }]
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU03-USR-SELECTED": "USER0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "Unable to lookup User...                                                      "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor_requests": ["USRIDIN", "FNAME"],
          "earlier_sends": [{"fields": {}}]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:95-105",
        "app/cbl/COUSR03C.cbl:134-169",
        "app/cbl/COUSR03C.cbl:267-300",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "enter-empty-id",
      "purpose": "As the source does, reject an empty ID while retaining received name and type fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "        ",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:84-110",
        "app/cbl/COUSR03C.cbl:134-169",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "enter-user-found",
      "purpose": "READ UPDATE fetches the exact eight-byte key; send cleared details before sending the record's names and type.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [{
          "store": "USRSEC",
          "key": "USER0001",
          "fields": {
            "SEC-USR-ID": "USER0001",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "NORMAL", "resp2": 0}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USRTYPE": "U",
            "ERRMSG": "Press PF5 key to delete this user ...                                         "
          },
          "colors": {"ERRMSG": "NEUTRAL"},
          "cursor": "USRIDIN",
          "earlier_sends": [{
            "fields": {"FNAME": "                    ", "LNAME": "                    ", "USRTYPE": " "}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:107-110",
        "app/cbl/COUSR03C.cbl:134-169",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "enter-lowercase-not-found",
      "purpose": "As the source does, look up the received lowercase key without uppercasing and clear previously displayed details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {"store": "USRSEC", "key": "user0001", "absent": true},
          {
            "store": "USRSEC",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Ada                 ",
              "SEC-USR-LNAME": "Lovelace            ",
              "SEC-USR-PWD": "SECRET01",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "                       "
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "user0001", "length": 80, "keylength": 8, "resp": "NOTFND", "resp2": 0}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "user0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "user0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:107-110",
        "app/cbl/COUSR03C.cbl:134-162",
        "app/cbl/COUSR03C.cbl:267-292",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "enter-lookup-error",
      "purpose": "As the source does, clear details and request two cursor positions; platform cursor selection and numeric DISPLAY rendering are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "IOERR", "resp2": 0}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "Unable to lookup User...                                                      "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor_requests": ["USRIDIN", "FNAME"]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:107-110",
        "app/cbl/COUSR03C.cbl:134-162",
        "app/cbl/COUSR03C.cbl:267-300",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf3-default-admin",
      "purpose": "PF3 with a blank origin transfers to the admin menu and resets program context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {"aid": "PF3", "map": "COUSR3A", "fields": {"USRIDIN": "USER0001"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COADM01C"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:50-58",
        "app/cbl/COUSR03C.cbl:107-118",
        "app/cbl/COUSR03C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf3-return-to-origin",
      "purpose": "As the source does, PF3 dynamically transfers to the incoming origin, including COUSR00C, and preserves selection and page state.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {"aid": "PF3", "map": "COUSR3A", "fields": {"USRIDIN": "USER0001"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COUSR00C"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-TO-PROGRAM": "COUSR00C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:50-58",
        "app/cbl/COUSR03C.cbl:107-118",
        "app/cbl/COUSR03C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf12-admin",
      "purpose": "PF12 transfers to the admin menu even when the incoming origin is COUSR00C.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {"aid": "PF12", "map": "COUSR3A", "fields": {"USRIDIN": "USER0001"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COADM01C"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-CU03-USR-SELECTED": "USER0001",
          "CDEMO-CU03-PAGE-NUM": "00000007"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:50-58",
        "app/cbl/COUSR03C.cbl:107-125",
        "app/cbl/COUSR03C.cbl:197-208",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf4-clear-despite-receive-mapfail",
      "purpose": "As the source does, ignore RECEIVE's MAPFAIL response and clear the screen without a file command.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "MAPFAIL", "resp2": 0}]
      },
      "when": {
        "aid": "PF4",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "                                                                              "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:84-88",
        "app/cbl/COUSR03C.cbl:107-120",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:230-238",
        "app/cbl/COUSR03C.cbl:341-356",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-empty-low-values-id",
      "purpose": "As the source does, reject an all-low-values ID before either READ or DELETE and retain received details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN",
          "sent_low_values": ["USRIDIN"]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-delete-self-without-fetch",
      "purpose": "As the source does, a non-admin can delete its own ID with PF5 directly; the intermediate prompt retains received stale details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U"
        },
        "data": [{
          "store": "USRSEC",
          "key": "USER0001",
          "fields": {
            "SEC-USR-ID": "USER0001",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "NORMAL", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "NORMAL", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "User USER0001 has been deleted ...                                            "
          },
          "colors": {"ERRMSG": "GREEN"},
          "cursor": "USRIDIN",
          "earlier_sends": [{
            "fields": {
              "USRIDIN": "USER0001",
              "FNAME": "ABCDEFGHIJKLMNOPQRST",
              "LNAME": "UVWXYZABCDEFGHIJKLMN",
              "USRTYPE": "X",
              "ERRMSG": "Press PF5 key to delete this user ...                                         "
            },
            "colors": {"ERRMSG": "NEUTRAL"}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U"
        },
        "data_changes": [{
          "store": "USRSEC",
          "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
          "operation": "DELETE",
          "key": "USER0001"
        }]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:305-322",
        "app/cbl/COUSR03C.cbl:349-356",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-delete-id-containing-spaces",
      "purpose": "As the source does, delete the full eight-byte key but stop the success message's ID at the first space.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [{
          "store": "USRSEC",
          "key": "AB CD   ",
          "fields": {
            "SEC-USR-ID": "AB CD   ",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "AB CD   ", "length": 80, "keylength": 8, "resp": "NORMAL", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "NORMAL", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "AB CD   ",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USRTYPE": " ",
            "ERRMSG": "User AB has been deleted ...                                                  "
          },
          "colors": {"ERRMSG": "GREEN"},
          "cursor": "USRIDIN",
          "earlier_sends": [{
            "fields": {
              "USRIDIN": "AB CD   ",
              "FNAME": "ABCDEFGHIJKLMNOPQRST",
              "LNAME": "UVWXYZABCDEFGHIJKLMN",
              "USRTYPE": "X",
              "ERRMSG": "Press PF5 key to delete this user ...                                         "
            },
            "colors": {"ERRMSG": "NEUTRAL"}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [{
          "store": "USRSEC",
          "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
          "operation": "DELETE",
          "key": "AB CD   "
        }]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:305-322",
        "app/cbl/COUSR03C.cbl:349-356",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-delete-not-found-after-read",
      "purpose": "As the source does, retain received details and the READ's neutral message color when DELETE returns NOTFND.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [{
          "store": "USRSEC",
          "key": "USER0001",
          "fields": {
            "SEC-USR-ID": "USER0001",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "NORMAL", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "NOTFND", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "colors": {"ERRMSG": "NEUTRAL"},
          "cursor": "USRIDIN",
          "earlier_sends": [{
            "fields": {"ERRMSG": "Press PF5 key to delete this user ...                                         "}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:305-328",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-delete-error-after-read",
      "purpose": "As the source does, retain stale details and neutral message color; platform cursor selection and numeric DISPLAY rendering are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [{
          "store": "USRSEC",
          "key": "USER0001",
          "fields": {
            "SEC-USR-ID": "USER0001",
            "SEC-USR-FNAME": "Ada                 ",
            "SEC-USR-LNAME": "Lovelace            ",
            "SEC-USR-PWD": "SECRET01",
            "SEC-USR-TYPE": "U",
            "SEC-USR-FILLER": "                       "
          },
          "absent": false
        }],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "NORMAL", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "IOERR", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "Unable to Update User...                                                      "
          },
          "colors": {"ERRMSG": "NEUTRAL"},
          "cursor_requests": ["USRIDIN", "FNAME"],
          "earlier_sends": [{
            "fields": {"ERRMSG": "Press PF5 key to delete this user ...                                         "}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-286",
        "app/cbl/COUSR03C.cbl:305-335",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-read-not-found-still-deletes",
      "purpose": "As the source does, attempt DELETE after READ NOTFND and replace its message with the DELETE error; platform cursor selection and numeric DISPLAY rendering are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [{"store": "USRSEC", "key": "USER0001", "absent": true}],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "NOTFND", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "IOERR", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "Unable to Update User...                                                      "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor_requests": ["USRIDIN", "FNAME"],
          "earlier_sends": [{
            "fields": {"ERRMSG": "User ID NOT found...                                                          "},
            "cursor": "USRIDIN",
            "cursor_requests": []
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-300",
        "app/cbl/COUSR03C.cbl:305-335",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "pf5-read-error-then-delete-not-found",
      "purpose": "As the source does, attempt DELETE after a READ error and overwrite the lookup error with NOTFND; platform cursor selection and numeric DISPLAY rendering are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0},
          {"command": "READ UPDATE", "store": "USRSEC", "key": "USER0001", "length": 80, "keylength": 8, "resp": "IOERR", "resp2": 0},
          {"command": "DELETE", "store": "USRSEC", "resp": "NOTFND", "resp2": 0}
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor_requests": ["USRIDIN", "FNAME"],
          "earlier_sends": [{
            "fields": {"ERRMSG": "Unable to lookup User...                                                      "}
          }]
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:121-122",
        "app/cbl/COUSR03C.cbl:134-137",
        "app/cbl/COUSR03C.cbl:174-192",
        "app/cbl/COUSR03C.cbl:267-300",
        "app/cbl/COUSR03C.cbl:305-328",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    },
    {
      "id": "unsupported-pf1",
      "purpose": "An unhandled AID shows the invalid-key message and preserves received details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [{"command": "RECEIVE", "map": "COUSR3A", "resp": "NORMAL", "resp2": 0}]
      },
      "when": {
        "aid": "PF1",
        "map": "COUSR3A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "UVWXYZABCDEFGHIJKLMN",
          "USRTYPE": "X"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR3A",
          "mapset": "COUSR03",
          "fields": {
            "TRNNAME": "CU03",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR03C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "ABCDEFGHIJKLMNOPQRST",
            "LNAME": "UVWXYZABCDEFGHIJKLMN",
            "USRTYPE": "X",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "colors": {"ERRMSG": "RED"},
          "cursor": "USRIDIN"
        },
        "transfer": {"kind": "RETURN", "transid": "CU03"},
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR03C.cbl:84-88",
        "app/cbl/COUSR03C.cbl:107-137",
        "app/cbl/COUSR03C.cbl:213-262",
        "app/cpy/CSMSG01Y.cpy:17-21",
        "app/cpy-bms/COUSR03.CPY:55-152",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COUSR03.bms:19-148"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.