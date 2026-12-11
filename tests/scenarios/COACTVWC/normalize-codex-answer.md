Four scenarios require `platform` for prescribed contents of uninitialised task-local storage and therefore remain non-runnable. All other unsupported conditions are expressed through `responses`. No files were modified.

```json
{
 "program": "COACTVWC",
 "scenarios": [
  {
   "id": "first-entry",
   "purpose": "First entry initializes the application context, sends the empty account view, and returns for CAVW without reading files.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "mapset": "COACTVW",
     "fields": {
      "TRNNAME": "CAVW",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COACTVWC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTTUS": "\u0000",
      "ADTOPEN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRDLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AEXPDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSHLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AREISDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACURBAL": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRCYCR": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AADDGRP": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRCYDB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTNUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTSSN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTDOB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTFCO": "\u0000\u0000\u0000",
      "ACSFNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSMNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSLNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSADL1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSSTTE": "\u0000\u0000",
      "ACSADL2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSZIPC": "\u0000\u0000\u0000\u0000\u0000",
      "ACSCITY": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSCTRY": "\u0000\u0000\u0000",
      "ACSPHN1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSGOVT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSPHN2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSEFTC": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSPFLG": "\u0000",
      "INFOMSG": "Enter or update id of account to display     ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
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
    "app/cbl/COACTVWC.cbl:268-314",
    "app/cbl/COACTVWC.cbl:353-360",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:431-590",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy-bms/COACTVW.CPY:241-464"
   ]
  },
  {
   "id": "incoming-menu-context-is-copied-before-display",
   "purpose": "PF22 becomes ENTER; context zero displays an empty form while preserving incoming identifiers, because the menu test precedes copying DFHCOMMAREA, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CM00",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF22",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000002"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:282-314",
    "app/cbl/COACTVWC.cbl:353-360",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:460-490",
    "app/cbl/COACTVWC.cbl:579-590",
    "app/cpy/CSSTRPFY.cpy:72-73"
   ]
  },
  {
   "id": "pre-copy-local-menu-context-discards-incoming-area",
   "purpose": "PF21 becomes ENTER; a pre-copy local menu/enter context initializes both COMMAREAs and discards the supplied incoming reentry state, as the source does.",
   "label": "not verified by execution",
   "given": {
    "platform": "Uninitialised local working storage before execution: {\"CDEMO-FROM-PROGRAM\":\"COMEN01C\",\"CDEMO-PGM-CONTEXT\":\"0\"}. These contents are not retained across CICS RETURN TRANSID.",
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF21",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-FROM-PROGRAM": "        ",
     "CDEMO-USER-ID": "        ",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CUST-ID": "000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:282-314",
    "app/cbl/COACTVWC.cbl:353-360",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:460-469",
    "app/cbl/COACTVWC.cbl:579-590",
    "app/cpy/CSSTRPFY.cpy:70-71"
   ]
  },
  {
   "id": "pf3-defaults-blank-caller-fields",
   "purpose": "PF3 independently defaults blank caller program and transaction, overrides user type and context, and transfers without receiving the map.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "        ",
     "CDEMO-FROM-TRANID": "    ",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-ACCT-ID": "00000000001"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "BAD        "
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COACTVW",
     "CDEMO-LAST-MAP": "CACTVWA",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:168-175",
    "app/cbl/COACTVWC.cbl:299-352",
    "app/cpy/CSSTRPFY.cpy:34-35",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "pf15-exits-to-remembered-caller",
   "purpose": "PF15 aliases PF3 and preserves the supplied caller program COMEN01C and nonblank caller transaction CAVW, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "A",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4444333322221111"
    }
   },
   "when": {
    "aid": "PF15",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "CAVW",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COACTVW",
     "CDEMO-LAST-MAP": "CACTVWA",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:282-352",
    "app/cpy/CSSTRPFY.cpy:58-59",
    "app/cpy/COCOM01Y.cpy:19-44"
   ]
  },
  {
   "id": "pf3-defaults-only-blank-transaction",
   "purpose": "A blank caller transaction defaults to CM00 while the supplied caller program COMEN01C is used.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "COMEN01C",
     "CDEMO-FROM-TRANID": "    "
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COACTVW",
     "CDEMO-LAST-MAP": "CACTVWA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:324-352"
   ]
  },
  {
   "id": "pf3-defaults-only-blank-program",
   "purpose": "A blank caller program defaults to COMEN01C while the supplied caller transaction CAVW is preserved.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-FROM-PROGRAM": "        ",
     "CDEMO-FROM-TRANID": "CAVW"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "CAVW",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COACTVW",
     "CDEMO-LAST-MAP": "CACTVWA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:324-352"
   ]
  },
  {
   "id": "pf3-low-values-and-invalid-context-still-exit",
   "purpose": "LOW-VALUES caller fields default to the menu; PF3 takes precedence over an invalid program context.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "9",
     "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "CDEMO-FROM-TRANID": "\u0000\u0000\u0000\u0000"
    }
   },
   "when": {
    "aid": "PF3",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COMEN01C",
     "length": 160
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COMEN01C",
     "CDEMO-TO-TRANID": "CM00",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-FROM-TRANID": "CAVW",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-LAST-MAPSET": "COACTVW",
     "CDEMO-LAST-MAP": "CACTVWA"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:323-352"
   ]
  },
  {
   "id": "invalid-context-sends-plain-text",
   "purpose": "PF20 becomes ENTER; context other than zero or one sends the 75-byte unexpected-data text and returns without a continuation transaction or COMMAREA.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "9"
    }
   },
   "when": {
    "aid": "PF20",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "messages": [
     {
      "kind": "SEND TEXT",
      "body": "UNEXPECTED DATA SCENARIO                                                   ",
      "length": 75,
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
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:375-382",
    "app/cbl/COACTVWC.cbl:877-886",
    "app/cpy/CSSTRPFY.cpy:68-69"
   ]
  },
  {
   "id": "blank-account-overwrites-specific-prompt",
   "purpose": "Unsupported PF1 becomes ENTER; blank input shows No input received instead of Account number not provided, clears the account ID, and reads no files, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF1",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "           "
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "*          ",
      "ERRMSG": "No input received                                                             "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:361-367",
    "app/cbl/COACTVWC.cbl:541-571",
    "app/cbl/COACTVWC.cbl:622-661",
    "app/cpy/CSSTRPFY.cpy:30-31"
   ]
  },
  {
   "id": "single-star-means-missing-account",
   "purpose": "PF2 becomes ENTER; a single star padded to the field width is treated as missing input, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF2",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "*          "
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "*          ",
      "ERRMSG": "No input received                                                             "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:561-565",
    "app/cbl/COACTVWC.cbl:624-661",
    "app/cpy/CSSTRPFY.cpy:32-33"
   ]
  },
  {
   "id": "low-values-account-is-missing",
   "purpose": "PF4 becomes ENTER; an all-LOW-VALUES received account is missing input and is replaced by the red star marker.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF4",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "*          ",
      "ERRMSG": "No input received                                                             "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:561-565",
    "app/cbl/COACTVWC.cbl:628-661",
    "app/cpy/CSSTRPFY.cpy:36-37"
   ]
  },
  {
   "id": "zero-account-is-rejected",
   "purpose": "PF5 becomes ENTER; eleven zero digits receive the literal nonzero-account validation message and no file reads.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF5",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000000"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000000",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:557-559",
    "app/cbl/COACTVWC.cbl:666-676",
    "app/cpy/CSSTRPFY.cpy:38-39"
   ]
  },
  {
   "id": "nonnumeric-account-is-redisplayed",
   "purpose": "PF6 becomes ENTER; nonnumeric input is preserved on the form while CDEMO-ACCT-ID becomes zero.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF6",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "0000000000A"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "0000000000A",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:465-469",
    "app/cbl/COACTVWC.cbl:666-676",
    "app/cpy/CSSTRPFY.cpy:40-41"
   ]
  },
  {
   "id": "short-account-with-spaces-is-rejected",
   "purpose": "PF7 becomes ENTER; the source checks the complete eleven-byte field rather than converting a short digit string.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF7",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "123        "
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "123        ",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:628-637",
    "app/cbl/COACTVWC.cbl:666-676",
    "app/cpy/CSSTRPFY.cpy:42-43",
    "app/cpy/CVCRD01Y.cpy:34-36"
   ]
  },
  {
   "id": "found-account-and-customer",
   "purpose": "ENTER reads CXACAIX by account, then ACCTDAT and CUSTDAT; formats all details, truncates ZIP and phones, leaves the SSN final byte LOW-VALUE, and retains the input prompt, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-STATUS": "Z",
     "CDEMO-CUST-FNAME": "OLD                      ",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-ID": "00000000001",
       "ACCT-ACTIVE-STATUS": "Y",
       "ACCT-CURR-BAL": "-0234567890.12",
       "ACCT-CREDIT-LIMIT": "+0999999999.99",
       "ACCT-CASH-CREDIT-LIMIT": "+0000000001.00",
       "ACCT-OPEN-DATE": "2020-01-02",
       "ACCT-EXPIRAION-DATE": "2030-12-31",
       "ACCT-REISSUE-DATE": "2025-06-10",
       "ACCT-CURR-CYC-CREDIT": "+0000000000.00",
       "ACCT-CURR-CYC-DEBIT": "-0000000012.34",
       "ACCT-ADDR-ZIP": "99999-9999",
       "ACCT-GROUP-ID": "GROUP00001"
      },
      "absent": false
     },
     {
      "store": "CUSTDAT",
      "key": "000000123",
      "fields": {
       "CUST-ID": "000000123",
       "CUST-FIRST-NAME": "ALICE",
       "CUST-MIDDLE-NAME": "B",
       "CUST-LAST-NAME": "EXAMPLE",
       "CUST-ADDR-LINE-1": "10 MAIN STREET",
       "CUST-ADDR-LINE-2": "APT 2",
       "CUST-ADDR-LINE-3": "ANYTOWN",
       "CUST-ADDR-STATE-CD": "NY",
       "CUST-ADDR-COUNTRY-CD": "USA",
       "CUST-ADDR-ZIP": "12345-6789",
       "CUST-PHONE-NUM-1": "123456789012345",
       "CUST-PHONE-NUM-2": "987654321098765",
       "CUST-SSN": "123456789",
       "CUST-GOVT-ISSUED-ID": "GOVT0000000000000001",
       "CUST-DOB-YYYY-MM-DD": "1980-04-05",
       "CUST-EFT-ACCOUNT-ID": "EFT0000001",
       "CUST-PRI-CARD-HOLDER-IND": "Y",
       "CUST-FICO-CREDIT-SCORE": "007"
      },
      "absent": false
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001",
     "ACSTTUS": "N",
     "ACSFNAM": "EDITED"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ACSTTUS": "Y",
      "ADTOPEN": "2020-01-02",
      "ACRDLIM": "+999,999,999.99",
      "AEXPDT": "2030-12-31",
      "ACSHLIM": "+          1.00",
      "AREISDT": "2025-06-10",
      "ACURBAL": "-234,567,890.12",
      "ACRCYCR": "+           .00",
      "AADDGRP": "GROUP00001",
      "ACRCYDB": "-         12.34",
      "ACSTNUM": "000000123",
      "ACSTSSN": "123-45-6789\u0000",
      "ACSTDOB": "1980-04-05",
      "ACSTFCO": "007",
      "ACSFNAM": "ALICE                    ",
      "ACSMNAM": "B                        ",
      "ACSLNAM": "EXAMPLE                  ",
      "ACSADL1": "10 MAIN STREET                                    ",
      "ACSSTTE": "NY",
      "ACSADL2": "APT 2                                             ",
      "ACSZIPC": "12345",
      "ACSCITY": "ANYTOWN                                           ",
      "ACSCTRY": "USA",
      "ACSPHN1": "1234567890123",
      "ACSGOVT": "GOVT0000000000000001",
      "ACSPHN2": "9876543210987",
      "ACSEFTC": "EFT0000001",
      "ACSPFLG": "Y",
      "INFOMSG": "Enter or update id of account to display     ",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CDEMO-ACCT-STATUS": "Z",
     "CDEMO-CUST-FNAME": "OLD                      ",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:361-406",
    "app/cbl/COACTVWC.cbl:431-590",
    "app/cbl/COACTVWC.cbl:622-740",
    "app/cbl/COACTVWC.cbl:774-788",
    "app/cbl/COACTVWC.cbl:825-838",
    "app/cpy/CVACT01Y.cpy:4-17",
    "app/cpy/CVACT03Y.cpy:4-8",
    "app/cpy/CVCUS01Y.cpy:4-23",
    "app/cpy-bms/COACTVW.CPY:284-452"
   ]
  },
  {
   "id": "xref-not-found-stops-further-reads",
   "purpose": "PF9 becomes ENTER; missing CXACAIX stops before ACCTDAT/CUSTDAT, preserves previous customer/card IDs, and truncates the constructed message at 75 bytes before padding ERRMSG to 78, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CUST-ID": "000000999",
     "CDEMO-CARD-NUM": "9999888877776666"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CXACAIX",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "00000000001",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF9",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "Account:00000000001 not found in Cross ref file.  Resp:000000013  Reas:0000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000999",
     "CDEMO-CARD-NUM": "9999888877776666"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:532-559",
    "app/cbl/COACTVWC.cbl:687-699",
    "app/cbl/COACTVWC.cbl:727-758",
    "app/cpy/CSSTRPFY.cpy:46-47"
   ]
  },
  {
   "id": "xref-other-read-error",
   "purpose": "PF10 becomes ENTER; a non-NORMAL/non-NOTFND CXACAIX response shows the generic file error and prevents the later reads.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "responses": [
     {
      "command": "READ",
      "resource": "CXACAIX",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "00000000001",
       "RESP2": 34
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF10",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "File Error: READ     on CXACAIX   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:86-105",
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:687-699",
    "app/cbl/COACTVWC.cbl:759-769",
    "app/cpy/CSSTRPFY.cpy:48-49"
   ]
  },
  {
   "id": "missing-account-still-reads-missing-customer",
   "purpose": "PF11 becomes ENTER; ACCTDAT NOTFND does not satisfy the obsolete message-based exit test, so CUSTDAT is read; its NOTFND preserves the account error, as the source does.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "absent": true
     },
     {
      "store": "CUSTDAT",
      "key": "000000123",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "ACCTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "00000000001",
       "RESP2": 80
      }
     },
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "000000123",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF11",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "Account:00000000001 not found in Acct Master file.Resp:000000013  Reas:0000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:701-715",
    "app/cbl/COACTVWC.cbl:738-740",
    "app/cbl/COACTVWC.cbl:789-807",
    "app/cbl/COACTVWC.cbl:839-857",
    "app/cpy/CSSTRPFY.cpy:50-51"
   ]
  },
  {
   "id": "account-other-error-survives-customer-not-found",
   "purpose": "PF12 becomes ENTER; an ACCTDAT generic error still leads to CUSTDAT, whose NOTFND does not overwrite the existing message, as the source does.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "CUSTDAT",
      "key": "000000123",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "ACCTDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "00000000001",
       "RESP2": 34
      }
     },
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "000000123",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF12",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "File Error: READ     on ACCTDAT   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:86-105",
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:701-715",
    "app/cbl/COACTVWC.cbl:809-819",
    "app/cbl/COACTVWC.cbl:839-857",
    "app/cpy/CSSTRPFY.cpy:52-53"
   ]
  },
  {
   "id": "customer-other-error-overwrites-missing-account",
   "purpose": "PF13 maps through PF1 to ENTER; a CUSTDAT generic error unconditionally replaces the ACCTDAT NOTFND message, as the source does.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "ACCTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "00000000001",
       "RESP2": 80
      }
     },
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "000000123",
       "RESP2": 34
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF13",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "File Error: READ     on CUSTDAT   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:701-715",
    "app/cbl/COACTVWC.cbl:789-807",
    "app/cbl/COACTVWC.cbl:858-868",
    "app/cpy/CSSTRPFY.cpy:54-55"
   ]
  },
  {
   "id": "customer-other-error-overwrites-account-other-error",
   "purpose": "PF23 becomes ENTER; when both master reads return other errors, the later CUSTDAT error is displayed, as the source does.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "ACCTDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "00000000001",
       "RESP2": 34
      }
     },
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "000000123",
       "RESP2": 34
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF23",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "File Error: READ     on CUSTDAT   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:701-715",
    "app/cbl/COACTVWC.cbl:809-819",
    "app/cbl/COACTVWC.cbl:858-868",
    "app/cpy/CSSTRPFY.cpy:74-75"
   ]
  },
  {
   "id": "customer-found-after-account-failure-displays-residual-account",
   "purpose": "PF14 becomes ENTER; a successful customer read makes residual ACCOUNT-RECORD values visible despite ACCTDAT NOTFND, because the display condition uses OR, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "platform": "Uninitialised local working storage before execution: {\"ACCOUNT-RECORD\":{\"ACCT-ID\":\"00000099999\",\"ACCT-ACTIVE-STATUS\":\"N\",\"ACCT-OPEN-DATE\":\"1999-01-01\",\"ACCT-EXPIRAION-DATE\":\"2000-01-01\",\"ACCT-REISSUE-DATE\":\"1999-06-01\",\"ACCT-GROUP-ID\":\"RESIDUAL01\"}}. These contents are not retained across CICS RETURN TRANSID.",
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "absent": true
     },
     {
      "store": "CUSTDAT",
      "key": "000000123",
      "fields": {
       "CUST-ID": "000000123"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "ACCTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "00000000001",
       "RESP2": 80,
       "buffer_unchanged": true
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF14",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ACSTTUS": "N",
      "ADTOPEN": "1999-01-01",
      "ACRDLIM": "+           .00",
      "AEXPDT": "2000-01-01",
      "ACSHLIM": "+           .00",
      "AREISDT": "1999-06-01",
      "ACURBAL": "+           .00",
      "ACRCYCR": "+           .00",
      "AADDGRP": "RESIDUAL01",
      "ACRCYDB": "+           .00",
      "ACSTNUM": "000000123",
      "ACSTSSN": "000-00-0000\u0000",
      "ACSTDOB": "          ",
      "ACSTFCO": "000",
      "ACSFNAM": "                         ",
      "ACSMNAM": "                         ",
      "ACSLNAM": "                         ",
      "ACSADL1": "                                                  ",
      "ACSSTTE": "  ",
      "ACSADL2": "                                                  ",
      "ACSZIPC": "     ",
      "ACSCITY": "                                                  ",
      "ACSCTRY": "   ",
      "ACSPHN1": "             ",
      "ACSGOVT": "                    ",
      "ACSPHN2": "             ",
      "ACSEFTC": "          ",
      "ACSPFLG": " ",
      "ERRMSG": "Account:00000000001 not found in Acct Master file.Resp:000000013  Reas:0000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:268-270",
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:471-523",
    "app/cbl/COACTVWC.cbl:701-715",
    "app/cbl/COACTVWC.cbl:789-807",
    "app/cbl/COACTVWC.cbl:836-838",
    "app/cpy/CSSTRPFY.cpy:56-57"
   ]
  },
  {
   "id": "account-found-customer-not-found",
   "purpose": "PF16 becomes ENTER; a missing customer leaves account details visible, customer details empty, and ACCTSID at its default color despite the error.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "CUSTDAT",
      "key": "000000123",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "000000123",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF16",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ACSTTUS": " ",
      "ADTOPEN": "          ",
      "ACRDLIM": "+           .00",
      "AEXPDT": "          ",
      "ACSHLIM": "+           .00",
      "AREISDT": "          ",
      "ACURBAL": "+           .00",
      "ACRCYCR": "+           .00",
      "AADDGRP": "          ",
      "ACRCYDB": "+           .00",
      "ERRMSG": "CustId:000000123 not found in customer master.Resp: 000000013  REAS:0000000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:471-523",
    "app/cbl/COACTVWC.cbl:555-565",
    "app/cbl/COACTVWC.cbl:687-715",
    "app/cbl/COACTVWC.cbl:786-788",
    "app/cbl/COACTVWC.cbl:839-857",
    "app/cpy/CSSTRPFY.cpy:60-61"
   ]
  },
  {
   "id": "account-found-customer-other-error",
   "purpose": "PF17 becomes ENTER; a generic CUSTDAT read error displays the account but no customer details and does not turn ACCTSID red.",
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
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000123",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-ID": "00000000001"
      },
      "absent": false
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "key": "000000123",
       "RESP2": 34
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF17",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ACSTTUS": " ",
      "ADTOPEN": "          ",
      "ACRDLIM": "+           .00",
      "AEXPDT": "          ",
      "ACSHLIM": "+           .00",
      "AREISDT": "          ",
      "ACURBAL": "+           .00",
      "ACRCYCR": "+           .00",
      "AADDGRP": "          ",
      "ACRCYDB": "+           .00",
      "ERRMSG": "File Error: READ     on CUSTDAT   returned RESP 000000012 ,RESP2 000000034    "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:86-105",
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:471-523",
    "app/cbl/COACTVWC.cbl:555-565",
    "app/cbl/COACTVWC.cbl:858-868",
    "app/cpy/CSSTRPFY.cpy:62-63"
   ]
  },
  {
   "id": "zero-customer-id-is-used-without-validation",
   "purpose": "PF8 becomes ENTER; a zero customer ID returned by CXACAIX is used directly for CUSTDAT, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CUST-ID": "000000999"
    },
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "fields": {
       "XREF-CARD-NUM": "4444333322221111",
       "XREF-CUST-ID": "000000000",
       "XREF-ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "ACCTDAT",
      "key": "00000000001",
      "fields": {
       "ACCT-ID": "00000000001"
      },
      "absent": false
     },
     {
      "store": "CUSTDAT",
      "key": "000000000",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "CUSTDAT",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "000000000",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF8",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ACSTTUS": " ",
      "ADTOPEN": "          ",
      "ACRDLIM": "+           .00",
      "AEXPDT": "          ",
      "ACSHLIM": "+           .00",
      "AREISDT": "          ",
      "ACURBAL": "+           .00",
      "ACRCYCR": "+           .00",
      "AADDGRP": "          ",
      "ACRCYDB": "+           .00",
      "ERRMSG": "CustId:000000000 not found in customer master.Resp: 000000013  REAS:0000000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000000",
     "CDEMO-CARD-NUM": "4444333322221111"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:708-711",
    "app/cbl/COACTVWC.cbl:738-740",
    "app/cbl/COACTVWC.cbl:826-857",
    "app/cpy/CSSTRPFY.cpy:44-45"
   ]
  },
  {
   "id": "receive-error-does-not-prevent-validation-and-lookup",
   "purpose": "PF18 becomes ENTER; RECEIVE status is ignored and the supplied unchanged valid buffer is searched, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "platform": "Uninitialised local working storage before execution: {\"CACTVWAI\":{\"ACCTSID\":\"00000000001\"}}. These contents are not retained across CICS RETURN TRANSID.",
    "data": [
     {
      "store": "CXACAIX",
      "key": "00000000001",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CACTVWA",
      "occurrence": 1,
      "response": 12,
      "detail": {
       "RESP2": 34,
       "buffer_unchanged": true
      }
     },
     {
      "command": "READ",
      "resource": "CXACAIX",
      "occurrence": 1,
      "response": 13,
      "detail": {
       "key": "00000000001",
       "RESP2": 80
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF18",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "00000000001",
      "ERRMSG": "Account:00000000001 not found in Cross ref file.  Resp:000000013  Reas:0000   "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:596-637",
    "app/cbl/COACTVWC.cbl:677-699",
    "app/cbl/COACTVWC.cbl:741-758",
    "app/cpy/CSSTRPFY.cpy:64-65"
   ]
  },
  {
   "id": "send-error-is-ignored",
   "purpose": "PF19 becomes ENTER; the SEND response is not tested and CAVW continuation is returned; terminal contents are omitted because the failed SEND is platform-dependent.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-USER-ID": "USER0001"
    },
    "responses": [
     {
      "command": "SEND",
      "resource": "CACTVWA",
      "occurrence": 1,
      "response": 12
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF19",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "USER0001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:353-360",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:577-590",
    "app/cpy/CSSTRPFY.cpy:66-67"
   ]
  },
  {
   "id": "clear-mapfail-still-runs-missing-input-edit",
   "purpose": "CLEAR becomes ENTER; MAPFAIL is ignored and the supplied unchanged LOW-VALUES buffer produces the missing-input screen, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000001"
    },
    "platform": "Uninitialised local working storage before execution: {\"CACTVWAI\":{\"ACCTSID\":\"\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\\u0000\"}}. These contents are not retained across CICS RETURN TRANSID.",
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CACTVWA",
      "occurrence": 1,
      "response": 36,
      "detail": {
       "RESP2": 0,
       "buffer_unchanged": true
      }
     }
    ],
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "CLEAR",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "*          ",
      "ERRMSG": "No input received                                                             "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:561-565",
    "app/cbl/COACTVWC.cbl:596-661",
    "app/cpy/CSSTRPFY.cpy:24-25"
   ]
  },
  {
   "id": "pa1-on-first-entry-is-normalized-to-enter",
   "purpose": "PA1 becomes ENTER; first entry still displays the initial form and performs no receive or file read.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PA1",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ERRMSG": "                                                                              "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "DEFAULT"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-CUST-ID": "000000000",
     "CDEMO-CARD-NUM": "0000000000000000",
     "CA-FROM-PROGRAM": "        ",
     "CA-FROM-TRANID": "    "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:282-314",
    "app/cbl/COACTVWC.cbl:353-360",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:460-469",
    "app/cpy/CSSTRPFY.cpy:26-27"
   ]
  },
  {
   "id": "pa2-does-not-bypass-account-validation",
   "purpose": "PA2 becomes ENTER; a signed-looking account is rejected rather than numerically converted, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PA2",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "-0000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "-0000000001",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:628-637",
    "app/cbl/COACTVWC.cbl:666-676",
    "app/cpy/CSSTRPFY.cpy:28-29"
   ]
  },
  {
   "id": "star-with-other-content-is-not-missing-input",
   "purpose": "PF24 becomes ENTER; only the exact space-padded single-star value means missing input, so a star followed by digits receives the numeric validation message.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF24",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "*0000000001"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "fields": {
      "ACCTSID": "*0000000001",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-ACCT-ID": "00000000000"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:306-314",
    "app/cbl/COACTVWC.cbl:628-637",
    "app/cbl/COACTVWC.cbl:666-676",
    "app/cpy/CSSTRPFY.cpy:76-77"
   ]
  },
  {
   "id": "handled-abend-sends-initial-abend-data",
   "purpose": "A platform abend during RECEIVE invokes the handler; ABEND-MSG stays spaces because its initialized value is not LOW-VALUES, then the task abends with 9999, as the source does; system diagnostics are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1"
    },
    "responses": [
     {
      "command": "RECEIVE",
      "resource": "CACTVWA",
      "occurrence": 1,
      "response": "ABEND",
      "detail": {
       "ABCODE": "AEI9"
      }
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "CACTVWA",
    "fields": {}
   },
   "then": {
    "messages": [
     {
      "kind": "SEND",
      "body": "    COACTVWC                                                                                                                          ",
      "length": 134,
      "nohandle": true
     }
    ],
    "exit": {
     "kind": "ABEND",
     "ABCODE": "9999",
     "handle_abend": "CANCEL"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:264-266",
    "app/cbl/COACTVWC.cbl:610-616",
    "app/cbl/COACTVWC.cbl:916-936",
    "app/cpy/CSMSG02Y.cpy:21-29"
   ]
  },
  {
   "id": "send-map-clears-edited-details-on-validation-failure",
   "purpose": "On invalid account input, 1000-SEND-MAP rebuilds the shared map buffer before setting attributes and sending: edited detail fields disappear, the rejected account survives, and no files are read or changed, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-ACCT-ID": "00000000001",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "ENTER",
    "map": "CACTVWA",
    "fields": {
     "ACCTSID": "00000000000",
     "ADTOPEN": "1990-01-01",
     "ACRDLIM": "+999,999,999.99",
     "AEXPDT": "2099-12-31",
     "ACSHLIM": "+999,999,999.99",
     "AREISDT": "2000-01-01",
     "ACURBAL": "-999,999,999.99",
     "ACRCYCR": "+999,999,999.99",
     "AADDGRP": "EDITED0001",
     "ACRCYDB": "+999,999,999.99",
     "ACSTNUM": "999999999",
     "ACSTSSN": "999-99-9999  ",
     "ACSTDOB": "1900-01-01",
     "ACSTFCO": "999",
     "ACSFNAM": "EDITED                   ",
     "ACSMNAM": "EDITED                   ",
     "ACSLNAM": "EDITED                   ",
     "ACSADL1": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
     "ACSSTTE": "ZZ",
     "ACSADL2": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
     "ACSZIPC": "99999",
     "ACSCITY": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
     "ACSCTRY": "ZZZ",
     "ACSPHN1": "9999999999999",
     "ACSGOVT": "XXXXXXXXXXXXXXXXXXXX",
     "ACSPHN2": "9999999999999",
     "ACSEFTC": "XXXXXXXXXX",
     "ACSPFLG": "Y"
    }
   },
   "then": {
    "screen": {
     "map": "CACTVWA",
     "mapset": "COACTVW",
     "erase": true,
     "freekb": true,
     "fields": {
      "TRNNAME": "CAVW",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "CURDATE": "06/10/22",
      "PGMNAME": "COACTVWC",
      "TITLE02": "              CardDemo                  ",
      "CURTIME": "10:00:00",
      "ACCTSID": "00000000000",
      "ACSTTUS": "\u0000",
      "ADTOPEN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRDLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AEXPDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSHLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AREISDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACURBAL": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRCYCR": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "AADDGRP": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACRCYDB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTNUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTSSN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTDOB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSTFCO": "\u0000\u0000\u0000",
      "ACSFNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSMNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSLNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSADL1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSSTTE": "\u0000\u0000",
      "ACSADL2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSZIPC": "\u0000\u0000\u0000\u0000\u0000",
      "ACSCITY": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSCTRY": "\u0000\u0000\u0000",
      "ACSPHN1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSGOVT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSPHN2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSEFTC": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ACSPFLG": "\u0000",
      "INFOMSG": "Enter or update id of account to display     ",
      "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
     },
     "cursor": "ACCTSID",
     "attributes": {
      "ACCTSID": {
       "color": "RED",
       "attribute": "DFHBMFSE"
      },
      "INFOMSG": {
       "color": "NEUTRAL"
      }
     }
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CAVW",
     "length": 2000
    },
    "commarea": {
     "CDEMO-FROM-TRANID": "    ",
     "CDEMO-FROM-PROGRAM": "COACTVWC",
     "CDEMO-TO-TRANID": "    ",
     "CDEMO-TO-PROGRAM": "        ",
     "CDEMO-USER-ID": "USER0001",
     "CDEMO-USER-TYPE": " ",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CUST-ID": "000000123",
     "CDEMO-CUST-FNAME": "                         ",
     "CDEMO-CUST-MNAME": "                         ",
     "CDEMO-CUST-LNAME": "                         ",
     "CDEMO-ACCT-ID": "00000000000",
     "CDEMO-ACCT-STATUS": " ",
     "CDEMO-CARD-NUM": "4444333322221111",
     "CDEMO-LAST-MAP": "       ",
     "CDEMO-LAST-MAPSET": "       ",
     "CA-FROM-PROGRAM": "COMEN01C",
     "CA-FROM-TRANID": "CM00"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COACTVWC.cbl:268-292",
    "app/cbl/COACTVWC.cbl:361-367",
    "app/cbl/COACTVWC.cbl:394-406",
    "app/cbl/COACTVWC.cbl:416-426",
    "app/cbl/COACTVWC.cbl:431-453",
    "app/cbl/COACTVWC.cbl:460-535",
    "app/cbl/COACTVWC.cbl:541-590",
    "app/cbl/COACTVWC.cbl:596-616",
    "app/cbl/COACTVWC.cbl:622-679",
    "app/cpy/COCOM01Y.cpy:19-44",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy/CSSTRPFY.cpy:21-23",
    "app/cpy-bms/COACTVW.CPY:55-240",
    "app/cpy-bms/COACTVW.CPY:241-464"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COACTVWC/ (prompt, answer, log)"
  }
 ]
}
```