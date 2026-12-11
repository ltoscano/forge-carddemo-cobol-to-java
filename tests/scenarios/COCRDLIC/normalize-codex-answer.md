All conditions are expressible with `responses`; no `platform` entries are needed. No files were modified.

```json
{
 "program": "COCRDLIC",
 "scenarios": [
  {
   "id": "first-entry-seven-rows-and-lookahead",
   "purpose": "Initialize a direct CCLI entry, display seven cards, and save the eighth card as the next-page starting key.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000004",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000005",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000006",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "N",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000004",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000005",
      "CRDSTS5": "N",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000006",
      "CRDSTS6": "Y",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y",
     "WS-RETURN-FLAG": " "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:300-350",
    "app/cbl/COCRDLIC.cbl:572-619",
    "app/cbl/COCRDLIC.cbl:624-742",
    "app/cbl/COCRDLIC.cbl:748-946",
    "app/cbl/COCRDLIC.cbl:1123-1231",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy/CVACT02Y.cpy:4-11",
    "app/cpy-bms/COCRDLI.CPY:289-560"
   ]
  },
  {
   "id": "first-entry-empty-file",
   "purpose": "Display the no-records message on page 1; omit last-key fields because the failed READNEXT buffer is platform-dependent.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [],
    "responses": [
     {
      "command": "STARTBR",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "RESP2": 0
      }
     },
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 20,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "INFOMSG": "                                             ",
      "ERRMSG": "NO RECORDS FOUND FOR THIS SEARCH CONDITION.                                   "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "                ",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000000",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:315-325",
    "app/cbl/COCRDLIC.cbl:1123-1156",
    "app/cbl/COCRDLIC.cbl:1233-1259",
    "app/cbl/COCRDLIC.cbl:895-930",
    "app/cbl/COCRDLIC.cbl:604-619"
   ]
  },
  {
   "id": "menu-entry-discards-saved-list-context",
   "purpose": "As the source does, reset saved pagination and hide incoming account/card context without using it to filter a non-admin user's initial list; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-SCREEN-NUM": "7",
     "WS-CA-FIRST-CARD-NUM": "9000000000000000",
     "WS-CA-LAST-CARD-NUM": "9999999999999999",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COMEN01C",
      "CDEMO-PGM-CONTEXT": "0"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:327-362",
    "app/cbl/COCRDLIC.cbl:572-619",
    "app/cbl/COCRDLIC.cbl:837-868",
    "app/cbl/COCRDLIC.cbl:1156-1181",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cbl/COCRDLIC.cbl:1382-1405"
   ]
  },
  {
   "id": "external-entry-displays-but-does-not-apply-context",
   "purpose": "As the source does, show account/card context from a non-menu entering program while listing an unrelated card; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDSLC",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDSLC",
      "CDEMO-PGM-CONTEXT": "0"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "00000000002",
      "CARDSID": "4000000000000002",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-TYPE": "A",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:336-362",
    "app/cbl/COCRDLIC.cbl:572-582",
    "app/cbl/COCRDLIC.cbl:837-868",
    "app/cbl/COCRDLIC.cbl:1382-1405"
   ]
  },
  {
   "id": "external-reentry-clears-common-context",
   "purpose": "As the source does, reset the entire common and saved areas on external reentry, including user identity and admin type; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDUPC",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-TO-PROGRAM": "COCRDUPC",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "CDEMO-CUST-ID": "123456789",
     "WS-CA-SCREEN-NUM": "8",
     "WS-CA-FIRST-CARD-NUM": "9000000000000000"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDUPC",
      "CDEMO-PGM-CONTEXT": "1"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-ID": "        ",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-TO-PROGRAM": "        ",
     "CDEMO-TO-TRANID": "    ",
     "CDEMO-CUST-ID": "000000000",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:458-482",
    "app/cbl/COCRDLIC.cbl:837-868",
    "app/cbl/COCRDLIC.cbl:1156-1181",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "pf3-from-another-program-restarts-list",
   "purpose": "As the source does, PF3 from a program other than COCRDLIC resets and lists cards instead of transferring to the menu; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-ACCT-ID": "00000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-USER-ID": "        ",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:384-406",
    "app/cbl/COCRDLIC.cbl:458-482",
    "app/cpy/CSSTRPFY.cpy:34-35"
   ]
  },
  {
   "id": "both-filters-match-one-card",
   "purpose": "Require both received filters to match, accept DUPREC like NORMAL, and show an inactive expired card without further validation; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "N",
       "CARD-CVV-CD": "007",
       "CARD-EXPIRAION-DATE": "2000-01-01"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 2,
      "response": 14,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000002",
     "CARDSID": "4000000000000002"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "00000000002",
      "CARDSID": "4000000000000002",
      "ACCTNO1": "00000000002",
      "CRDNUM1": "4000000000000002",
      "CRDSTS1": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:951-1066",
    "app/cbl/COCRDLIC.cbl:1156-1187",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cbl/COCRDLIC.cbl:1382-1405",
    "app/cpy/CVACT02Y.cpy:4-11"
   ]
  },
  {
   "id": "account-filter-skips-other-accounts",
   "purpose": "Browse in card-number order and compact only matching accounts into consecutive rows; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "00000000001",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000003",
      "CRDSTS2": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1003-1066",
    "app/cbl/COCRDLIC.cbl:1156-1187",
    "app/cbl/COCRDLIC.cbl:1382-1405"
   ]
  },
  {
   "id": "card-filter-without-account",
   "purpose": "Allow a card-only filter and leave the account filter blank; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CARDSID": "4000000000000002"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "CARDSID": "4000000000000002",
      "ACCTNO1": "00000000002",
      "CRDNUM1": "4000000000000002",
      "CRDSTS1": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1003-1066",
    "app/cbl/COCRDLIC.cbl:1382-1405",
    "app/cbl/COCRDLIC.cbl:1156-1181"
   ]
  },
  {
   "id": "valid-filters-with-no-joint-match",
   "purpose": "Show no records when the existing card belongs to a different account; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "4000000000000002"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "00000000001",
      "CARDSID": "4000000000000002",
      "INFOMSG": "                                             ",
      "ERRMSG": "NO RECORDS FOUND FOR THIS SEARCH CONDITION.                                   "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "                ",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000000",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1382-1405",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cbl/COCRDLIC.cbl:924-930"
   ]
  },
  {
   "id": "cleared-filters-retain-page-and-start-key",
   "purpose": "As the source does, treat zero and LOW-VALUES filters as absent but retain the saved start key and page number; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-FIRST-CARD-NUM": "4000000000000003",
     "WS-CA-SCREEN-NUM": "4"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000003",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000000",
     "CARDSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "4  ",
      "ACCTNO1": "00000000003",
      "CRDNUM1": "4000000000000003",
      "CRDSTS1": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000003",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000003",
     "WS-CA-SCREEN-NUM": "4",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:572-582",
    "app/cbl/COCRDLIC.cbl:1003-1047",
    "app/cbl/COCRDLIC.cbl:1173-1181",
    "app/cbl/COCRDLIC.cbl:844-867"
   ]
  },
  {
   "id": "invalid-account-prevents-navigation-and-browse",
   "purpose": "Reject a short space-padded account, retain saved rows, protect every selector, and give validation precedence over PF7.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-NEXT-PAGE-IND": "Y",
     "WS-ROW-ACCTNO(1)": "00000000001",
     "WS-ROW-CARD-NUM(1)": "4000000000000001",
     "WS-ROW-CARD-STATUS(1)": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "123        ",
     "CARDSID": "4000000000000002",
     "CRDSEL1": "X"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "123        ",
      "CARDSID": "4000000000000002",
      "CRDSEL1": "X",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "                                             ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                          "
     },
     "attributes": {
      "ACCTSID": {
       "color": "DFHRED",
       "cursor_marker": -1
      },
      "CRDSEL1": {
       "attribute": "DFHBMPRF"
      },
      "CRDSEL2": {
       "attribute": "DFHBMPRO"
      },
      "CRDSEL3": {
       "attribute": "DFHBMPRO"
      },
      "CRDSEL4": {
       "attribute": "DFHBMPRO"
      },
      "CRDSEL5": {
       "attribute": "DFHBMPRO"
      },
      "CRDSEL6": {
       "attribute": "DFHBMPRO"
      },
      "CRDSEL7": {
       "attribute": "DFHBMPRO"
      }
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "4000000000000002",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:410-438",
    "app/cbl/COCRDLIC.cbl:1003-1029",
    "app/cbl/COCRDLIC.cbl:1036-1077",
    "app/cbl/COCRDLIC.cbl:748-831",
    "app/cbl/COCRDLIC.cbl:872-904"
   ]
  },
  {
   "id": "invalid-card-filter",
   "purpose": "Reject a short space-padded card number, clear its common-area value, and position the cursor on CARDSID.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-CARD-NUM": "4000000000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CARDSID": "123             "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "CARDSID": "123             ",
      "INFOMSG": "                                             ",
      "ERRMSG": "CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER                          "
     },
     "attributes": {
      "CARDSID": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     },
     "cursor": "CARDSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:419-438",
    "app/cbl/COCRDLIC.cbl:1036-1077",
    "app/cbl/COCRDLIC.cbl:856-880",
    "app/cbl/COCRDLIC.cbl:895-900"
   ]
  },
  {
   "id": "both-invalid-filters-account-message-wins",
   "purpose": "Keep the account error when both filters fail, skip selection validation, and omit the platform-selected cursor because both filter fields receive cursor markers.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "ABCDEFGHIJK",
     "CARDSID": "ABCDEFGHIJKLMNOP",
     "CRDSEL1": "S",
     "CRDSEL2": "U"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "ABCDEFGHIJK",
      "CARDSID": "ABCDEFGHIJKLMNOP",
      "INFOMSG": "                                             ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                          "
     },
     "attributes": {
      "ACCTSID": {
       "color": "DFHRED",
       "cursor_marker": -1
      },
      "CARDSID": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-LAST-PAGE-DISPLAYED": "9"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:989-996",
    "app/cbl/COCRDLIC.cbl:1017-1025",
    "app/cbl/COCRDLIC.cbl:1052-1077",
    "app/cbl/COCRDLIC.cbl:872-880",
    "app/cbl/COCRDLIC.cbl:419-438"
   ]
  },
  {
   "id": "multiple-actions-rebrowse-from-beginning",
   "purpose": "As the source does, reject multiple actions before navigation, rebrowse from the initialized blank key while retaining page 3, and keep the multiple-action message over an invalid code; failed-read last key and multi-marker cursor choice are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000003",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL1": "S",
     "CRDSEL2": "U",
     "CRDSEL3": "X"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "3  ",
      "CRDSEL1": "S",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "CRDSEL2": "U",
      "ACCTNO2": "00000000002",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "N",
      "CRDSEL3": "X",
      "ACCTNO3": "00000000003",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "PLEASE SELECT ONLY ONE RECORD TO VIEW OR UPDATE                               "
     },
     "attributes": {
      "CRDSEL1": {
       "color": "DFHRED"
      },
      "CRDSEL2": {
       "color": "DFHRED",
       "cursor_marker": -1
      },
      "CRDSEL3": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:300-302",
    "app/cbl/COCRDLIC.cbl:410-438",
    "app/cbl/COCRDLIC.cbl:1073-1115",
    "app/cbl/COCRDLIC.cbl:751-785",
    "app/cbl/COCRDLIC.cbl:905-916",
    "app/cbl/COCRDLIC.cbl:1233-1245"
   ]
  },
  {
   "id": "lowercase-row-one-action-is-invalid",
   "purpose": "As the source does, reject lowercase s, redisplay it in red, and set no row-1 cursor marker; actual cursor choice and failed-read last key are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL1": "s"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "CRDSEL1": "s",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "INVALID ACTION CODE                                                           "
     },
     "attributes": {
      "CRDSEL1": {
       "color": "DFHRED",
       "attribute": "DFHBMFSE"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:419-438",
    "app/cbl/COCRDLIC.cbl:1079-1115",
    "app/cbl/COCRDLIC.cbl:751-762",
    "app/cbl/COCRDLIC.cbl:884-886",
    "app/cbl/COCRDLIC.cbl:1238-1245"
   ]
  },
  {
   "id": "invalid-row-seven-action-has-cursor",
   "purpose": "Reject an invalid seventh-row action and position the cursor there; exactly seven matching records also exercise ENDFILE on lookahead.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000004",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000005",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000006",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL7": "u"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "Y",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000004",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000005",
      "CRDSTS5": "Y",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000006",
      "CRDSTS6": "Y",
      "CRDSEL7": "u",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "INVALID ACTION CODE                                                           "
     },
     "attributes": {
      "CRDSEL7": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     },
     "cursor": "CRDSEL7"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000007",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1099-1115",
    "app/cbl/COCRDLIC.cbl:822-830",
    "app/cbl/COCRDLIC.cbl:1191-1221",
    "app/cbl/COCRDLIC.cbl:419-438"
   ]
  },
  {
   "id": "select-seventh-saved-row-for-detail",
   "purpose": "Transfer saved row 7 to COCRDSLC without rereading CARDDAT; change admin type to U and pass only the common area.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-TO-PROGRAM": "KEEPME  ",
     "CDEMO-TO-TRANID": "KEEP",
     "WS-ROW-ACCTNO(7)": "00000000007",
     "WS-ROW-CARD-NUM(7)": "4000000000000007",
     "WS-ROW-CARD-STATUS(7)": "N"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL7": "S"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDSLC",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-TO-PROGRAM": "KEEPME  ",
     "CDEMO-TO-TRANID": "KEEP",
     "CDEMO-ACCT-ID": "00000000007",
     "CDEMO-CARD-NUM": "4000000000000007"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:517-541",
    "app/cbl/COCRDLIC.cbl:969-978",
    "app/cbl/COCRDLIC.cbl:1097-1115",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "update-request-uses-saved-row-not-new-filter",
   "purpose": "As the source does, transfer saved row 2 to COCRDUPC even when new valid filters name another card; perform no update in COCRDLIC.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-TO-PROGRAM": "KEEPME  ",
     "WS-ROW-ACCTNO(2)": "00000000002",
     "WS-ROW-CARD-NUM(2)": "4000000000000002",
     "WS-ROW-CARD-STATUS(2)": "N"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000003",
     "CARDSID": "4000000000000003",
     "CRDSEL2": "U"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDUPC",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-TO-PROGRAM": "KEEPME  ",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1026-1028",
    "app/cbl/COCRDLIC.cbl:1063-1065",
    "app/cbl/COCRDLIC.cbl:545-569",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "injected-selection-of-empty-saved-row",
   "purpose": "As the source does, accept an S for an empty saved row without checking row existence and transfer its LOW-VALUES account/card bytes.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL7": "S"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDSLC",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CDEMO-CARD-NUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1073-1115",
    "app/cbl/COCRDLIC.cbl:517-541",
    "app/cbl/COCRDLIC.cbl:252-260",
    "app/cpy/COCOM01Y.cpy:38-41"
   ]
  },
  {
   "id": "pf3-exit-overrides-input-errors",
   "purpose": "Transfer to COMEN01C despite invalid received inputs; as the source does, the local PF03 PRESSED.EXITING message is neither displayed nor passed.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-TO-TRANID": "KEEP"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "ABCDEFGHIJK",
     "CARDSID": "ABCDEFGHIJKLMNOP",
     "CRDSEL1": "X"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-ID": "ADMIN001",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "KEEP",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:357-405",
    "app/cbl/COCRDLIC.cbl:1017-1025",
    "app/cbl/COCRDLIC.cbl:1052-1062",
    "app/cbl/COCRDLIC.cbl:119-120",
    "app/cpy/CVCRD01Y.cpy:21-29",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "pf15-alias-exits",
   "purpose": "Map PF15 to PF3 and transfer to the menu with the validated filters retained.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-USER-TYPE": "A"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "PF15",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000002",
     "CARDSID": "4000000000000002"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "4000000000000002"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:58-59",
    "app/cbl/COCRDLIC.cbl:349-405",
    "app/cbl/COCRDLIC.cbl:1026-1028",
    "app/cbl/COCRDLIC.cbl:1063-1065"
   ]
  },
  {
   "id": "unsupported-pf1-is-treated-as-enter",
   "purpose": "As the source does, replace unsupported PF1 with ENTER and honor the selected detail action without an invalid-key message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-ROW-ACCTNO(1)": "00000000001",
     "WS-ROW-CARD-NUM(1)": "4000000000000001",
     "WS-ROW-CARD-STATUS(1)": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": []
   },
   "when": {
    "aid": "PF1",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL1": "S"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDSLC",
     "commarea_length": 160
    },
    "commarea": {
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:30-31",
    "app/cbl/COCRDLIC.cbl:370-380",
    "app/cbl/COCRDLIC.cbl:517-541",
    "app/cpy/CSMSG01Y.cpy:20-21"
   ]
  },
  {
   "id": "pf7-on-first-page-refreshes-and-warns",
   "purpose": "Refresh from the saved first key and replace the end-of-file message with the first-page warning; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-LAST-PAGE-DISPLAYED": "0"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "                                             ",
      "ERRMSG": "NO PREVIOUS PAGES TO DISPLAY                                                  "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:410-454",
    "app/cbl/COCRDLIC.cbl:669-671",
    "app/cbl/COCRDLIC.cbl:895-930",
    "app/cbl/COCRDLIC.cbl:1233-1245"
   ]
  },
  {
   "id": "pf8-full-page-uses-unfiltered-duplicate-lookahead",
   "purpose": "As the source does, navigation takes precedence over S, preserves that marker on the new row, and accepts an unfiltered DUPREC lookahead as evidence of another page.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000009",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000010",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000011",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000012",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000013",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000014",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000015",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 8,
      "response": 14,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000001",
     "CRDSEL1": "S"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "ACCTSID": "00000000001",
      "CRDSEL1": "S",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000008",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000009",
      "CRDSTS2": "Y",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000010",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000011",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000012",
      "CRDSTS5": "Y",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000013",
      "CRDSTS6": "Y",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000014",
      "CRDSTS7": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000015",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:486-497",
    "app/cbl/COCRDLIC.cbl:517-541",
    "app/cbl/COCRDLIC.cbl:678-742",
    "app/cbl/COCRDLIC.cbl:1191-1216",
    "app/cbl/COCRDLIC.cbl:1382-1394"
   ]
  },
  {
   "id": "unfiltered-lookahead-leads-to-empty-later-page",
   "purpose": "As the source does, advance to an empty page when the saved lookahead does not match the account; page 2 gets NO MORE RECORDS rather than the page-1 no-records message, and failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000015",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000015",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "ACCTSID": "00000000001",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:486-497",
    "app/cbl/COCRDLIC.cbl:1173-1181",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cbl/COCRDLIC.cbl:905-916",
    "app/cbl/COCRDLIC.cbl:1385-1390"
   ]
  },
  {
   "id": "pf8-lands-on-partial-final-page",
   "purpose": "Display the saved next key inclusively, increment the page, and mark the final page shown; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "ACCTNO1": "00000000002",
      "CRDNUM1": "4000000000000008",
      "CRDSTS1": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:486-497",
    "app/cbl/COCRDLIC.cbl:1133-1181",
    "app/cbl/COCRDLIC.cbl:1233-1245",
    "app/cbl/COCRDLIC.cbl:905-916"
   ]
  },
  {
   "id": "first-pf8-with-no-next-page-redisplays",
   "purpose": "As the source does, the first PF8 with no next page rereads the current page and marks it shown without a NO MORE PAGES warning; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-NEXT-PAGE-IND": "\u0000",
     "WS-CA-LAST-PAGE-DISPLAYED": "9"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:410-414",
    "app/cbl/COCRDLIC.cbl:486-497",
    "app/cbl/COCRDLIC.cbl:572-582",
    "app/cbl/COCRDLIC.cbl:905-916",
    "app/cbl/COCRDLIC.cbl:1233-1245"
   ]
  },
  {
   "id": "repeated-pf8-after-final-page-warning",
   "purpose": "Replace the reread's end-of-file message with NO MORE PAGES once the final-page-shown flag is zero; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-NEXT-PAGE-IND": "\u0000",
     "WS-CA-LAST-PAGE-DISPLAYED": "0"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF8",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "                                             ",
      "ERRMSG": "NO MORE PAGES TO DISPLAY                                                      "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:572-582",
    "app/cbl/COCRDLIC.cbl:669-671",
    "app/cbl/COCRDLIC.cbl:905-930",
    "app/cbl/COCRDLIC.cbl:1233-1245"
   ]
  },
  {
   "id": "backward-page-discards-first-read-and-filters",
   "purpose": "Discard the first READPREV, skip a nonmatching account, accept DUPREC, and fill rows 7 through 1 before displaying them in ascending order.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-FIRST-CARD-NUM": "4000000000000009",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-PAGE-DISPLAYED": "0"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000004",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000005",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000006",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000009",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 14,
      "detail": {
       "RESP2": 0,
       "key": "4000000000000009"
      }
     },
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 3,
      "response": 14,
      "detail": {
       "RESP2": 0,
       "key": "4000000000000007"
      }
     }
    ]
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "ACCTSID": "00000000001",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "Y",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000004",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000005",
      "CRDSTS5": "Y",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000006",
      "CRDSTS6": "Y",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000009",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:501-513",
    "app/cbl/COCRDLIC.cbl:1264-1359",
    "app/cbl/COCRDLIC.cbl:1382-1394",
    "app/cbl/COCRDLIC.cbl:895-930"
   ]
  },
  {
   "id": "pf19-backward-to-first-page-still-warns",
   "purpose": "As the source does, PF19 aliases PF7 and reports NO PREVIOUS PAGES after successfully navigating from page 2 to page 1.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000004",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000005",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000006",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF19",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "Y",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000004",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000005",
      "CRDSTS5": "Y",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000006",
      "CRDSTS6": "Y",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "Y",
      "INFOMSG": "                                             ",
      "ERRMSG": "NO PREVIOUS PAGES TO DISPLAY                                                  "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:66-67",
    "app/cbl/COCRDLIC.cbl:501-513",
    "app/cbl/COCRDLIC.cbl:901-904",
    "app/cbl/COCRDLIC.cbl:1264-1359"
   ]
  },
  {
   "id": "pf20-page-number-wraps-and-becomes-one",
   "purpose": "As the source does, PF20 aliases PF8, the one-digit page number wraps from 9 to 0, and the first accepted record increments it to 1; failed-read last key is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "9",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "aid": "PF20",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000002",
      "CRDNUM1": "4000000000000008",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "NO MORE RECORDS TO SHOW                                                       "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "0",
     "WS-CA-NEXT-PAGE-IND": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:68-69",
    "app/cbl/COCRDLIC.cbl:237-244",
    "app/cbl/COCRDLIC.cbl:486-497",
    "app/cbl/COCRDLIC.cbl:1173-1181",
    "app/cbl/COCRDLIC.cbl:910-916"
   ]
  },
  {
   "id": "forward-read-error-after-one-row",
   "purpose": "Keep the row already read, format the READ response and reason as nine digits plus a space, and leave the next-page flag Y on an unexpected READNEXT response.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-LAST-CARD-NUM": "4999999999999999",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000009"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 2,
      "response": 12,
      "detail": {
       "RESP2": 34
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4999999999999999",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000009",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:47-50",
    "app/cbl/COCRDLIC.cbl:153-171",
    "app/cbl/COCRDLIC.cbl:1140-1181",
    "app/cbl/COCRDLIC.cbl:1246-1259",
    "app/cbl/COCRDLIC.cbl:917-929"
   ]
  },
  {
   "id": "lookahead-error-overwrites-action-error",
   "purpose": "As the source does, a lookahead file error overwrites an invalid-action message, retains all seven rows and the seventh key, and leaves next-page Y.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000002",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000003",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000004",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000005",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000006",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 8,
      "response": 12,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "CRDSEL7": "X"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTNO1": "00000000001",
      "CRDNUM1": "4000000000000001",
      "CRDSTS1": "Y",
      "ACCTNO2": "00000000001",
      "CRDNUM2": "4000000000000002",
      "CRDSTS2": "Y",
      "ACCTNO3": "00000000001",
      "CRDNUM3": "4000000000000003",
      "CRDSTS3": "Y",
      "ACCTNO4": "00000000001",
      "CRDNUM4": "4000000000000004",
      "CRDSTS4": "Y",
      "ACCTNO5": "00000000001",
      "CRDNUM5": "4000000000000005",
      "CRDSTS5": "Y",
      "ACCTNO6": "00000000001",
      "CRDNUM6": "4000000000000006",
      "CRDSTS6": "Y",
      "CRDSEL7": "X",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "Y",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000012 ,RESP2 000000000    "
     },
     "attributes": {
      "CRDSEL7": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     },
     "cursor": "CRDSEL7"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-LAST-CARD-NUM": "4000000000000007",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:419-438",
    "app/cbl/COCRDLIC.cbl:1108-1113",
    "app/cbl/COCRDLIC.cbl:1191-1231",
    "app/cbl/COCRDLIC.cbl:822-830",
    "app/cbl/COCRDLIC.cbl:153-171"
   ]
  },
  {
   "id": "failed-forward-start-is-not-reported-directly",
   "purpose": "As the source does, ignore STARTBR failure and report the subsequent READNEXT failure as READ rather than STARTBR.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [],
    "responses": [
     {
      "command": "STARTBR",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 23,
      "detail": {
       "RESP2": 99
      }
     },
     {
      "command": "READNEXT",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 16,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000016 ,RESP2 000000000    "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1123-1156",
    "app/cbl/COCRDLIC.cbl:1246-1259",
    "app/cbl/COCRDLIC.cbl:153-171"
   ]
  },
  {
   "id": "initial-backward-endfile-is-file-error",
   "purpose": "As the source does, treat ENDFILE on the discarded initial READPREV as a READ error, preserve the first key, copy it to the last key, and still issue ENDBR.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [],
    "responses": [
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 20,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000020 ,RESP2 000000000    "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:501-513",
    "app/cbl/COCRDLIC.cbl:1264-1318",
    "app/cbl/COCRDLIC.cbl:1374-1379",
    "app/cbl/COCRDLIC.cbl:153-171"
   ]
  },
  {
   "id": "backward-loop-endfile-leaves-bottom-aligned-row",
   "purpose": "As the source does, retain a partial reverse page in its bottom row, keep the old first key, and report ENDFILE as a file error.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000007",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "N"
      },
      "absent": false
     },
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 3,
      "response": 20,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "ACCTNO7": "00000000001",
      "CRDNUM7": "4000000000000007",
      "CRDSTS7": "N",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000020 ,RESP2 000000000    "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1266-1307",
    "app/cbl/COCRDLIC.cbl:1320-1377",
    "app/cbl/COCRDLIC.cbl:735-742",
    "app/cbl/COCRDLIC.cbl:153-171"
   ]
  },
  {
   "id": "backward-start-response-ignored-loop-error-reported",
   "purpose": "As the source does, ignore the supplied STARTBR error, discard a successful initial READPREV, then report an unexpected loop READPREV response.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "WS-CA-SCREEN-NUM": "3",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000008",
      "fields": {
       "CARD-ACCT-ID": "00000000002",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "STARTBR",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 23,
      "detail": {
       "RESP2": 99
      }
     },
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "RESP2": 0,
       "key": "4000000000000008"
      }
     },
     {
      "command": "READPREV",
      "resource": "CARDDAT",
      "occurrence": 2,
      "response": 12,
      "detail": {
       "RESP2": 0
      }
     }
    ]
   },
   "when": {
    "aid": "PF7",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "2  ",
      "INFOMSG": "TYPE S FOR DETAIL, U TO UPDATE ANY RECORD    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000012 ,RESP2 000000000    "
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000008",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000002",
     "WS-CA-LAST-CARD-NUM": "4000000000000008",
     "WS-CA-LAST-CARD-ACCT-ID": "00000000002",
     "WS-CA-SCREEN-NUM": "2",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:1273-1307",
    "app/cbl/COCRDLIC.cbl:1320-1334",
    "app/cbl/COCRDLIC.cbl:1361-1377",
    "app/cbl/COCRDLIC.cbl:153-171"
   ]
  },
  {
   "id": "send-map-error-still-returns-context",
   "purpose": "As the source does, ignore SEND MAP RESP=16 and return the built context; actual terminal contents and failed-read last key are platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "CARDDAT",
      "key": "4000000000000001",
      "fields": {
       "CARD-ACCT-ID": "00000000001",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "SEND",
      "resource": "CCRDLIA",
      "occurrence": 1,
      "response": 16
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-FIRST-CARD-NUM": "4000000000000001",
     "WS-CA-FIRST-CARD-ACCT-ID": "00000000001",
     "WS-CA-SCREEN-NUM": "1",
     "WS-CA-LAST-PAGE-DISPLAYED": "9",
     "WS-CA-NEXT-PAGE-IND": "\u0000",
     "WS-ROW-ACCTNO(1)": "00000000001",
     "WS-ROW-CARD-NUM(1)": "4000000000000001",
     "WS-ROW-CARD-STATUS(1)": "Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:572-619",
    "app/cbl/COCRDLIC.cbl:938-949",
    "app/cbl/COCRDLIC.cbl:1156-1181",
    "app/cbl/COCRDLIC.cbl:1233-1245"
   ]
  },
  {
   "id": "receive-map-error-does-not-bypass-validation",
   "purpose": "As the source does, ignore RECEIVE RESP=36 and validate the explicitly supplied post-command buffer; no unspecified failed-RECEIVE buffer contents are assumed.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC"
    },
    "clock": "2022-06-10 10:00:00",
    "data": [],
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CCRDLIA",
      "occurrence": 1,
      "response": 36,
      "detail": {
       "map_fields_after_command": {
        "ACCTSID": "ABCDEFGHIJK",
        "CARDSID": "                ",
        "CRDSEL1": " ",
        "CRDSEL2": " ",
        "CRDSEL3": " ",
        "CRDSEL4": " ",
        "CRDSEL5": " ",
        "CRDSEL6": " ",
        "CRDSEL7": " "
       }
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDLIA",
    "fields": {
     "ACCTSID": "ABCDEFGHIJK"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDLIA",
     "fields": {
      "PAGENO": "1  ",
      "ACCTSID": "ABCDEFGHIJK",
      "INFOMSG": "                                             ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                          "
     },
     "attributes": {
      "ACCTSID": {
       "color": "DFHRED",
       "cursor_marker": -1
      }
     },
     "cursor": "ACCTSID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCLI",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "WS-CA-LAST-PAGE-DISPLAYED": "9"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDLIC.cbl:951-978",
    "app/cbl/COCRDLIC.cbl:985-1029",
    "app/cbl/COCRDLIC.cbl:419-438",
    "app/cbl/COCRDLIC.cbl:872-875"
   ]
  }
 ]
}
```