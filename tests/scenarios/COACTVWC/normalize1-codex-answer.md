Four scenarios require prescribed contents of uninitialised local storage. Those conditions are preserved in `platform`, so those scenarios remain non-runnable.

```json
{
  "program": "COACTVWC",
  "given": {
    "pre-copy-local-menu-context-discards-incoming-area": {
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
      "clock": "2022-06-10 10:00:00",
      "platform": "Before copying DFHCOMMAREA, uninitialised local CARDDEMO-COMMAREA contains CDEMO-FROM-PROGRAM=COMEN01C and CDEMO-PGM-CONTEXT=0."
    },
    "xref-not-found-stops-further-reads": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "CXACAIX",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        }
      ]
    },
    "xref-other-read-error": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1"
      },
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "CXACAIX",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        }
      ]
    },
    "missing-account-still-reads-missing-customer": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "ACCTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        },
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        }
      ]
    },
    "account-other-error-survives-customer-not-found": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "ACCTDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        },
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        }
      ]
    },
    "customer-other-error-overwrites-missing-account": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "ACCTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        },
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        }
      ]
    },
    "customer-other-error-overwrites-account-other-error": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "ACCTDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        },
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        }
      ]
    },
    "customer-found-after-account-failure-displays-residual-account": {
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
          "fields": {
            "CUST-ID": "000000123"
          },
          "absent": false
        }
      ],
      "clock": "2022-06-10 10:00:00",
      "platform": "Uninitialised local ACCOUNT-RECORD contains ACCT-ID=00000099999, ACCT-ACTIVE-STATUS=N, ACCT-OPEN-DATE=1999-01-01, ACCT-EXPIRAION-DATE=2000-01-01, ACCT-REISSUE-DATE=1999-06-01 and ACCT-GROUP-ID=RESIDUAL01.",
      "responses": [
        {
          "command": "READ",
          "resource": "ACCTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80,
            "buffer_unchanged": true
          }
        }
      ]
    },
    "account-found-customer-not-found": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        }
      ]
    },
    "account-found-customer-other-error": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 12,
          "detail": {
            "RESP2": 34
          }
        }
      ]
    },
    "zero-customer-id-is-used-without-validation": {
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
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "READ",
          "resource": "CUSTDAT",
          "occurrence": 1,
          "response": 13,
          "detail": {
            "RESP2": 80
          }
        }
      ]
    },
    "receive-error-does-not-prevent-validation-and-lookup": {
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
      "clock": "2022-06-10 10:00:00",
      "platform": "Before RECEIVE, uninitialised local CACTVWAI contains ACCTSIDI=00000000001.",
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
            "RESP2": 80
          }
        }
      ]
    },
    "send-error-is-ignored": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "0",
        "CDEMO-USER-ID": "USER0001"
      },
      "clock": "2022-06-10 10:00:00",
      "responses": [
        {
          "command": "SEND",
          "resource": "CACTVWA",
          "occurrence": 1,
          "response": 12
        }
      ]
    },
    "clear-mapfail-still-runs-missing-input-edit": {
      "commarea": {
        "CDEMO-PGM-CONTEXT": "1",
        "CDEMO-ACCT-ID": "00000000001"
      },
      "clock": "2022-06-10 10:00:00",
      "platform": "Before RECEIVE, uninitialised local CACTVWAI contains eleven LOW-VALUES bytes in ACCTSIDI.",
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
      ]
    },
    "handled-abend-sends-initial-abend-data": {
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
    }
  }
}
```