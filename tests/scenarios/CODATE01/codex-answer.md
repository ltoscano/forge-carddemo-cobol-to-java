CODATE01 is an MQ-triggered service with no screens, AID handling, file access, or program transfers. All 524 source lines were read. Its six referenced IBM MQ copybooks—CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, CMQTML—are absent from `legacy/`, so their definitions could not be read.

The scenarios use platform fixtures: unless overridden, RETRIEVE succeeds with MQTM-QNAME equal to the stimulus queue; MQOPEN assigns handles 10/error, 11/input, 12/output; MQ calls return condition/reason 0/0; and MQGET returns 2/2033 after the supplied requests. Fixtures define MQCC-OK as 0 and MQRC-NO-MSG-AVAILABLE as 2033. Clock formatting succeeds using `MM-DD-YYYY` and `HH:MM:SS`.

A body represented by `prefix` and `trailing_spaces` means that exact literal prefix followed by that many spaces. `messages` describes MQPUT attempts; transaction finalization and durable queue effects depend on the platform. `exit.calls` gives ordered calls. Numeric MQ option masks and unspecified descriptor fields are omitted because their definitions come from the missing copybooks.

```json
{
  "program": "CODATE01",
  "scenarios": [
    {
      "id": "first-entry-empty-input",
      "purpose": "Open the error queue before RETRIEVE, open the retrieved input queue and fixed reply queue, then return on an empty first read without an explicit SYNCPOINT; platform descriptor defaults and numeric option masks are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "transaction": "CDRD",
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2033
            }
          ]
        }
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": ""
        }
      },
      "then": {
        "messages": [],
        "output_contains": [],
        "data_changes": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            {
              "api": "MQOPEN",
              "queue": "CARD.DEMO.ERROR",
              "QMGR-HANDLE-CONN": 0,
              "MQOD-OBJECTQMGRNAME": "                                                ",
              "option_constants": [
                "MQOO-OUTPUT",
                "MQOO-PASS-ALL-CONTEXT",
                "MQOO-FAIL-IF-QUIESCING"
              ]
            },
            {
              "api": "CICS RETRIEVE"
            },
            {
              "api": "MQOPEN",
              "queue": "CARD.DEMO.REQUEST.DATE",
              "QMGR-HANDLE-CONN": 0,
              "MQOD-OBJECTQMGRNAME": "                                                ",
              "option_constants": [
                "MQOO-INPUT-SHARED",
                "MQOO-SAVE-ALL-CONTEXT",
                "MQOO-FAIL-IF-QUIESCING"
              ]
            },
            {
              "api": "MQOPEN",
              "queue": "CARD.DEMO.REPLY.DATE",
              "QMGR-HANDLE-CONN": 0,
              "MQOD-OBJECTQMGRNAME": "                                                ",
              "option_constants": [
                "MQOO-OUTPUT",
                "MQOO-PASS-ALL-CONTEXT",
                "MQOO-FAIL-IF-QUIESCING"
              ]
            },
            {
              "api": "MQGET",
              "MQ-HCONN": 0,
              "MQ-HOBJ": 11,
              "MQ-BUFFER-LENGTH": 1000,
              "MQGMO-WAITINTERVAL": 5000,
              "MQMD-MSGID_constant": "MQMI-NONE",
              "MQMD-CORRELID_constant": "MQCI-NONE",
              "option_constants": [
                "MQGMO-SYNCPOINT",
                "MQGMO-FAIL-IF-QUIESCING",
                "MQGMO-CONVERT",
                "MQGMO-WAIT"
              ]
            },
            {
              "api": "MQCLOSE",
              "MQ-HCONN": 0,
              "MQ-HOBJ": 11,
              "option_constant": "MQCO-NONE"
            },
            {
              "api": "MQCLOSE",
              "MQ-HCONN": 0,
              "MQ-HOBJ": 12,
              "option_constant": "MQCO-NONE"
            },
            {
              "api": "MQCLOSE",
              "MQ-HCONN": 0,
              "MQ-HOBJ": 10,
              "option_constant": "MQCO-NONE"
            },
            {
              "api": "CICS RETURN"
            }
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:13-23",
        "app/app-vsam-mq/cbl/CODATE01.cbl:129-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:175-271",
        "app/app-vsam-mq/cbl/CODATE01.cbl:283-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-523"
      ]
    },
    {
      "id": "unknown-function-and-nonnumeric-key-still-reply",
      "purpose": "Ignore an unknown WS-FUNC, nonnumeric WS-KEY, and client reply queue as the source does; copy the supplied IDs into MQPUT and omit platform-generated descriptor metadata.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "initial_storage": {
            "MQ-MSG-COUNT": "000000000"
          },
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-DATA-LENGTH": 15,
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-REPLYTOQ": "CLIENT.REPLY                                    "
            },
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2033
            }
          ]
        }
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
              "prefix": "SYSTEM DATE : 06-10-2022SYSTEM TIME : 10:00:00",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-REPLYTOQ": "CLIENT.REPLY                                    "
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
        "output_contains": [],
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
        "app/app-vsam-mq/cbl/CODATE01.cbl:145-147",
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-279",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-324",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "drain-zero-length-and-ordinary-requests",
      "purpose": "Produce one reply for every successful MQGET, including a zero-length request, and commit each before reading again as the source does; platform metadata and bytes beyond MQ-DATA-LENGTH are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2024-02-29 00:00:00",
        "platform": {
          "initial_storage": {
            "MQ-MSG-COUNT": "000000000"
          },
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-DATA-LENGTH": 0,
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA",
              "MQMD-REPLYTOQ": "                                                "
            },
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-DATA-LENGTH": 15,
              "body": "DATE00000000001",
              "MQMD-MSGID": "222222222222222222222222",
              "MQMD-CORRELID": "BBBBBBBBBBBBBBBBBBBBBBBB",
              "MQMD-REPLYTOQ": "SECOND.REPLY                                    "
            },
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2033
            }
          ]
        }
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
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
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
              "MQMD-CORRELID": "BBBBBBBBBBBBBBBBBBBBBBBB"
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "output_contains": [],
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
        "app/app-vsam-mq/cbl/CODATE01.cbl:274-324",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "retrieve-failure-reports-cics-responses",
      "purpose": "Report RETRIEVE failure with adjacent eight-digit response values and MQ codes still 00/00000 from the successful error-queue open, as the source does; untouched platform MQMD fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "CICS_RETRIEVE": {
            "WS-CICS-RESP1-CD": 16,
            "WS-CICS-RESP2-CD": 7
          }
        }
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
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "CICS RETRIEVE              RESP: 0000001600000007END  00  00000                                                  ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "output_contains": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:129-159",
        "app/app-vsam-mq/cbl/CODATE01.cbl:258-263",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-440",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "error-queue-open-failure-displays-and-returns",
      "purpose": "DISPLAY the exact 113-character error group and return before RETRIEVE when the error queue cannot be opened; MQ-ERROR-PARA remains blank as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQOPEN": [
            {
              "queue": "CARD.DEMO.ERROR",
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2085
            }
          ]
        }
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": "DATE00000000001"
        }
      },
      "then": {
        "messages": [],
        "output_contains": [
          {
            "source": "DISPLAY MQ-ERR-DISPLAY",
            "length": 113,
            "text": "                           ERR MQOPEN ERR             02  02085  CARD.DEMO.ERROR                                 "
          }
        ],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "DISPLAY MQ-ERR-DISPLAY",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:13-23",
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:129-136",
        "app/app-vsam-mq/cbl/CODATE01.cbl:238-271",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "input-open-warning-is-fatal",
      "purpose": "Treat a non-OK input-open warning as fatal, log it with a blank MQ-ERROR-PARA, and close only the error queue as the source does; platform descriptor defaults are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQOPEN": [
            {
              "queue": "CARD.DEMO.ERROR",
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-HOBJ": 10
            },
            {
              "queue": "CARD.DEMO.REQUEST.DATE",
              "MQ-CONDITION-CODE": 1,
              "MQ-REASON-CODE": 2042
            }
          ]
        }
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
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "                           INP MQOPEN ERR             01  02042  CARD.DEMO.REQUEST.DATE                          ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "output_contains": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:140-162",
        "app/app-vsam-mq/cbl/CODATE01.cbl:171-202",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-440",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "reply-queue-open-failure-closes-input",
      "purpose": "Log failure opening the fixed reply queue and close the input queue under REPLY-QUEUE-OPEN, as the source does; platform descriptor defaults are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQOPEN": [
            {
              "queue": "CARD.DEMO.ERROR",
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-HOBJ": 10
            },
            {
              "queue": "CARD.DEMO.REQUEST.DATE",
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-HOBJ": 11
            },
            {
              "queue": "CARD.DEMO.REPLY.DATE",
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2085
            }
          ]
        }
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
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "                           OUT MQOPEN ERR             02  02085  CARD.DEMO.REPLY.DATE                            ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "output_contains": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:189-194",
        "app/app-vsam-mq/cbl/CODATE01.cbl:204-236",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-440",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "first-get-error-is-logged",
      "purpose": "Log a failed initial MQGET whose reason is not MQRC-NO-MSG-AVAILABLE, then close all three queues; unspecified platform descriptor fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2999
            }
          ]
        }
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
        "output_contains": [],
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
        "app/app-vsam-mq/cbl/CODATE01.cbl:161-167",
        "app/app-vsam-mq/cbl/CODATE01.cbl:283-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454"
      ]
    },
    {
      "id": "get-warning-does-not-generate-date-reply",
      "purpose": "Treat a platform-reported truncation warning as an error rather than process the returned bytes, as the source does; descriptor values returned with the warning are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "input_message_length": 1001,
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 1,
              "MQ-REASON-CODE": 2079,
              "MQ-DATA-LENGTH": 1001
            }
          ]
        }
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": {
            "character": "X",
            "repeat": 1001
          }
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
        "output_contains": [],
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
        "app/app-vsam-mq/cbl/CODATE01.cbl:291-309",
        "app/app-vsam-mq/cbl/CODATE01.cbl:312-337",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454"
      ]
    },
    {
      "id": "later-get-error-follows-committed-reply",
      "purpose": "Keep the explicit SYNCPOINT after a successful reply before reporting the next MQGET failure; platform metadata and final transaction disposition are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "initial_storage": {
            "MQ-MSG-COUNT": "000000000"
          },
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-DATA-LENGTH": 15,
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
            },
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2999
            }
          ]
        }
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
              "prefix": "SYSTEM DATE : 06-10-2022SYSTEM TIME : 10:00:00",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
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
        "output_contains": [],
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
      "id": "reply-put-failure-is-logged-with-request-ids",
      "purpose": "Attempt the reply, log its failure, and terminate before incrementing the count or issuing the loop SYNCPOINT; preserve request IDs in the error MQPUT as the source does when the failed MQPUT leaves them unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "platform": {
          "initial_storage": {
            "MQ-MSG-COUNT": "000000000"
          },
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0,
              "MQ-DATA-LENGTH": 15,
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
            }
          ],
          "MQPUT": [
            {
              "queue": "CARD.DEMO.REPLY.DATE",
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2053,
              "leaves_descriptor_unchanged": true
            },
            {
              "queue": "CARD.DEMO.ERROR",
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          ]
        }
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
              "prefix": "SYSTEM DATE : 06-10-2022SYSTEM TIME : 10:00:00",
              "trailing_spaces": 954
            },
            "descriptor_at_call": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "AAAAAAAAAAAAAAAAAAAAAAAA"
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
        "output_contains": [],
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
        "app/app-vsam-mq/cbl/CODATE01.cbl:319-324",
        "app/app-vsam-mq/cbl/CODATE01.cbl:339-403",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454"
      ]
    },
    {
      "id": "error-put-failure-displays-replacement-error",
      "purpose": "After RETRIEVE failure, DISPLAY the error MQPUT failure with MQ-ERROR-PARA still CICS RETRIEVE and the original response text replaced by MQPUT ERR, as the source does; untouched MQMD fields are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "CICS_RETRIEVE": {
            "WS-CICS-RESP1-CD": 16,
            "WS-CICS-RESP2-CD": 7
          },
          "MQPUT": [
            {
              "queue": "CARD.DEMO.ERROR",
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2053
            }
          ]
        }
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
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "CICS RETRIEVE              RESP: 0000001600000007END  00  00000                                                  ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2053
            }
          }
        ],
        "output_contains": [
          {
            "source": "DISPLAY MQ-ERR-DISPLAY",
            "length": 113,
            "text": "CICS RETRIEVE              MQPUT ERR                  02  02053  CARD.DEMO.ERROR                                 "
          }
        ],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQPUT CARD.DEMO.ERROR",
            "DISPLAY MQ-ERR-DISPLAY",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:145-159",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-440",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-454"
      ]
    },
    {
      "id": "persistent-input-close-failure-reenters-termination",
      "purpose": "Repeatedly attempt the input close without emitting the prepared MQCLOSE ERR or reaching the other closes, as the source does; eventual runtime handling of repeated active PERFORMs is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2033
            }
          ],
          "MQCLOSE": {
            "CARD.DEMO.REQUEST.DATE": {
              "every_call": {
                "MQ-CONDITION-CODE": 2,
                "MQ-REASON-CODE": 2019
              }
            }
          },
          "observation_limit": {
            "input_close_attempts": 3
          }
        }
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": ""
        }
      },
      "then": {
        "messages": [],
        "output_contains": [],
        "exit": {
          "CICS_RETURN_observed": false,
          "explicit_syncpoints": 0,
          "calls_through_observation_limit": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REQUEST.DATE"
          ],
          "source_next_action_if_runtime_continues": "MQCLOSE CARD.DEMO.REQUEST.DATE"
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:189-194",
        "app/app-vsam-mq/cbl/CODATE01.cbl:326-327",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-477"
      ]
    },
    {
      "id": "reply-close-failure-recloses-already-closed-input",
      "purpose": "After a reply-queue close failure, restart termination at the input queue without clearing its open flag, as the source does; subsequent persistent invalid-handle failures and the eventual runtime outcome are observed only to the stated limit.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQGET": [
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2033
            }
          ],
          "MQCLOSE": {
            "CARD.DEMO.REQUEST.DATE": [
              {
                "MQ-CONDITION-CODE": 0,
                "MQ-REASON-CODE": 0
              },
              {
                "MQ-CONDITION-CODE": 2,
                "MQ-REASON-CODE": 2019,
                "repeat_for_later_calls": true
              }
            ],
            "CARD.DEMO.REPLY.DATE": [
              {
                "MQ-CONDITION-CODE": 2,
                "MQ-REASON-CODE": 2019
              }
            ]
          },
          "observation_limit": {
            "input_close_attempts": 3
          }
        }
      },
      "when": {
        "message": {
          "queue": "CARD.DEMO.REQUEST.DATE",
          "body": ""
        }
      },
      "then": {
        "messages": [],
        "output_contains": [],
        "exit": {
          "CICS_RETURN_observed": false,
          "explicit_syncpoints": 0,
          "calls_through_observation_limit": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQOPEN CARD.DEMO.REQUEST.DATE",
            "MQOPEN CARD.DEMO.REPLY.DATE",
            "MQGET",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REPLY.DATE",
            "MQCLOSE CARD.DEMO.REQUEST.DATE",
            "MQCLOSE CARD.DEMO.REQUEST.DATE"
          ],
          "source_next_action_if_runtime_continues": "MQCLOSE CARD.DEMO.REQUEST.DATE"
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:189-194",
        "app/app-vsam-mq/cbl/CODATE01.cbl:223-228",
        "app/app-vsam-mq/cbl/CODATE01.cbl:442-499"
      ]
    },
    {
      "id": "error-close-failure-is-logged-and-retried",
      "purpose": "Log an error-queue close failure through that same queue, retain CICS RETRIEVE in MQ-ERROR-PARA, and retry the close through termination as the source does; platform descriptor metadata is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "CICS_RETRIEVE": {
            "WS-CICS-RESP1-CD": 16,
            "WS-CICS-RESP2-CD": 7
          },
          "MQCLOSE": {
            "CARD.DEMO.ERROR": [
              {
                "MQ-CONDITION-CODE": 2,
                "MQ-REASON-CODE": 2019
              },
              {
                "MQ-CONDITION-CODE": 0,
                "MQ-REASON-CODE": 0
              }
            ]
          }
        }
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
            "queue": "CARD.DEMO.ERROR",
            "MQ-BUFFER-LENGTH": 1000,
            "body": {
              "length": 1000,
              "prefix": "CICS RETRIEVE              RESP: 0000001600000007END  00  00000                                                  ",
              "trailing_spaces": 887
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
              "prefix": "CICS RETRIEVE              MQCLOSE ERR                02  02019  CARD.DEMO.ERROR                                 ",
              "trailing_spaces": 887
            },
            "result": {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          }
        ],
        "output_contains": [],
        "exit": {
          "kind": "CICS RETURN",
          "transid": null,
          "explicit_syncpoints": 0,
          "calls": [
            "MQOPEN CARD.DEMO.ERROR",
            "CICS RETRIEVE",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.ERROR",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE CARD.DEMO.ERROR",
            "CICS RETURN"
          ]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/CODATE01.cbl:58-67",
        "app/app-vsam-mq/cbl/CODATE01.cbl:145-159",
        "app/app-vsam-mq/cbl/CODATE01.cbl:405-454",
        "app/app-vsam-mq/cbl/CODATE01.cbl:501-523"
      ]
    }
  ]
}
```

None. Every PROCEDURE DIVISION paragraph is covered; platform exceptions without source-defined handling and the unreachable GOBACK after CICS RETURN have no independently determined outcome.