These are source-derived batch scenarios; there are no screen keys, validations, or application transfers. Unlisted input files are empty. Fixture fields omitted below contain spaces for `PIC X` and zero for numeric pictures; shorter input strings are right-padded. Input files remain unchanged.

`file_statuses` injects a returned status for the specified operation and occurrence. Otherwise operations succeed, and exhausted reads return `10`. `messages` lists the complete ordered DISPLAY output, excluding platform line endings. Error scenarios assume CEE3ABD terminates execution; its abend code, diagnostics, and durability guarantees are platform-dependent and omitted.

Successful cases assume files compatible with the program’s declarations. The supplied JCL defines EXPFILE’s key at offset 28, whereas the program declares offset 27. Each export is 500 bytes, using CVEXPORT’s binary/packed storage. Numeric strings below express full-picture logical values. `EXPORT-TIMESTAMP(1:22)` denotes its known prefix; its final four bytes are unset by the source and omitted.

```json
{
  "program": "CBEXPORT",
  "scenarios": [
    {
      "id": "first-entry-empty-files-and-ignored-parm",
      "purpose": "First entry accepts an unused parameter, handles EOF on every input, and reports nine-digit zero counts.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00.87"
      },
      "when": {"run": true, "parm": "UNRECOGNIZED"},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "CBEXPORT: Transactions exported: 000000000",
          "CBEXPORT: Processing card records",
          "CBEXPORT: Cards exported: 000000000",
          "CBEXPORT: Export completed",
          "CBEXPORT: Customers Exported: 000000000",
          "CBEXPORT: Accounts Exported: 000000000",
          "CBEXPORT: XRefs Exported: 000000000",
          "CBEXPORT: Transactions Exported: 000000000",
          "CBEXPORT: Cards Exported: 000000000",
          "CBEXPORT: Total Records Exported: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:123-158",
        "app/cbl/CBEXPORT.cbl:161-240",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-454",
        "app/cbl/CBEXPORT.cbl:496-519",
        "app/cbl/CBEXPORT.cbl:554-573"
      ]
    },
    {
      "id": "export-all-types-in-file-and-key-order",
      "purpose": "Map every field, sequence all five record types, repeat XREF processing, and copy invalid dates, inactive cards and orphan references as the source does; platform-dependent timestamp suffixes are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00.87",
        "data": [
          {
            "store": "CUSTFILE",
            "key": "000000123",
            "absent": false,
            "fields": {
              "CUST-ID": "000000123",
              "CUST-FIRST-NAME": "ADA",
              "CUST-MIDDLE-NAME": "M",
              "CUST-LAST-NAME": "LOVELACE",
              "CUST-ADDR-LINE-1": "1 MAIN ST",
              "CUST-ADDR-LINE-2": "APT 2",
              "CUST-ADDR-LINE-3": "LONDON",
              "CUST-ADDR-STATE-CD": "NY",
              "CUST-ADDR-COUNTRY-CD": "USA",
              "CUST-ADDR-ZIP": "12345",
              "CUST-PHONE-NUM-1": "+1-555-0101",
              "CUST-PHONE-NUM-2": "+1-555-0102",
              "CUST-SSN": "000001234",
              "CUST-GOVT-ISSUED-ID": "GOV-123",
              "CUST-DOB-YYYY-MM-DD": "1900-02-31",
              "CUST-EFT-ACCOUNT-ID": "0123456789",
              "CUST-PRI-CARD-HOLDER-IND": "?",
              "CUST-FICO-CREDIT-SCORE": "007"
            }
          },
          {
            "store": "ACCTFILE",
            "key": "00000000456",
            "absent": false,
            "fields": {
              "ACCT-ID": "00000000456",
              "ACCT-ACTIVE-STATUS": "N",
              "ACCT-CURR-BAL": "-9999999999.99",
              "ACCT-CREDIT-LIMIT": "+9876543210.98",
              "ACCT-CASH-CREDIT-LIMIT": "+0000000000.01",
              "ACCT-OPEN-DATE": "2021-01-01",
              "ACCT-EXPIRAION-DATE": "2020-01-01",
              "ACCT-REISSUE-DATE": "2022-01-01",
              "ACCT-CURR-CYC-CREDIT": "-0000000002.03",
              "ACCT-CURR-CYC-DEBIT": "-0000000123.45",
              "ACCT-ADDR-ZIP": "12345",
              "ACCT-GROUP-ID": "GROUP1"
            }
          },
          {
            "store": "XREFFILE",
            "key": "9999999999999999",
            "absent": false,
            "fields": {
              "XREF-CARD-NUM": "9999999999999999",
              "XREF-CUST-ID": "999999999",
              "XREF-ACCT-ID": "99999999999"
            }
          },
          {
            "store": "XREFFILE",
            "key": "0000000000000000",
            "absent": false,
            "fields": {
              "XREF-CARD-NUM": "0000000000000000",
              "XREF-CUST-ID": "000000000",
              "XREF-ACCT-ID": "00000000000"
            }
          },
          {
            "store": "TRANSACT",
            "key": "0000000000000001",
            "absent": false,
            "fields": {
              "TRAN-ID": "0000000000000001",
              "TRAN-TYPE-CD": "ZZ",
              "TRAN-CAT-CD": "9999",
              "TRAN-SOURCE": "MIGRATION",
              "TRAN-DESC": "TEST PURCHASE",
              "TRAN-AMT": "-999999999.99",
              "TRAN-MERCHANT-ID": "999999999",
              "TRAN-MERCHANT-NAME": "SHOP",
              "TRAN-MERCHANT-CITY": "ROME",
              "TRAN-MERCHANT-ZIP": "00100",
              "TRAN-CARD-NUM": "NO-CARD-00000000",
              "TRAN-ORIG-TS": "2022-06-09 01:02:03.123456",
              "TRAN-PROC-TS": "2022-06-10 04:05:06.654321"
            }
          },
          {
            "store": "CARDFILE",
            "key": "ABCD000000000001",
            "absent": false,
            "fields": {
              "CARD-NUM": "ABCD000000000001",
              "CARD-ACCT-ID": "99999999998",
              "CARD-CVV-CD": "007",
              "CARD-EMBOSSED-NAME": "ADA LOVELACE",
              "CARD-EXPIRAION-DATE": "not-a-date",
              "CARD-ACTIVE-STATUS": "N"
            }
          }
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "C",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000001",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-CUST-ID": "000000123",
              "EXP-CUST-FIRST-NAME": "ADA                      ",
              "EXP-CUST-MIDDLE-NAME": "M                        ",
              "EXP-CUST-LAST-NAME": "LOVELACE                 ",
              "EXP-CUST-ADDR-LINE(1)": "1 MAIN ST                                         ",
              "EXP-CUST-ADDR-LINE(2)": "APT 2                                             ",
              "EXP-CUST-ADDR-LINE(3)": "LONDON                                            ",
              "EXP-CUST-ADDR-STATE-CD": "NY",
              "EXP-CUST-ADDR-COUNTRY-CD": "USA",
              "EXP-CUST-ADDR-ZIP": "12345     ",
              "EXP-CUST-PHONE-NUM(1)": "+1-555-0101    ",
              "EXP-CUST-PHONE-NUM(2)": "+1-555-0102    ",
              "EXP-CUST-SSN": "000001234",
              "EXP-CUST-GOVT-ISSUED-ID": "GOV-123             ",
              "EXP-CUST-DOB-YYYY-MM-DD": "1900-02-31",
              "EXP-CUST-EFT-ACCOUNT-ID": "0123456789",
              "EXP-CUST-PRI-CARD-HOLDER-IND": "?",
              "EXP-CUST-FICO-CREDIT-SCORE": "007",
              "FILLER": "                                                                                                                                      "
            }
          },
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000002",
            "fields": {
              "EXPORT-REC-TYPE": "A",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000002",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-ACCT-ID": "00000000456",
              "EXP-ACCT-ACTIVE-STATUS": "N",
              "EXP-ACCT-CURR-BAL": "-9999999999.99",
              "EXP-ACCT-CREDIT-LIMIT": "+9876543210.98",
              "EXP-ACCT-CASH-CREDIT-LIMIT": "+0000000000.01",
              "EXP-ACCT-OPEN-DATE": "2021-01-01",
              "EXP-ACCT-EXPIRAION-DATE": "2020-01-01",
              "EXP-ACCT-REISSUE-DATE": "2022-01-01",
              "EXP-ACCT-CURR-CYC-CREDIT": "-0000000002.03",
              "EXP-ACCT-CURR-CYC-DEBIT": "-0000000123.45",
              "EXP-ACCT-ADDR-ZIP": "12345     ",
              "EXP-ACCT-GROUP-ID": "GROUP1    ",
              "FILLER": "                                                                                                                                                                                                                                                                                                                                                                "
            }
          },
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000003",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000003",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-XREF-CARD-NUM": "0000000000000000",
              "EXP-XREF-CUST-ID": "000000000",
              "EXP-XREF-ACCT-ID": "00000000000",
              "FILLER": "                                                                                                                                                                                                                                                                                                                                                                                                                                           "
            }
          },
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000004",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000004",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-XREF-CARD-NUM": "9999999999999999",
              "EXP-XREF-CUST-ID": "999999999",
              "EXP-XREF-ACCT-ID": "99999999999",
              "FILLER": "                                                                                                                                                                                                                                                                                                                                                                                                                                           "
            }
          },
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000005",
            "fields": {
              "EXPORT-REC-TYPE": "T",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000005",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-TRAN-ID": "0000000000000001",
              "EXP-TRAN-TYPE-CD": "ZZ",
              "EXP-TRAN-CAT-CD": "9999",
              "EXP-TRAN-SOURCE": "MIGRATION ",
              "EXP-TRAN-DESC": "TEST PURCHASE                                                                                       ",
              "EXP-TRAN-AMT": "-999999999.99",
              "EXP-TRAN-MERCHANT-ID": "999999999",
              "EXP-TRAN-MERCHANT-NAME": "SHOP                                              ",
              "EXP-TRAN-MERCHANT-CITY": "ROME                                              ",
              "EXP-TRAN-MERCHANT-ZIP": "00100     ",
              "EXP-TRAN-CARD-NUM": "NO-CARD-00000000",
              "EXP-TRAN-ORIG-TS": "2022-06-09 01:02:03.123456",
              "EXP-TRAN-PROC-TS": "2022-06-10 04:05:06.654321",
              "FILLER": "                                                                                                                                            "
            }
          },
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000006",
            "fields": {
              "EXPORT-REC-TYPE": "D",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000006",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-CARD-NUM": "ABCD000000000001",
              "EXP-CARD-ACCT-ID": "99999999998",
              "EXP-CARD-CVV-CD": "007",
              "EXP-CARD-EMBOSSED-NAME": "ADA LOVELACE                                      ",
              "EXP-CARD-EXPIRAION-DATE": "not-a-date",
              "EXP-CARD-ACTIVE-STATUS": "N",
              "FILLER": "                                                                                                                                                                                                                                                                                                                                                                                     "
            }
          }
        ],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000001",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000001",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000002",
          "CBEXPORT: Processing transaction records",
          "CBEXPORT: Transactions exported: 000000001",
          "CBEXPORT: Processing card records",
          "CBEXPORT: Cards exported: 000000001",
          "CBEXPORT: Export completed",
          "CBEXPORT: Customers Exported: 000000001",
          "CBEXPORT: Accounts Exported: 000000001",
          "CBEXPORT: XRefs Exported: 000000002",
          "CBEXPORT: Transactions Exported: 000000001",
          "CBEXPORT: Cards Exported: 000000001",
          "CBEXPORT: Total Records Exported: 000000006"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:35-92",
        "app/cbl/CBEXPORT.cbl:123-158",
        "app/cbl/CBEXPORT.cbl:172-195",
        "app/cbl/CBEXPORT.cbl:243-551",
        "app/cbl/CBEXPORT.cbl:554-573",
        "app/cpy/CVCUS01Y.cpy:4-23",
        "app/cpy/CVACT01Y.cpy:4-17",
        "app/cpy/CVACT02Y.cpy:4-11",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVTRA05Y.cpy:4-18",
        "app/cpy/CVEXPORT.cpy:9-100"
      ]
    },
    {
      "id": "customer-open-fails",
      "purpose": "A non-00 customer OPEN status stops initialization before subsequent opens or date/time displays.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "CUSTFILE", "operation": "OPEN INPUT", "occurrence": 1, "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open CUSTOMER-INPUT, Status: 35",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:200-205",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "account-open-fails",
      "purpose": "After CUSTOMER-INPUT opens, a non-00 ACCOUNT-INPUT OPEN status aborts initialization.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "ACCTFILE", "operation": "OPEN INPUT", "occurrence": 1, "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open ACCOUNT-INPUT, Status: 35",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:200-212",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "xref-open-fails",
      "purpose": "After customer and account opens succeed, a non-00 XREF-INPUT OPEN status aborts initialization.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "XREFFILE", "operation": "OPEN INPUT", "occurrence": 1, "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open XREF-INPUT, Status: 35",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:200-219",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "transaction-open-fails",
      "purpose": "A non-00 TRANSACTION-INPUT OPEN status stops initialization before CARD-INPUT and EXPORT-OUTPUT are opened.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "TRANSACT", "operation": "OPEN INPUT", "occurrence": 1, "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open TRANSACTION-INPUT, Status: 35",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:200-226",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "card-open-fails",
      "purpose": "A non-00 CARD-INPUT OPEN status stops initialization before EXPORT-OUTPUT is opened.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "CARDFILE", "operation": "OPEN INPUT", "occurrence": 1, "status": "35"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open CARD-INPUT, Status: 35",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:200-233",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "export-open-attribute-mismatch",
      "purpose": "If the runtime reports 39 for the supplied output-cluster key mismatch, display that status and abort as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "EXPFILE", "operation": "OPEN OUTPUT", "occurrence": 1, "status": "39"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "ERROR: Cannot open EXPORT-OUTPUT, Status: 39",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:65-69",
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:235-240",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVEXPORT.cpy:10-18",
        "app/jcl/CBEXPORT.jcl:30-33"
      ]
    },
    {
      "id": "customer-read-status-four-is-fatal",
      "purpose": "READ status 04 is neither success nor EOF and causes an abend before any customer export.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "CUSTFILE", "operation": "READ", "occurrence": 1, "status": "04"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "ERROR: Reading CUSTOMER-INPUT, Status: 04",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:100-102",
        "app/cbl/CBEXPORT.cbl:161-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "account-read-not-found-is-fatal",
      "purpose": "READ status 23 is an error, rather than an empty-file result, after the empty customer phase.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "ACCTFILE", "operation": "READ", "occurrence": 1, "status": "23"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "ERROR: Reading ACCOUNT-INPUT, Status: 23",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:103-105",
        "app/cbl/CBEXPORT.cbl:151-158",
        "app/cbl/CBEXPORT.cbl:163-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "xref-read-not-found-is-fatal",
      "purpose": "A non-00/non-10 XREF read status aborts before any cross-reference export.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "XREFFILE", "operation": "READ", "occurrence": 1, "status": "23"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "ERROR: Reading XREF-INPUT, Status: 23",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:106-108",
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "transaction-read-fails",
      "purpose": "A non-00/non-10 transaction read status stops the run before card processing and final statistics.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "TRANSACT", "operation": "READ", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "ERROR: Reading TRANSACTION-INPUT, Status: 30",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:109-111",
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-454",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "card-read-fails",
      "purpose": "A non-00/non-10 card read status aborts even after all preceding phases have completed.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "CARDFILE", "operation": "READ", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "CBEXPORT: Transactions exported: 000000000",
          "CBEXPORT: Processing card records",
          "ERROR: Reading CARD-INPUT, Status: 30",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:112-114",
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-454",
        "app/cbl/CBEXPORT.cbl:496-519",
        "app/cbl/CBEXPORT.cbl:576-579"
      ]
    },
    {
      "id": "customer-write-fails",
      "purpose": "A failed customer WRITE aborts before customer counters are incremented or any subsequent read occurs.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "CUSTFILE",
            "key": "000000001",
            "fields": {"CUST-ID": "000000001"},
            "absent": false
          }
        ],
        "file_statuses": [
          {"store": "EXPFILE", "operation": "WRITE", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "ERROR: Writing export record, Status: 30",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:163-169",
        "app/cbl/CBEXPORT.cbl:243-310",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVCUS01Y.cpy:4-23"
      ]
    },
    {
      "id": "account-write-duplicate-key",
      "purpose": "A returned duplicate-key status on an account WRITE is fatal, with no retry or skip.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "ACCTFILE",
            "key": "00000000001",
            "fields": {"ACCT-ID": "00000000001"},
            "absent": false
          }
        ],
        "file_statuses": [
          {"store": "EXPFILE", "operation": "WRITE", "occurrence": 1, "status": "22"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "ERROR: Writing export record, Status: 22",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:163-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-373",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVACT01Y.cpy:4-17"
      ]
    },
    {
      "id": "second-xref-write-fails-after-one-success",
      "purpose": "A second XREF WRITE failure stops processing without source-level rollback of the successful first WRITE; timestamp suffix and platform abend durability are omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "XREFFILE",
            "key": "0000000000000001",
            "fields": {
              "XREF-CARD-NUM": "0000000000000001",
              "XREF-CUST-ID": "000000000",
              "XREF-ACCT-ID": "00000000000"
            },
            "absent": false
          },
          {
            "store": "XREFFILE",
            "key": "0000000000000002",
            "fields": {
              "XREF-CARD-NUM": "0000000000000002",
              "XREF-CUST-ID": "000000000",
              "XREF-ACCT-ID": "00000000000"
            },
            "absent": false
          }
        ],
        "file_statuses": [
          {"store": "EXPFILE", "operation": "WRITE", "occurrence": 2, "status": "21"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [
          {
            "store": "EXPFILE",
            "operation": "WRITE",
            "key": "000000001",
            "fields": {
              "EXPORT-REC-TYPE": "X",
              "EXPORT-TIMESTAMP(1:22)": "2022-06-10 10:00:00.00",
              "EXPORT-SEQUENCE-NUM": "000000001",
              "EXPORT-BRANCH-ID": "0001",
              "EXPORT-REGION-CODE": "NORTH",
              "EXP-XREF-CARD-NUM": "0000000000000001",
              "EXP-XREF-CUST-ID": "000000000",
              "EXP-XREF-ACCT-ID": "00000000000",
              "FILLER": "                                                                                                                                                                                                                                                                                                                                                                                                                                           "
            }
          }
        ],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "ERROR: Writing export record, Status: 21",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:163-195",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-428",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVACT03Y.cpy:4-8",
        "app/cpy/CVEXPORT.cpy:9-19",
        "app/cpy/CVEXPORT.cpy:84-88"
      ]
    },
    {
      "id": "transaction-write-fails",
      "purpose": "A failed transaction WRITE aborts before its counters, card processing, and finalization.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "TRANSACT",
            "key": "0000000000000001",
            "fields": {"TRAN-ID": "0000000000000001"},
            "absent": false
          }
        ],
        "file_statuses": [
          {"store": "EXPFILE", "operation": "WRITE", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "ERROR: Writing export record, Status: 30",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-493",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVTRA05Y.cpy:4-18"
      ]
    },
    {
      "id": "card-write-fails",
      "purpose": "A failed card WRITE aborts before card counters and the completion report.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "CARDFILE",
            "key": "0000000000000001",
            "fields": {"CARD-NUM": "0000000000000001"},
            "absent": false
          }
        ],
        "file_statuses": [
          {"store": "EXPFILE", "operation": "WRITE", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "CBEXPORT: Transactions exported: 000000000",
          "CBEXPORT: Processing card records",
          "ERROR: Writing export record, Status: 30",
          "CBEXPORT: ABENDING PROGRAM"
        ],
        "exit": {"kind": "ABEND", "program": "CEE3ABD", "arguments": []}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-454",
        "app/cbl/CBEXPORT.cbl:496-551",
        "app/cbl/CBEXPORT.cbl:576-579",
        "app/cpy/CVACT02Y.cpy:4-11"
      ]
    },
    {
      "id": "close-failures-still-report-completion",
      "purpose": "Ignore returned error statuses from all six CLOSE operations and report completion as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00",
        "file_statuses": [
          {"store": "CUSTFILE", "operation": "CLOSE", "occurrence": 1, "status": "30"},
          {"store": "ACCTFILE", "operation": "CLOSE", "occurrence": 1, "status": "30"},
          {"store": "XREFFILE", "operation": "CLOSE", "occurrence": 1, "status": "30"},
          {"store": "TRANSACT", "operation": "CLOSE", "occurrence": 1, "status": "30"},
          {"store": "CARDFILE", "operation": "CLOSE", "occurrence": 1, "status": "30"},
          {"store": "EXPFILE", "operation": "CLOSE", "occurrence": 1, "status": "30"}
        ]
      },
      "when": {"run": true, "parm": ""},
      "then": {
        "data_changes": [],
        "messages": [
          "CBEXPORT: Starting Customer Data Export",
          "CBEXPORT: Export Date: 2022-06-10",
          "CBEXPORT: Export Time: 10:00:00",
          "CBEXPORT: Processing customer records",
          "CBEXPORT: Customers exported: 000000000",
          "CBEXPORT: Processing account records",
          "CBEXPORT: Accounts exported: 000000000",
          "CBEXPORT: Processing cross-reference records",
          "CBEXPORT: Cross-references exported: 000000000",
          "CBEXPORT: Processing transaction records",
          "CBEXPORT: Transactions exported: 000000000",
          "CBEXPORT: Processing card records",
          "CBEXPORT: Cards exported: 000000000",
          "CBEXPORT: Export completed",
          "CBEXPORT: Customers Exported: 000000000",
          "CBEXPORT: Accounts Exported: 000000000",
          "CBEXPORT: XRefs Exported: 000000000",
          "CBEXPORT: Transactions Exported: 000000000",
          "CBEXPORT: Cards Exported: 000000000",
          "CBEXPORT: Total Records Exported: 000000000"
        ],
        "exit": {"kind": "GOBACK"}
      },
      "evidence": [
        "app/cbl/CBEXPORT.cbl:151-169",
        "app/cbl/CBEXPORT.cbl:243-266",
        "app/cbl/CBEXPORT.cbl:312-335",
        "app/cbl/CBEXPORT.cbl:376-399",
        "app/cbl/CBEXPORT.cbl:431-454",
        "app/cbl/CBEXPORT.cbl:496-519",
        "app/cbl/CBEXPORT.cbl:554-573"
      ]
    }
  ]
}
```

Uncovered paragraphs: none.