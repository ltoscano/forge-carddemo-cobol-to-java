```json
{
 "scenarios": [
  {
   "program": "COPAUS1C",
   "id": "pf5-report-fraud-commits-returned-record",
   "purpose": "LINK to COPAUS2C, replace the entire child with the forced returned record and commit, then RETURN TRANSID CPVD.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     }
    },
    "data": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": {
       "ACCNTID": "00000000001"
      },
      "fields": {
       "PA-CUST-ID": "999999999"
      },
      "absent": false
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "ACCNTID": "00000000001",
       "PAUT9CTS": {
        "hex": "07766C000123456C"
       }
      },
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4300",
       "PA-FRAUD-RPT-DATE": "20220101"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "LINK",
      "resource": "COPAUS2C",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "commarea": {
        "WS-FRD-UPDATE-STATUS": "S",
        "WS-FRAUD-AUTH-RECORD": {
         "PA-AUTHORIZATION-KEY": {
          "hex": "07766C000123456C"
         },
         "PA-AUTH-ORIG-DATE": "220609",
         "PA-AUTH-ORIG-TIME": "123456",
         "PA-CARD-NUM": "4111111111111111",
         "PA-AUTH-RESP-CODE": "05",
         "PA-AUTH-RESP-REASON": "4300",
         "PA-APPROVED-AMT": "+0000000042.75",
         "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
         "PA-AUTH-FRAUD": "F",
         "PA-FRAUD-RPT-DATE": "20220610",
         "FILLER": "ABCDEFGHIJKLMNOPQ"
        }
       }
      }
     },
     {
      "command": "REPL",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "SYNCPOINT",
      "occurrence": 1,
      "response": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COPAU1A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CPVD"
    },
    "screen": {
     "map": "COPAU1A",
     "erase": true,
     "cursor": "CARDNUM",
     "fields": {
      "TRNNAME": "CPVD",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COPAUS1C",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "CARDNUM": "4111111111111111",
      "AUTHDT": "06/09/22  ",
      "AUTHTM": "12:34:56  ",
      "AUTHRSP": "D",
      "AUTHRSN": "4300-ACCOUNT CLOSED ",
      "AUTHCD": "000000",
      "AUTHAMT": "       42.75",
      "POSEMD": "00  ",
      "AUTHSRC": "          ",
      "MCCCD": "    ",
      "CRDEXP": "  /  ",
      "AUTHTYP": "              ",
      "TRNID": "               ",
      "AUTHMTC": " ",
      "AUTHFRD": "F-20220610",
      "MERNAME": "ABCDEFGHIJKLMNOPQRSTUV   ",
      "MERID": "               ",
      "MERCITY": "                         ",
      "MERST": "  ",
      "MERZIP": "          ",
      "ERRMSG": "AUTH MARKED FRAUD...                                                          "
     },
     "colors": {
      "AUTHRSP": "RED"
     }
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     },
     "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
    },
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "UPDATE",
      "key": {
       "ACCNTID": "00000000001",
       "PAUT9CTS": {
        "hex": "07766C000123456C"
       }
      },
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-TYPE": "    ",
       "PA-CARD-EXPIRY-DATE": "    ",
       "PA-MESSAGE-TYPE": "      ",
       "PA-MESSAGE-SOURCE": "      ",
       "PA-AUTH-ID-CODE": "      ",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4300",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000000.00",
       "PA-APPROVED-AMT": "+0000000042.75",
       "PA-MERCHANT-CATAGORY-CODE": "    ",
       "PA-ACQR-COUNTRY-CODE": "   ",
       "PA-POS-ENTRY-MODE": "00",
       "PA-MERCHANT-ID": "               ",
       "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
       "PA-MERCHANT-CITY": "             ",
       "PA-MERCHANT-STATE": "  ",
       "PA-MERCHANT-ZIP": "         ",
       "PA-TRANSACTION-ID": "               ",
       "PA-MATCH-STATUS": " ",
       "PA-AUTH-FRAUD": "F",
       "PA-FRAUD-RPT-DATE": "20220610",
       "FILLER": "ABCDEFGHIJKLMNOPQ"
      }
     }
    ],
    "output_contains": [
     "RPT DT: 20220610",
     {
      "command": "LINK",
      "store": "COPAUS2C",
      "count": 1
     }
    ],
    "exit": {
     "kind": "RETURN",
     "transid": "CPVD",
     "commarea_name": "CARDDEMO-COMMAREA"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:62",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:93-104",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:520-538",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:557-559",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
   ]
  },
  {
   "program": "COPAUS1C",
   "id": "pf5-remove-confirmed-fraud",
   "purpose": "Remove confirmed fraud using the forced LINK result, commit the returned record, then RETURN TRANSID CPVD.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     }
    },
    "data": [
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": {
       "ACCNTID": "00000000001"
      },
      "fields": {},
      "absent": false
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "ACCNTID": "00000000001",
       "PAUT9CTS": {
        "hex": "07766C000123456C"
       }
      },
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4400",
       "PA-AUTH-FRAUD": "F",
       "PA-FRAUD-RPT-DATE": "20220601"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "LINK",
      "resource": "COPAUS2C",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "commarea": {
        "WS-FRD-UPDATE-STATUS": "S",
        "WS-FRAUD-AUTH-RECORD": {
         "PA-AUTHORIZATION-KEY": {
          "hex": "07766C000123456C"
         },
         "PA-AUTH-ORIG-DATE": "220609",
         "PA-AUTH-ORIG-TIME": "123456",
         "PA-CARD-NUM": "4111111111111111",
         "PA-AUTH-RESP-CODE": "05",
         "PA-AUTH-RESP-REASON": "4400",
         "PA-AUTH-FRAUD": "R",
         "PA-FRAUD-RPT-DATE": "20220610"
        }
       }
      }
     },
     {
      "command": "REPL",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "SYNCPOINT",
      "occurrence": 1,
      "response": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COPAU1A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CPVD"
    },
    "screen": {
     "map": "COPAU1A",
     "erase": true,
     "cursor": "CARDNUM",
     "fields": {
      "TRNNAME": "CPVD",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COPAUS1C",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "CARDNUM": "4111111111111111",
      "AUTHDT": "06/09/22  ",
      "AUTHTM": "12:34:56  ",
      "AUTHRSP": "D",
      "AUTHRSN": "4400-EXCED DAILY LMT",
      "AUTHCD": "000000",
      "AUTHAMT": "        0.00",
      "POSEMD": "00  ",
      "AUTHSRC": "          ",
      "MCCCD": "    ",
      "CRDEXP": "  /  ",
      "AUTHTYP": "              ",
      "TRNID": "               ",
      "AUTHMTC": " ",
      "AUTHFRD": "R-20220610",
      "MERNAME": "                         ",
      "MERID": "               ",
      "MERCITY": "                         ",
      "MERST": "  ",
      "MERZIP": "          ",
      "ERRMSG": "AUTH FRAUD REMOVED...                                                         "
     },
     "colors": {
      "AUTHRSP": "RED"
     }
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     },
     "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
    },
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "UPDATE",
      "key": {
       "ACCNTID": "00000000001",
       "PAUT9CTS": {
        "hex": "07766C000123456C"
       }
      },
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-TYPE": "    ",
       "PA-CARD-EXPIRY-DATE": "    ",
       "PA-MESSAGE-TYPE": "      ",
       "PA-MESSAGE-SOURCE": "      ",
       "PA-AUTH-ID-CODE": "      ",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "4400",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000000.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "    ",
       "PA-ACQR-COUNTRY-CODE": "   ",
       "PA-POS-ENTRY-MODE": "00",
       "PA-MERCHANT-ID": "               ",
       "PA-MERCHANT-NAME": "                      ",
       "PA-MERCHANT-CITY": "             ",
       "PA-MERCHANT-STATE": "  ",
       "PA-MERCHANT-ZIP": "         ",
       "PA-TRANSACTION-ID": "               ",
       "PA-MATCH-STATUS": " ",
       "PA-AUTH-FRAUD": "R",
       "PA-FRAUD-RPT-DATE": "20220610",
       "FILLER": "                 "
      }
     }
    ],
    "output_contains": [
     "RPT DT: 20220610",
     {
      "command": "LINK",
      "store": "COPAUS2C",
      "count": 1
     }
    ],
    "exit": {
     "kind": "RETURN",
     "transid": "CPVD",
     "commarea_name": "CARDDEMO-COMMAREA"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:63",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:522-538",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:50-54"
   ]
  },
  {
   "program": "COPAUS1C",
   "id": "pf5-rereports-removed-fraud-and-accepts-fw",
   "purpose": "Treat R as reportable again and accept FW at every DL/I success check, then RETURN TRANSID CPVD after LINK.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     }
    },
    "responses": [
     {
      "command": "SCHD",
      "resource": "PSBPAUTB",
      "occurrence": 1,
      "response": "FW"
     },
     {
      "command": "GU",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "FW"
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "fields": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "5100",
        "PA-AUTH-FRAUD": "R",
        "PA-FRAUD-RPT-DATE": "20220601"
       }
      }
     },
     {
      "command": "LINK",
      "resource": "COPAUS2C",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "commarea": {
        "WS-FRD-UPDATE-STATUS": "S",
        "WS-FRAUD-AUTH-RECORD": {
         "PA-AUTHORIZATION-KEY": {
          "hex": "07766C000123456C"
         },
         "PA-AUTH-ORIG-DATE": "220609",
         "PA-AUTH-ORIG-TIME": "123456",
         "PA-CARD-NUM": "4111111111111111",
         "PA-AUTH-RESP-CODE": "05",
         "PA-AUTH-RESP-REASON": "5100",
         "PA-AUTH-FRAUD": "F",
         "PA-FRAUD-RPT-DATE": "20220610"
        }
       }
      }
     },
     {
      "command": "REPL",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "FW"
     },
     {
      "command": "SYNCPOINT",
      "occurrence": 1,
      "response": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COPAU1A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CPVD"
    },
    "screen": {
     "map": "COPAU1A",
     "erase": true,
     "cursor": "CARDNUM",
     "fields": {
      "TRNNAME": "CPVD",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COPAUS1C",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "CARDNUM": "4111111111111111",
      "AUTHDT": "06/09/22  ",
      "AUTHTM": "12:34:56  ",
      "AUTHRSP": "D",
      "AUTHRSN": "5100-CARD FRAUD     ",
      "AUTHCD": "000000",
      "AUTHAMT": "        0.00",
      "POSEMD": "00  ",
      "AUTHSRC": "          ",
      "MCCCD": "    ",
      "CRDEXP": "  /  ",
      "AUTHTYP": "              ",
      "TRNID": "               ",
      "AUTHMTC": " ",
      "AUTHFRD": "F-20220610",
      "MERNAME": "                         ",
      "MERID": "               ",
      "MERCITY": "                         ",
      "MERST": "  ",
      "MERZIP": "          ",
      "ERRMSG": "AUTH MARKED FRAUD...                                                          "
     },
     "colors": {
      "AUTHRSP": "RED"
     }
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     },
     "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
    },
    "data_changes": [
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "operation": "UPDATE",
      "key": {
       "ACCNTID": "00000000001",
       "PAUT9CTS": {
        "hex": "07766C000123456C"
       }
      },
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-TYPE": "    ",
       "PA-CARD-EXPIRY-DATE": "    ",
       "PA-MESSAGE-TYPE": "      ",
       "PA-MESSAGE-SOURCE": "      ",
       "PA-AUTH-ID-CODE": "      ",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "5100",
       "PA-PROCESSING-CODE": "000000",
       "PA-TRANSACTION-AMT": "+0000000000.00",
       "PA-APPROVED-AMT": "+0000000000.00",
       "PA-MERCHANT-CATAGORY-CODE": "    ",
       "PA-ACQR-COUNTRY-CODE": "   ",
       "PA-POS-ENTRY-MODE": "00",
       "PA-MERCHANT-ID": "               ",
       "PA-MERCHANT-NAME": "                      ",
       "PA-MERCHANT-CITY": "             ",
       "PA-MERCHANT-STATE": "  ",
       "PA-MERCHANT-ZIP": "         ",
       "PA-TRANSACTION-ID": "               ",
       "PA-MATCH-STATUS": " ",
       "PA-AUTH-FRAUD": "F",
       "PA-FRAUD-RPT-DATE": "20220610",
       "FILLER": "                 "
      }
     }
    ],
    "output_contains": [
     "RPT DT: 20220610",
     {
      "command": "LINK",
      "store": "COPAUS2C",
      "count": 1
     }
    ],
    "exit": {
     "kind": "RETURN",
     "transid": "CPVD",
     "commarea_name": "CARDDEMO-COMMAREA"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:64",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:79-80",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-255",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:447-448",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:473-474",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:530-538",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:590-591"
   ]
  },
  {
   "program": "COPAUS1C",
   "id": "pf5-linked-application-failure",
   "purpose": "A normal LINK with non-success status copies its message, rolls back, skips REPL, and displays the locally toggled record, then RETURN TRANSID CPVD.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     }
    },
    "responses": [
     {
      "command": "SCHD",
      "resource": "PSBPAUTB",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GU",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "fields": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "5200",
        "PA-FRAUD-RPT-DATE": "20220101"
       }
      }
     },
     {
      "command": "LINK",
      "resource": "COPAUS2C",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "commarea": {
        "WS-FRD-UPDATE-STATUS": "F",
        "WS-FRD-ACT-MSG": "12345678901234567890123456789012345678901234567890",
        "WS-FRAUD-AUTH-RECORD": {
         "PA-AUTHORIZATION-KEY": {
          "hex": "07766C000123455C"
         },
         "PA-APPROVED-AMT": "+0000000999.99",
         "PA-AUTH-FRAUD": "R",
         "PA-FRAUD-RPT-DATE": "20220610"
        }
       }
      }
     },
     {
      "command": "SYNCPOINT",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "ROLLBACK": true
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COPAU1A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CPVD"
    },
    "screen": {
     "map": "COPAU1A",
     "erase": true,
     "cursor": "CARDNUM",
     "fields": {
      "TRNNAME": "CPVD",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COPAUS1C",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "CARDNUM": "4111111111111111",
      "AUTHDT": "06/09/22  ",
      "AUTHTM": "12:34:56  ",
      "AUTHRSP": "D",
      "AUTHRSN": "5200-MERCHANT FRAUD ",
      "AUTHCD": "000000",
      "AUTHAMT": "        0.00",
      "POSEMD": "00  ",
      "AUTHSRC": "          ",
      "MCCCD": "    ",
      "CRDEXP": "  /  ",
      "AUTHTYP": "              ",
      "TRNID": "               ",
      "AUTHMTC": " ",
      "AUTHFRD": "F-20220101",
      "MERNAME": "                         ",
      "MERID": "               ",
      "MERCITY": "                         ",
      "MERST": "  ",
      "MERZIP": "          ",
      "ERRMSG": "12345678901234567890123456789012345678901234567890                            "
     },
     "colors": {
      "AUTHRSP": "RED"
     }
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     },
     "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
    },
    "data_changes": [],
    "exit": {
     "kind": "RETURN",
     "transid": "CPVD",
     "commarea_name": "CARDDEMO-COMMAREA"
    },
    "output_contains": [
     {
      "command": "LINK",
      "store": "COPAUS2C",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:65",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:344-347",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
   ]
  },
  {
   "program": "COPAUS1C",
   "id": "pf5-link-platform-failure",
   "purpose": "A nonnormal LINK rolls back without a message or REPL but displays the locally toggled R, then RETURN TRANSID CPVD.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     }
    },
    "responses": [
     {
      "command": "SCHD",
      "resource": "PSBPAUTB",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GU",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "fields": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "5300",
        "PA-AUTH-FRAUD": "F",
        "PA-FRAUD-RPT-DATE": "20220601"
       }
      }
     },
     {
      "command": "LINK",
      "resource": "COPAUS2C",
      "occurrence": 1,
      "response": "PGMIDERR"
     },
     {
      "command": "SYNCPOINT",
      "occurrence": 1,
      "response": "NORMAL",
      "detail": {
       "ROLLBACK": true
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COPAU1A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CPVD"
    },
    "screen": {
     "map": "COPAU1A",
     "erase": true,
     "cursor": "CARDNUM",
     "fields": {
      "TRNNAME": "CPVD",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COPAUS1C",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "CARDNUM": "4111111111111111",
      "AUTHDT": "06/09/22  ",
      "AUTHTM": "12:34:56  ",
      "AUTHRSP": "D",
      "AUTHRSN": "5300-LOST CARD      ",
      "AUTHCD": "000000",
      "AUTHAMT": "        0.00",
      "POSEMD": "00  ",
      "AUTHSRC": "          ",
      "MCCCD": "    ",
      "CRDEXP": "  /  ",
      "AUTHTYP": "              ",
      "TRNID": "               ",
      "AUTHMTC": " ",
      "AUTHFRD": "R-20220601",
      "MERNAME": "                         ",
      "MERID": "               ",
      "MERCITY": "                         ",
      "MERST": "  ",
      "MERZIP": "          ",
      "ERRMSG": "                                                                              "
     },
     "colors": {
      "AUTHRSP": "RED"
     }
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CPVD-PAU-SELECTED": {
      "hex": "07766C000123456C"
     },
     "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
    },
    "data_changes": [],
    "exit": {
     "kind": "RETURN",
     "transid": "CPVD",
     "commarea_name": "CARDDEMO-COMMAREA"
    },
    "output_contains": [
     {
      "command": "LINK",
      "store": "COPAUS2C",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:66",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
    "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
   ]
  }
 ],
 "notes": [
  "All five then.transfer objects now state RETURN TRANSID CPVD. COPAUS1C.cbl:36 defines CPVD; :187-189 performs MARK-AUTH-FRAUD and sends the screen; :248-265 continues after LINK; :202-205 returns with CARDDEMO-COMMAREA.",
  "Dropped the outgoing LINK area description, including commarea_name, length and commarea, rather than moving it to an unrecognized then key. No contract observes these call arguments, so retaining them would provide documentation only. The purposes no longer claim that the scenarios compare the passed action or record. then.commarea still describes the final returned CARDDEMO-COMMAREA.",
  "Kept every forced LINK answer unchanged: an unconsumed answer fails the scenario. Added an output_contains assertion for exactly one announced LINK to COPAUS2C in each scenario; this additionally checks the count, without asserting call arguments.",
  "The forced LINK does not run COPAUS2C or change AUTHFRDS. NORMAL overlays the named detail.commarea fields on WS-FRAUD-DATA; PGMIDERR only sets EIBRESP. Existing returned-record, screen and data_changes expectations remain unchanged.",
  "Kept then.exit unchanged as descriptive information. Its transid is not compared; CPVD is now asserted by then.transfer. All other existing then values, given and when are unchanged.",
  "pf5-rereports-removed-fraud-and-accepts-fw still cannot be run because its expected UPDATE targets a segment absent from given.data. Its transfer is restated anyway. COPAUS1C.cbl:522-527 copies the returned record and issues REPL, and :530-538 accepts success and commits; this restatement does not repair the fixture.",
  "No additional source contradiction was found in the retained expected values. In particular, application failure skips the returned-record copy at COPAUS1C.cbl:522 because :253-258 takes the failure branch; :264-265 and :344-347 therefore display the locally toggled record.",
  "No repository files were modified, and no scenario execution is claimed."
 ]
}
```