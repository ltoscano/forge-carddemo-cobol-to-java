These are source-derived scenarios; no files were modified. Unspecified commarea fields start as spaces or picture-sized numeric zeros and remain unchanged unless stated. `when.fields` represents data delivered by BMS RECEIVE, including protected FSET fields.

All screen sends use mapset `COMEN01` with `ERASE`. Strings retain literal padding; `ERRMSG` is 78 characters. Successful menu transfers and transaction returns pass the complete `CARDDEMO-COMMAREA`; signon transfers specify no COMMAREA. There is no file or database I/O.

`DFHAID` and `DFHBMSCA` are unavailable in the supplied tree, so keys and colours use symbolic names. Initial working-storage assumptions are explicit. The regular-user zero-option scenario asserts only the message sent before an invalid subscript; subsequent behaviour depends on compiler/platform handling.

```json
{
  "program": "COMEN01C",
  "scenarios": [
    {
      "id": "entry-without-commarea",
      "purpose": "With an initially blank destination, first entry transfers to signon without a COMMAREA; initial storage is an explicit platform assumption.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "initial_working_storage": {
          "CDEMO-TO-PROGRAM": "        "
        }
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
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:82-84",
        "app/cbl/COMEN01C.cbl:196-203",
        "app/cpy/COCOM01Y.cpy:21-24"
      ]
    },
    {
      "id": "entry-without-commarea-keeps-nonblank-destination",
      "purpose": "First entry sets FROM-PROGRAM rather than TO-PROGRAM, so an initially nonblank destination is used without a COMMAREA, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "initial_working_storage": {
          "CDEMO-TO-PROGRAM": "COACTVWC"
        }
      },
      "when": {
        "link": {
          "commarea": null
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COACTVWC"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:82-84",
        "app/cbl/COMEN01C.cbl:198-203"
      ]
    },
    {
      "id": "first-entry-displays-menu",
      "purpose": "A supplied commarea with context zero displays all eleven options, leaves the twelfth row blank, and returns with context one.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "SG00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "CM00",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-TRANID": "SG00",
            "CDEMO-FROM-PROGRAM": "COSGN00C",
            "CDEMO-TO-TRANID": "CM00",
            "CDEMO-TO-PROGRAM": "COMEN01C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-USER-TYPE": "U",
            "CDEMO-PGM-CONTEXT": "0"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
          "CDEMO-FROM-TRANID": "SG00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "CM00",
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:77-90",
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COCOM01Y.cpy:29-31",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41",
        "app/bms/COMEN01.bms:135-157"
      ]
    },
    {
      "id": "pf3-exits-despite-receive-mapfail",
      "purpose": "PF3 ignores the RECEIVE response, replaces the prior destination with COSGN00C, and transfers without a COMMAREA, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-TO-PROGRAM": "COACTVWC"
        },
        "cics_responses": [
          {
            "command": "RECEIVE",
            "map": "COMEN1A",
            "RESP": "MAPFAIL"
          }
        ]
      },
      "when": {
        "aid": "PF3",
        "map": "COMEN1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:92-98",
        "app/cbl/COMEN01C.cbl:196-203",
        "app/cbl/COMEN01C.cbl:225-233"
      ]
    },
    {
      "id": "unsupported-pf1-redisplays-and-preserves-twelfth-row",
      "purpose": "PF1 displays the 40-character invalid-key message plus 38 spaces, preserves received OPTION and the unrebuilt twelfth row, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "08",
          "OPTN012": "STALE TWELFTH OPTION                    "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
            "OPTN012": "STALE TWELFTH OPTION                    ",
            "OPTION": "08",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:92-110",
        "app/cbl/COMEN01C.cbl:208-233",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy-bms/COMEN01.CPY:121-139",
        "app/cpy-bms/COMEN01.CPY:243-260",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41"
      ]
    },
    {
      "id": "blank-option-normalizes-to-zero",
      "purpose": "For an admin user, two spaces normalize to 00 and display the 37-character validation message plus 41 spaces without accessing an invalid menu subscript.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "  ",
          "OPTN012": "                                        "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:94-95",
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COCOM01Y.cpy:26-31",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy-bms/COMEN01.CPY:127-138",
        "app/cpy-bms/COMEN01.CPY:254-260",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41"
      ]
    },
    {
      "id": "option-twelve-exceeds-menu-count",
      "purpose": "Option 12 is rejected even though the copybook declares twelve occurrences; the populated menu count is eleven, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "12",
          "OPTN012": "                                        "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy/COMEN02Y.cpy:21",
        "app/cpy/COMEN02Y.cpy:94-98",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41"
      ]
    },
    {
      "id": "nonnumeric-option-is-rejected",
      "purpose": "Nonnumeric RECEIVE data AA is moved through the unsigned DISPLAY option field and redisplayed with the validation message; admin type avoids the later invalid subscript.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "AA",
          "OPTN012": "                                        "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
            "OPTION": "AA",
            "ERRMSG": "Please enter a valid option number...                                         "
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CM00"
        },
        "commarea": {
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:45-46",
        "app/cbl/COMEN01C.cbl:107-110",
        "app/cbl/COMEN01C.cbl:117-145",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cbl/COMEN01C.cbl:238-303",
        "app/cpy-bms/COMEN01.CPY:132",
        "app/cpy-bms/COMEN01.CPY:254-260",
        "app/cpy/COMEN02Y.cpy:21-90",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41"
      ]
    },
    {
      "id": "regular-user-zero-sends-error-before-invalid-subscript",
      "purpose": "A regular user's zero option sends the validation message before accessing occurrence zero, as the source does; final screen, transfer and diagnostic are omitted because subsequent behaviour is platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "00",
          "OPTN012": "                                        "
        }
      },
      "then": {
        "output_contains": [
          "Please enter a valid option number...                                         "
        ]
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-142",
        "app/cbl/COMEN01C.cbl:208-220",
        "app/cpy/COCOM01Y.cpy:26-28",
        "app/cpy/COMEN02Y.cpy:94-98"
      ]
    },
    {
      "id": "option-one-trims-trailing-space-and-transfers-account-view",
      "purpose": "A trailing space normalizes to option 01; the transfer changes only FROM-TRANID, FROM-PROGRAM and context while preserving every other commarea field.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "SG00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "SG00",
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ALICE                    ",
          "CDEMO-CUST-MNAME": "B                        ",
          "CDEMO-CUST-LNAME": "SMITH                    ",
          "CDEMO-ACCT-ID": "00000000456",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000000000000123",
          "CDEMO-LAST-MAP": "COACTVA",
          "CDEMO-LAST-MAPSET": "COACTVW"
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
          "CDEMO-TO-TRANID": "SG00",
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "ALICE                    ",
          "CDEMO-CUST-MNAME": "B                        ",
          "CDEMO-CUST-LNAME": "SMITH                    ",
          "CDEMO-ACCT-ID": "00000000456",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "4000000000000123",
          "CDEMO-LAST-MAP": "COACTVA",
          "CDEMO-LAST-MAPSET": "COACTVW"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:92-95",
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:25-29",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "option-two-replaces-leading-space-and-transfers-account-update",
      "purpose": "A leading space is replaced with zero to select option 02 and transfer to account update.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:31-35"
      ]
    },
    {
      "id": "option-three-transfers-credit-card-list",
      "purpose": "Option 03 transfers to the credit card list with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:37-41"
      ]
    },
    {
      "id": "option-four-transfers-credit-card-view",
      "purpose": "Option 04 transfers to the credit card view with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:43-47"
      ]
    },
    {
      "id": "option-five-transfers-credit-card-update",
      "purpose": "Option 05 transfers to credit card update with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:49-53"
      ]
    },
    {
      "id": "option-six-transfers-transaction-list",
      "purpose": "Option 06 transfers to the transaction list with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:55-59"
      ]
    },
    {
      "id": "option-seven-transfers-transaction-view",
      "purpose": "Option 07 transfers to the transaction view with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:61-65"
      ]
    },
    {
      "id": "option-eight-allows-regular-user-transaction-add",
      "purpose": "A regular user may select Transaction Add because its active menu entry has user type U, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:67-72"
      ]
    },
    {
      "id": "option-nine-transfers-transaction-reports",
      "purpose": "Option 09 transfers to transaction reports with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:74-78"
      ]
    },
    {
      "id": "option-ten-transfers-bill-payment",
      "purpose": "Option 10 transfers to bill payment with the menu origin and context zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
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
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COMEN01C.cbl:117-129",
        "app/cbl/COMEN01C.cbl:136-187",
        "app/cpy/COMEN02Y.cpy:80-84"
      ]
    },
    {
      "id": "option-eleven-installed-transfers-pending-authorizations",
      "purpose": "Option 11 transfers to COPAUS0C only when INQUIRE PROGRAM returns NORMAL.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "cics_responses": [
          {
            "command": "INQUIRE PROGRAM",
            "program": "COPAUS0C",
            "EIBRESP": "NORMAL"
          }
        ]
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
      "id": "option-eleven-not-installed-redisplays-red-message",
      "purpose": "A non-NORMAL inquiry displays the full multiword option name in a red 58-character message plus 20 spaces and preserves commarea origin and context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "OLD0",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {
            "command": "INQUIRE PROGRAM",
            "program": "COPAUS0C",
            "EIBRESP": "PGMIDERR"
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COMEN1A",
        "fields": {
          "OPTION": "11",
          "OPTN012": "                                        "
        }
      },
      "then": {
        "screen": {
          "map": "COMEN1A",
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
          "CDEMO-FROM-TRANID": "OLD0",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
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
        "app/cpy/COMEN02Y.cpy:86-90",
        "app/cpy-bms/COMEN01.CPY:256-260",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:18-41"
      ]
    }
  ]
}
```

None: every procedure paragraph is covered. Within PROCESS-ENTER-KEY, the Admin Only message branch (`app/cbl/COMEN01C.cbl:136-142`) and DUMMY message branch (`app/cbl/COMEN01C.cbl:169-176`) are unreachable with the supplied menu entries (`app/cpy/COMEN02Y.cpy:25-90`). Within BUILD-MENU-OPTIONS, option 12 and WHEN OTHER (`app/cbl/COMEN01C.cbl:297-300`) are unreachable because the count is 11 (`app/cpy/COMEN02Y.cpy:21`).