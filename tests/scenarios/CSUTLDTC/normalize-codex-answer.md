All conditions are expressible with the allowed keys. The repeat call uses `after` plus `state` to preserve its distinct retained `OUTPUT-LILLIAN` value. No files were modified.

```json
{
 "program": "CSUTLDTC",
 "scenarios": [
  {
   "id": "first-entry-valid",
   "purpose": "On first entry, the token named FC-INVALID-DATE produces a valid message with the binary date-length prefix, as the source does; I-S-INFO and OUTPUT-LILLIAN are not returned.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "0000000000000000",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "0000000000000000"
       },
       "I-S-INFO": 123,
       "OUTPUT-LILLIAN": 1234567
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022-06-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022-06-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0000Mesg Code: 0000 Date is valid   TstDate: \u0000\u008e2022-06- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:25-57",
    "app/cbl/CSUTLDTC.cbl:60-80",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:128-130",
    "app/cbl/CSUTLDTC.cbl:152-154"
   ]
  },
  {
   "id": "insufficient-data",
   "purpose": "FC-INSUFFICIENT-DATA returns the padded Insufficient message; trailing input spaces are passed to CEEDAYS within a length of 10.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309CB59C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309CB59C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022      ",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022      ",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2507 Insufficient    TstDate: \u0000\u008e2022     Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:63",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:131-132"
   ]
  },
  {
   "id": "bad-date-value",
   "purpose": "FC-BAD-DATE-VALUE returns Datevalue error and the decimal feedback message number.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309CC59C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309CC59C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022-02-30",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022-02-30",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2508 Datevalue error TstDate: \u0000\u008e2022-02- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:64",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:133-134"
   ]
  },
  {
   "id": "invalid-era",
   "purpose": "FC-INVALID-ERA returns Invalid Era with four spaces in its 15-character result field.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309CD59C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309CD59C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "0000-06-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "0000-06-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2509 Invalid Era     TstDate: \u0000\u008e0000-06- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:65",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:135-136"
   ]
  },
  {
   "id": "unsupported-range",
   "purpose": "FC-UNSUPP-RANGE returns the literal abbreviated message Unsupp. Range.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309D159C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309D159C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "9999-12-31",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "9999-12-31",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2513 Unsupp. Range   TstDate: \u0000\u008e9999-12- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:66",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:137-138"
   ]
  },
  {
   "id": "invalid-month",
   "purpose": "FC-INVALID-MONTH returns Invalid month with the source's capitalization and padding.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309D559C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309D559C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022-13-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022-13-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2517 Invalid month   TstDate: \u0000\u008e2022-13- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:67",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:139-140"
   ]
  },
  {
   "id": "bad-picture-string",
   "purpose": "FC-BAD-PIC-STRING returns Bad Pic String and echoes the supplied ten-character format unchanged.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309D659C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309D659C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022-06-10",
      "LS-DATE-FORMAT": "XXXXXXXXXX",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022-06-10",
     "LS-DATE-FORMAT": "XXXXXXXXXX",
     "LS-RESULT": "0003Mesg Code: 2518 Bad Pic String  TstDate: \u0000\u008e2022-06- Mask used:XXXXXXXXXX    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:68",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:141-142"
   ]
  },
  {
   "id": "nonnumeric-data",
   "purpose": "FC-NON-NUMERIC-DATA returns Nonnumeric data; the original nonnumeric input remains unchanged.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309D859C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309D859C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "202A-06-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "202A-06-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2520 Nonnumeric data TstDate: \u0000\u008e202A-06- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:69",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:143-144"
   ]
  },
  {
   "id": "year-in-era-zero",
   "purpose": "FC-YEAR-IN-ERA-ZERO returns the literal message YearInEra is 0.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309D959C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309D959C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "0000-06-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "0000-06-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2521 YearInEra is 0  TstDate: \u0000\u008e0000-06- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:70",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:145-146"
   ]
  },
  {
   "id": "unrecognized-feedback",
   "purpose": "An unrecognized token returns Date is invalid with the supplied severity; all-space arguments still reach CEEDAYS without local validation.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000209FF59C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000209FF59C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "          ",
      "LS-DATE-FORMAT": "          ",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "          ",
     "LS-DATE-FORMAT": "          ",
     "LS-RESULT": "0002Mesg Code: 2559 Date is invalid TstDate: \u0000\u008e         Mask used:              "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 2
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-80",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:128-149"
   ]
  },
  {
   "id": "same-message-different-token",
   "purpose": "Matching severity and message number alone does not select Insufficient: changing the facility bytes selects Date is invalid, as the source does.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "000309CB59C3C5C6",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "000309CB59C3C5C6"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2022-06-10",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2022-06-10",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0003Mesg Code: 2507 Date is invalid TstDate: \u0000\u008e2022-06- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 3
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-80",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:128-149"
   ]
  },
  {
   "id": "zero-severity-unrecognized-token",
   "purpose": "An unrecognized token with zero severity returns Date is invalid and RETURN-CODE zero, as the source does; a space-padded format remains length 10.",
   "label": "not verified by execution",
   "given": {
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "0000000059C3C5C5",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "0000000059C3C5C5"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 0
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "20220610  ",
      "LS-DATE-FORMAT": "YYYYMMDD  ",
      "LS-RESULT": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX"
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "20220610  ",
     "LS-DATE-FORMAT": "YYYYMMDD  ",
     "LS-RESULT": "0000Mesg Code: 0000 Date is invalid TstDate: \u0000\u008e20220610 Mask used:YYYYMMDD      "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-80",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:128-149"
   ]
  },
  {
   "id": "repeat-call-replaces-result",
   "purpose": "A subsequent call to the same resident instance replaces the previous error, date and return code, and resets OUTPUT-LILLIAN before calling CEEDAYS.",
   "label": "not verified by execution",
   "given": {
    "after": "invalid-month",
    "state": {
     "OUTPUT-LILLIAN": 7654321
    },
    "responses": [
     {
      "command": "CALL",
      "resource": "CEEDAYS",
      "occurrence": 1,
      "response": "0000000000000000",
      "detail": {
       "FEEDBACK-TOKEN-VALUE": {
        "hex": "0000000000000000"
       },
       "I-S-INFO": 0,
       "OUTPUT-LILLIAN": 1234567
      }
     }
    ]
   },
   "when": {
    "link": {
     "commarea": {
      "LS-DATE": "2000-02-29",
      "LS-DATE-FORMAT": "YYYY-MM-DD",
      "LS-RESULT": "0003Mesg Code: 2517 Invalid month   TstDate: \u0000\u008e2022-13- Mask used:YYYY-MM-DD    "
     }
    }
   },
   "then": {
    "commarea": {
     "LS-DATE": "2000-02-29",
     "LS-DATE-FORMAT": "YYYY-MM-DD",
     "LS-RESULT": "0000Mesg Code: 0000 Date is valid   TstDate: \u0000\u008e2000-02- Mask used:YYYY-MM-DD    "
    },
    "exit": {
     "kind": "EXIT PROGRAM",
     "RETURN-CODE": 0
    }
   },
   "evidence": [
    "app/cbl/CSUTLDTC.cbl:42-57",
    "app/cbl/CSUTLDTC.cbl:62",
    "app/cbl/CSUTLDTC.cbl:83-124",
    "app/cbl/CSUTLDTC.cbl:128-130",
    "app/cbl/CSUTLDTC.cbl:139-140",
    "app/cbl/CSUTLDTC.cbl:152-154"
   ]
  }
 ]
}
```