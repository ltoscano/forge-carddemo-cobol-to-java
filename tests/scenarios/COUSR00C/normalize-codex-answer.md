All conditions can be expressed with the allowed keys; no `platform` entries are needed. No files were modified.

```json
{
 "program": "COUSR00C",
 "scenarios": [
  {
   "id": "entry-without-commarea",
   "purpose": "A zero-length commarea transfers to sign-on; unspecified uninitialized commarea values are omitted because the source does not determine them.",
   "label": "not verified by execution",
   "given": {
    "commarea": null
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {}
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COSGN00C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COSGN00C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "SEND",
      "count": 0
     },
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:100-112",
    "app/cbl/COUSR00C.cbl:506-517",
    "app/cpy/COCOM01Y.cpy:19-31"
   ]
  },
  {
   "id": "first-entry-displays-ten-and-probes-eleventh",
   "purpose": "First entry ignores terminal fields, displays ten records, retains an eleventh only as look-ahead, and sends twice as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"0","CDEMO-FROM-PROGRAM":"COADM01C","CDEMO-CU00-PAGE-NUM":"00000009","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"A"}},{"store":"USRSEC","key":"USER0002","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0003","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0004","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0005","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0006","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0007","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0008","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0009","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0010","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0011","fields":{"SEC-USR-FNAME":"LOOKAHEAD-ONLY-RECORD","SEC-USR-TYPE":"A"}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"A"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011","SEC-USR-FNAME":"LOOKAHEAD-ONLY-RECORD","SEC-USR-TYPE":"A"}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "IGNORED ",
     "SEL0001": "D"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "mapset": "COUSR00",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0001",
      "FNAME01": "ABCDEFGHIJKLMNOPQRST",
      "LNAME01": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE01": "A",
      "USRID02": "USER0002",
      "FNAME02": "ABCDEFGHIJKLMNOPQRST",
      "LNAME02": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE02": "U",
      "USRID03": "USER0003",
      "FNAME03": "ABCDEFGHIJKLMNOPQRST",
      "LNAME03": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE03": "U",
      "USRID04": "USER0004",
      "FNAME04": "ABCDEFGHIJKLMNOPQRST",
      "LNAME04": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE04": "U",
      "USRID05": "USER0005",
      "FNAME05": "ABCDEFGHIJKLMNOPQRST",
      "LNAME05": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE05": "U",
      "USRID06": "USER0006",
      "FNAME06": "ABCDEFGHIJKLMNOPQRST",
      "LNAME06": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE06": "U",
      "USRID07": "USER0007",
      "FNAME07": "ABCDEFGHIJKLMNOPQRST",
      "LNAME07": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE07": "U",
      "USRID08": "USER0008",
      "FNAME08": "ABCDEFGHIJKLMNOPQRST",
      "LNAME08": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE08": "U",
      "USRID09": "USER0009",
      "FNAME09": "ABCDEFGHIJKLMNOPQRST",
      "LNAME09": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE09": "U",
      "USRID10": "USER0010",
      "FNAME10": "ABCDEFGHIJKLMNOPQRST",
      "LNAME10": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE10": "U",
      "ERRMSG": "                                                                              "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "RECEIVE",
      "count": 0
     },
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "RIDFLD_hex": "0000000000000000",
      "KEYLENGTH": 8
     },
     {
      "command": "READNEXT",
      "count": 11,
      "LENGTH": 80,
      "KEYLENGTH": 8
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:110-144",
    "app/cbl/COUSR00C.cbl:182-232",
    "app/cbl/COUSR00C.cbl:282-331",
    "app/cbl/COUSR00C.cbl:384-441",
    "app/cbl/COUSR00C.cbl:446-501",
    "app/cbl/COUSR00C.cbl:522-581",
    "app/cpy/CSUSR01Y.cpy:17-23",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy-bms/COUSR00.CPY:17-78"
   ]
  },
  {
   "id": "first-entry-inherited-pf8-skips-first-record",
   "purpose": "First entry processes ENTER logic even with PF8, but the inherited AID causes an extra discarded READNEXT, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"0","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{"SEC-USR-TYPE":"U"}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0002",
      "UTYPE01": "U",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 3
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0002",
     "CDEMO-CU00-USRID-LAST": "OLDLAST ",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "RECEIVE",
      "count": 0
     },
     {
      "command": "READNEXT",
      "count": 3
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:115-119",
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:288-329",
    "app/cbl/COUSR00C.cbl:387-392",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "enter-found-short-page-clears-old-rows",
   "purpose": "A successful search resets pagination and selection, clears old row data, but leaves the last-user marker stale on a short page, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000007","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y","CDEMO-CU00-USR-SEL-FLG":"D","CDEMO-CU00-USR-SELECTED":"OLDUSER "},"data":[{"store":"USRSEC","key":"USER0005","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "USER0005",
     "PAGENUM": "00000007",
     "USRID10": "OLD00010",
     "FNAME10": "ABCDEFGHIJKLMNOPQRST",
     "LNAME10": "ZYXWVUTSRQPONMLKJIHG",
     "UTYPE10": "A"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0005",
      "FNAME01": "ABCDEFGHIJKLMNOPQRST",
      "LNAME01": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE01": "U",
      "USRID10": "        ",
      "FNAME10": "                    ",
      "LNAME10": "                    ",
      "UTYPE10": " ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0005",
     "CDEMO-CU00-USRID-LAST": "OLDLAST ",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "RIDFLD": "USER0005",
      "KEYLENGTH": 8
     },
     {
      "command": "READNEXT",
      "count": 2
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "USRIDIN": "USER0005"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:182-232",
    "app/cbl/COUSR00C.cbl:292-329",
    "app/cbl/COUSR00C.cbl:387-438",
    "app/cbl/COUSR00C.cbl:446-498",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "enter-exactly-ten-records",
   "purpose": "An ENDFILE look-ahead after ten records leaves page 1 full and next-page N, and sends the bottom message twice.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READNEXT","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READNEXT","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READNEXT","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READNEXT","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READNEXT","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READNEXT","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READNEXT","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READNEXT","resource":"USRSEC","occurrence":11,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000009"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0001",
      "USRID02": "USER0002",
      "USRID03": "USER0003",
      "USRID04": "USER0004",
      "USRID05": "USER0005",
      "USRID06": "USER0006",
      "USRID07": "USER0007",
      "USRID08": "USER0008",
      "USRID09": "USER0009",
      "USRID10": "USER0010",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READNEXT",
      "count": 11
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000009"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:300-329",
    "app/cbl/COUSR00C.cbl:384-438",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "enter-startbr-not-found",
   "purpose": "STARTBR NOTFND shows the top message, preserves received rows and markers, ends the browse, and displays page zero, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000007","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"ZZZZZZZZ","absent":true}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NOTFND","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "ZZZZZZZZ",
     "PAGENUM": "00000007",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000000",
      "USRIDIN": "        ",
      "USRID01": "OLD00001",
      "ERRMSG": "You are at the top of the page...                                             "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000000",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READNEXT",
      "count": 0
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "USRIDIN": "ZZZZZZZZ"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:286-329",
    "app/cbl/COUSR00C.cbl:600-606"
   ]
  },
  {
   "id": "enter-startbr-error",
   "purpose": "A STARTBR error preserves the search and displayed page although the commarea page has reset to zero; diagnostic numeric formatting is platform-dependent and omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000007","CDEMO-CU00-NEXT-PAGE-FLG":"Y","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST "},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "USER0005",
     "PAGENUM": "00000007",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "USRIDIN": "USER0005",
      "PAGENUM": "00000007",
      "USRID01": "OLD00001",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000000",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READNEXT",
      "count": 0
     },
     {
      "command": "ENDBR",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:100-114",
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:284-286",
    "app/cbl/COUSR00C.cbl:607-613"
   ]
  },
  {
   "id": "enter-readnext-endfile-before-any-record",
   "purpose": "NORMAL STARTBR followed by immediate ENDFILE clears old rows, keeps old first/last markers, and returns page zero.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y","CDEMO-CU00-USR-SEL-FLG":"U","CDEMO-CU00-USR-SELECTED":"OLDUSER "},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
     "PAGENUM": "00000007",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000000",
      "USRIDIN": "        ",
      "USRID01": "        ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000000",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "RIDFLD_hex": "0000000000000000"
     },
     {
      "command": "READNEXT",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:182-232",
    "app/cbl/COUSR00C.cbl:292-329",
    "app/cbl/COUSR00C.cbl:446-501",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "invalid-selection-still-browses",
   "purpose": "An invalid selection does not set the error flag; a successful full-page browse preserves its validation message and selection, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}},{"store":"USRSEC","key":"USER0011","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READNEXT","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READNEXT","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READNEXT","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READNEXT","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READNEXT","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READNEXT","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READNEXT","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READNEXT","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011"}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "X",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "SEL0001": "X",
      "USRID01": "USER0001",
      "USRID02": "USER0002",
      "USRID03": "USER0003",
      "USRID04": "USER0004",
      "USRID05": "USER0005",
      "USRID06": "USER0006",
      "USRID07": "USER0007",
      "USRID08": "USER0008",
      "USRID09": "USER0009",
      "USRID10": "USER0010",
      "ERRMSG": "Invalid selection. Valid values are U and D                                   "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010",
     "CDEMO-CU00-USR-SEL-FLG": "X",
     "CDEMO-CU00-USR-SELECTED": "OLD00001"
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:151-154",
    "app/cbl/COUSR00C.cbl:187-232",
    "app/cbl/COUSR00C.cbl:292-329",
    "app/cbl/COUSR00C.cbl:446-501"
   ]
  },
  {
   "id": "browse-end-overwrites-invalid-selection-message",
   "purpose": "ENDFILE overwrites the invalid-selection message before any SEND, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "X",
     "USRID01": "OLD00001",
     "PAGENUM": "00000007"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "SEL0001": "X",
      "USRID01": "USER0001",
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USR-SEL-FLG": "X",
     "CDEMO-CU00-USR-SELECTED": "OLD00001"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "ERRMSG": "You have reached the bottom of the page...                                    "
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:210-228",
    "app/cbl/COUSR00C.cbl:300-329",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "first-selection-with-blank-id-shadows-later-valid-selection",
   "purpose": "A first selected row with a blank user ID prevents later selected rows from being considered and falls through to browsing, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "U",
     "USRID01": "        ",
     "SEL0002": "D",
     "USRID02": "USER0002"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "SEL0001": "U",
      "SEL0002": "D",
      "USRID01": "USER0001",
      "USRID02": "        ",
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USR-SEL-FLG": "U",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": []
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:151-188",
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:292-329"
   ]
  },
  {
   "id": "row-one-uppercase-update-wins-over-later-delete",
   "purpose": "The earliest selected row wins; update transfers without checking record existence or user type, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-USER-TYPE": "U",
     "CDEMO-CU00-PAGE-NUM": "00000004",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    },
    "data": [
     {
      "store": "USRSEC",
      "key": "MISS0001",
      "absent": true
     }
    ]
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "U",
     "USRID01": "MISS0001",
     "SEL0002": "D",
     "USRID02": "ROW00002",
     "USRIDIN": "SEARCH  "
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR02C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR02C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "U",
     "CDEMO-CU00-USR-SELECTED": "MISS0001"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:151-157",
    "app/cbl/COUSR00C.cbl:187-199",
    "app/cpy/COCOM01Y.cpy:21-31"
   ]
  },
  {
   "id": "row-two-lowercase-update",
   "purpose": "Lowercase u selects row two and is passed unchanged to COUSR02C.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "\u0000",
     "SEL0002": "u",
     "USRID02": "ROW00002"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR02C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR02C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "u",
     "CDEMO-CU00-USR-SELECTED": "ROW00002"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:152-157",
    "app/cbl/COUSR00C.cbl:187-199"
   ]
  },
  {
   "id": "row-three-uppercase-delete",
   "purpose": "Uppercase D selects row three and transfers to COUSR03C without deleting locally.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0003": "D",
     "USRID03": "ROW00003"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR03C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "D",
     "CDEMO-CU00-USR-SELECTED": "ROW00003"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:158-160",
    "app/cbl/COUSR00C.cbl:200-209"
   ]
  },
  {
   "id": "row-four-lowercase-delete",
   "purpose": "Lowercase d selects row four and is passed unchanged to COUSR03C.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0004": "d",
     "USRID04": "ROW00004"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR03C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "d",
     "CDEMO-CU00-USR-SELECTED": "ROW00004"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:161-163",
    "app/cbl/COUSR00C.cbl:200-209"
   ]
  },
  {
   "id": "row-five-update",
   "purpose": "Row five supplies its own user ID to the update transfer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0005": "U",
     "USRID05": "ROW00005"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR02C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR02C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "U",
     "CDEMO-CU00-USR-SELECTED": "ROW00005"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:164-166",
    "app/cbl/COUSR00C.cbl:190-199"
   ]
  },
  {
   "id": "row-six-delete",
   "purpose": "Row six supplies its own user ID to the delete transfer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0006": "D",
     "USRID06": "ROW00006"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR03C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "D",
     "CDEMO-CU00-USR-SELECTED": "ROW00006"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:167-169",
    "app/cbl/COUSR00C.cbl:200-209"
   ]
  },
  {
   "id": "row-seven-update",
   "purpose": "Row seven supplies its own user ID to the update transfer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0007": "u",
     "USRID07": "ROW00007"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR02C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR02C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "u",
     "CDEMO-CU00-USR-SELECTED": "ROW00007"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:170-172",
    "app/cbl/COUSR00C.cbl:190-199"
   ]
  },
  {
   "id": "row-eight-delete",
   "purpose": "Row eight supplies its own user ID to the delete transfer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0008": "d",
     "USRID08": "ROW00008"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR03C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "d",
     "CDEMO-CU00-USR-SELECTED": "ROW00008"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:173-175",
    "app/cbl/COUSR00C.cbl:200-209"
   ]
  },
  {
   "id": "row-nine-update",
   "purpose": "Row nine supplies its own user ID to the update transfer.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0009": "U",
     "USRID09": "ROW00009"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR02C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR02C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "U",
     "CDEMO-CU00-USR-SELECTED": "ROW00009"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:176-178",
    "app/cbl/COUSR00C.cbl:190-199"
   ]
  },
  {
   "id": "row-ten-delete",
   "purpose": "The tenth selection field is recognized and supplies row ten's ID to COUSR03C.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    }
   },
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "SEL0010": "D",
     "USRID10": "ROW00010"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COUSR03C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0",
     "CDEMO-CU00-USR-SEL-FLG": "D",
     "CDEMO-CU00-USR-SELECTED": "ROW00010"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:179-181",
    "app/cbl/COUSR00C.cbl:200-209"
   ]
  },
  {
   "id": "pf3-returns-to-admin",
   "purpose": "PF3 overrides the destination with COADM01C and transfers without processing selections.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-TO-PROGRAM": "COUSR03C",
     "CDEMO-TO-TRANID": "KEEP",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USR-SEL-FLG": "u",
     "CDEMO-CU00-USR-SELECTED": "OLDUSER "
    }
   },
   "when": {
    "aid": "PF3",
    "map": "COUSR0A",
    "fields": {
     "SEL0001": "D",
     "USRID01": "USER0001"
    }
   },
   "then": {
    "transfer": {
     "kind": "XCTL",
     "program": "COADM01C"
    },
    "commarea": {
     "CDEMO-TO-PROGRAM": "COADM01C",
     "CDEMO-FROM-TRANID": "CU00",
     "CDEMO-FROM-PROGRAM": "COUSR00C",
     "CDEMO-PGM-CONTEXT": "0"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     },
     {
      "command": "SEND",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:114-127",
    "app/cbl/COUSR00C.cbl:506-517"
   ]
  },
  {
   "id": "unsupported-pf1",
   "purpose": "An unsupported key sends the common invalid-key message and leaves commarea paging and selection state unchanged.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000004",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USR-SEL-FLG": "D",
     "CDEMO-CU00-USR-SELECTED": "OLDUSER "
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF1",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "KEEP    ",
     "USRID01": "USER0001",
     "SEL0001": "U",
     "PAGENUM": "00000004"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "USRIDIN": "KEEP    ",
      "USRID01": "USER0001",
      "SEL0001": "U",
      "PAGENUM": "00000004",
      "ERRMSG": "Invalid key pressed. Please see below...                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000004",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USR-SEL-FLG": "D",
     "CDEMO-CU00-USR-SELECTED": "OLDUSER "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:100-144",
    "app/cbl/COUSR00C.cbl:522-544",
    "app/cpy/CSMSG01Y.cpy:20-21",
    "app/cpy-bms/COUSR00.CPY:724-728"
   ]
  },
  {
   "id": "pf7-already-at-top-enables-next-page",
   "purpose": "PF7 on page 1 sends without ERASE and sets next-page Y even when it was N, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "clock": "2022-06-10 10:00:00"
   },
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "KEEP    ",
     "PAGENUM": "00000001",
     "USRID01": "USER0001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "USRIDIN": "KEEP    ",
      "PAGENUM": "00000001",
      "USRID01": "USER0001",
      "ERRMSG": "You are already at the top of the page...                                     "
     },
     "cursor": "USRIDIN",
     "erase": false,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:237-255",
    "app/cbl/COUSR00C.cbl:537-544"
   ]
  },
  {
   "id": "pf8-at-bottom-ignores-receive-mapfail",
   "purpose": "A failed RECEIVE is not checked; with the explicitly supplied buffer, PF8 still sends the bottom message without ERASE, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-NEXT-PAGE-FLG":"N","CDEMO-CU00-USRID-LAST":"        "},"responses":[{"command":"RECEIVE","resource":"COUSR0A","occurrence":1,"response":"MAPFAIL","detail":{"RESP2":0,"PAGENUMI":"00000004","USRIDINI":"KEEP    ","USRID01I":"USER0001"}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRIDIN": "KEEP    ",
      "USRID01": "USER0001",
      "ERRMSG": "You are already at the bottom of the page...                                  "
     },
     "cursor": "USRIDIN",
     "erase": false,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:120-137",
    "app/cbl/COUSR00C.cbl:260-277",
    "app/cbl/COUSR00C.cbl:537-557"
   ]
  },
  {
   "id": "pf8-full-next-page-with-further-record",
   "purpose": "PF8 discards the first browse record, fills ten rows, probes one more, and advances the page.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000001","CDEMO-CU00-USRID-LAST":"USER0001","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}},{"store":"USRSEC","key":"USER0011","fields":{}},{"store":"USRSEC","key":"USER0012","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READNEXT","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READNEXT","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READNEXT","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READNEXT","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READNEXT","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READNEXT","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READNEXT","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READNEXT","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011"}},{"command":"READNEXT","resource":"USRSEC","occurrence":12,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0012"}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "CLEAR ME",
     "PAGENUM": "00000001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000002",
      "USRIDIN": "        ",
      "USRID01": "USER0002",
      "USRID02": "USER0003",
      "USRID03": "USER0004",
      "USRID04": "USER0005",
      "USRID05": "USER0006",
      "USRID06": "USER0007",
      "USRID07": "USER0008",
      "USRID08": "USER0009",
      "USRID09": "USER0010",
      "USRID10": "USER0011",
      "ERRMSG": "                                                                              "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000002",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0002",
     "CDEMO-CU00-USRID-LAST": "USER0011"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "RIDFLD": "USER0001",
      "KEYLENGTH": 8
     },
     {
      "command": "READNEXT",
      "count": 12
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:260-272",
    "app/cbl/COUSR00C.cbl:282-331",
    "app/cbl/COUSR00C.cbl:384-438"
   ]
  },
  {
   "id": "pf8-short-next-page-retains-last-marker",
   "purpose": "A short forward page advances once but does not replace the previous last-user marker, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000002","CDEMO-CU00-USRID-LAST":"USER0001","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000002",
     "USRID10": "OLD00010"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000003",
      "USRIDIN": "        ",
      "USRID01": "USER0002",
      "USRID10": "        ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000003",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0002",
     "CDEMO-CU00-USRID-LAST": "USER0001"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READNEXT",
      "count": 3
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000002"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:260-272",
    "app/cbl/COUSR00C.cbl:288-329",
    "app/cbl/COUSR00C.cbl:387-438",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "pf8-discard-read-reaches-end",
   "purpose": "ENDFILE on PF8's preliminary read preserves old rows and page number because initialization is skipped, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRIDIN": "KEEP    ",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRIDIN": "        ",
      "USRID01": "OLD00001",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000004",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READNEXT",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "USRIDIN": "KEEP    "
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:288-329",
    "app/cbl/COUSR00C.cbl:634-640"
   ]
  },
  {
   "id": "pf8-blank-last-marker-start-notfound-then-read-error",
   "purpose": "A blank last marker supplies HIGH-VALUES; STARTBR NOTFND still permits the preliminary READNEXT, whose error replaces the message, as the source does; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-LAST":"        ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NOTFND","detail":{"RESP2":0}},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"INVREQ","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRID01": "OLD00001",
      "USRIDIN": "        ",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 3
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "RIDFLD_hex": "FFFFFFFFFFFFFFFF"
     },
     {
      "command": "READNEXT",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "ERRMSG": "You are at the top of the page...                                             ",
       "USRIDIN": "KEEP    "
      }
     },
     {
      "command": "SEND",
      "ordinal": 2,
      "fields": {
       "ERRMSG": "Unable to lookup User...                                                      ",
       "USRIDIN": "KEEP    "
      }
     },
     "RESP:",
     "REAS:",
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:262-272",
    "app/cbl/COUSR00C.cbl:284-329",
    "app/cbl/COUSR00C.cbl:600-606",
    "app/cbl/COUSR00C.cbl:641-647"
   ]
  },
  {
   "id": "pf8-preliminary-read-error",
   "purpose": "A preliminary READNEXT error preserves old rows and page, clears the search on the final send, and disables next-page; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF8",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRID01": "OLD00001",
      "USRIDIN": "        ",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "N"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READNEXT",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "USRIDIN": "KEEP    "
      }
     },
     "RESP:",
     "REAS:",
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:288-329",
    "app/cbl/COUSR00C.cbl:641-647"
   ]
  },
  {
   "id": "pf7-full-previous-page-with-earlier-record",
   "purpose": "PF7 discards its first READPREV, fills rows from ten down to one, probes one earlier record, decrements the page, and preserves search text.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000003","CDEMO-CU00-USRID-FIRST":"USER0012","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}},{"store":"USRSEC","key":"USER0011","fields":{}},{"store":"USRSEC","key":"USER0012","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0012"}},{"command":"READPREV","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011"}},{"command":"READPREV","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READPREV","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READPREV","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READPREV","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READPREV","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READPREV","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READPREV","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READPREV","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READPREV","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READPREV","resource":"USRSEC","occurrence":12,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000003",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000002",
      "USRIDIN": "KEEP    ",
      "USRID01": "USER0002",
      "USRID02": "USER0003",
      "USRID03": "USER0004",
      "USRID04": "USER0005",
      "USRID05": "USER0006",
      "USRID06": "USER0007",
      "USRID07": "USER0008",
      "USRID08": "USER0009",
      "USRID09": "USER0010",
      "USRID10": "USER0011",
      "ERRMSG": "                                                                              "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 1
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000002",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0002",
     "CDEMO-CU00-USRID-LAST": "USER0011"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "RIDFLD": "USER0012",
      "KEYLENGTH": 8
     },
     {
      "command": "READPREV",
      "count": 12,
      "LENGTH": 80,
      "KEYLENGTH": 8
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:237-249",
    "app/cbl/COUSR00C.cbl:336-379",
    "app/cbl/COUSR00C.cbl:384-438",
    "app/cbl/COUSR00C.cbl:655-663"
   ]
  },
  {
   "id": "pf7-full-page-lookbehind-endfile-forces-page-one",
   "purpose": "ENDFILE after a full backward page forces page 1 and leaves next-page Y, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"USER0011","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}},{"store":"USRSEC","key":"USER0011","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011"}},{"command":"READPREV","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READPREV","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READPREV","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READPREV","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READPREV","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READPREV","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READPREV","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READPREV","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READPREV","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READPREV","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READPREV","resource":"USRSEC","occurrence":12,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRID01": "USER0001",
      "USRID02": "USER0002",
      "USRID03": "USER0003",
      "USRID04": "USER0004",
      "USRID05": "USER0005",
      "USRID06": "USER0006",
      "USRID07": "USER0007",
      "USRID08": "USER0008",
      "USRID09": "USER0009",
      "USRID10": "USER0010",
      "ERRMSG": "You have reached the top of the page...                                       "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READPREV",
      "count": 12
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000004"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:245-249",
    "app/cbl/COUSR00C.cbl:342-377",
    "app/cbl/COUSR00C.cbl:668-674"
   ]
  },
  {
   "id": "pf7-short-page-is-bottom-aligned-with-unchanged-page",
   "purpose": "Early ENDFILE bottom-aligns the available records, leaves the page number and first marker unchanged, and sets last from row ten, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000003","CDEMO-CU00-USRID-FIRST":"USER0003","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{"SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-TYPE":"A"}},{"store":"USRSEC","key":"USER0002","fields":{"SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"store":"USRSEC","key":"USER0003","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READPREV","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-TYPE":"U"}},{"command":"READPREV","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-TYPE":"A"}},{"command":"READPREV","resource":"USRSEC","occurrence":4,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000003",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000003",
      "USRIDIN": "KEEP    ",
      "USRID01": "        ",
      "USRID09": "USER0001",
      "FNAME09": "ABCDEFGHIJKLMNOPQRST",
      "UTYPE09": "A",
      "USRID10": "USER0002",
      "LNAME10": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE10": "U",
      "ERRMSG": "You have reached the top of the page...                                       "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000003",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0003",
     "CDEMO-CU00-USRID-LAST": "USER0002"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READPREV",
      "count": 4
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:245-249",
    "app/cbl/COUSR00C.cbl:342-377",
    "app/cbl/COUSR00C.cbl:428-438",
    "app/cbl/COUSR00C.cbl:668-674"
   ]
  },
  {
   "id": "pf7-preliminary-read-endfile-preserves-old-rows",
   "purpose": "ENDFILE on the preliminary READPREV prevents initialization and page adjustment, preserving the old rows, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"ENDFILE"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRID01": "OLD00001",
      "USRIDIN": "KEEP    ",
      "ERRMSG": "You have reached the top of the page...                                       "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "READPREV",
      "count": 1
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:237-249",
    "app/cbl/COUSR00C.cbl:342-377",
    "app/cbl/COUSR00C.cbl:668-674"
   ]
  },
  {
   "id": "pf7-preliminary-read-error-preserves-old-rows",
   "purpose": "An error on the preliminary READPREV preserves rows, search, markers, and page while leaving next-page Y; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRID01": "OLD00001",
      "USRIDIN": "KEEP    ",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READPREV",
      "count": 1
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:245-249",
    "app/cbl/COUSR00C.cbl:342-377",
    "app/cbl/COUSR00C.cbl:675-681"
   ]
  },
  {
   "id": "pf7-error-during-row-fill",
   "purpose": "A READPREV error after one populated row leaves a bottom-aligned partial page without decrementing its page number; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"USER0003","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READPREV","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READPREV","resource":"USRSEC","occurrence":3,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000004",
      "USRIDIN": "KEEP    ",
      "USRID01": "        ",
      "USRID10": "USER0002",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000004",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0003",
     "CDEMO-CU00-USRID-LAST": "USER0002"
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READPREV",
      "count": 3
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:346-377",
    "app/cbl/COUSR00C.cbl:433-438",
    "app/cbl/COUSR00C.cbl:675-681"
   ]
  },
  {
   "id": "pf7-lookbehind-error-forces-page-one",
   "purpose": "An error on the look-behind after ten rows forces page 1 instead of decrementing, as the source does; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000004","CDEMO-CU00-USRID-FIRST":"USER0011","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}},{"store":"USRSEC","key":"USER0011","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0011"}},{"command":"READPREV","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READPREV","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READPREV","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READPREV","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READPREV","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READPREV","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READPREV","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READPREV","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READPREV","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READPREV","resource":"USRSEC","occurrence":11,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READPREV","resource":"USRSEC","occurrence":12,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000004"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRID01": "USER0001",
      "USRID02": "USER0002",
      "USRID03": "USER0003",
      "USRID04": "USER0004",
      "USRID05": "USER0005",
      "USRID06": "USER0006",
      "USRID07": "USER0007",
      "USRID08": "USER0008",
      "USRID09": "USER0009",
      "USRID10": "USER0010",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010"
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READPREV",
      "count": 12
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000004"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:342-377",
    "app/cbl/COUSR00C.cbl:675-681"
   ]
  },
  {
   "id": "enter-readnext-error-after-first-row",
   "purpose": "An error after one forward row still increments the page, retains that partial row, and clears the search on the final send, as the source does; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000007","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "USER0001",
     "PAGENUM": "00000007",
     "USRID02": "OLD00002"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "USRIDIN": "        ",
      "PAGENUM": "00000001",
      "USRID01": "USER0001",
      "USRID02": "        ",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "OLDLAST ",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READNEXT",
      "count": 2
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "USRIDIN": "USER0001"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:292-329",
    "app/cbl/COUSR00C.cbl:641-647"
   ]
  },
  {
   "id": "enter-readnext-error-before-first-row",
   "purpose": "A first-row READNEXT error occurs after row initialization, so old rows are cleared while page zero and old markers remain; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "USER0001",
     "PAGENUM": "00000007",
     "USRID01": "OLD00001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "USRIDIN": "        ",
      "PAGENUM": "00000000",
      "USRID01": "        ",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000000",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READNEXT",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "USRIDIN": "USER0001"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:292-329",
    "app/cbl/COUSR00C.cbl:641-647"
   ]
  },
  {
   "id": "enter-forward-lookahead-error",
   "purpose": "An error on the eleventh READNEXT retains all ten rows and the incremented page but sets next-page N; diagnostic numbers are omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-NEXT-PAGE-FLG":"Y"},"data":[{"store":"USRSEC","key":"USER0001","fields":{}},{"store":"USRSEC","key":"USER0002","fields":{}},{"store":"USRSEC","key":"USER0003","fields":{}},{"store":"USRSEC","key":"USER0004","fields":{}},{"store":"USRSEC","key":"USER0005","fields":{}},{"store":"USRSEC","key":"USER0006","fields":{}},{"store":"USRSEC","key":"USER0007","fields":{}},{"store":"USRSEC","key":"USER0008","fields":{}},{"store":"USRSEC","key":"USER0009","fields":{}},{"store":"USRSEC","key":"USER0010","fields":{}}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001"}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0002"}},{"command":"READNEXT","resource":"USRSEC","occurrence":3,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0003"}},{"command":"READNEXT","resource":"USRSEC","occurrence":4,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0004"}},{"command":"READNEXT","resource":"USRSEC","occurrence":5,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0005"}},{"command":"READNEXT","resource":"USRSEC","occurrence":6,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0006"}},{"command":"READNEXT","resource":"USRSEC","occurrence":7,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0007"}},{"command":"READNEXT","resource":"USRSEC","occurrence":8,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0008"}},{"command":"READNEXT","resource":"USRSEC","occurrence":9,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0009"}},{"command":"READNEXT","resource":"USRSEC","occurrence":10,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0010"}},{"command":"READNEXT","resource":"USRSEC","occurrence":11,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000007",
     "USRIDIN": "USER0001"
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0001",
      "USRID02": "USER0002",
      "USRID03": "USER0003",
      "USRID04": "USER0004",
      "USRID05": "USER0005",
      "USRID06": "USER0006",
      "USRID07": "USER0007",
      "USRID08": "USER0008",
      "USRID09": "USER0009",
      "USRID10": "USER0010",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "USER0010",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "READNEXT",
      "count": 11
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "00000007",
       "USRIDIN": "USER0001"
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:218-232",
    "app/cbl/COUSR00C.cbl:300-329",
    "app/cbl/COUSR00C.cbl:641-647"
   ]
  },
  {
   "id": "pf7-low-first-marker-notfound-then-endfile",
   "purpose": "A LOW-VALUES first marker supplies LOW-VALUES to STARTBR; NOTFND does not prevent the preliminary READPREV, whose ENDFILE replaces the first message, as the source does.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"1","CDEMO-CU00-PAGE-NUM":"00000003","CDEMO-CU00-USRID-FIRST":"\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"N"},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NOTFND","detail":{"RESP2":0}},{"command":"READPREV","resource":"USRSEC","occurrence":1,"response":"ENDFILE","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "PF7",
    "map": "COUSR0A",
    "fields": {
     "PAGENUM": "00000003",
     "USRID01": "OLD00001",
     "USRIDIN": "KEEP    "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "00000003",
      "USRID01": "OLD00001",
      "USRIDIN": "KEEP    ",
      "ERRMSG": "You have reached the top of the page...                                       "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 3
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-CU00-NEXT-PAGE-FLG": "Y"
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "STARTBR",
      "RIDFLD_hex": "0000000000000000"
     },
     {
      "command": "READPREV",
      "count": 1
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "ERRMSG": "You are at the top of the page...                                             "
      }
     },
     {
      "command": "SEND",
      "ordinal": 2,
      "fields": {
       "ERRMSG": "You have reached the top of the page...                                       "
      }
     },
     {
      "command": "ENDBR",
      "count": 1
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:237-249",
    "app/cbl/COUSR00C.cbl:338-377",
    "app/cbl/COUSR00C.cbl:600-606",
    "app/cbl/COUSR00C.cbl:668-674"
   ]
  },
  {
   "id": "first-entry-startbr-error-still-sends-again",
   "purpose": "A first-entry STARTBR error is sent by its handler and again by MAIN-PARA, as the source does; diagnostic numeric formatting is omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-PGM-CONTEXT":"0","CDEMO-CU00-PAGE-NUM":"00000007","CDEMO-CU00-NEXT-PAGE-FLG":"N","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST "},"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"IOERR","detail":{"RESP2":0}}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {
     "USRIDIN": "IGNORED "
    }
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "fields": {
      "PAGENUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
      "ERRMSG": "Unable to lookup User...                                                      "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 2
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000000",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     "RESP:",
     "REAS:",
     {
      "command": "RECEIVE",
      "count": 0
     },
     {
      "command": "STARTBR",
      "RIDFLD_hex": "0000000000000000"
     },
     {
      "command": "READNEXT",
      "count": 0
     },
     {
      "command": "ENDBR",
      "count": 0
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:115-119",
    "app/cbl/COUSR00C.cbl:182-232",
    "app/cbl/COUSR00C.cbl:284-286",
    "app/cbl/COUSR00C.cbl:607-613"
   ]
  },
  {
   "id": "endbr-closes-short-first-entry-browse-between-sends",
   "purpose": "A one-record first-entry browse ends USRSEC once after the EOF message send and before two further sends, retaining the message and stale last-user marker, as the source does; platform rendering of untouched selection fields is omitted.",
   "label": "not verified by execution",
   "given": {"commarea":{"CDEMO-FROM-PROGRAM":"COADM01C","CDEMO-PGM-CONTEXT":"0","CDEMO-CU00-PAGE-NUM":"00000009","CDEMO-CU00-USRID-FIRST":"OLDFIRST","CDEMO-CU00-USRID-LAST":"OLDLAST ","CDEMO-CU00-NEXT-PAGE-FLG":"Y","CDEMO-CU00-USR-SEL-FLG":"D","CDEMO-CU00-USR-SELECTED":"OLDUSER "},"data":[{"store":"USRSEC","key":"USER0001","fields":{"SEC-USR-ID":"USER0001","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-PWD":"PASSWORD","SEC-USR-TYPE":"A","SEC-USR-FILLER":"                       "},"absent":false}],"responses":[{"command":"STARTBR","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"RESP2":0}},{"command":"READNEXT","resource":"USRSEC","occurrence":1,"response":"NORMAL","detail":{"SEC-USR-ID":"USER0001","SEC-USR-FNAME":"ABCDEFGHIJKLMNOPQRST","SEC-USR-LNAME":"ZYXWVUTSRQPONMLKJIHG","SEC-USR-PWD":"PASSWORD","SEC-USR-TYPE":"A","SEC-USR-FILLER":"                       "}},{"command":"READNEXT","resource":"USRSEC","occurrence":2,"response":"ENDFILE","detail":{"RESP2":0}},{"command":"ENDBR","resource":"USRSEC","occurrence":1,"response":"NORMAL"}],"clock":"2022-06-10 10:00:00"},
   "when": {
    "aid": "ENTER",
    "map": "COUSR0A",
    "fields": {}
   },
   "then": {
    "screen": {
     "map": "COUSR0A",
     "mapset": "COUSR00",
     "fields": {
      "TRNNAME": "CU00",
      "PGMNAME": "COUSR00C",
      "TITLE01": "      AWS Mainframe Modernization       ",
      "TITLE02": "              CardDemo                  ",
      "CURDATE": "06/10/22",
      "CURTIME": "10:00:00",
      "PAGENUM": "00000001",
      "USRIDIN": "        ",
      "USRID01": "USER0001",
      "FNAME01": "ABCDEFGHIJKLMNOPQRST",
      "LNAME01": "ZYXWVUTSRQPONMLKJIHG",
      "UTYPE01": "A",
      "USRID02": "        ",
      "FNAME02": "                    ",
      "LNAME02": "                    ",
      "UTYPE02": " ",
      "USRID03": "        ",
      "FNAME03": "                    ",
      "LNAME03": "                    ",
      "UTYPE03": " ",
      "USRID04": "        ",
      "FNAME04": "                    ",
      "LNAME04": "                    ",
      "UTYPE04": " ",
      "USRID05": "        ",
      "FNAME05": "                    ",
      "LNAME05": "                    ",
      "UTYPE05": " ",
      "USRID06": "        ",
      "FNAME06": "                    ",
      "LNAME06": "                    ",
      "UTYPE06": " ",
      "USRID07": "        ",
      "FNAME07": "                    ",
      "LNAME07": "                    ",
      "UTYPE07": " ",
      "USRID08": "        ",
      "FNAME08": "                    ",
      "LNAME08": "                    ",
      "UTYPE08": " ",
      "USRID09": "        ",
      "FNAME09": "                    ",
      "LNAME09": "                    ",
      "UTYPE09": " ",
      "USRID10": "        ",
      "FNAME10": "                    ",
      "LNAME10": "                    ",
      "UTYPE10": " ",
      "ERRMSG": "You have reached the bottom of the page...                                    "
     },
     "cursor": "USRIDIN",
     "erase": true,
     "send_count": 3
    },
    "transfer": {
     "kind": "RETURN",
     "transid": "CU00"
    },
    "commarea": {
     "CDEMO-FROM-PROGRAM": "COADM01C",
     "CDEMO-PGM-CONTEXT": "1",
     "CDEMO-CU00-PAGE-NUM": "00000001",
     "CDEMO-CU00-USRID-FIRST": "USER0001",
     "CDEMO-CU00-USRID-LAST": "OLDLAST ",
     "CDEMO-CU00-NEXT-PAGE-FLG": "N",
     "CDEMO-CU00-USR-SEL-FLG": " ",
     "CDEMO-CU00-USR-SELECTED": "        "
    },
    "data_changes": [],
    "output_contains": [
     {
      "command": "RECEIVE",
      "count": 0
     },
     {
      "command": "STARTBR",
      "store": "USRSEC",
      "RIDFLD_hex": "0000000000000000",
      "KEYLENGTH": 8,
      "count": 1
     },
     {
      "command": "READNEXT",
      "store": "USRSEC",
      "count": 2
     },
     {
      "command": "SEND",
      "ordinal": 1,
      "fields": {
       "PAGENUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
       "USRIDIN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
       "USRID01": "USER0001",
       "ERRMSG": "You have reached the bottom of the page...                                    "
      }
     },
     {
      "command": "ENDBR",
      "store": "USRSEC",
      "DATASET": "USRSEC  ",
      "count": 1,
      "after": {
       "command": "SEND",
       "ordinal": 1
      },
      "before": {
       "command": "SEND",
       "ordinal": 2
      }
     },
     {
      "command": "SEND",
      "ordinal": 2,
      "fields": {
       "PAGENUM": "00000001",
       "USRIDIN": "        ",
       "ERRMSG": "You have reached the bottom of the page...                                    "
      }
     },
     {
      "command": "SEND",
      "ordinal": 3,
      "fields": {
       "PAGENUM": "00000001",
       "USRIDIN": "        ",
       "ERRMSG": "You have reached the bottom of the page...                                    "
      }
     }
    ]
   },
   "evidence": [
    "app/cbl/COUSR00C.cbl:39",
    "app/cbl/COUSR00C.cbl:100-119",
    "app/cbl/COUSR00C.cbl:141-144",
    "app/cbl/COUSR00C.cbl:182-232",
    "app/cbl/COUSR00C.cbl:282-331",
    "app/cbl/COUSR00C.cbl:387-392",
    "app/cbl/COUSR00C.cbl:446-501",
    "app/cbl/COUSR00C.cbl:522-535",
    "app/cbl/COUSR00C.cbl:562-581",
    "app/cbl/COUSR00C.cbl:588-599",
    "app/cbl/COUSR00C.cbl:621-640",
    "app/cbl/COUSR00C.cbl:687-691",
    "app/cpy/COCOM01Y.cpy:29-31",
    "app/cpy/COTTL01Y.cpy:17-22",
    "app/cpy/CSDAT01Y.cpy:17-41",
    "app/cpy/CSUSR01Y.cpy:17-23",
    "app/cpy-bms/COUSR00.CPY:373-452",
    "app/cpy-bms/COUSR00.CPY:728"
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/COUSR00C/ (prompt, answer, log)"
  }
 ]
}
```