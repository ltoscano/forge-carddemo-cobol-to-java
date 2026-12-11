These are source-derived batch scenarios; there are no screens, AID keys, or application transfers. INFILE1 is `AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO`; INFILE2 is `AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO`.

`io` is a strict, ordered command/response script. File entries are `[operation, DD, file-status, optional-record-ordinal]`. Database entries are `["CBLTDLI", function, PCB, area, SSA, response-fields]`. Every entry must be consumed, with no additional commands. Before every GU, `PAUT-PCB-STATUS` must contain two spaces. Qualified SSAs contain `PAUTSUM0`, `(`, `ACCNTID `, `EQ`, the specified six-byte packed `QUAL-SSA-KEY-VALUE`, and `)`.

Input-file `key` values below identify sequential record ordinals, not indexed-file keys. INFILE1 fields use CIPAUSMY; `CHILD-SEG-REC` uses CIPAUDTY. Unspecified fixture fields may contain arbitrary valid values. Successful insert expectations enumerate all fields, including FILLER. Messages are complete ordered DISPLAY payloads; lengths exclude platform line terminators, and spaces are significant.

Normal return codes, IMS transaction durability, runtime file cleanup, and unspecified PCB fields are omitted because the source does not determine them. A failed parent GU is silently skipped: its apparent failure handler is nested inside the success branch.

```json
{
  "program": "PAUDBLOD",
  "scenarios": [
    {
      "id": "first-entry-empty-input-files",
      "purpose": "First entry displays the date, opens both inputs, reads both EOFs, closes both, and returns; normal return code is omitted because the source does not assign it.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "absent": true}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:164-187",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-358"
      ]
    },
    {
      "id": "load-root-then-child-verbatim",
      "purpose": "Accept space file statuses and insert both complete records verbatim, including negative amounts, declined/expired/fraud flags and fillers, as the source does; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "INFILE1",
            "key": "1",
            "fields": {
              "PA-ACCT-ID": "+12345678901",
              "PA-CUST-ID": "123456789",
              "PA-AUTH-STATUS": "A",
              "PA-ACCOUNT-STATUS": ["01", "02", "03", "04", "05"],
              "PA-CREDIT-LIMIT": "+000010000.25",
              "PA-CASH-LIMIT": "+000002500.50",
              "PA-CREDIT-BALANCE": "-000000123.45",
              "PA-CASH-BALANCE": "+000000067.89",
              "PA-APPROVED-AUTH-CNT": "+0007",
              "PA-DECLINED-AUTH-CNT": "+0003",
              "PA-APPROVED-AUTH-AMT": "+000000111.22",
              "PA-DECLINED-AUTH-AMT": "+000000033.44",
              "FILLER": "RRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRR"
            },
            "absent": false
          },
          {
            "store": "INFILE2",
            "key": "1",
            "fields": {
              "ROOT-SEG-KEY": "+12345678901",
              "CHILD-SEG-REC": {
                "PA-AUTH-DATE-9C": "+22161",
                "PA-AUTH-TIME-9C": "+123456789",
                "PA-AUTH-ORIG-DATE": "220610",
                "PA-AUTH-ORIG-TIME": "101112",
                "PA-CARD-NUM": "4111111111111111",
                "PA-AUTH-TYPE": "AUTH",
                "PA-CARD-EXPIRY-DATE": "2501",
                "PA-MESSAGE-TYPE": "010000",
                "PA-MESSAGE-SOURCE": "POS001",
                "PA-AUTH-ID-CODE": "A12345",
                "PA-AUTH-RESP-CODE": "05",
                "PA-AUTH-RESP-REASON": "ABCD",
                "PA-PROCESSING-CODE": "123456",
                "PA-TRANSACTION-AMT": "-0000000123.45",
                "PA-APPROVED-AMT": "+0000000000.00",
                "PA-MERCHANT-CATAGORY-CODE": "5999",
                "PA-ACQR-COUNTRY-CODE": "840",
                "PA-POS-ENTRY-MODE": "07",
                "PA-MERCHANT-ID": "MERCHANT0000001",
                "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
                "PA-MERCHANT-CITY": "ABCDEFGHIJKLM",
                "PA-MERCHANT-STATE": "NY",
                "PA-MERCHANT-ZIP": "100010001",
                "PA-TRANSACTION-ID": "TRANSACTION0001",
                "PA-MATCH-STATUS": "E",
                "PA-AUTH-FRAUD": "F",
                "PA-FRAUD-RPT-DATE": "20220609",
                "FILLER": "DDDDDDDDDDDDDDDDD"
              }
            },
            "absent": false
          },
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+12345678901"}, "absent": true},
          {
            "store": "PAUTDTL1",
            "key": {
              "PA-ACCT-ID": "+12345678901",
              "PA-AUTH-DATE-9C": "+22161",
              "PA-AUTH-TIME-9C": "+123456789"
            },
            "absent": true
          }
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "  "],
          ["OPEN INPUT", "INFILE2", "  "],
          ["READ", "INFILE1", "  ", "1"],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 ", {"PAUT-PCB-STATUS": "  "}],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "  ", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+12345678901"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "  "}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "  "],
          ["CLOSE", "INFILE2", "  "]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": " *******************************", "length": 32},
          {"text": " *******************************", "length": 32},
          {"text": "ROOT INSERT SUCCESS    ", "length": 23},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT INSERTED SUCCESS", "length": 30},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [
          {
            "store": "PAUTSUM0",
            "operation": "INSERT",
            "key": {"PA-ACCT-ID": "+12345678901"},
            "fields": {
              "PA-ACCT-ID": "+12345678901",
              "PA-CUST-ID": "123456789",
              "PA-AUTH-STATUS": "A",
              "PA-ACCOUNT-STATUS": ["01", "02", "03", "04", "05"],
              "PA-CREDIT-LIMIT": "+000010000.25",
              "PA-CASH-LIMIT": "+000002500.50",
              "PA-CREDIT-BALANCE": "-000000123.45",
              "PA-CASH-BALANCE": "+000000067.89",
              "PA-APPROVED-AUTH-CNT": "+0007",
              "PA-DECLINED-AUTH-CNT": "+0003",
              "PA-APPROVED-AUTH-AMT": "+000000111.22",
              "PA-DECLINED-AUTH-AMT": "+000000033.44",
              "FILLER": "RRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRR"
            }
          },
          {
            "store": "PAUTDTL1",
            "operation": "INSERT",
            "key": {
              "PA-ACCT-ID": "+12345678901",
              "PA-AUTH-DATE-9C": "+22161",
              "PA-AUTH-TIME-9C": "+123456789"
            },
            "fields": {
              "PA-AUTH-DATE-9C": "+22161",
              "PA-AUTH-TIME-9C": "+123456789",
              "PA-AUTH-ORIG-DATE": "220610",
              "PA-AUTH-ORIG-TIME": "101112",
              "PA-CARD-NUM": "4111111111111111",
              "PA-AUTH-TYPE": "AUTH",
              "PA-CARD-EXPIRY-DATE": "2501",
              "PA-MESSAGE-TYPE": "010000",
              "PA-MESSAGE-SOURCE": "POS001",
              "PA-AUTH-ID-CODE": "A12345",
              "PA-AUTH-RESP-CODE": "05",
              "PA-AUTH-RESP-REASON": "ABCD",
              "PA-PROCESSING-CODE": "123456",
              "PA-TRANSACTION-AMT": "-0000000123.45",
              "PA-APPROVED-AMT": "+0000000000.00",
              "PA-MERCHANT-CATAGORY-CODE": "5999",
              "PA-ACQR-COUNTRY-CODE": "840",
              "PA-POS-ENTRY-MODE": "07",
              "PA-MERCHANT-ID": "MERCHANT0000001",
              "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
              "PA-MERCHANT-CITY": "ABCDEFGHIJKLM",
              "PA-MERCHANT-STATE": "NY",
              "PA-MERCHANT-ZIP": "100010001",
              "PA-TRANSACTION-ID": "TRANSACTION0001",
              "PA-MATCH-STATUS": "E",
              "PA-AUTH-FRAUD": "F",
              "PA-FRAUD-RPT-DATE": "20220609",
              "FILLER": "DDDDDDDDDDDDDDDDD"
            }
          }
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:43-48",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-127",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
        "app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy:18-25"
      ]
    },
    {
      "id": "duplicate-root-is-not-replaced",
      "purpose": "An II root insert displays the duplicate message and continues without replacing existing values; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "key": "1", "fields": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000999999.99"}, "absent": false},
          {"store": "INFILE2", "absent": true},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-CREDIT-LIMIT": "+000000001.00"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "00", "1"],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": " *******************************", "length": 32},
          {"text": " *******************************", "length": 32},
          {"text": "ROOT SEGMENT ALREADY IN DB", "length": 26},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-187",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "root-insert-fw-returns-sixteen",
      "purpose": "FW is fatal for root ISRT despite the unused STATUS-OK condition naming it, as the source does; every status other than spaces or II takes this path, and platform cleanup is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "key": "1", "fields": {"PA-ACCT-ID": "+00000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "absent": true}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "00", "1"],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 ", {"PAUT-PCB-STATUS": "FW"}]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": " *******************************", "length": 32},
          {"text": " *******************************", "length": 32},
          {"text": "ROOT INSERT FAILED  :FW", "length": 23},
          {"text": "IMS LOAD ABENDING ...", "length": 21}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:98-107",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366"
      ]
    },
    {
      "id": "duplicate-child-is-not-replaced",
      "purpose": "Find a parent already in the database and tolerate child ISRT II without changing the child or parent; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {
            "store": "INFILE2",
            "key": "1",
            "fields": {
              "ROOT-SEG-KEY": "+00000000001",
              "CHILD-SEG-REC": {
                "PA-AUTH-DATE-9C": "+22161",
                "PA-AUTH-TIME-9C": "+123456789",
                "PA-APPROVED-AMT": "+0000000000.00"
              }
            },
            "absent": false
          },
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {"PA-APPROVED-AUTH-CNT": "+0007"}, "absent": false},
          {
            "store": "PAUTDTL1",
            "key": {"PA-ACCT-ID": "+00000000001", "PA-AUTH-DATE-9C": "+22161", "PA-AUTH-TIME-9C": "+123456789"},
            "fields": {"PA-APPROVED-AMT": "+0000000042.10"},
            "absent": false
          }
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000001"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT ALREADY IN DB", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-127",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-35"
      ]
    },
    {
      "id": "child-insert-error-returns-sixteen",
      "purpose": "A child ISRT status other than spaces or II prints the complete 255-byte feedback area and returns 16 without the outer ROOT GU CALL FAIL message, as the source does; platform cleanup is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {
            "store": "INFILE2",
            "key": "1",
            "fields": {
              "ROOT-SEG-KEY": "+00000000001",
              "CHILD-SEG-REC": {"PA-AUTH-DATE-9C": "+22161", "PA-AUTH-TIME-9C": "+123456789"}
            },
            "absent": false
          },
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000001"}, {"PAUT-PCB-STATUS": "  "}],
          [
            "CBLTDLI",
            "ISRT",
            "PAUTBPCB",
            "PENDING-AUTH-DETAILS",
            "PAUTDTL1 ",
            {
              "PAUT-PCB-STATUS": "GP",
              "PAUT-KEYFB": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789ABCDE"
            }
          ]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "INSERT CALL FAIL FOR CHILD:GP", "length": 29},
          {
            "text": "KFB AREA IN CHILD:0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789ABCDE",
            "length": 273
          },
          {"text": "IMS LOAD ABENDING ...", "length": 21}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:321-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366",
        "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
      ]
    },
    {
      "id": "missing-parent-is-silently-skipped",
      "purpose": "Skip a GE parent lookup without a failure message, then use the next record's different parent key, as the source does; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "+00000000001"}, "absent": false},
          {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "absent": true},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000001"}, {"PAUT-PCB-STATUS": "GE"}],
          ["READ", "INFILE2", "00", "2"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000002"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT ALREADY IN DB", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-119",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:321-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "other-nonblank-parent-statuses-are-silently-skipped",
      "purpose": "GU statuses FW, II and BA all skip child insertion without retry or error messages, as the source does; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "+00000000001"}, "absent": false},
          {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
          {"store": "INFILE2", "key": "3", "fields": {"ROOT-SEG-KEY": "+00000000003"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000001"}, {"PAUT-PCB-STATUS": "FW"}],
          ["READ", "INFILE2", "00", "2"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000002"}, {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "00", "3"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000003"}, {"PAUT-PCB-STATUS": "BA"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:98-107",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "invalid-packed-parent-key-is-silently-skipped",
      "purpose": "A packed parent key containing an invalid digit causes no database call or validation message, and processing continues with the next record, as the source does; normal return code is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": {"hex": "A0000000001C"}}, "absent": false},
          {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["READ", "INFILE2", "00", "2"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000002"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT ALREADY IN DB", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:46-48",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:321-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "negative-numeric-parent-key-is-used",
      "purpose": "A valid negative packed parent key passes IS NUMERIC and is used without a positive-range check, as the source does; normal return code is platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "-00000000001"}, "absent": false},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "-00000000001"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "00", "1"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "-00000000001"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT ALREADY IN DB", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:47-48",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-119",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "root-read-error-displays-and-continues",
      "purpose": "A non-EOF root read error ignores the returned buffer, displays an error, and attempts the next READ instead of returning 16, as the source does; normal return code is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "key": "1", "fields": {"PA-ACCT-ID": "+00000000001"}, "absent": false},
          {"store": "INFILE1", "key": "2", "fields": {"PA-ACCT-ID": "+00000000002"}, "absent": false},
          {"store": "INFILE2", "absent": true},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "04", "1"],
          ["READ", "INFILE1", "00", "2"],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-SUMMARY", "PAUTSUM0 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR READING ROOT SEG INFILE", "length": 29},
          {"text": " *******************************", "length": 32},
          {"text": " *******************************", "length": 32},
          {"text": "ROOT SEGMENT ALREADY IN DB", "length": 26},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "child-read-error-displays-and-continues",
      "purpose": "A non-EOF child read error ignores the returned buffer and continues reading without a database call for that buffer, as the source does; normal return code is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "+00000000001"}, "absent": false},
          {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
          {"store": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "absent": false}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "04", "1"],
          ["READ", "INFILE2", "00", "2"],
          ["CBLTDLI", "GU  ", "PAUTBPCB", "PENDING-AUTH-SUMMARY", {"QUAL-SSA-KEY-VALUE": "+00000000002"}, {"PAUT-PCB-STATUS": "  "}],
          ["CBLTDLI", "ISRT", "PAUTBPCB", "PENDING-AUTH-DETAILS", "PAUTDTL1 ", {"PAUT-PCB-STATUS": "II"}],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR READING CHILD SEG INFILE", "length": 30},
          {"text": "***************************", "length": 27},
          {"text": "***************************", "length": 27},
          {"text": "GU CALL TO ROOT SEG SUCCESS", "length": 27},
          {"text": "CHILD SEGMENT ALREADY IN DB", "length": 27},
          {"text": "CLOSING THE FILE", "length": 16}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356"
      ]
    },
    {
      "id": "persistent-root-read-error-never-reaches-child-input",
      "purpose": "Persistent non-EOF root READ errors leave the root loop running forever, as the source does; no eventual platform intervention is specified.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          {"repeat": ["READ", "INFILE1", "30"], "times": "forever"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR READING ROOT SEG INFILE", "length": 29, "repeat": "forever"}
        ],
        "data_changes": [],
        "exit": {"kind": "does-not-return"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237"
      ]
    },
    {
      "id": "persistent-child-read-error-never-closes-inputs",
      "purpose": "After root EOF, persistent non-EOF child READ errors leave the child loop running forever without CLOSE, as the source does; platform intervention is unspecified.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [{"store": "INFILE1", "absent": true}],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          {"repeat": ["READ", "INFILE2", "30"], "times": "forever"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR READING CHILD SEG INFILE", "length": 30, "repeat": "forever"}
        ],
        "data_changes": [],
        "exit": {"kind": "does-not-return"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289"
      ]
    },
    {
      "id": "infile1-open-error-returns-sixteen",
      "purpose": "An INFILE1 OPEN status other than spaces or 00 returns 16 before opening INFILE2 or reading either file; runtime cleanup is platform-controlled and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "io": [
          ["OPEN INPUT", "INFILE1", "35"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR IN OPENING INFILE1:35", "length": 27},
          {"text": "IMS LOAD ABENDING ...", "length": 21}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-175",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-207",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366"
      ]
    },
    {
      "id": "infile2-open-error-returns-sixteen",
      "purpose": "An INFILE2 OPEN status other than spaces or 00 returns 16 without explicitly closing already-open INFILE1, as the source does; runtime cleanup is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "35"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "ERROR IN OPENING INFILE2:35", "length": 27},
          {"text": "IMS LOAD ABENDING ...", "length": 21}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK", "RETURN-CODE": 16}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-175",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366"
      ]
    },
    {
      "id": "infile1-close-error-still-closes-infile2",
      "purpose": "An INFILE1 CLOSE error only displays its message and still closes INFILE2, as the source does; the source leaves the return code unassigned.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "absent": true}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "30"],
          ["CLOSE", "INFILE2", "00"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CLOSING THE FILE", "length": 16},
          {"text": "ERROR IN CLOSING 1ST FILE:30", "length": 28}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-358"
      ]
    },
    {
      "id": "infile2-close-error-still-returns",
      "purpose": "An INFILE2 CLOSE error only displays its message and returns without invoking 9999-ABEND, as the source does; the source leaves the return code unassigned.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {"store": "INFILE1", "absent": true},
          {"store": "INFILE2", "absent": true}
        ],
        "io": [
          ["OPEN INPUT", "INFILE1", "00"],
          ["OPEN INPUT", "INFILE2", "00"],
          ["READ", "INFILE1", "10"],
          ["READ", "INFILE2", "10"],
          ["CLOSE", "INFILE1", "00"],
          ["CLOSE", "INFILE2", "30"]
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "messages": [
          {"text": "STARTING PAUDBLOD", "length": 17},
          {"text": "*-------------------------------------*", "length": 39},
          {"text": "TODAYS DATE            :220610", "length": 30},
          {"text": " ", "length": 1},
          {"text": "CLOSING THE FILE", "length": 16},
          {"text": "ERROR IN CLOSING 2ND FILE:30", "length": 28}
        ],
        "data_changes": [],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
        "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-358"
      ]
    }
  ]
}
```

9999-EXIT — `app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:368-369`: unreachable; 9999-ABEND executes GOBACK at line 366, and no statement targets 9999-EXIT.

3100-INSERT-CHILD-SEG, failure arm only — `app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:310-313`: unreachable with normally returning calls; a nonblank GU skips the enclosing success branch, and a failing child ISRT executes GOBACK before returning to this check.