The two “forever” READ-error sequences cannot be expressed by finite, occurrence-specific responses. They are retained in `platform` as non-runnable placeholders, which requires an exception to your platform restriction. No files were modified.

```json
{
 "program": "PAUDBLOD",
 "scenarios": [
  {
   "id": "first-entry-empty-input-files",
   "purpose": "First entry opens both inputs, reads both EOFs, closes both and returns; the source does not assign the normal return code.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "absent": true}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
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
   "purpose": "Accept space file statuses and insert both complete records verbatim, including negative amounts, declined, expired and fraud flags and fillers, as the source does.",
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
       "PA-ACCOUNT-STATUS": [
        "01",
        "02",
        "03",
        "04",
        "05"
       ],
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
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": {"PA-ACCT-ID": "+12345678901"},
      "fields": {},
      "parent": null,
      "absent": true
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "+12345678901",
       "PA-AUTH-DATE-9C": "+22161",
       "PA-AUTH-TIME-9C": "+123456789"
      },
      "fields": {},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+12345678901"}},
      "absent": true
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "  "},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "  "},
     {
      "command": "READ",
      "resource": "INFILE1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "INFIL1-REC": {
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
      }
     },
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "READ", "resource": "INFILE1", "occurrence": 2, "response": "10"},
     {
      "command": "READ",
      "resource": "INFILE2",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "INFIL2-REC": {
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
       }
      }
     },
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "  "},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "  "}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": "ROOT INSERT SUCCESS    ",
      "length": 23
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT INSERTED SUCCESS",
      "length": 30
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [
     {
      "store": "DDPAUTP0",
      "segment": "PAUTSUM0",
      "operation": "INSERT",
      "key": {
       "PA-ACCT-ID": "+12345678901"
      },
      "fields": {
       "PA-ACCT-ID": "+12345678901",
       "PA-CUST-ID": "123456789",
       "PA-AUTH-STATUS": "A",
       "PA-ACCOUNT-STATUS": [
        "01",
        "02",
        "03",
        "04",
        "05"
       ],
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
      "store": "DDPAUTP0",
      "segment": "PAUTDTL1",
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
    "exit": {
     "kind": "GOBACK"
    }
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
    "app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy:18-25",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "duplicate-root-is-not-replaced",
   "purpose": "An II root insert displays the duplicate message and continues without replacing existing values.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {
      "store": "INFILE1",
      "key": "1",
      "fields": {
       "PA-ACCT-ID": "+00000000001",
       "PA-CREDIT-LIMIT": "+000999999.99"
      },
      "absent": false
     },
     {"store": "INFILE2", "absent": true},
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": {"PA-ACCT-ID": "+00000000001"},
      "fields": {"PA-CREDIT-LIMIT": "+000000001.00"},
      "parent": null,
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "00", "detail": {"INFIL1-REC": {"PA-ACCT-ID": "+00000000001", "PA-CREDIT-LIMIT": "+000999999.99"}}},
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE1", "occurrence": 2, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": "ROOT SEGMENT ALREADY IN DB",
      "length": 26
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-30"
   ]
  },
  {
   "id": "root-insert-fw-returns-sixteen",
   "purpose": "FW is fatal for root ISRT despite the unused STATUS-OK definition accepting it, as the source does; every status except spaces or II takes this branch.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "key": "1", "fields": {"PA-ACCT-ID": "+00000000001"}, "absent": false},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {}, "parent": null, "absent": true}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "00", "detail": {"INFIL1-REC": {"PA-ACCT-ID": "+00000000001"}}},
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "FW", "detail": {"PAUT-PCB-STATUS": "FW"}}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": "ROOT INSERT FAILED  :FW",
      "length": 23
     },
     {
      "text": "IMS LOAD ABENDING ...",
      "length": 21
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:98-107",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-30"
   ]
  },
  {
   "id": "duplicate-child-is-not-replaced",
   "purpose": "Find an existing parent and tolerate child ISRT II without changing either segment or its summary totals.",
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
     {
      "store": "IMS",
      "segment": "PAUTSUM0",
      "key": {"PA-ACCT-ID": "+00000000001"},
      "fields": {"PA-APPROVED-AUTH-CNT": "+0007"},
      "parent": null,
      "absent": false
     },
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "+00000000001",
       "PA-AUTH-DATE-9C": "+22161",
       "PA-AUTH-TIME-9C": "+123456789"
      },
      "fields": {"PA-APPROVED-AMT": "+0000000042.10"},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}},
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {
      "command": "READ",
      "resource": "INFILE2",
      "occurrence": 1,
      "response": "00",
      "detail": {
       "INFIL2-REC": {
        "ROOT-SEG-KEY": "+00000000001",
        "CHILD-SEG-REC": {
         "PA-AUTH-DATE-9C": "+22161",
         "PA-AUTH-TIME-9C": "+123456789",
         "PA-APPROVED-AMT": "+0000000000.00"
        }
       }
      }
     },
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT ALREADY IN DB",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-127",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-35",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "child-insert-error-returns-sixteen",
   "purpose": "A child ISRT status other than spaces or II displays the complete supplied feedback and returns 16 without the outer ROOT GU CALL FAIL diagnostic, as the source does.",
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
        "PA-AUTH-TIME-9C": "+123456789"
       }
      },
      "absent": false
     },
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {}, "parent": null, "absent": false}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {
      "command": "READ",
      "resource": "INFILE2",
      "occurrence": 1,
      "response": "00",
      "detail": {
       "INFIL2-REC": {
        "ROOT-SEG-KEY": "+00000000001",
        "CHILD-SEG-REC": {
         "PA-AUTH-DATE-9C": "+22161",
         "PA-AUTH-TIME-9C": "+123456789"
        }
       }
      }
     },
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {
      "command": "ISRT",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "GP",
      "detail": {
       "PAUT-PCB-STATUS": "GP",
       "PAUT-KEYFB": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789ABCDE"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "INSERT CALL FAIL FOR CHILD:GP",
      "length": 29
     },
     {
      "text": "KFB AREA IN CHILD:0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789ABCDE",
      "length": 273
     },
     {
      "text": "IMS LOAD ABENDING ...",
      "length": 21
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:321-336",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "missing-parent-is-silently-skipped",
   "purpose": "Skip a GE parent lookup without a failure message, then use the next record's different parent key, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "+00000000001"}, "absent": false},
     {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000001"}, "fields": {}, "parent": null, "absent": true},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "fields": {}, "parent": null, "absent": false},
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "+00000000002",
       "PA-AUTH-DATE-9C": "+00000",
       "PA-AUTH-TIME-9C": "+000000000"
      },
      "fields": {},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}},
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000001"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "GE", "detail": {"PAUT-PCB-STATUS": "GE"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000002"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 2, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 3, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT ALREADY IN DB",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-119",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-314",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:321-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "other-nonblank-parent-statuses-are-silently-skipped",
   "purpose": "GU statuses FW, II and BA all skip child insertion without retry or error messages, as the source does; every nonblank GU status follows this branch.",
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
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000001"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "FW", "detail": {"PAUT-PCB-STATUS": "FW"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000002"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 2, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 3, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000003"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 3, "response": "BA", "detail": {"PAUT-PCB-STATUS": "BA"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 4, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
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
   "purpose": "An invalid digit in ROOT-SEG-KEY causes no database call or validation message; the next record is processed, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": {"hex": "A0000000001C"}}, "absent": false},
     {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "fields": {}, "parent": null, "absent": false},
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "+00000000002",
       "PA-AUTH-DATE-9C": "+00000",
       "PA-AUTH-TIME-9C": "+000000000"
      },
      "fields": {},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}},
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": {"hex": "A0000000001C"}}}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000002"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 3, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT ALREADY IN DB",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:46-48",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "negative-numeric-parent-key-is-used",
   "purpose": "A valid negative packed parent key passes IS NUMERIC and is used without a positive-range check, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "-00000000001"}, "absent": false},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "-00000000001"}, "fields": {}, "parent": null, "absent": false},
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "-00000000001",
       "PA-AUTH-DATE-9C": "+00000",
       "PA-AUTH-TIME-9C": "+000000000"
      },
      "fields": {},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "-00000000001"}},
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "-00000000001"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT ALREADY IN DB",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:47-48",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:113-119",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "root-read-error-displays-and-continues",
   "purpose": "A non-EOF root read error ignores that buffer, displays an error and attempts the next READ instead of returning 16, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "key": "1", "fields": {"PA-ACCT-ID": "+00000000001"}, "absent": false},
     {"store": "INFILE1", "key": "2", "fields": {"PA-ACCT-ID": "+00000000002"}, "absent": false},
     {"store": "INFILE2", "absent": true},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "fields": {}, "parent": null, "absent": false}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "04", "detail": {"INFIL1-REC": {"PA-ACCT-ID": "+00000000001"}}},
     {"command": "READ", "resource": "INFILE1", "occurrence": 2, "response": "00", "detail": {"INFIL1-REC": {"PA-ACCT-ID": "+00000000002"}}},
     {"command": "ISRT", "resource": "PAUTSUM0", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE1", "occurrence": 3, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR READING ROOT SEG INFILE",
      "length": 29
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": " *******************************",
      "length": 32
     },
     {
      "text": "ROOT SEGMENT ALREADY IN DB",
      "length": 26
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-262",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-30"
   ]
  },
  {
   "id": "child-read-error-displays-and-continues",
   "purpose": "A non-EOF child read error ignores that buffer and continues reading without a database call for it, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "key": "1", "fields": {"ROOT-SEG-KEY": "+00000000001"}, "absent": false},
     {"store": "INFILE2", "key": "2", "fields": {"ROOT-SEG-KEY": "+00000000002"}, "absent": false},
     {"store": "IMS", "segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}, "fields": {}, "parent": null, "absent": false},
     {
      "store": "IMS",
      "segment": "PAUTDTL1",
      "key": {
       "PA-ACCT-ID": "+00000000002",
       "PA-AUTH-DATE-9C": "+00000",
       "PA-AUTH-TIME-9C": "+000000000"
      },
      "fields": {},
      "parent": {"segment": "PAUTSUM0", "key": {"PA-ACCT-ID": "+00000000002"}},
      "absent": false
     }
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "04", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000001"}}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 2, "response": "00", "detail": {"INFIL2-REC": {"ROOT-SEG-KEY": "+00000000002"}}},
     {"command": "GU", "resource": "PAUTSUM0", "occurrence": 1, "response": "  ", "detail": {"PAUT-PCB-STATUS": "  "}},
     {"command": "ISRT", "resource": "PAUTDTL1", "occurrence": 1, "response": "II", "detail": {"PAUT-PCB-STATUS": "II"}},
     {"command": "READ", "resource": "INFILE2", "occurrence": 3, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR READING CHILD SEG INFILE",
      "length": 30
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "***************************",
      "length": 27
     },
     {
      "text": "GU CALL TO ROOT SEG SUCCESS",
      "length": 27
     },
     {
      "text": "CHILD SEGMENT ALREADY IN DB",
      "length": 27
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-336",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:341-356",
    "app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd:24-37"
   ]
  },
  {
   "id": "persistent-root-read-error-never-reaches-child-input",
   "purpose": "Persistent non-EOF root READ errors leave the root loop running forever, as the source does; eventual platform intervention is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "30"}
    ],
    "platform": "Every READ of INFILE1 returns file status \"30\", starting at occurrence 1 and repeating forever."
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR READING ROOT SEG INFILE",
      "length": 29,
      "repeat": "forever"
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "does-not-return"
    }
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
    "data": [
     {"store": "INFILE1", "absent": true}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "30"}
    ],
    "platform": "Every READ of INFILE2 returns file status \"30\", starting at occurrence 1 and repeating forever."
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR READING CHILD SEG INFILE",
      "length": 30,
      "repeat": "forever"
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "does-not-return"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:226-237",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:272-289"
   ]
  },
  {
   "id": "infile1-open-error-returns-sixteen",
   "purpose": "An INFILE1 OPEN status other than spaces or 00 returns 16 before opening INFILE2 or reading either input; runtime cleanup is platform-controlled.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR IN OPENING INFILE1:35",
      "length": 27
     },
     {
      "text": "IMS LOAD ABENDING ...",
      "length": 21
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-175",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-207",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366"
   ]
  },
  {
   "id": "infile2-open-error-returns-sixteen",
   "purpose": "An INFILE2 OPEN error returns 16 without explicitly closing already-open INFILE1, as the source does; runtime cleanup is platform-controlled.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "ERROR IN OPENING INFILE2:35",
      "length": 27
     },
     {
      "text": "IMS LOAD ABENDING ...",
      "length": 21
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:173-175",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:193-215",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL:360-366"
   ]
  },
  {
   "id": "infile1-close-error-still-closes-infile2",
   "purpose": "An INFILE1 CLOSE error only displays its message and still closes INFILE2, as the source does; the return code remains unassigned.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "absent": true}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "30"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     },
     {
      "text": "ERROR IN CLOSING 1ST FILE:30",
      "length": 28
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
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
   "purpose": "An INFILE2 CLOSE error only displays its message and returns without invoking 9999-ABEND, as the source does; the return code remains unassigned.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "data": [
     {"store": "INFILE1", "absent": true},
     {"store": "INFILE2", "absent": true}
    ],
    "responses": [
     {"command": "OPEN", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "OPEN", "resource": "INFILE2", "occurrence": 1, "response": "00"},
     {"command": "READ", "resource": "INFILE1", "occurrence": 1, "response": "10"},
     {"command": "READ", "resource": "INFILE2", "occurrence": 1, "response": "10"},
     {"command": "CLOSE", "resource": "INFILE1", "occurrence": 1, "response": "00"},
     {"command": "CLOSE", "resource": "INFILE2", "occurrence": 1, "response": "30"}
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     {
      "text": "STARTING PAUDBLOD",
      "length": 17
     },
     {
      "text": "*-------------------------------------*",
      "length": 39
     },
     {
      "text": "TODAYS DATE            :220610",
      "length": 30
     },
     {
      "text": " ",
      "length": 1
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     },
     {
      "text": "ERROR IN CLOSING 2ND FILE:30",
      "length": 28
     }
    ],
    "data_changes": [],
    "exit": {
     "kind": "GOBACK"
    }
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