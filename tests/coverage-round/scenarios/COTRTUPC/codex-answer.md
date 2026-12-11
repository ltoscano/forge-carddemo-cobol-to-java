These are additions to the existing scenarios. Unspecified incoming commarea fields use COBOL `INITIALIZE` defaults. Screen attributes use source constants because IBM’s attribute-definition copybook is absent. Displayed messages include their full padding: `INFOMSG` is 45 characters; `ERRMSG` is 78.

The blank-message branch of 3390 is unreachable through 3000: 3250 always supplies a message first. A failed SEND does not determine the terminal’s resulting display.

```json
{
  "program": "COTRTUPC",
  "scenarios": [
    {
      "id": "initial-pf2-renders-complete-search-screen",
      "purpose": "Run the complete send sequence on first entry; initialization clears the invalid PF2 message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2024-02-29 23:59:58"
      },
      "when": {
        "aid": "PF2",
        "map": "CTRTUPA",
        "fields": {
          "TRTYPCD": "77",
          "TRTYDSC": "Ignored"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "02/29/24",
            "CURTIME": "23:59:58",
            "TRTYPCD": "  ",
            "TRTYDSC": "                                                  ",
            "INFOMSG": "Enter transaction type to be maintained      ",
            "ERRMSG": "                                                                              ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYPCD",
          "editable": ["TRTYPCD"],
          "visible_legends": ["FKEYS"],
          "attributes": {
            "TRTYPCD": "DFHBMFSE",
            "TRTYDSC": "DFHBMPRF",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "    ",
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-TO-TRANID": "    ",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "        ",
          "CDEMO-USER-TYPE": " ",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000000",
          "CDEMO-CUST-FNAME": "                         ",
          "CDEMO-CUST-MNAME": "                         ",
          "CDEMO-CUST-LNAME": "                         ",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-ACCT-STATUS": " ",
          "CDEMO-CARD-NUM": "0000000000000000",
          "CDEMO-LAST-MAP": "       ",
          "CDEMO-LAST-MAPSET": "       ",
          "TTUP-CHANGE-ACTION": "\u0000",
          "TTUP-OLD-TTYP-TYPE": "  ",
          "TTUP-OLD-TTYP-TYPE-DESC": "                                                  ",
          "TTUP-NEW-TTYP-TYPE": "  ",
          "TTUP-NEW-TTYP-TYPE-DESC": "                                                  "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:366-374",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:465-478",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1089-1105",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1110-1132",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1140-1148",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1213-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1271-1313",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1386-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1428-1441",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/app-transaction-type-db2/bms/COTRTUP.bms:111-135"
      ]
    },
    {
      "id": "pf1-detail-redisplay-preserves-original-leading-spaces",
      "purpose": "Show original values verbatim and clear saved proposed values after invalid PF1, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "S",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "77",
          "TTUP-NEW-TTYP-TYPE-DESC": "Proposed 7                                        "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "CTRTUPA",
        "fields": {
          "TRTYPCD": "99",
          "TRTYDSC": "Ignored"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "TRTYPCD": "07",
            "TRTYDSC": "  Fee!                                            ",
            "INFOMSG": "Enter transaction type to be maintained      ",
            "ERRMSG": "Invalid key pressed                                                           ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYDSC",
          "editable": ["TRTYDSC"],
          "visible_legends": ["FKEYS", "FKEY04", "FKEY12"],
          "attributes": {
            "TRTYPCD": "DFHBMPRF",
            "TRTYDSC": "DFHBMFSE",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "S",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "  ",
          "TTUP-NEW-TTYP-TYPE-DESC": "                                                  "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:352-362",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:376-380",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:539-542",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1149-1156",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1185-1193",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1221-1225",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1251-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1285-1290",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1315-1322",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1397-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    },
    {
      "id": "pf2-creation-redisplay-uses-saved-new-values",
      "purpose": "Invalid PF2 during creation displays saved new values and ignores typed replacements, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "R",
          "TTUP-OLD-TTYP-TYPE": "  ",
          "TTUP-OLD-TTYP-TYPE-DESC": "                                                  ",
          "TTUP-NEW-TTYP-TYPE": "77",
          "TTUP-NEW-TTYP-TYPE-DESC": "Draft 7                                           "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF2",
        "map": "CTRTUPA",
        "fields": {
          "TRTYPCD": "88",
          "TRTYDSC": "Replacement"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "TRTYPCD": "77",
            "TRTYDSC": "Draft 7                                           ",
            "INFOMSG": "  Enter new transaction type details.        ",
            "ERRMSG": "Invalid key pressed                                                           ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYDSC",
          "editable": ["TRTYDSC"],
          "visible_legends": ["FKEYS", "FKEY12"],
          "attributes": {
            "TRTYPCD": "DFHBMPRF",
            "TRTYDSC": "DFHBMFSE",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "R",
          "TTUP-OLD-TTYP-TYPE": "  ",
          "TTUP-OLD-TTYP-TYPE-DESC": "                                                  ",
          "TTUP-NEW-TTYP-TYPE": "77",
          "TTUP-NEW-TTYP-TYPE-DESC": "Draft 7                                           "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:539-542",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1157-1164",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1197-1202",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1235-1236",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1251-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1285-1290",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1315-1322",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1397-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    },
    {
      "id": "pf4-pending-save-keeps-all-input-protected",
      "purpose": "Reject PF4 during save confirmation and keep both transaction fields protected, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "N",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "07",
          "TTUP-NEW-TTYP-TYPE-DESC": "Proposed 7                                        "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "CTRTUPA",
        "fields": {
          "TRTYDSC": "Ignored"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "TRTYPCD": "07",
            "TRTYDSC": "Proposed 7                                        ",
            "INFOMSG": "   Changes validated.Press F5 to save        ",
            "ERRMSG": "Invalid key pressed                                                           ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYDSC",
          "editable": [],
          "visible_legends": ["FKEYS", "FKEY05", "FKEY12"],
          "attributes": {
            "TRTYPCD": "DFHBMPRF",
            "TRTYDSC": "DFHBMPRF",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "N",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "07",
          "TTUP-NEW-TTYP-TYPE-DESC": "Proposed 7                                        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:539-542",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1157-1164",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1197-1202",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1237-1238",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1251-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1271-1273",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1291-1295",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1315-1322",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1368-1372",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1386-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    },
    {
      "id": "signed-detail-key-no-change-restores-editable-original",
      "purpose": "Normalize a signed detail key, bypass punctuation validation for unchanged text, and restore the editable original description, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "S",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "  ",
          "TTUP-NEW-TTYP-TYPE-DESC": "                                                  "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CTRTUPA",
        "fields": {
          "TRTYPCD": "+7",
          "TRTYDSC": "Fee!"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "TRTYPCD": "07",
            "TRTYDSC": "  Fee!                                            ",
            "INFOMSG": "Enter transaction type to be maintained      ",
            "ERRMSG": "No change detected with respect to values fetched.                            ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYDSC",
          "editable": ["TRTYDSC"],
          "visible_legends": ["FKEYS", "FKEY04", "FKEY12"],
          "attributes": {
            "TRTYPCD": "DFHBMPRF",
            "TRTYDSC": "DFHBMFSE",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "S",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "  ",
          "TTUP-NEW-TTYP-TYPE-DESC": "                                                  "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:548-555",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:625-635",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:663-683",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:712-750",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:783-811",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:820-841",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:934-972",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1023-1030",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1149-1156",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1185-1193",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1285-1290",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1315-1322",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1377-1381",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    },
    {
      "id": "review-state-invalid-key-gets-bright-fallback-info",
      "purpose": "State V with invalid PF2 displays original values and a bright fallback search prompt, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "V",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "77",
          "TTUP-NEW-TTYP-TYPE-DESC": "Draft 7                                           "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF2",
        "map": "CTRTUPA",
        "fields": {
          "TRTYPCD": "88",
          "TRTYDSC": "Ignored"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTUPA",
          "mapset": "COTRTUP",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CTTU",
            "PGMNAME": "COTRTUPC",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00",
            "TRTYPCD": "07",
            "TRTYDSC": "  Fee!                                            ",
            "INFOMSG": "Enter transaction type to be maintained      ",
            "ERRMSG": "Invalid key pressed                                                           ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEY04": "F4=Delete",
            "FKEY05": "F5=Save ",
            "FKEY06": "F6=Add",
            "FKEY12": "F12=Cancel"
          },
          "cursor": "TRTYPCD",
          "editable": ["TRTYPCD"],
          "visible_legends": ["FKEYS"],
          "attributes": {
            "TRTYPCD": "DFHBMFSE",
            "TRTYDSC": "DFHBMPRF",
            "INFOMSG": "DFHBMASB"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "V",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "  ",
          "TTUP-NEW-TTYP-TYPE-DESC": "                                                  "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:305-306",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:352-362",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:539-542",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1165-1168",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1185-1193",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1213-1247",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1251-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1296-1297",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1323-1325",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1386-1392",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1397-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    },
    {
      "id": "send-lengerr-still-returns-pending-save-context",
      "purpose": "Ignore a nonnormal SEND response and return saved context, as the source does; omit terminal display because its resulting state is platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "N",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "07",
          "TTUP-NEW-TTYP-TYPE-DESC": "Proposed 7                                        "
        },
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {
            "command": "SEND MAP",
            "RESP": "LENGERR"
          }
        ]
      },
      "when": {
        "aid": "PF2",
        "map": "CTRTUPA",
        "fields": {
          "TRTYDSC": "Ignored"
        }
      },
      "then": {
        "messages": [
          {
            "kind": "CICS SEND MAP",
            "map": "CTRTUPA",
            "mapset": "COTRTUP",
            "from": "CTRTUPAO",
            "erase": true,
            "freekb": true,
            "cursor": "TRTYDSC",
            "fields": {
              "TRNNAME": "CTTU",
              "PGMNAME": "COTRTUPC",
              "TITLE01": "      AWS Mainframe Modernization       ",
              "TITLE02": "              CardDemo                  ",
              "CURDATE": "06/10/22",
              "CURTIME": "10:00:00",
              "TRTYPCD": "07",
              "TRTYDSC": "Proposed 7                                        ",
              "INFOMSG": "   Changes validated.Press F5 to save        ",
              "ERRMSG": "Invalid key pressed                                                           "
            },
            "attributes": {
              "TRTYPCD": "DFHBMPRF",
              "TRTYDSC": "DFHBMPRF",
              "INFOMSG": "DFHBMASB",
              "FKEYS": "DFHBMASB",
              "FKEY05": "DFHBMASB",
              "FKEY12": "DFHBMASB"
            }
          }
        ],
        "transfer": {
          "kind": "RETURN",
          "transid": "CTTU",
          "length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "TTUP-CHANGE-ACTION": "N",
          "TTUP-OLD-TTYP-TYPE": "07",
          "TTUP-OLD-TTYP-TYPE-DESC": "  Fee!                                            ",
          "TTUP-NEW-TTYP-TYPE": "07",
          "TTUP-NEW-TTYP-TYPE-DESC": "Proposed 7                                        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:203-208",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:582-608",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:539-542",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1089-1105",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1110-1132",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1157-1164",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1197-1202",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1237-1264",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1291-1295",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1315-1322",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1368-1372",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1386-1421",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1428-1441",
        "app/app-transaction-type-db2/cbl/COTRTUPC.cbl:559-571"
      ]
    }
  ]
}
```

None of the seven requested paragraphs remains uncovered.