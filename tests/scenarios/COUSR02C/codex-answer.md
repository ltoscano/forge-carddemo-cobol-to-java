All scenarios are source-derived. `DFHAID` and `DFHBMSCA` are unavailable in the permitted files; numeric platform codes are therefore omitted.

Fixture conventions: non-null commareas are 194 bytes; unspecified alphanumeric fields contain spaces and numeric fields contain zero digits. Unspecified commarea fields remain unchanged. Successful RECEIVE supplies the stated fields, padded to their map widths, with nonnegative lengths and zero attribute bytes. CICS commands succeed unless a response is specified.

Screen fields are literal BMS data, including padding; `PASSWD` is hidden by the map. Every SEND uses MAPSET `COUSR02`, ERASE and CURSOR. `screen.sends`, when present, lists chronological overrides of the final screen; `{}` means the final screen unchanged. Multiple cursor requests are recorded without assuming platform precedence.

```json
{
  "program": "COUSR02C",
  "scenarios": [
    {
      "id": "entry-without-commarea",
      "purpose": "Transfer directly to sign-on when EIBCALEN is zero; unspecified outgoing commarea bytes are omitted because their initialization is not established by the source.",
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
          "program": "COSGN00C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-NEXT-PAGE-FLG": "N"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:36-58",
        "app/cbl/COUSR02C.cbl:84-94",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "initial-entry-without-selection",
      "purpose": "Initialize a blank update screen without receiving input or accessing USRSEC.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-CU02-USR-SELECTED": "        "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COADM01C",
            "CDEMO-CU02-USR-SELECTED": "        "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "FNAME": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "LNAME": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "USRTYPE": "\u0000",
            "ERRMSG": "                                                                              "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:94-105",
        "app/cbl/COUSR02C.cbl:135-138",
        "app/cbl/COUSR02C.cbl:266-315",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COUSR02.CPY:17-164",
        "app/bms/COUSR02.bms:85-158"
      ]
    },
    {
      "id": "initial-entry-fetches-selected-user",
      "purpose": "Fetch the selected user and send three screens, including the premature blank-details screen and duplicate final screen, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "USER0001"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU02-USR-SELECTED": "USER0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Press PF5 key to save your updates ...                                        "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "NEUTRAL"
          },
          "sends": [
            {
              "fields": {
                "FNAME": "                    ",
                "LNAME": "                    ",
                "PASSWD": "        ",
                "USRTYPE": " "
              }
            },
            {},
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CU02-USR-SELECTED": "USER0001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:94-105",
        "app/cbl/COUSR02C.cbl:153-172",
        "app/cbl/COUSR02C.cbl:322-339",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/bms/COUSR02.bms:130-134"
      ]
    },
    {
      "id": "initial-selected-user-not-found",
      "purpose": "Send the selected-user NOTFND error twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SELECTED": "MISSING1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "MISSING1",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CU02-USR-SELECTED": "MISSING1"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "MISSING1",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [{}, {}]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:94-105",
        "app/cbl/COUSR02C.cbl:157-172",
        "app/cbl/COUSR02C.cbl:340-345"
      ]
    },
    {
      "id": "initial-selected-user-read-error",
      "purpose": "Send a lookup error twice, as the source does; numeric DISPLAY values and precedence between the two cursor requests are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SELECTED": "USER0001"
        },
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-CU02-USR-SELECTED": "USER0001"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Unable to lookup User...                                                      "
          },
          "cursor_requests": ["USRIDIN", "FNAME"],
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [{}, {}]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:94-105",
        "app/cbl/COUSR02C.cbl:153-172",
        "app/cbl/COUSR02C.cbl:346-352"
      ]
    },
    {
      "id": "enter-empty-user-id",
      "purpose": "Reject an all-space ID without clearing the other received fields or accessing USRSEC.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "        ",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:107-110",
        "app/cbl/COUSR02C.cbl:143-172"
      ]
    },
    {
      "id": "enter-low-value-user-id",
      "purpose": "Treat an entirely LOW-VALUES ID as empty, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:145-164"
      ]
    },
    {
      "id": "enter-fetch-overwrites-unsaved-edits",
      "purpose": "Discard received edits, READ UPDATE the requested record, and send blank details before the fetched details, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Unsaved",
          "LNAME": "Changes",
          "PASSWD": "Changed!",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Press PF5 key to save your updates ...                                        "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "NEUTRAL"
          },
          "sends": [
            {
              "fields": {
                "FNAME": "                    ",
                "LNAME": "                    ",
                "PASSWD": "        ",
                "USRTYPE": " "
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:107-110",
        "app/cbl/COUSR02C.cbl:153-172",
        "app/cbl/COUSR02C.cbl:322-339",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "enter-case-sensitive-id-not-found",
      "purpose": "Use the received key without uppercasing and leave details cleared when that exact key is absent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "store": "USRSEC",
            "key": "user0001",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "user0001",
          "FNAME": "Unsaved",
          "LNAME": "Changes",
          "PASSWD": "Changed!",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "user0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:157-172",
        "app/cbl/COUSR02C.cbl:322-345"
      ]
    },
    {
      "id": "enter-read-other-error",
      "purpose": "Show the generic lookup error after clearing details; numeric DISPLAY values and resolution of multiple cursor requests are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Unsaved",
          "LNAME": "Changes",
          "PASSWD": "Changed!",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Unable to lookup User...                                                      "
          },
          "cursor_requests": ["USRIDIN", "FNAME"],
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:153-172",
        "app/cbl/COUSR02C.cbl:346-352"
      ]
    },
    {
      "id": "save-validates-user-id-first",
      "purpose": "With every editable field empty, report only the user-ID error and perform no update.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "",
          "FNAME": "",
          "LNAME": "",
          "PASSWD": "",
          "USRTYPE": ""
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:122-123",
        "app/cbl/COUSR02C.cbl:177-217"
      ]
    },
    {
      "id": "save-validates-first-name-next",
      "purpose": "With a nonempty ID and all remaining fields empty, report only the first-name error.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "",
          "LNAME": "",
          "PASSWD": "",
          "USRTYPE": ""
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "First Name can NOT be empty...                                                "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:179-217"
      ]
    },
    {
      "id": "save-validates-last-name-next",
      "purpose": "With ID and first name populated, report the last-name error before password or type errors.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "",
          "PASSWD": "",
          "USRTYPE": ""
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Last Name can NOT be empty...                                                 "
          },
          "cursor": "LNAME",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:179-217"
      ]
    },
    {
      "id": "save-validates-password-next",
      "purpose": "Report the password error before the user-type error.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "",
          "USRTYPE": ""
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Password can NOT be empty...                                                  "
          },
          "cursor": "PASSWD",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:179-217"
      ]
    },
    {
      "id": "save-rejects-low-value-user-type",
      "purpose": "Reject a LOW-VALUES user type after the preceding fields pass validation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "\u0000"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "\u0000",
            "ERRMSG": "User Type can NOT be empty...                                                 "
          },
          "cursor": "USRTYPE",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:179-217"
      ]
    },
    {
      "id": "save-without-modification",
      "purpose": "Send the neutral save prompt followed by a red no-modification message without REWRITE, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Please modify to update ...                                                   "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-245",
        "app/cbl/COUSR02C.cbl:334-339"
      ]
    },
    {
      "id": "save-first-name-only",
      "purpose": "A case-only first-name change triggers a full 80-byte REWRITE while preserving the other fields and filler.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User USER0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-237",
        "app/cbl/COUSR02C.cbl:322-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "save-last-name-only",
      "purpose": "A last-name-only change independently triggers REWRITE.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Jones",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Jones               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User USER0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Jones               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:219-237",
        "app/cbl/COUSR02C.cbl:334-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "save-short-password-only",
      "purpose": "Accept a one-character password padded to eight characters, despite the screen's eight-character hint, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "x",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "x       ",
            "USRTYPE": "U",
            "ERRMSG": "User USER0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "x       ",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:198-203",
        "app/cbl/COUSR02C.cbl:215-237",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/bms/COUSR02.bms:130-139",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "save-unrecognized-user-type-only",
      "purpose": "Accept type Z and allow a caller marked as user type U to update it; neither restriction is enforced, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "U"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "Z"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "Z",
            "ERRMSG": "User USER0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-USER-TYPE": "U"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "Z",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:84-133",
        "app/cbl/COUSR02C.cbl:204-237",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/COCOM01Y.cpy:25-31",
        "app/bms/COUSR02.bms:145-154"
      ]
    },
    {
      "id": "save-all-fields-with-space-in-key",
      "purpose": "Update all four editable values under the exact eight-byte key while truncating the success-message ID at its first space, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "AB CD   ",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "AB CD   ",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "AB CD   ",
          "FNAME": "Bob",
          "LNAME": "Brown",
          "PASSWD": "NewPass!",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "AB CD   ",
            "FNAME": "Bob                 ",
            "LNAME": "Brown               ",
            "PASSWD": "NewPass!",
            "USRTYPE": "A",
            "ERRMSG": "User AB has been updated ...                                                  "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "AB CD   ",
            "fields": {
              "SEC-USR-ID": "AB CD   ",
              "SEC-USR-FNAME": "Bob                 ",
              "SEC-USR-LNAME": "Brown               ",
              "SEC-USR-PWD": "NewPass!",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:215-237",
        "app/cbl/COUSR02C.cbl:322-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "save-rewrite-not-found",
      "purpose": "Report REWRITE NOTFND after a successful READ; retain neutral message color, as the source does, and omit platform precedence between cursor requests.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "NORMAL"
          },
          {
            "command": "REWRITE",
            "store": "USRSEC",
            "RESP": "NOTFND"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User ID NOT found...                                                          "
          },
          "cursor_requests": ["USRIDIN", "FNAME"],
          "color": {
            "ERRMSG": "NEUTRAL"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "cursor": "FNAME",
              "cursor_requests": ["FNAME"]
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-237",
        "app/cbl/COUSR02C.cbl:334-339",
        "app/cbl/COUSR02C.cbl:358-382"
      ]
    },
    {
      "id": "save-rewrite-other-error",
      "purpose": "Report a generic REWRITE error while retaining neutral message color, as the source does; numeric DISPLAY values are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "NORMAL"
          },
          {
            "command": "REWRITE",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Unable to Update User...                                                      "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "NEUTRAL"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-237",
        "app/cbl/COUSR02C.cbl:334-339",
        "app/cbl/COUSR02C.cbl:358-389"
      ]
    },
    {
      "id": "pf3-saves-and-transfers-to-caller",
      "purpose": "Save successfully, send the success screen, then XCTL to the supplied caller with the complete commarea.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-TRANID": "CU00",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-CU02-USR-SELECTED": "USER0001",
          "CDEMO-CU02-PAGE-NUM": "00000003"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User USER0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "GREEN"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "XCTL",
          "program": "COUSR00C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COUSR00C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SELECTED": "USER0001",
          "CDEMO-CU02-PAGE-NUM": "00000003"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Bob                 ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:111-119",
        "app/cbl/COUSR02C.cbl:215-237",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cbl/COUSR02C.cbl:369-376",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf3-exits-despite-validation-error",
      "purpose": "Send a validation error and still transfer to COADM01C when the caller is spaces, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "        "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "                    ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "First Name can NOT be empty...                                                "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:111-119",
        "app/cbl/COUSR02C.cbl:186-191",
        "app/cbl/COUSR02C.cbl:215-245",
        "app/cbl/COUSR02C.cbl:250-261"
      ]
    },
    {
      "id": "pf3-exits-despite-rewrite-error",
      "purpose": "Send a save error and still transfer to COADM01C when the caller is LOW-VALUES, as the source does; numeric DISPLAY values are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "NORMAL"
          },
          {
            "command": "REWRITE",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Unable to Update User...                                                      "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "NEUTRAL"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:111-119",
        "app/cbl/COUSR02C.cbl:215-237",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cbl/COUSR02C.cbl:334-339",
        "app/cbl/COUSR02C.cbl:383-389"
      ]
    },
    {
      "id": "pf3-no-change-honors-sign-on-caller",
      "purpose": "Send the no-modification message but still honor COSGN00C as the supplied return program, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COSGN00C"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Please modify to update ...                                                   "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {
                "ERRMSG": "NEUTRAL"
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:111-119",
        "app/cbl/COUSR02C.cbl:215-245",
        "app/cbl/COUSR02C.cbl:250-261"
      ]
    },
    {
      "id": "pf12-cancels-to-admin",
      "purpose": "Cancel directly to COADM01C regardless of caller or invalid edits, preserving selection and paging information without saving or sending a screen.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-CU02-USR-SEL-FLG": "Y",
          "CDEMO-CU02-USR-SELECTED": "USER0001",
          "CDEMO-CU02-USRID-FIRST": "USER0001",
          "CDEMO-CU02-USRID-LAST": "USER0010",
          "CDEMO-CU02-PAGE-NUM": "00000003",
          "CDEMO-CU02-NEXT-PAGE-FLG": "Y"
        }
      },
      "when": {
        "aid": "PF12",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "",
          "LNAME": "Unsaved",
          "PASSWD": "",
          "USRTYPE": "Z"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-TO-TRANID": "CU00",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SEL-FLG": "Y",
          "CDEMO-CU02-USR-SELECTED": "USER0001",
          "CDEMO-CU02-USRID-FIRST": "USER0001",
          "CDEMO-CU02-USRID-LAST": "USER0010",
          "CDEMO-CU02-PAGE-NUM": "00000003",
          "CDEMO-CU02-NEXT-PAGE-FLG": "Y"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:50-58",
        "app/cbl/COUSR02C.cbl:107-126",
        "app/cbl/COUSR02C.cbl:250-261"
      ]
    },
    {
      "id": "pf4-clears-editable-fields",
      "purpose": "Clear the five editable fields and message to spaces while retaining the commarea selection, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CU02-USR-SELECTED": "USER0001"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "        ",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-CU02-USR-SELECTED": "USER0001"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:120-121",
        "app/cbl/COUSR02C.cbl:395-411"
      ]
    },
    {
      "id": "unhandled-pf1",
      "purpose": "Show the common invalid-key message without fetching or saving, preserving received edits.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Brown",
          "PASSWD": "NewPass!",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Brown               ",
            "PASSWD": "NewPass!",
            "USRTYPE": "A",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "USRIDIN",
          "color": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:107-138",
        "app/cpy/CSMSG01Y.cpy:17-21",
        "app/bms/COUSR02.bms:85-89"
      ]
    },
    {
      "id": "receive-error-does-not-block-cancel",
      "purpose": "Ignore RECEIVE MAPFAIL and still process PF12, as the source does; platform-dependent RECEIVE buffer contents are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C"
        },
        "cics_responses": [
          {
            "command": "RECEIVE",
            "map": "COUSR2A",
            "RESP": "MAPFAIL",
            "RESP2": 0
          }
        ]
      },
      "when": {
        "aid": "PF12",
        "map": "COUSR2A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CU02",
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:107-126",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cbl/COUSR02C.cbl:283-291"
      ]
    },
    {
      "id": "failed-read-still-compares-equal-buffer",
      "purpose": "Given the specified platform buffer after NOTFND, replace the lookup error with the no-modification message, as the source does; unspecified platforms need not leave this buffer, and multiple-cursor precedence is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": true
          }
        ],
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "NOTFND",
            "into_after": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Alice",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Please modify to update ...                                                   "
          },
          "cursor_requests": ["USRIDIN", "FNAME"],
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "User ID NOT found...                                                          "
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-245",
        "app/cbl/COUSR02C.cbl:340-345"
      ]
    },
    {
      "id": "failed-read-still-attempts-rewrite",
      "purpose": "Given the specified platform buffer after IOERR, continue comparing and attempt REWRITE despite the error flag, as the source does; numeric DISPLAY values are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics_responses": [
          {
            "command": "READ",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0,
            "into_after": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "command": "REWRITE",
            "store": "USRSEC",
            "RESP": "IOERR",
            "RESP2": 0,
            "expected_from": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Bob                 ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "USER0001",
          "FNAME": "Bob",
          "LNAME": "Smith",
          "PASSWD": "Secret12",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "USRIDIN": "USER0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Unable to Update User...                                                      "
          },
          "cursor": "FNAME",
          "color": {
            "ERRMSG": "RED"
          },
          "sends": [
            {
              "fields": {
                "ERRMSG": "Unable to lookup User...                                                      "
              }
            },
            {}
          ]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "data_changes": [],
        "output_contains": ["RESP:", "REAS:", "RESP:", "REAS:"]
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:211-245",
        "app/cbl/COUSR02C.cbl:346-352",
        "app/cbl/COUSR02C.cbl:358-389",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.