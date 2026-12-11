These are independent batch runs; there are no screens, AID keys, or program transfers. Stores use PCB names because the active source supplies no DD or dataset bindings.

`ims_responses` scripts successive `CBLTDLI` replies; `record_index` selects a zero-based `given.data` entry. `messages` records the complete ordered call trace, with `using` naming the arguments. Hex values specify complete literal record bytes, including FILLER. `output_contains` lists all DISPLAY records in order; lengths exclude platform line terminators.

`data_changes` records successful ISRT calls; platform commit, rollback, and failed-call side effects are unspecified. Normal RETURN-CODE is unassigned. The malformed-account scenario assumes the same-picture packed MOVE preceding validation does not trigger platform numeric checking.

```json
{
  "program": "DBUNLDGS",
  "scenarios": [
    {
      "id": "first-entry-empty-database",
      "purpose": "First entry prints the date, ignores SYSIN, and ends on root GB without inserts; normal RETURN-CODE is omitted because the source does not assign it.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "SYSIN": "99 00001 00001 Y ",
        "pcbs": {"PAUT-PCB-STATUS": "BA"},
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "GB"}}
        ]
      },
      "when": {"run": true, "parm": "DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N"},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:159-194",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-225",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:249-256",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:338-355"
      ]
    },
    {
      "id": "copy-roots-and-children-verbatim",
      "purpose": "Negative and zero numeric account IDs pass; all other bytes, including invalid numeric payloads and FILLER, are copied as the source does; child GE is cleared before the next root and the child-loop flag is reset; normal RETURN-CODE is unassigned.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "PAUTBPCB",
            "key": "-12345678901",
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "12345678901DE2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2",
                "length": 100
              }
            },
            "absent": false
          },
          {
            "store": "PAUTBPCB",
            "key": {"PA-ACCT-ID": "-12345678901", "occurrence": 1},
            "fields": {
              "PENDING-AUTH-DETAILS": {
                "hex": "C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1",
                "length": 200
              }
            },
            "absent": false
          },
          {
            "store": "PAUTBPCB",
            "key": {"PA-ACCT-ID": "-12345678901", "occurrence": 2},
            "fields": {
              "PENDING-AUTH-DETAILS": {
                "hex": "C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2",
                "length": 200
              }
            },
            "absent": false
          },
          {
            "store": "PAUTBPCB",
            "key": "+00000000000",
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000000CE3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3",
                "length": 100
              }
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 0},
          {"function": "ISRT", "pcb": "PASFLPCB", "returns": {"PASFL-PCB-STATUS": "  "}},
          {"function": "GNP ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 1},
          {"function": "ISRT", "pcb": "PADFLPCB", "returns": {"PADFL-PCB-STATUS": "  "}},
          {"function": "GNP ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 2},
          {"function": "ISRT", "pcb": "PADFLPCB", "returns": {"PADFL-PCB-STATUS": "  "}},
          {"function": "GNP ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "GE"}},
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 3},
          {"function": "ISRT", "pcb": "PASFLPCB", "returns": {"PASFL-PCB-STATUS": "  "}},
          {"function": "GNP ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "GE"}},
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "GB"}}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PASFLPCB", "PENDING-AUTH-SUMMARY"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PADFLPCB", "PENDING-AUTH-DETAILS"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PADFLPCB", "PENDING-AUTH-DETAILS"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PASFLPCB", "PENDING-AUTH-SUMMARY"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [
          {
            "store": "PASFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "12345678901DE2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2E2",
                "length": 100
              }
            }
          },
          {
            "store": "PADFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-DETAILS": {
                "hex": "C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1",
                "length": 200
              }
            }
          },
          {
            "store": "PADFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-DETAILS": {
                "hex": "C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2C2",
                "length": 200
              }
            }
          },
          {
            "store": "PASFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000000CE3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3",
                "length": 100
              }
            }
          }
        ],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CHILD SEG FLAG GE : Y", "length": 21},
          {"text": "CHILD SEG FLAG GE : Y", "length": 21},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:170-179",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:267-295",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-334",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
        "app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy:20-25"
      ]
    },
    {
      "id": "nonnumeric-account-is-silently-skipped",
      "purpose": "An invalid packed digit fails PA-ACCT-ID IS NUMERIC and silently skips both inserts and all GNP calls, as the source does; assumes the preceding same-picture MOVE does not trap; normal RETURN-CODE is unassigned.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "PAUTBPCB",
            "key": {"hex": "0000000000AC"},
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "0000000000ACE5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5E5",
                "length": 100
              }
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 0},
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "GB"}}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:232-256",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19"
      ]
    },
    {
      "id": "root-ge-is-fatal",
      "purpose": "A root GN returning GE is fatal rather than normal end-of-database, as the source does; PAUT-KEYFB is fixed by the stub.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {
            "function": "GN  ",
            "pcb": "PAUTBPCB",
            "returns": {
              "PAUT-PCB-STATUS": "GE",
              "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "AUTH SUM  GN FAILED  :GE", "length": 24},
          {
            "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
            "length": 277
          },
          {"text": "DBUNLDGS ABENDING ...", "length": 21}
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
        "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
      ]
    },
    {
      "id": "root-fw-is-fatal",
      "purpose": "Every root status other than spaces or GB is fatal (FW here), despite the unused STATUS-OK definition, as the source does; PAUT-KEYFB is fixed by the stub.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {
            "function": "GN  ",
            "pcb": "PAUTBPCB",
            "returns": {
              "PAUT-PCB-STATUS": "FW",
              "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "AUTH SUM  GN FAILED  :FW", "length": 24},
          {
            "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
            "length": 277
          },
          {"text": "DBUNLDGS ABENDING ...", "length": 21}
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:100-109",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:232-256",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
        "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
      ]
    },
    {
      "id": "child-gb-is-fatal",
      "purpose": "Every child status other than spaces or GE is fatal (GB here), after the parent insert has succeeded, as the source does; PAUT-KEYFB is fixed by the stub.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "PAUTBPCB",
            "key": "+00000000001",
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000001CE4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4",
                "length": 100
              }
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 0},
          {"function": "ISRT", "pcb": "PASFLPCB", "returns": {"PASFL-PCB-STATUS": "  "}},
          {
            "function": "GNP ",
            "pcb": "PAUTBPCB",
            "returns": {
              "PAUT-PCB-STATUS": "GB",
              "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PASFLPCB", "PENDING-AUTH-SUMMARY"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}}
        ],
        "data_changes": [
          {
            "store": "PASFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000001CE4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4",
                "length": 100
              }
            }
          }
        ],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "GNP CALL FAILED  :GB", "length": 20},
          {
            "text": "KFB AREA IN CHILD:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
            "length": 273
          },
          {"text": "DBUNLDGS ABENDING ...", "length": 21}
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:232-246",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:267-295",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
        "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
      ]
    },
    {
      "id": "parent-gsam-insert-fails",
      "purpose": "Every nonblank parent ISRT status is fatal (FW here); no child call or closing display follows, as the source does; PASFL-KEYFB is fixed by the stub.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "PAUTBPCB",
            "key": "+00000000001",
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000001CE4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4",
                "length": 100
              }
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 0},
          {
            "function": "ISRT",
            "pcb": "PASFLPCB",
            "returns": {
              "PASFL-PCB-STATUS": "FW",
              "PASFL-KEYFB": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PASFLPCB", "PENDING-AUTH-SUMMARY"]}
        ],
        "data_changes": [],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "GSAM PARENT FAIL :FW", "length": 20},
          {
            "text": "KFB AREA IN GSAM:0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789",
            "length": 117
          },
          {"text": "DBUNLDGS ABENDING ...", "length": 21}
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:236-246",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-315",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
        "app/app-authorization-ims-db2-mq/cpy/PASFLPCB.CPY:20-26"
      ]
    },
    {
      "id": "child-gsam-insert-fails",
      "purpose": "Every nonblank child ISRT status is fatal (FW here), misleadingly displaying GSAM PARENT FAIL as the source does; parent ISRT already succeeded; PADFL-KEYFB is fixed by the stub.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "PAUTBPCB",
            "key": "+00000000001",
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000001CE4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4",
                "length": 100
              }
            },
            "absent": false
          },
          {
            "store": "PAUTBPCB",
            "key": {"PA-ACCT-ID": "+00000000001", "occurrence": 1},
            "fields": {
              "PENDING-AUTH-DETAILS": {
                "hex": "C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1C1",
                "length": 200
              }
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "ims_responses": [
          {"function": "GN  ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 0},
          {"function": "ISRT", "pcb": "PASFLPCB", "returns": {"PASFL-PCB-STATUS": "  "}},
          {"function": "GNP ", "pcb": "PAUTBPCB", "returns": {"PAUT-PCB-STATUS": "  "}, "record_index": 1},
          {
            "function": "ISRT",
            "pcb": "PADFLPCB",
            "returns": {
              "PADFL-PCB-STATUS": "FW",
              "PADFL-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"call": "CBLTDLI", "using": ["GN  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PASFLPCB", "PENDING-AUTH-SUMMARY"]},
          {"call": "CBLTDLI", "using": ["GNP ", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 "], "input_fields": {"PAUT-PCB-STATUS": "  "}},
          {"call": "CBLTDLI", "using": ["ISRT", "PADFLPCB", "PENDING-AUTH-DETAILS"]}
        ],
        "data_changes": [
          {
            "store": "PASFLPCB", "operation": "INSERT", "key": null,
            "fields": {
              "PENDING-AUTH-SUMMARY": {
                "hex": "00000000001CE4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4E4",
                "length": 100
              }
            }
          }
        ],
        "output_contains": [
          {"text": "STARTING PROGRAM DBUNLDGS::", "length": 27},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "GSAM PARENT FAIL :FW", "length": 20},
          {
            "text": "KFB AREA IN GSAM:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
            "length": 272
          },
          {"text": "DBUNLDGS ABENDING ...", "length": 21}
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:236-246",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:276-283",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:319-334",
        "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
        "app/app-authorization-ims-db2-mq/cpy/PADFLPCB.CPY:20-26"
      ]
    }
  ]
}
```

9999-EXIT — `app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:365-366`: unreachable because 9999-ABEND executes GOBACK at line 363.