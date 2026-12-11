All scenarios are derived from source, not execution. Non-null commareas are 160 bytes; omitted input fields contain spaces or display-numeric zeros, and omitted output commarea fields remain unchanged.

For normal RECEIVE scenarios, `OPTION` is the exact two-byte received value, `OPTN012` receives 40 spaces, and map attributes use their defaults. Trailing spaces in expected strings are significant: titles and menu rows are 40 bytes; `ERRMSG` is 78 bytes. Screen clocks are local time.

Menu transfers and transaction returns explicitly pass `CARDDEMO-COMMAREA`; sign-on transfers have no COMMAREA operand. Successful SEND/XCTL commands are assumed. Platform copybooks `DFHAID` and `DFHBMSCA` are absent. Platform-dependent outcomes are identified and omitted below. There are no file or database operations, so record-found, record-not-found, and update scenarios do not apply.

```json
{
  "program": "COMEN01C",
  "scenarios": [
    {
      "id": "entry-without-commarea",
      "purpose": "Entry without a commarea immediately performs XCTL, as the source does; omit its target because uninitialized CDEMO-TO-PROGRAM is platform-dependent, with COSGN00C used only when it contains spaces or low-values.",
      "label": "not verified by execution",
      "given": {
        "commarea": null
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:77-86",
        "app/cbl/COMEN01C.cbl:196-203",
        "app/cpy/COCOM01Y.cpy:19-31"
      ]
    },
    {
      "id": "first-menu-display",
      "purpose": "Initial program context displays all eleven options, clears the option and message, and changes context to reentry without receiving a map.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "CM00",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-TRANID": "CC00",
            "CDEMO-FROM-PROGRAM": "COSGN00C",
            "CDEMO-TO-TRANID": "CM00",
            "CDEMO-TO-PROGRAM": "COMEN01C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-USER-TYPE": "U",
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-ACCT-ID": "00000000042",
            "CDEMO-CARD-NUM": "4000000000000042"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "  ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "CM00",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CARD-NUM": "4000000000000042"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:82-110",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21-98",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COMEN01.CPY:139-260",
        "app/bms/COMEN01.bms:135-149"
      ]
    },
    {
      "id": "pf3-exits-to-signon",
      "purpose": "PF3 overrides a stale destination and transfers to COSGN00C without a COMMAREA operand; it neither processes the option nor sends another menu.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-TO-PROGRAM": "COACTUPC",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "11"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:87-103",
        "app/cbl/COMEN01C.cbl:196-203",
        "app/cbl/COMEN01C.cbl:225-233"
      ]
    },
    {
      "id": "unhandled-pf1",
      "purpose": "PF1 displays the invalid-key message and echoes OPTION without ENTER normalization, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "7 "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "7 ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:92-110",
        "app/cbl/COMEN01C.cbl:208-257",
        "app/cbl/COMEN01C.cbl:262-303",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy-bms/COMEN01.CPY:127-139",
        "app/bms/COMEN01.bms:145-157"
      ]
    },
    {
      "id": "clear-ignores-receive-mapfail",
      "purpose": "CLEAR still displays the invalid-key message after RECEIVE MAPFAIL, as the source does; omit OPTION, OPTN012, and cursor because the failed receive buffer and flags are platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "U"
        },
        "cics": {
          "RECEIVE MAP(COMEN1A) MAPSET(COMEN01)": {
            "RESP": "MAPFAIL"
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "CLEAR",
        "map": "COMEN1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "U"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:92-110",
        "app/cbl/COMEN01C.cbl:208-257",
        "app/cbl/COMEN01C.cbl:262-303",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy/COMEN02Y.cpy:21-90"
      ]
    },
    {
      "id": "blank-option-becomes-zero",
      "purpose": "An all-space OPTION becomes 00 and displays the validation message; user type A avoids the subsequent regular-user table lookup.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "  "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "00",
            "ERRMSG": "Please enter a valid option number...                                         "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:190-191",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy-bms/COMEN01.CPY:127-138"
      ]
    },
    {
      "id": "option-above-eleven",
      "purpose": "12 is rejected because the active menu count is 11, despite the table declaring twelve occurrences; user type A avoids the subsequent regular-user lookup.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "12"
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "12",
            "ERRMSG": "Please enter a valid option number...                                         "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:190-191",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21-98"
      ]
    },
    {
      "id": "nonnumeric-option",
      "purpose": "Received A followed by a space is trimmed, right-justified, converted to 0A, and echoed with the validation message; user type A avoids the subsequent regular-user lookup.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "A "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "0A",
            "ERRMSG": "Please enter a valid option number...                                         "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "A"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:45-46",
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:190-191",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy-bms/COMEN01.CPY:127-138"
      ]
    },
    {
      "id": "regular-user-zero-continues-after-error",
      "purpose": "A regular user's 00 first sends the validation screen, then attempts table occurrence zero, as the source does; only the first SEND is asserted because later messages, termination, and return depend on bounds checking and adjacent storage.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-TYPE": "U"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "00"
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "occurrence": 1,
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "00",
            "ERRMSG": "Please enter a valid option number...                                         "
          },
          "cursor": "OPTION"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-143",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21-98"
      ]
    },
    {
      "id": "option-one-account-view",
      "purpose": "A trailing-space single-digit option selects account view; origin and context change while destination and business fields are preserved, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-TRANID": "OLD2",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ALICE                    ",
          "CDEMO-CUST-MNAME": "B                        ",
          "CDEMO-CUST-LNAME": "SMITH                    ",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CDEMO-LAST-MAP": "OLDMAP ",
          "CDEMO-LAST-MAPSET": "OLDSET "
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "1 "
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COACTVWC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-TRANID": "OLD2",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ALICE                    ",
          "CDEMO-CUST-MNAME": "B                        ",
          "CDEMO-CUST-LNAME": "SMITH                    ",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CDEMO-LAST-MAP": "OLDMAP ",
          "CDEMO-LAST-MAPSET": "OLDSET "
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:35-46",
        "app/cbl/COMEN01C.cbl:117-147",
        "app/cbl/COMEN01C.cbl:169-187",
        "app/cpy/COMEN02Y.cpy:25-29",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "option-two-account-update",
      "purpose": "A leading-space option becomes 02 and lets an administrator select account update.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": " 2"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COACTUPC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:31-35"
      ]
    },
    {
      "id": "option-three-card-list",
      "purpose": "An unrecognized user type still selects credit card list, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "X",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "03"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COCRDLIC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "X",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:127-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:37-41",
        "app/cpy/COCOM01Y.cpy:26-31"
      ]
    },
    {
      "id": "option-four-card-view",
      "purpose": "04 transfers a regular user to credit card view.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "04"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COCRDSLC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:43-47"
      ]
    },
    {
      "id": "option-five-card-update",
      "purpose": "05 transfers a regular user to credit card update.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "05"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COCRDUPC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:49-53"
      ]
    },
    {
      "id": "option-six-transaction-list",
      "purpose": "06 transfers a regular user to transaction list.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "06"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRN00C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:55-59"
      ]
    },
    {
      "id": "option-seven-transaction-view",
      "purpose": "07 transfers a regular user to transaction view.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "07"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRN01C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:61-65"
      ]
    },
    {
      "id": "option-eight-transaction-add",
      "purpose": "A regular user can select transaction add; the commented Admin Only description imposes no restriction, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "08"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRN02C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:127-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:67-72"
      ]
    },
    {
      "id": "option-nine-transaction-reports",
      "purpose": "09 transfers a regular user to transaction reports.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "09"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "CORPT00C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:74-78"
      ]
    },
    {
      "id": "option-ten-bill-payment",
      "purpose": "10 transfers a regular user to bill payment.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "10"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COBIL00C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:177-187",
        "app/cpy/COMEN02Y.cpy:80-84"
      ]
    },
    {
      "id": "option-eleven-installed",
      "purpose": "11 transfers to pending authorization view only after INQUIRE PROGRAM returns NORMAL.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics": {
          "INQUIRE PROGRAM(COPAUS0C)": {
            "EIBRESP": "NORMAL"
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "11"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COPAUS0C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-159",
        "app/cpy/COMEN02Y.cpy:86-90"
      ]
    },
    {
      "id": "option-eleven-unavailable",
      "purpose": "A non-NORMAL INQUIRE response displays the red not-installed message and preserves the commarea; every non-NORMAL response follows this same outcome, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics": {
          "INQUIRE PROGRAM(COPAUS0C)": {
            "EIBRESP": "PGMIDERR"
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "11"
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
          "mapset": "COMEN01",
          "erase": true,
          "fields": {
            "TRNNAME": "CM00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COMEN01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. Account View                        ",
            "OPTN002": "02. Account Update                      ",
            "OPTN003": "03. Credit Card List                    ",
            "OPTN004": "04. Credit Card View                    ",
            "OPTN005": "05. Credit Card Update                  ",
            "OPTN006": "06. Transaction List                    ",
            "OPTN007": "07. Transaction View                    ",
            "OPTN008": "08. Transaction Add                     ",
            "OPTN009": "09. Transaction Reports                 ",
            "OPTN010": "10. Bill Payment                        ",
            "OPTN011": "11. Pending Authorization View          ",
            "OPTN012": "                                        ",
            "OPTION": "11",
            "ERRMSG": "This option Pending Authorization View is not installed...                    "
          },
          "attributes": {
            "ERRMSG": {
              "color": "RED"
            }
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD1",
          "CDEMO-FROM-PROGRAM": "OLDPROG ",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-168",
        "app/cbl/COMEN01C.cbl:190-191",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:86-98",
        "app/cpy-bms/COMEN01.CPY:255-260"
      ]
    }
  ]
}
```

PROCESS-ENTER-KEY — admin-only rejection (`app/cbl/COMEN01C.cbl:136-143`): unreachable for valid selections because all eleven active menu entries have user type `U`; any apparent reachability through an invalid subscript depends on platform storage behavior.
PROCESS-ENTER-KEY — coming-soon message (`app/cbl/COMEN01C.cbl:169-176`): unreachable because no active menu program begins with `DUMMY`.
RETURN-TO-SIGNON-SCREEN — fallback assignment (`app/cbl/COMEN01C.cbl:198-199`): not independently pinned; PF3 already supplies COSGN00C, while no-commarea entry tests an uninitialized destination.
BUILD-MENU-OPTIONS — WHEN 12 and WHEN OTHER (`app/cbl/COMEN01C.cbl:295-300`): unreachable because the loop stops after the fixed active count of eleven.