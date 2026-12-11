The three conditions depend on uninitialised working storage before the commarea copy. They are preserved as one-line `platform` descriptions, making those scenarios non-runnable. Everything else is unchanged; no files were modified.

```json
{
 "program": "COCRDSLC",
 "scenarios": [
  {
   "id": "first-entry",
   "purpose": "Initialize a direct CCDL entry and display the search screen without processing supplied screen fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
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
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:254-279",
    "app/cbl/COCRDSLC.cbl:349-356",
    "app/cbl/COCRDSLC.cbl:394-406",
    "app/cbl/COCRDSLC.cbl:427-449",
    "app/cbl/COCRDSLC.cbl:457-576",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/bms/COCRDSL.bms:148-152"
   ]
  },
  {
   "id": "menu-entry-keeps-linkage-but-does-not-display-its-criteria",
   "purpose": "As the source does, copy menu linkage when the pre-copy working-storage test is false, retain its identifiers, but display initialized CC search fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CM00",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COMEN01C",
      "CDEMO-FROM-TRANID": "CM00",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-USER-ID": "TESTUSER",
      "CDEMO-USER-TYPE": "A",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "4000000000000001",
      "CA-FROM-PROGRAM": "COMEN01C",
      "CA-FROM-TRANID": "CM00"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:254-279",
    "app/cbl/COCRDSLC.cbl:339-356",
    "app/cbl/COCRDSLC.cbl:459-472",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cbl/COCRDSLC.cbl:394-406"
   ]
  },
  {
   "id": "pre-copy-menu-state-discards-incoming-linkage",
   "purpose": "As the source does, let the pre-copy working-storage menu context cause initialization of both commareas instead of copying the incoming values.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-CUST-ID": "123456789",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CA-FROM-PROGRAM": "COCRDLIC",
     "CA-FROM-TRANID": "CCLI"
    },
    "platform": "At the pre-copy test in COCRDSLC.cbl:268-270, uninitialised CARDDEMO-COMMAREA working storage contains CDEMO-FROM-PROGRAM=\"COMEN01C\" and CDEMO-PGM-CONTEXT=\"0\"; these are not values retained from an earlier call.",
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-FROM-TRANID": "CCLI",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-USER-ID": "TESTUSER",
      "CDEMO-USER-TYPE": "A",
      "CDEMO-CUST-ID": "123456789",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "4000000000000001",
      "CA-FROM-PROGRAM": "COCRDLIC",
      "CA-FROM-TRANID": "CCLI"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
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
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:268-279",
    "app/cbl/COCRDSLC.cbl:339-356",
    "app/cbl/COCRDSLC.cbl:457-497",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "list-entry-displays-found-card-with-protected-criteria",
   "purpose": "Read immediately on entry from COCRDLIC and protect both search fields when its last mapset is COCRDLI.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CA-FROM-PROGRAM": "COCRDLIC",
     "CA-FROM-TRANID": "CCLI"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "4000000000000001",
      "fields": {
       "CARD-NUM": "4000000000000001",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "009",
       "CARD-EMBOSSED-NAME": "ALICE EXAMPLE                                     ",
       "CARD-EXPIRAION-DATE": "2029-07-31",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-FROM-TRANID": "CCLI",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-LAST-MAPSET": "COCRDLI",
      "CDEMO-LAST-MAP": "CCRDLIA",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "4000000000000001",
      "CA-FROM-PROGRAM": "COCRDLIC",
      "CA-FROM-TRANID": "CCLI"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000001",
      "CRDNAME": "ALICE EXAMPLE                                     ",
      "CRDSTCD": "Y",
      "EXPMON": "07",
      "EXPYEAR": "2029",
      "INFOMSG": "   Displaying requested details         ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": true,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": true,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CA-FROM-PROGRAM": "COCRDLIC",
     "CA-FROM-TRANID": "CCLI"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:339-348",
    "app/cbl/COCRDSLC.cbl:474-485",
    "app/cbl/COCRDSLC.cbl:502-531",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cbl/COCRDSLC.cbl:736-754",
    "app/cpy/CVACT02Y.cpy:4-11"
   ]
  },
  {
   "id": "list-entry-bypasses-zero-validation-and-unlocks-for-other-mapset",
   "purpose": "As the source does, accept zero criteria supplied by COCRDLIC, read the zero card key, show its details with blank criteria, and leave criteria editable for another last mapset.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COMEN01",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "0000000000000000",
      "fields": {
       "CARD-NUM": "0000000000000000",
       "CARD-ACCT-ID": "00000000099",
       "CARD-CVV-CD": "001",
       "CARD-EMBOSSED-NAME": "ALICE EXAMPLE                                     ",
       "CARD-EXPIRAION-DATE": "2029-07-31",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-LAST-MAPSET": "COMEN01",
      "CDEMO-ACCT-ID": "00000000000",
      "CDEMO-CARD-NUM": "0000000000000000"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "                ",
      "CRDNAME": "ALICE EXAMPLE                                     ",
      "CRDSTCD": "Y",
      "EXPMON": "07",
      "EXPYEAR": "2029",
      "INFOMSG": "   Displaying requested details         ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:339-348",
    "app/cbl/COCRDSLC.cbl:459-485",
    "app/cbl/COCRDSLC.cbl:505-512",
    "app/cbl/COCRDSLC.cbl:541-550",
    "app/cbl/COCRDSLC.cbl:736-754"
   ]
  },
  {
   "id": "enter-found-card-ignores-account-mismatch-and-detail-edits",
   "purpose": "As the source does, find by card number alone, retain the typed account, ignore submitted detail edits, and display unvalidated record date and status bytes.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-ACCT-ID": "99999999999",
     "CDEMO-CARD-NUM": "9999999999999999"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "4000000000000001",
      "fields": {
       "CARD-NUM": "4000000000000001",
       "CARD-ACCT-ID": "00000000099",
       "CARD-CVV-CD": "009",
       "CARD-EMBOSSED-NAME": "ALICE EXAMPLE                                     ",
       "CARD-EXPIRAION-DATE": "ABCD-X7-??",
       "CARD-ACTIVE-STATUS": "?"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000000000000001",
     "CRDNAME": "CHANGED NAME",
     "CRDSTCD": "N",
     "EXPMON": "12",
     "EXPYEAR": "2099"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000001",
      "CRDNAME": "ALICE EXAMPLE                                     ",
      "CRDSTCD": "?",
      "EXPMON": "X7",
      "EXPYEAR": "ABCD",
      "INFOMSG": "   Displaying requested details         ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:357-369",
    "app/cbl/COCRDSLC.cbl:474-485",
    "app/cbl/COCRDSLC.cbl:608-640",
    "app/cbl/COCRDSLC.cbl:665-678",
    "app/cbl/COCRDSLC.cbl:706-719",
    "app/cbl/COCRDSLC.cbl:736-754",
    "app/cbl/COCRDSLC.cbl:84-90"
   ]
  },
  {
   "id": "entered-card-not-found",
   "purpose": "Report NOTFND for a valid search, retain both criteria, clear prior details, and mark both search fields red.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "4000000000000001",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000001",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Did not find cards for this search condition                                    ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:357-369",
    "app/cbl/COCRDSLC.cbl:428-428",
    "app/cbl/COCRDSLC.cbl:459-497",
    "app/cbl/COCRDSLC.cbl:515-539",
    "app/cbl/COCRDSLC.cbl:755-761"
   ]
  },
  {
   "id": "card-read-other-response",
   "purpose": "Format a non-NORMAL, non-NOTFND READ response; as the source does, mark only the account field red.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "platform": {
     "READ": {
      "file": "CARDDAT",
      "key": "4000000000000001",
      "WS-RESP-CD": 12,
      "WS-REAS-CD": 34,
      "response_class": "neither NORMAL nor NOTFND"
     }
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000001",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000012 ,RESP2 000000034      ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:41-44",
    "app/cbl/COCRDSLC.cbl:102-121",
    "app/cbl/COCRDSLC.cbl:494-496",
    "app/cbl/COCRDSLC.cbl:533-539",
    "app/cbl/COCRDSLC.cbl:762-771",
    "app/cpy-bms/COCRDSL.CPY:190-194"
   ]
  },
  {
   "id": "both-missing-overrides-account-prompt",
   "purpose": "As the source does, normalize an exact padded asterisk and spaces to missing input, then replace the first prompt with No input received.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "99999999999",
     "CDEMO-CARD-NUM": "9999999999999999"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "*          ",
     "CARDSID": "                "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "*          ",
      "CARDSID": "*               ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "No input received                                                               ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:357-363",
    "app/cbl/COCRDSLC.cbl:615-640",
    "app/cbl/COCRDSLC.cbl:651-660",
    "app/cbl/COCRDSLC.cbl:691-701",
    "app/cbl/COCRDSLC.cbl:541-550",
    "app/cbl/COCRDSLC.cbl:142-143"
   ]
  },
  {
   "id": "zero-account-is-missing",
   "purpose": "Treat eleven zero digits as an omitted account, retain the valid card, and skip the file read.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000000",
     "CARDSID": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "*          ",
      "CARDSID": "4000000000000001",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Account number not provided                                                     ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:357-363",
    "app/cbl/COCRDSLC.cbl:651-660",
    "app/cbl/COCRDSLC.cbl:706-719",
    "app/cbl/COCRDSLC.cbl:515-550",
    "app/cbl/COCRDSLC.cbl:138-139"
   ]
  },
  {
   "id": "zero-card-is-missing",
   "purpose": "Treat sixteen zero digits as an omitted card, retain the valid account, and position the cursor at the card field.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "0000000000000000"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "*               ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Card number not provided                                                        ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "CARDSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:357-363",
    "app/cbl/COCRDSLC.cbl:665-678",
    "app/cbl/COCRDSLC.cbl:691-701",
    "app/cbl/COCRDSLC.cbl:515-550",
    "app/cbl/COCRDSLC.cbl:140-141"
   ]
  },
  {
   "id": "short-account-fails-numeric-class-test",
   "purpose": "As the source does, reject a short account padded with spaces and clear its displayed value rather than echoing it.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "12345      ",
     "CARDSID": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "4000000000000001",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:615-620",
    "app/cbl/COCRDSLC.cbl:665-674",
    "app/cbl/COCRDSLC.cbl:706-719",
    "app/cbl/COCRDSLC.cbl:462-466",
    "app/cbl/COCRDSLC.cbl:515-539",
    "app/cbl/COCRDSLC.cbl:357-363"
   ]
  },
  {
   "id": "short-card-fails-numeric-class-test",
   "purpose": "As the source does, reject a short card padded with spaces and clear its displayed value rather than echoing it.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000            "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER                            ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "CARDSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:622-627",
    "app/cbl/COCRDSLC.cbl:665-678",
    "app/cbl/COCRDSLC.cbl:706-715",
    "app/cbl/COCRDSLC.cbl:468-472",
    "app/cbl/COCRDSLC.cbl:515-539",
    "app/cbl/COCRDSLC.cbl:357-363"
   ]
  },
  {
   "id": "both-nonnumeric-account-message-wins",
   "purpose": "As the source does, validate both fields but preserve the first account error, clear both values, and prioritize the account cursor.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "ABCDEFGHIJK",
     "CARDSID": "ABCDEFGHIJKLMNOP"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:629-640",
    "app/cbl/COCRDSLC.cbl:665-674",
    "app/cbl/COCRDSLC.cbl:706-715",
    "app/cbl/COCRDSLC.cbl:459-472",
    "app/cbl/COCRDSLC.cbl:515-539"
   ]
  },
  {
   "id": "missing-account-and-invalid-card",
   "purpose": "As the source does, preserve the account-missing message over the card-format error, showing an account asterisk and a blank card.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "           ",
     "CARDSID": "ABCDEFGHIJKLMNOP"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "*          ",
      "CARDSID": "                ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Account number not provided                                                     ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:615-640",
    "app/cbl/COCRDSLC.cbl:651-660",
    "app/cbl/COCRDSLC.cbl:706-715",
    "app/cbl/COCRDSLC.cbl:515-550"
   ]
  },
  {
   "id": "invalid-account-and-missing-card",
   "purpose": "As the source does, treat an embedded asterisk as invalid numeric input, preserve its error over the missing-card prompt, and show a card asterisk.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "12*45678901",
     "CARDSID": "*               "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "*               ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:615-640",
    "app/cbl/COCRDSLC.cbl:665-674",
    "app/cbl/COCRDSLC.cbl:691-701",
    "app/cbl/COCRDSLC.cbl:515-550"
   ]
  },
  {
   "id": "pf3-defaults-to-main-menu",
   "purpose": "Exit to COMEN01C when both origin fields are spaces, setting the outgoing navigation and user context without receiving the screen.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "99999999999",
     "CARDSID": "9999999999999999"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CCDL",
     "CDEMO-FROM-PROGRAM": "COCRDSLC",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDSL",
     "CDEMO-LAST-MAP": "CCRDSLA",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:291-334",
    "app/cpy/CSSTRPFY.cpy:34-35",
    "app/cpy/COCOM01Y.cpy:21-44"
   ]
  },
  {
   "id": "pf3-returns-to-originating-list",
   "purpose": "Use the incoming origin program and transaction as the destination, even when the incoming context would otherwise be invalid.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "2",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-CUST-ID": "123456789",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDLIC",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CCLI",
     "CDEMO-TO-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCDL",
     "CDEMO-FROM-PROGRAM": "COCRDSLC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDSL",
     "CDEMO-LAST-MAP": "CCRDSLA",
     "CDEMO-CUST-ID": "123456789",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:304-334",
    "app/cpy/CSSTRPFY.cpy:34-35"
   ]
  },
  {
   "id": "pf15-is-exit-and-program-default-is-independent",
   "purpose": "As the source does, map PF15 to PF3 and default a LOW-VALUES origin program independently of a populated origin transaction.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1"
    }
   },
   "when": {
    "aid": "PF15",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CCLI",
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CCDL",
     "CDEMO-FROM-PROGRAM": "COCRDSLC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDSL",
     "CDEMO-LAST-MAP": "CCRDSLA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:58-59",
    "app/cbl/COCRDSLC.cbl:291-334"
   ]
  },
  {
   "id": "pf3-defaults-only-missing-origin-transaction",
   "purpose": "Default a LOW-VALUES origin transaction to CM00 while retaining COCRDLIC as the destination program.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "\u0000\u0000\u0000\u0000",
     "CDEMO-PGM-CONTEXT": "1"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDLIC",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-TO-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCDL",
     "CDEMO-FROM-PROGRAM": "COCRDSLC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDSL",
     "CDEMO-LAST-MAP": "CCRDSLA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:305-334",
    "app/cpy/CSSTRPFY.cpy:34-35"
   ]
  },
  {
   "id": "unsupported-pf1-processes-as-enter",
   "purpose": "As the source does, turn unsupported PF1 into ENTER and show a validation error rather than the common invalid-key message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF1",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "                "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "*               ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Card number not provided                                                        ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "CARDSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:30-31",
    "app/cbl/COCRDSLC.cbl:291-299",
    "app/cbl/COCRDSLC.cbl:357-363",
    "app/cbl/COCRDSLC.cbl:622-627",
    "app/cbl/COCRDSLC.cbl:691-701",
    "app/cbl/COCRDSLC.cbl:515-550",
    "app/cpy/CSMSG01Y.cpy:20-21"
   ]
  },
  {
   "id": "clear-ignores-receive-error-and-validates-buffer",
   "purpose": "As the source does, process CLEAR as ENTER and ignore the RECEIVE response; buffer contents are fixed by the fixture because the source cannot determine failed-RECEIVE contents.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "platform": {
     "RECEIVE MAP": {
      "map": "CCRDSLA",
      "mapset": "COCRDSL",
      "WS-RESP-CD": 36,
      "WS-REAS-CD": 0,
      "response_class": "non-NORMAL",
      "buffer_fields": {
       "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
       "CARDSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
      }
     }
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "CLEAR",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "*          ",
      "CARDSID": "*               ",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "No input received                                                               ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": false,
       "color": "RED"
      },
      "CARDSID": {
       "protected": false,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:24-25",
    "app/cbl/COCRDSLC.cbl:291-299",
    "app/cbl/COCRDSLC.cbl:582-602",
    "app/cbl/COCRDSLC.cbl:608-640",
    "app/cbl/COCRDSLC.cbl:651-660",
    "app/cbl/COCRDSLC.cbl:691-701",
    "app/cbl/COCRDSLC.cbl:541-550"
   ]
  },
  {
   "id": "invalid-program-context-sends-plain-text",
   "purpose": "Reject a context other than 0 or 1 with the source's plain-text message and an immediate RETURN without CCDL or a returned commarea.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "2",
     "CDEMO-FROM-PROGRAM": "COMEN01C"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "messages": [
     {
      "kind": "SEND TEXT",
      "length": 75,
      "text": "UNEXPECTED DATA SCENARIO                                                   ",
      "erase": true,
      "freekb": true
     }
    ],
    "transfer": {
     "kind": "RETURN"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:304-380",
    "app/cbl/COCRDSLC.cbl:838-847"
   ]
  },
  {
   "id": "send-map-error-is-ignored",
   "purpose": "As the source does, return CCDL with reentry context despite a non-NORMAL SEND response; terminal contents are omitted because failed delivery is platform-dependent.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": {
     "SEND MAP": {
      "map": "CCRDSLA",
      "mapset": "COCRDSL",
      "WS-RESP-CD": 12,
      "response_class": "non-NORMAL",
      "raises_abend": false
     }
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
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
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:268-272",
    "app/cbl/COCRDSLC.cbl:349-356",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cbl/COCRDSLC.cbl:394-406"
   ]
  },
  {
   "id": "list-entry-not-found-keeps-criteria-protected",
   "purpose": "Report a failed immediate list-entry lookup while preserving protection and the original search values.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "4000000000000001",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-FROM-TRANID": "CCLI",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-LAST-MAPSET": "COCRDLI",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "4000000000000001"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000001",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Did not find cards for this search condition                                    ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": true,
       "color": "RED"
      },
      "CARDSID": {
       "protected": true,
       "color": "RED"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001",
     "CDEMO-LAST-MAPSET": "COCRDLI"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:339-348",
    "app/cbl/COCRDSLC.cbl:459-497",
    "app/cbl/COCRDSLC.cbl:505-539",
    "app/cbl/COCRDSLC.cbl:755-761",
    "app/cbl/COCRDSLC.cbl:565-576"
   ]
  },
  {
   "id": "platform-abend-sends-initialized-abend-data",
   "purpose": "Handle an injected platform abend; as the source does, leave initially space-filled ABEND-MSG blank rather than supplying the LOW-VALUES fallback message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "platform": {
     "RECEIVE MAP": {
      "map": "CCRDSLA",
      "mapset": "COCRDSL",
      "raises_abend": true
     },
     "abend_data_send_succeeds": true
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {}
   },
   "then": {
    "messages": [
     {
      "kind": "SEND",
      "length": 134,
      "nohandle": true,
      "fields": {
       "ABEND-CODE": "    ",
       "ABEND-CULPRIT": "COCRDSLC",
       "ABEND-REASON": "                                                  ",
       "ABEND-MSG": "                                                                        "
      }
     }
    ],
    "exit": {
     "kind": "ABEND",
     "ABCODE": "9999",
     "abend_handler_cancelled": true
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:250-252",
    "app/cbl/COCRDSLC.cbl:596-602",
    "app/cbl/COCRDSLC.cbl:857-877",
    "app/cpy/CSMSG02Y.cpy:21-29"
   ]
  },
  {
   "id": "read-wrapper-list-entry-zero-account-found-card",
   "purpose": "As the source does, read CARDDAT on list entry despite a zero account, display an expired inactive card, and protect the blank account field.",
   "label": "not verified by execution",
   "given": {
    "platform": "At the pre-copy test in COCRDSLC.cbl:268-270, uninitialised CARDDEMO-COMMAREA working storage contains CDEMO-FROM-PROGRAM=\"        \" and CDEMO-PGM-CONTEXT=\"0\"; these are not values retained from an earlier call.",
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000002222"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "4000000000002222",
      "fields": {
       "CARD-NUM": "4000000000002222",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "009",
       "CARD-EMBOSSED-NAME": "INACTIVE EXPIRED CARD                             ",
       "CARD-EXPIRAION-DATE": "2020-01-31",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-FROM-TRANID": "CCLI",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-LAST-MAPSET": "COCRDLI",
      "CDEMO-LAST-MAP": "CCRDLIA",
      "CDEMO-ACCT-ID": "00000000000",
      "CDEMO-CARD-NUM": "4000000000002222"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "erase": true,
     "freekb": true,
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "           ",
      "CARDSID": "4000000000002222",
      "CRDNAME": "INACTIVE EXPIRED CARD                             ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "2020",
      "INFOMSG": "   Displaying requested details         ",
      "ERRMSG": "                                                                                ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": true,
       "color": "DEFAULT"
      },
      "CARDSID": {
       "protected": true,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000002222",
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:254-279",
    "app/cbl/COCRDSLC.cbl:339-348",
    "app/cbl/COCRDSLC.cbl:726-731",
    "app/cbl/COCRDSLC.cbl:740-754",
    "app/cbl/COCRDSLC.cbl:412-422",
    "app/cbl/COCRDSLC.cbl:427-449",
    "app/cbl/COCRDSLC.cbl:459-496",
    "app/cbl/COCRDSLC.cbl:505-557",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cbl/COCRDSLC.cbl:394-406",
    "app/cpy/CVACT02Y.cpy:4-11",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy-bms/COCRDSL.CPY:147-200",
    "app/bms/COCRDSL.bms:148-152"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COCRDSLC/ (prompt, answer, log)"
  },
  {
   "id": "send-wrapper-reentry-zero-account-remains-protected",
   "purpose": "As the source does, reject the zero account on list-origin reentry, clear card details, and display a protected red asterisk where the account must be supplied.",
   "label": "not verified by execution",
   "given": {
    "platform": "At the pre-copy test in COCRDSLC.cbl:268-270, uninitialised CARDDEMO-COMMAREA working storage contains CDEMO-FROM-PROGRAM=\"        \" and CDEMO-PGM-CONTEXT=\"0\"; these are not values retained from an earlier call.",
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000002222"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDSLA",
    "fields": {
     "ACCTSID": "           ",
     "CARDSID": "4000000000002222"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDSLA",
     "mapset": "COCRDSL",
     "erase": true,
     "freekb": true,
     "fields": {
      "TRNNAME": "CCDL",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDSLC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "*          ",
      "CARDSID": "4000000000002222",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Account number not provided                                                     ",
      "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "protected": true,
       "color": "RED"
      },
      "CARDSID": {
       "protected": true,
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCDL",
     "length": 2000
    },
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-LAST-MAP": "CCRDLIA",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000002222",
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDSLC.cbl:268-279",
    "app/cbl/COCRDSLC.cbl:357-363",
    "app/cbl/COCRDSLC.cbl:582-602",
    "app/cbl/COCRDSLC.cbl:608-640",
    "app/cbl/COCRDSLC.cbl:651-660",
    "app/cbl/COCRDSLC.cbl:706-719",
    "app/cbl/COCRDSLC.cbl:412-422",
    "app/cbl/COCRDSLC.cbl:427-449",
    "app/cbl/COCRDSLC.cbl:459-496",
    "app/cbl/COCRDSLC.cbl:505-557",
    "app/cbl/COCRDSLC.cbl:565-576",
    "app/cbl/COCRDSLC.cbl:394-406",
    "app/cbl/COCRDSLC.cbl:138-139",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy-bms/COCRDSL.CPY:147-200",
    "app/bms/COCRDSL.bms:148-152"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COCRDSLC/ (prompt, answer, log)"
  }
 ]
}
```