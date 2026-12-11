COACCT01 is an MQ-triggered worker: there are no screens, AIDs, account updates, or transfers to another program. All available source and CVACT01Y were read; CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, and CMQTML are missing from `legacy/`, so their constants remain symbolic.

Unless overridden, fixtures supply successful startup, MQPUT and MQCLOSE responses of 0/0, then a non-OK MQGET with `MQRC-NO-MSG-AVAILABLE`. Delivered requests have the descriptor specified below. Message entries describe MQPUT attempts, without assuming durability beyond the explicit syncpoints.

Body fields follow declaration order. Space counts specify exact padding. Account amounts are logical values stored as twelve-byte signed zoned decimals with scale two; platform-specific sign-zone bytes are omitted. Malformed numeric storage, short-message buffer tails, and eventual failures caused by recursive cleanup have no portable outcome determined by these files.

```json
{
  "program": "COACCT01",
  "scenarios": [
    {
      "id": "first-entry-queue-already-empty",
      "purpose": "Open queues before attempting the first GET, then return quietly when another consumer has already drained the triggering message.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "CICS RETRIEVE": {
            "RESP": "NORMAL",
            "MQTM-QNAME": "TEST.ACCT.REQUEST"
          },
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "ordered_calls": [
            {
              "api": "MQOPEN",
              "queue": "CARD.DEMO.ERROR",
              "connection": 0,
              "MQOD-OBJECTQMGRNAME": "                                                ",
              "options": [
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
              "queue": "TEST.ACCT.REQUEST",
              "connection": 0,
              "options": [
                "MQOO-INPUT-SHARED",
                "MQOO-SAVE-ALL-CONTEXT",
                "MQOO-FAIL-IF-QUIESCING"
              ]
            },
            {
              "api": "MQOPEN",
              "queue": "CARD.DEMO.REPLY.ACCT",
              "connection": 0,
              "options": [
                "MQOO-OUTPUT",
                "MQOO-PASS-ALL-CONTEXT",
                "MQOO-FAIL-IF-QUIESCING"
              ]
            },
            {
              "api": "MQGET",
              "queue": "TEST.ACCT.REQUEST",
              "connection": 0,
              "MQ-BUFFER-LENGTH": 1000,
              "MQGMO-WAITINTERVAL": 5000,
              "MQMD-MSGID": "MQMI-NONE",
              "MQMD-CORRELID": "MQCI-NONE",
              "options": [
                "MQGMO-SYNCPOINT",
                "MQGMO-FAIL-IF-QUIESCING",
                "MQGMO-CONVERT",
                "MQGMO-WAIT"
              ]
            },
            {
              "api": "MQCLOSE",
              "queue": "TEST.ACCT.REQUEST",
              "options": ["MQCO-NONE"]
            },
            {
              "api": "MQCLOSE",
              "queue": "CARD.DEMO.REPLY.ACCT",
              "options": ["MQCO-NONE"]
            },
            {
              "api": "MQCLOSE",
              "queue": "CARD.DEMO.ERROR",
              "options": ["MQCO-NONE"]
            }
          ],
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:178-218",
        "app/app-vsam-mq/cbl/COACCT01.cbl:222-322",
        "app/app-vsam-mq/cbl/COACCT01.cbl:334-388",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-619"
      ]
    },
    {
      "id": "account-found",
      "purpose": "Return every selected account field, including inactive status and negative credit, as the source does; omit platform-specific numeric sign-zone bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "absent": false,
            "fields": {
              "ACCT-ID": "00000000001",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CURR-BAL": "0000000123.45",
              "ACCT-CREDIT-LIMIT": "0000010000.00",
              "ACCT-CASH-CREDIT-LIMIT": "0000000500.00",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2030-03-04",
              "ACCT-REISSUE-DATE": "2024-05-06",
              "ACCT-CURR-CYC-CREDIT": "-0000000067.89",
              "ACCT-CURR-CYC-DEBIT": "0000000000.00",
              "ACCT-ADDR-ZIP": "99999     ",
              "ACCT-GROUP-ID": "G1        "
            }
          }
        ],
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "MQGET descriptor": {
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "222222222222222222222222",
            "MQMD-REPLYTOQ": "IGNORED.REPLY"
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001IGNORED REQUEST SUFFIX"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "descriptor": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "222222222222222222222222",
              "MQMD-FORMAT": "MQFMT-STRING",
              "MQMD-CODEDCHARSETID": "MQCCSI-Q-MGR"
            },
            "options": [
              "MQPMO-SYNCPOINT",
              "MQPMO-DEFAULT-CONTEXT",
              "MQPMO-FAIL-IF-QUIESCING"
            ],
            "body": {
              "layout": "WS-ACCT-RESPONSE",
              "fields": {
                "WS-ACCT-LBL": "ACCOUNT ID : ",
                "WS-ACCT-ID": "00000000001",
                "WS-STATUS-LBL": "ACCOUNT STATUS : ",
                "WS-ACCT-ACTIVE-STATUS": "N",
                "WS-CURR-BAL-LBL": "BALANCE : ",
                "WS-ACCT-CURR-BAL": "0000000123.45",
                "WS-CRDT-LMT-LBL": "CREDIT LIMIT : ",
                "WS-ACCT-CREDIT-LIMIT": "0000010000.00",
                "WS-CASH-LIMIT-LBL": "CASH LIMIT : ",
                "WS-ACCT-CASH-CREDIT-LIMIT": "0000000500.00",
                "WS-OPEN-DATE-LBL": "OPEN DATE : ",
                "WS-ACCT-OPEN-DATE": "2020-01-02",
                "WS-EXPR-DATE-LBL": "EXPR DATE : ",
                "WS-ACCT-EXPIRAION-DATE": "2030-03-04",
                "WS-REISSUE-DT-LBL": "REIS DATE : ",
                "WS-ACCT-REISSUE-DATE": "2024-05-06",
                "WS-CURR-CYC-CREDIT-LBL": "CREDIT BAL : ",
                "WS-ACCT-CURR-CYC-CREDIT": "-0000000067.89",
                "WS-CURR-CYC-DEBIT-LBL": "DEBIT BAL : ",
                "WS-ACCT-CURR-CYC-DEBIT": "0000000000.00",
                "WS-ACCT-GRP-LBL": "GROUP ID : ",
                "WS-ACCT-GROUP-ID": "G1        "
              },
              "record_length": 252,
              "right_padding_spaces": 748,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ": [
            {
              "DATASET": "ACCTDAT ",
              "RIDFLD": "00000000001",
              "KEYLENGTH": 11,
              "LENGTH": 300,
              "RESP": "NORMAL"
            }
          ],
          "CICS SYNCPOINT count": 1,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:109-169",
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-375",
        "app/app-vsam-mq/cbl/COACCT01.cbl:390-427",
        "app/app-vsam-mq/cbl/COACCT01.cbl:462-491",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550",
        "app/cpy/CVACT01Y.cpy:4-17"
      ]
    },
    {
      "id": "account-not-found",
      "purpose": "Return the missing account key without a FUNCTION suffix; platform-generated request identifiers are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "absent": true
          }
        ],
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST"
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000001",
              "text_length": 48,
              "right_padding_spaces": 952,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ": [
            {
              "DATASET": "ACCTDAT ",
              "RIDFLD": "00000000001",
              "KEYLENGTH": 11,
              "LENGTH": 300,
              "RESP": "NOTFND"
            }
          ],
          "CICS SYNCPOINT count": 1,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-330",
        "app/app-vsam-mq/cbl/COACCT01.cbl:390-435",
        "app/app-vsam-mq/cbl/COACCT01.cbl:467-491",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "zero-account-key",
      "purpose": "Reject INQA with an all-zero key without reading ACCTDAT; platform-generated request identifiers are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST"
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000000"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000000FUNCTION : INQA",
              "text_length": 63,
              "right_padding_spaces": 937,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 1,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:109-112",
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-330",
        "app/app-vsam-mq/cbl/COACCT01.cbl:390-394",
        "app/app-vsam-mq/cbl/COACCT01.cbl:448-456",
        "app/app-vsam-mq/cbl/COACCT01.cbl:467-491"
      ]
    },
    {
      "id": "unsupported-function",
      "purpose": "Reject an update-like function even with a positive key; platform-generated request identifiers are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST"
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "UPDA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000001FUNCTION : UPDA",
              "text_length": 63,
              "right_padding_spaces": 937,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 1,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:390-394",
        "app/app-vsam-mq/cbl/COACCT01.cbl:448-456",
        "app/app-vsam-mq/cbl/COACCT01.cbl:467-491",
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-330"
      ]
    },
    {
      "id": "lowercase-function",
      "purpose": "Reject lowercase inqa without case normalization, as the source does; platform-generated request identifiers are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST"
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "inqa00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000001FUNCTION : inqa",
              "text_length": 63,
              "right_padding_spaces": 937,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 1,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:393",
        "app/app-vsam-mq/cbl/COACCT01.cbl:448-456",
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-330"
      ]
    },
    {
      "id": "account-read-error",
      "purpose": "Log an unexpected READ response and terminate; truncate the error text as the source does, omitting platform-generated request identifiers.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "CICS READ ACCTDAT": {
            "WS-RESP-CD": 16,
            "WS-REAS-CD": 123
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "ERROR WHILE READING ACCTF",
                "MQ-APPL-CONDITION-CODE": "16",
                "MQ-APPL-REASON-CODE": "00123",
                "MQ-APPL-QUEUE-NAME": "TEST.ACCT.REQUEST                               "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ": [
            {
              "DATASET": "ACCTDAT ",
              "RIDFLD": "00000000001",
              "KEYLENGTH": 11,
              "LENGTH": 300
            }
          ],
          "reply_queue MQPUT count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:58-67",
        "app/app-vsam-mq/cbl/COACCT01.cbl:393-406",
        "app/app-vsam-mq/cbl/COACCT01.cbl:437-445",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "error-queue-open-fails",
      "purpose": "DISPLAY the error when the error queue cannot open, then return before RETRIEVE or any other queue operation.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQOPEN CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2085
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "DISPLAY": [
            {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "ERR MQOPEN ERR           ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02085",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.ERROR                                 "
              },
              "filler_between_fields": "  ",
              "length": 113
            }
          ],
          "CICS RETRIEVE count": 0,
          "MQGET count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:13-23",
        "app/app-vsam-mq/cbl/COACCT01.cbl:58-67",
        "app/app-vsam-mq/cbl/COACCT01.cbl:185-191",
        "app/app-vsam-mq/cbl/COACCT01.cbl:289-322",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "retrieve-fails",
      "purpose": "Report the RETRIEVE failure with the misspelled paragraph name and zero RESP2 display, as the source does; initial MQ descriptor values are platform-supplied and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "CICS RETRIEVE": {
            "WS-CICS-RESP1-CD": 16,
            "WS-CICS-RESP2-CD": 77
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "CICS RETREIVE            ",
                "MQ-APPL-RETURN-MESSAGE": "RESP: 0000001600000000END",
                "MQ-APPL-CONDITION-CODE": "00",
                "MQ-APPL-REASON-CODE": "00000",
                "MQ-APPL-QUEUE-NAME": "                                                "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "input_queue MQOPEN count": 0,
          "reply_queue MQOPEN count": 0,
          "MQGET count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": ["CARD.DEMO.ERROR"],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:26-30",
        "app/app-vsam-mq/cbl/COACCT01.cbl:185-210",
        "app/app-vsam-mq/cbl/COACCT01.cbl:310-314",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "input-queue-open-fails",
      "purpose": "Log input-open failure and close only the error queue; initial MQ descriptor values are platform-supplied and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "MQOPEN TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2085
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "INP MQOPEN ERR           ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02085",
                "MQ-APPL-QUEUE-NAME": "TEST.ACCT.REQUEST                               "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "reply_queue MQOPEN count": 0,
          "MQGET count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": ["CARD.DEMO.ERROR"],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:196-213",
        "app/app-vsam-mq/cbl/COACCT01.cbl:222-253",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "reply-queue-open-fails",
      "purpose": "Log reply-open failure and close input and error queues; initial MQ descriptor values are platform-supplied and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "MQOPEN CARD.DEMO.REPLY.ACCT": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2085
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "OUT MQOPEN ERR           ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02085",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.REPLY.ACCT                            "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "MQGET count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:240-245",
        "app/app-vsam-mq/cbl/COACCT01.cbl:255-287",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "get-warning-is-fatal",
      "purpose": "Treat any non-OK GET other than NO-MSG-AVAILABLE as an error, even a warning with returned data; descriptor values after failed GET are platform-supplied and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 1,
            "MQ-REASON-CODE": 2079,
            "MQ-BUFFER": "INQA00000000001"
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "INP MQGET ERR:           ",
                "MQ-APPL-CONDITION-CODE": "01",
                "MQ-APPL-REASON-CODE": "02079",
                "MQ-APPL-QUEUE-NAME": "TEST.ACCT.REQUEST                               "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ count": 0,
          "reply_queue MQPUT count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:334-388",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "reply-put-fails",
      "purpose": "Log reply-put failure and terminate before a syncpoint; descriptor values potentially changed by failed MQPUT are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "MQGET descriptor": {
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "222222222222222222222222"
          },
          "MQPUT CARD.DEMO.REPLY.ACCT": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2053
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000000"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": false,
            "descriptor": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "222222222222222222222222"
            },
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000000FUNCTION : INQA",
              "text_length": 63,
              "right_padding_spaces": 937,
              "length": 1000
            }
          },
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "MQPUT ERR                ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02053",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.REPLY.ACCT                            "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:363-375",
        "app/app-vsam-mq/cbl/COACCT01.cbl:448-456",
        "app/app-vsam-mq/cbl/COACCT01.cbl:467-499",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-550"
      ]
    },
    {
      "id": "error-put-also-fails",
      "purpose": "DISPLAY the error-queue PUT failure rather than retrying that PUT; initial MQ descriptor values are platform-supplied and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "MQOPEN TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2085
          },
          "MQPUT CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2009
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": false,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "INP MQOPEN ERR           ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02085",
                "MQ-APPL-QUEUE-NAME": "TEST.ACCT.REQUEST                               "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "DISPLAY": [
            {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "MQPUT ERR                ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02009",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.ERROR                                 "
              },
              "filler_between_fields": "  ",
              "length": 113
            }
          ],
          "MQGET count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "MQCLOSE order": ["CARD.DEMO.ERROR"]
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:246-252",
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-550"
      ]
    },
    {
      "id": "drain-backlog-and-clear-shorter-reply",
      "purpose": "Process successive requests in one task, preserve each request identity, and clear the longer previous reply before constructing the shorter reply, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "ACCTDAT",
            "key": "00000000001",
            "absent": true
          }
        ],
        "queued_after_stimulus": [
          {
            "queue": "TEST.ACCT.REQUEST",
            "body": "INQA00000000001",
            "descriptor": {
              "MQMD-MSGID": "333333333333333333333333",
              "MQMD-CORRELID": "444444444444444444444444"
            }
          }
        ],
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET descriptor": {
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "222222222222222222222222"
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000000"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "descriptor": {
              "MQMD-MSGID": "111111111111111111111111",
              "MQMD-CORRELID": "222222222222222222222222"
            },
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000000FUNCTION : INQA",
              "text_length": 63,
              "right_padding_spaces": 937,
              "length": 1000
            }
          },
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.REPLY.ACCT",
            "accepted": true,
            "descriptor": {
              "MQMD-MSGID": "333333333333333333333333",
              "MQMD-CORRELID": "444444444444444444444444"
            },
            "body": {
              "text": "INVALID REQUEST PARAMETERS ACCT ID : 00000000001",
              "text_length": 48,
              "right_padding_spaces": 952,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "ordered_processing_calls": [
            "MQGET first request",
            "MQPUT first reply",
            "CICS SYNCPOINT",
            "MQGET second request",
            "CICS READ ACCTDAT key 00000000001",
            "MQPUT second reply",
            "CICS SYNCPOINT",
            "MQGET NO-MSG-AVAILABLE"
          ],
          "MQGET count": 3,
          "CICS READ count": 1,
          "CICS SYNCPOINT count": 2,
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:214-218",
        "app/app-vsam-mq/cbl/COACCT01.cbl:325-388",
        "app/app-vsam-mq/cbl/COACCT01.cbl:390-435",
        "app/app-vsam-mq/cbl/COACCT01.cbl:448-470",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-550"
      ]
    },
    {
      "id": "input-close-fails-once-then-recovers",
      "purpose": "Re-enter termination after an input-close error and retry the input close without reporting MQCLOSE ERR, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          },
          "MQCLOSE TEST.ACCT.REQUEST responses": [
            {
              "MQ-CONDITION-CODE": 2,
              "MQ-REASON-CODE": 2195
            },
            {
              "MQ-CONDITION-CODE": 0,
              "MQ-REASON-CODE": 0
            }
          ]
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "transfer": {
          "kind": "RETURN"
        },
        "output_contains": {
          "MQCLOSE order": [
            "TEST.ACCT.REQUEST",
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "CARD.DEMO.ERROR"
          ],
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:377-378",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-573"
      ]
    },
    {
      "id": "persistent-input-close-error",
      "purpose": "Repeatedly re-enter termination while input close keeps failing, as the source does; eventual platform failure and its code are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          },
          "every MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2019
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "exit": {
          "normal_CICS_RETURN_reached": false,
          "while_fixture_responses_continue": true
        },
        "output_contains": {
          "repeating_call": {
            "api": "MQCLOSE",
            "queue": "TEST.ACCT.REQUEST",
            "handle": "the original saved INPUT-QUEUE-HANDLE"
          },
          "reply_queue MQCLOSE count": 0,
          "error_queue MQCLOSE count": 0,
          "CICS READ count": 0,
          "CICS SYNCPOINT count": 0,
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:244-245",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-573"
      ]
    },
    {
      "id": "reply-close-error-restarts-with-stale-input-handle",
      "purpose": "After reply close fails, retry the already closed input handle because flags remain set, as the source does; eventual platform failure is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          },
          "first MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "MQCLOSE CARD.DEMO.REPLY.ACCT": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2195
          },
          "subsequent MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2019
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [],
        "data_changes": [],
        "exit": {
          "normal_CICS_RETURN_reached": false,
          "while_fixture_responses_continue": true
        },
        "output_contains": {
          "MQCLOSE prefix": [
            "TEST.ACCT.REQUEST",
            "CARD.DEMO.REPLY.ACCT",
            "TEST.ACCT.REQUEST"
          ],
          "thereafter_repeating_MQCLOSE": "TEST.ACCT.REQUEST",
          "error_queue MQCLOSE count": 0,
          "CICS SYNCPOINT count": 0,
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:244-245",
        "app/app-vsam-mq/cbl/COACCT01.cbl:278-279",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-595"
      ]
    },
    {
      "id": "error-close-fails-and-error-put-succeeds",
      "purpose": "Log error-queue close failure and re-enter termination with uncleared flags, as the source does; descriptor values after empty GET and eventual platform failure are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          },
          "first MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "MQCLOSE CARD.DEMO.REPLY.ACCT": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "MQCLOSE CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2195
          },
          "MQPUT CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "subsequent MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2019
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": true,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "MQCLOSE ERR              ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02195",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.ERROR                                 "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "normal_CICS_RETURN_reached": false,
          "while_fixture_responses_continue": true
        },
        "output_contains": {
          "ordered_call_prefix": [
            "MQCLOSE TEST.ACCT.REQUEST",
            "MQCLOSE CARD.DEMO.REPLY.ACCT",
            "MQCLOSE CARD.DEMO.ERROR",
            "MQPUT CARD.DEMO.ERROR",
            "MQCLOSE TEST.ACCT.REQUEST"
          ],
          "thereafter_repeating_MQCLOSE": "TEST.ACCT.REQUEST",
          "CICS SYNCPOINT count": 0,
          "DISPLAY count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:501-528",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-573",
        "app/app-vsam-mq/cbl/COACCT01.cbl:597-619"
      ]
    },
    {
      "id": "error-close-fails-and-error-put-fails",
      "purpose": "DISPLAY the failed diagnostic PUT before recursive cleanup, as the source does; descriptor values and eventual platform failure are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "MQTM-QNAME": "TEST.ACCT.REQUEST",
          "first MQGET": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"
          },
          "first MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "MQCLOSE CARD.DEMO.REPLY.ACCT": {
            "MQ-CONDITION-CODE": 0,
            "MQ-REASON-CODE": 0
          },
          "MQCLOSE CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2195
          },
          "MQPUT CARD.DEMO.ERROR": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2009
          },
          "subsequent MQCLOSE TEST.ACCT.REQUEST": {
            "MQ-CONDITION-CODE": 2,
            "MQ-REASON-CODE": 2019
          }
        }
      },
      "when": {
        "message": {
          "queue": "TEST.ACCT.REQUEST",
          "body": "INQA00000000001"
        }
      },
      "then": {
        "messages": [
          {
            "api": "MQPUT",
            "queue": "CARD.DEMO.ERROR",
            "accepted": false,
            "body": {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "MQCLOSE ERR              ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02195",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.ERROR                                 "
              },
              "filler_between_fields": "  ",
              "record_length": 113,
              "right_padding_spaces": 887,
              "length": 1000
            }
          }
        ],
        "data_changes": [],
        "exit": {
          "normal_CICS_RETURN_reached": false,
          "while_fixture_responses_continue": true
        },
        "output_contains": {
          "DISPLAY": [
            {
              "layout": "MQ-ERR-DISPLAY",
              "fields": {
                "MQ-ERROR-PARA": "                         ",
                "MQ-APPL-RETURN-MESSAGE": "MQPUT ERR                ",
                "MQ-APPL-CONDITION-CODE": "02",
                "MQ-APPL-REASON-CODE": "02009",
                "MQ-APPL-QUEUE-NAME": "CARD.DEMO.ERROR                                 "
              },
              "filler_between_fields": "  ",
              "length": 113
            }
          ],
          "ordered_call_prefix": [
            "MQCLOSE TEST.ACCT.REQUEST",
            "MQCLOSE CARD.DEMO.REPLY.ACCT",
            "MQCLOSE CARD.DEMO.ERROR",
            "MQPUT CARD.DEMO.ERROR",
            "DISPLAY MQ-ERR-DISPLAY",
            "MQCLOSE TEST.ACCT.REQUEST"
          ],
          "thereafter_repeating_MQCLOSE": "TEST.ACCT.REQUEST",
          "CICS SYNCPOINT count": 0
        }
      },
      "evidence": [
        "app/app-vsam-mq/cbl/COACCT01.cbl:505-535",
        "app/app-vsam-mq/cbl/COACCT01.cbl:538-573",
        "app/app-vsam-mq/cbl/COACCT01.cbl:597-619"
      ]
    }
  ]
}
```

- None: every executable paragraph is represented.