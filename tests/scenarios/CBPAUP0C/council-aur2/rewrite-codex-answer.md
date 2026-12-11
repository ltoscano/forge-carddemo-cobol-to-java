```json
{
  "scenarios": [
    {
      "id": "delete-nonapproved-detail-and-zero-approved-summary",
      "purpose": "Treat the blank response as nonapproved, reduce the buffered declined count to zero and amount to 59.75, and delete the expired child; the subsequent summary DLET after GNP is refused with DJ and EXEC DLI abends U1041 before returning. No checkpoint has occurred, so IMS backs out the child deletion to the initial database state; both records survive unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000001"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-APPROVED-AUTH-AMT": "+000000000.00",
              "PA-DECLINED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-AMT": "+000000080.00"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+00000000001",
              "PA-AUTH-DATE-9C": "+77843",
              "PA-AUTH-TIME-9C": "+000000001"
            },
            "fields": {
              "PA-AUTH-RESP-CODE": "  ",
              "PA-TRANSACTION-AMT": "+0000000020.25",
              "PA-APPROVED-AMT": "+0000000900.00"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "run": true,
        "parm": "05|99999|99999|N|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " "
        ],
        "exit": {
          "kind": "ABEND",
          "ABCODE": "U1041"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-194",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:310-321",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:331-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:30-35"
      ]
    },
    {
      "id": "delete-summary-despite-unexpired-declined-child",
      "purpose": "Attempt to delete the zero-approved summary despite its unexpired declined child because the approved count is tested twice, as the source does; the intervening GNP makes the summary DLET fail with DJ and EXEC DLI abends U1041 before returning. No checkpoint or database change precedes the abend, so backout to the initial database state leaves both records unchanged.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000001"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0000",
              "PA-DECLINED-AUTH-CNT": "+0001",
              "PA-DECLINED-AUTH-AMT": "+000000012.34"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+00000000001",
              "PA-AUTH-DATE-9C": "+77838",
              "PA-AUTH-TIME-9C": "+000000001"
            },
            "fields": {
              "PA-AUTH-RESP-CODE": "05",
              "PA-TRANSACTION-AMT": "+0000000012.34"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "run": true,
        "parm": "05|99999|99999|N|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "repeat": 2,
            "calls": [
              {
                "operation": "GNP",
                "PCB": 2,
                "segment": "PAUTDTL1"
              }
            ]
          },
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|99999|99999|N|",
          "TODAYS DATE            :22161",
          " "
        ],
        "exit": {
          "kind": "ABEND",
          "ABCODE": "U1041"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-194",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:331-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:27-30"
      ]
    },
    {
      "id": "debug-processing-across-two-summaries",
      "purpose": "Display the read and delete debug lines through the first summary's DLET attempt, which fails with DJ after the intervening GNP and causes EXEC DLI to abend U1041 before returning. No checkpoint has occurred, so IMS backs out the first child's deletion to the initial database state; the second summary and the third-GN response are never reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000001"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001",
              "PA-APPROVED-AUTH-AMT": "+000000010.25"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+00000000001",
              "PA-AUTH-DATE-9C": "+77843",
              "PA-AUTH-TIME-9C": "+000000001"
            },
            "fields": {
              "PA-AUTH-RESP-CODE": "00",
              "PA-APPROVED-AMT": "+0000000010.25"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000002"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          },
          {
            "store": "IMS",
            "segment": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+00000000002",
              "PA-AUTH-DATE-9C": "+77837",
              "PA-AUTH-TIME-9C": "+000000001"
            },
            "fields": {
              "PA-AUTH-RESP-CODE": "00"
            }
          }
        ],
        "responses": [
          {
            "command": "GN",
            "resource": "PAUTSUM0",
            "occurrence": 3,
            "response": "GB"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "run": true,
        "parm": "05|99999|99999|Y|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "DLET",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "data_changes": [],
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
          "DEBUG: AUTH SMRY DLET : +00000000001"
        ],
        "exit": {
          "kind": "ABEND",
          "ABCODE": "U1041"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:138-165",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-194",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:207-209",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:219-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:251-271",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:280-296",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:306-346",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-30"
      ]
    },
    {
      "id": "checkpoint-frequency-is-an-alphanumeric-comparison",
      "purpose": "Compare the eight-digit counter against '00001   ', taking the first periodic checkpoint after root 1000; IMS loses position, so the next GN successfully retrieves root 1 again and the run repeats without end. Messages and output cover only the prefix through that GN; no final checkpoint or totals are reached.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": {
                "first": "+00000000001",
                "last": "+00000001000",
                "step": "00000000001"
              }
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "platform": "Under IMS, each successful periodic CHKP loses database position, so this run repeats roots 1 through 1000 without end."
      },
      "when": {
        "run": true,
        "parm": "05|00001|00000|N|"
      },
      "then": {
        "messages": [
          {
            "repeat": 1000,
            "calls": [
              {
                "operation": "GN",
                "PCB": 2,
                "segment": "PAUTSUM0"
              },
              {
                "operation": "GNP",
                "PCB": 2,
                "segment": "PAUTDTL1"
              }
            ]
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          },
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00001|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000"
        ],
        "exit": {
          "kind": "does-not-return"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-processing-counter-resets",
      "purpose": "Reset the processing counter after the checkpoint at root 1000, then successfully reread root 1 because IMS has lost position; subsequent cycles process roots 1 through 1000 again, never reaching roots 1001 through 2000 or the end. Messages and output stop at the first GN after the first periodic checkpoint.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": {
                "first": "+00000000001",
                "last": "+00000002000",
                "step": "00000000001"
              }
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "platform": "Under IMS, each successful periodic CHKP loses database position, so this run repeats roots 1 through 1000 without end and never reaches roots 1001 through 2000."
      },
      "when": {
        "run": true,
        "parm": "05|00001|00000|N|"
      },
      "then": {
        "messages": [
          {
            "repeat": 1000,
            "calls": [
              {
                "operation": "GN",
                "PCB": 2,
                "segment": "PAUTSUM0"
              },
              {
                "operation": "GNP",
                "PCB": 2,
                "segment": "PAUTDTL1"
              }
            ]
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          },
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00001|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00001000, APP ID - 00000001000"
        ],
        "exit": {
          "kind": "does-not-return"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "checkpoint-display-frequency-and-counter-reset",
      "purpose": "Keep the five zero characters as the processing frequency and checkpoint after processing root 1; IMS loses position and the next GN retrieves root 1 again, repeating without end. The display threshold is not reached at this first checkpoint, so the prefix through the following GN contains only startup output.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": {
                "first": "+00000000001",
                "last": "+00000002000",
                "step": "00000000001"
              }
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "platform": "Under IMS, each successful periodic CHKP loses database position, so this run repeats root 1 without end."
      },
      "when": {
        "run": true,
        "parm": "05|00000|00001|N|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          },
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00000|00001|N|",
          "TODAYS DATE            :22161",
          " "
        ],
        "exit": {
          "kind": "does-not-return"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:51-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:75-77",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "nonnumeric-frequencies-are-not-validated",
      "purpose": "Accept AAAAA without validation; EBCDIC comparisons trigger a periodic checkpoint and success display after processing root 1. IMS loses position and the next GN retrieves that root again, repeating without end; messages and output cover only the prefix through this first post-checkpoint GN.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000001"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          }
        ],
        "clock": "2022-06-10 10:00:00",
        "platform": "Under IMS, each successful periodic CHKP loses database position, so this run repeats root 1 without end."
      },
      "when": {
        "run": true,
        "parm": "05|AAAAA|AAAAA|N|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          },
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          }
        ],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|AAAAA|AAAAA|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001"
        ],
        "exit": {
          "kind": "does-not-return"
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:49-52",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:98-105",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-364"
      ]
    },
    {
      "id": "final-checkpoint-failure-suppresses-totals",
      "purpose": "After the first successful periodic checkpoint, IMS loses position and GN retrieves root 1 a second time; its child GNP returns GE and the second periodic checkpoint receives the injected FW. The checkpoint error branch displays a read count of two and returns through 9999-ABEND with RETURN-CODE 16 before any final checkpoint or totals.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {
            "store": "IMS",
            "segment": "PAUTSUM0",
            "key": {
              "PA-ACCT-ID": "+00000000001"
            },
            "fields": {
              "PA-APPROVED-AUTH-CNT": "+0001"
            }
          }
        ],
        "responses": [
          {
            "command": "CHKP",
            "resource": "RMAD0000",
            "occurrence": 2,
            "response": "FW"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "run": true,
        "parm": "05|00000|00000|N|"
      },
      "then": {
        "messages": [
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          },
          {
            "operation": "GN",
            "PCB": 2,
            "segment": "PAUTSUM0"
          },
          {
            "operation": "GNP",
            "PCB": 2,
            "segment": "PAUTDTL1"
          },
          {
            "operation": "CHKP",
            "WK-CHKPT-ID": "RMAD0000"
          }
        ],
        "data_changes": [],
        "output_contains": [
          "STARTING PROGRAM CBPAUP0C::",
          "*-------------------------------------*",
          "CBPAUP0C PARM RECEIVED :05|00000|00000|N|",
          "TODAYS DATE            :22161",
          " ",
          "CHKP SUCCESS: AUTH COUNT - +00000001, APP ID - 00000000001",
          "CHKP FAILED: DIBSTAT - FW, REC COUNT - +00000002, APP ID - 00000000001",
          "CBPAUP0C ABENDING ..."
        ],
        "exit": {
          "kind": "GOBACK",
          "RETURN-CODE": 16
        }
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:144-180",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:186-206",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:223-241",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:255-265",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:355-370",
        "app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl:377-383"
      ]
    }
  ],
  "notes": [
    "delete-nonapproved-detail-and-zero-approved-summary: Replaced successful deletion and totals with U1041 at the summary DLET; backout restores the earlier child deletion because no checkpoint occurred.",
    "delete-summary-despite-unexpired-declined-child: Replaced successful summary deletion with U1041 after the intervening GNP; both records remain unchanged and only startup output precedes the abend.",
    "debug-processing-across-two-summaries: Truncated calls and debug output at the first summary DLET, expected U1041 and child-deletion backout, and retained the unused third-GN response unchanged.",
    "checkpoint-frequency-is-an-alphanumeric-comparison: Replaced termination with endless repetition after the checkpoint at root 1000; added platform and retained only calls and output through the first post-checkpoint GN.",
    "checkpoint-processing-counter-resets: Replaced advancement to root 2000 with endless cycles over roots 1 through 1000; added platform and limited observations to the first post-checkpoint GN.",
    "checkpoint-display-frequency-and-counter-reset: Replaced the completed scan and later displays with endless rereads of root 1; added platform and retained only the first checkpoint prefix, before any success display.",
    "nonnumeric-frequencies-are-not-validated: Preserved the EBCDIC comparison behavior but replaced termination with endless rereads of root 1; added platform and retained one success display through the first post-checkpoint GN.",
    "final-checkpoint-failure-suppresses-totals: The injected second CHKP failure occurs at a periodic checkpoint after rereading root 1, so added the second GNP and changed the failure read count to two while retaining GOBACK with RETURN-CODE 16."
  ]
}
```