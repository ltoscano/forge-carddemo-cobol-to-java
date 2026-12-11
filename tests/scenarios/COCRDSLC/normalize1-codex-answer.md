The original fixture specifies no abend code; `"ABEND"` below denotes its injected abend at `RECEIVE`.

```json
{
  "program": "COCRDSLC",
  "given": {
    "card-read-other-response": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1"
      },
      "responses": [
        {
          "command": "READ",
          "resource": "CARDDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "key": "4000000000000001",
            "RESP2": 34
          }
        }
      ],
      "clock": "2022-06-10 10:00:00"
    },
    "clear-ignores-receive-error-and-validates-buffer": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-ACCT-ID": "00000000001",
        "CDEMO-CARD-NUM": "4000000000000001"
      },
      "responses": [
        {
          "command": "RECEIVE",
          "resource": "CCRDSLA",
          "occurrence": 1,
          "response": 36,
          "detail": {
            "mapset": "COCRDSL",
            "RESP2": 0,
            "buffer_fields": {
              "ACCTSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
              "CARDSID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
            }
          }
        }
      ],
      "clock": "2022-06-10 10:00:00"
    },
    "send-map-error-is-ignored": {
      "commarea": null,
      "responses": [
        {
          "command": "SEND",
          "resource": "CCRDSLA",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "mapset": "COCRDSL",
            "raises_abend": false
          }
        }
      ],
      "clock": "2022-06-10 10:00:00"
    },
    "platform-abend-sends-initialized-abend-data": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1"
      },
      "responses": [
        {
          "command": "RECEIVE",
          "resource": "CCRDSLA",
          "occurrence": 1,
          "response": "ABEND",
          "detail": {
            "mapset": "COCRDSL",
            "raises_abend": true
          }
        },
        {
          "command": "SEND",
          "resource": "ABEND-DATA",
          "occurrence": 1,
          "response": "NORMAL"
        }
      ]
    }
  }
}
```