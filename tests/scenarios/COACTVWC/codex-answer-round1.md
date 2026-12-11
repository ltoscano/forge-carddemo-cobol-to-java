All scenarios are derived from source. `screen.fields` contains displayed cells: LOW-VALUES display as blanks after ERASE; the SSN output buffer retains LOW-VALUES in its twelfth byte. Unspecified fixture fields start as spaces or numeric zero; unmentioned commarea fields remain unchanged.

Except where explicitly overridden, pre-entry working storage has `CDEMO-FROM-PROGRAM` blank. This matters because lines 282–284 test working storage before copying the incoming commarea. The IBM copybooks `DFHAID` and `DFHBMSCA` are absent; attributes below use their source constant names.

Every successful map send uses CACTVWA/COACTVW, ERASE, FREEKB, and cursor ACCTSID. RETURN CAVW passes 2,000 bytes: the 160-byte CARDDEMO-COMMAREA, the 12-byte WS-THIS-PROGCOMMAREA, then 1,828 spaces. Dataset aliases are ACCTDAT = AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS, CUSTDAT = AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS, and CXACAIX = AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH.

```json
{
  "program": "COACTVWC",
  "scenarios": [
    {
      "id": "first-entry-without-commarea",
      "purpose": "Initialize the application context and display the empty account-view screen without receiving input or reading files.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "00000000042"}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "           ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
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
        "data_changes": [],
        "output_contains": ["No RECEIVE MAP or file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:268-300",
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
      "id": "entered-context-does-not-look-up-passed-account",
      "purpose": "An incoming ENTER context displays an empty screen while preserving the passed identifiers, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COMEN01C",
          "CDEMO-FROM-TRANID": "CM00",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CA-FROM-PROGRAM": "CALLER01",
          "CA-FROM-TRANID": "ABCD"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-FROM-TRANID": "CM00",
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-USER-ID": "USER0001",
            "CDEMO-USER-TYPE": "A",
            "CDEMO-ACCT-ID": "00000000042",
            "CDEMO-CUST-ID": "000000007",
            "CDEMO-CARD-NUM": "4000000000000042",
            "CA-FROM-PROGRAM": "CALLER01",
            "CA-FROM-TRANID": "ABCD"
          }
        }
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "           ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A",
          "CA-FROM-PROGRAM": "CALLER01",
          "CA-FROM-TRANID": "ABCD"
        },
        "data_changes": [],
        "output_contains": ["No RECEIVE MAP or file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:282-293",
        "app/cbl/COACTVWC.cbl:353-360",
        "app/cbl/COACTVWC.cbl:460-535",
        "app/cbl/COACTVWC.cbl:577-590",
        "app/cbl/COACTVWC.cbl:394-406"
      ]
    },
    {
      "id": "pre-copy-menu-context-resets-incoming-commarea",
      "purpose": "The reset decision uses pre-copy working storage and can discard a supplied REENTER commarea, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "CALLER01",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-ACCT-ID": "00000000042",
          "CA-FROM-PROGRAM": "CALLER01",
          "CA-FROM-TRANID": "ABCD"
        },
        "platform": {
          "working_storage_before_entry": {
            "CDEMO-FROM-PROGRAM": "COMEN01C",
            "CDEMO-PGM-CONTEXT": "0"
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "00000000042"}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "           ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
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
        "data_changes": [],
        "output_contains": ["No RECEIVE MAP or file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:268-293",
        "app/cbl/COACTVWC.cbl:353-360",
        "app/cbl/COACTVWC.cbl:460-469",
        "app/cbl/COACTVWC.cbl:577-590",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "unexpected-program-context",
      "purpose": "An incoming context other than zero or one sends plain text and returns without scheduling CAVW.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "2"}
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {}},
      "then": {
        "messages": [
          {
            "kind": "SEND TEXT",
            "length": 75,
            "body": "UNEXPECTED DATA SCENARIO                                                   ",
            "erase": true,
            "freekb": true
          }
        ],
        "transfer": {"kind": "RETURN"},
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:323-382",
        "app/cbl/COACTVWC.cbl:877-886",
        "app/cpy/COCOM01Y.cpy:29-31"
      ]
    },
    {
      "id": "pf3-defaults-to-main-menu",
      "purpose": "PF3 exits before context validation or map reception and defaults both destination fields to the main menu.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-FROM-TRANID": "    ",
          "CDEMO-PGM-CONTEXT": "2",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        }
      },
      "when": {
        "aid": "PF3",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "INVALID1234"}
      },
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C", "length": 160},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-TO-TRANID": "CM00",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-FROM-TRANID": "CAVW",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CDEMO-LAST-MAPSET": "COACTVW",
          "CDEMO-LAST-MAP": "CACTVWA"
        },
        "data_changes": [],
        "output_contains": [
          "No RECEIVE MAP, SEND MAP, file READ, or RETURN CAVW is issued.",
          "XCTL passes CARDDEMO-COMMAREA only."
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:307-352",
        "app/cbl/COACTVWC.cbl:143-150",
        "app/cbl/COACTVWC.cbl:168-175",
        "app/cpy/CSSTRPFY.cpy:34-35",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "pf15-exits-to-remembered-caller",
      "purpose": "PF15 is mapped to PF3 and transfers to the caller carried in CDEMO-FROM fields, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "CALLER01",
          "CDEMO-FROM-TRANID": "ABCD",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-ACCT-ID": "00000000042",
          "CA-FROM-PROGRAM": "OTHERPGM",
          "CA-FROM-TRANID": "WXYZ"
        }
      },
      "when": {"aid": "PF15", "map": "CACTVWA", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "CALLER01", "length": 160},
        "commarea": {
          "CDEMO-TO-PROGRAM": "CALLER01",
          "CDEMO-TO-TRANID": "ABCD",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-FROM-TRANID": "CAVW",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-LAST-MAPSET": "COACTVW",
          "CDEMO-LAST-MAP": "CACTVWA"
        },
        "data_changes": [],
        "output_contains": [
          "No RECEIVE MAP, SEND MAP, file READ, or RETURN CAVW is issued.",
          "CA-FROM-PROGRAM and CA-FROM-TRANID are not included in the XCTL commarea."
        ]
      },
      "evidence": [
        "app/cpy/CSSTRPFY.cpy:58-59",
        "app/cbl/COACTVWC.cbl:299-352",
        "app/cbl/COACTVWC.cbl:213-216"
      ]
    },
    {
      "id": "pf3-defaults-only-blank-transaction",
      "purpose": "The destination transaction defaults independently of a nonblank caller program.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "CALLER01",
          "CDEMO-FROM-TRANID": "\u0000\u0000\u0000\u0000",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {"aid": "PF3", "map": "CACTVWA", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "CALLER01", "length": 160},
        "commarea": {
          "CDEMO-TO-PROGRAM": "CALLER01",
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
      "evidence": ["app/cbl/COACTVWC.cbl:324-352"]
    },
    {
      "id": "pf3-defaults-only-blank-program",
      "purpose": "The destination program defaults independently of a nonblank caller transaction.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "CDEMO-FROM-TRANID": "ABCD",
          "CDEMO-PGM-CONTEXT": "1"
        }
      },
      "when": {"aid": "PF3", "map": "CACTVWA", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COMEN01C", "length": 160},
        "commarea": {
          "CDEMO-TO-PROGRAM": "COMEN01C",
          "CDEMO-TO-TRANID": "ABCD",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-FROM-TRANID": "CAVW",
          "CDEMO-USER-TYPE": "U",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAPSET": "COACTVW",
          "CDEMO-LAST-MAP": "CACTVWA"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTVWC.cbl:324-352"]
    },
    {
      "id": "blank-account-overwrites-required-message",
      "purpose": "Blank input shows No input received instead of Account number not provided and clears previous details, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "previous_screen": {
          "ACCTSID": "00000000042",
          "ACSFNAM": "PREVIOUS CUSTOMER        ",
          "ACURBAL": "+      1,234.56"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "           "}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "*          ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "No input received                                                             "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": [],
        "output_contains": ["No file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:361-367",
        "app/cbl/COACTVWC.cbl:628-642",
        "app/cbl/COACTVWC.cbl:649-661",
        "app/cbl/COACTVWC.cbl:431-432",
        "app/cbl/COACTVWC.cbl:460-535",
        "app/cbl/COACTVWC.cbl:541-590",
        "app/cpy-bms/COACTVW.CPY:458-464"
      ]
    },
    {
      "id": "asterisk-account-is-missing-input",
      "purpose": "An asterisk padded to eleven cells is treated as missing input, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000042"},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "*          "}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "*          ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "No input received                                                             "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": ["No file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:628-642",
        "app/cbl/COACTVWC.cbl:649-661",
        "app/cbl/COACTVWC.cbl:561-565",
        "app/cbl/COACTVWC.cbl:361-367"
      ]
    },
    {
      "id": "zero-account-is-invalid",
      "purpose": "Eleven zero digits produce the actual Account Filter validation message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000042"},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "00000000000"}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000000",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": ["No file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:666-676",
        "app/cbl/COACTVWC.cbl:361-367",
        "app/cbl/COACTVWC.cbl:460-535",
        "app/cbl/COACTVWC.cbl:541-590"
      ]
    },
    {
      "id": "short-account-with-trailing-spaces-is-invalid",
      "purpose": "A received two-digit value padded with spaces is rejected rather than converted to an eleven-digit account.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "42         "}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "42         ",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": ["No file READ is issued."]
      },
      "evidence": [
        "app/cpy-bms/COACTVW.CPY:55-60",
        "app/cbl/COACTVWC.cbl:628-637",
        "app/cbl/COACTVWC.cbl:666-676",
        "app/cbl/COACTVWC.cbl:361-367"
      ]
    },
    {
      "id": "unsupported-pf1-becomes-enter",
      "purpose": "PF1 processes the received account as ENTER and shows the account validation error, with no invalid-key message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF1",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "12345A78901"}
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "12345A78901",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": ["RECEIVE MAP(CACTVWA) MAPSET(COACTVW)", "No file READ is issued."]
      },
      "evidence": [
        "app/cpy/CSSTRPFY.cpy:30-31",
        "app/cbl/COACTVWC.cbl:306-314",
        "app/cbl/COACTVWC.cbl:361-367",
        "app/cbl/COACTVWC.cbl:610-616",
        "app/cbl/COACTVWC.cbl:666-676",
        "app/cpy/CSMSG01Y.cpy:20-21"
      ]
    },
    {
      "id": "display-account-and-associated-customer",
      "purpose": "Read CXACAIX, ACCTDAT and CUSTDAT in order, display their data with source formatting and truncation, and ignore edits to detail fields.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-FNAME": "OLD NAME                 ",
          "CDEMO-ACCT-STATUS": "N",
          "CA-FROM-PROGRAM": "CALLER01",
          "CA-FROM-TRANID": "ABCD"
        },
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "key": "00000000042",
            "fields": {
              "ACCT-ID": "00000000042",
              "ACCT-ACTIVE-STATUS": "Y",
              "ACCT-CURR-BAL": "+0000001234.56",
              "ACCT-CREDIT-LIMIT": "+0000050000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+0000010000.00",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2030-01-02",
              "ACCT-REISSUE-DATE": "2022-03-04",
              "ACCT-CURR-CYC-CREDIT": "+0000000012.34",
              "ACCT-CURR-CYC-DEBIT": "-0000000056.78",
              "ACCT-ADDR-ZIP": "99999-9999",
              "ACCT-GROUP-ID": "GROUP00001"
            },
            "absent": false
          },
          {
            "store": "CUSTDAT",
            "key": "000000007",
            "fields": {
              "CUST-ID": "000000007",
              "CUST-FIRST-NAME": "RITA                     ",
              "CUST-MIDDLE-NAME": "MARIE                    ",
              "CUST-LAST-NAME": "ROSSI                    ",
              "CUST-ADDR-LINE-1": "123 MAIN STREET                                   ",
              "CUST-ADDR-LINE-2": "APT 4                                             ",
              "CUST-ADDR-LINE-3": "ROME                                              ",
              "CUST-ADDR-STATE-CD": "RM",
              "CUST-ADDR-COUNTRY-CD": "ITA",
              "CUST-ADDR-ZIP": "12345-6789",
              "CUST-PHONE-NUM-1": "123456789012345",
              "CUST-PHONE-NUM-2": "ABCDEFGHIJKLMNO",
              "CUST-SSN": "123456789",
              "CUST-GOVT-ISSUED-ID": "GOVT0000000000000001",
              "CUST-DOB-YYYY-MM-DD": "1980-02-03",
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
          "ACCTSID": "00000000042",
          "ACSFNAM": "EDITED NAME              ",
          "ACURBAL": "+    999,999.99"
        }
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": "Y",
            "ADTOPEN": "2020-01-02",
            "ACRDLIM": "+     50,000.00",
            "AEXPDT": "2030-01-02",
            "ACSHLIM": "+     10,000.00",
            "AREISDT": "2022-03-04",
            "ACURBAL": "+      1,234.56",
            "ACRCYCR": "+         12.34",
            "AADDGRP": "GROUP00001",
            "ACRCYDB": "-         56.78",
            "ACSTNUM": "000000007",
            "ACSTSSN": "123-45-6789 ",
            "ACSTDOB": "1980-02-03",
            "ACSTFCO": "007",
            "ACSFNAM": "RITA                     ",
            "ACSMNAM": "MARIE                    ",
            "ACSLNAM": "ROSSI                    ",
            "ACSADL1": "123 MAIN STREET                                   ",
            "ACSSTTE": "RM",
            "ACSADL2": "APT 4                                             ",
            "ACSZIPC": "12345",
            "ACSCITY": "ROME                                              ",
            "ACSCTRY": "ITA",
            "ACSPHN1": "1234567890123",
            "ACSGOVT": "GOVT0000000000000001",
            "ACSPHN2": "ABCDEFGHIJKLM",
            "ACSEFTC": "EFT0000001",
            "ACSPFLG": "Y",
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042",
          "CDEMO-CUST-FNAME": "OLD NAME                 ",
          "CDEMO-ACCT-STATUS": "N",
          "CA-FROM-PROGRAM": "CALLER01",
          "CA-FROM-TRANID": "ABCD"
        },
        "data_changes": [],
        "output_contains": [
          "READ CXACAIX KEY=00000000042 KEYLENGTH=11 LENGTH=50",
          "READ ACCTDAT KEY=00000000042 KEYLENGTH=11 LENGTH=300",
          "READ CUSTDAT KEY=000000007 KEYLENGTH=9 LENGTH=500"
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:361-373",
        "app/cbl/COACTVWC.cbl:628-637",
        "app/cbl/COACTVWC.cbl:666-680",
        "app/cbl/COACTVWC.cbl:687-714",
        "app/cbl/COACTVWC.cbl:727-740",
        "app/cbl/COACTVWC.cbl:776-788",
        "app/cbl/COACTVWC.cbl:825-838",
        "app/cbl/COACTVWC.cbl:471-535",
        "app/cpy/CVACT01Y.cpy:4-16",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVCUS01Y.cpy:4-22",
        "app/cpy-bms/COACTVW.CPY:302-452"
      ]
    },
    {
      "id": "monetary-display-zero-sign-and-overflow",
      "purpose": "Use the fixed sign and nine-integer-digit edited pictures, including discarded high digits, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "key": "00000000042",
            "fields": {
              "ACCT-ID": "00000000042",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CURR-BAL": "+0000000000.00",
              "ACCT-CREDIT-LIMIT": "+1234567890.12",
              "ACCT-CASH-CREDIT-LIMIT": "-0000000000.01",
              "ACCT-CURR-CYC-CREDIT": "+0000000000.01",
              "ACCT-CURR-CYC-DEBIT": "-1234567890.12"
            },
            "absent": false
          },
          {"store": "CUSTDAT", "key": "000000007", "fields": {}, "absent": true}
        ],
        "platform": {"CUSTDAT READ": {"RESP": 13, "RESP2": 0}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": "N",
            "ADTOPEN": "          ",
            "ACRDLIM": "+234,567,890.12",
            "AEXPDT": "          ",
            "ACSHLIM": "-           .01",
            "AREISDT": "          ",
            "ACURBAL": "+           .00",
            "ACRCYCR": "+           .01",
            "AADDGRP": "          ",
            "ACRCYDB": "-234,567,890.12",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "CustId:000000007 not found in customer master.Resp: 000000013  REAS:0000000   "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:471-491",
        "app/cbl/COACTVWC.cbl:839-856",
        "app/cpy/CVACT01Y.cpy:7-14",
        "app/cpy-bms/COACTVW.CPY:302-344"
      ]
    },
    {
      "id": "account-absent-from-cross-reference",
      "purpose": "Stop after CXACAIX NOTFND and display its 75-byte truncated message padded to 78 bytes, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000099",
          "CDEMO-CARD-NUM": "4000000000000099"
        },
        "data": [{"store": "CXACAIX", "key": "00000000042", "fields": {}, "absent": true}],
        "platform": {"CXACAIX READ": {"RESP": 13, "RESP2": 0}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account:00000000042 not found in Cross ref file.  Resp:000000013  Reas:0000   "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000099",
          "CDEMO-CARD-NUM": "4000000000000099"
        },
        "data_changes": [],
        "output_contains": [
          "READ CXACAIX KEY=00000000042 KEYLENGTH=11 LENGTH=50",
          "No ACCTDAT or CUSTDAT READ is issued."
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:687-699",
        "app/cbl/COACTVWC.cbl:727-758",
        "app/cbl/COACTVWC.cbl:117-118",
        "app/cbl/COACTVWC.cbl:532-534",
        "app/cbl/COACTVWC.cbl:557-559",
        "app/cpy-bms/COACTVW.CPY:464"
      ]
    },
    {
      "id": "cross-reference-read-error",
      "purpose": "A CXACAIX response other than NORMAL or NOTFND displays the constructed file error and prevents later reads.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "platform": {"CXACAIX READ": {"RESP": 19, "RESP2": 60}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "File Error: READ     on CXACAIX   returned RESP 000000019 ,RESP2 000000060    "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000042"},
        "data_changes": [],
        "output_contains": ["No ACCTDAT or CUSTDAT READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:40-43",
        "app/cbl/COACTVWC.cbl:86-105",
        "app/cbl/COACTVWC.cbl:687-699",
        "app/cbl/COACTVWC.cbl:759-769",
        "app/cbl/COACTVWC.cbl:532-534"
      ]
    },
    {
      "id": "missing-account-still-displays-found-customer",
      "purpose": "Continue from ACCTDAT NOTFND to CUSTDAT and display the customer, as the source does; account-detail fields are omitted because the failed-read buffer is platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {"store": "ACCTDAT", "key": "00000000042", "fields": {}, "absent": true},
          {
            "store": "CUSTDAT",
            "key": "000000007",
            "fields": {
              "CUST-ID": "000000007",
              "CUST-FIRST-NAME": "RITA                     ",
              "CUST-SSN": "123456789",
              "CUST-FICO-CREDIT-SCORE": "700"
            },
            "absent": false
          }
        ],
        "platform": {"ACCTDAT READ": {"RESP": 13, "RESP2": 0}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTNUM": "000000007",
            "ACSTSSN": "123-45-6789 ",
            "ACSTDOB": "          ",
            "ACSTFCO": "700",
            "ACSFNAM": "RITA                     ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account:00000000042 not found in Acct Master file.Resp:000000013  Reas:0000   "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": [],
        "output_contains": [
          "READ CXACAIX KEY=00000000042 KEYLENGTH=11 LENGTH=50",
          "READ ACCTDAT KEY=00000000042 KEYLENGTH=11 LENGTH=300",
          "READ CUSTDAT KEY=000000007 KEYLENGTH=9 LENGTH=500"
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:701-714",
        "app/cbl/COACTVWC.cbl:789-807",
        "app/cbl/COACTVWC.cbl:825-838",
        "app/cbl/COACTVWC.cbl:471-523",
        "app/cbl/COACTVWC.cbl:131-134"
      ]
    },
    {
      "id": "account-read-error-survives-customer-not-found",
      "purpose": "Continue after an ACCTDAT read error; a later CUSTDAT NOTFND preserves the first error message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {"store": "CUSTDAT", "key": "000000007", "fields": {}, "absent": true}
        ],
        "platform": {
          "ACCTDAT READ": {"RESP": 19, "RESP2": 60},
          "CUSTDAT READ": {"RESP": 13, "RESP2": 0}
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "File Error: READ     on ACCTDAT   returned RESP 000000019 ,RESP2 000000060    "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": [],
        "output_contains": ["CUSTDAT is read after the failed ACCTDAT read."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:701-714",
        "app/cbl/COACTVWC.cbl:809-819",
        "app/cbl/COACTVWC.cbl:839-857",
        "app/cbl/COACTVWC.cbl:471-493",
        "app/cbl/COACTVWC.cbl:86-105"
      ]
    },
    {
      "id": "customer-not-found-keeps-account-details",
      "purpose": "CUSTDAT NOTFND leaves account details visible and leaves ACCTSID at its default color, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "key": "00000000042",
            "fields": {
              "ACCT-ID": "00000000042",
              "ACCT-ACTIVE-STATUS": "Y",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2030-01-02",
              "ACCT-REISSUE-DATE": "2022-03-04",
              "ACCT-GROUP-ID": "GROUP00001"
            },
            "absent": false
          },
          {"store": "CUSTDAT", "key": "000000007", "fields": {}, "absent": true}
        ],
        "platform": {"CUSTDAT READ": {"RESP": 13, "RESP2": 0}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": "Y",
            "ADTOPEN": "2020-01-02",
            "ACRDLIM": "+           .00",
            "AEXPDT": "2030-01-02",
            "ACSHLIM": "+           .00",
            "AREISDT": "2022-03-04",
            "ACURBAL": "+           .00",
            "ACRCYCR": "+           .00",
            "AADDGRP": "GROUP00001",
            "ACRCYDB": "+           .00",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "CustId:000000007 not found in customer master.Resp: 000000013  REAS:0000000   "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:737-740",
        "app/cbl/COACTVWC.cbl:786-788",
        "app/cbl/COACTVWC.cbl:839-857",
        "app/cbl/COACTVWC.cbl:471-523",
        "app/cbl/COACTVWC.cbl:555-565",
        "app/cpy-bms/COACTVW.CPY:302-344"
      ]
    },
    {
      "id": "customer-read-error-keeps-account-details",
      "purpose": "A CUSTDAT response other than NORMAL or NOTFND displays its file error while retaining account details.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {
            "store": "ACCTDAT",
            "key": "00000000042",
            "fields": {"ACCT-ID": "00000000042", "ACCT-ACTIVE-STATUS": "Y"},
            "absent": false
          }
        ],
        "platform": {"CUSTDAT READ": {"RESP": 19, "RESP2": 60}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": "Y",
            "ADTOPEN": "          ",
            "ACRDLIM": "+           .00",
            "AEXPDT": "          ",
            "ACSHLIM": "+           .00",
            "AREISDT": "          ",
            "ACURBAL": "+           .00",
            "ACRCYCR": "+           .00",
            "AADDGRP": "          ",
            "ACRCYDB": "+           .00",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "File Error: READ     on CUSTDAT   returned RESP 000000019 ,RESP2 000000060    "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHDFCOL"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:86-105",
        "app/cbl/COACTVWC.cbl:858-868",
        "app/cbl/COACTVWC.cbl:471-523",
        "app/cbl/COACTVWC.cbl:555-565"
      ]
    },
    {
      "id": "customer-read-error-overwrites-account-not-found",
      "purpose": "A later CUSTDAT OTHER response overwrites an earlier ACCTDAT NOTFND message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "data": [
          {
            "store": "CXACAIX",
            "key": "00000000042",
            "fields": {
              "XREF-ACCT-ID": "00000000042",
              "XREF-CUST-ID": "000000007",
              "XREF-CARD-NUM": "4000000000000042"
            },
            "absent": false
          },
          {"store": "ACCTDAT", "key": "00000000042", "fields": {}, "absent": true}
        ],
        "platform": {
          "ACCTDAT READ": {"RESP": 13, "RESP2": 0},
          "CUSTDAT READ": {"RESP": 19, "RESP2": 60}
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {"ACCTSID": "00000000042"}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000042",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "File Error: READ     on CUSTDAT   returned RESP 000000019 ,RESP2 000000060    "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000042",
          "CDEMO-CUST-ID": "000000007",
          "CDEMO-CARD-NUM": "4000000000000042"
        },
        "data_changes": [],
        "output_contains": ["CUSTDAT is read after ACCTDAT returns NOTFND."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:701-714",
        "app/cbl/COACTVWC.cbl:789-807",
        "app/cbl/COACTVWC.cbl:858-868",
        "app/cbl/COACTVWC.cbl:471-493",
        "app/cbl/COACTVWC.cbl:557-559"
      ]
    },
    {
      "id": "receive-map-error-response-is-ignored",
      "purpose": "A nonnormal RECEIVE response does not select an error path; validation uses the supplied receive buffer, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "platform": {
          "RECEIVE CACTVWA": {
            "RESP": 36,
            "RESP2": 0,
            "buffer_after_command": {"ACCTSID": "00000000000"}
          }
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTVWA",
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000000",
            "ACSTTUS": " ",
            "ADTOPEN": "          ",
            "ACRDLIM": "               ",
            "AEXPDT": "          ",
            "ACSHLIM": "               ",
            "AREISDT": "          ",
            "ACURBAL": "               ",
            "ACRCYCR": "               ",
            "AADDGRP": "          ",
            "ACRCYDB": "               ",
            "ACSTNUM": "         ",
            "ACSTSSN": "            ",
            "ACSTDOB": "          ",
            "ACSTFCO": "   ",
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
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {"attribute": "DFHBMFSE", "color": "DFHRED"},
            "INFOMSG": {"color": "DFHNEUTR"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": ["No file READ is issued."]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:596-616",
        "app/cbl/COACTVWC.cbl:624-637",
        "app/cbl/COACTVWC.cbl:666-676",
        "app/cbl/COACTVWC.cbl:361-367"
      ]
    },
    {
      "id": "send-map-error-response-is-ignored",
      "purpose": "A nonnormal SEND MAP response still returns CAVW with REENTER context; delivered screen contents are omitted because the platform determines them.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "platform": {"SEND CACTVWA": {"RESP": 16}},
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {"ACCTSID": "00000000000"}
      },
      "then": {
        "transfer": {"kind": "RETURN", "transid": "CAVW", "length": 2000},
        "commarea": {"CDEMO-PGM-CONTEXT": "1", "CDEMO-ACCT-ID": "00000000000"},
        "data_changes": [],
        "output_contains": [
          "SEND MAP(CACTVWA) MAPSET(COACTVW) is attempted with CURSOR, ERASE and FREEKB.",
          "The SEND buffer ERRMSG is Account Filter must  be a non-zero 11 digit number                            ",
          "No retry, SEND TEXT, or file READ is issued."
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:666-676",
        "app/cbl/COACTVWC.cbl:532-534",
        "app/cbl/COACTVWC.cbl:577-590",
        "app/cbl/COACTVWC.cbl:361-367",
        "app/cbl/COACTVWC.cbl:394-406"
      ]
    },
    {
      "id": "platform-abend-sends-blank-abend-message",
      "purpose": "Handle a platform abend using the initially space-filled ABEND-MSG, which does not trigger the LOW-VALUES fallback, as the source does; platform diagnostics are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-PGM-CONTEXT": "1"},
        "platform": {
          "RECEIVE CACTVWA": {"abend": "ASRA"},
          "ABEND-ROUTINE SEND": {"completes": true}
        }
      },
      "when": {"aid": "ENTER", "map": "CACTVWA", "fields": {}},
      "then": {
        "messages": [
          {
            "kind": "SEND",
            "from": "ABEND-DATA",
            "length": 134,
            "nohandle": true,
            "fields": {
              "ABEND-CODE": "    ",
              "ABEND-CULPRIT": "COACTVWC",
              "ABEND-REASON": "                                                  ",
              "ABEND-MSG": "                                                                        "
            }
          }
        ],
        "exit": {"abend": "9999"},
        "data_changes": [],
        "output_contains": [
          "HANDLE ABEND CANCEL is issued before ABEND ABCODE(9999).",
          "No RETURN CAVW is issued."
        ]
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:264-266",
        "app/cbl/COACTVWC.cbl:610-616",
        "app/cbl/COACTVWC.cbl:916-936",
        "app/cpy/CSMSG02Y.cpy:21-29"
      ]
    }
  ]
}
```

0000-MAIN, app/cbl/COACTVWC.cbl:385-391 — defensive post-EVALUATE error handling is bypassed by the preceding GO TO COMMON-RETURN, XCTL, or plain RETURN paths.

0000-MAIN-EXIT, app/cbl/COACTVWC.cbl:408-413 — both identically named exit paragraphs follow the terminating COMMON-RETURN command and have no reachable invocation.

9000-READ-ACCT, app/cbl/COACTVWC.cbl:704-705 and 713-714 — these early-exit conditions test message literals that the read-error branches never set; the reachable continuation behavior is covered.

SEND-PLAIN-TEXT-EXIT, app/cbl/COACTVWC.cbl:888-890 — the preceding CICS RETURN terminates the task before this exit paragraph.

SEND-LONG-TEXT and SEND-LONG-TEXT-EXIT, app/cbl/COACTVWC.cbl:896-909 — every PERFORM of this debugging path is commented out.

ABEND-ROUTINE, app/cbl/COACTVWC.cbl:918-919 — the LOW-VALUES fallback cannot be reached through source-controlled inputs: ABEND-MSG starts as spaces and no reachable statement sets it to LOW-VALUES.