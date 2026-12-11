The first two scenarios retain one-line `platform` conditions for EIBAID on linked entry and remain non-runnable under this schema. In the final two scenarios, the blank commarea IDs make the source generate STARTBR RIDFLD hex `ffffffffffffffffffffffffffffffff` and `00000000000000000000000000000000`, respectively; these are command inputs, not returned details.

```json
{
  "program": "COTRN00C",
  "given": {
    "first-entry-builds-ten-rows-and-probes-next-page": {
      "commarea": {
        "CDEMO-FROM-PROGRAM": "COMEN01C",
        "CDEMO-PGM-CONTEXT": "0",
        "CDEMO-CT00-PAGE-NUM": "00000007",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N",
        "CDEMO-CT00-TRN-SEL-FLG": "S",
        "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
      },
      "clock": "2022-06-10 10:00:00",
      "data": [
        {
          "store": "TRANSACT",
          "key": "0000000000000001",
          "fields": {
            "TRAN-AMT": "+000000123.45",
            "TRAN-DESC": "ABCDEFGHIJKLMNOPQRSTUVWXYZmore text"
          }
        },
        {
          "store": "TRANSACT",
          "key": "0000000000000002",
          "fields": {
            "TRAN-AMT": "-000000012.34"
          }
        },
        {
          "store": "TRANSACT",
          "key": "0000000000000003",
          "fields": {
            "TRAN-AMT": "+000000000.00"
          }
        },
        {
          "store": "TRANSACT",
          "key": "0000000000000004",
          "fields": {
            "TRAN-AMT": "+123456789.01"
          }
        },
        {
          "store": "TRANSACT",
          "key": "0000000000000005",
          "fields": {
            "TRAN-DESC": "Short"
          }
        },
        {
          "store": "TRANSACT",
          "key": "0000000000000006",
          "fields": {
            "TRAN-ORIG-TS": "20AB-99-88 25:61:62.123456"
          }
        },
        {"store": "TRANSACT", "key": "0000000000000007"},
        {"store": "TRANSACT", "key": "0000000000000008"},
        {"store": "TRANSACT", "key": "0000000000000009"},
        {"store": "TRANSACT", "key": "0000000000000010"},
        {"store": "TRANSACT", "key": "0000000000000011"}
      ],
      "platform": "On linked initial entry, the CICS EIB control block has EIBAID = DFHENTER."
    },
    "initial-entry-ignores-pf3-dispatch": {
      "commarea": {
        "CDEMO-FROM-PROGRAM": "COTRN01C",
        "CDEMO-PGM-CONTEXT": "0",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N"
      },
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "IOERR"
        }
      ],
      "platform": "On linked initial entry, the CICS EIB control block has EIBAID = DFHPF3."
    },
    "blank-search-with-immediate-endfile": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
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
      "data": [],
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL"
        },
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "ENDFILE"
        }
      ]
    },
    "search-startbr-not-found-preserves-old-rows": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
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
          "key": "9999999999999999",
          "absent": true
        }
      ],
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NOTFND"
        }
      ]
    },
    "search-startbr-error": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002",
          "TRNID01": "0000000000000011"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "IOERR"
        }
      ]
    },
    "short-digit-search-is-not-numeric": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL"
        }
      ]
    },
    "numeric-error-overwritten-by-startbr-not-found": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NOTFND"
        }
      ]
    },
    "numeric-validation-replaces-unsent-selection-error": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL"
        }
      ]
    },
    "selection-with-empty-id-blocks-later-selection": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL"
        }
      ]
    },
    "pf3-transfers-to-menu-despite-receive-failure": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-TO-TRANID": "CT01",
        "CDEMO-USER-ID": "USER0001",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
        "CDEMO-CT00-TRNID-LAST": "0000000000000020",
        "CDEMO-CT00-TRN-SEL-FLG": "Q",
        "CDEMO-CT00-TRN-SELECTED": "9999999999999999"
      },
      "responses": [
        {
          "command": "RECEIVE",
          "resource": "COTRN0A",
          "occurrence": 1,
          "response": "MAPFAIL"
        }
      ]
    },
    "pf8-endfile-on-discard-keeps-old-page": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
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
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL"
        },
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "ENDFILE"
        }
      ]
    },
    "pf8-error-on-discard-keeps-old-page": {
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
      "responses": [
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "IOERR"
        }
      ]
    },
    "forward-read-error-after-one-row-still-increments-page": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-LAST": "0000000000000099"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "data": [
        {"store": "TRANSACT", "key": "0000000000000020"}
      ],
      "responses": [
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 2,
          "response": "IOERR"
        }
      ]
    },
    "forward-probe-error-keeps-full-page": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002"
        }
      },
      "data": [
        {"store": "TRANSACT", "key": "0000000000000001"},
        {"store": "TRANSACT", "key": "0000000000000002"},
        {"store": "TRANSACT", "key": "0000000000000003"},
        {"store": "TRANSACT", "key": "0000000000000004"},
        {"store": "TRANSACT", "key": "0000000000000005"},
        {"store": "TRANSACT", "key": "0000000000000006"},
        {"store": "TRANSACT", "key": "0000000000000007"},
        {"store": "TRANSACT", "key": "0000000000000008"},
        {"store": "TRANSACT", "key": "0000000000000009"},
        {"store": "TRANSACT", "key": "0000000000000010"}
      ],
      "responses": [
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 11,
          "response": "IOERR"
        }
      ]
    },
    "pf7-endfile-on-discard-preserves-old-page": {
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
      "responses": [
        {
          "command": "READPREV",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "ENDFILE"
        }
      ]
    },
    "backward-read-error-after-one-row": {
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
        {"store": "TRANSACT", "key": "0000000000000020"},
        {"store": "TRANSACT", "key": "0000000000000021"}
      ],
      "responses": [
        {
          "command": "READPREV",
          "resource": "TRANSACT",
          "occurrence": 3,
          "response": "IOERR"
        }
      ]
    },
    "backward-probe-error-forces-page-one": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000003",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011"
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000003"
        }
      },
      "data": [
        {"store": "TRANSACT", "key": "0000000000000001"},
        {"store": "TRANSACT", "key": "0000000000000002"},
        {"store": "TRANSACT", "key": "0000000000000003"},
        {"store": "TRANSACT", "key": "0000000000000004"},
        {"store": "TRANSACT", "key": "0000000000000005"},
        {"store": "TRANSACT", "key": "0000000000000006"},
        {"store": "TRANSACT", "key": "0000000000000007"},
        {"store": "TRANSACT", "key": "0000000000000008"},
        {"store": "TRANSACT", "key": "0000000000000009"},
        {"store": "TRANSACT", "key": "0000000000000010"},
        {"store": "TRANSACT", "key": "0000000000000011"}
      ],
      "responses": [
        {
          "command": "READPREV",
          "resource": "TRANSACT",
          "occurrence": 12,
          "response": "IOERR"
        }
      ]
    },
    "backward-startbr-not-found-still-attempts-discard": {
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
        {"store": "TRANSACT", "key": "0000000000000021"}
      ],
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NOTFND"
        },
        {
          "command": "READPREV",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NORMAL",
          "detail": {
            "TRAN-ID": "0000000000000021"
          }
        }
      ]
    },
    "pf8-empty-last-id-uses-high-values-and-can-replace-notfound-message": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000002",
        "CDEMO-CT00-NEXT-PAGE-FLG": "Y",
        "CDEMO-CT00-TRNID-FIRST": "0000000000000011",
        "CDEMO-CT00-TRNID-LAST": "                "
      },
      "clock": "2022-06-10 10:00:00",
      "screen": {
        "map": "COTRN0A",
        "fields": {
          "PAGENUM": "00000002",
          "TRNID01": "0000000000000011"
        }
      },
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "NOTFND"
        },
        {
          "command": "READNEXT",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "INVREQ"
        }
      ]
    },
    "pf7-empty-first-id-startbr-error": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-CT00-PAGE-NUM": "00000003",
        "CDEMO-CT00-NEXT-PAGE-FLG": "N",
        "CDEMO-CT00-TRNID-FIRST": "                ",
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
      "responses": [
        {
          "command": "STARTBR",
          "resource": "TRANSACT",
          "occurrence": 1,
          "response": "IOERR"
        }
      ]
    }
  }
}
```