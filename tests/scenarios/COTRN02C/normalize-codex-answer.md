All conditions are expressible with `responses`; no `platform` entries are needed. No files were modified.

```json
{
 "program": "COTRN02C",
 "scenarios": [
  {
   "id": "entry-without-commarea",
   "purpose": "Direct CT02 entry transfers to sign-on; other outgoing commarea bytes are unspecified and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COSGN00C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COSGN00C",
     "CDEMO-FROM-TRANID": "CT02",
     "CDEMO-FROM-PROGRAM": "COTRN02C",
     "CDEMO-PGM-CONTEXT": "0"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:109-119",
    "app/cbl/COTRN02C.cbl:500-511"
   ]
  },
  {
   "id": "initial-entry-displays-empty-form",
   "purpose": "First entry with a commarea initializes the form and marks subsequent entry as reentry.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-CT02-TRN-SELECTED": "                "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-FROM-PROGRAM": "COMEN01C",
      "CDEMO-USER-ID": "TESTUSER",
      "CDEMO-CT02-TRN-SELECTED": "                "
     }
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "TRNNAME": "CT02",
      "PGMNAME": "COTRN02C",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "TITLE02": "              CardDemo                  ",
      "CURDATE": "06/10/22",
      "CURTIME": "10:00:00",
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-CT02-TRN-SELECTED": "                "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:119-130",
    "app/cbl/COTRN02C.cbl:516-534",
    "app/cbl/COTRN02C.cbl:552-571",
    "app/cpy/COCOM01Y.cpy:29-31",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41"
   ]
  },
  {
   "id": "initial-selected-value-is-treated-as-card-number",
   "purpose": "As the source does, TRN-SELECTED is used as a card number and immediately validated; cursor selection is omitted because ACTIDIN and TTYPCD both have length -1.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "link": {
     "commarea": {
      "CDEMO-PGM-CONTEXT": "0",
      "CDEMO-FROM-PROGRAM": "COMEN01C",
      "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
     }
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "00000000001",
      "CARDNIN": "4000000000000001",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "Type CD can NOT be empty...                                                   "
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:120-130",
    "app/cbl/COTRN02C.cbl:210-223",
    "app/cbl/COTRN02C.cbl:251-257",
    "app/cbl/COTRN02C.cbl:530-534"
   ]
  },
  {
   "id": "pf3-with-blank-caller",
   "purpose": "PF3 defaults a blank caller to COMEN01C and resets the receiving program context.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "        ",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "INVALID!!!!"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CT02",
     "CDEMO-FROM-PROGRAM": "COTRN02C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:132-143",
    "app/cbl/COTRN02C.cbl:500-511"
   ]
  },
  {
   "id": "pf3-uses-remembered-caller",
   "purpose": "PF3 transfers to the supplied caller rather than restricting the destination to the menu.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "COTRN00C",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-ACCT-ID": "00000000001"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "COTRN2A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COTRN00C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COTRN00C",
     "CDEMO-FROM-TRANID": "CT02",
     "CDEMO-FROM-PROGRAM": "COTRN02C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "TESTUSER",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:136-143",
    "app/cbl/COTRN02C.cbl:505-511",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "pf4-clears-all-input-fields",
   "purpose": "PF4 clears the form without validating it, while preserving the commarea selection.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF4",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "INVALID!!!!",
     "CARDNIN": "INVALID-CARD-NO!",
     "TTYPCD": "XX",
     "TCATCD": "ABCD",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CT02-TRN-SELECTED": "4000000000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:144-145",
    "app/cbl/COTRN02C.cbl:754-779",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "unsupported-pf1-retains-input",
   "purpose": "An unsupported key displays the common invalid-key message and performs no field validation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF1",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "INVALID!!!!",
     "TTYPCD": "XX",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Invalid key pressed. Please see below...                                      "
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:133-152",
    "app/cbl/COTRN02C.cbl:516-534",
    "app/cpy/CSMSG01Y.cpy:20-21"
   ]
  },
  {
   "id": "enter-needs-account-or-card",
   "purpose": "Missing both identifiers stops before any data-field validation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "TTYPCD": "XX",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Account or Card Number must be entered...                                     "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:164-167",
    "app/cbl/COTRN02C.cbl:224-230",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "account-must-be-entirely-numeric",
   "purpose": "As the source does, a nonblank account takes precedence over a valid card and rejects trailing spaces.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "1          ",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TRNSRC": "WEB       ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Account ID must be Numeric...                                                 "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:195-209",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "card-must-be-entirely-numeric",
   "purpose": "A card containing a nondigit is rejected when the account field is blank.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "CARDNIN": "400000000000000X",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Card Number must be Numeric...                                                "
     },
     "cursor": "CARDNIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:210-222",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "account-not-found",
   "purpose": "A missing account reports the alternate-index lookup failure and retains entered data.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000002",
     "TDESC": "PURCHASE                                                    ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Account ID NOT found...                                                       "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:204-209",
    "app/cbl/COTRN02C.cbl:578-596",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "account-read-other-error",
   "purpose": "Any account READ response other than NORMAL or NOTFND gives the generic lookup error; platform numeric DISPLAY formatting is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "responses": [
     {
      "store": "CXACAIX",
      "operation": "READ",
      "RESP": "IOERR",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Unable to lookup Acct in XREF AIX file...                                     "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "output_contains": [
     "RESP:",
     "REAS:"
    ],
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:578-604",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "card-not-found",
   "purpose": "A missing card reports NOTFND without entering data-field validation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "absent": true
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "CARDNIN": "4000000000000001",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Card Number NOT found...                                                      "
     },
     "cursor": "CARDNIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:218-223",
    "app/cbl/COTRN02C.cbl:611-629",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "card-read-other-error",
   "purpose": "Any card READ response other than NORMAL or NOTFND gives the generic lookup error; platform numeric DISPLAY formatting is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "responses": [
     {
      "store": "CCXREF",
      "operation": "READ",
      "RESP": "IOERR",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "CARDNIN": "4000000000000001",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Unable to lookup Card # in XREF file...                                       "
     },
     "cursor": "CARDNIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "output_contains": [
     "RESP:",
     "REAS:"
    ],
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:611-637",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "card-found-and-negative-confirmation",
   "purpose": "A successful card lookup fills the account; lowercase n requests confirmation and does not cancel or clear the form.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "n"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "00000000001",
      "ERRMSG": "Confirm to add this transaction...                                            "
     },
     "cursor": "CONFIRM"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:210-223",
    "app/cbl/COTRN02C.cbl:169-181",
    "app/cbl/COTRN02C.cbl:621-623",
    "app/cbl/COTRN02C.cbl:383-436"
   ]
  },
  {
   "id": "empty-type",
   "purpose": "An empty type is the first data-field error.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Type CD can NOT be empty...                                                   "
     },
     "cursor": "TTYPCD"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:195-209",
    "app/cbl/COTRN02C.cbl:251-257",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-category-precedes-nonnumeric-type",
   "purpose": "As the source does, all required-field checks precede numeric checks, so empty category wins over nonnumeric type.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "XX"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Category CD can NOT be empty...                                               "
     },
     "cursor": "TCATCD"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:258-263",
    "app/cbl/COTRN02C.cbl:322-334",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-source",
   "purpose": "A blank source produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Source can NOT be empty...                                                    "
     },
     "cursor": "TRNSRC"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:264-269",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-description",
   "purpose": "A blank description produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Description can NOT be empty...                                               "
     },
     "cursor": "TDESC"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:270-275",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-amount",
   "purpose": "A blank amount produces its required-field message before amount-format validation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Amount can NOT be empty...                                                    "
     },
     "cursor": "TRNAMT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:276-281",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-original-date",
   "purpose": "A blank original date produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Orig Date can NOT be empty...                                                 "
     },
     "cursor": "TORIGDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:282-287",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-processing-date",
   "purpose": "A blank processing date produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Proc Date can NOT be empty...                                                 "
     },
     "cursor": "TPROCDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:288-293",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-merchant-id",
   "purpose": "A blank merchant ID produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Merchant ID can NOT be empty...                                               "
     },
     "cursor": "MID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:294-299",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-merchant-name",
   "purpose": "A blank merchant name produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Merchant Name can NOT be empty...                                             "
     },
     "cursor": "MNAME"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:300-305",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-merchant-city",
   "purpose": "A blank merchant city produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Merchant City can NOT be empty...                                             "
     },
     "cursor": "MCITY"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:306-311",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "empty-merchant-zip",
   "purpose": "A blank merchant zip produces its required-field message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Merchant Zip can NOT be empty...                                              "
     },
     "cursor": "MZIP"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:312-317",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "nonnumeric-type",
   "purpose": "A nonempty type containing a nondigit is rejected after every required field is present.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "1 ",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Type CD must be Numeric...                                                    "
     },
     "cursor": "TTYPCD"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:322-328",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "nonnumeric-category",
   "purpose": "A category containing a nondigit is rejected.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "00A1",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Category CD must be Numeric...                                                "
     },
     "cursor": "TCATCD"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:329-334",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "amount-needs-explicit-sign",
   "purpose": "An otherwise numeric 12-character amount is invalid without a leading plus or minus.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "000000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Amount should be in format -99999999.99                                       "
     },
     "cursor": "TRNAMT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:339-348",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "amount-integer-part-must-be-eight-digits",
   "purpose": "A nondigit in positions 2 through 9 produces the amount-format error.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000A12.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Amount should be in format -99999999.99                                       "
     },
     "cursor": "TRNAMT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:339-348",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "amount-needs-decimal-point-at-position-ten",
   "purpose": "A comma cannot replace the amount's decimal point.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012,34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Amount should be in format -99999999.99                                       "
     },
     "cursor": "TRNAMT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:339-348",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "amount-cents-must-be-two-digits",
   "purpose": "A nondigit in the cents produces the amount-format error.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.3A",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Amount should be in format -99999999.99                                       "
     },
     "cursor": "TRNAMT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:339-348",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "original-date-format-error",
   "purpose": "The original date must have numeric year, month and day separated by hyphens in YYYY-MM-DD positions.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022/06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Orig Date should be in format YYYY-MM-DD                                      "
     },
     "cursor": "TORIGDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:353-366",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "processing-date-format-error",
   "purpose": "The processing date must have numeric year, month and day separated by hyphens in YYYY-MM-DD positions.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-0A-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Proc Date should be in format YYYY-MM-DD                                      "
     },
     "cursor": "TPROCDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:368-381",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "original-date-rejected-by-date-service",
   "purpose": "A date-service error other than message 2513 rejects the original date before processing-date validation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CSUTLDTC",
      "occurrence": 1,
      "response": "0003",
      "detail": {
       "CSUTLDTC-DATE": "2022-02-30",
       "CSUTLDTC-DATE-FORMAT": "YYYY-MM-DD",
       "CSUTLDTC-RESULT-SEV-CD": "0003",
       "CSUTLDTC-RESULT-MSG-NUM": "2508"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-02-30",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Orig Date - Not a valid date...                                               "
     },
     "cursor": "TORIGDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:383-407",
    "app/cbl/COTRN02C.cbl:516-534",
    "app/cbl/CSUTLDTC.cbl:116-124"
   ]
  },
  {
   "id": "processing-date-rejected-by-date-service",
   "purpose": "A date-service error other than message 2513 rejects the processing date after the original date succeeds.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CSUTLDTC",
      "occurrence": 1,
      "response": "0000",
      "detail": {
       "CSUTLDTC-DATE": "2022-06-09",
       "CSUTLDTC-DATE-FORMAT": "YYYY-MM-DD",
       "CSUTLDTC-RESULT-SEV-CD": "0000"
      }
     },
     {
      "command": "CALL",
      "resource": "CSUTLDTC",
      "occurrence": 2,
      "response": "0003",
      "detail": {
       "CSUTLDTC-DATE": "2022-02-30",
       "CSUTLDTC-DATE-FORMAT": "YYYY-MM-DD",
       "CSUTLDTC-RESULT-SEV-CD": "0003",
       "CSUTLDTC-RESULT-MSG-NUM": "2508"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-02-30",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Proc Date - Not a valid date...                                               "
     },
     "cursor": "TPROCDT"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:409-427",
    "app/cbl/COTRN02C.cbl:516-534",
    "app/cbl/CSUTLDTC.cbl:116-124"
   ]
  },
  {
   "id": "date-message-2513-is-accepted",
   "purpose": "As the source does, nonzero date-service severity is ignored for message 2513 on either date.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CSUTLDTC",
      "occurrence": 1,
      "response": "0003",
      "detail": {
       "CSUTLDTC-DATE": "1400-01-01",
       "CSUTLDTC-DATE-FORMAT": "YYYY-MM-DD",
       "CSUTLDTC-RESULT-SEV-CD": "0003",
       "CSUTLDTC-RESULT-MSG-NUM": "2513"
      }
     },
     {
      "command": "CALL",
      "resource": "CSUTLDTC",
      "occurrence": 2,
      "response": "0003",
      "detail": {
       "CSUTLDTC-DATE": "1400-01-02",
       "CSUTLDTC-DATE-FORMAT": "YYYY-MM-DD",
       "CSUTLDTC-RESULT-SEV-CD": "0003",
       "CSUTLDTC-RESULT-MSG-NUM": "2513"
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "1400-01-01",
     "TPROCDT": "1400-01-02",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "N"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Confirm to add this transaction...                                            "
     },
     "cursor": "CONFIRM"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:397-427",
    "app/cbl/COTRN02C.cbl:169-181",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "nonnumeric-merchant-id",
   "purpose": "Merchant ID numeric validation occurs after both date-service calls.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "00000000X",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Merchant ID must be Numeric...                                                "
     },
     "cursor": "MID"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:389-435",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "blank-confirmation",
   "purpose": "A valid form with blank confirmation is retained and prompts for confirmation.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": " "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Confirm to add this transaction...                                            "
     },
     "cursor": "CONFIRM"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:164-181",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "invalid-confirmation",
   "purpose": "A confirmation other than Y, y, N, n, spaces or low-values produces the invalid-value message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "X"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Invalid value. Valid values are (Y/N)...                                      "
     },
     "cursor": "CONFIRM"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:169-188",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "add-transaction-after-last-id",
   "purpose": "Y writes last ID plus one, replaces the supplied card from the account lookup, preserves browsed filler as the source does, and clears the form.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "TESTUSER"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042",
       "FILLER": "12345678901234567890"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "XXXXXXXXXXXXXXXX",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "Transaction added successfully.  Your Tran ID is 0000000000000043.            "
     },
     "cursor": "ACTIDIN",
     "colors": {
      "ERRMSG": "GREEN"
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "TESTUSER"
    },
    "data_changes": [
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "key": "0000000000000043",
      "fields": {
       "TRAN-ID": "0000000000000043",
       "TRAN-TYPE-CD": "01",
       "TRAN-CAT-CD": "0001",
       "TRAN-SOURCE": "WEB       ",
       "TRAN-DESC": "PURCHASE                                                                                            ",
       "TRAN-AMT": "+000000012.34",
       "TRAN-MERCHANT-ID": "000000001",
       "TRAN-MERCHANT-NAME": "SHOP                                              ",
       "TRAN-MERCHANT-CITY": "ROME                                              ",
       "TRAN-MERCHANT-ZIP": "00100     ",
       "TRAN-CARD-NUM": "4000000000000001",
       "TRAN-ORIG-TS": "2022-06-09                ",
       "TRAN-PROC-TS": "2022-06-10                ",
       "FILLER": "12345678901234567890"
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:169-172",
    "app/cbl/COTRN02C.cbl:195-209",
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:642-706",
    "app/cbl/COTRN02C.cbl:713-734",
    "app/cbl/COTRN02C.cbl:762-779",
    "app/cpy/CVTRA05Y.cpy:4-18"
   ]
  },
  {
   "id": "add-first-transaction-with-negative-amount",
   "purpose": "READPREV ENDFILE yields ID one and lowercase y writes the negative amount; uninitialized filler is platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CCXREF",
      "key": "4000000000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "ENDFILE"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "-99999999.99",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "Transaction added successfully.  Your Tran ID is 0000000000000001.            "
     },
     "cursor": "ACTIDIN",
     "colors": {
      "ERRMSG": "GREEN"
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": [
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "key": "0000000000000001",
      "fields": {
       "TRAN-ID": "0000000000000001",
       "TRAN-TYPE-CD": "01",
       "TRAN-CAT-CD": "0001",
       "TRAN-SOURCE": "WEB       ",
       "TRAN-DESC": "PURCHASE                                                                                            ",
       "TRAN-AMT": "-099999999.99",
       "TRAN-MERCHANT-ID": "000000001",
       "TRAN-MERCHANT-NAME": "SHOP                                              ",
       "TRAN-MERCHANT-CITY": "ROME                                              ",
       "TRAN-MERCHANT-ZIP": "00100     ",
       "TRAN-CARD-NUM": "4000000000000001",
       "TRAN-ORIG-TS": "2022-06-09                ",
       "TRAN-PROC-TS": "2022-06-10                "
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:169-172",
    "app/cbl/COTRN02C.cbl:210-223",
    "app/cbl/COTRN02C.cbl:383-386",
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:685-689",
    "app/cbl/COTRN02C.cbl:724-734",
    "app/cpy/CVTRA05Y.cpy:4-18"
   ]
  },
  {
   "id": "transaction-id-overflows-sixteen-digits",
   "purpose": "As the source does, incrementing the maximum 16-digit ID truncates the overflow to zero without an ON SIZE ERROR check.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "9999999999999999",
      "fields": {
       "TRAN-ID": "9999999999999999",
       "FILLER": "12345678901234567890"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000000",
      "absent": true
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "9999999999999999"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "Transaction added successfully.  Your Tran ID is 0000000000000000.            "
     },
     "cursor": "ACTIDIN",
     "colors": {
      "ERRMSG": "GREEN"
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": [
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "key": "0000000000000000",
      "fields": {
       "TRAN-ID": "0000000000000000",
       "TRAN-TYPE-CD": "01",
       "TRAN-CAT-CD": "0001",
       "TRAN-SOURCE": "WEB       ",
       "TRAN-DESC": "PURCHASE                                                                                            ",
       "TRAN-AMT": "+000000012.34",
       "TRAN-MERCHANT-ID": "000000001",
       "TRAN-MERCHANT-NAME": "SHOP                                              ",
       "TRAN-MERCHANT-CITY": "ROME                                              ",
       "TRAN-MERCHANT-ZIP": "00100     ",
       "TRAN-CARD-NUM": "4000000000000001",
       "TRAN-ORIG-TS": "2022-06-09                ",
       "TRAN-PROC-TS": "2022-06-10                ",
       "FILLER": "12345678901234567890"
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:57-59",
    "app/cbl/COTRN02C.cbl:444-466",
    "app/cbl/COTRN02C.cbl:724-734",
    "app/cpy/CVTRA05Y.cpy:4-18"
   ]
  },
  {
   "id": "pf5-copies-global-last-transaction",
   "purpose": "As the source does, PF5 copies the globally last transaction even from another card, truncates fields to map widths, and accepts processing before original date.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042",
       "TRAN-TYPE-CD": "99",
       "TRAN-CAT-CD": "9876",
       "TRAN-SOURCE": "OTHER     ",
       "TRAN-DESC": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789",
       "TRAN-AMT": "-000000123.45",
       "TRAN-MERCHANT-ID": "123456789",
       "TRAN-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx",
       "TRAN-MERCHANT-CITY": "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWX",
       "TRAN-MERCHANT-ZIP": "ZZZZZZZZZZ",
       "TRAN-CARD-NUM": "4000000000000002",
       "TRAN-ORIG-TS": "2020-02-29 12:34:56.123456",
       "TRAN-PROC-TS": "2019-01-01 01:02:03.987654",
       "FILLER": "12345678901234567890"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "CONFIRM": " "
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "TTYPCD": "99",
      "TCATCD": "9876",
      "TRNSRC": "OTHER     ",
      "TDESC": "012345678901234567890123456789012345678901234567890123456789",
      "TRNAMT": "-00000123.45",
      "TORIGDT": "2020-02-29",
      "TPROCDT": "2019-01-01",
      "MID": "123456789",
      "MNAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcd",
      "MCITY": "abcdefghijklmnopqrstuvwxy",
      "MZIP": "ZZZZZZZZZZ",
      "ERRMSG": "Confirm to add this transaction...                                            "
     },
     "cursor": "CONFIRM"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:146-147",
    "app/cbl/COTRN02C.cbl:471-495",
    "app/cbl/COTRN02C.cbl:195-209",
    "app/cbl/COTRN02C.cbl:169-181",
    "app/cpy-bms/COTRN02.CPY:67-138",
    "app/cpy/CVTRA05Y.cpy:4-18"
   ]
  },
  {
   "id": "pf5-with-y-immediately-adds-copy",
   "purpose": "As the source does, PF5 retains Y and immediately writes the copied transaction against the selected account's card.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042",
       "TRAN-TYPE-CD": "99",
       "TRAN-CAT-CD": "9876",
       "TRAN-SOURCE": "OTHER     ",
       "TRAN-DESC": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789",
       "TRAN-AMT": "-000000123.45",
       "TRAN-MERCHANT-ID": "123456789",
       "TRAN-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwx",
       "TRAN-MERCHANT-CITY": "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWX",
       "TRAN-MERCHANT-ZIP": "ZZZZZZZZZZ",
       "TRAN-CARD-NUM": "4000000000000002",
       "TRAN-ORIG-TS": "2020-02-29 12:34:56.123456",
       "TRAN-PROC-TS": "2019-01-01 01:02:03.987654",
       "FILLER": "12345678901234567890"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "NORMAL"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "Transaction added successfully.  Your Tran ID is 0000000000000043.            "
     },
     "cursor": "ACTIDIN",
     "colors": {
      "ERRMSG": "GREEN"
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": [
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "key": "0000000000000043",
      "fields": {
       "TRAN-ID": "0000000000000043",
       "TRAN-TYPE-CD": "99",
       "TRAN-CAT-CD": "9876",
       "TRAN-SOURCE": "OTHER     ",
       "TRAN-DESC": "012345678901234567890123456789012345678901234567890123456789                                        ",
       "TRAN-AMT": "-000000123.45",
       "TRAN-MERCHANT-ID": "123456789",
       "TRAN-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXYZabcd                    ",
       "TRAN-MERCHANT-CITY": "abcdefghijklmnopqrstuvwxy                         ",
       "TRAN-MERCHANT-ZIP": "ZZZZZZZZZZ",
       "TRAN-CARD-NUM": "4000000000000001",
       "TRAN-ORIG-TS": "2020-02-29                ",
       "TRAN-PROC-TS": "2019-01-01                ",
       "FILLER": "12345678901234567890"
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:471-495",
    "app/cbl/COTRN02C.cbl:164-172",
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:724-734",
    "app/cbl/COTRN02C.cbl:762-779",
    "app/cpy/CVTRA05Y.cpy:4-18"
   ]
  },
  {
   "id": "pf5-startbr-notfound",
   "purpose": "STARTBR NOTFND reports a transaction lookup failure before any transaction data is copied.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NOTFND"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TDESC": "PURCHASE                                                    ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Transaction ID NOT found...                                                   "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:473-478",
    "app/cbl/COTRN02C.cbl:644-660",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "add-startbr-other-error",
   "purpose": "An unexpected STARTBR response retains the validated form and reports lookup failure; platform numeric DISPLAY formatting is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "IOERR",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Unable to lookup Transaction...                                               "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "output_contains": [
     "RESP:",
     "REAS:"
    ],
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:442-446",
    "app/cbl/COTRN02C.cbl:661-668",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "pf5-readprev-other-error",
   "purpose": "A READPREV response other than NORMAL or ENDFILE reports lookup failure before copying data; platform numeric DISPLAY formatting is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "IOERR",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TDESC": "PURCHASE                                                    ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Unable to lookup Transaction...                                               "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "output_contains": [
     "RESP:",
     "REAS:"
    ],
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:473-478",
    "app/cbl/COTRN02C.cbl:675-697",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "write-duplicate-key",
   "purpose": "A competing insert causing WRITE DUPKEY retains the form and gives the duplicate-ID message without retrying.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "DUPKEY"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Tran ID already exist...                                                      "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:713-741",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "write-duplicate-record",
   "purpose": "WRITE DUPREC has the same retained-form outcome as DUPKEY.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "DUPREC"
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Tran ID already exist...                                                      "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:735-741",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "write-other-error",
   "purpose": "Other WRITE failures retain the form and display the generic add failure; platform numeric DISPLAY formatting is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4000000000000001",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "TRANSACT",
      "key": "0000000000000042",
      "fields": {
       "TRAN-ID": "0000000000000042"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "store": "TRANSACT",
      "operation": "STARTBR",
      "RESP": "NORMAL"
     },
     {
      "store": "TRANSACT",
      "operation": "READPREV",
      "RESP": "NORMAL",
      "key": "0000000000000042"
     },
     {
      "store": "TRANSACT",
      "operation": "WRITE",
      "RESP": "IOERR",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "COTRN2A",
    "fields": {
     "ACTIDIN": "00000000001",
     "CARDNIN": "4000000000000001",
     "TTYPCD": "01",
     "TCATCD": "0001",
     "TRNSRC": "WEB       ",
     "TDESC": "PURCHASE                                                    ",
     "TRNAMT": "+00000012.34",
     "TORIGDT": "2022-06-09",
     "TPROCDT": "2022-06-10",
     "MID": "000000001",
     "MNAME": "SHOP                          ",
     "MCITY": "ROME                     ",
     "MZIP": "00100     ",
     "CONFIRM": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ERRMSG": "Unable to Add Transaction...                                                  "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "output_contains": [
     "RESP:",
     "REAS:"
    ],
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:442-466",
    "app/cbl/COTRN02C.cbl:742-749",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  },
  {
   "id": "receive-error-is-ignored-for-pf4",
   "purpose": "As the source does, RECEIVE MAPFAIL is ignored; PF4 still constructs a deterministic empty form regardless of the unspecified receive buffer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "responses": [
     {
      "operation": "RECEIVE",
      "map": "COTRN2A",
      "RESP": "MAPFAIL",
      "RESP2": 0
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF4",
    "map": "COTRN2A",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "COTRN2A",
     "fields": {
      "ACTIDIN": "           ",
      "CARDNIN": "                ",
      "TTYPCD": "  ",
      "TCATCD": "    ",
      "TRNSRC": "          ",
      "TDESC": "                                                            ",
      "TRNAMT": "            ",
      "TORIGDT": "          ",
      "TPROCDT": "          ",
      "MID": "         ",
      "MNAME": "                              ",
      "MCITY": "                         ",
      "MZIP": "          ",
      "CONFIRM": " ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACTIDIN"
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CT02"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COTRN02C.cbl:132-145",
    "app/cbl/COTRN02C.cbl:539-547",
    "app/cbl/COTRN02C.cbl:754-779",
    "app/cbl/COTRN02C.cbl:516-534"
   ]
  }
 ]
}
```