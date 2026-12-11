This is a batch program: `when.parm` below supplies the 17-byte `SYSIN` record. There are no screens, AID keys, commareas, or transfers. Fixtures use EBCDIC 037 comparison and COBOL numeric display conventions; the source does not assign a normal return code, so it is omitted.

`IMS` is the store name from `data/stores.json`; `segment` identifies its segments. Keys supply their named fields; a detail’s `PA-ACCT-ID` identifies its parent. Unspecified fixture fields contain numeric zero or spaces. Key ranges are inclusive.

`messages` records the ordered DL/I interface calls; `repeat` expands its calls in place. Successful commands return two spaces, exhausted summary reads return `GB`, and exhausted detail reads return `GE`, unless `given.ims_responses` overrides the numbered call. `output_contains` lists the complete expected DISPLAY records, preserving padding.

`data_changes` lists successful explicit deletion requests; fields on a summary DELETE describe its `FROM` buffer. IMS cascading and rollback behavior cannot be established from these files and are not asserted.

```json
{
  "program": "CBPAUP0C",
  "scenarios": [
    {
      "id": "first-entry-empty-database",
      "purpose": "Initialize from SYSIN, accept summary GB as end of database, and take a final checkpoint; normal RETURN-CODE is unspecified and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:75-77",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370"
      ]
    },
    {
      "id": "retain-recent-and-future-details",
      "purpose": "Retain details aged four days and minus one day, without changing their summary.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0002", "PA-APPROVED-AUTH-AMT": "+000000100.00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77837", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000060.00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000040.00"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"repeat": 3, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-35"
      ]
    },
    {
      "id": "delete-approved-at-exact-expiry-without-replacing-summary",
      "purpose": "Delete an approved detail at exactly five days even when matched and fraud-confirmed; leave the stored summary count +0002 and amount +000000100.00 unchanged, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0002",
              "PA-APPROVED-AUTH-AMT": "+000000100.00",
              "PA-DECLINED-AUTH-CNT": "+0003",
              "PA-DECLINED-AUTH-AMT": "+000000090.00"
            }
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {
              "PA-AUTH-RESP-CODE": "00",
              "PA-APPROVED-AMT": "+0000000040.00",
              "PA-TRANSACTION-AMT": "+0000000075.00",
              "PA-MATCH-STATUS": "M",
              "PA-AUTH-FRAUD": "F"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-35",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:45-52"
      ]
    },
    {
      "id": "delete-nonapproved-detail-and-zero-approved-summary",
      "purpose": "Treat a blank response as nonapproved, subtract its transaction amount rather than approved amount, and delete the summary with the adjusted FROM buffer.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000000.00",
              "PA-DECLINED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-AMT": "+000000080.00"
            }
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {
              "PA-AUTH-RESP-CODE": "  ",
              "PA-TRANSACTION-AMT": "+0000000020.25",
              "PA-APPROVED-AMT": "+0000000900.00"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          },
          {
            "store": "IMS", "segment": "PAUTSUM0", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000000.00",
              "PA-DECLINED-AUTH-CNT": "+0000",
              "PA-DECLINED-AUTH-AMT": "+000000059.75"
            }
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:147-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-35"
      ]
    },
    {
      "id": "delete-summary-despite-unexpired-declined-child",
      "purpose": "Delete a zero-approved summary despite its nonzero declined count and unexpired child, because the approved count is tested twice, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-DECLINED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-AMT": "+000000012.34"
            }
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "05", "PA-TRANSACTION-AMT": "+0000000012.34"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"repeat": 2, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTSUM0", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-DECLINED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-AMT": "+000000012.34"
            }
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30"
      ]
    },
    {
      "id": "debug-processing-across-two-summaries",
      "purpose": "Emit all four debug messages using counters before each read; detail GB ends only the child loop, and processing continues to the next summary GN.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000010.25"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.25"}
          },
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000002"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000002", "PA-AUTH-DATE-9C": "+77837", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          }
        ],
        "ims_responses": [{"call": 9, "DIBSTAT": "GB"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|Y|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          },
          {
            "store": "IMS", "segment": "PAUTSUM0", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0000", "PA-APPROVED-AUTH-AMT": "+000000000.00"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|Y|",
          "TODAYS DATE            :22161",
          " ",
          "DEBUG: AUTH SMRY READ : +00000000",
          "DEBUG: AUTH DTL READ : +00000000",
          "DEBUG: AUTH DTL DLET : +00000000001",
          "DEBUG: AUTH DTL READ : +00000001",
          "DEBUG: AUTH SMRY DLET : +00000000001",
          "DEBUG: AUTH SMRY READ : +00000001",
          "DEBUG: AUTH DTL READ : +00000001",
          "DEBUG: AUTH DTL READ : +00000002",
          "DEBUG: AUTH SMRY READ : +00000002",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000002",
          "# SUMMARY REC DELETED :+00000001",
          "# TOTAL DETAILS READ  :+00000002",
          "# DETAILS REC DELETED :+00000001",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:207-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:219-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:251-271",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:306-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-30"
      ]
    },
    {
      "id": "clear-delete-qualification-for-next-detail",
      "purpose": "Clear the deletion flag when an unexpired detail follows an expired one, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0002", "PA-APPROVED-AUTH-AMT": "+000000100.00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000040.00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000060.00"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"repeat": 2, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321"
      ]
    },
    {
      "id": "invalid-expiry-defaults-to-five-without-validation-message",
      "purpose": "Default a nonnumeric expiry to five days, deleting the five-day detail and retaining the four-day detail without a validation diagnostic.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77842", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "A5|99999|99999|n|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"repeat": 2, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :A5|99999|99999|n|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:189-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321"
      ]
    },
    {
      "id": "zero-expiry-deletes-today-but-retains-future",
      "purpose": "Accept numeric zero as the expiry, deleting today's detail while retaining tomorrow's detail.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77837", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "00|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"repeat": 2, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :00|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321"
      ]
    },
    {
      "id": "year-boundary-uses-raw-yyddd-subtraction",
      "purpose": "Delete a detail from the previous calendar day because 22001 minus 21365 is 636, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0002"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+78634", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-AUTH-ORIG-DATE": "211231"}
          }
        ],
        "clock": "2022-01-01 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+78634", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22001",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-23"
      ]
    },
    {
      "id": "blank-frequency-fields-receive-defaults",
      "purpose": "Default blank frequencies to alphanumeric '5    ' and '10   ', suppress debug for x, and take no periodic checkpoint after six summaries, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000000006", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|     |     |x|"},
      "then": {
        "messages": [
          {
            "repeat": 6,
            "calls": [
              {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
              {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|     |     |x|",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000006",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-108",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:156-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:189-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "single-zero-frequency-fields-receive-defaults",
      "purpose": "Recognize a single zero padded with spaces as the default-triggering zero comparison, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000000006", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|0    |0    |N|"},
      "then": {
        "messages": [
          {
            "repeat": 6,
            "calls": [
              {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
              {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|0    |0    |N|",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000006",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206"
      ]
    },
    {
      "id": "low-value-frequency-fields-receive-defaults",
      "purpose": "Recognize five LOW-VALUES bytes in either frequency field and apply the defaults, after displaying the original SYSIN bytes.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000000006", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|\u0000\u0000\u0000\u0000\u0000|\u0000\u0000\u0000\u0000\u0000|N|"},
      "then": {
        "messages": [
          {
            "repeat": 6,
            "calls": [
              {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
              {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|\u0000\u0000\u0000\u0000\u0000|\u0000\u0000\u0000\u0000\u0000|N|",
          "TODAYS DATE            :22161",
          " ",
          " ",
          "*-------------------------------------*",
          "# TOTAL SUMMARY READ  :+00000006",
          "# SUMMARY REC DELETED :+00000000",
          "# TOTAL DETAILS READ  :+00000000",
          "# DETAILS REC DELETED :+00000000",
          "*-------------------------------------*",
          " "
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:189-206"
      ]
    },
    {
      "id": "nonnumeric-frequencies-are-not-validated",
      "purpose": "Accept AAAAA without a validation message; EBCDIC comparisons cause a periodic checkpoint and a success display on both checkpoints, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|AAAAA|AAAAA|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|AAAAA|AAAAA|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:49-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:231-233",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-frequency-is-an-alphanumeric-comparison",
      "purpose": "Compare the eight-digit counter against '00001   ': no periodic checkpoint through summary 999, then one at summary 1000, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000001000", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|00001|00000|N|"},
      "then": {
        "messages": [
          {
            "repeat": 999,
            "calls": [
              {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
              {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00001|00000|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:231-233",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-processing-counter-resets",
      "purpose": "Reset the processed-summary counter after a periodic checkpoint, so the next periodic checkpoint occurs at summary 2000 rather than 1001.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000002000", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|00001|00000|N|"},
      "then": {
        "messages": [
          {
            "repeat": 2,
            "calls": [
              {
                "repeat": 1000,
                "calls": [
                  {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
                  {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
                ]
              },
              {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00001|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000",
          "CHKP SUCCESS: AUTH COUNT - +00002000, APP ID - 00000002000",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:231-233",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-display-frequency-and-counter-reset",
      "purpose": "Do not default five zero characters; checkpoint after every summary, display every 1000 checkpoints, reset the display counter, and reuse RMAD0000 throughout.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": {"first": "+00000000001", "last": "+00000002000", "step": "00000000001"}},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|00000|00001|N|"},
      "then": {
        "messages": [
          {
            "repeat": 2000,
            "calls": [
              {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
              {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
              {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
            ]
          },
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00000|00001|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:75-77",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:201-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "first-summary-ge-is-fatal",
      "purpose": "Treat GE on the first summary GN as a failure rather than an empty database; omit final checkpoint and totals.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "ims_responses": [{"call": 1, "DIBSTAT": "GE"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [{"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"}],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " ",
          "AUTH SUMMARY READ FAILED  :GE",
          "SUMMARY READ BEFORE ABEND :+00000000",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-140",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "summary-ge-after-one-summary-is-fatal",
      "purpose": "Report the number of successful summary reads when a later GN returns GE, and stop without a final checkpoint or totals.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "ims_responses": [{"call": 3, "DIBSTAT": "GE"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "summary-fw-is-fatal",
      "purpose": "Reject FW on a summary read even though the unused STATUS-OK condition includes it, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "ims_responses": [{"call": 1, "DIBSTAT": "FW"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [{"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"}],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "detail-read-unavailable-is-fatal-without-retry",
      "purpose": "Abort immediately on detail BA despite the unused RETRY-CONDITION definition, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "ims_responses": [{"call": 2, "DIBSTAT": "BA"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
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
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:89-92",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-146",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-271",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19"
      ]
    },
    {
      "id": "detail-read-fails-after-a-successful-detail",
      "purpose": "Include only successful detail reads in the failure count and stop before summary deletion or checkpointing.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77838", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00"}
          }
        ],
        "ims_responses": [{"call": 3, "DIBSTAT": "FW"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"repeat": 2, "calls": [{"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"}]}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " ",
          "AUTH DETAIL READ FAILED  :FW",
          "SUMMARY AUTH APP ID      :+00000000001",
          "DETAIL READ BEFORE ABEND :+00000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:146-154",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-271",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "detail-delete-nonblank-status-is-fatal",
      "purpose": "Reject FW on detail deletion, leave the deletion unsuccessful, and stop before another detail read or summary deletion.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001", "PA-APPROVED-AUTH-AMT": "+000000010.25"}
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.25"}
          }
        ],
        "ims_responses": [{"call": 3, "DIBSTAT": "FW"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " ",
          "AUTH DETAIL DELETE FAILED :FW",
          "AUTH APP ID               :+00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:147-154",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:284-293",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "summary-delete-fails-after-count-becomes-negative",
      "purpose": "Subtract before deletion, attempt summary deletion with a negative approved count and amount, then abort on GP, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000000.00",
              "PA-DECLINED-AUTH-CNT": "+0002",
              "PA-DECLINED-AUTH-AMT": "+000000050.00"
            }
          },
          {
            "store": "IMS", "segment": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"},
            "fields": {"PA-AUTH-RESP-CODE": "00", "PA-APPROVED-AMT": "+0000000010.25"}
          }
        ],
        "ims_responses": [{"call": 5, "DIBSTAT": "GP"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|99999|99999|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "DLET", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {
            "operation": "DLET", "PCB": 2, "segment": "PAUTSUM0",
            "FROM": {
              "PA-ACCT-ID": "+00000000001",
              "PA-APPROVED-AUTH-CNT": "-0001",
              "PA-APPROVED-AUTH-AMT": "-000000010.25",
              "PA-DECLINED-AUTH-CNT": "+0002",
              "PA-DECLINED-AUTH-AMT": "+000000050.00"
            }
          }
        ],
        "data_changes": [
          {
            "store": "IMS", "segment": "PAUTDTL1", "operation": "DELETE",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+77843", "PA-AUTH-TIME-9C": "+000000001"}
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " ",
          "AUTH SUMMARY DELETE FAILED :GP",
          "AUTH APP ID                :+00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:147-158",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:284-293",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:335-346",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:35"
      ]
    },
    {
      "id": "periodic-checkpoint-failure-stops-before-next-summary",
      "purpose": "Abort on periodic checkpoint BA before reading the second summary, without retry, final checkpoint, or totals.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          },
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000002"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "ims_responses": [{"call": 3, "DIBSTAT": "BA"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|00000|00000|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00000|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP FAILED: DIBSTAT - BA, REC COUNT - +00000001, APP ID - 00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-169",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:231-233",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    },
    {
      "id": "final-checkpoint-failure-suppresses-totals",
      "purpose": "Reject FW on the final checkpoint after an earlier successful periodic checkpoint, preserving its success diagnostic but suppressing totals.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS", "segment": "PAUTSUM0",
            "key": {"PA-ACCT-ID": "+00000000001"},
            "fields": {"PA-APPROVED-AUTH-CNT": "+0001"}
          }
        ],
        "ims_responses": [{"call": 5, "DIBSTAT": "FW"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"run": true, "parm": "05|00000|00000|N|"},
      "then": {
        "messages": [
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "GNP", "PCB": 2, "segment": "PAUTDTL1"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"},
          {"operation": "GN", "PCB": 2, "segment": "PAUTSUM0"},
          {"operation": "CHKP", "WK-CHKPT-ID": "RMAD0000"}
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00000|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001",
          "CHKP FAILED: DIBSTAT - FW, REC COUNT - +00000001, APP ID - 00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:160-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:234-235",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    }
  ]
}
```

9999-EXIT — `app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:385-386`: unreachable because `9999-ABEND` executes `GOBACK` at line 383.