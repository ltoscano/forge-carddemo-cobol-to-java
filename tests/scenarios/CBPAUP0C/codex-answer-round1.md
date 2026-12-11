These are source-derived batch scenarios; there are no screen keys, maps, or program transfers. `when.parm` supplies the 17-character `SYSIN` record, including trailing spaces.

Fixture conventions: unspecified numeric fields are zero and alphanumeric fields are spaces. Roots and their children are returned in listed order. Unless overridden, reads succeed, child exhaustion returns `GE`, root exhaustion returns `GB`, and deletes/checkpoints return two spaces. `key_range` expands inclusively. `messages` describes DL/I requests; its counts are exact. DELETE fields describe the `FROM` buffer, not a replacement record.

Normal return codes, physical numeric DISPLAY encoding, and IMS commit, rollback, and descendant-cascade effects are not determined by the supplied source. Signed DISPLAY values below use logical external-decimal notation with the picture’s digits. Every checkpoint uses `RMAD0000`. Frequency comparisons preserve the source’s alphanumeric comparison rules.

```json
{
  "program": "CBPAUP0C",
  "scenarios": [
    {
      "id": "first-entry-empty-database",
      "purpose": "First entry initializes counters, accepts SYSIN, checkpoints an empty database, and returns; the unset normal RETURN-CODE is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "PCB": 2, "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 0},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000000",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-77",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-235",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370"
      ]
    },
    {
      "id": "retain-recent-and-future-details",
      "purpose": "Four-day-old and future-dated details fail the five-day expiration test; the positive approved count retains the summary.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77837", "PA-AUTH-TIME-9C": "+000000002"}, "fields": {"PA-AUTH-RESP-CODE": "00"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000002",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:142-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296"
      ]
    },
    {
      "id": "delete-approved-at-exact-expiry-without-replacing-summary",
      "purpose": "At exactly five days, delete the approved detail; working totals become +0001 and +000000087.66, but stored summary totals remain unchanged, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0002", "PA-APPROVED-AUTH-AMT": "+000000100.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000012.34", "PA-TRANSACTION-AMT": "+0000000099.99", "PA-MATCH-STATUS": "M", "PA-AUTH-FRAUD": "F"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "DLET", "PCB": 2, "SEGMENT": "PAUTDTL1", "count": 1, "FROM": {"PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001", "PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000012.34", "PA-TRANSACTION-AMT": "+0000000099.99", "PA-MATCH-STATUS": "M", "PA-AUTH-FRAUD": "F"}},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "REPL", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000001",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:20-35",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30"
      ]
    },
    {
      "id": "delete-nonapproved-detail-and-zero-approved-summary",
      "purpose": "A blank response code takes the declined branch and subtracts transaction amount, then deletes the zero-approved summary, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-AMT": "+000000012.34"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77844", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "  ", "PA-TRANSACTION-AMT": "+0000000012.34", "PA-APPROVED-AMT": "+0000000099.99"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77844", "PA-AUTH-TIME-9C": "+000000001"}},
          {"store": "PAUTSUM0", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0000", "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "PCB": 2, "SEGMENT": "PAUTSUM0", "count": 1, "FROM": {"PA-ACCT-ID": "+00000000001", "PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0000", "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-AMT": "+000000000.00"}},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000001",
          "# TOTAL DETAILS READ  :+00000001",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-293",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-345",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-35",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30"
      ]
    },
    {
      "id": "delete-summary-despite-unexpired-declined-child",
      "purpose": "Delete a zero-approved summary despite its positive declined count and unexpired child, as the source does; platform cascade effects are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-AMT": "+000000020.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "05", "PA-TRANSACTION-AMT": "+0000000020.00"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTSUM0", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-CNT": "+0001", "PA-DECLINED-AUTH-AMT": "+000000020.00"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 0},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000001",
          "# TOTAL DETAILS READ  :+00000001",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335-345"
      ]
    },
    {
      "id": "debug-processing-across-two-summaries",
      "purpose": "Emit every debug branch, ignore remaining declined count when deleting a summary, continue after child GB, and reuse RMAD0000 for all checkpoints, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000010.00", "PA-DECLINED-AUTH-CNT": "+0003", "PA-DECLINED-AUTH-AMT": "+000000030.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.00"}},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ],
        "ims_responses": [
          {"command": "GNP", "parent": "+00000000002", "DIBSTAT": "GB"}
        ]
      },
      "when": {"run": true, "parm": "05 00000 00000 Y "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}},
          {"store": "PAUTSUM0", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-APPROVED-AUTH-AMT": "+000000000.00", "PA-DECLINED-AUTH-CNT": "+0003", "PA-DECLINED-AUTH-AMT": "+000000030.00"}}
        ],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 3},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 3},
          {"command": "CHKP", "ID": "RMAD0000", "count": 3, "after_summary_counts": ["00000001", "00000002", "00000002"]}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 00000 00000 Y ",
          "TODAYS DATE            :22161",
          " ",
          "DEBUG: AUTH SMRY READ : +00000000",
          "DEBUG: AUTH DTL READ : +00000000",
          "DEBUG: AUTH DTL DLET : +00000000001",
          "DEBUG: AUTH DTL READ : +00000001",
          "DEBUG: AUTH SMRY DLET : +00000000001",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001",
          "DEBUG: AUTH SMRY READ : +00000001",
          "DEBUG: AUTH DTL READ : +00000001",
          "CHKP SUCCESS: AUTH COUNT - +00000002, APP ID - 00000000002",
          "DEBUG: AUTH SMRY READ : +00000002",
          "CHKP SUCCESS: AUTH COUNT - +00000002, APP ID - 00000000002",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000002",
          "# SUMMARY REC DELETED :+00000001",
          "# TOTAL DETAILS READ  :+00000001",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:75-77",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-107",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:142-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:219-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:284-345",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "clear-delete-qualification-for-next-detail",
      "purpose": "After deleting an expired detail, clear qualification for the following recent detail so it survives.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0003", "PA-APPROVED-AUTH-AMT": "+000000030.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000002"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.00"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "REPL", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000002",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-154",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-316"
      ]
    },
    {
      "id": "invalid-expiry-defaults-to-five-without-validation-message",
      "purpose": "Nonnumeric expiry defaults to five, blank frequencies receive defaults, and an unknown debug flag becomes N without a validation diagnostic, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0003"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000002"}, "fields": {"PA-AUTH-RESP-CODE": "00"}}
        ]
      },
      "when": {"run": true, "parm": "XX             ? "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :XX             ? ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000002",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-108",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:189-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296"
      ]
    },
    {
      "id": "zero-expiry-deletes-today-but-retains-future",
      "purpose": "Numeric 00 is accepted as zero expiry rather than defaulted; today's authorization expires and tomorrow's does not.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77837", "PA-AUTH-TIME-9C": "+000000002"}, "fields": {"PA-AUTH-RESP-CODE": "00"}}
        ]
      },
      "when": {"run": true, "parm": "00 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :00 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000002",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:196-200",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-316"
      ]
    },
    {
      "id": "year-boundary-uses-raw-yyddd-subtraction",
      "purpose": "Treat yesterday's December 31 authorization as 636 days old because 23001 minus 22365 is used directly, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2023-01-01 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77634", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00"}}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77634", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :23001",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000001",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-187",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-289",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-316"
      ]
    },
    {
      "id": "single-zero-frequency-fields-receive-defaults",
      "purpose": "The alphanumeric values '0    ' match numeric literal 0, receive defaults, and produce only the final checkpoint without a success display, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ]
      },
      "when": {"run": true, "parm": "05 0     0     N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 0     0     N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-108",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "low-value-frequency-fields-receive-defaults",
      "purpose": "LOW-VALUES in both frequency fields receive defaults; the original seventeen SYSIN bytes are displayed before normalization.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ]
      },
      "when": {"run": true, "parm": "05 \u0000\u0000\u0000\u0000\u0000 \u0000\u0000\u0000\u0000\u0000 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 \u0000\u0000\u0000\u0000\u0000 \u0000\u0000\u0000\u0000\u0000 N ",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:189-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "nonnumeric-frequencies-are-not-validated",
      "purpose": "Accept ///// without a validation diagnostic; digit counters compare greater than slashes, causing a periodic and a final checkpoint with success displays, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ]
      },
      "when": {"run": true, "parm": "05 ///// ///// N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 2, "after_summary_counts": ["00000001", "00000001"]}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 ///// ///// N ",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000001",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-108",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-frequency-is-an-alphanumeric-comparison",
      "purpose": "With P-CHKP-FREQ 00001, first checkpoint after 1000 summaries because 00001000 exceeds padded '00001   ', as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key_range": {"field": "PA-ACCT-ID", "first": "+00000000001", "last": "+00000001000", "increment": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ]
      },
      "when": {"run": true, "parm": "05 00001 00000 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1001},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1000},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 2, "after_summary_counts": ["00001000", "00001000"]}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 00001 00000 N ",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00001000",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-103",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:228-235",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-display-frequency-and-counter-reset",
      "purpose": "With periodic frequency 00000 and display frequency 00001, display every 1000 checkpoints and reset the display counter, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key_range": {"field": "PA-ACCT-ID", "first": "+00000000001", "last": "+00000002000", "increment": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ]
      },
      "when": {"run": true, "parm": "05 00000 00001 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 2001},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 2000},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 2001}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 00000 00001 N ",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000",
          "CHKP SUCCESS: AUTH COUNT - +00002000, APP ID - 00000002000",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00002000",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-103",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "initial-summary-fw-is-fatal",
      "purpose": "Treat summary GN status FW as fatal despite the unused STATUS-OK condition naming FW, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [],
        "ims_responses": [
          {"command": "GN", "occurrence": 1, "DIBSTAT": "FW"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "count": 0},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "count": 0}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "AUTH SUMMARY READ FAILED  :FW",
          "SUMMARY READ BEFORE ABEND :+00000000",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:83-92",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-142",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383"
      ]
    },
    {
      "id": "summary-ge-after-one-summary-is-fatal",
      "purpose": "A subsequent summary GN returning GE is an error rather than end-of-database, as the source does; no final checkpoint or totals follow.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ],
        "ims_responses": [
          {"command": "GN", "occurrence": 2, "DIBSTAT": "GE"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 2},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "count": 0}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "AUTH SUMMARY READ FAILED  :GE",
          "SUMMARY READ BEFORE ABEND :+00000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:156-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:228-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:263-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383"
      ]
    },
    {
      "id": "detail-read-unavailable-is-fatal-without-retry",
      "purpose": "Detail GNP returning BA reports the current account and read count and returns 16 without retry, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ],
        "ims_responses": [
          {"command": "GNP", "occurrence": 1, "DIBSTAT": "BA"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "count": 0}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "AUTH DETAIL READ FAILED  :BA",
          "SUMMARY AUTH APP ID      :+00000000001",
          "DETAIL READ BEFORE ABEND :+00000000",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-146",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-271",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19"
      ]
    },
    {
      "id": "detail-delete-nonblank-status-is-fatal",
      "purpose": "An expired detail's DLET returning FW is fatal; no successful deletion, following read, summary deletion, or checkpoint occurs.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000010.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.00"}}
        ],
        "ims_responses": [
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "occurrence": 1, "DIBSTAT": "FW"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "PCB": 2, "SEGMENT": "PAUTDTL1", "count": 1, "FROM": {"PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001", "PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.00"}},
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "count": 0},
          {"command": "CHKP", "count": 0}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "AUTH DETAIL DELETE FAILED :FW",
          "AUTH APP ID               :+00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:147-153",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:284-293",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383"
      ]
    },
    {
      "id": "summary-delete-fails-after-count-becomes-negative",
      "purpose": "Allow approved totals to become negative and attempt summary deletion at -0001, then return 16 on GE, as the source does; durability of the earlier detail deletion is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-APPROVED-AUTH-AMT": "+000000010.00"}},
          {"store": "PAUTDTL1", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}, "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000015.00"}}
        ],
        "ims_responses": [
          {"command": "DLET", "SEGMENT": "PAUTSUM0", "occurrence": 1, "DIBSTAT": "GE"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [
          {"store": "PAUTDTL1", "operation": "DELETE", "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}}
        ],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 2},
          {"command": "DLET", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "PCB": 2, "SEGMENT": "PAUTSUM0", "count": 1, "FROM": {"PA-ACCT-ID": "+00000000001", "PA-APPROVED-AUTH-CNT": "-0001", "PA-APPROVED-AUTH-AMT": "-000000005.00", "PA-DECLINED-AUTH-CNT": "+0000", "PA-DECLINED-AUTH-AMT": "+000000000.00"}},
          {"command": "CHKP", "count": 0}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "AUTH SUMMARY DELETE FAILED :GE",
          "AUTH APP ID                :+00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:149-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:284-289",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335-345",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30"
      ]
    },
    {
      "id": "periodic-checkpoint-failure-stops-before-next-summary",
      "purpose": "A periodic checkpoint failure reports the processed count and account and returns 16 before another summary read.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ],
        "ims_responses": [
          {"command": "CHKP", "occurrence": 1, "DIBSTAT": "BA"}
        ]
      },
      "when": {"run": true, "parm": "05 00000 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 1},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 00000 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "CHKP FAILED: DIBSTAT - BA, REC COUNT - +00000001, APP ID - 00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:228-233",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383"
      ]
    },
    {
      "id": "final-checkpoint-failure-suppresses-totals",
      "purpose": "After normal root exhaustion, a final checkpoint failure returns 16 and suppresses the normal totals footer.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}}
        ],
        "ims_responses": [
          {"command": "CHKP", "occurrence": 1, "DIBSTAT": "FH"}
        ]
      },
      "when": {"run": true, "parm": "05 99999 99999 N "},
      "then": {
        "data_changes": [],
        "messages": [
          {"command": "GN", "SEGMENT": "PAUTSUM0", "count": 2},
          {"command": "GNP", "SEGMENT": "PAUTDTL1", "count": 1},
          {"command": "DLET", "count": 0},
          {"command": "CHKP", "ID": "RMAD0000", "count": 1}
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05 99999 99999 N ",
          "TODAYS DATE            :22161",
          " ",
          "CHKP FAILED: DIBSTAT - FH, REC COUNT - +00000001, APP ID - 00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:165-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:234-235",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:380-383"
      ]
    }
  ]
}
```

9999-EXIT — Unreachable: 9999-ABEND executes GOBACK before reaching this paragraph (app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-386).