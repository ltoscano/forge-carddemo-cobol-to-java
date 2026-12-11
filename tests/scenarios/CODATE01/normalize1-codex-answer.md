The schema cannot set the invoking transaction `CDRD` for `first-entry-empty-input`.
For both persistent-close scenarios, the original requires observation to stop after three input-close attempts and failures to continue indefinitely; the JSON expresses the three observed attempts.
For `reply-put-failure-is-logged-with-request-ids`, the original requires the entire descriptor to remain unchanged; the JSON restates its known fields, but cannot specify unchanged bytes whose initial values were unspecified.

```json
{
  "program": "CODATE01",
  "given": {
    "first-entry-empty-input": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2033
          }
        }
      ]
    },
    "unknown-function-and-nonnumeric-key-still-reply": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "platform": "At entry, uninitialised MQ-MSG-COUNT contains the nine display digits 000000000.",
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-DATA-LENGTH": 15,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
            "MQMD-REPLYTOQ": "CLIENT.REPLY                                    "
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 2,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2033
          }
        }
      ]
    },
    "drain-zero-length-and-ordinary-requests": {
      "commarea": null,
      "clock": "2024-02-29 00:00:00",
      "platform": "At entry, uninitialised MQ-MSG-COUNT contains the nine display digits 000000000.",
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-DATA-LENGTH": 0,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
            "MQMD-REPLYTOQ": "                                                "
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 2,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-DATA-LENGTH": 15,
            "MQ-BUFFER": "DATE00000000001",
            "MQMD-MSGID": "222222222222222222222222",
            "MQMD-CORRELID": "BBBBBBBBBBBBBBBBBBBBBBBB",
            "MQMD-REPLYTOQ": "SECOND.REPLY                                    "
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 3,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2033
          }
        }
      ]
    },
    "retrieve-failure-reports-cics-responses": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 16,
          "detail": {
            "WS-CICS-RESP2-CD": 7
          }
        }
      ]
    },
    "error-queue-open-failure-displays-and-returns": {
      "commarea": null,
      "responses": [
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2085
          }
        }
      ]
    },
    "input-open-warning-is-fatal": {
      "commarea": null,
      "responses": [
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-HOBJ": 10
          }
        },
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 1,
          "detail": {
            "MQ-REASON-CODE": 2042
          }
        }
      ]
    },
    "reply-queue-open-failure-closes-input": {
      "commarea": null,
      "responses": [
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-HOBJ": 10
          }
        },
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-HOBJ": 11
          }
        },
        {
          "command": "MQOPEN",
          "resource": "CARD.DEMO.REPLY.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2085
          }
        }
      ]
    },
    "first-get-error-is-logged": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2999
          }
        }
      ]
    },
    "get-warning-does-not-generate-date-reply": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 1,
          "detail": {
            "MQ-REASON-CODE": 2079,
            "MQ-DATA-LENGTH": 1001
          }
        }
      ]
    },
    "later-get-error-follows-committed-reply": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "platform": "At entry, uninitialised MQ-MSG-COUNT contains the nine display digits 000000000.",
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-DATA-LENGTH": 15,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 2,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2999
          }
        }
      ]
    },
    "reply-put-failure-is-logged-with-request-ids": {
      "commarea": null,
      "clock": "2022-06-10 10:00:00",
      "platform": "At entry, uninitialised MQ-MSG-COUNT contains the nine display digits 000000000.",
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQ-DATA-LENGTH": 15,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
          }
        },
        {
          "command": "MQPUT",
          "resource": "CARD.DEMO.REPLY.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2053,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
            "MQMD-FORMAT": "MQSTR   ",
            "MQMD-CODEDCHARSETID": 0
          }
        },
        {
          "command": "MQPUT",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0
          }
        }
      ]
    },
    "error-put-failure-displays-replacement-error": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 16,
          "detail": {
            "WS-CICS-RESP2-CD": 7
          }
        },
        {
          "command": "MQPUT",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2053
          }
        }
      ]
    },
    "persistent-input-close-failure-reenters-termination": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2033
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 2,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 3,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        }
      ]
    },
    "reply-close-failure-recloses-already-closed-input": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQTM-QNAME": "CARD.DEMO.REQUEST.DATE"
          }
        },
        {
          "command": "MQGET",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2033
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REPLY.DATE",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 2,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.REQUEST.DATE",
          "occurrence": 3,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        }
      ]
    },
    "error-close-failure-is-logged-and-retried": {
      "commarea": null,
      "responses": [
        {
          "command": "RETRIEVE",
          "resource": "MQTM",
          "occurrence": 1,
          "response": 16,
          "detail": {
            "WS-CICS-RESP2-CD": 7
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 1,
          "response": 2,
          "detail": {
            "MQ-REASON-CODE": 2019
          }
        },
        {
          "command": "MQCLOSE",
          "resource": "CARD.DEMO.ERROR",
          "occurrence": 2,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0
          }
        }
      ]
    }
  }
}
```