`given.after` reuses the named existing scenario, including its clock, records, commarea, and screen. Data overlays represent another user's change before the stimulus; omitted input fields retain their previous screen values. `data_changes: []` asserts no lasting changes to either file, preserving concurrent edits. Amount fields contain 15 characters, `INFOMSG` 45, and `ERRMSG` 78, including padding. Commands succeed unless an explicit response fixture says otherwise.

```json
{
  "program": "COACTUPC",
  "scenarios": [
    {
      "id": "conflict-acct-active-status",
      "purpose": "Reject a concurrent ACCT-ACTIVE-STATUS change and show the fetched status, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-ACTIVE-STATUS": "N"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSTTUS": "Y",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4115-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-credit-limit",
      "purpose": "Reject a concurrent ACCT-CREDIT-LIMIT change and show the fetched limit, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CREDIT-LIMIT": "+0000001001.00"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACRDLIM": "+      1,000.00",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4119-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-cash-credit-limit",
      "purpose": "Reject a concurrent ACCT-CASH-CREDIT-LIMIT change and show the fetched limit, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CASH-CREDIT-LIMIT": "+0000000201.00"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSHLIM": "+        200.00",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4121-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-cycle-credit",
      "purpose": "Reject a concurrent ACCT-CURR-CYC-CREDIT change and show the fetched amount, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CURR-CYC-CREDIT": "+0000000031.50"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACRCYCR": "+         30.50",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4123-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-cycle-debit",
      "purpose": "Reject a concurrent ACCT-CURR-CYC-DEBIT change and show the fetched amount, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-CURR-CYC-DEBIT": "+0000000041.75"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACRCYDB": "+         40.75",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4125-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-open-year",
      "purpose": "Reject a concurrent change to only the year of ACCT-OPEN-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-OPEN-DATE": "2016-01-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "OPNYEAR": "2015",
            "OPNMON": "01",
            "OPNDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4127-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-open-month",
      "purpose": "Reject a concurrent change to only the month of ACCT-OPEN-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-OPEN-DATE": "2015-02-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "OPNYEAR": "2015",
            "OPNMON": "01",
            "OPNDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4128-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-open-day",
      "purpose": "Reject a concurrent change to only the day of ACCT-OPEN-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-OPEN-DATE": "2015-01-16"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "OPNYEAR": "2015",
            "OPNMON": "01",
            "OPNDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4129-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-expiry-year",
      "purpose": "Reject a concurrent change to only the year of ACCT-EXPIRAION-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-EXPIRAION-DATE": "2026-12-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "EXPYEAR": "2025",
            "EXPMON": "12",
            "EXPDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4131-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-expiry-month",
      "purpose": "Reject a concurrent change to only the month of ACCT-EXPIRAION-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-EXPIRAION-DATE": "2025-11-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "EXPYEAR": "2025",
            "EXPMON": "12",
            "EXPDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4132-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-expiry-day",
      "purpose": "Reject a concurrent change to only the day of ACCT-EXPIRAION-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-EXPIRAION-DATE": "2025-12-16"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "EXPYEAR": "2025",
            "EXPMON": "12",
            "EXPDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4133-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-reissue-year",
      "purpose": "Reject a concurrent change to only the year of ACCT-REISSUE-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-REISSUE-DATE": "2021-01-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "RISYEAR": "2020",
            "RISMON": "01",
            "RISDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4135-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-reissue-month",
      "purpose": "Reject a concurrent change to only the month of ACCT-REISSUE-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-REISSUE-DATE": "2020-02-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "RISYEAR": "2020",
            "RISMON": "01",
            "RISDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4136-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-reissue-day",
      "purpose": "Reject a concurrent change to only the day of ACCT-REISSUE-DATE and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-REISSUE-DATE": "2020-01-16"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "RISYEAR": "2020",
            "RISMON": "01",
            "RISDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4137-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-acct-group-id",
      "purpose": "Reject a concurrent ACCT-GROUP-ID change beyond case differences and show the fetched group, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "ACCTDAT", "key": "00000000001", "fields": {"ACCT-GROUP-ID": "WHOLESALE "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "AADDGRP": "RETAIL    ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4139-4145", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2787-2825", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-first-name",
      "purpose": "Reject a concurrent CUST-FIRST-NAME change and show the fetched name, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-FIRST-NAME": "ALICIA                   "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSFNAM": "ALICE                    ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4152-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-middle-name",
      "purpose": "Reject a concurrent CUST-MIDDLE-NAME change and show the fetched name, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-MIDDLE-NAME": "R                        "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSMNAM": "Q                        ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4154-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-last-name",
      "purpose": "Reject a concurrent CUST-LAST-NAME change and show the fetched name, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-LAST-NAME": "JONES                    "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSLNAM": "SMITH                    ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4156-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-address-line-1",
      "purpose": "Reject a concurrent CUST-ADDR-LINE-1 change and show the fetched address, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-LINE-1": "2 MAIN ST                                         "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSADL1": "1 MAIN ST                                         ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4158-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-address-line-2",
      "purpose": "Reject a concurrent CUST-ADDR-LINE-2 change and show the fetched address, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-LINE-2": "UNIT 2                                            "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSADL2": "UNIT 1                                            ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4160-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-address-line-3",
      "purpose": "Reject a concurrent CUST-ADDR-LINE-3 change and show the fetched city, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-LINE-3": "OAKLAND                                           "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSCITY": "SAN FRANCISCO                                     ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4162-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-state",
      "purpose": "Reject a concurrent CUST-ADDR-STATE-CD change and show the fetched state, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-STATE-CD": "NY"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSSTTE": "CA",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4164-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-country",
      "purpose": "Reject a concurrent CUST-ADDR-COUNTRY-CD change and show the fetched country, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-COUNTRY-CD": "CAN"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSCTRY": "USA",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4166-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-zip",
      "purpose": "Reject a concurrent CUST-ADDR-ZIP change and show the fetched ZIP, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-ADDR-ZIP": "94106     "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSZIPC": "94105",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4168-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-phone-1",
      "purpose": "Reject a concurrent CUST-PHONE-NUM-1 change and show the fetched phone components, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-PHONE-NUM-1": "(212)555-1235  "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSPH1A": "212",
            "ACSPH1B": "555",
            "ACSPH1C": "1234",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4169-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-phone-2",
      "purpose": "Reject a concurrent CUST-PHONE-NUM-2 change and show the fetched phone components, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-PHONE-NUM-2": "(415)555-2346  "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSPH2A": "415",
            "ACSPH2B": "555",
            "ACSPH2C": "2345",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4170-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-ssn",
      "purpose": "Reject a concurrent CUST-SSN change and show the fetched SSN, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-SSN": "123456788"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACTSSN1": "123",
            "ACTSSN2": "45",
            "ACTSSN3": "6789",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4171-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-government-id",
      "purpose": "Reject a concurrent CUST-GOVT-ISSUED-ID change and show the fetched identifier, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-GOVT-ISSUED-ID": "ID124               "}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSGOVT": "ID123               ",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4172-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-birth-year",
      "purpose": "Reject a concurrent change to only the year of CUST-DOB-YYYY-MM-DD and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-DOB-YYYY-MM-DD": "1981-01-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "DOBYEAR": "1980",
            "DOBMON": "01",
            "DOBDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4174-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-birth-month",
      "purpose": "Reject a concurrent change to only the month of CUST-DOB-YYYY-MM-DD and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-DOB-YYYY-MM-DD": "1980-02-15"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "DOBYEAR": "1980",
            "DOBMON": "01",
            "DOBDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4176-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-birth-day",
      "purpose": "Reject a concurrent change to only the day of CUST-DOB-YYYY-MM-DD and show the fetched date, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-DOB-YYYY-MM-DD": "1980-01-16"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "DOBYEAR": "1980",
            "DOBMON": "01",
            "DOBDAY": "15",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4178-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-eft-account",
      "purpose": "Reject a concurrent CUST-EFT-ACCOUNT-ID change and show the fetched identifier, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-EFT-ACCOUNT-ID": "1234567891"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSEFTC": "1234567890",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4181-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "conflict-cust-primary-holder",
      "purpose": "Reject a concurrent CUST-PRI-CARD-HOLDER-IND change and show the fetched indicator, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "data": [{"store": "CUSTDAT", "key": "000000001", "fields": {"CUST-PRI-CARD-HOLDER-IND": "N"}, "absent": false}]
      },
      "when": {"aid": "PF5", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSPFLG": "Y",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "Record changed by some one else. Please review                                "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {"ACUP-CHANGE-ACTION": "S"},
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:4183-4190", "app/cbl/COACTUPC.cbl:3947-3952", "app/cbl/COACTUPC.cbl:521-522", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2827-2864", "app/cbl/COACTUPC.cbl:2955-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "refresh-million-scale-amounts",
      "purpose": "Fetch all five amounts at million scale and show their exact signs, separators, and padding.",
      "label": "not verified by execution",
      "given": {
        "after": "fetch-account",
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "fields": {
              "ACCT-CURR-BAL": "+0001000000.00",
              "ACCT-CREDIT-LIMIT": "+0002345678.90",
              "ACCT-CASH-CREDIT-LIMIT": "+0003456789.01",
              "ACCT-CURR-CYC-CREDIT": "+0004567890.12",
              "ACCT-CURR-CYC-DEBIT": "+0005678901.23"
            },
            "absent": false
          }
        ]
      },
      "when": {"aid": "PF12", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACCTSID": "00000000001",
            "ACURBAL": "+  1,000,000.00",
            "ACRDLIM": "+  2,345,678.90",
            "ACSHLIM": "+  3,456,789.01",
            "ACRCYCR": "+  4,567,890.12",
            "ACRCYDB": "+  5,678,901.23",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {
          "ACUP-CHANGE-ACTION": "S",
          "ACUP-OLD-CURR-BAL-N": "+0001000000.00",
          "ACUP-OLD-CREDIT-LIMIT-N": "+0002345678.90",
          "ACUP-OLD-CASH-CREDIT-LIMIT-N": "+0003456789.01",
          "ACUP-OLD-CURR-CYC-CREDIT-N": "+0004567890.12",
          "ACUP-OLD-CURR-CYC-DEBIT-N": "+0005678901.23"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:371", "app/cbl/COACTUPC.cbl:2572-2579", "app/cbl/COACTUPC.cbl:3608-3643", "app/cbl/COACTUPC.cbl:3801-3829", "app/cbl/COACTUPC.cbl:2787-2811", "app/cbl/COACTUPC.cbl:2955-2981", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy/CVACT01Y.cpy:7-14", "app/cpy-bms/COACTUP.CPY:85-156"]
    },
    {
      "id": "refresh-billion-scale-amounts-truncate",
      "purpose": "Fetch ten-digit integer amounts but display only the low nine integer digits, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "fetch-account",
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "fields": {
              "ACCT-CURR-BAL": "+1234567890.12",
              "ACCT-CREDIT-LIMIT": "+2345678901.23",
              "ACCT-CASH-CREDIT-LIMIT": "+3456789012.34",
              "ACCT-CURR-CYC-CREDIT": "+4567890123.45",
              "ACCT-CURR-CYC-DEBIT": "+9999999999.99"
            },
            "absent": false
          }
        ]
      },
      "when": {"aid": "PF12", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACCTSID": "00000000001",
            "ACURBAL": "+234,567,890.12",
            "ACRDLIM": "+345,678,901.23",
            "ACSHLIM": "+456,789,012.34",
            "ACRCYCR": "+567,890,123.45",
            "ACRCYDB": "+999,999,999.99",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {
          "ACUP-CHANGE-ACTION": "S",
          "ACUP-OLD-CURR-BAL-N": "+1234567890.12",
          "ACUP-OLD-CREDIT-LIMIT-N": "+2345678901.23",
          "ACUP-OLD-CASH-CREDIT-LIMIT-N": "+3456789012.34",
          "ACUP-OLD-CURR-CYC-CREDIT-N": "+4567890123.45",
          "ACUP-OLD-CURR-CYC-DEBIT-N": "+9999999999.99"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:371", "app/cbl/COACTUPC.cbl:2572-2579", "app/cbl/COACTUPC.cbl:3608-3643", "app/cbl/COACTUPC.cbl:3801-3829", "app/cbl/COACTUPC.cbl:2787-2811", "app/cbl/COACTUPC.cbl:2955-2981", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy/CVACT01Y.cpy:7-14", "app/cpy-bms/COACTUP.CPY:85-156"]
    },
    {
      "id": "refresh-exact-billion-displays-suppressed-zero",
      "purpose": "Display an exact billion as a suppressed zero integer after truncation, while retaining the full fetched amounts, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "fetch-account",
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "fields": {
              "ACCT-CURR-BAL": "+1000000000.00",
              "ACCT-CREDIT-LIMIT": "+1000000000.00",
              "ACCT-CASH-CREDIT-LIMIT": "+1000000000.00",
              "ACCT-CURR-CYC-CREDIT": "+1000000000.00",
              "ACCT-CURR-CYC-DEBIT": "+1000000000.00"
            },
            "absent": false
          }
        ]
      },
      "when": {"aid": "PF12", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACCTSID": "00000000001",
            "ACURBAL": "+           .00",
            "ACRDLIM": "+           .00",
            "ACSHLIM": "+           .00",
            "ACRCYCR": "+           .00",
            "ACRCYDB": "+           .00",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {
          "ACUP-CHANGE-ACTION": "S",
          "ACUP-OLD-CURR-BAL-N": "+1000000000.00",
          "ACUP-OLD-CREDIT-LIMIT-N": "+1000000000.00",
          "ACUP-OLD-CASH-CREDIT-LIMIT-N": "+1000000000.00",
          "ACUP-OLD-CURR-CYC-CREDIT-N": "+1000000000.00",
          "ACUP-OLD-CURR-CYC-DEBIT-N": "+1000000000.00"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:371", "app/cbl/COACTUPC.cbl:2572-2579", "app/cbl/COACTUPC.cbl:3608-3643", "app/cbl/COACTUPC.cbl:3801-3829", "app/cbl/COACTUPC.cbl:2787-2811", "app/cbl/COACTUPC.cbl:2955-2981", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy/CVACT01Y.cpy:7-14", "app/cpy-bms/COACTUP.CPY:85-156"]
    },
    {
      "id": "refresh-negative-amounts",
      "purpose": "Fetch negative amounts and show the fixed minus sign with exact grouping and zero suppression.",
      "label": "not verified by execution",
      "given": {
        "after": "fetch-account",
        "clock": "2022-06-10 10:00:00",
        "data": [
          {
            "store": "ACCTDAT",
            "dataset": "AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS",
            "key": "00000000001",
            "fields": {
              "ACCT-CURR-BAL": "-0001234567.89",
              "ACCT-CREDIT-LIMIT": "-0002345678.90",
              "ACCT-CASH-CREDIT-LIMIT": "-0000000200.00",
              "ACCT-CURR-CYC-CREDIT": "-0000000030.50",
              "ACCT-CURR-CYC-DEBIT": "-0000000040.75"
            },
            "absent": false
          }
        ]
      },
      "when": {"aid": "PF12", "map": "CACTUPA", "fields": {}},
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACCTSID": "00000000001",
            "ACURBAL": "-  1,234,567.89",
            "ACRDLIM": "-  2,345,678.90",
            "ACSHLIM": "-        200.00",
            "ACRCYCR": "-         30.50",
            "ACRCYDB": "-         40.75",
            "INFOMSG": "Update account details presented above.      ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "ACCTSID"
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {
          "ACUP-CHANGE-ACTION": "S",
          "ACUP-OLD-CURR-BAL-N": "-0001234567.89",
          "ACUP-OLD-CREDIT-LIMIT-N": "-0002345678.90",
          "ACUP-OLD-CASH-CREDIT-LIMIT-N": "-0000000200.00",
          "ACUP-OLD-CURR-CYC-CREDIT-N": "-0000000030.50",
          "ACUP-OLD-CURR-CYC-DEBIT-N": "-0000000040.75"
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:371", "app/cbl/COACTUPC.cbl:2572-2579", "app/cbl/COACTUPC.cbl:3608-3643", "app/cbl/COACTUPC.cbl:3801-3829", "app/cbl/COACTUPC.cbl:2787-2811", "app/cbl/COACTUPC.cbl:2955-2981", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy/CVACT01Y.cpy:7-14", "app/cpy-bms/COACTUP.CPY:85-156"]
    },
    {
      "id": "account-rewrite-error-preserves-both-records",
      "purpose": "Leave both stored records unchanged when account REWRITE fails; skip customer REWRITE without explicit rollback, as the source does.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "responses": [
          {
            "command": "REWRITE",
            "resource": "ACCTDAT",
            "occurrence": 1,
            "response": 19,
            "detail": {"RESP": 19, "RESP2": 1}
          }
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "CACTUPA",
        "fields": {"ACRDLIM": "7654.32", "ACSFNAM": "EVE", "ACSGOVT": "UNSAVED"}
      },
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSTTUS": "N",
            "ACRDLIM": "+      7,654.32",
            "ACSHLIM": "+           .00",
            "ACURBAL": "-         25.50",
            "ACRCYCR": "+         10.01",
            "ACRCYDB": "+         40.75",
            "ACSFNAM": "EVE                      ",
            "ACSGOVT": "UNSAVED             ",
            "INFOMSG": "Changes unsuccessful. Please try again       ",
            "ERRMSG": "Update of record failed                                                       "
          },
          "cursor": "ACCTSID",
          "editable": ["ACCTSID"],
          "visible": ["FKEY12"],
          "hidden": ["FKEY05"]
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000},
        "commarea": {
          "ACUP-CHANGE-ACTION": "F",
          "ACUP-NEW-CREDIT-LIMIT-N": "+0000007654.32",
          "ACUP-NEW-CUST-FIRST-NAME": "EVE                      ",
          "ACUP-NEW-CUST-GOVT-ISSUED-ID": "UNSAVED             "
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:1072-1084", "app/cbl/COACTUPC.cbl:1288-1293", "app/cbl/COACTUPC.cbl:1401-1406", "app/cbl/COACTUPC.cbl:1463-1467", "app/cbl/COACTUPC.cbl:3960-4059", "app/cbl/COACTUPC.cbl:4065-4086", "app/cbl/COACTUPC.cbl:523-524", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2870-2947", "app/cbl/COACTUPC.cbl:2955-3006", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:3573-3581", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    },
    {
      "id": "customer-rewrite-error-restores-account",
      "purpose": "Roll back the successful account REWRITE after customer REWRITE fails, leaving both stored records unchanged.",
      "label": "not verified by execution",
      "given": {
        "after": "validate-edit",
        "responses": [
          {
            "command": "REWRITE",
            "resource": "ACCTDAT",
            "occurrence": 1,
            "response": "NORMAL",
            "detail": {"RESP": 0, "RESP2": 0}
          },
          {
            "command": "REWRITE",
            "resource": "CUSTDAT",
            "occurrence": 1,
            "response": 19,
            "detail": {"RESP": 19, "RESP2": 1}
          }
        ]
      },
      "when": {
        "aid": "PF5",
        "map": "CACTUPA",
        "fields": {"ACRDLIM": "7654.32", "ACSFNAM": "EVE", "ACSGOVT": "UNSAVED"}
      },
      "then": {
        "screen": {
          "map": "CACTUPA",
          "fields": {
            "ACSTTUS": "N",
            "ACRDLIM": "+      7,654.32",
            "ACSHLIM": "+           .00",
            "ACURBAL": "-         25.50",
            "ACRCYCR": "+         10.01",
            "ACRCYDB": "+         40.75",
            "ACSFNAM": "EVE                      ",
            "ACSGOVT": "UNSAVED             ",
            "INFOMSG": "Changes unsuccessful. Please try again       ",
            "ERRMSG": "Update of record failed                                                       "
          },
          "cursor": "ACCTSID",
          "editable": ["ACCTSID"],
          "visible": ["FKEY12"],
          "hidden": ["FKEY05"]
        },
        "transfer": {"kind": "RETURN", "transid": "CAUP", "length": 2000, "syncpoint_rollback": true},
        "commarea": {
          "ACUP-CHANGE-ACTION": "F",
          "ACUP-NEW-CREDIT-LIMIT-N": "+0000007654.32",
          "ACUP-NEW-CUST-FIRST-NAME": "EVE                      ",
          "ACUP-NEW-CUST-GOVT-ISSUED-ID": "UNSAVED             "
        },
        "data_changes": []
      },
      "evidence": ["app/cbl/COACTUPC.cbl:1072-1084", "app/cbl/COACTUPC.cbl:1288-1293", "app/cbl/COACTUPC.cbl:1401-1406", "app/cbl/COACTUPC.cbl:1463-1467", "app/cbl/COACTUPC.cbl:3960-4059", "app/cbl/COACTUPC.cbl:4065-4103", "app/cbl/COACTUPC.cbl:523-524", "app/cbl/COACTUPC.cbl:2602-2615", "app/cbl/COACTUPC.cbl:2870-2947", "app/cbl/COACTUPC.cbl:2955-3006", "app/cbl/COACTUPC.cbl:3165-3167", "app/cbl/COACTUPC.cbl:3573-3581", "app/cbl/COACTUPC.cbl:1007-1019", "app/cpy-bms/COACTUP.CPY:313-324"]
    }
  ]
}
```

1230-EDIT-ALPHANUM-REQD and 1230-EDIT-ALPHANUM-REQD-EXIT (app/cbl/COACTUPC.cbl:1955-2011): no reachable caller.
1240-EDIT-ALPHANUM-OPT and 1240-EDIT-ALPHANUM-OPT-EXIT (app/cbl/COACTUPC.cbl:2061-2107): no reachable caller.