All scenarios are derived from source. `DFHAID` and `DFHBMSCA` are absent from `legacy/`; their symbolic meanings are used.

Non-null COMMAREAs are 160 bytes: omitted alphanumeric fields are spaces and omitted numeric fields are zero-filled. In `then.commarea`, omitted incoming fields remain unchanged. CICS commands succeed unless a response is specified.

`screen.fields` contains map data; PASSWD remains non-display (`DRK`). Initial LOW-VALUES appear blank. Every screen uses mapset COUSR01 with ERASE and CURSOR. ERRMSG literals are exactly 78 characters, including padding. `cursor_requests` records fields whose signed length is −1; unspecified platform attribute bytes are omitted.

USRSEC denotes AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS. There is no READ: existing and absent keys are exercised through WRITE. The destination fallback at lines 167–169 is unreachable because both callers assign a destination.

```json
{
  "program": "COUSR01C",
  "scenarios": [
    {
      "id": "entry-without-commarea",
      "purpose": "Without a COMMAREA, transfer to sign-on; omit other passed bytes because their initial values are platform-dependent.",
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
          "CDEMO-FROM-TRANID": "CU01",
          "CDEMO-FROM-PROGRAM": "COUSR01C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:36-37",
        "app/cbl/COUSR01C.cbl:78-82",
        "app/cbl/COUSR01C.cbl:165-178",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "initial-entry-from-admin",
      "purpose": "Initial entry displays an empty form, populates the header, and sets reentry context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-TRANID": "CA00",
            "CDEMO-FROM-PROGRAM": "COADM01C",
            "CDEMO-USER-ID": "ADMIN001",
            "CDEMO-USER-TYPE": "A",
            "CDEMO-PGM-CONTEXT": "0"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:73-110",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:19-41",
        "app/cpy-bms/COUSR01.CPY:55-90"
      ]
    },
    {
      "id": "enter-all-fields-empty",
      "purpose": "With all five fields empty, only the first-name validation message is sent, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "                    ",
          "LNAME": "                    ",
          "USERID": "        ",
          "PASSWD": "        ",
          "USRTYPE": " "
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "First Name can NOT be empty...                                                "
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:89-110",
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233"
      ]
    },
    {
      "id": "enter-last-name-low-values",
      "purpose": "A received last-name field containing twenty LOW-VALUES is empty; its error precedes the later empty-field checks.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "USERID": "        ",
          "PASSWD": "        ",
          "USRTYPE": " "
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Last Name can NOT be empty...                                                 "
          },
          "cursor": "LNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:184-209",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy-bms/COUSR01.CPY:61-66"
      ]
    },
    {
      "id": "enter-user-id-empty",
      "purpose": "An empty user ID is rejected before the empty password and user type.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "        ",
          "PASSWD": "        ",
          "USRTYPE": " "
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User ID can NOT be empty...                                                   "
          },
          "cursor": "USERID"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cbl/COUSR01C.cbl:107-110"
      ]
    },
    {
      "id": "enter-password-empty",
      "purpose": "An empty password is rejected before the empty user type.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "        ",
          "USRTYPE": " "
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "Password can NOT be empty...                                                  "
          },
          "cursor": "PASSWD"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/bms/COUSR01.bms:126-130"
      ]
    },
    {
      "id": "enter-user-type-empty",
      "purpose": "An empty user type is rejected after all four earlier fields pass.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": " "
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "Secr3t! ",
            "USRTYPE": " ",
            "ERRMSG": "User Type can NOT be empty...                                                 "
          },
          "cursor": "USRTYPE"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cbl/COUSR01C.cbl:107-110"
      ]
    },
    {
      "id": "pf3-back-despite-receive-mapfail",
      "purpose": "PF3 transfers to the admin program even when RECEIVE returns MAPFAIL, because its response is ignored, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-TO-PROGRAM": "SOMEPGM1",
          "CDEMO-USER-ID": "REGUSER1",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "123456789",
          "CDEMO-LAST-MAP": "COUSR1A",
          "CDEMO-LAST-MAPSET": "COUSR01"
        },
        "cics_responses": [
          {
            "command": "RECEIVE",
            "response": "MAPFAIL"
          }
        ]
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR1A",
        "fields": {}
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COADM01C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CU01",
          "CDEMO-FROM-PROGRAM": "COUSR01C",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "REGUSER1",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "123456789",
          "CDEMO-LAST-MAP": "COUSR1A",
          "CDEMO-LAST-MAPSET": "COUSR01"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:89-95",
        "app/cbl/COUSR01C.cbl:165-178",
        "app/cbl/COUSR01C.cbl:201-209",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf4-clears-form-and-message",
      "purpose": "PF4 clears all five fields and the prior message without writing a record.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "ERRMSG": "User ID already exist...                                                      "
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF4",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:73-76",
        "app/cbl/COUSR01C.cbl:96-110",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cbl/COUSR01C.cbl:279-295"
      ]
    },
    {
      "id": "pf12-is-invalid-despite-exit-label",
      "purpose": "PF12 redisplays the form with an invalid-key message instead of exiting, as the source does despite the footer.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF12",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "Secr3t! ",
            "USRTYPE": "U",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:89-110",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/bms/COUSR01.bms:155-159"
      ]
    },
    {
      "id": "write-new-regular-user",
      "purpose": "An absent key is written with full-width input, then the form clears and success appears; omit SEC-USR-FILLER because it is never assigned.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "NEWU0001",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "ABCDEFGHIJKLMNOPQRST",
          "LNAME": "abcdefghijklmnopqrst",
          "USERID": "NEWU0001",
          "PASSWD": "pAssw0rd",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User NEWU0001 has been added ...                                              "
          },
          "attributes": {
            "ERRMSG": {
              "color": "GREEN"
            }
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "WRITE",
            "key": "NEWU0001",
            "length": 80,
            "key_length": 8,
            "fields": {
              "SEC-USR-ID": "NEWU0001",
              "SEC-USR-FNAME": "ABCDEFGHIJKLMNOPQRST",
              "SEC-USR-LNAME": "abcdefghijklmnopqrst",
              "SEC-USR-PWD": "pAssw0rd",
              "SEC-USR-TYPE": "U"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:238-259",
        "app/cbl/COUSR01C.cbl:287-295",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "write-admin-with-short-credentials",
      "purpose": "Short lowercase credentials and an admin type are accepted even for a regular caller, as the source does; unassigned SEC-USR-FILLER is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "REGUSER1",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "ab      ",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "a                   ",
          "LNAME": "b                   ",
          "USERID": "ab      ",
          "PASSWD": "x       ",
          "USRTYPE": "A"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User ab has been added ...                                                    "
          },
          "attributes": {
            "ERRMSG": {
              "color": "GREEN"
            }
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-USER-ID": "REGUSER1",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "WRITE",
            "key": "ab      ",
            "length": 80,
            "key_length": 8,
            "fields": {
              "SEC-USR-ID": "ab      ",
              "SEC-USR-FNAME": "a                   ",
              "SEC-USR-LNAME": "b                   ",
              "SEC-USR-PWD": "x       ",
              "SEC-USR-TYPE": "A"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:78-92",
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:238-259",
        "app/cbl/COUSR01C.cbl:287-295",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "write-unrecognized-type-and-space-prefixed-id",
      "purpose": "Type x and embedded spaces are accepted; a leading-space ID vanishes from success text, as the source does; unassigned SEC-USR-FILLER is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": " A B    ",
            "absent": true
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "  Ada               ",
          "LNAME": "Love lace           ",
          "USERID": " A B    ",
          "PASSWD": "pa ss   ",
          "USRTYPE": "x"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "                    ",
            "LNAME": "                    ",
            "USERID": "        ",
            "PASSWD": "        ",
            "USRTYPE": " ",
            "ERRMSG": "User  has been added ...                                                      "
          },
          "attributes": {
            "ERRMSG": {
              "color": "GREEN"
            }
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "WRITE",
            "key": " A B    ",
            "length": 80,
            "key_length": 8,
            "fields": {
              "SEC-USR-ID": " A B    ",
              "SEC-USR-FNAME": "  Ada               ",
              "SEC-USR-LNAME": "Love lace           ",
              "SEC-USR-PWD": "pa ss   ",
              "SEC-USR-TYPE": "x"
            }
          }
        ]
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:117-160",
        "app/cbl/COUSR01C.cbl:238-259",
        "app/cbl/COUSR01C.cbl:287-295",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "write-duplicate-key",
      "purpose": "DUPKEY retains input and the existing record; both cursor markers are sent, as the source does, with actual BMS cursor placement omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "NEWU0001",
            "fields": {
              "SEC-USR-ID": "NEWU0001",
              "SEC-USR-FNAME": "Old                 ",
              "SEC-USR-LNAME": "User                ",
              "SEC-USR-PWD": "OLDPASS1",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "12345678901234567890123"
            },
            "absent": false
          }
        ],
        "cics_responses": [
          {
            "command": "WRITE",
            "store": "USRSEC",
            "response": "DUPKEY"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "Secr3t! ",
            "USRTYPE": "U",
            "ERRMSG": "User ID already exist...                                                      "
          },
          "cursor_requests": {
            "FNAME": -1,
            "USERID": -1
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:148-159",
        "app/cbl/COUSR01C.cbl:238-248",
        "app/cbl/COUSR01C.cbl:260-266",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy-bms/COUSR01.CPY:55-72"
      ]
    },
    {
      "id": "write-duplicate-record",
      "purpose": "DUPREC uses the same duplicate message and retains input; both cursor markers are sent, as the source does, with actual BMS cursor placement omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "NEWU0001",
            "fields": {
              "SEC-USR-ID": "NEWU0001",
              "SEC-USR-FNAME": "Old                 ",
              "SEC-USR-LNAME": "User                ",
              "SEC-USR-PWD": "OLDPASS1",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "12345678901234567890123"
            },
            "absent": false
          }
        ],
        "cics_responses": [
          {
            "command": "WRITE",
            "store": "USRSEC",
            "response": "DUPREC"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "Secr3t! ",
            "USRTYPE": "U",
            "ERRMSG": "User ID already exist...                                                      "
          },
          "cursor_requests": {
            "FNAME": -1,
            "USERID": -1
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:148-159",
        "app/cbl/COUSR01C.cbl:238-248",
        "app/cbl/COUSR01C.cbl:260-266",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cpy-bms/COUSR01.CPY:55-72"
      ]
    },
    {
      "id": "write-other-error",
      "purpose": "A WRITE response other than NORMAL, DUPKEY, or DUPREC produces the generic failure message and retains input.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "NEWU0001",
            "absent": true
          }
        ],
        "cics_responses": [
          {
            "command": "WRITE",
            "store": "USRSEC",
            "response": "NOTOPEN"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COUSR1A",
        "fields": {
          "FNAME": "Ada                 ",
          "LNAME": "Lovelace            ",
          "USERID": "NEWU0001",
          "PASSWD": "Secr3t! ",
          "USRTYPE": "U"
        }
      },
      "then": {
        "screen": {
          "map": "COUSR1A",
          "fields": {
            "TRNNAME": "CU01",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COUSR01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "FNAME": "Ada                 ",
            "LNAME": "Lovelace            ",
            "USERID": "NEWU0001",
            "PASSWD": "Secr3t! ",
            "USRTYPE": "U",
            "ERRMSG": "Unable to Add User...                                                         "
          },
          "cursor": "FNAME"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU01"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR01C.cbl:148-159",
        "app/cbl/COUSR01C.cbl:238-248",
        "app/cbl/COUSR01C.cbl:250-274",
        "app/cbl/COUSR01C.cbl:184-196",
        "app/cbl/COUSR01C.cbl:214-233",
        "app/cbl/COUSR01C.cbl:107-110"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.