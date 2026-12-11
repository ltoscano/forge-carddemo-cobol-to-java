The incoming IMS control-block status `"ZZ"` requires `platform`, making all 15 scenarios non-runnable under your rules. The existing invalid packed-decimal MOVE assumption is also preserved there. No files were modified.

```json
{
 "program": "PAUDBUNL",
 "scenarios": [
  {
   "id": "first-entry-empty-database",
   "purpose": "First entry ends on root GB, producing two empty outputs; normal RETURN-CODE is platform dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GB"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:26-48",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:63-84",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:153-200",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:212-216",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:239-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:289-304",
    "app/app-authorization-ims-db2-mq/jcl/UNLDPADB.JCL:38-55"
   ]
  },
  {
   "id": "copy-roots-and-all-children",
   "purpose": "Preserve all bytes, child order, signed amounts, negative parent keys and filler; unload old, expired, declined and fraud-marked data as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "OPEN",
      "resource": "OPFILE1",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "12345678901CF9F8F7F6F5F4F3F2F1E9C1F1C2F2C3F3C4F4C5F512345678912C00000010005C00000000789D00000000000C000CFFFD00000002550C00000000201DD9D6D6E360C6C9D3D3C5D960C9E260D7D9C5E2C5D9E5C5C460F0F1F2F3F4F5F6F7F8"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00001C123456789CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00001C123456790CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 3,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000002DF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 4,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00001C123456789CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 5,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 3,
      "response": "GB"
     },
     {
      "command": "CLOSE",
      "resource": "OPFILE2",
      "occurrence": 1,
      "response": "  "
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "12345678901CF9F8F7F6F5F4F3F2F1E9C1F1C2F2C3F3C4F4C5F512345678912C00000010005C00000000789D00000000000C000CFFFD00000002550C00000000201DD9D6D6E360C6C9D3D3C5D960C9E260D7D9C5E2C5D9E5C5C460F0F1F2F3F4F5F6F7F8"
       }
      }
     },
     {
      "store": "OUTFIL2",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO",
      "operation": "WRITE",
      "fields": {
       "ROOT-SEG-KEY": {
        "value": "+12345678901",
        "hex": "12345678901C"
       },
       "CHILD-SEG-REC": {
        "hex": "00001C123456789CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     },
     {
      "store": "OUTFIL2",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO",
      "operation": "WRITE",
      "fields": {
       "ROOT-SEG-KEY": {
        "value": "+12345678901",
        "hex": "12345678901C"
       },
       "CHILD-SEG-REC": {
        "hex": "00001C123456790CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     },
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000002DF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "store": "OUTFIL2",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO",
      "operation": "WRITE",
      "fields": {
       "ROOT-SEG-KEY": {
        "value": "-00000000002",
        "hex": "00000000002D"
       },
       "CHILD-SEG-REC": {
        "hex": "00001C123456789CF0F0F0F1F0F1F2F3F5F9F5F9F1F2F3F4F5F6F7F8F9F0F1F2F3F4F5F6C1E4E3C8F0F1F2F0F0F2F0F0F0F0E2D9C3F0F0F1C1F0F0F0F0F1F0F5D9F0F0F1F1F2F3F4F5F60123456789012D0000000000001CF9F9F9F9F9F9F9F9F9D4D4D4D4D4D4D4D4D4D4D4D4D4D4D4D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5D5C3C3C3C3C3C3C3C3C3C3C3C3C3E9E9F1F2F3F4F5F6F7F8F9E3E3E3E3E3E3E3E3E3E3E3E3E3E3E3C5C6F1F9F9F9F0F1F0F1C3C8C9D3C460C6C9D3D3C5D960F1F2F3F4"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC",
      "WRITE OPFIL2-REC",
      "WRITE OPFIL2-REC",
      "WRITE OPFIL1-REC",
      "WRITE OPFIL2-REC",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:43-48",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:111-117",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:161-170",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:179-200",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:212-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54",
    "app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy:20-22"
   ]
  },
  {
   "id": "zero-account-with-no-children",
   "purpose": "Zero is NUMERIC and is written; immediate child GE writes no child and does not become a root error, as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "OPEN",
      "resource": "OPFILE2",
      "occurrence": 1,
      "response": "  "
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "GB"
     },
     {
      "command": "CLOSE",
      "resource": "OPFILE1",
      "occurrence": 1,
      "response": "  "
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:187-200",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:293-304",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19"
   ]
  },
  {
   "id": "nonnumeric-account-is-silently-skipped",
   "purpose": "If the preceding packed MOVE returns normally, a nonnumeric PA-ACCT-ID silently skips the root and its children, as the source does; platform exceptions and normal RETURN-CODE are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "A0000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "GB"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\". MOVE PA-ACCT-ID TO ROOT-SEG-KEY: returns normally for the supplied invalid packed bytes; PA-ACCT-ID IS NUMERIC is false."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:212-246",
    "app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19"
   ]
  },
  {
   "id": "open-first-output-fails",
   "purpose": "OPFILE1 OPEN failure returns 16 before opening OPFILE2 or reading IMS; platform cleanup of the failed open is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "OPEN",
      "resource": "OPFILE1",
      "occurrence": 1,
      "response": "35"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "ERROR IN OPENING OPFILE1:35",
      "length": 27
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "ZZ"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:176-192",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314"
   ]
  },
  {
   "id": "open-second-output-fails",
   "purpose": "OPFILE2 OPEN failure returns 16 after OPFILE1 was opened; the source issues no CLOSE, and platform cleanup is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "OPEN",
      "resource": "OPFILE2",
      "occurrence": 1,
      "response": "37"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "ERROR IN OPENING OPFILE2:37",
      "length": 27
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "ZZ"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:176-200",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314"
   ]
  },
  {
   "id": "root-ge-is-an-error",
   "purpose": "Root GE is fatal rather than normal end-of-database, as the source does; platform cleanup is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GE",
      "detail": {
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234"
      }
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234",
      "length": 277
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GE"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:96-105",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:212-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "root-fw-is-an-error",
   "purpose": "Root FW is fatal despite the unused STATUS-OK declaration including FW, as the source does; platform cleanup is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234"
      }
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234",
      "length": 277
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "FW"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:96-105",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:212-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "child-gb-fails-after-one-child",
   "purpose": "Child GB returns 16 after the root and one child WRITE; successful WRITE calls are shown, but retention of unclosed files is platform dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 2,
      "response": "GB",
      "detail": {
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234"
      }
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "store": "OUTFIL2",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO",
      "operation": "WRITE",
      "fields": {
       "ROOT-SEG-KEY": {
        "value": "+00000000000",
        "hex": "00000000000C"
       },
       "CHILD-SEG-REC": {
        "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "KFB AREA IN CHILD:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234",
      "length": 273
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC",
      "WRITE OPFIL2-REC"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-237",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "child-fw-is-an-error",
   "purpose": "Child FW returns 16 without writing a child despite the unused STATUS-OK declaration, as the source does; retention of the unclosed root output is omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "FW",
      "detail": {
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234"
      }
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "GNP CALL FAILED  :FW",
      "length": 20
     },
     {
      "text": "KFB AREA IN CHILD:012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234",
      "length": 273
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "FW"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:96-105",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-237",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:20-26"
   ]
  },
  {
   "id": "later-root-ba-is-not-retried",
   "purpose": "Root BA after an unloaded root is immediately fatal, with no retry or CLOSE, as the source does; retention of unclosed output is platform dependent and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "BA",
      "detail": {
       "PAUT-KEYFB": "012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234"
      }
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "AUTH SUM  GN FAILED  :BA",
      "length": 24
     },
     {
      "text": "KEY FEEDBACK AREA    :012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234",
      "length": 277
     },
     {
      "text": "IMSUNLOD ABENDING ...",
      "length": 21
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "RETURN-CODE": 16,
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "BA"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:102-105",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:161-170",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:273-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:308-314",
    "app/app-authorization-ims-db2-mq/cpy/PAUTBPCB.CPY:26"
   ]
  },
  {
   "id": "close-first-output-fails",
   "purpose": "CLOSE status 42 is displayed and both CLOSE calls complete without invoking 9999-ABEND, as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GB"
     },
     {
      "command": "CLOSE",
      "resource": "OPFILE1",
      "occurrence": 1,
      "response": "42"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
     },
     {
      "text": "ERROR IN CLOSING 1ST FILE:42",
      "length": 28
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:161-170",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:239-242",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:289-304"
   ]
  },
  {
   "id": "close-second-output-fails",
   "purpose": "CLOSE status 42 is displayed and both CLOSE calls complete without invoking 9999-ABEND, as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "GB"
     },
     {
      "command": "CLOSE",
      "resource": "OPFILE2",
      "occurrence": 1,
      "response": "42"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
     },
     {
      "text": "ERROR IN CLOSING 2ND FILE:42",
      "length": 28
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:161-170",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:239-242",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:289-304"
   ]
  },
  {
   "id": "root-write-failure-is-ignored",
   "purpose": "A normally returning failed root WRITE still unloads a child with that root key and closes both files, as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "WRITE",
      "resource": "OPFILE1",
      "occurrence": 1,
      "response": "30",
      "detail": {
       "stores_record": false,
       "fields": {
        "OPFIL1-REC": {
         "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
        }
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 2,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "GB"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL2",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.CHILD.FILEO",
      "operation": "WRITE",
      "fields": {
       "ROOT-SEG-KEY": {
        "value": "+00000000000",
        "hex": "00000000000C"
       },
       "CHILD-SEG-REC": {
        "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC",
      "WRITE OPFIL2-REC",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:26-35",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:289-304"
   ]
  },
  {
   "id": "child-write-failure-is-ignored",
   "purpose": "A normally returning failed child WRITE is followed by another GNP and normal file closing, as the source does; normal RETURN-CODE is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "clock": "2022-06-10 10:00:00",
    "responses": [
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-SUMMARY": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 1,
      "response": "  ",
      "detail": {
       "PENDING-AUTH-DETAILS": {
        "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     },
     {
      "command": "WRITE",
      "resource": "OPFILE2",
      "occurrence": 1,
      "response": "30",
      "detail": {
       "stores_record": false,
       "fields": {
        "ROOT-SEG-KEY": {
         "value": "+00000000000",
         "hex": "00000000000C"
        },
        "CHILD-SEG-REC": {
         "hex": "00000C000000000C404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040F0F0F0F0F0F00000000000000C0000000000000C40404040404040F0F040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040404040"
        }
       }
      }
     },
     {
      "command": "GNP",
      "resource": "PAUTDTL1",
      "occurrence": 2,
      "response": "GE"
     },
     {
      "command": "GN",
      "resource": "PAUTSUM0",
      "occurrence": 2,
      "response": "GB"
     }
    ],
    "platform": "On entry, IMS control block PAUTBPCB has PAUT-PCB-STATUS = \"ZZ\"."
   },
   "when": {
    "run": true,
    "parm": "DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"
   },
   "then": {
    "data_changes": [
     {
      "store": "OUTFIL1",
      "dataset": "AWS.M2.CARDDEMO.PAUTDB.ROOT.FILEO",
      "operation": "WRITE",
      "fields": {
       "OPFIL1-REC": {
        "hex": "00000000000CF0F0F0F0F0F0F0F0F0404040404040404040404000000000000C00000000000C00000000000C00000000000C0000000000000000000C00000000000C40404040404040404040404040404040404040404040404040404040404040404040"
       }
      }
     }
    ],
    "output_contains": [
     {
      "text": "STARTING PROGRAM PAUDBUNL::",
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
      "text": "CLOSING THE FILE",
      "length": 16
     }
    ],
    "exit": {
     "kind": "GOBACK",
     "PAUTBPCB": {
      "PAUT-PCB-STATUS": "GB"
     },
     "file_operations": [
      "OPEN OUTPUT OPFILE1",
      "OPEN OUTPUT OPFILE2",
      "WRITE OPFIL1-REC",
      "WRITE OPFIL2-REC",
      "CLOSE OPFILE1",
      "CLOSE OPFILE2"
     ]
    }
   },
   "evidence": [
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:26-35",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:223-246",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:257-284",
    "app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL:289-304"
   ]
  }
 ]
}
```