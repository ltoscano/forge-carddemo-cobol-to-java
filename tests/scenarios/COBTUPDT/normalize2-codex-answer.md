All conditions are expressible with the allowed keys; no `platform` entries are needed. No files were modified.

```json
{
 "program": "COBTUPDT",
 "scenarios": [
  {
   "id": "first-entry-empty-input",
   "purpose": "First entry opens INPFILE, encounters EOF immediately, closes TR-RECORD and stops without processing a record.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": []
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK"
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:57-59",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:82-106",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:234-236"
   ]
  },
  {
   "id": "insert-success-preserves-character-key-and-description",
   "purpose": "A inserts the two-character key and all 50 description characters without numeric validation, trimming or case conversion, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "a ",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "a ",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   Aa AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD",
     "RECORD INSERTED SUCCESSFULLY"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "INSERT",
      "key": "a ",
      "fields": {
       "TR_TYPE": "a ",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:39-46",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:71-77",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-113",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137-164",
    "app/app-transaction-type-db2/dcl/DCLTRTYP.dcl:28-31"
   ]
  },
  {
   "id": "insert-blank-key-and-description",
   "purpose": "Blank key and description reach INSERT without validation and are written when SQL succeeds, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "  ",
        "INPUT-TR-DESC": "                                                  "
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "  ",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A                                                    ",
     "ADDING RECORD",
     "RECORD INSERTED SUCCESSFULLY"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "INSERT",
      "key": "  ",
      "fields": {
       "TR_TYPE": "  ",
       "TR_DESCRIPTION": "                                                  "
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:39-46",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:101-113",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137-164"
   ]
  },
  {
   "id": "update-existing-record",
   "purpose": "U replaces TR_DESCRIPTION for the matching TR_TYPE and leaves the key and unrelated rows unchanged.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "02",
      "fields": {
       "TR_TYPE": "02",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     }
    ],
    "responses": [
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   U01BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD",
     "RECORD UPDATED SUCCESSFULLY"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "UPDATE",
      "key": "01",
      "fields": {
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-115",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:171-195"
   ]
  },
  {
   "id": "delete-existing-record",
   "purpose": "D deletes the matching TR_TYPE regardless of the input description and leaves unrelated rows unchanged.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "D",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "02",
      "fields": {
       "TR_TYPE": "02",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "responses": [
     {
      "command": "DELETE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   D01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "DELETING RECORD",
     "RECORD DELETED SUCCESSFULLY"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "DELETE",
      "key": "01"
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-119",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:201-226"
   ]
  },
  {
   "id": "comment-record",
   "purpose": "An asterisk record is displayed and ignored without validating its remaining characters or executing SQL.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "*",
        "INPUT-TR-NUMBER": "!?",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   *!?AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "IGNORING COMMENTED LINE"
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-106",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:109-130"
   ]
  },
  {
   "id": "unsupported-lowercase-operation",
   "purpose": "Lowercase a is unsupported; the 80-character validation message is displayed and RETURN-CODE becomes 4 without an actual abend, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "a",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   a01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ERROR: TYPE NOT VALID                                                           "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-62",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-130",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "insert-negative-sqlcode",
   "purpose": "INSERT returning -803 prints the edited five-character SQLCODE within the padded 80-character error message and sets RETURN-CODE to 4.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": -803,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD",
     "Error accessing: TRANSACTION_TYPE table. SQLCODE: -803                          "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-65",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:111-113",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137-164",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "insert-positive-warning-with-change",
   "purpose": "A positive INSERT SQLCODE produces neither success nor error output and does not set RETURN-CODE, even when the platform reports an inserted row, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 1,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "INSERT",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-113",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137-164"
   ]
  },
  {
   "id": "insert-plus-one-hundred-is-ignored",
   "purpose": "Unlike UPDATE and DELETE, INSERT has no +100 branch; this response is silently ignored, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 100,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD"
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:111-113",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:149-164",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-99"
   ]
  },
  {
   "id": "update-record-not-found",
   "purpose": "UPDATE returning +100 displays No records found. padded to 80 characters and sets RETURN-CODE to 4.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "99",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "99",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 100,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   U99BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD",
     "No records found.                                                               "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-62",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:114-116",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:171-195",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "update-negative-sqlcode",
   "purpose": "UPDATE returning -911 displays the database error and sets RETURN-CODE to 4; platform rollback behavior beyond the fixture is unspecified.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     }
    ],
    "responses": [
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": -911,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   U01BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD",
     "Error accessing: TRANSACTION_TYPE table. SQLCODE: -911                          "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:64-65",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:171-195",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "update-other-positive-sqlcode",
   "purpose": "UPDATE returning a positive SQLCODE other than +100 leaves RETURN-CODE unchanged and prints no SQL-result message, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     }
    ],
    "responses": [
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 1,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   U01BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "UPDATE",
      "key": "01",
      "fields": {
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-99",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:114-116",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:171-195"
   ]
  },
  {
   "id": "delete-record-not-found",
   "purpose": "DELETE returning +100 displays No records found. padded to 80 characters and sets RETURN-CODE to 4.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "D",
        "INPUT-TR-NUMBER": "99",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "99",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "DELETE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 100,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   D99AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "DELETING RECORD",
     "No records found.                                                               "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-62",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:117-119",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:201-226",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "delete-negative-sqlcode",
   "purpose": "DELETE returning -551 displays the database error and sets RETURN-CODE to 4 without deleting the row.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "D",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "responses": [
     {
      "command": "DELETE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": -551,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   D01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "DELETING RECORD",
     "Error accessing: TRANSACTION_TYPE table. SQLCODE: -551                          "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:64-65",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:201-226",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "delete-other-positive-sqlcode",
   "purpose": "DELETE returning a positive SQLCODE other than +100 prints no SQL-result message and leaves RETURN-CODE unchanged, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "D",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "responses": [
     {
      "command": "DELETE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 1,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   D01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "DELETING RECORD"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "DELETE",
      "key": "01"
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-99",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:117-119",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:201-226"
   ]
  },
  {
   "id": "continue-after-errors-and-retain-message-tail",
   "purpose": "Processing continues after SQL and validation errors; a shorter validation STRING retains the previous error tail, and later success does not clear RETURN-CODE 4, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       },
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       },
       {
        "INPUT-TYPE": "X",
        "INPUT-TR-NUMBER": "02",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       },
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "absent": true
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "02",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     },
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 2,
      "response": -803,
      "detail": {
       "rows_affected": 0
      }
     },
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 0,
      "detail": {
       "rows_affected": 1
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD",
     "RECORD INSERTED SUCCESSFULLY",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD",
     "Error accessing: TRANSACTION_TYPE table. SQLCODE: -803                          ",
     "PROCESSING   X02BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "ERROR: TYPE NOT VALIDSACTION_TYPE table. SQLCODE: -803                          ",
     "PROCESSING   U01BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD",
     "RECORD UPDATED SUCCESSFULLY"
    ],
    "data_changes": [
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "INSERT",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
      }
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "operation": "UPDATE",
      "key": "01",
      "fields": {
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     }
    ],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-62",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-99",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:109-130",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:137-195",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "not-found-messages-retain-earlier-sql-error-tail",
   "purpose": "Both UPDATE and DELETE not-found messages overwrite only their own 17 characters and retain the previous SQL-error tail, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "A",
        "INPUT-TR-NUMBER": "01",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       },
       {
        "INPUT-TYPE": "U",
        "INPUT-TR-NUMBER": "99",
        "INPUT-TR-DESC": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
       },
       {
        "INPUT-TYPE": "D",
        "INPUT-TR-NUMBER": "99",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "01",
      "fields": {
       "TR_TYPE": "01",
       "TR_DESCRIPTION": "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB"
      }
     },
     {
      "store": "CARDDEMO.TRANSACTION_TYPE",
      "key": "99",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "INSERT",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": -803,
      "detail": {
       "rows_affected": 0
      }
     },
     {
      "command": "UPDATE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 100,
      "detail": {
       "rows_affected": 0
      }
     },
     {
      "command": "DELETE",
      "resource": "CARDDEMO.TRANSACTION_TYPE",
      "occurrence": 1,
      "response": 100,
      "detail": {
       "rows_affected": 0
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   A01AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "ADDING RECORD",
     "Error accessing: TRANSACTION_TYPE table. SQLCODE: -803                          ",
     "PROCESSING   U99BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB",
     "UPDATING RECORD",
     "No records found.TRANSACTION_TYPE table. SQLCODE: -803                          ",
     "PROCESSING   D99AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "DELETING RECORD",
     "No records found.TRANSACTION_TYPE table. SQLCODE: -803                          "
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 4
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:60-62",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-99",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:149-164",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:180-184",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:210-214",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:230-236"
   ]
  },
  {
   "id": "non-eof-read-error-reprocesses-unchanged-buffer",
   "purpose": "If a non-EOF failed READ returns silently with the buffer unchanged, the previous record is processed again because file status is unchecked, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": [
       {
        "INPUT-TYPE": "*",
        "INPUT-TR-NUMBER": "!?",
        "INPUT-TR-DESC": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
       }
      ]
     }
    ],
    "responses": [
     {
      "command": "READ",
      "resource": "INPFILE",
      "occurrence": 1,
      "response": "00",
      "detail": {
       "record_index": 0
      }
     },
     {
      "command": "READ",
      "resource": "INPFILE",
      "occurrence": 2,
      "response": "30",
      "detail": {
       "AT END": false,
       "WS-INPUT-REC": "unchanged",
       "returns_control": true,
       "platform_messages": []
      }
     },
     {
      "command": "READ",
      "resource": "INPFILE",
      "occurrence": 3,
      "response": "10",
      "detail": {
       "AT END": true
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK",
     "PROCESSING   *!?AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "IGNORING COMMENTED LINE",
     "PROCESSING   *!?AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
     "IGNORING COMMENTED LINE"
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:67-77",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:91-107",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:120-121"
   ]
  },
  {
   "id": "open-failure-message",
   "purpose": "A nonzero OPEN status displays OPEN FILE NOT OK and does not explicitly stop; subsequent READ behavior, platform diagnostics and final exit are omitted because the source cannot determine them.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "OPEN",
      "resource": "INPFILE",
      "occurrence": 1,
      "response": "35",
      "detail": {
       "returns_control": true
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "output_contains": [
     "OPEN FILE NOT OK"
    ]
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:31-34",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:82-103"
   ]
  },
  {
   "id": "close-error-status-is-unchecked",
   "purpose": "When CLOSE returns silently with an error status, the program still reaches STOP RUN without reporting the status or setting RETURN-CODE, as the source does.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "INPFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CLOSE",
      "resource": "INPFILE",
      "occurrence": 1,
      "response": "30",
      "detail": {
       "returns_control": true,
       "platform_messages": []
      }
     }
    ]
   },
   "when": {
    "run": true
   },
   "then": {
    "messages": [
     "OPEN FILE OK"
    ],
    "data_changes": [],
    "exit": {
     "kind": "STOP RUN",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:31-34",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:82-106",
    "app/app-transaction-type-db2/cbl/COBTUPDT.cbl:234-236"
   ]
  }
 ]
}
```