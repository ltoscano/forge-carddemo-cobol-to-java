These are source-derived batch scenarios; there are no screens, AIDs, lookup operations, or CICS transfers. Each scenario starts a fresh invocation. Fixtures use the copybook storage formats: omitted numeric fields contain valid zero, omitted alphanumeric fields contain spaces, and short input strings are right-padded. EXPFILE keys supply EXPORT-SEQUENCE-NUM and determine sequential read order. Unspecified files are empty; file operations succeed with status `00`, and exhaustion returns `10`. `file_responses` overrides those defaults.

Expected strings include significant padding. Signed numeric strings express the picture’s logical digits and scale. `output_contains` lists the complete, ordered application DISPLAY output. DELETE changes represent existing records removed by OPEN OUTPUT. Successful runs assume CARDOUT is bound; the supplied job omits its DD. Fatal cases assume CEE3ABD does not return; platform abend details and persistence after abnormal termination are unspecified. Uninitialized output FILLER bytes are omitted.

```json
{
  "program": "CBIMPORT",
  "scenarios": [
    {
      "id": "first-entry-empty-input-replaces-output",
      "purpose": "First entry replaces existing output contents and completes on immediate EOF; the platform return code is unspecified.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "CUSTOUT", "key": null, "fields": {"CUST-ID": "999999999"}, "absent": false},
          {"store": "ACCTOUT", "key": null, "fields": {"ACCT-ID": "99999999999"}, "absent": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {"store": "CUSTOUT", "operation": "DELETE", "key": null, "fields": {"CUST-ID": "999999999"}},
          {"store": "ACCTOUT", "operation": "DELETE", "key": null, "fields": {"ACCT-ID": "99999999999"}}
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000000",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-245",
        "app/cbl/CBIMPORT.cbl:250-267",
        "app/cbl/CBIMPORT.cbl:449-478"
      ]
    },
    {
      "id": "customer-conversion-with-unvalidated-values",
      "purpose": "Maps every C field without validating header, DOB, holder indicator, or score, as the source does; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "C",
              "EXPORT-TIMESTAMP": "not-a-timestamp",
              "EXPORT-BRANCH-ID": "????",
              "EXPORT-REGION-CODE": "!!!!!",
              "EXP-CUST-ID": "000000123",
              "EXP-CUST-FIRST-NAME": "Ada",
              "EXP-CUST-MIDDLE-NAME": "M",
              "EXP-CUST-LAST-NAME": "Lovelace",
              "EXP-CUST-ADDR-LINE(1)": "1 Main St",
              "EXP-CUST-ADDR-LINE(2)": "Suite 2",
              "EXP-CUST-ADDR-LINE(3)": "London",
              "EXP-CUST-ADDR-STATE-CD": "LN",
              "EXP-CUST-ADDR-COUNTRY-CD": "GBR",
              "EXP-CUST-ADDR-ZIP": "SW1A 1AA",
              "EXP-CUST-PHONE-NUM(1)": "+442012345678",
              "EXP-CUST-PHONE-NUM(2)": "+442087654321",
              "EXP-CUST-SSN": "001234567",
              "EXP-CUST-GOVT-ISSUED-ID": "P1234567",
              "EXP-CUST-DOB-YYYY-MM-DD": "1900-99-99",
              "EXP-CUST-EFT-ACCOUNT-ID": "0000000123",
              "EXP-CUST-PRI-CARD-HOLDER-IND": "?",
              "EXP-CUST-FICO-CREDIT-SCORE": "999"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "CUSTOUT",
            "operation": "WRITE",
            "key": null,
            "fields": {
              "CUST-ID": "000000123",
              "CUST-FIRST-NAME": "Ada                      ",
              "CUST-MIDDLE-NAME": "M                        ",
              "CUST-LAST-NAME": "Lovelace                 ",
              "CUST-ADDR-LINE-1": "1 Main St                                         ",
              "CUST-ADDR-LINE-2": "Suite 2                                           ",
              "CUST-ADDR-LINE-3": "London                                            ",
              "CUST-ADDR-STATE-CD": "LN",
              "CUST-ADDR-COUNTRY-CD": "GBR",
              "CUST-ADDR-ZIP": "SW1A 1AA  ",
              "CUST-PHONE-NUM-1": "+442012345678  ",
              "CUST-PHONE-NUM-2": "+442087654321  ",
              "CUST-SSN": "001234567",
              "CUST-GOVT-ISSUED-ID": "P1234567            ",
              "CUST-DOB-YYYY-MM-DD": "1900-99-99",
              "CUST-EFT-ACCOUNT-ID": "0000000123",
              "CUST-PRI-CARD-HOLDER-IND": "?",
              "CUST-FICO-CREDIT-SCORE": "999"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000001",
          "CBIMPORT: Customers Imported: 000000001",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:290-320",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:9-42",
        "app/cpy/CVCUS01Y.cpy:4-23"
      ]
    },
    {
      "id": "account-converts-packed-binary-and-display-numbers",
      "purpose": "Maps every A field, preserving signed amounts and scale across storage formats; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "A",
              "EXP-ACCT-ID": "00000000123",
              "EXP-ACCT-ACTIVE-STATUS": "Y",
              "EXP-ACCT-CURR-BAL": "-0000000123.45",
              "EXP-ACCT-CREDIT-LIMIT": "+0000010000.00",
              "EXP-ACCT-CASH-CREDIT-LIMIT": "+0000000250.75",
              "EXP-ACCT-OPEN-DATE": "2020-01-02",
              "EXP-ACCT-EXPIRAION-DATE": "2025-12-31",
              "EXP-ACCT-REISSUE-DATE": "2021-02-03",
              "EXP-ACCT-CURR-CYC-CREDIT": "+0000000012.34",
              "EXP-ACCT-CURR-CYC-DEBIT": "-0000000056.78",
              "EXP-ACCT-ADDR-ZIP": "12345",
              "EXP-ACCT-GROUP-ID": "GOLD"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "ACCTOUT",
            "operation": "WRITE",
            "key": null,
            "fields": {
              "ACCT-ID": "00000000123",
              "ACCT-ACTIVE-STATUS": "Y",
              "ACCT-CURR-BAL": "-0000000123.45",
              "ACCT-CREDIT-LIMIT": "+0000010000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+0000000250.75",
              "ACCT-OPEN-DATE": "2020-01-02",
              "ACCT-EXPIRAION-DATE": "2025-12-31",
              "ACCT-REISSUE-DATE": "2021-02-03",
              "ACCT-CURR-CYC-CREDIT": "+0000000012.34",
              "ACCT-CURR-CYC-DEBIT": "-0000000056.78",
              "ACCT-ADDR-ZIP": "12345     ",
              "ACCT-GROUP-ID": "GOLD      "
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000001",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000001",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:325-349",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:47-60",
        "app/cpy/CVACT01Y.cpy:4-17"
      ]
    },
    {
      "id": "xref-imports-without-customer-or-account",
      "purpose": "Writes X despite having no corresponding C or A record, as the source does; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXP-XREF-CARD-NUM": "4000000000000001",
              "EXP-XREF-CUST-ID": "000000123",
              "EXP-XREF-ACCT-ID": "00000000123"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "XREFOUT",
            "operation": "WRITE",
            "key": null,
            "fields": {
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000123",
              "XREF-ACCT-ID": "00000000123"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000001",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000001",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:354-369",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:84-88",
        "app/cpy/CVACT03Y.cpy:4-8"
      ]
    },
    {
      "id": "transaction-converts-amount-and-merchant-id",
      "purpose": "Maps every T field, including packed signed amount, binary merchant ID, and timestamps; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "T",
              "EXP-TRAN-ID": "0000000000000001",
              "EXP-TRAN-TYPE-CD": "01",
              "EXP-TRAN-CAT-CD": "0012",
              "EXP-TRAN-SOURCE": "BRANCH",
              "EXP-TRAN-DESC": "Refund",
              "EXP-TRAN-AMT": "-000000123.45",
              "EXP-TRAN-MERCHANT-ID": "000000042",
              "EXP-TRAN-MERCHANT-NAME": "Shop",
              "EXP-TRAN-MERCHANT-CITY": "Rome",
              "EXP-TRAN-MERCHANT-ZIP": "00100",
              "EXP-TRAN-CARD-NUM": "4000000000000001",
              "EXP-TRAN-ORIG-TS": "2021-12-31 23:59:59.123456",
              "EXP-TRAN-PROC-TS": "2022-01-01 00:00:00.654321"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "TRNXOUT",
            "operation": "WRITE",
            "key": null,
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "01",
              "TRAN-CAT-CD": "0012",
              "TRAN-SOURCE": "BRANCH    ",
              "TRAN-DESC": "Refund                                                                                              ",
              "TRAN-AMT": "-000000123.45",
              "TRAN-MERCHANT-ID": "000000042",
              "TRAN-MERCHANT-NAME": "Shop                                              ",
              "TRAN-MERCHANT-CITY": "Rome                                              ",
              "TRAN-MERCHANT-ZIP": "00100     ",
              "TRAN-CARD-NUM": "4000000000000001",
              "TRAN-ORIG-TS": "2021-12-31 23:59:59.123456",
              "TRAN-PROC-TS": "2022-01-01 00:00:00.654321"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000001",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000001",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:374-399",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:65-79",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "card-converts-binary-fields-without-date-validation",
      "purpose": "Maps every D field and accepts invalid expiry/status values, as the source does; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "D",
              "EXP-CARD-NUM": "4000000000000001",
              "EXP-CARD-ACCT-ID": "00000000123",
              "EXP-CARD-CVV-CD": "007",
              "EXP-CARD-EMBOSSED-NAME": "ADA LOVELACE",
              "EXP-CARD-EXPIRAION-DATE": "bad-date!!",
              "EXP-CARD-ACTIVE-STATUS": "?"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "CARDOUT",
            "operation": "WRITE",
            "key": null,
            "fields": {
              "CARD-NUM": "4000000000000001",
              "CARD-ACCT-ID": "00000000123",
              "CARD-CVV-CD": "007",
              "CARD-EMBOSSED-NAME": "ADA LOVELACE                                      ",
              "CARD-EXPIRAION-DATE": "bad-date!!",
              "CARD-ACTIVE-STATUS": "?"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000001",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000001",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:404-422",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:93-100",
        "app/cpy/CVACT02Y.cpy:4-11"
      ]
    },
    {
      "id": "duplicate-business-key-appends-in-export-key-order",
      "purpose": "Appends duplicate card references in EXPORT-SEQUENCE-NUM order and ignores PARM, as the source does; uninitialized FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE",
            "key": "000000002",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXP-XREF-CARD-NUM": "4000000000000001",
              "EXP-XREF-CUST-ID": "000000222",
              "EXP-XREF-ACCT-ID": "00000000222"
            },
            "absent": false
          },
          {
            "store": "EXPFILE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXP-XREF-CARD-NUM": "4000000000000001",
              "EXP-XREF-CUST-ID": "000000111",
              "EXP-XREF-ACCT-ID": "00000000111"
            },
            "absent": false
          }
        ]
      },
      "when": {"run": true, "parm": "IGNORED"},
      "then": {
        "data_changes": [
          {
            "store": "XREFOUT", "operation": "WRITE", "key": null,
            "fields": {
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000111",
              "XREF-ACCT-ID": "00000000111"
            }
          },
          {
            "store": "XREFOUT", "operation": "WRITE", "key": null,
            "fields": {
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000222",
              "XREF-ACCT-ID": "00000000222"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000002",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000002",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:37-41",
        "app/cbl/CBIMPORT.cbl:162-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:354-369",
        "app/cbl/CBIMPORT.cbl:449-478",
        "app/cpy/CVEXPORT.cpy:16-19",
        "app/cpy/CVEXPORT.cpy:84-88",
        "app/cpy/CVACT03Y.cpy:4-8"
      ]
    },
    {
      "id": "unknown-types-write-padded-errors-and-truncate-sequence",
      "purpose": "Treats lowercase, blank, and unsupported types as unknown, truncates sequence to seven digits, and still reports no validation errors, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "c"}, "absent": false},
          {"store": "EXPFILE", "key": "000000002", "fields": {"EXPORT-REC-TYPE": " "}, "absent": false},
          {"store": "EXPFILE", "key": "123456789", "fields": {"EXPORT-REC-TYPE": "Z", "EXPORT-TIMESTAMP": "not-the-error-clock"}, "absent": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "ERROUT", "operation": "WRITE", "key": null,
            "fields": {
              "ERROR-OUTPUT-RECORD": "2022011010000012+0100     |c|0000001|Unknown record type encountered                                                                "
            }
          },
          {
            "store": "ERROUT", "operation": "WRITE", "key": null,
            "fields": {
              "ERROR-OUTPUT-RECORD": "2022011010000012+0100     | |0000002|Unknown record type encountered                                                                "
            }
          },
          {
            "store": "ERROUT", "operation": "WRITE", "key": null,
            "fields": {
              "ERROR-OUTPUT-RECORD": "2022011010000012+0100     |Z|3456789|Unknown record type encountered                                                                "
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000003",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000003",
          "CBIMPORT: Unknown Record Types: 000000003"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:106-109",
        "app/cbl/CBIMPORT.cbl:152-160",
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:427-478",
        "app/cpy/CVEXPORT.cpy:9-19"
      ]
    },
    {
      "id": "error-write-failure-counts-and-continues",
      "purpose": "Counts a failed ERROUT write as written and continues through another unknown and a known record, as the source does; XREF FILLER bytes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "Z"}, "absent": false},
          {"store": "EXPFILE", "key": "000000002", "fields": {"EXPORT-REC-TYPE": "Z"}, "absent": false},
          {
            "store": "EXPFILE", "key": "000000003",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXP-XREF-CARD-NUM": "4000000000000001",
              "EXP-XREF-CUST-ID": "000000123",
              "EXP-XREF-ACCT-ID": "00000000123"
            },
            "absent": false
          }
        ],
        "file_responses": [
          {"store": "ERROUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "ERROUT", "operation": "WRITE", "key": null,
            "fields": {
              "ERROR-OUTPUT-RECORD": "2022011010000012+0100     |Z|0000002|Unknown record type encountered                                                                "
            }
          },
          {
            "store": "XREFOUT", "operation": "WRITE", "key": null,
            "fields": {
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000123",
              "XREF-ACCT-ID": "00000000123"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing error record, Status: 30",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000003",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000001",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000002",
          "CBIMPORT: Unknown Record Types: 000000002"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:152-160",
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:354-369",
        "app/cbl/CBIMPORT.cbl:427-478",
        "app/cpy/CVACT03Y.cpy:4-8"
      ]
    },
    {
      "id": "export-open-failure",
      "purpose": "Stops at EXPORT-INPUT OPEN failure before opening outputs or displaying the import date; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [{"store": "EXPFILE", "absent": true}],
        "file_responses": [
          {"store": "EXPFILE", "operation": "OPEN INPUT", "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open EXPORT-INPUT, Status: 35",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-203",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "customer-open-failure",
      "purpose": "Stops at CUSTOMER-OUTPUT OPEN failure before opening ACCOUNT-OUTPUT; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "CUSTOUT", "operation": "OPEN OUTPUT", "status": "37"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open CUSTOMER-OUTPUT, Status: 37",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-193",
        "app/cbl/CBIMPORT.cbl:198-212",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "account-open-failure",
      "purpose": "Stops at ACCOUNT-OUTPUT OPEN failure before opening XREF-OUTPUT; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "ACCTOUT", "operation": "OPEN OUTPUT", "status": "37"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open ACCOUNT-OUTPUT, Status: 37",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-193",
        "app/cbl/CBIMPORT.cbl:198-219",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "xref-open-failure",
      "purpose": "Stops at XREF-OUTPUT OPEN failure before opening TRANSACTION-OUTPUT; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "XREFOUT", "operation": "OPEN OUTPUT", "status": "37"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open XREF-OUTPUT, Status: 37",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-193",
        "app/cbl/CBIMPORT.cbl:198-226",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "transaction-open-failure",
      "purpose": "Stops at TRANSACTION-OUTPUT OPEN failure before opening CARD-OUTPUT; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "TRNXOUT", "operation": "OPEN OUTPUT", "status": "37"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open TRANSACTION-OUTPUT, Status: 37",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-193",
        "app/cbl/CBIMPORT.cbl:198-233",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "card-open-failure",
      "purpose": "Stops at CARD-OUTPUT OPEN failure before opening ERROR-OUTPUT; the supplied status is explicit and platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "CARDOUT", "operation": "OPEN OUTPUT", "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open CARD-OUTPUT, Status: 35",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:176-193",
        "app/cbl/CBIMPORT.cbl:198-240",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/jcl/CBIMPORT.jcl:22-60"
      ]
    },
    {
      "id": "error-output-open-failure",
      "purpose": "Stops at ERROR-OUTPUT OPEN failure before date/time displays and the first READ; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "ERROUT", "operation": "OPEN OUTPUT", "status": "37"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "ERROR: Cannot open ERROR-OUTPUT, Status: 37",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:198-245",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "first-read-non-eof-error",
      "purpose": "Treats a READ status other than 00 or 10 as fatal before processing a record; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "EXPFILE", "operation": "READ", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Reading EXPORT-INPUT, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:117-119",
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-267",
        "app/cbl/CBIMPORT.cbl:481-484"
      ]
    },
    {
      "id": "later-read-error-after-successful-write",
      "purpose": "Abends after an accepted XREF write when the next READ fails; FILLER bytes, platform abend details, and post-abend file persistence are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {
            "store": "EXPFILE", "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXP-XREF-CARD-NUM": "4000000000000001",
              "EXP-XREF-CUST-ID": "000000123",
              "EXP-XREF-ACCT-ID": "00000000123"
            },
            "absent": false
          }
        ],
        "file_responses": [
          {"store": "EXPFILE", "operation": "READ", "occurrence": 2, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "XREFOUT", "operation": "WRITE", "key": null,
            "fields": {
              "XREF-CARD-NUM": "4000000000000001",
              "XREF-CUST-ID": "000000123",
              "XREF-ACCT-ID": "00000000123"
            }
          }
        ],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Reading EXPORT-INPUT, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-285",
        "app/cbl/CBIMPORT.cbl:354-369",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVEXPORT.cpy:84-88"
      ]
    },
    {
      "id": "customer-write-failure",
      "purpose": "Abends on CUSTOMER-OUTPUT WRITE failure without writing an ERROUT record or printing statistics; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "C"}, "absent": false}
        ],
        "file_responses": [
          {"store": "CUSTOUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing customer record, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-274",
        "app/cbl/CBIMPORT.cbl:290-320",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVEXPORT.cpy:24-42",
        "app/cpy/CVCUS01Y.cpy:4-23"
      ]
    },
    {
      "id": "account-write-failure",
      "purpose": "Abends on ACCOUNT-OUTPUT WRITE failure without writing an ERROUT record or printing statistics; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "A"}, "absent": false}
        ],
        "file_responses": [
          {"store": "ACCTOUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing account record, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-276",
        "app/cbl/CBIMPORT.cbl:325-349",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVEXPORT.cpy:47-60",
        "app/cpy/CVACT01Y.cpy:4-17"
      ]
    },
    {
      "id": "xref-write-failure",
      "purpose": "Abends on XREF-OUTPUT WRITE failure without writing an ERROUT record or printing statistics; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "X"}, "absent": false}
        ],
        "file_responses": [
          {"store": "XREFOUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing xref record, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-278",
        "app/cbl/CBIMPORT.cbl:354-369",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVEXPORT.cpy:84-88",
        "app/cpy/CVACT03Y.cpy:4-8"
      ]
    },
    {
      "id": "transaction-write-failure",
      "purpose": "Abends on TRANSACTION-OUTPUT WRITE failure without writing an ERROUT record or printing statistics; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "T"}, "absent": false}
        ],
        "file_responses": [
          {"store": "TRNXOUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing transaction record, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-280",
        "app/cbl/CBIMPORT.cbl:374-399",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVEXPORT.cpy:65-79",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "card-write-failure",
      "purpose": "Abends on CARD-OUTPUT WRITE failure without writing an ERROUT record or printing statistics; platform abend details are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "data": [
          {"store": "EXPFILE", "key": "000000001", "fields": {"EXPORT-REC-TYPE": "D"}, "absent": false}
        ],
        "file_responses": [
          {"store": "CARDOUT", "operation": "WRITE", "occurrence": 1, "status": "30", "record_written": false}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "ERROR: Writing card record, Status: 30",
          "CBIMPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-282",
        "app/cbl/CBIMPORT.cbl:404-422",
        "app/cbl/CBIMPORT.cbl:481-484",
        "app/cpy/CVEXPORT.cpy:93-100",
        "app/cpy/CVACT02Y.cpy:4-11"
      ]
    },
    {
      "id": "close-failures-are-ignored",
      "purpose": "Ignores every CLOSE status and prints the normal completion report, as the source does; platform file-close diagnostics and final file state are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-01-10 10:00:00.12+01:00",
        "file_responses": [
          {"store": "EXPFILE", "operation": "CLOSE", "status": "30"},
          {"store": "CUSTOUT", "operation": "CLOSE", "status": "30"},
          {"store": "ACCTOUT", "operation": "CLOSE", "status": "30"},
          {"store": "XREFOUT", "operation": "CLOSE", "status": "30"},
          {"store": "TRNXOUT", "operation": "CLOSE", "status": "30"},
          {"store": "CARDOUT", "operation": "CLOSE", "status": "30"},
          {"store": "ERROUT", "operation": "CLOSE", "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "output_contains": [
          "CBIMPORT: Starting Customer Data Import",
          "CBIMPORT: Import Date: 2022-01-10",
          "CBIMPORT: Import Time: 10:00:00",
          "CBIMPORT: Import validation completed",
          "CBIMPORT: No validation errors detected",
          "CBIMPORT: Import completed",
          "CBIMPORT: Total Records Read: 000000000",
          "CBIMPORT: Customers Imported: 000000000",
          "CBIMPORT: Accounts Imported: 000000000",
          "CBIMPORT: XRefs Imported: 000000000",
          "CBIMPORT: Transactions Imported: 000000000",
          "CBIMPORT: Cards Imported: 000000000",
          "CBIMPORT: Errors Written: 000000000",
          "CBIMPORT: Unknown Record Types: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBIMPORT.cbl:165-193",
        "app/cbl/CBIMPORT.cbl:250-267",
        "app/cbl/CBIMPORT.cbl:449-478"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.