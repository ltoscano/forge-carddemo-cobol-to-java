`DFHAID` and `DFHBMSCA` are platform copybooks absent from `legacy/`. CICS commands are assumed successful unless `given.cics` supplies a response; its RECEIVE fixture explicitly fixes the resulting input-buffer contents.

Non-null `commarea` means `EIBCALEN=160`. Incoming commarea contents are never copied into working storage; unassigned outgoing members and platform-supplied APPLID/SYSID are omitted.

Screen fields below are exact BMS data payloads: `PASSWD` remains nondisplayed, and `\u0000` denotes LOW-VALUES, which select physical-map defaults. `ERRMSG` is 78 characters; `CURTIME` is nine, including its trailing space. Unspecified security-record members are spaces.

```json
{
  "program": "COSGN00C",
  "scenarios": [
    {
      "id": "first-entry",
      "purpose": "EIBCALEN=0 displays the initial map without receiving credentials; platform APPLID/SYSID and uninitialized returned commarea values are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ERRMSG": "                                                                              "
          },
          "cursor": "USERID",
          "erase": true,
          "alarm": true,
          "freekb": true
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
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28",
        "app/bms/COSGN00.bms:156-180"
      ]
    },
    {
      "id": "pf3-exit",
      "purpose": "PF3 sends the exact 80-byte thank-you text, erases the screen, frees the keyboard and returns without scheduling CC00 or receiving credentials.",
      "label": "not verified by execution",
      "given": {
        "commarea": {}
      },
      "when": {
        "aid": "PF3",
        "map": "COSGN0A",
        "fields": {
          "USERID": "admin001",
          "PASSWD": "password"
        }
      },
      "then": {
        "screen": {
          "text": "Thank you for using CardDemo application...                                     ",
          "length": 80,
          "erase": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:38",
        "app/cbl/COSGN00C.cbl:85-90",
        "app/cbl/COSGN00C.cbl:162-172",
        "app/cpy/CSMSG01Y.cpy:17-21"
      ]
    },
    {
      "id": "unsupported-pf1",
      "purpose": "PF1 takes WHEN OTHER without RECEIVE, as the source does; platform APPLID/SYSID, unspecified USERID/PASSWD, cursor and returned commarea values are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "COSGN0A",
        "fields": {
          "USERID": "admin001",
          "PASSWD": "password"
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "erase": true,
          "alarm": true,
          "freekb": true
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
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28"
      ]
    },
    {
      "id": "both-credentials-spaces",
      "purpose": "User-ID validation wins when both fields are spaces; no USRSEC read occurs, but CDEMO-USER-ID is assigned after sending the screen, as the source does; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "        ",
          "PASSWD": "        "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "        ",
            "PASSWD": "        ",
            "ERRMSG": "Please enter User ID ...                                                      "
          },
          "cursor": "USERID",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "        "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:67-84",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28"
      ]
    },
    {
      "id": "user-id-low-values",
      "purpose": "An all-LOW-VALUES User ID is missing despite a nonblank password; those eight bytes still enter CDEMO-USER-ID without a USRSEC read, as the source does; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "PASSWD": "secret  "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "secret  ",
            "ERRMSG": "Please enter User ID ...                                                      "
          },
          "cursor": "USERID",
          "erase": true,
          "alarm": true,
          "freekb": true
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
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:67-84",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28",
        "app/bms/COSGN00.bms:175-180"
      ]
    },
    {
      "id": "password-spaces",
      "purpose": "An all-space password requests Password; the screen retains lowercase User ID while the commarea receives uppercase without a USRSEC read, as the source does; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "        "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "alice   ",
            "PASSWD": "        ",
            "ERRMSG": "Please enter Password ...                                                     "
          },
          "cursor": "PASSWD",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "ALICE   "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:67-84",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28"
      ]
    },
    {
      "id": "password-low-values",
      "purpose": "An all-LOW-VALUES password is missing; User ID still enters the returned commarea uppercase without a USRSEC read, as the source does; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "alice   ",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ERRMSG": "Please enter Password ...                                                     "
          },
          "cursor": "PASSWD",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "ALICE   "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:75-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:67-84",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28",
        "app/bms/COSGN00.bms:175-180"
      ]
    },
    {
      "id": "administrator-login",
      "purpose": "Both credentials are uppercased; matching password and exact type A transfer to COADM01C without sending another screen or returning CC00; unassigned commarea members are omitted because incoming DFHCOMMAREA is never copied.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "PREVIOUS",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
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
        "fields": {
          "USERID": "aDmIn001",
          "PASSWD": "pAsSwOrD"
        }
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
        "app/cbl/COSGN00C.cbl:64-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:209-240",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "ordinary-user-login",
      "purpose": "Space-padded eight-byte credentials match; type U transfers to COMEN01C and context becomes the one-digit value 0; unassigned commarea members are omitted because incoming DFHCOMMAREA is never copied.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "PREVIOUS",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "ALICE   ",
            "fields": {
              "SEC-USR-ID": "ALICE   ",
              "SEC-USR-PWD": "SECRET  ",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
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
          "CDEMO-USER-ID": "ALICE   ",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:64-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:209-240",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "lowercase-user-type",
      "purpose": "Stored type a transfers to COMEN01C and passes a unchanged, as the source does; only exact A is administrative, with no validation of other types; unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "PREVIOUS",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "ALICE   ",
            "fields": {
              "SEC-USR-ID": "ALICE   ",
              "SEC-USR-PWD": "SECRET  ",
              "SEC-USR-TYPE": "a"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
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
          "CDEMO-USER-ID": "ALICE   ",
          "CDEMO-USER-TYPE": "a",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:209-240",
        "app/cpy/COCOM01Y.cpy:21-31",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "stored-password-is-case-sensitive",
      "purpose": "Only the input password is uppercased, so identical typed and stored lowercase passwords fail, as the source does; PASSWD is sent back uncleared and dark; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "ALICE   ",
            "fields": {
              "SEC-USR-ID": "ALICE   ",
              "SEC-USR-PWD": "secret  ",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "alice   ",
            "PASSWD": "secret  ",
            "ERRMSG": "Wrong Password. Try again ...                                                 "
          },
          "cursor": "PASSWD",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "ALICE   "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-245",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28",
        "app/bms/COSGN00.bms:175-180"
      ]
    },
    {
      "id": "uppercase-key-not-found",
      "purpose": "The uppercase eight-byte key is absent even though a lowercase-key record exists; READ RESP=13 sends User not found and returns the attempted uppercase ID; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "ALICE   ",
            "absent": true
          },
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "alice   ",
            "fields": {
              "SEC-USR-ID": "alice   ",
              "SEC-USR-PWD": "SECRET  ",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ]
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "alice   ",
            "PASSWD": "secret  ",
            "ERRMSG": "User not found. Try again ...                                                 "
          },
          "cursor": "USERID",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "ALICE   "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-219",
        "app/cbl/COSGN00C.cbl:247-251",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28"
      ]
    },
    {
      "id": "usrsec-read-other-error",
      "purpose": "READ RESP=19 exercises the generic branch for every response other than 0 or 13, independent of RESP2; platform APPLID/SYSID and unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {},
        "clock": "2022-06-10 10:00:00",
        "cics": {
          "READ USRSEC": {
            "RESP": 19,
            "RESP2": 0
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
      },
      "then": {
        "screen": {
          "map": "COSGN0A",
          "mapset": "COSGN00",
          "fields": {
            "TRNNAME": "CC00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COSGN00C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00 ",
            "USERID": "alice   ",
            "PASSWD": "secret  ",
            "ERRMSG": "Unable to verify the User ...                                                 "
          },
          "cursor": "USERID",
          "erase": true,
          "alarm": true,
          "freekb": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CC00",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 160
        },
        "commarea": {
          "CDEMO-USER-ID": "ALICE   "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:98-102",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:145-157",
        "app/cbl/COSGN00C.cbl:177-204",
        "app/cbl/COSGN00C.cbl:211-219",
        "app/cbl/COSGN00C.cbl:247-257",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COSGN00.CPY:85-152",
        "app/bms/COSGN00.bms:19-28"
      ]
    },
    {
      "id": "receive-error-response-ignored",
      "purpose": "With the post-RECEIVE buffer explicitly fixed by the platform fixture, RESP=36 is ignored and valid credentials still transfer, as the source does; unassigned commarea members are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "PREVIOUS",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "key": "ALICE   ",
            "fields": {
              "SEC-USR-ID": "ALICE   ",
              "SEC-USR-PWD": "SECRET  ",
              "SEC-USR-TYPE": "U"
            },
            "absent": false
          }
        ],
        "cics": {
          "RECEIVE COSGN0A": {
            "RESP": 36,
            "RESP2": 0,
            "COSGN0AI": {
              "USERID": "alice   ",
              "PASSWD": "secret  "
            }
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COSGN0A",
        "fields": {
          "USERID": "alice   ",
          "PASSWD": "secret  "
        }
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
          "CDEMO-USER-ID": "ALICE   ",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COSGN00C.cbl:85-87",
        "app/cbl/COSGN00C.cbl:110-140",
        "app/cbl/COSGN00C.cbl:209-240",
        "app/cpy/COCOM01Y.cpy:19-31",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.