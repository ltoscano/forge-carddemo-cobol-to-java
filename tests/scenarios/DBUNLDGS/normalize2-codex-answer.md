SYSIN is not a declared DD, and its ACCEPT is commented out. Its unused record is preserved in `platform`; the existing entry-control-block condition already makes this scenario non-runnable.

```json
{
 "program": "DBUNLDGS",
 "scenarios": [
  {
   "id": "first-entry-empty-database",
   "purpose": "First entry prints the date, ignores SYSIN, clears the incoming root status, and ends on root GB without inserts; normal RETURN-CODE is omitted because the source does not assign it.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [],
    "clock": "2022-06-10 10:00:00",
    "platform": "On entry, the IMS-supplied PAUTBPCB control block has PAUT-PCB-STATUS = \"BA\"; this pre-call control-block condition cannot be set by a command response. An unused external SYSIN record with key 1, fields.record = \"99 00001 00001 Y \", and absent = false is also supplied; it cannot be represented as a data row or command response because SYSIN is not a declared DD and ACCEPT PRM-INFO FROM SYSIN is commented out.",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GB",
      "detail": {
       "PAUT-PCB-STATUS": "GB"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": "DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N"
   },
   "then": {
    "messages": [
     {
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:159-194",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-225",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:249-256",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:338-355",
    "app/app-authorization-ims-db2-mq/jcl/UNLDGSAM.JCL:26-43"
   ]
  },
  {
   "id": "copy-roots-and-children-verbatim",
   "purpose": "Negative and zero numeric account IDs pass; every other byte, including invalid numeric payloads and FILLER, is copied as the source does; child output has no root-key prefix; child GE is cleared and the child-loop flag is reset for the next root; normal RETURN-CODE is unassigned.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "IMS",
      "key": "-12345678901",
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "12345678901D000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     },
     {
      "store": "IMS",
      "key": {
       "PA-ACCT-ID": "-12345678901",
       "occurrence": 1
      },
      "fields": {
       "PENDING-AUTH-DETAILS": {
        "hex": "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7",
        "length": 200
       }
      },
      "absent": false,
      "segment": "PAUTDTL1",
      "parent": "-12345678901"
     },
     {
      "store": "IMS",
      "key": {
       "PA-ACCT-ID": "-12345678901",
       "occurrence": 2
      },
      "fields": {
       "PENDING-AUTH-DETAILS": {
        "hex": "C8C9CACBCCCDCECFD0D1D2D3D4D5D6D7D8D9DADBDCDDDEDFE0E1E2E3E4E5E6E7E8E9EAEBECEDEEEFF0F1F2F3F4F5F6F7F8F9FAFBFCFDFEFF000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F",
        "length": 200
       }
      },
      "absent": false,
      "segment": "PAUTDTL1",
      "parent": "-12345678901"
     },
     {
      "store": "IMS",
      "key": "+00000000000",
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     }
    ],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "12345678901D000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PASFILOP",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PASFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-DETAILS": {
        "hex": "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7",
        "length": 200
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PADFILOP",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PADFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-DETAILS": {
        "hex": "C8C9CACBCCCDCECFD0D1D2D3D4D5D6D7D8D9DADBDCDDDEDFE0E1E2E3E4E5E6E7E8E9EAEBECEDEEEFF0F1F2F3F4F5F6F7F8F9FAFBFCFDFEFF000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F",
        "length": 200
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PADFILOP",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PADFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 3,
      "response": "GE",
      "detail": {
       "PAUT-PCB-STATUS": "GE"
      }
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PASFILOP",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PASFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 4,
      "response": "GE",
      "detail": {
       "PAUT-PCB-STATUS": "GE"
      }
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 3,
      "response": "GB",
      "detail": {
       "PAUT-PCB-STATUS": "GB"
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PASFLPCB",
       "PENDING-AUTH-SUMMARY"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PADFLPCB",
       "PENDING-AUTH-DETAILS"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PADFLPCB",
       "PENDING-AUTH-DETAILS"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PASFLPCB",
       "PENDING-AUTH-SUMMARY"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [
     {
      "store": "PASFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "12345678901D000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "store": "PADFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-DETAILS": {
        "hex": "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7",
        "length": 200
       }
      }
     },
     {
      "store": "PADFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-DETAILS": {
        "hex": "C8C9CACBCCCDCECFD0D1D2D3D4D5D6D7D8D9DADBDCDDDEDFE0E1E2E3E4E5E6E7E8E9EAEBECEDEEEFF0F1F2F3F4F5F6F7F8F9FAFBFCFDFEFF000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F",
        "length": 200
       }
      }
     },
     {
      "store": "PASFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "CHILD SEG FLAG GE : Y",
      "length": 21
     },
     {
      "text": "CHILD SEG FLAG GE : Y",
      "length": 21
     },
     {
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:170-179",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:267-295",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-334",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
    "app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy:20-25",
    "app/app-authorization-ims-db2-mq/jcl/UNLDGSAM.JCL:26-43",
    "app/app-authorization-ims-db2-mq/ims/DLIGSAMP.PSB:18-22",
    "app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD:22-27",
    "app/app-authorization-ims-db2-mq/ims/PADFLDBD.DBD:22-27"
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
      "store": "IMS",
      "key": {
       "hex": "0000000000AC"
      },
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "0000000000AC000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     }
    ],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "0000000000AC000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "GB",
      "detail": {
       "PAUT-PCB-STATUS": "GB"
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
    "exit": {
     "kind": "GOBACK"
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:170-194",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:338-355",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19",
    "app/app-authorization-ims-db2-mq/ims/DLIGSAMP.PSB:18-22"
   ]
  },
  {
   "id": "root-ge-is-fatal",
   "purpose": "A root GN returning GE is fatal rather than normal end-of-database, as the source does; PAUT-KEYFB is fixed by the platform stub.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GE",
      "detail": {
       "PAUT-PCB-STATUS": "GE",
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "AUTH SUM  GN FAILED  :GE",
      "length": 24
     },
     {
      "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
      "length": 277
     },
     {
      "text": "DBUNLDGS ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:185-192",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "root-fw-is-fatal",
   "purpose": "Every root status other than spaces or GB is fatal, represented by FW despite the unused STATUS-OK definition, as the source does; PAUT-KEYFB is fixed by the platform stub.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "PAUT-PCB-STATUS": "FW",
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "AUTH SUM  GN FAILED  :FW",
      "length": 24
     },
     {
      "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
      "length": 277
     },
     {
      "text": "DBUNLDGS ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:100-109",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:185-192",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:221-256",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "child-gb-is-fatal",
   "purpose": "Every child status other than spaces or GE is fatal, represented by GB after the parent insert succeeds, as the source does; PAUT-KEYFB is fixed by the platform stub.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "IMS",
      "key": "+00000000001",
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     }
    ],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PASFILOP",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PASFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "GB",
      "detail": {
       "PAUT-PCB-STATUS": "GB",
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345"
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PASFLPCB",
       "PENDING-AUTH-SUMMARY"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     }
    ],
    "data_changes": [
     {
      "store": "PASFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "GNP CALL FAILED  :GB",
      "length": 20
     },
     {
      "text": "KFB AREA IN CHILD:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
      "length": 273
     },
     {
      "text": "DBUNLDGS ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:185-192",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:232-246",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:267-295",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-315",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26",
    "app/app-authorization-ims-db2-mq/jcl/UNLDGSAM.JCL:36-43",
    "app/app-authorization-ims-db2-mq/ims/DLIGSAMP.PSB:18-22",
    "app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD:22-27"
   ]
  },
  {
   "id": "parent-gsam-insert-fails",
   "purpose": "Every nonblank parent ISRT status is fatal, represented by FW; no child call or closing display follows, as the source does; PASFL-KEYFB is fixed by the stub and the failed insert has no write side effect.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "IMS",
      "key": "+00000000001",
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     }
    ],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PASFILOP",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "PASFL-PCB-STATUS": "FW",
       "PASFL-KEYFB": "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789",
       "write_side_effect": false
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PASFLPCB",
       "PENDING-AUTH-SUMMARY"
      ]
     }
    ],
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "GSAM PARENT FAIL :FW",
      "length": 20
     },
     {
      "text": "KFB AREA IN GSAM:0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789",
      "length": 117
     },
     {
      "text": "DBUNLDGS ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:185-192",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:236-246",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-315",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
    "app/app-authorization-ims-db2-mq/cpy/PASFLPCB.CPY:20-26",
    "app/app-authorization-ims-db2-mq/jcl/UNLDGSAM.JCL:36-43",
    "app/app-authorization-ims-db2-mq/ims/DLIGSAMP.PSB:18-22",
    "app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD:22-27"
   ]
  },
  {
   "id": "child-gsam-insert-fails",
   "purpose": "Every nonblank child ISRT status is fatal, represented by FW, misleadingly displaying GSAM PARENT FAIL as the source does; the parent insert succeeds; PADFL-KEYFB is fixed by the stub and the failed child insert has no write side effect.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "IMS",
      "key": "+00000000001",
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      },
      "absent": false,
      "segment": "PAUTSUM0",
      "parent": null
     },
     {
      "store": "IMS",
      "key": {
       "PA-ACCT-ID": "+00000000001",
       "occurrence": 1
      },
      "fields": {
       "PENDING-AUTH-DETAILS": {
        "hex": "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7",
        "length": 200
       }
      },
      "absent": false,
      "segment": "PAUTDTL1",
      "parent": "+00000000001"
     }
    ],
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PASFILOP",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PASFL-PCB-STATUS": "  "
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PAUT-PCB-STATUS": "  ",
       "PENDING-AUTH-DETAILS": {
        "hex": "000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7",
        "length": 200
       }
      }
     },
     {
      "command": "ISRT",
      "resource": "PADFILOP",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "PADFL-PCB-STATUS": "FW",
       "PADFL-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
       "write_side_effect": false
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
      "call": "CBLTDLI",
      "using": [
       "GN  ",
       "PAUTBPCB",
       "PENDING-AUTH-SUMMARY",
       "PAUTSUM0 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PASFLPCB",
       "PENDING-AUTH-SUMMARY"
      ]
     },
     {
      "call": "CBLTDLI",
      "using": [
       "GNP ",
       "PAUTBPCB",
       "PENDING-AUTH-DETAILS",
       "PAUTDTL1 "
      ],
      "input_fields": {
       "PAUT-PCB-STATUS": "  "
      }
     },
     {
      "call": "CBLTDLI",
      "using": [
       "ISRT",
       "PADFLPCB",
       "PENDING-AUTH-DETAILS"
      ]
     }
    ],
    "data_changes": [
     {
      "store": "PASFILOP",
      "operation": "INSERT",
      "key": null,
      "fields": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000001C000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D",
        "length": 100
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM DBUNLDGS::",
      "length": 27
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
      "text": "GSAM PARENT FAIL :FW",
      "length": 20
     },
     {
      "text": "KFB AREA IN GSAM:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678912345",
      "length": 272
     },
     {
      "text": "DBUNLDGS ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:185-192",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:236-246",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:276-283",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:300-334",
    "app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL:357-363",
    "app/app-authorization-ims-db2-mq/cpy/PADFLPCB.CPY:20-26",
    "app/app-authorization-ims-db2-mq/jcl/UNLDGSAM.JCL:36-43",
    "app/app-authorization-ims-db2-mq/ims/DLIGSAMP.PSB:18-22",
    "app/app-authorization-ims-db2-mq/ims/PASFLDBD.DBD:22-27",
    "app/app-authorization-ims-db2-mq/ims/PADFLDBD.DBD:22-27"
   ]
  }
 ]
}
```