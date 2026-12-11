All scenarios are source-derived. No files were modified. `DFHAID` and `DFHBMSCA` are absent from the supplied tree; symbolic key and color names are used.

Non-null commareas are 160 bytes; unspecified fields contain spaces for `PIC X` and zero digits for `PIC 9`. Fields omitted from `then.commarea` remain unchanged. Omitted input fields contain spaces at their declared lengths. Screen values describe displayed characters; LOW-VALUES display as blanks. Every screen uses mapset `CORPT00`, `ERASE`, and returns with transaction `CR00`.

`given.responses.CSUTLDTC` specifies the exact ordered helper calls and controlled results; every call uses format `YYYY-MM-DD`. Other CICS responses are NORMAL unless overridden. Queue `records` are ordered, separate 80-byte `WRITEQ TD` operations; `failed_write` identifies an unsuccessful attempt. Messages include their literal trailing padding: 78 characters on the screen, 80 in the queue. There are no file/database reads or updates, so record-found/not-found cases do not apply.

```json
{
  "program": "CORPT00C",
  "scenarios": [
    {
      "id": "no-commarea-sign-on",
      "purpose": "Direct entry without a commarea transfers to sign-on; unassigned outgoing commarea bytes are omitted because their initialization is platform-dependent.",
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
          "CDEMO-FROM-TRANID": "CR00",
          "CDEMO-FROM-PROGRAM": "CORPT00C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": []
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:172-174",
        "app/cbl/CORPT00C.cbl:540-551",
        "app/cpy/COCOM01Y.cpy:19-31"
      ]
    },
    {
      "id": "first-entry-from-menu",
      "purpose": "First entry displays the empty report form and changes the program context to reentry without receiving input.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-TRANID": "CR00",
          "CDEMO-TO-PROGRAM": "CORPT00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-TRANID": "CM00",
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-TO-TRANID": "CR00",
            "CDEMO-TO-PROGRAM": "CORPT00C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-USER-TYPE": "A",
            "CDEMO-PGM-CONTEXT": "0"
          }
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": []
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:165-181",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CORPT00C.cbl:609-628",
        "app/cpy/COCOM01Y.cpy:29-31",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/CORPT00.CPY:17-120",
        "app/bms/CORPT00.bms:80-85",
        "app/bms/CORPT00.bms:218-226"
      ]
    },
    {
      "id": "pf3-back-despite-receive-mapfail",
      "purpose": "PF3 transfers to the menu even when RECEIVE returns MAPFAIL, as the source does; received map bytes are omitted because they do not affect this transfer.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-TRANID": "CR00",
          "CDEMO-TO-PROGRAM": "CORPT00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A"
        },
        "responses": {
          "RECEIVE": {
            "RESP": "MAPFAIL",
            "RESP2": 0
          }
        }
      },
      "when": {
        "aid": "PF3",
        "map": "CORPT0A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COMEN01C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CR00",
          "CDEMO-FROM-PROGRAM": "CORPT00C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": []
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:176-189",
        "app/cbl/CORPT00C.cbl:540-551",
        "app/cbl/CORPT00C.cbl:596-604",
        "app/cpy/COCOM01Y.cpy:19-31"
      ]
    },
    {
      "id": "unsupported-pf1",
      "purpose": "An unsupported key redisplays the input with the invalid-key message and does not process an otherwise confirmed report.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": "X",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": []
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:183-195",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/CORPT00.CPY:224"
      ]
    },
    {
      "id": "enter-with-no-selection",
      "purpose": "LOW-VALUES do not select a report; selection validation precedes confirmation validation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "\u0000",
          "YEARLY": "\u0000",
          "CUSTOM": "\u0000"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Select a report type to print report...                                       "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:210-214",
        "app/cbl/CORPT00C.cbl:239-256",
        "app/cbl/CORPT00C.cbl:437-443",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "missing-start-month",
      "purpose": "The first empty custom date component stops processing before normalization, later validation, or confirmation, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Month can NOT be empty...                                        "
          },
          "cursor": "SDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:256-265",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cpy-bms/CORPT00.CPY:73-78",
        "app/cpy-bms/CORPT00.CPY:224"
      ]
    },
    {
      "id": "missing-start-day",
      "purpose": "An empty start day is reported before any later empty component; the entered month is not normalized.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "6 ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Day can NOT be empty...                                          "
          },
          "cursor": "SDTDD",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:258-272",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "missing-start-year",
      "purpose": "An empty start year is reported without normalizing the preceding month and day.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "1 ",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "6 ",
            "SDTDD": "1 ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Year can NOT be empty...                                         "
          },
          "cursor": "SDTYYYY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:258-279",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "missing-end-month",
      "purpose": "An empty end month is reported after all start-date components are present.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "1 ",
          "SDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "6 ",
            "SDTDD": "1 ",
            "SDTYYYY": "2022",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Month can NOT be empty...                                          "
          },
          "cursor": "EDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:258-286",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "missing-end-day",
      "purpose": "An empty end day is reported before the empty end year.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "1 ",
          "SDTYYYY": "2022",
          "EDTMM": "6 ",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "6 ",
            "SDTDD": "1 ",
            "SDTYYYY": "2022",
            "EDTMM": "6 ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Day can NOT be empty...                                            "
          },
          "cursor": "EDTDD",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:258-293",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "missing-end-year-low-values",
      "purpose": "LOW-VALUES in the end year are empty; all earlier date components remain unnormalized.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "1 ",
          "SDTYYYY": "2022",
          "EDTMM": "6 ",
          "EDTDD": "9 ",
          "EDTYYYY": "\u0000\u0000\u0000\u0000",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "6 ",
            "SDTDD": "1 ",
            "SDTYYYY": "2022",
            "EDTMM": "6 ",
            "EDTDD": "9 ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Year can NOT be empty...                                           "
          },
          "cursor": "EDTYYYY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:258-300",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "start-month-over-twelve",
      "purpose": "All six components are normalized before the start-month check; that error takes precedence over invalid days and the end month.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "13",
          "SDTDD": "32",
          "SDTYYYY": "2022",
          "EDTMM": "14",
          "EDTDD": "33",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "13",
            "SDTDD": "32",
            "SDTYYYY": "2022",
            "EDTMM": "14",
            "EDTDD": "33",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Not a valid Month...                                             "
          },
          "cursor": "SDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:305-336",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CORPT00C.cbl:74-75"
      ]
    },
    {
      "id": "start-day-over-thirty-one",
      "purpose": "The start-day upper bound is checked after normalizing every date component.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "32",
          "SDTYYYY": "2022",
          "EDTMM": "6 ",
          "EDTDD": "9 ",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "06",
            "SDTDD": "32",
            "SDTYYYY": "2022",
            "EDTMM": "06",
            "EDTDD": "09",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Not a valid Day...                                               "
          },
          "cursor": "SDTDD",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:305-345",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "end-month-over-twelve",
      "purpose": "An invalid end month is reported before an invalid end day and before either date-helper call.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "06",
          "SDTDD": "01",
          "SDTYYYY": "2022",
          "EDTMM": "13",
          "EDTDD": "32",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "06",
            "SDTDD": "01",
            "SDTYYYY": "2022",
            "EDTMM": "13",
            "EDTDD": "32",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Not a valid Month...                                               "
          },
          "cursor": "EDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:305-362",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "end-day-over-thirty-one",
      "purpose": "The end-day upper bound stops processing before calendar validation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "06",
          "SDTDD": "01",
          "SDTYYYY": "2022",
          "EDTMM": "06",
          "EDTDD": "32",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "06",
            "SDTDD": "01",
            "SDTYYYY": "2022",
            "EDTMM": "06",
            "EDTDD": "32",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Not a valid Day...                                                 "
          },
          "cursor": "EDTDD",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:305-371",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "zero-start-month-rejected-by-helper",
      "purpose": "Month 00 passes the local upper-bound check and is rejected by the date helper, as the source does; platform helper prose is not exposed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "2022-00-01",
              "CSUTLDTC-RESULT-SEV-CD": "0003",
              "CSUTLDTC-RESULT-MSG-NUM": "2517"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "00",
          "SDTDD": "01",
          "SDTYYYY": "2022",
          "EDTMM": "06",
          "EDTDD": "10",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "00",
            "SDTDD": "01",
            "SDTYYYY": "2022",
            "EDTMM": "06",
            "EDTDD": "10",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Not a valid date...                                              "
          },
          "cursor": "SDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:329-336",
        "app/cbl/CORPT00C.cbl:381-406",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CSUTLDTC.cbl:67",
        "app/cbl/CSUTLDTC.cbl:116-124"
      ]
    },
    {
      "id": "invalid-end-calendar-date",
      "purpose": "After a valid start date, an invalid end calendar date produces the generic end-date message; platform helper prose is not exposed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "2022-02-01",
              "CSUTLDTC-RESULT-SEV-CD": "0000",
              "CSUTLDTC-RESULT-MSG-NUM": "0000"
            },
            {
              "CSUTLDTC-DATE": "2022-02-30",
              "CSUTLDTC-RESULT-SEV-CD": "0003",
              "CSUTLDTC-RESULT-MSG-NUM": "2508"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "02",
          "SDTDD": "01",
          "SDTYYYY": "2022",
          "EDTMM": "02",
          "EDTDD": "30",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "02",
            "SDTDD": "01",
            "SDTYYYY": "2022",
            "EDTMM": "02",
            "EDTDD": "30",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "End Date - Not a valid date...                                                "
          },
          "cursor": "EDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:381-426",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CSUTLDTC.cbl:64",
        "app/cbl/CSUTLDTC.cbl:116-124"
      ]
    },
    {
      "id": "zero-year-uses-generic-date-message",
      "purpose": "Year 0000 is numeric and reaches the helper rather than the year-specific error, as the source does; platform helper prose is not exposed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "0000-06-01",
              "CSUTLDTC-RESULT-SEV-CD": "0003",
              "CSUTLDTC-RESULT-MSG-NUM": "2521"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "06",
          "SDTDD": "01",
          "SDTYYYY": "0000",
          "EDTMM": "06",
          "EDTDD": "10",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "06",
            "SDTDD": "01",
            "SDTYYYY": "0000",
            "EDTMM": "06",
            "EDTDD": "10",
            "EDTYYYY": "2022",
            "CONFIRM": "Y",
            "ERRMSG": "Start Date - Not a valid date...                                              "
          },
          "cursor": "SDTMM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:313-315",
        "app/cbl/CORPT00C.cbl:347-353",
        "app/cbl/CORPT00C.cbl:381-406",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CSUTLDTC.cbl:70",
        "app/cbl/CSUTLDTC.cbl:116-124"
      ]
    },
    {
      "id": "monthly-confirmation-required",
      "purpose": "A selected monthly report with blank confirmation asks for confirmation without writing JCL.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": "X",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Please confirm to print the Monthly report...                                 "
          },
          "cursor": "CONFIRM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:213-238",
        "app/cbl/CORPT00C.cbl:464-474",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "yearly-confirmation-required",
      "purpose": "LOW-VALUES confirmation is empty and produces the yearly confirmation message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "YEARLY": "X",
          "CONFIRM": "\u0000"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": "X",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Please confirm to print the Yearly report...                                  "
          },
          "cursor": "CONFIRM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:239-255",
        "app/cbl/CORPT00C.cbl:464-474",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "custom-confirmation-after-normalization",
      "purpose": "Custom dates are normalized and validated before the program requests confirmation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "2022-06-01",
              "CSUTLDTC-RESULT-SEV-CD": "0000",
              "CSUTLDTC-RESULT-MSG-NUM": "0000"
            },
            {
              "CSUTLDTC-DATE": "2022-06-09",
              "CSUTLDTC-RESULT-SEV-CD": "0000",
              "CSUTLDTC-RESULT-MSG-NUM": "0000"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "6 ",
          "SDTDD": "1 ",
          "SDTYYYY": "2022",
          "EDTMM": "6 ",
          "EDTDD": "9 ",
          "EDTYYYY": "2022"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": "X",
            "SDTMM": "06",
            "SDTDD": "01",
            "SDTYYYY": "2022",
            "EDTMM": "06",
            "EDTDD": "09",
            "EDTYYYY": "2022",
            "CONFIRM": " ",
            "ERRMSG": "Please confirm to print the Custom report...                                  "
          },
          "cursor": "CONFIRM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:305-327",
        "app/cbl/CORPT00C.cbl:381-435",
        "app/cbl/CORPT00C.cbl:464-474",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "invalid-confirmation-value",
      "purpose": "A confirmation other than Y, y, N, or n is quoted in the error message and the form is retained.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X",
          "CONFIRM": "?"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": "X",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "?",
            "ERRMSG": "\"?\" is not a valid value to confirm...                                        "
          },
          "cursor": "CONFIRM",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:464-494",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "decline-clears-entire-form",
      "purpose": "Lowercase n declines printing, clears every input and the message, and returns with no cancellation text, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X",
          "YEARLY": "X",
          "CUSTOM": "X",
          "SDTMM": "99",
          "SDTDD": "99",
          "SDTYYYY": "9999",
          "EDTMM": "99",
          "EDTDD": "99",
          "EDTYYYY": "9999",
          "CONFIRM": "n"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:212-238",
        "app/cbl/CORPT00C.cbl:480-483",
        "app/cbl/CORPT00C.cbl:556-591",
        "app/cbl/CORPT00C.cbl:633-646"
      ]
    },
    {
      "id": "monthly-leap-year-and-selection-precedence",
      "purpose": "Any nonblank monthly marker wins over yearly and custom; lowercase y submits the current leap-year month and ignores custom dates, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2024-02-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "?",
          "YEARLY": "X",
          "CUSTOM": "X",
          "SDTMM": "99",
          "SDTDD": "99",
          "SDTYYYY": "9999",
          "EDTMM": "99",
          "EDTDD": "99",
          "EDTYYYY": "9999",
          "CONFIRM": "y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "02/10/24",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Monthly report submitted for printing ...                                     "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               ",
              "//*                                                                             ",
              "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')                                  ",
              "//*                                                                             ",
              "//STEP10 EXEC PROC=TRANREPT                                                     ",
              "//*                                                                             ",
              "//STEP05R.SYMNAMES DD *                                                         ",
              "TRAN-CARD-NUM,263,16,ZD                                                         ",
              "TRAN-PROC-DT,305,10,CH                                                          ",
              "PARM-START-DATE,C'2024-02-01'                                                   ",
              "PARM-END-DATE,C'2024-02-29'                                                     ",
              "/*                                                                              ",
              "//STEP10R.DATEPARM DD *                                                         ",
              "2024-02-01 2024-02-29                                                           ",
              "/*                                                                              ",
              "/*EOF                                                                           "
            ]
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:81-127",
        "app/cbl/CORPT00C.cbl:212-238",
        "app/cbl/CORPT00C.cbl:445-454",
        "app/cbl/CORPT00C.cbl:478-479",
        "app/cbl/CORPT00C.cbl:496-527",
        "app/cbl/CORPT00C.cbl:609-646",
        "app/cpy/CSDAT01Y.cpy:19-23"
      ]
    },
    {
      "id": "monthly-december-year-rollover",
      "purpose": "December's end date is computed through January of the following year and remains December 31 of the current year.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-12-15 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "12/15/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Monthly report submitted for printing ...                                     "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               ",
              "//*                                                                             ",
              "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')                                  ",
              "//*                                                                             ",
              "//STEP10 EXEC PROC=TRANREPT                                                     ",
              "//*                                                                             ",
              "//STEP05R.SYMNAMES DD *                                                         ",
              "TRAN-CARD-NUM,263,16,ZD                                                         ",
              "TRAN-PROC-DT,305,10,CH                                                          ",
              "PARM-START-DATE,C'2022-12-01'                                                   ",
              "PARM-END-DATE,C'2022-12-31'                                                     ",
              "/*                                                                              ",
              "//STEP10R.DATEPARM DD *                                                         ",
              "2022-12-01 2022-12-31                                                           ",
              "/*                                                                              ",
              "/*EOF                                                                           "
            ]
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:81-127",
        "app/cbl/CORPT00C.cbl:213-238",
        "app/cbl/CORPT00C.cbl:445-454",
        "app/cbl/CORPT00C.cbl:478-479",
        "app/cbl/CORPT00C.cbl:496-527",
        "app/cbl/CORPT00C.cbl:609-646"
      ]
    },
    {
      "id": "yearly-precedes-custom",
      "purpose": "With monthly empty, any nonblank yearly marker wins over custom and submits January 1 through December 31 of the current year, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "YEARLY": "?",
          "CUSTOM": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Yearly report submitted for printing ...                                      "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               ",
              "//*                                                                             ",
              "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')                                  ",
              "//*                                                                             ",
              "//STEP10 EXEC PROC=TRANREPT                                                     ",
              "//*                                                                             ",
              "//STEP05R.SYMNAMES DD *                                                         ",
              "TRAN-CARD-NUM,263,16,ZD                                                         ",
              "TRAN-PROC-DT,305,10,CH                                                          ",
              "PARM-START-DATE,C'2022-01-01'                                                   ",
              "PARM-END-DATE,C'2022-12-31'                                                     ",
              "/*                                                                              ",
              "//STEP10R.DATEPARM DD *                                                         ",
              "2022-01-01 2022-12-31                                                           ",
              "/*                                                                              ",
              "/*EOF                                                                           "
            ]
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:81-127",
        "app/cbl/CORPT00C.cbl:239-256",
        "app/cbl/CORPT00C.cbl:445-454",
        "app/cbl/CORPT00C.cbl:478-479",
        "app/cbl/CORPT00C.cbl:496-527",
        "app/cbl/CORPT00C.cbl:633-646"
      ]
    },
    {
      "id": "custom-normalized-reversed-range",
      "purpose": "A nonblank custom marker selects custom printing; dates are normalized and a reversed range is submitted without comparison, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "2022-06-09",
              "CSUTLDTC-RESULT-SEV-CD": "0000",
              "CSUTLDTC-RESULT-MSG-NUM": "0000"
            },
            {
              "CSUTLDTC-DATE": "2022-06-01",
              "CSUTLDTC-RESULT-SEV-CD": "0000",
              "CSUTLDTC-RESULT-MSG-NUM": "0000"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "?",
          "SDTMM": "6 ",
          "SDTDD": "9 ",
          "SDTYYYY": "2022",
          "EDTMM": "6 ",
          "EDTDD": "1 ",
          "EDTYYYY": "2022",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Custom report submitted for printing ...                                      "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               ",
              "//*                                                                             ",
              "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')                                  ",
              "//*                                                                             ",
              "//STEP10 EXEC PROC=TRANREPT                                                     ",
              "//*                                                                             ",
              "//STEP05R.SYMNAMES DD *                                                         ",
              "TRAN-CARD-NUM,263,16,ZD                                                         ",
              "TRAN-PROC-DT,305,10,CH                                                          ",
              "PARM-START-DATE,C'2022-06-09'                                                   ",
              "PARM-END-DATE,C'2022-06-01'                                                     ",
              "/*                                                                              ",
              "//STEP10R.DATEPARM DD *                                                         ",
              "2022-06-09 2022-06-01                                                           ",
              "/*                                                                              ",
              "/*EOF                                                                           "
            ]
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:81-127",
        "app/cbl/CORPT00C.cbl:256",
        "app/cbl/CORPT00C.cbl:305-435",
        "app/cbl/CORPT00C.cbl:445-454",
        "app/cbl/CORPT00C.cbl:478-479",
        "app/cbl/CORPT00C.cbl:496-527",
        "app/cbl/CORPT00C.cbl:633-646"
      ]
    },
    {
      "id": "custom-ignores-helper-message-2513",
      "purpose": "Nonzero severity with message 2513 is ignored for both dates and the unchanged dates are submitted, as the source does; platform helper prose is not exposed.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "CSUTLDTC": [
            {
              "CSUTLDTC-DATE": "1400-01-01",
              "CSUTLDTC-RESULT-SEV-CD": "0003",
              "CSUTLDTC-RESULT-MSG-NUM": "2513"
            },
            {
              "CSUTLDTC-DATE": "1400-12-31",
              "CSUTLDTC-RESULT-SEV-CD": "0003",
              "CSUTLDTC-RESULT-MSG-NUM": "2513"
            }
          ]
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "CUSTOM": "X",
          "SDTMM": "01",
          "SDTDD": "01",
          "SDTYYYY": "1400",
          "EDTMM": "12",
          "EDTDD": "31",
          "EDTYYYY": "1400",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": " ",
            "ERRMSG": "Custom report submitted for printing ...                                      "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               ",
              "//*                                                                             ",
              "//JOBLIB JCLLIB ORDER=('AWS.M2.CARDDEMO.PROC')                                  ",
              "//*                                                                             ",
              "//STEP10 EXEC PROC=TRANREPT                                                     ",
              "//*                                                                             ",
              "//STEP05R.SYMNAMES DD *                                                         ",
              "TRAN-CARD-NUM,263,16,ZD                                                         ",
              "TRAN-PROC-DT,305,10,CH                                                          ",
              "PARM-START-DATE,C'1400-01-01'                                                   ",
              "PARM-END-DATE,C'1400-12-31'                                                     ",
              "/*                                                                              ",
              "//STEP10R.DATEPARM DD *                                                         ",
              "1400-01-01 1400-12-31                                                           ",
              "/*                                                                              ",
              "/*EOF                                                                           "
            ]
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:81-127",
        "app/cbl/CORPT00C.cbl:388-435",
        "app/cbl/CORPT00C.cbl:445-454",
        "app/cbl/CORPT00C.cbl:478-479",
        "app/cbl/CORPT00C.cbl:496-527",
        "app/cbl/CORPT00C.cbl:633-646",
        "app/cbl/CSUTLDTC.cbl:66",
        "app/cbl/CSUTLDTC.cbl:116-124"
      ]
    },
    {
      "id": "tdq-first-write-fails",
      "purpose": "A non-NORMAL first WRITEQ stops submission and preserves the form; numeric console diagnostic rendering is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "WRITEQ TD": {
            "fail_at": 1,
            "RESP": "QIDERR",
            "RESP2": 0
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "MONTHLY": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": "X",
            "YEARLY": " ",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Unable to Write TDQ (JOBS)...                                                 "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [],
            "failed_write": {
              "body": "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "RESP": "QIDERR",
              "RESP2": 0
            },
            "attempt_count": 1
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY",
          "RESP:",
          "REAS:"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:83-84",
        "app/cbl/CORPT00C.cbl:213-238",
        "app/cbl/CORPT00C.cbl:476-508",
        "app/cbl/CORPT00C.cbl:515-535",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    },
    {
      "id": "tdq-failure-after-written-prefix",
      "purpose": "A later non-NORMAL WRITEQ leaves the successful prefix and stops immediately without retry or success message, as the source does; numeric console diagnostic rendering is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "responses": {
          "WRITEQ TD": {
            "fail_at": 3,
            "RESP": "DISABLED",
            "RESP2": 0
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "CORPT0A",
        "fields": {
          "YEARLY": "X",
          "CONFIRM": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CORPT0A",
          "fields": {
            "TRNNAME": "CR00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "CORPT00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "MONTHLY": " ",
            "YEARLY": "X",
            "CUSTOM": " ",
            "SDTMM": "  ",
            "SDTDD": "  ",
            "SDTYYYY": "    ",
            "EDTMM": "  ",
            "EDTDD": "  ",
            "EDTYYYY": "    ",
            "CONFIRM": "Y",
            "ERRMSG": "Unable to Write TDQ (JOBS)...                                                 "
          },
          "cursor": "MONTHLY",
          "colors": {
            "ERRMSG": "RED"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CR00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "messages": [
          {
            "queue": "JOBS",
            "operation": "WRITEQ TD",
            "length": 80,
            "records": [
              "//TRNRPT00 JOB 'TRAN REPORT',CLASS=A,MSGCLASS=0,                                ",
              "// NOTIFY=&SYSUID                                                               "
            ],
            "failed_write": {
              "body": "//*                                                                             ",
              "RESP": "DISABLED",
              "RESP2": 0
            },
            "attempt_count": 3
          }
        ],
        "data_changes": [],
        "output_contains": [
          "PROCESS ENTER KEY",
          "RESP:",
          "REAS:"
        ]
      },
      "evidence": [
        "app/cbl/CORPT00C.cbl:83-88",
        "app/cbl/CORPT00C.cbl:239-255",
        "app/cbl/CORPT00C.cbl:476-508",
        "app/cbl/CORPT00C.cbl:515-535",
        "app/cbl/CORPT00C.cbl:556-591"
      ]
    }
  ]
}
```

- `MAIN-PARA` — final RETURN at `app/cbl/CORPT00C.cbl:199-202` is unreachable under normal CICS semantics: preceding paths terminate through XCTL or SEND followed by RETURN.
- `PROCESS-ENTER-KEY` — year-specific messages at `app/cbl/CORPT00C.cbl:347-353` and `app/cbl/CORPT00C.cbl:373-379` are unreachable after successful numeric conversion and movement back to the input fields. Results or exceptions from malformed `NUMVAL-C` arguments are runtime-dependent and have no source-defined handler.
- `RETURN-TO-PREV-SCREEN` — fallback target at `app/cbl/CORPT00C.cbl:542-544` is unreachable from the entry point because both callers explicitly assign a nonblank target.
- `SEND-TRNRPT-SCREEN` — non-ERASE branch at `app/cbl/CORPT00C.cbl:570-577` is unreachable because the flag is set to YES on every entry and never changed.
- `SUBMIT-JOB-TO-INTRDR` — blank/LOW-VALUES and 1000-record termination alternatives at `app/cbl/CORPT00C.cbl:498-504` cannot occur with intact source-defined JOB-DATA: record 17 is `/*EOF` and terminates the loop after being written.