{
  "scenarios": [
    {
      "id": "pf8-error-on-discard-keeps-old-page",
      "purpose": "An error on PF8's preliminary read preserves rows and page number but clears next-page Y; diagnostic number formatting is omitted as platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-LAST": "0000000000000020"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "map": "COTRN0A",
          "fields": {
            "PAGENUM": "00000002",
            "TRNID01": "0000000000000011"
          }
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000020",
            "fields": {
              "TRAN-ID": "0000000000000020",
              "TRAN-DESC": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
              "TRAN-AMT": "+000000001.00",
              "TRAN-ORIG-TS": "2022-06-09 01:02:03.123456"
            }
          }
        ],
        "responses": [
          {
            "command": "READNEXT",
            "resource": "TRANSACT",
            "occurrence": 1,
            "response": "IOERR"
          }
        ]
      },
      "when": {
        "aid": "PF8",
        "map": "COTRN0A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000002",
            "TRNIDIN": "                ",
            "TRNID01": "0000000000000011",
            "ERRMSG": "Unable to lookup transaction...                                               "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT00"
        },
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000002",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N"
        },
        "output_contains": [
          "RESP:",
          "REAS:"
        ],
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:285-326",
        "app/cbl/COTRN00C.cbl:646-652"
      ]
    },
    {
      "id": "pf7-endfile-on-discard-preserves-old-page",
      "purpose": "ENDFILE on PF7's preliminary READPREV preserves the old row data and page number and leaves next-page Y, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "N",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "clock": "2022-06-10 10:00:00",
        "screen": {
          "map": "COTRN0A",
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "0000000000000021"
          }
        },
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000021",
            "fields": {
              "TRAN-ID": "0000000000000021",
              "TRAN-DESC": "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
              "TRAN-AMT": "+000000001.00",
              "TRAN-ORIG-TS": "2022-06-09 01:02:03.123456"
            }
          }
        ],
        "responses": [
          {
            "command": "READPREV",
            "resource": "TRANSACT",
            "occurrence": 1,
            "response": "ENDFILE"
          }
        ]
      },
      "when": {
        "aid": "PF7",
        "map": "COTRN0A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COTRN0A",
          "erase": true,
          "cursor": "TRNIDIN",
          "send_count": 2,
          "fields": {
            "PAGENUM": "00000003",
            "TRNID01": "0000000000000021",
            "ERRMSG": "You have reached the top of the page...                                       "
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CT00"
        },
        "commarea": {
          "CDEMO-CT00-PAGE-NUM": "00000003",
          "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
          "CDEMO-CT00-TRNID-FIRST": "0000000000000021",
          "CDEMO-CT00-TRNID-LAST": "0000000000000030"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COTRN00C.cbl:242-246",
        "app/cbl/COTRN00C.cbl:339-374",
        "app/cbl/COTRN00C.cbl:673-679"
      ]
    }
  ]
}
