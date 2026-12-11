All conditions are expressible with `responses`; no `platform` entry is needed. No files were modified.

```json
{
 "program": "COCRDUPC",
 "scenarios": [
  {
   "id": "first-entry",
   "purpose": "First entry requests search keys without receiving or reading data.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "                                                                                "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:374-400",
    "app/cbl/COCRDUPC.cbl:502-511",
    "app/cbl/COCRDUPC.cbl:546-558",
    "app/cbl/COCRDUPC.cbl:1052-1074",
    "app/cbl/COCRDUPC.cbl:1172-1235",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22"
   ]
  },
  {
   "id": "entry-from-menu",
   "purpose": "Menu entry resets the extended screen state, as the source does, while preserving already copied common account and card fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CM00",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-NEW-CRDNAME": "BOB JONES                                         "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COMEN01C",
      "CDEMO-FROM-TRANID": "CM00",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "1111222233334444",
      "CCUP-CHANGE-ACTION": "N",
      "CCUP-NEW-CRDNAME": "BOB JONES                                         "
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "INFOMSG": "Please enter Account and Card Number    "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CM00",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "\u0000",
     "CCUP-NEW-CRDNAME": "                                                  ",
     "CARD-UPDATE-NUM": "                ",
     "CARD-UPDATE-ACCT-ID": "00000000000",
     "CARD-UPDATE-CVV-CD": "000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:388-400",
    "app/cbl/COCRDUPC.cbl:502-511",
    "app/cbl/COCRDUPC.cbl:1082-1086",
    "app/cbl/COCRDUPC.cbl:1140-1144"
   ]
  },
  {
   "id": "entry-from-card-list",
   "purpose": "List entry fetches the supplied card directly and uppercases its name.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444"
    },
    "data": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "key": "1111222233334444",
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "Alice Smith                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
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
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "1111222233334444"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Details of selected card shown above    "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CRDNAME": "ALICE SMITH                                       ",
     "CCUP-OLD-EXPYEAR": "2030",
     "CCUP-OLD-EXPMON": "12",
     "CCUP-OLD-EXPDAY": "31",
     "CCUP-OLD-CRDSTCD": "Y"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:482-497",
    "app/cbl/COCRDUPC.cbl:1107-1112",
    "app/cbl/COCRDUPC.cbl:1238-1241",
    "app/cbl/COCRDUPC.cbl:1343-1401",
    "app/cpy/CVACT02Y.cpy:4-11"
   ]
  },
  {
   "id": "list-entry-card-not-found",
   "purpose": "A failed initial list lookup still selects editable-detail state and the found-details information message, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-FROM-PROGRAM": "COCRDLIC",
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-LAST-MAPSET": "COCRDLI",
      "CDEMO-ACCT-ID": "00000000001",
      "CDEMO-CARD-NUM": "1111222233334444"
     }
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Details of selected card shown above    ",
      "ERRMSG": "Did not find cards for this search condition                                    "
     },
     "cursor": "CRDNAME",
     "red": [
      "ACCTSID",
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "   ",
     "CCUP-OLD-CARDDATA": "                                                           "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:482-497",
    "app/cbl/COCRDUPC.cbl:1145-1146",
    "app/cbl/COCRDUPC.cbl:1211-1217",
    "app/cbl/COCRDUPC.cbl:1345-1369",
    "app/cbl/COCRDUPC.cbl:1395-1401"
   ]
  },
  {
   "id": "both-search-keys-missing",
   "purpose": "Both missing keys replace the earlier account-specific message with No input received.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "           ",
     "CARDSID": "                "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "*          ",
      "CARDSID": "*               ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "No input received                                                               "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID",
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": " ",
     "CCUP-NEW-ACCTID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CCUP-NEW-CARDID": "0000000000000000",
     "CCUP-NEW-CVV-CD": "   "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:586-605",
    "app/cbl/COCRDUPC.cbl:645-661",
    "app/cbl/COCRDUPC.cbl:724-735",
    "app/cbl/COCRDUPC.cbl:767-779",
    "app/cbl/COCRDUPC.cbl:1247-1260"
   ]
  },
  {
   "id": "zero-account-is-missing",
   "purpose": "An all-zero account is treated as missing rather than receiving the unused nonzero-account message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000000",
     "CARDSID": "1111222233334444"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "*          ",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Account number not provided                                                     "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:724-735",
    "app/cbl/COCRDUPC.cbl:795-798",
    "app/cbl/COCRDUPC.cbl:958-966",
    "app/cbl/COCRDUPC.cbl:1247-1250"
   ]
  },
  {
   "id": "account-not-numeric",
   "purpose": "The account validation uses its inline uppercase message and preserves the invalid screen text.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "12A00000001",
     "CARDSID": "1111222233334444"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "12A00000001",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:740-754",
    "app/cbl/COCRDUPC.cbl:1087-1097",
    "app/cbl/COCRDUPC.cbl:1215-1217",
    "app/cbl/COCRDUPC.cbl:1243-1245"
   ]
  },
  {
   "id": "card-asterisk-is-missing",
   "purpose": "A displayed asterisk is normalized to missing input and prompts for a card.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "*               "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "*               ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Card number not provided                                                        "
     },
     "cursor": "CARDSID",
     "red": [
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-NEW-CARDID": "0000000000000000",
     "CCUP-CHANGE-ACTION": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:598-605",
    "app/cbl/COCRDUPC.cbl:767-779",
    "app/cbl/COCRDUPC.cbl:1218-1220",
    "app/cbl/COCRDUPC.cbl:1257-1260"
   ]
  },
  {
   "id": "card-not-numeric",
   "purpose": "The card validation displays its inline uppercase message and leaves the invalid key visible.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "111122223333444X"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "111122223333444X",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER                            "
     },
     "cursor": "CARDSID",
     "red": [
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:784-798",
    "app/cbl/COCRDUPC.cbl:1093-1097",
    "app/cbl/COCRDUPC.cbl:1253-1255"
   ]
  },
  {
   "id": "search-ignores-record-account",
   "purpose": "A card belonging to another account is accepted, as the source does; submitted details are ignored during search.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "Alice Smith                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000002",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB2                                              ",
     "CRDSTCD": "X",
     "EXPMON": "99",
     "EXPYEAR": "0001",
     "EXPDAY": "88"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000002",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Details of selected card shown above    "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000002",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CRDNAME": "ALICE SMITH                                       ",
     "CCUP-OLD-EXPYEAR": "2030",
     "CCUP-OLD-EXPMON": "12",
     "CCUP-OLD-EXPDAY": "31",
     "CCUP-OLD-CRDSTCD": "Y",
     "CCUP-NEW-CVV-CD": "   ",
     "CCUP-NEW-EXPDAY": "\u0000\u0000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:645-661",
    "app/cbl/COCRDUPC.cbl:954-965",
    "app/cbl/COCRDUPC.cbl:1345-1367",
    "app/cbl/COCRDUPC.cbl:1376-1394"
   ]
  },
  {
   "id": "search-card-not-found",
   "purpose": "An unsuccessful direct search leaves search mode active and marks both keys.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Did not find cards for this search condition                                    "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID",
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": " ",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "   ",
     "CCUP-OLD-CARDDATA": "                                                           "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:954-965",
    "app/cbl/COCRDUPC.cbl:1143-1144",
    "app/cbl/COCRDUPC.cbl:1345-1369",
    "app/cbl/COCRDUPC.cbl:1395-1401"
   ]
  },
  {
   "id": "search-other-read-error",
   "purpose": "A non-NORMAL, non-NOTFND read formats the response numbers into the file-error message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "responses": [
     {
      "command": "READ",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "RESP2": 34
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "File Error: READ     on CARDDAT   returned RESP 000000012 ,RESP2 000000034      "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:133-152",
    "app/cbl/COCRDUPC.cbl:1402-1411",
    "app/cbl/COCRDUPC.cbl:1161-1163"
   ]
  },
  {
   "id": "case-only-change-is-no-change",
   "purpose": "Case differences alone do not count as changes and the fetched uppercase values are redisplayed.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "Alice Smith                                       ",
     "CRDSTCD": "y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Details of selected card shown above    ",
      "ERRMSG": "No change detected with respect to values fetched.                              "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-NEW-CARDDATA": "Alice Smith                                       20301231y",
     "CCUP-NEW-CVV-CD": "   "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:667-692",
    "app/cbl/COCRDUPC.cbl:971-977",
    "app/cbl/COCRDUPC.cbl:1107-1112",
    "app/cbl/COCRDUPC.cbl:1212-1214"
   ]
  },
  {
   "id": "blank-name-and-other-invalid-details",
   "purpose": "All edits run, but the first message wins; missing fields receive asterisks and all four invalid fields are red.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "*                                                 ",
     "CRDSTCD": " ",
     "EXPMON": "00",
     "EXPYEAR": "0000",
     "EXPDAY": "99"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "*                                                 ",
      "CRDSTCD": "*",
      "EXPMON": "* ",
      "EXPYEAR": "*   ",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card name not provided                                                          "
     },
     "cursor": "CRDNAME",
     "red": [
      "CRDNAME",
      "CRDSTCD",
      "EXPMON",
      "EXPYEAR"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-EXPDAY": "99",
     "CCUP-NEW-CVV-CD": "   "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:607-635",
    "app/cbl/COCRDUPC.cbl:696-714",
    "app/cbl/COCRDUPC.cbl:811-819",
    "app/cbl/COCRDUPC.cbl:849-858",
    "app/cbl/COCRDUPC.cbl:883-891",
    "app/cbl/COCRDUPC.cbl:916-924",
    "app/cbl/COCRDUPC.cbl:1268-1306"
   ]
  },
  {
   "id": "name-has-punctuation",
   "purpose": "Only letters and spaces are accepted in a changed card name.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB-JONES                                         ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB-JONES                                         ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card name can only contain alphabets and spaces                                 "
     },
     "cursor": "CRDNAME",
     "red": [
      "CRDNAME"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-CARDDATA": "BOB-JONES                                         20301231Y"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:823-839",
    "app/cbl/COCRDUPC.cbl:1113-1123",
    "app/cbl/COCRDUPC.cbl:1263-1266"
   ]
  },
  {
   "id": "missing-status",
   "purpose": "A missing status is shown as an asterisk and receives the Y-or-N message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": " ",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "*",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card Active Status must be Y or N                                               "
     },
     "cursor": "CRDSTCD",
     "red": [
      "CRDSTCD"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-CRDSTCD": "\u0000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:614-619",
    "app/cbl/COCRDUPC.cbl:849-858",
    "app/cbl/COCRDUPC.cbl:1224-1226",
    "app/cbl/COCRDUPC.cbl:1279-1282"
   ]
  },
  {
   "id": "lowercase-status-with-other-change",
   "purpose": "Lowercase y is invalid when other data changes prevent the earlier case-insensitive no-change shortcut.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": "y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card Active Status must be Y or N                                               "
     },
     "cursor": "CRDSTCD",
     "red": [
      "CRDSTCD"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-CRDSTCD": "y"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:89-91",
    "app/cbl/COCRDUPC.cbl:680-693",
    "app/cbl/COCRDUPC.cbl:861-871",
    "app/cbl/COCRDUPC.cbl:1274-1277"
   ]
  },
  {
   "id": "missing-expiry-month",
   "purpose": "A blank expiry month becomes a red asterisk.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "  ",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "* ",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card expiry month must be between 1 and 12                                      "
     },
     "cursor": "EXPMON",
     "red": [
      "EXPMON"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-EXPMON": "\u0000\u0000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:623-628",
    "app/cbl/COCRDUPC.cbl:883-891",
    "app/cbl/COCRDUPC.cbl:1227-1229",
    "app/cbl/COCRDUPC.cbl:1292-1295"
   ]
  },
  {
   "id": "expiry-month-out-of-range",
   "purpose": "Month 13 fails the 01-through-12 range check and remains visible.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "13",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "13",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Card expiry month must be between 1 and 12                                      "
     },
     "cursor": "EXPMON",
     "red": [
      "EXPMON"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-EXPMON": "13"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:92-95",
    "app/cbl/COCRDUPC.cbl:896-906",
    "app/cbl/COCRDUPC.cbl:1287-1290"
   ]
  },
  {
   "id": "missing-expiry-year",
   "purpose": "Zero expiry year is treated as missing and becomes a red asterisk.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "0000",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "*   ",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Invalid card expiry year                                                        "
     },
     "cursor": "EXPYEAR",
     "red": [
      "EXPYEAR"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-EXPYEAR": "0000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:916-924",
    "app/cbl/COCRDUPC.cbl:1230-1232",
    "app/cbl/COCRDUPC.cbl:1303-1306"
   ]
  },
  {
   "id": "expiry-year-out-of-range",
   "purpose": "Year 2100 fails the fixed 1950-through-2099 range, independent of the clock.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2100",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2100",
      "EXPDAY": "31",
      "INFOMSG": "Update card details presented above.    ",
      "ERRMSG": "Invalid card expiry year                                                        "
     },
     "cursor": "EXPYEAR",
     "red": [
      "EXPYEAR"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-NEW-EXPYEAR": "2100"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:96-99",
    "app/cbl/COCRDUPC.cbl:930-942",
    "app/cbl/COCRDUPC.cbl:1298-1301"
   ]
  },
  {
   "id": "valid-edits-lower-date-boundary",
   "purpose": "A past year of 1950 and month 01 are valid; day is unvalidated and the old day is displayed.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "E",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "Bob Jones                                         ",
     "CRDSTCD": "N",
     "EXPMON": "01",
     "EXPYEAR": "1950",
     "EXPDAY": "99"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "Bob Jones                                         ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "1950",
      "EXPDAY": "31",
      "INFOMSG": "Changes validated.Press F5 to save      "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-NEW-CARDDATA": "Bob Jones                                         19500199N",
     "CCUP-NEW-CVV-CD": "   "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:92-99",
    "app/cbl/COCRDUPC.cbl:621-635",
    "app/cbl/COCRDUPC.cbl:696-714",
    "app/cbl/COCRDUPC.cbl:1006-1007",
    "app/cbl/COCRDUPC.cbl:1113-1123",
    "app/cbl/COCRDUPC.cbl:1149-1150",
    "app/cbl/COCRDUPC.cbl:1315-1317"
   ]
  },
  {
   "id": "pf5-before-confirmation-only-validates",
   "purpose": "PF5 outside state N is remapped to ENTER and does not save; upper date boundaries are valid.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2099",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2099",
      "EXPDAY": "31",
      "INFOMSG": "Changes validated.Press F5 to save      "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20991231Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:413-424",
    "app/cbl/COCRDUPC.cbl:696-714",
    "app/cbl/COCRDUPC.cbl:988-1007",
    "app/cpy/CSSTRPFY.cpy:38-39"
   ]
  },
  {
   "id": "unsupported-pf1-processes-as-enter",
   "purpose": "An unsupported key processes supplied fields as ENTER without an invalid-key message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF1",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "0000000000000000"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "*               ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Card number not provided                                                        "
     },
     "cursor": "CARDSID",
     "red": [
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": " ",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:413-424",
    "app/cbl/COCRDUPC.cbl:535-542",
    "app/cbl/COCRDUPC.cbl:768-779",
    "app/cpy/CSSTRPFY.cpy:30-31",
    "app/cpy/CSMSG01Y.cpy:20-21"
   ]
  },
  {
   "id": "pf12-before-fetch-processes-search",
   "purpose": "PF12 before fetching details is invalid and is processed as ENTER, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF12",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Did not find cards for this search condition                                    "
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID",
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": " ",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:418-424",
    "app/cbl/COCRDUPC.cbl:954-965",
    "app/cbl/COCRDUPC.cbl:1395-1401",
    "app/cpy/CSSTRPFY.cpy:52-53"
   ]
  },
  {
   "id": "cancel-keeps-validation-message",
   "purpose": "Non-list PF12 validates first, then refetches; the invalid-name message survives cancellation, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "456",
       "CARD-EMBOSSED-NAME": "Bob Jones                                         ",
       "CARD-EXPIRAION-DATE": "2031-01-30",
       "CARD-ACTIVE-STATUS": "N"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF12",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB2                                              ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "2031",
      "EXPDAY": "30",
      "INFOMSG": "Details of selected card shown above    ",
      "ERRMSG": "Card name can only contain alphabets and spaces                                 "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-CVV-CD": "456",
     "CCUP-OLD-CARDDATA": "BOB JONES                                         20310130N",
     "CCUP-NEW-CARDDATA": "BOB2                                              20301231Y"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:535-541",
    "app/cbl/COCRDUPC.cbl:698-708",
    "app/cbl/COCRDUPC.cbl:958-965",
    "app/cbl/COCRDUPC.cbl:1263-1266",
    "app/cbl/COCRDUPC.cbl:1343-1367"
   ]
  },
  {
   "id": "pf24-list-cancel-ignores-screen-input",
   "purpose": "PF24 aliases PF12; list cancellation refetches the common-area keys without receiving submitted edits.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-NEW-CRDNAME": "BOB JONES                                         "
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "Alice Smith                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF24",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "99999999999",
     "CARDSID": "9999999999999999",
     "CRDNAME": "BOB2                                              "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Details of selected card shown above    "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y",
     "CCUP-NEW-CRDNAME": "BOB JONES                                         "
    }
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:76-77",
    "app/cbl/COCRDUPC.cbl:418-420",
    "app/cbl/COCRDUPC.cbl:482-497",
    "app/cbl/COCRDUPC.cbl:1343-1367"
   ]
  },
  {
   "id": "confirmation-enter-skips-revalidation",
   "purpose": "ENTER in state N accepts newly received invalid values without revalidation and still waits for PF5, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB2                                              ",
     "CRDSTCD": "X",
     "EXPMON": "13",
     "EXPYEAR": "2100",
     "EXPDAY": "99"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB2                                              ",
      "CRDSTCD": "X",
      "EXPMON": "13",
      "EXPYEAR": "2100",
      "EXPDAY": "31",
      "INFOMSG": "Changes validated.Press F5 to save      "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-NEW-CARDDATA": "BOB2                                              21001399X",
     "CCUP-NEW-CVV-CD": "   "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:586-635",
    "app/cbl/COCRDUPC.cbl:685-692",
    "app/cbl/COCRDUPC.cbl:1006-1007",
    "app/cbl/COCRDUPC.cbl:1113-1123"
   ]
  },
  {
   "id": "pf5-saves-latest-received-values",
   "purpose": "Save writes newly received values, including invalid details and day, as the source does; numeric CVV bytes are platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000002",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20310131N"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "Alice Smith                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      }
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "NORMAL"
     },
     {
      "command": "REWRITE",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000002",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB2                                              ",
     "CRDSTCD": "X",
     "EXPMON": "13",
     "EXPYEAR": "2100",
     "EXPDAY": "99"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000002",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB2                                              ",
      "CRDSTCD": "X",
      "EXPMON": "13",
      "EXPYEAR": "2100",
      "EXPDAY": "31",
      "INFOMSG": "Changes committed to database           "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000002",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "C",
     "CCUP-NEW-CARDDATA": "BOB2                                              21001399X",
     "CCUP-NEW-CVV-CD": "   ",
     "CARD-UPDATE-NUM": "1111222233334444",
     "CARD-UPDATE-ACCT-ID": "00000000002",
     "CARD-UPDATE-EMBOSSED-NAME": "BOB2                                              ",
     "CARD-UPDATE-EXPIRAION-DATE": "2100-13-99",
     "CARD-UPDATE-ACTIVE-STATUS": "X"
    },
    "data_changes": [
     {
      "store": "CARDDAT",
      "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
      "operation": "REWRITE",
      "key": "1111222233334444",
      "length": 150,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000002",
       "CARD-EMBOSSED-NAME": "BOB2                                              ",
       "CARD-EXPIRAION-DATE": "2100-13-99",
       "CARD-ACTIVE-STATUS": "X",
       "FILLER": "                                                           "
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:586-635",
    "app/cbl/COCRDUPC.cbl:685-692",
    "app/cbl/COCRDUPC.cbl:988-1001",
    "app/cbl/COCRDUPC.cbl:1113-1123",
    "app/cbl/COCRDUPC.cbl:1425-1492",
    "app/cbl/COCRDUPC.cbl:1498-1509",
    "app/cpy/CVACT02Y.cpy:4-11"
   ]
  },
  {
   "id": "pf17-save-alias",
   "purpose": "PF17 aliases PF5 and saves valid lower-case name text without uppercasing it; numeric CVV bytes are platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "ALICE SMITH                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF17",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "Bob Jones                                         ",
     "CRDSTCD": "N",
     "EXPMON": "01",
     "EXPYEAR": "2031",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "Bob Jones                                         ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "2031",
      "EXPDAY": "31",
      "INFOMSG": "Changes committed to database           "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "C",
     "CCUP-NEW-CVV-CD": "   ",
     "CCUP-NEW-CARDDATA": "Bob Jones                                         20310131N",
     "CARD-UPDATE-NUM": "1111222233334444",
     "CARD-UPDATE-ACCT-ID": "00000000001",
     "CARD-UPDATE-EMBOSSED-NAME": "Bob Jones                                         ",
     "CARD-UPDATE-EXPIRAION-DATE": "2031-01-31",
     "CARD-UPDATE-ACTIVE-STATUS": "N"
    },
    "data_changes": [
     {
      "store": "CARDDAT",
      "operation": "REWRITE",
      "key": "1111222233334444",
      "length": 150,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-EMBOSSED-NAME": "Bob Jones                                         ",
       "CARD-EXPIRAION-DATE": "2031-01-31",
       "CARD-ACTIVE-STATUS": "N",
       "FILLER": "                                                           "
      }
     }
    ]
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:62-63",
    "app/cbl/COCRDUPC.cbl:414-420",
    "app/cbl/COCRDUPC.cbl:988-1001",
    "app/cbl/COCRDUPC.cbl:1461-1492"
   ]
  },
  {
   "id": "save-no-change-still-rewrites",
   "purpose": "PF5 in state N still rewrites unchanged data and shows both success and No change detected, as the source does; numeric CVV bytes are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "ALICE SMITH                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Changes committed to database           ",
      "ERRMSG": "No change detected with respect to values fetched.                              "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "C",
     "CCUP-NEW-CVV-CD": "   "
    },
    "data_changes": [
     {
      "store": "CARDDAT",
      "operation": "REWRITE",
      "key": "1111222233334444",
      "length": 150,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-EMBOSSED-NAME": "ALICE SMITH                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y",
       "FILLER": "                                                           "
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:680-692",
    "app/cbl/COCRDUPC.cbl:988-1001",
    "app/cbl/COCRDUPC.cbl:1212-1214",
    "app/cbl/COCRDUPC.cbl:1461-1492"
   ]
  },
  {
   "id": "save-cannot-lock",
   "purpose": "Any non-NORMAL READ UPDATE response is reported as a lock failure and prevents rewriting.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "NOTFND"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": "N",
     "EXPMON": "01",
     "EXPYEAR": "2031",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "2031",
      "EXPDAY": "31",
      "INFOMSG": "Changes unsuccessful. Please try again  ",
      "ERRMSG": "Could not lock record for update                                                "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "L",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20310131N"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:988-1001",
    "app/cbl/COCRDUPC.cbl:1153-1154",
    "app/cbl/COCRDUPC.cbl:1200-1207",
    "app/cbl/COCRDUPC.cbl:1427-1449"
   ]
  },
  {
   "id": "no-change-message-masks-lock-failure",
   "purpose": "An existing No change detected message suppresses the lock-error message and produces false success, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "responses": [
     {
      "command": "READ",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "LOCKED"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "ALICE SMITH                                       ",
      "CRDSTCD": "Y",
      "EXPMON": "12",
      "EXPYEAR": "2030",
      "EXPDAY": "31",
      "INFOMSG": "Changes committed to database           ",
      "ERRMSG": "No change detected with respect to values fetched.                              "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "C"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:680-692",
    "app/cbl/COCRDUPC.cbl:992-1001",
    "app/cbl/COCRDUPC.cbl:1441-1449",
    "app/cbl/COCRDUPC.cbl:1151-1152"
   ]
  },
  {
   "id": "rewrite-fails",
   "purpose": "A failed REWRITE reports failure and retains the attempted update; attempted numeric CVV bytes are platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000001",
       "CARD-CVV-CD": "123",
       "CARD-EMBOSSED-NAME": "ALICE SMITH                                       ",
       "CARD-EXPIRAION-DATE": "2030-12-31",
       "CARD-ACTIVE-STATUS": "Y"
      }
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "NORMAL"
     },
     {
      "command": "REWRITE",
      "resource": "CARDDAT",
      "occurrence": 1,
      "response": "IOERR",
      "detail": {
       "record_changed": false
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": "N",
     "EXPMON": "01",
     "EXPYEAR": "2031",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB JONES                                         ",
      "CRDSTCD": "N",
      "EXPMON": "01",
      "EXPYEAR": "2031",
      "EXPDAY": "31",
      "INFOMSG": "Changes unsuccessful. Please try again  ",
      "ERRMSG": "Update of record failed                                                         "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "F",
     "CARD-UPDATE-NUM": "1111222233334444",
     "CARD-UPDATE-ACCT-ID": "00000000001",
     "CARD-UPDATE-EMBOSSED-NAME": "BOB JONES                                         ",
     "CARD-UPDATE-EXPIRAION-DATE": "2031-01-31",
     "CARD-UPDATE-ACTIVE-STATUS": "N"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:995-996",
    "app/cbl/COCRDUPC.cbl:1155-1156",
    "app/cbl/COCRDUPC.cbl:1461-1492"
   ]
  },
  {
   "id": "concurrent-record-change",
   "purpose": "A changed CVV, name, date, or status prevents rewriting and refreshes all saved old detail fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "N",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "data": [
     {
      "store": "CARDDAT",
      "key": "1111222233334444",
      "absent": false,
      "fields": {
       "CARD-NUM": "1111222233334444",
       "CARD-ACCT-ID": "00000000009",
       "CARD-CVV-CD": "456",
       "CARD-EMBOSSED-NAME": "Carol Green                                       ",
       "CARD-EXPIRAION-DATE": "2032-02-29",
       "CARD-ACTIVE-STATUS": "N"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB JONES                                         ",
     "CRDSTCD": "N",
     "EXPMON": "01",
     "EXPYEAR": "2031",
     "EXPDAY": "31"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "CAROL GREEN                                       ",
      "CRDSTCD": "N",
      "EXPMON": "02",
      "EXPYEAR": "2032",
      "EXPDAY": "29",
      "INFOMSG": "Details of selected card shown above    ",
      "ERRMSG": "Record changed by some one else. Please review                                  "
     },
     "cursor": "CRDNAME",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "456",
     "CCUP-OLD-CARDDATA": "CAROL GREEN                                       20320229N",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20310131N"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:997-998",
    "app/cbl/COCRDUPC.cbl:1453-1457",
    "app/cbl/COCRDUPC.cbl:1498-1519",
    "app/cbl/COCRDUPC.cbl:1107-1112"
   ]
  },
  {
   "id": "completed-standalone-screen-resets",
   "purpose": "The next request after standalone success clears search and update state without receiving the submitted fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CM00",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COMEN01",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "C",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20310131N"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "99999999999",
     "CARDSID": "9999999999999999"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "INFOMSG": "Please enter Account and Card Number    "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": "\u0000",
     "CCUP-OLD-DETAILS": "                                                                                         ",
     "CCUP-NEW-DETAILS": "                                                                                         ",
     "CARD-UPDATE-NUM": "                ",
     "CARD-UPDATE-ACCT-ID": "00000000000",
     "CARD-UPDATE-CVV-CD": "000",
     "CARD-UPDATE-EMBOSSED-NAME": "                                                  ",
     "CARD-UPDATE-EXPIRAION-DATE": "          ",
     "CARD-UPDATE-ACTIVE-STATUS": " "
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:517-528",
    "app/cbl/COCRDUPC.cbl:1084-1086",
    "app/cbl/COCRDUPC.cbl:1141-1142"
   ]
  },
  {
   "id": "failed-standalone-screen-resets",
   "purpose": "The next request after standalone failure starts a new search instead of retrying the save, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COMEN01",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "L",
     "CCUP-NEW-CARDDATA": "BOB JONES                                         20310131N"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "INFOMSG": "Please enter Account and Card Number    "
     },
     "cursor": "ACCTSID",
     "red": []
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": "\u0000",
     "CCUP-OLD-DETAILS": "                                                                                         ",
     "CCUP-NEW-DETAILS": "                                                                                         "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:288-290",
    "app/cbl/COCRDUPC.cbl:413-424",
    "app/cbl/COCRDUPC.cbl:517-528"
   ]
  },
  {
   "id": "pf3-defaults-to-main-menu",
   "purpose": "PF3 selects COMEN01C and CM00 when caller fields are blank, preserves keys outside list context, and passes only the common area.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "        ",
     "CDEMO-FROM-TRANID": "    ",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CDEMO-LAST-MAPSET": "COMEN01",
     "CCUP-CHANGE-ACTION": "N"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF3",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "commarea_length": 160,
     "syncpoint_before": true
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CCUP",
     "CDEMO-FROM-PROGRAM": "COCRDUPC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CDEMO-LAST-MAPSET": "COCRDUP",
     "CDEMO-LAST-MAP": "CCRDUPA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:435-476",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/CSSTRPFY.cpy:34-35"
   ]
  },
  {
   "id": "pf15-exits-to-card-list",
   "purpose": "PF15 aliases PF3, returns to the supplied caller, and zeroes keys when the prior mapset is COCRDLI.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "S"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF15",
    "map": "CCRDUPA",
    "fields": {
     "CRDNAME": "BOB2                                              "
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDLIC",
     "commarea_length": 160,
     "syncpoint_before": true
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CCLI",
     "CDEMO-TO-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCUP",
     "CDEMO-FROM-PROGRAM": "COCRDUPC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CDEMO-LAST-MAPSET": "COCRDUP",
     "CDEMO-LAST-MAP": "CCRDUPA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cpy/CSSTRPFY.cpy:58-59",
    "app/cbl/COCRDUPC.cbl:435-476"
   ]
  },
  {
   "id": "completed-list-update-auto-exits",
   "purpose": "The next key after a completed list-origin update exits before receiving any fields.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "C"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDLIC",
     "commarea_length": 160,
     "syncpoint_before": true
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CCLI",
     "CDEMO-TO-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCUP",
     "CDEMO-FROM-PROGRAM": "COCRDUPC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CDEMO-LAST-MAPSET": "COCRDUP",
     "CDEMO-LAST-MAP": "CCRDUPA"
    }
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:435-476"
   ]
  },
  {
   "id": "failed-list-update-auto-exits",
   "purpose": "A failed list-origin update also exits on the next key, even PF12, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCLI",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-LAST-MAPSET": "COCRDLI",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "F"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF12",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COCRDLIC",
     "commarea_length": 160,
     "syncpoint_before": true
    },
    "commarea": {
     "CDEMO-TO-TRANID": "CCLI",
     "CDEMO-TO-PROGRAM": "COCRDLIC",
     "CDEMO-FROM-TRANID": "CCUP",
     "CDEMO-FROM-PROGRAM": "COCRDUPC",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CDEMO-LAST-MAPSET": "COCRDUP",
     "CDEMO-LAST-MAP": "CCRDUPA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:288-290",
    "app/cbl/COCRDUPC.cbl:435-497"
   ]
  },
  {
   "id": "unexpected-action-abends",
   "purpose": "An unknown action survives the no-change shortcut and reaches the explicit unexpected-data abend.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "Z",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CARDDATA": "ALICE SMITH                                       20301231Y"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "ALICE SMITH                                       ",
     "CRDSTCD": "Y",
     "EXPMON": "12",
     "EXPYEAR": "2030",
     "EXPDAY": "31"
    }
   },
   "then": {
    "messages": [
     {
      "kind": "CICS SEND",
      "length": 134,
      "erase": true,
      "fields": {
       "ABEND-CODE": "0001",
       "ABEND-CULPRIT": "COCRDUPC",
       "ABEND-REASON": "                                                  ",
       "ABEND-MSG": "UNEXPECTED DATA SCENARIO                                                 "
      }
     }
    ],
    "exit": {
     "abend": "9999"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:680-692",
    "app/cbl/COCRDUPC.cbl:1019-1026",
    "app/cbl/COCRDUPC.cbl:1531-1552",
    "app/cpy/CSMSG02Y.cpy:21-29"
   ]
  },
  {
   "id": "platform-abend-sends-blank-description",
   "purpose": "A platform abend invokes the handler; its initialized-space message does not become UNEXPECTED ABEND OCCURRED, as the source does; platform diagnostic details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CCRDUPA",
      "occurrence": 1,
      "response": "ABEND",
      "detail": {
       "raises_abend": true
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "messages": [
     {
      "kind": "CICS SEND",
      "length": 134,
      "erase": true,
      "fields": {
       "ABEND-CODE": "    ",
       "ABEND-CULPRIT": "COCRDUPC",
       "ABEND-REASON": "                                                  ",
       "ABEND-MSG": "                                                                        "
      }
     }
    ],
    "exit": {
     "abend": "9999"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:370-372",
    "app/cbl/COCRDUPC.cbl:578-584",
    "app/cbl/COCRDUPC.cbl:1531-1552",
    "app/cpy/CSMSG02Y.cpy:21-29"
   ]
  },
  {
   "id": "send-response-is-ignored",
   "purpose": "A non-NORMAL SEND response does not prevent RETURN; terminal contents are omitted because delivery depends on the platform.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {
      "command": "SEND",
      "resource": "CCRDUPA",
      "occurrence": 1,
      "response": "INVREQ",
      "detail": {
       "screen_delivered": false
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": "\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:502-511",
    "app/cbl/COCRDUPC.cbl:546-558",
    "app/cbl/COCRDUPC.cbl:1324-1336"
   ]
  },
  {
   "id": "receive-error-response-is-ignored",
   "purpose": "RECEIVE response codes are ignored; with the post-command buffer fixed, validation uses its bytes regardless of the error.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CCRDUPA",
      "occurrence": 1,
      "response": "MAPFAIL",
      "detail": {
       "post_command_fields": {
        "ACCTSID": "00000000001",
        "CARDSID": "0000000000000000",
        "CRDNAME": "                                                  ",
        "CRDSTCD": " ",
        "EXPMON": "  ",
        "EXPYEAR": "    ",
        "EXPDAY": "  "
       }
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "fields": {
      "ACCTSID": "00000000001",
      "CARDSID": "*               ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "Card number not provided                                                        "
     },
     "cursor": "CARDSID",
     "red": [
      "CARDSID"
     ]
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP"
    },
    "commarea": {
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": " "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:578-605",
    "app/cbl/COCRDUPC.cbl:641-661",
    "app/cbl/COCRDUPC.cbl:768-779"
   ]
  },
  {
   "id": "simultaneous-invalid-search-keys-account-message-wins",
   "purpose": "Both search keys fail validation, but only the account error is sent; both invalid values remain visible and red, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": " "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "12A00000001",
     "CARDSID": "111122223333444X",
     "CRDNAME": "                                                  ",
     "CRDSTCD": " ",
     "EXPMON": "  ",
     "EXPYEAR": "    ",
     "EXPDAY": "  "
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "mapset": "COCRDUP",
     "fields": {
      "TRNNAME": "CCUP",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDUPC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "12A00000001",
      "CARDSID": "111122223333444X",
      "CRDNAME": "                                                  ",
      "CRDSTCD": " ",
      "EXPMON": "  ",
      "EXPYEAR": "    ",
      "EXPDAY": "  ",
      "INFOMSG": "Please enter Account and Card Number    ",
      "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            ",
      "FKEYS": "ENTER=Process F3=Exit",
      "FKEYSC": "F5=Save F12=Cancel"
     },
     "cursor": "ACCTSID",
     "red": [
      "ACCTSID",
      "CARDSID",
      "ERRMSG"
     ],
     "protected": [
      "CRDNAME",
      "CRDSTCD",
      "EXPMON",
      "EXPYEAR",
      "EXPDAY"
     ],
     "unprotected": [
      "ACCTSID",
      "CARDSID"
     ],
     "hidden": [
      "EXPDAY",
      "FKEYSC"
     ],
     "erase": true,
     "free_keyboard": true
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CCUP-CHANGE-ACTION": " ",
     "CCUP-NEW-ACCTID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CCUP-NEW-CARDID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CCUP-NEW-CVV-CD": "   ",
     "CCUP-NEW-CARDDATA": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:535-558",
    "app/cbl/COCRDUPC.cbl:564-574",
    "app/cbl/COCRDUPC.cbl:586-605",
    "app/cbl/COCRDUPC.cbl:641-661",
    "app/cbl/COCRDUPC.cbl:721-798",
    "app/cbl/COCRDUPC.cbl:954-966",
    "app/cbl/COCRDUPC.cbl:1035-1047",
    "app/cbl/COCRDUPC.cbl:1052-1074",
    "app/cbl/COCRDUPC.cbl:1082-1106",
    "app/cbl/COCRDUPC.cbl:1138-1180",
    "app/cbl/COCRDUPC.cbl:1215-1260",
    "app/cbl/COCRDUPC.cbl:1324-1336",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy-bms/COCRDUP.CPY:121-224",
    "app/bms/COCRDUP.bms:142-167"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COCRDUPC/ (prompt, answer, log)"
  },
  {
   "id": "unchanged-invalid-fetched-details-bypass-all-detail-edits",
   "purpose": "Unchanged saved details containing an invalid name, status, month and year bypass all detail validations and are redisplayed without highlighting those fields, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-ACCTID": "00000000001",
     "CCUP-OLD-CARDID": "1111222233334444",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-OLD-CRDNAME": "BOB2                                              ",
     "CCUP-OLD-EXPYEAR": "2100",
     "CCUP-OLD-EXPMON": "13",
     "CCUP-OLD-EXPDAY": "99",
     "CCUP-OLD-CRDSTCD": "X"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CCRDUPA",
    "fields": {
     "ACCTSID": "00000000001",
     "CARDSID": "1111222233334444",
     "CRDNAME": "BOB2                                              ",
     "CRDSTCD": "X",
     "EXPMON": "13",
     "EXPYEAR": "2100",
     "EXPDAY": "99"
    }
   },
   "then": {
    "screen": {
     "map": "CCRDUPA",
     "mapset": "COCRDUP",
     "fields": {
      "TRNNAME": "CCUP",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COCRDUPC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000001",
      "CARDSID": "1111222233334444",
      "CRDNAME": "BOB2                                              ",
      "CRDSTCD": "X",
      "EXPMON": "13",
      "EXPYEAR": "2100",
      "EXPDAY": "99",
      "INFOMSG": "Details of selected card shown above    ",
      "ERRMSG": "No change detected with respect to values fetched.                              ",
      "FKEYS": "ENTER=Process F3=Exit",
      "FKEYSC": "F5=Save F12=Cancel"
     },
     "cursor": "CRDNAME",
     "red": [
      "ERRMSG"
     ],
     "protected": [
      "ACCTSID",
      "CARDSID",
      "EXPDAY"
     ],
     "unprotected": [
      "CRDNAME",
      "CRDSTCD",
      "EXPMON",
      "EXPYEAR"
     ],
     "hidden": [
      "EXPDAY",
      "FKEYSC"
     ],
     "erase": true,
     "free_keyboard": true
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CCUP",
     "commarea_length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "1111222233334444",
     "CCUP-CHANGE-ACTION": "S",
     "CCUP-OLD-CVV-CD": "123",
     "CCUP-NEW-ACCTID": "00000000001",
     "CCUP-NEW-CARDID": "1111222233334444",
     "CCUP-NEW-CVV-CD": "   ",
     "CCUP-NEW-CRDNAME": "BOB2                                              ",
     "CCUP-NEW-EXPYEAR": "2100",
     "CCUP-NEW-EXPMON": "13",
     "CCUP-NEW-EXPDAY": "99",
     "CCUP-NEW-CRDSTCD": "X"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COCRDUPC.cbl:187-188",
    "app/cbl/COCRDUPC.cbl:535-558",
    "app/cbl/COCRDUPC.cbl:564-574",
    "app/cbl/COCRDUPC.cbl:586-635",
    "app/cbl/COCRDUPC.cbl:643-708",
    "app/cbl/COCRDUPC.cbl:971-977",
    "app/cbl/COCRDUPC.cbl:1035-1047",
    "app/cbl/COCRDUPC.cbl:1052-1074",
    "app/cbl/COCRDUPC.cbl:1107-1112",
    "app/cbl/COCRDUPC.cbl:1145-1163",
    "app/cbl/COCRDUPC.cbl:1181-1190",
    "app/cbl/COCRDUPC.cbl:1211-1235",
    "app/cbl/COCRDUPC.cbl:1263-1317",
    "app/cbl/COCRDUPC.cbl:1324-1336",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy-bms/COCRDUP.CPY:121-224",
    "app/bms/COCRDUP.bms:142-167"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COCRDUPC/ (prompt, answer, log)"
  }
 ]
}
```