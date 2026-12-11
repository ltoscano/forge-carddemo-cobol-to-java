`USRSEC` means `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS`. Unless overridden, CICS commands succeed; present and absent records produce READ responses 0 and 13 respectively.

`screen.fields` contains visible field values; `screen.map_data` records the exact credential bytes sent to BMS. PASSWD remains hidden by `DRK`. `\u0000` denotes LOW-VALUES. ERRMSG values contain their complete 78-character padding; plain text is 80 characters.

APPLID, SYSID, and unassigned working COMMAREA bytes are omitted because their values are platform-dependent. Incoming DFHCOMMAREA is never copied into CARDDEMO-COMMAREA. The referenced system copybooks DFHAID and DFHBMSCA are absent from `legacy/`.

`map_buffer_after_receive` stipulates returned data independently of terminal input, including after a RECEIVE error. Input lengths are nonnegative before the program sets its cursor. All clocks specify local time.

```json
{
  "program": "COSGN00C",
  "scenarios": [
    {
      "id": "first-entry",
      "purpose": "Display the initial sign-on screen without receiving credentials; omit platform APPLID/SYSID and unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "ignored ", "PASSWD": "ignored "}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "                                                                              ",
            "USERID": "        "
          },
          "map_data": {
            "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
          },
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/bms/COSGN00.bms:19-28",
        "app/bms/COSGN00.bms:156-180"
      ]
    },
    {
      "id": "pf3-exit",
      "purpose": "Send the 80-byte thank-you text and terminate with a plain RETURN, without scheduling CC00 or passing COMMAREA.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "ZZ99",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": []
      },
      "when": {
        "aid": "PF3",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": "password"}
      },
      "then": {
        "messages": [
          {
            "kind": "SEND TEXT",
            "text": "Thank you for using CardDemo application...                                     ",
            "length": 80,
            "erase": true,
            "freekb": true
          }
        ],
        "transfer": {"kind": "RETURN"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:38",
        "app/cbl/COSGN00C.cbl:85-90",
        "app/cbl/COSGN00C.cbl:162-172",
        "app/cpy/CSMSG01Y.cpy:17-19"
      ]
    },
    {
      "id": "unsupported-pf1",
      "purpose": "Reject PF1 without receiving typed credentials, as the source does; omit platform IDs and untouched map/COMMAREA fields and cursor.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "ZZ99",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": "password"}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "both-credentials-spaces",
      "purpose": "User-ID validation takes priority and skips READ, but still assigns CDEMO-USER-ID after sending the error, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "        ", "PASSWD": "        "}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Please enter User ID ...                                                      ",
            "USERID": "        "
          },
          "map_data": {"USERID": "        ", "PASSWD": "        "},
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "        "},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "low-user-id-after-receive-error",
      "purpose": "Ignore RECEIVE RESP/RESP2 and validate the stipulated low-value USERID buffer, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "RECEIVE", "map": "COSGN0A", "RESP": 36, "RESP2": 99}
        ],
        "map_buffer_after_receive": {
          "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "PASSWD": "password"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "", "PASSWD": "password"}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Please enter User ID ...                                                      ",
            "USERID": "        "
          },
          "map_data": {
            "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "password"
          },
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24",
        "app/bms/COSGN00.bms:156-180"
      ]
    },
    {
      "id": "password-spaces",
      "purpose": "Reject an all-space password and skip READ; still uppercase CDEMO-USER-ID after sending the error, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": "        "}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Please enter Password ...                                                     ",
            "USERID": "admin001"
          },
          "map_data": {"USERID": "admin001", "PASSWD": "        "},
          "cursor": "PASSWD"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "ADMIN001"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:117-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "password-low-values",
      "purpose": "Reject an all-low-value password and skip READ; still assign uppercase CDEMO-USER-ID, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "map_buffer_after_receive": {
          "USERID": "admin001",
          "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": ""}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Please enter Password ...                                                     ",
            "USERID": "admin001"
          },
          "map_data": {
            "USERID": "admin001",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
          },
          "cursor": "PASSWD"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "ADMIN001"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:117-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "admin-sign-on",
      "purpose": "Uppercase both credentials, READ the uppercase eight-byte key, and transfer type A to administration; omit unassigned COMMAREA bytes because incoming DFHCOMMAREA is never copied.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "ZZ99",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "ADMIN001",
            "fields": {
              "SEC-USR-ID": "ADMIN001",
              "SEC-USR-PWD": "PASSWORD",
              "SEC-USR-TYPE": "A"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": "password"}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C",
          "commarea": "CARDDEMO-COMMAREA"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:80-87",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:211-240",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "user-sign-on",
      "purpose": "Transfer stored type U to the regular menu and reset context; omit unassigned COMMAREA bytes because incoming DFHCOMMAREA is never copied.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "ZZ99",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-PWD": "PASSWORD",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "user0001", "PASSWD": "password"}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COMEN01C",
          "commarea": "CARDDEMO-COMMAREA"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:80-87",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:211-240",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "short-credentials-and-lowercase-type",
      "purpose": "Accept short padded credentials, preserve leading spaces, and send stored lowercase type a to COMEN01C, as the source does; omit unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": " BOB    ",
            "fields": {
              "SEC-USR-ID": " BOB    ",
              "SEC-USR-PWD": "P       ",
              "SEC-USR-TYPE": "a"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": " bob    ", "PASSWD": "p       "}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COMEN01C",
          "commarea": "CARDDEMO-COMMAREA"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": " BOB    ",
          "CDEMO-USER-TYPE": "a",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:211-240",
        "app/cpy/COCOM01Y.cpy:21-31",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "wrong-password",
      "purpose": "Redisplay original lowercase credentials with a password error; PASSWD stays hidden and is not cleared, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "ADMIN001",
            "fields": {
              "SEC-USR-ID": "ADMIN001",
              "SEC-USR-PWD": "PASSWORD",
              "SEC-USR-TYPE": "A"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "admin001", "PASSWD": "badpass "}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Wrong Password. Try again ...                                                 ",
            "USERID": "admin001"
          },
          "map_data": {"USERID": "admin001", "PASSWD": "badpass "},
          "cursor": "PASSWD"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "ADMIN001"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:132-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-245",
        "app/cpy-bms/COSGN00.CPY:67-85",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24",
        "app/bms/COSGN00.bms:175-180"
      ]
    },
    {
      "id": "stored-lowercase-password",
      "purpose": "Reject even an exact typed match to a lowercase stored password because only input is uppercased, as the source does; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-PWD": "password",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "USER0001", "PASSWD": "password"}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Wrong Password. Try again ...                                                 ",
            "USERID": "USER0001"
          },
          "map_data": {"USERID": "USER0001", "PASSWD": "password"},
          "cursor": "PASSWD"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "USER0001"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:132-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:221-245",
        "app/cpy/CSUSR01Y.cpy:21",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "user-not-found",
      "purpose": "READ RESP=13 reports missing user and retains typed credentials; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {"store": "USRSEC", "key": "GHOST   ", "absent": true}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "ghost   ", "PASSWD": "password"}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "User not found. Try again ...                                                 ",
            "USERID": "ghost   "
          },
          "map_data": {"USERID": "ghost   ", "PASSWD": "password"},
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "GHOST   "},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:132-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-221",
        "app/cbl/COSGN00C.cbl:247-251",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    },
    {
      "id": "other-read-response",
      "purpose": "READ RESP=19 takes the common path for every response except 0 and 13; RESP2 is ignored; omit platform IDs and other unassigned COMMAREA bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "OLDUSER ",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "cics_responses": [
          {"command": "READ", "file": "USRSEC", "RESP": 19, "RESP2": 77}
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {"USERID": "user0001", "PASSWD": "password"}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "erase": true,
          "alarm": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CC00",
            "PGMNAME": "COSGN00C",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "TITLE02": "              CardDemo                  ",
            "CURDATE": "06/10/22",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Unable to verify the User ...                                                 ",
            "USERID": "user0001"
          },
          "map_data": {"USERID": "user0001", "PASSWD": "password"},
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {"CDEMO-USER-ID": "USER0001"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:132-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-257",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/bms/COSGN00.bms:19-24"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.