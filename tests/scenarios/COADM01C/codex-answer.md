Derived from source, without execution. No files, databases, or queues are accessed. The platform copybooks DFHAID and DFHBMSCA are absent; keys and colors below use their symbolic meanings.

Non-null commareas are full-length; unspecified fields initially contain spaces for PIC X and zeroes for PIC 9. Unlisted fields in an expected commarea retain their input bytes. `transfer.commarea: null` means the XCTL has no COMMAREA operand. Target programs’ subsequent behavior is outside these scenarios.

Unless overridden, RECEIVE succeeds, returns the literal OPTION bytes supplied, leaves unused menu rows blank, and uses the map’s default attributes. Screen strings show rendered values: initial LOW-VALUES in OPTION and OPTN007–OPTN012 render blank. ERRMSG is 78 characters, receiving the truncated, space-padded 80-character WS-MESSAGE.

```json
{
  "program": "COADM01C",
  "scenarios": [
    {
      "id": "no-commarea-default-signon",
      "purpose": "With no incoming commarea and a space-filled working-storage target, transfer to signon without passing a commarea; other uninitialized working-storage fields are not asserted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "working_storage": {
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
          "program": "COSGN00C",
          "commarea": null
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:86-90",
        "app/cbl/COADM01C.cbl:163-170",
        "app/cpy/COCOM01Y.cpy:19-24"
      ]
    },
    {
      "id": "no-commarea-retains-nonblank-target",
      "purpose": "As the source does, retain a nonblank working-storage target on entry without a commarea, even though CDEMO-FROM-PROGRAM is set to COSGN00C.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "working_storage": {
          "CDEMO-TO-PROGRAM": "COUSR03C"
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
          "program": "COUSR03C",
          "commarea": null
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:86-88",
        "app/cbl/COADM01C.cbl:163-170",
        "app/cpy/COCOM01Y.cpy:21-24"
      ]
    },
    {
      "id": "initial-menu-with-commarea",
      "purpose": "Display all six options on first menu entry and set reentry context; as the source does, do not reject a non-admin user type.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-TRANID": "CC00",
            "CDEMO-FROM-PROGRAM": "COSGN00C",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-USER-TYPE": "U",
            "CDEMO-PGM-CONTEXT": "0"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "  ",
            "ERRMSG": "                                                                              "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:81-114",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/COCOM01Y.cpy:25-31",
        "app/cpy/COADM02Y.cpy:22-59",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COADM01.CPY:139-260",
        "app/bms/COADM01.bms:110-157"
      ]
    },
    {
      "id": "retry-context-zero-ignores-pf3",
      "purpose": "As the source does, context 0 returned after a missing menu program causes a fresh display that ignores PF3 and clears OPTION.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "clock": "2031-12-31 23:59:58"
      },
      "when": {
        "aid": "PF3",
        "map": "COADM1A",
        "fields": {
          "OPTION": "07"
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "12/31/31",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "23:59:58",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "  ",
            "ERRMSG": "                                                                              "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-114",
        "app/cbl/COADM01C.cbl:144-148",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cbl/COADM01C.cbl:270-283",
        "app/cpy/COCOM01Y.cpy:29-31",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "pf3-transfers-to-signon",
      "purpose": "PF3 overrides the incoming target and transfers to signon without a COMMAREA operand, irrespective of the entered option.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COUSR02C",
          "CDEMO-TO-PROGRAM": "COUSR01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COADM1A",
        "fields": {
          "OPTION": "99"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COSGN00C",
          "commarea": null
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-107",
        "app/cbl/COADM01C.cbl:163-170",
        "app/cbl/COADM01C.cbl:192-200"
      ]
    },
    {
      "id": "option-one-user-list",
      "purpose": "Normalize a trailing-space option and transfer the complete commarea to User List, changing only the source transaction, source program, and context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "123456789",
          "CDEMO-CUST-FNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-CUST-MNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-CUST-LNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-ACCT-ID": "12345678901",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "1234567890123456",
          "CDEMO-LAST-MAP": "COADM1A",
          "CDEMO-LAST-MAPSET": "COADM01"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "1 "
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COUSR00C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-TRANID": "ZZ99",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "123456789",
          "CDEMO-CUST-FNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-CUST-MNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-CUST-LNAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
          "CDEMO-ACCT-ID": "12345678901",
          "CDEMO-ACCT-STATUS": "A",
          "CDEMO-CARD-NUM": "1234567890123456",
          "CDEMO-LAST-MAP": "COADM1A",
          "CDEMO-LAST-MAPSET": "COADM01"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:35-46",
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:26-29",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy-bms/COADM01.CPY:127-132"
      ]
    },
    {
      "id": "option-two-user-add",
      "purpose": "As the source does, allow a non-admin commarea to select User Add; a leading blank becomes zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": " 2"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COUSR01C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:31-34",
        "app/cpy/COCOM01Y.cpy:21-31"
      ]
    },
    {
      "id": "option-three-user-update",
      "purpose": "Select User Update and pass the commarea with context reset to zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "03"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COUSR02C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:36-39"
      ]
    },
    {
      "id": "option-four-user-delete",
      "purpose": "Select User Delete and pass the commarea with context reset to zero.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "04"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COUSR03C"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:41-44"
      ]
    },
    {
      "id": "option-five-transaction-type-list",
      "purpose": "Select Transaction Type List/Update and pass the commarea to COTRTLIC.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "05"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRTLIC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:46-49"
      ]
    },
    {
      "id": "option-six-transaction-type-maintenance",
      "purpose": "Accept the upper valid option boundary and pass the commarea to COTRTUPC.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "06"
        }
      },
      "then": {
        "transfer": {
          "kind": "XCTL",
          "program": "COTRTUPC"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-99",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cpy/COADM02Y.cpy:22",
        "app/cpy/COADM02Y.cpy:50-53"
      ]
    },
    {
      "id": "blank-option-becomes-zero-and-is-rejected",
      "purpose": "Normalize two spaces to 00, reject zero, and redisplay the padded validation message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "  "
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "00",
            "ERRMSG": "Please enter a valid option number...                                         "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:38-46",
        "app/cbl/COADM01C.cbl:96-114",
        "app/cbl/COADM01C.cbl:121-140",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:254-260",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "option-above-menu-count",
      "purpose": "Reject 07, immediately above the six-option menu count, without changing the commarea routing fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "07"
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "07",
            "ERRMSG": "Please enter a valid option number...                                         "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:96-114",
        "app/cbl/COADM01C.cbl:121-140",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:254-260",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "nonnumeric-option",
      "purpose": "With raw nonnumeric map input, normalize A followed by a space to 0A, echo it before validation, and reject it as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "A "
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "0A",
            "ERRMSG": "Please enter a valid option number...                                         "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:45-46",
        "app/cbl/COADM01C.cbl:96-114",
        "app/cbl/COADM01C.cbl:121-140",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:127-132",
        "app/cpy-bms/COADM01.CPY:254-260",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "unsupported-pf1-preserves-received-fields",
      "purpose": "As the source does, reject PF1 without option validation or clearing an unused menu row returned by RECEIVE.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "cics": {
          "RECEIVE": {
            "RESP": "NORMAL",
            "fields": {
              "OPTN007": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
            }
          }
        }
      },
      "when": {
        "aid": "PF1",
        "map": "COADM1A",
        "fields": {
          "OPTION": "99"
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "99",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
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
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:90-114",
        "app/cbl/COADM01C.cbl:175-200",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:139-260",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "clear-with-mapfail",
      "purpose": "As the source does, ignore RECEIVE MAPFAIL and treat CLEAR as an invalid key; omit OPTION, unused rows, attributes, and cursor because their failed-RECEIVE buffer values are platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "cics": {
          "RECEIVE": {
            "RESP": "MAPFAIL"
          }
        }
      },
      "when": {
        "aid": "CLEAR",
        "map": "COADM1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "ERRMSG": "Invalid key pressed. Please see below...                                      "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:96-114",
        "app/cbl/COADM01C.cbl:175-200",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cpy/CSMSG01Y.cpy:20-21",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:260"
      ]
    },
    {
      "id": "selected-program-not-installed",
      "purpose": "On menu XCTL PGMIDERR, show the generic green message and return context 0 as the source does; the option name is not included.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CC00",
          "CDEMO-FROM-PROGRAM": "COSGN00C",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "cics": {
          "XCTL": {
            "program": "COUSR00C",
            "condition": "PGMIDERR"
          }
        }
      },
      "when": {
        "aid": "ENTER",
        "map": "COADM1A",
        "fields": {
          "OPTION": "1 "
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "01",
            "ERRMSG": "This option is not installed ...                                              "
          },
          "attributes": {
            "ERRMSG": {
              "color": "GREEN"
            }
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:77-79",
        "app/cbl/COADM01C.cbl:121-148",
        "app/cbl/COADM01C.cbl:175-187",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cbl/COADM01C.cbl:270-283",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:254-260",
        "app/bms/COADM01.bms:145-157"
      ]
    },
    {
      "id": "signon-program-not-installed",
      "purpose": "As the source does, route signon XCTL PGMIDERR through the same green menu message, retaining context 1 and the original source-program fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-TO-PROGRAM": "COUSR01C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        },
        "clock": "2022-06-10 10:00:00",
        "cics": {
          "XCTL": {
            "program": "COSGN00C",
            "condition": "PGMIDERR"
          }
        }
      },
      "when": {
        "aid": "PF3",
        "map": "COADM1A",
        "fields": {
          "OPTION": "04"
        }
      },
      "then": {
        "screen": {
          "map": "COADM1A",
          "mapset": "COADM01",
          "erase": true,
          "fields": {
            "TRNNAME": "CA00",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COADM01C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "OPTN001": "01. User List (Security)                ",
            "OPTN002": "02. User Add (Security)                 ",
            "OPTN003": "03. User Update (Security)              ",
            "OPTN004": "04. User Delete (Security)              ",
            "OPTN005": "05. Transaction Type List/Update (Db2)  ",
            "OPTN006": "06. Transaction Type Maintenance (Db2)  ",
            "OPTN007": "                                        ",
            "OPTN008": "                                        ",
            "OPTN009": "                                        ",
            "OPTN010": "                                        ",
            "OPTN011": "                                        ",
            "OPTN012": "                                        ",
            "OPTION": "04",
            "ERRMSG": "This option is not installed ...                                              "
          },
          "attributes": {
            "ERRMSG": {
              "color": "GREEN"
            }
          },
          "cursor": "OPTION"
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CA00"
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CU03",
          "CDEMO-FROM-PROGRAM": "COUSR03C",
          "CDEMO-TO-PROGRAM": "COSGN00C",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "evidence": [
        "app/cbl/COADM01C.cbl:77-79",
        "app/cbl/COADM01C.cbl:90-107",
        "app/cbl/COADM01C.cbl:163-200",
        "app/cbl/COADM01C.cbl:205-266",
        "app/cbl/COADM01C.cbl:270-283",
        "app/cpy/COADM02Y.cpy:22-53",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:30-41",
        "app/cpy-bms/COADM01.CPY:254-260",
        "app/bms/COADM01.bms:145-157"
      ]
    }
  ]
}
```

- PROCESS-ENTER-KEY, partially uncovered (`app/cbl/COADM01C.cbl:150-157`): no configured valid option begins with `DUMMY`; successful XCTL does not return, and PGMIDERR transfers control to its handler.
- BUILD-MENU-OPTIONS, partially uncovered (`app/cbl/COADM01C.cbl:254-263`): branches for indices 7–10 and OTHER cannot execute with the fixed option count of 6.