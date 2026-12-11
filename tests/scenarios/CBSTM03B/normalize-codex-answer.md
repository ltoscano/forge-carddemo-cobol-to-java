Only `first-call-unsupported-operation-status-indeterminate` requires `platform` because it depends on uninitialised storage; it remains non-runnable. No files were modified.

```json
{
 "program": "CBSTM03B",
 "scenarios": [
  {
   "id": "trnxfile-open-input",
   "purpose": "Open TRNXFILE for input on first invocation; return without automatically reading.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {"command": "OPEN", "resource": "TRNXFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:135-138",
    "app/cbl/CBSTM03B.CBL:151-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-open-missing-dataset",
   "purpose": "Propagate the runtime's missing-dataset OPEN status without issuing a message.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {"command": "OPEN", "resource": "TRNXFILE", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "35"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:135-138",
    "app/cbl/CBSTM03B.CBL:151-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-open-input",
   "purpose": "Open XREFFILE for input on first invocation; return without automatically reading.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {"command": "OPEN", "resource": "XREFFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:159-162",
    "app/cbl/CBSTM03B.CBL:175-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-open-missing-dataset",
   "purpose": "Propagate the runtime's missing-dataset OPEN status without issuing a message.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {"command": "OPEN", "resource": "XREFFILE", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "35"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:159-162",
    "app/cbl/CBSTM03B.CBL:175-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-open-input",
   "purpose": "Open CUSTFILE for input on first invocation; return without automatically reading.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {"command": "OPEN", "resource": "CUSTFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:183-186",
    "app/cbl/CBSTM03B.CBL:200-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-open-missing-dataset",
   "purpose": "Propagate the runtime's missing-dataset OPEN status without issuing a message.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {"command": "OPEN", "resource": "CUSTFILE", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "35"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:183-186",
    "app/cbl/CBSTM03B.CBL:200-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-open-input",
   "purpose": "Open ACCTFILE for input on first invocation; return without automatically reading.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {"command": "OPEN", "resource": "ACCTFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:208-211",
    "app/cbl/CBSTM03B.CBL:225-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-open-missing-dataset",
   "purpose": "Propagate the runtime's missing-dataset OPEN status without issuing a message.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {"command": "OPEN", "resource": "ACCTFILE", "occurrence": 1, "response": "35"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "35"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:208-211",
    "app/cbl/CBSTM03B.CBL:225-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-read-first-ignores-key",
   "purpose": "Read the lowest indexed key after OPEN INPUT, ignoring the caller's key and negative key length, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-input",
    "data": [
     {
      "store": "TRNXFILE",
      "key": "40000000000000010000000000000002",
      "fields": {
       "FD-TRNX-CARD": "4000000000000001",
       "FD-TRNX-ID": "0000000000000002",
       "FD-ACCT-DATA": "T2"
      },
      "absent": false
     },
     {
      "store": "TRNXFILE",
      "key": "40000000000000010000000000000001",
      "fields": {
       "FD-TRNX-CARD": "4000000000000001",
       "FD-TRNX-ID": "0000000000000001",
       "FD-ACCT-DATA": "T1"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "R",
      "LK-M03B-KEY": "9999999999999999999999999",
      "LK-M03B-KEY-LN": -1
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "40000000000000010000000000000001T1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:31-35",
    "app/cbl/CBSTM03B.CBL:58-63",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:140-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-read-next",
   "purpose": "Continue the same open sequential file on a later call; return the next indexed key.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-read-first-ignores-key",
    "data": [
     {
      "store": "TRNXFILE",
      "key": "40000000000000010000000000000002",
      "fields": {
       "FD-TRNX-CARD": "4000000000000001",
       "FD-TRNX-ID": "0000000000000002",
       "FD-ACCT-DATA": "T2"
      },
      "absent": false
     },
     {
      "store": "TRNXFILE",
      "key": "40000000000000010000000000000001",
      "fields": {
       "FD-TRNX-CARD": "4000000000000001",
       "FD-TRNX-ID": "0000000000000001",
       "FD-ACCT-DATA": "T1"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "R",
      "LK-M03B-KEY": "9999999999999999999999999",
      "LK-M03B-KEY-LN": -1
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "40000000000000010000000000000002T2                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:31-35",
    "app/cbl/CBSTM03B.CBL:58-63",
    "app/cbl/CBSTM03B.CBL:140-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-read-eof",
   "purpose": "Return end-of-file status and preserve LK-M03B-FLDT when no next record exists.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-input",
    "responses": [
     {"command": "READ", "resource": "TRNXFILE", "occurrence": 1, "response": "10"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "10"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:140-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-read-closed",
   "purpose": "Attempt READ without opening; propagate the supplied runtime status and preserve the caller's buffer.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-close",
    "responses": [
     {"command": "READ", "resource": "TRNXFILE", "occurrence": 1, "response": "47"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:140-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-read-first-ignores-key",
   "purpose": "Read the lowest indexed key after OPEN INPUT, ignoring the caller's key and negative key length, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "data": [
     {
      "store": "XREFFILE",
      "key": "4000000000000002",
      "fields": {
       "FD-XREF-CARD-NUM": "4000000000000002",
       "FD-XREF-DATA": "X2"
      },
      "absent": false
     },
     {
      "store": "XREFFILE",
      "key": "4000000000000001",
      "fields": {
       "FD-XREF-CARD-NUM": "4000000000000001",
       "FD-XREF-DATA": "X1"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "R",
      "LK-M03B-KEY": "9999999999999999999999999",
      "LK-M03B-KEY-LN": -1
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "4000000000000001X1                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:37-41",
    "app/cbl/CBSTM03B.CBL:65-68",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:164-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-read-next",
   "purpose": "Continue the same open sequential file on a later call; return the next indexed key.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-read-first-ignores-key",
    "data": [
     {
      "store": "XREFFILE",
      "key": "4000000000000002",
      "fields": {
       "FD-XREF-CARD-NUM": "4000000000000002",
       "FD-XREF-DATA": "X2"
      },
      "absent": false
     },
     {
      "store": "XREFFILE",
      "key": "4000000000000001",
      "fields": {
       "FD-XREF-CARD-NUM": "4000000000000001",
       "FD-XREF-DATA": "X1"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "R",
      "LK-M03B-KEY": "9999999999999999999999999",
      "LK-M03B-KEY-LN": -1
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "4000000000000002X2                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:37-41",
    "app/cbl/CBSTM03B.CBL:65-68",
    "app/cbl/CBSTM03B.CBL:164-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-read-eof",
   "purpose": "Return end-of-file status and preserve LK-M03B-FLDT when no next record exists.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "responses": [
     {"command": "READ", "resource": "XREFFILE", "occurrence": 1, "response": "10"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "10"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:164-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-read-closed",
   "purpose": "Attempt READ without opening; propagate the supplied runtime status and preserve the caller's buffer.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-close",
    "responses": [
     {"command": "READ", "resource": "XREFFILE", "occurrence": 1, "response": "47"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:164-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-keyed-read-found",
   "purpose": "Read by the exact nine-character customer key and space-pad the returned 500-byte record to 1000 bytes.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "data": [
     {
      "store": "CUSTFILE",
      "key": "000000123",
      "fields": {
       "FD-CUST-ID": "000000123",
       "FD-CUST-DATA": "CUSTOMER"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "000000123IGNORED-SUFFIX  ",
      "LK-M03B-KEY-LN": 9
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "000000123CUSTOMER                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:43-47",
    "app/cbl/CBSTM03B.CBL:70-73",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-keyed-read-found",
   "purpose": "Read by the eleven-digit account key and space-pad the returned 300-byte record to 1000 bytes.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-open-input",
    "data": [
     {
      "store": "ACCTFILE",
      "key": "00000000042",
      "fields": {
       "FD-ACCT-ID": "00000000042",
       "FD-ACCT-DATA": "ACCOUNT"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "00000000042IGNORED-SUFFIX",
      "LK-M03B-KEY-LN": 11
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "00000000042ACCOUNT                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:49-53",
    "app/cbl/CBSTM03B.CBL:75-78",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:213-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-keyed-read-not-found",
   "purpose": "Return the runtime's not-found status with LK-M03B-FLDT unchanged; perform no validation or fallback lookup.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "data": [
     {
      "store": "CUSTFILE",
      "key": "999999999",
      "fields": {},
      "absent": true
     }
    ],
    "responses": [
     {"command": "READ", "resource": "CUSTFILE", "occurrence": 1, "response": "23"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "999999999                ",
      "LK-M03B-KEY-LN": 9
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "23"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-keyed-read-closed",
   "purpose": "Attempt the keyed READ even when the file is closed; propagate status and preserve the caller's buffer.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-close",
    "responses": [
     {"command": "READ", "resource": "CUSTFILE", "occurrence": 1, "response": "47"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "999999999                ",
      "LK-M03B-KEY-LN": 9
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-keyed-read-not-found",
   "purpose": "Return the runtime's not-found status with LK-M03B-FLDT unchanged; perform no validation or fallback lookup.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-open-input",
    "data": [
     {
      "store": "ACCTFILE",
      "key": "99999999999",
      "fields": {},
      "absent": true
     }
    ],
    "responses": [
     {"command": "READ", "resource": "ACCTFILE", "occurrence": 1, "response": "23"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "99999999999              ",
      "LK-M03B-KEY-LN": 11
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "23"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:213-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-keyed-read-closed",
   "purpose": "Attempt the keyed READ even when the file is closed; propagate status and preserve the caller's buffer.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-close",
    "responses": [
     {"command": "READ", "resource": "ACCTFILE", "occurrence": 1, "response": "47"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "99999999999              ",
      "LK-M03B-KEY-LN": 11
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:213-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-close",
   "purpose": "Close the selected input file and return its successful status.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-input",
    "responses": [
     {"command": "CLOSE", "resource": "TRNXFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:146-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-close-already-closed",
   "purpose": "Attempt CLOSE on a closed file; return the runtime's status without a message.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-close",
    "responses": [
     {"command": "CLOSE", "resource": "TRNXFILE", "occurrence": 1, "response": "42"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "42"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:146-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-close",
   "purpose": "Close the selected input file and return its successful status.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "responses": [
     {"command": "CLOSE", "resource": "XREFFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:170-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-close-already-closed",
   "purpose": "Attempt CLOSE on a closed file; return the runtime's status without a message.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-close",
    "responses": [
     {"command": "CLOSE", "resource": "XREFFILE", "occurrence": 1, "response": "42"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "42"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:170-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-close",
   "purpose": "Close the selected input file and return its successful status.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "responses": [
     {"command": "CLOSE", "resource": "CUSTFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:195-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-close-already-closed",
   "purpose": "Attempt CLOSE on a closed file; return the runtime's status without a message.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-close",
    "responses": [
     {"command": "CLOSE", "resource": "CUSTFILE", "occurrence": 1, "response": "42"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "42"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:195-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-close",
   "purpose": "Close the selected input file and return its successful status.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-open-input",
    "responses": [
     {"command": "CLOSE", "resource": "ACCTFILE", "occurrence": 1, "response": "00"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:220-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-close-already-closed",
   "purpose": "Attempt CLOSE on a closed file; return the runtime's status without a message.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-close",
    "responses": [
     {"command": "CLOSE", "resource": "ACCTFILE", "occurrence": 1, "response": "42"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "C"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "42"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:220-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-unsupported-read-mode",
   "purpose": "Operation K performs no I/O and returns TRNXFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-read-eof",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "K"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "10"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:135-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-write-is-no-op",
   "purpose": "Declared operation W does not write; return TRNXFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-read-eof",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "W"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "10"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:135-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-rewrite-is-no-op",
   "purpose": "Declared operation Z does not rewrite; return TRNXFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-read-eof",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "Z"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "10"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:135-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-unsupported-read-mode",
   "purpose": "Operation K performs no I/O and returns XREFFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "K"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:159-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-write-is-no-op",
   "purpose": "Declared operation W does not write; return XREFFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "W"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:159-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "xreffile-rewrite-is-no-op",
   "purpose": "Declared operation Z does not rewrite; return XREFFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "xreffile-open-input",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "XREFFILE",
      "LK-M03B-OPER": "Z"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:121-122",
    "app/cbl/CBSTM03B.CBL:159-179",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-unsupported-read-mode",
   "purpose": "Operation R performs no I/O and returns CUSTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-keyed-read-not-found",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "23"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:183-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-write-is-no-op",
   "purpose": "Declared operation W does not write; return CUSTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-keyed-read-not-found",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "W"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "23"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:183-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-rewrite-is-no-op",
   "purpose": "Declared operation Z does not rewrite; return CUSTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-keyed-read-not-found",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "Z"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "23"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:123-124",
    "app/cbl/CBSTM03B.CBL:183-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-unsupported-read-mode",
   "purpose": "Operation R performs no I/O and returns ACCTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-keyed-read-closed",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:208-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-write-is-no-op",
   "purpose": "Declared operation W does not write; return ACCTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-keyed-read-closed",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "W"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:208-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "acctfile-rewrite-is-no-op",
   "purpose": "Declared operation Z does not rewrite; return ACCTFILE's previous status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "acctfile-keyed-read-closed",
    "state": {
     "TRNXFILE-STATUS": "10",
     "XREFFILE-STATUS": "00",
     "CUSTFILE-STATUS": "23",
     "ACCTFILE-STATUS": "47"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "ACCTFILE",
      "LK-M03B-OPER": "Z"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "47"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:125-126",
    "app/cbl/CBSTM03B.CBL:208-229",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-lowercase-operation",
   "purpose": "A lowercase o is not OPEN; perform no I/O and return the retained status, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-missing-dataset",
    "state": {
     "TRNXFILE-STATUS": "35"
    }
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "o"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "35"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:135-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "unknown-dd-leaves-area-unchanged",
   "purpose": "An unrecognized lowercase DD immediately returns without validating the operation or overwriting the caller's return code.",
   "label": "not verified by execution",
   "given": {
    "commarea": null
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "trnxfile",
      "LK-M03B-OPER": "O",
      "LK-M03B-RC": "XY"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "XY"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:118-131"
   ]
  },
  {
   "id": "first-call-unsupported-operation-status-indeterminate",
   "purpose": "On a first call, W does no I/O but copies uninitialized TRNXFILE-STATUS, as the source does; omit the platform-dependent LK-M03B-RC.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": "On the first call, TRNXFILE-STATUS contains uninitialised, platform-dependent storage."
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "W"
     }
    }
   },
   "then": {
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:80-85",
    "app/cbl/CBSTM03B.CBL:102-109",
    "app/cbl/CBSTM03B.CBL:118-120",
    "app/cbl/CBSTM03B.CBL:133-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-open-already-open",
   "purpose": "Attempt OPEN again without checking current state; return the runtime's status and do not read.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-input",
    "responses": [
     {"command": "OPEN", "resource": "TRNXFILE", "occurrence": 1, "response": "41"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "O"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "41"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:135-138",
    "app/cbl/CBSTM03B.CBL:151-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-read-other-runtime-error",
   "purpose": "Propagate an additional runtime READ failure without converting it to not-found or displaying a message.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "responses": [
     {"command": "READ", "resource": "CUSTFILE", "occurrence": 1, "response": "90"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "000000123                ",
      "LK-M03B-KEY-LN": 9
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "90"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-short-key-padded",
   "purpose": "A four-character substring is space-padded into FD-CUST-ID; read that key without checking a nine-character length, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "data": [
     {
      "store": "CUSTFILE",
      "key": "1234     ",
      "fields": {
       "FD-CUST-ID": "1234     ",
       "FD-CUST-DATA": "SHORT"
      },
      "absent": false
     },
     {
      "store": "CUSTFILE",
      "key": "123456789",
      "fields": {
       "FD-CUST-ID": "123456789",
       "FD-CUST-DATA": "WRONG"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "123456789IGNORED-SUFFIX  ",
      "LK-M03B-KEY-LN": 4
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "1234     SHORT                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:70-73",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "custfile-long-key-truncated",
   "purpose": "A twelve-character substring is truncated on the right into FD-CUST-ID; no length validation runs, as the source does.",
   "label": "not verified by execution",
   "given": {
    "after": "custfile-open-input",
    "data": [
     {
      "store": "CUSTFILE",
      "key": "000000123",
      "fields": {
       "FD-CUST-ID": "000000123",
       "FD-CUST-DATA": "LONG"
      },
      "absent": false
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "CUSTFILE",
      "LK-M03B-OPER": "K",
      "LK-M03B-KEY": "000000123XYZ             ",
      "LK-M03B-KEY-LN": 12
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "00",
     "LK-M03B-FLDT": "000000123LONG                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           "
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:70-73",
    "app/cbl/CBSTM03B.CBL:110-112",
    "app/cbl/CBSTM03B.CBL:188-204",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  },
  {
   "id": "trnxfile-read-length-mismatch",
   "purpose": "Return runtime status 04 without interpreting or retrying it; omit LK-M03B-FLDT because transfer of the malformed-length record depends on the runtime.",
   "label": "not verified by execution",
   "given": {
    "after": "trnxfile-open-input",
    "responses": [
     {"command": "READ", "resource": "TRNXFILE", "occurrence": 1, "response": "04"}
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LK-M03B-DD": "TRNXFILE",
      "LK-M03B-OPER": "R"
     }
    }
   },
   "then": {
    "commarea": {
     "LK-M03B-RC": "04"
    },
    "exit": "GOBACK"
   },
   "evidence": [
    "app/cbl/CBSTM03B.CBL:140-155",
    "app/cbl/CBSTM03B.CBL:130-131"
   ]
  }
 ]
}
```