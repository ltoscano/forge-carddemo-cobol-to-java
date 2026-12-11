Unbounded repetition cannot be expressed by individual `occurrence` values. In `persistent-input-close-error`, every input close must return `2`/`2019`; in `reply-close-error-restarts-with-stale-input-handle` and both `error-close-fails-and-error-put-*` scenarios, every input close from occurrence 2 onward must do so. The JSON encodes the first two such failures; preserving the unlimited repetition requires harness support beyond the supplied format.

```json
{
  "program": "COACCT01",
  "given": {
    "first-entry-queue-already-empty": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}}
      ]
    },
    "account-found": {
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
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {
          "command": "MQGET",
          "resource": "TEST.ACCT.REQUEST",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "222222222222222222222222",
            "MQMD-REPLYTOQ": "IGNORED.REPLY"
          }
        }
      ]
    },
    "account-not-found": {
      "commarea": null,
      "data": [
        {
          "store": "ACCTDAT",
          "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
          "key": "00000000001",
          "absent": true
        }
      ],
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}}
      ]
    },
    "zero-account-key": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}}
      ]
    },
    "unsupported-function": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}}
      ]
    },
    "lowercase-function": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}}
      ]
    },
    "account-read-error": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "READ", "resource": "ACCTDAT", "occurrence": 1, "response": 16, "detail": {"RESP2": 123}}
      ]
    },
    "error-queue-open-fails": {
      "commarea": null,
      "responses": [
        {"command": "MQOPEN", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2085}}
      ]
    },
    "retrieve-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": 16, "detail": {"RESP2": 77}}
      ]
    },
    "input-queue-open-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQOPEN", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2085}}
      ]
    },
    "reply-queue-open-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQOPEN", "resource": "CARD.DEMO.REPLY.ACCT", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2085}}
      ]
    },
    "get-warning-is-fatal": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 1, "detail": {"MQ-REASON-CODE": 2079, "MQ-BUFFER": "INQA00000000001"}}
      ]
    },
    "reply-put-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {
          "command": "MQGET",
          "resource": "TEST.ACCT.REQUEST",
          "occurrence": 1,
          "response": 0,
          "detail": {
            "MQ-REASON-CODE": 0,
            "MQMD-MSGID": "111111111111111111111111",
            "MQMD-CORRELID": "222222222222222222222222"
          }
        },
        {"command": "MQPUT", "resource": "CARD.DEMO.REPLY.ACCT", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2053}}
      ]
    },
    "error-put-also-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQOPEN", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2085}},
        {"command": "MQPUT", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2009}}
      ]
    },
    "input-close-fails-once-then-recovers": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2195}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 2, "response": 0, "detail": {"MQ-REASON-CODE": 0}}
      ]
    },
    "persistent-input-close-error": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2019}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 2, "response": 2, "detail": {"MQ-REASON-CODE": 2019}}
      ]
    },
    "reply-close-error-restarts-with-stale-input-handle": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "CARD.DEMO.REPLY.ACCT", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2195}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 2, "response": 2, "detail": {"MQ-REASON-CODE": 2019}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 3, "response": 2, "detail": {"MQ-REASON-CODE": 2019}}
      ]
    },
    "error-close-fails-and-error-put-succeeds": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "CARD.DEMO.REPLY.ACCT", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2195}},
        {"command": "MQPUT", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 2, "response": 2, "detail": {"MQ-REASON-CODE": 2019}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 3, "response": 2, "detail": {"MQ-REASON-CODE": 2019}}
      ]
    },
    "error-close-fails-and-error-put-fails": {
      "commarea": null,
      "responses": [
        {"command": "RETRIEVE", "resource": "MQTM", "occurrence": 1, "response": "NORMAL", "detail": {"MQTM-QNAME": "TEST.ACCT.REQUEST"}},
        {"command": "MQGET", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": "MQRC-NO-MSG-AVAILABLE"}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "CARD.DEMO.REPLY.ACCT", "occurrence": 1, "response": 0, "detail": {"MQ-REASON-CODE": 0}},
        {"command": "MQCLOSE", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2195}},
        {"command": "MQPUT", "resource": "CARD.DEMO.ERROR", "occurrence": 1, "response": 2, "detail": {"MQ-REASON-CODE": 2009}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 2, "response": 2, "detail": {"MQ-REASON-CODE": 2019}},
        {"command": "MQCLOSE", "resource": "TEST.ACCT.REQUEST", "occurrence": 3, "response": 2, "detail": {"MQ-REASON-CODE": 2019}}
      ]
    }
  }
}
```