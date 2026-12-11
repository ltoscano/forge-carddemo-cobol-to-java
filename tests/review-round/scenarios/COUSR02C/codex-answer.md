These additions use nonempty commareas with context `"0"` for initial entry. `\u0000` denotes a LOW-VALUES byte in the sent map data. Ordered `screen.sends` entries inherit the screen’s fields unless overridden. USRSEC is `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS`.

```json
{
  "program": "COUSR02C",
  "scenarios": [
    {
      "id": "initial-low-values-selection-skips-fetch",
      "purpose": "Skip PROCESS-ENTER-KEY and every USRSEC READ for an all-low-values selection; send one initialized screen with no error, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-CU02-USR-SELECTED": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "clock": "2027-04-19 13:27:46"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COADM01C",
            "CDEMO-CU02-USR-SELECTED": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "04/19/27",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "13:27:46",
            "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "FNAME": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "LNAME": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "PASSWD": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "USRTYPE": "\u0000",
            "ERRMSG": "                                                                              "
          },
          "cursor": "USRIDIN",
          "color": {"ERRMSG": "RED"},
          "sends": [{}]
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CU02",
          "commarea": "CARDDEMO-COMMAREA",
          "length": 194
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-CU02-USR-SELECTED": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:84-105",
        "app/cbl/COUSR02C.cbl:135-138",
        "app/cbl/COUSR02C.cbl:266-278",
        "app/cbl/COUSR02C.cbl:296-315",
        "app/cpy/COCOM01Y.cpy:29-31",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COUSR02.CPY:91-164"
      ]
    },
    {
      "id": "initial-mixed-space-low-values-selection-fetches",
      "purpose": "Treat alternating low-values and spaces as a nonempty eight-byte key, READ UPDATE USRSEC, and send blank details then fetched details twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "\u0000 \u0000 \u0000 \u0000 "
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "\u0000 \u0000 \u0000 \u0000 ",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "\u0000 \u0000 \u0000 \u0000 ",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          }
        ],
        "clock": "2031-09-24 07:18:53"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-FROM-PROGRAM": "COUSR00C",
            "CDEMO-CU02-USR-SELECTED": "\u0000 \u0000 \u0000 \u0000 "
          }
        }
      },
      "then": {
        "screen": {
          "map": "COUSR2A",
          "fields": {
            "TRNNAME": "CU02",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "09/24/31",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "07:18:53",
            "USRIDIN": "\u0000 \u0000 \u0000 \u0000 ",
            "FNAME": "Alice               ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "Press PF5 key to save your updates ...                                        "
          },
          "cursor": "USRIDIN",
          "color": {"ERRMSG": "NEUTRAL"},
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
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "\u0000 \u0000 \u0000 \u0000 "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COUSR02C.cbl:94-105",
        "app/cbl/COUSR02C.cbl:135-138",
        "app/cbl/COUSR02C.cbl:143-172",
        "app/cbl/COUSR02C.cbl:266-278",
        "app/cbl/COUSR02C.cbl:296-315",
        "app/cbl/COUSR02C.cbl:320-339",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy/CSUSR01Y.cpy:17-23"
      ]
    },
    {
      "id": "pf5-updates-lower-case-key-without-upper-case-peer",
      "purpose": "PF5 READ UPDATE and REWRITE use typed user0001 unchanged; USER0001 is absent; return with CU02.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "user0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "user0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": true
          }
        ],
        "clock": "2027-04-19 13:27:46"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "user0001",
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
            "CURDATE": "04/19/27",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "13:27:46",
            "USRIDIN": "user0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User user0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {"ERRMSG": "GREEN"},
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {"ERRMSG": "NEUTRAL"}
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
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "user0001",
            "fields": {
              "SEC-USR-ID": "user0001",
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
        "app/cbl/COUSR02C.cbl:122-123",
        "app/cbl/COUSR02C.cbl:179-237",
        "app/cbl/COUSR02C.cbl:266-315",
        "app/cbl/COUSR02C.cbl:320-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cbl/COUSR02C.cbl:135-138",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "pf5-updates-lower-case-key-with-upper-case-peer",
      "purpose": "PF5 READ UPDATE and REWRITE use typed user0001 unchanged; USER0001 remains unchanged; return with CU02.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "user0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "user0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Other               ",
              "SEC-USR-LNAME": "Person              ",
              "SEC-USR-PWD": "Upper123",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "12345678901234567890123"
            }
          }
        ],
        "clock": "2027-04-19 13:27:46"
      },
      "when": {
        "aid": "PF5",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "user0001",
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
            "CURDATE": "04/19/27",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "13:27:46",
            "USRIDIN": "user0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User user0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {"ERRMSG": "GREEN"},
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {"ERRMSG": "NEUTRAL"}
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
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "user0001",
            "fields": {
              "SEC-USR-ID": "user0001",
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
        "app/cbl/COUSR02C.cbl:122-123",
        "app/cbl/COUSR02C.cbl:179-237",
        "app/cbl/COUSR02C.cbl:266-315",
        "app/cbl/COUSR02C.cbl:320-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cbl/COUSR02C.cbl:135-138",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "pf3-updates-lower-case-key-without-upper-case-peer",
      "purpose": "PF3 READ UPDATE and REWRITE use typed user0001 unchanged; USER0001 is absent; send success before XCTL to COUSR00C.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "user0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "user0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": true
          }
        ],
        "clock": "2027-04-19 13:27:46"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "user0001",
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
            "CURDATE": "04/19/27",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "13:27:46",
            "USRIDIN": "user0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User user0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {"ERRMSG": "GREEN"},
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {"ERRMSG": "NEUTRAL"}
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
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "user0001",
            "fields": {
              "SEC-USR-ID": "user0001",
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
        "app/cbl/COUSR02C.cbl:179-237",
        "app/cbl/COUSR02C.cbl:266-315",
        "app/cbl/COUSR02C.cbl:320-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "pf3-updates-lower-case-key-with-upper-case-peer",
      "purpose": "PF3 READ UPDATE and REWRITE use typed user0001 unchanged; USER0001 remains unchanged; send success before XCTL to COUSR00C.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-FROM-PROGRAM": "COUSR00C",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "user0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "user0001",
              "SEC-USR-FNAME": "Alice               ",
              "SEC-USR-LNAME": "Smith               ",
              "SEC-USR-PWD": "Secret12",
              "SEC-USR-TYPE": "U",
              "SEC-USR-FILLER": "ABCDEFGHIJKLMNOPQRSTUVW"
            }
          },
          {
            "store": "USRSEC",
            "key": "USER0001",
            "absent": false,
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "Other               ",
              "SEC-USR-LNAME": "Person              ",
              "SEC-USR-PWD": "Upper123",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "12345678901234567890123"
            }
          }
        ],
        "clock": "2027-04-19 13:27:46"
      },
      "when": {
        "aid": "PF3",
        "map": "COUSR2A",
        "fields": {
          "USRIDIN": "user0001",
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
            "CURDATE": "04/19/27",
            "PGMNAME": "COUSR02C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "13:27:46",
            "USRIDIN": "user0001",
            "FNAME": "Bob                 ",
            "LNAME": "Smith               ",
            "PASSWD": "Secret12",
            "USRTYPE": "U",
            "ERRMSG": "User user0001 has been updated ...                                            "
          },
          "cursor": "FNAME",
          "color": {"ERRMSG": "GREEN"},
          "sends": [
            {
              "fields": {
                "ERRMSG": "Press PF5 key to save your updates ...                                        "
              },
              "color": {"ERRMSG": "NEUTRAL"}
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
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU02-USR-SELECTED": "user0001"
        },
        "data_changes": [
          {
            "store": "USRSEC",
            "dataset": "AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
            "operation": "REWRITE",
            "key": "user0001",
            "fields": {
              "SEC-USR-ID": "user0001",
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
        "app/cbl/COUSR02C.cbl:179-237",
        "app/cbl/COUSR02C.cbl:266-315",
        "app/cbl/COUSR02C.cbl:320-339",
        "app/cbl/COUSR02C.cbl:358-376",
        "app/cpy/CSUSR01Y.cpy:17-23",
        "app/cbl/COUSR02C.cbl:250-261",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    }
  ]
}
```

Uncovered paragraphs: none when combined with the existing scenarios.