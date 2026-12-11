ENDBR is assumed to complete normally. It has no local response handling; failure behavior depends on CICS. Platform rendering of untouched LOW-VALUES selection fields is omitted. `ERRMSG` literals contain exactly 78 characters, including padding.

```json
{
  "program": "COUSR00C",
  "scenarios": [
    {
      "id": "endbr-closes-short-first-entry-browse-between-sends",
      "purpose": "A one-record first-entry browse ends USRSEC once after the EOF message send and before two further sends, retaining the message and stale last-user marker, as the source does; platform rendering of untouched selection fields is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CU00-PAGE-NUM": "00000009",
          "CDEMO-CU00-USRID-FIRST": "OLDFIRST",
          "CDEMO-CU00-USRID-LAST": "OLDLAST ",
          "CDEMO-CU00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CU00-USR-SEL-FLG": "D",
          "CDEMO-CU00-USR-SELECTED": "OLDUSER "
        },
        "data": [
          {
            "store": "USRSEC",
            "key": "USER0001",
            "fields": {
              "SEC-USR-ID": "USER0001",
              "SEC-USR-FNAME": "ABCDEFGHIJKLMNOPQRST",
              "SEC-USR-LNAME": "ZYXWVUTSRQPONMLKJIHG",
              "SEC-USR-PWD": "PASSWORD",
              "SEC-USR-TYPE": "A",
              "SEC-USR-FILLER": "                       "
            },
            "absent": false
          }
        ],
        "read_order": {
          "READNEXT": ["USER0001"]
        },
        "cics_responses": [
          {
            "command": "STARTBR",
            "resp": "NORMAL",
            "resp2": 0
          },
          {
            "command": "READNEXT",
            "occurrence": 2,
            "resp": "ENDFILE",
            "resp2": 0
          },
          {
            "command": "ENDBR",
            "occurrence": 1,
            "resp": "NORMAL"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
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
      ]
    }
  ]
}
```

Uncovered requested paragraphs: none.