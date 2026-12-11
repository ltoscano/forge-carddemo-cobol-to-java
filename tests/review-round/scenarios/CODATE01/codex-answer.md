The six IBM MQ copybooks referenced by the source are absent from `legacy/`; unspecified platform descriptor fields are omitted. Unlisted API responses are successful (completion/reason 0). Clocks specify CICS local time. Message bodies below mean the literal `prefix` followed by exactly `trailing_spaces` spaces. No condition is imposed on `MQ-MSG-COUNT`.

```json
{
  "program": "CODATE01",
  "scenarios": [
    {
      "id": "unknown-function-and-nonnumeric-key-still-reply-v2",
      "purpose": "Ignore unknown WS-FUNC, nonnumeric WS-KEY, and the client reply queue as the source does; assert the exact fixed-clock reply and preserve distinct request IDs. Unspecified platform descriptor fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-17 13:24:35",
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
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": "????ABCDEFGHIJK"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.DATE",
            "MQ-HCONN": 0,
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "SYSTEM DATE : 06-17-2022SYSTEM TIME : 13:24:35",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-REPLYTOQ": "CLIENT.REPLY                                    ",
              "MQMD-FORMAT": "MQSTR   ",
              "MQMD-CODEDCHARSETID": 0
            },
            "option_constants": [
              "MQPMO-SYNCPOINT",
              "MQPMO-DEFAULT-CONTEXT",
              "MQPMO-FAIL-IF-QUIESCING"
            ],
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 1,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "CICS ASKTIME",
            "CICS FORMATTIME",
            "MQPUT CARD.DEMO.REPLY.DATE",
            "CICS SYNCPOINT",
            "MQGET",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:109-112",
        "app/app-vsam-mq/cbl/CODATE01.cbl:145-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-279",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "drain-zero-length-and-ordinary-requests-v2",
      "purpose": "Produce one reply for every successful MQGET, including a zero-length request, and commit each before reading again as the source does; unspecified platform descriptor fields and unused buffer contents are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2024-02-29 00:00:00",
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
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": ""
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.DATE",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "SYSTEM DATE : 02-29-2024SYSTEM TIME : 00:00:00",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-FORMAT": "MQSTR   ",
              "MQMD-CODEDCHARSETID": 0
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          },
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.DATE",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "SYSTEM DATE : 02-29-2024SYSTEM TIME : 00:00:00",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "222222222222222222222222",
              "MQMD-CORRELID": "BBBBBBBBBBBBBBBBBBBBBBBB",
              "MQMD-FORMAT": "MQSTR   ",
              "MQMD-CODEDCHARSETID": 0
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 2,
          "every_MQGET": {
            "MQ-BUFFER-LENGTH": 1000,
            "MQGMO-WAITINTERVAL": 5000,
            "MQMD-MSGID_constant": "MQMI-NONE",
            "MQMD-CORRELID_constant": "MQCI-NONE"
          },
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "CICS ASKTIME",
            "CICS FORMATTIME",
            "MQPUT CARD.DEMO.REPLY.DATE",
            "CICS SYNCPOINT",
            "MQGET",
            "CICS ASKTIME",
            "CICS FORMATTIME",
            "MQPUT CARD.DEMO.REPLY.DATE",
            "CICS SYNCPOINT",
            "MQGET",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:163-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "later-get-error-follows-committed-reply-v2",
      "purpose": "Keep the explicit SYNCPOINT after a successful reply before reporting the next MQGET failure; unspecified platform descriptor fields and final transaction disposition are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-17 13:24:35",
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
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": "DATE00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.DATE",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "SYSTEM DATE : 06-17-2022SYSTEM TIME : 13:24:35",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-FORMAT": "MQSTR   ",
              "MQMD-CODEDCHARSETID": 0
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          },
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "                           INP MQGET ERR:             02  02999  CARD.DEMO.REQUEST.DATE                          ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 1,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "CICS ASKTIME",
            "CICS FORMATTIME",
            "MQPUT CARD.DEMO.REPLY.DATE",
            "CICS SYNCPOINT",
            "MQGET",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:163-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-279",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-440",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "reply-put-failure-is-logged-with-request-ids-v2",
      "purpose": "Attempt the reply, log its failure, and terminate without the loop SYNCPOINT; preserve request IDs in the error MQPUT as the source does when the failed MQPUT leaves them unchanged. Unspecified platform descriptor fields and final transaction disposition are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-17 13:24:35",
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
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": "DATE00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.DATE",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "SYSTEM DATE : 06-17-2022SYSTEM TIME : 13:24:35",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-FORMAT": "MQSTR   ",
              "MQMD-CODEDCHARSETID": 0
            },
            "result": {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2053
            }
          },
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "                           MQPUT ERR                  02  02053  CARD.DEMO.REPLY.DATE                            ",
              "trailing_spaces": 887
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "CICS ASKTIME",
            "CICS FORMATTIME",
            "MQPUT CARD.DEMO.REPLY.DATE",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:163-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-279",
        "app/app-vsam-mq/cbl/CODATE01.cbl:319-324",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454"
      ]
    },
    {
      "id": "get-warning-does-not-generate-date-reply-v2",
      "purpose": "Treat completion code 1 with truncation reason 2079 as an error, log it, and terminate without another MQGET, as the source does; descriptor values returned with the warning and final transaction disposition are omitted.",
      "label": "not verified by execution",
      "given": {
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
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "                           INP MQGET ERR:             01  02079  CARD.DEMO.REQUEST.DATE                          ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:163-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:291-309",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454"
      ]
    },
    {
      "id": "get-warning-no-message-reason-stops-silently",
      "purpose": "For completion code 1 with reason 2033, stop without logging, replying, or entering the SYNCPOINT loop, as the source does; platform descriptor fields and final transaction disposition are omitted.",
      "label": "not verified by execution",
      "given": {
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
              "MQ-REASON-CODE": 2033
            }
          }
        ]
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": ""
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:163-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-279",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    }
  ]
}
```

Uncovered paragraphs: none within the requested gaps.