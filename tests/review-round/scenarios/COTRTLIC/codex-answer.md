Unspecified commarea fields use COBOL `INITIALIZE` values; unspecified inputs are blank. Data lists are exhaustive; commands succeed unless a response is specified. `given.responses` fixes command results, including DSNTIAC output.

`ERRMSG` values below contain 78 characters. Successful description writes contain exactly 50 characters; comparisons must preserve trailing spaces. The formatter appends DSNTIAC text, not the commented-out `SQLERRM`.

The two existing priming-failure cases send plain text without a map; their messages cannot truthfully be asserted as screen fields.

```json
{
  "program": "COTRTLIC",
  "scenarios": [
    {
      "id": "two-valid-actions-delete-before-update",
      "purpose": "D on row 2 and U on row 4 leave row 2 selected while rejecting both actions, as the source does; cursor omitted because multiple fields are marked.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 4,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "\u0000",
          "WS-CA-ROW-TR-CODE-OUT(4)": "04",
          "WS-CA-ROW-TR-DESC-OUT(4)": "Sale                                              "
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL2": "D", "TRTTYP2": "02", "TRTYPD2": "Sale", "TRTSEL4": "U", "TRTTYP4": "04", "TRTYPD4": "Edited Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": " ",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTSEL2": "D",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTSEL3": " ",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "TRTSEL4": "U",
            "TRTTYP4": "04",
            "TRTYPD4": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Please select only 1 action                                                   "
          },
          "attributes": {
            "TRTSEL2": {"color": "RED", "protected": false},
            "TRTSEL4": {"color": "RED", "protected": false},
            "TRTYPD2": {"protected": true},
            "TRTYPD4": {"protected": true},
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 2, "WS-CA-DELETE-FLAG": "\u0000", "WS-CA-UPDATE-FLAG": "\u0000"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1052",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1504-1579"
      ]
    },
    {
      "id": "two-valid-actions-update-before-delete",
      "purpose": "U on row 1 and D on row 3 leave row 1 selected while rejecting both actions, as the source does; cursor omitted because multiple fields are marked.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 3,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "\u0000",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Edited Sale", "TRTSEL3": "D", "TRTTYP3": "03", "TRTYPD3": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTSEL2": " ",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTSEL3": "D",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Please select only 1 action                                                   "
          },
          "attributes": {
            "TRTSEL1": {"color": "RED", "protected": false},
            "TRTSEL3": {"color": "RED", "protected": false},
            "TRTYPD1": {"protected": true},
            "TRTYPD3": {"protected": true},
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 1, "WS-CA-DELETE-FLAG": "\u0000", "WS-CA-UPDATE-FLAG": "\u0000"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1052",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1504-1579"
      ]
    },
    {
      "id": "two-valid-actions-two-updates",
      "purpose": "U on rows 2 and 3 leaves row 2 selected and displays both database descriptions rather than either edit, as the source does; cursor omitted because multiple fields are marked.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 3,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "\u0000",
          "WS-CA-ROW-TR-CODE-OUT(2)": "02",
          "WS-CA-ROW-TR-DESC-OUT(2)": "Sale                                              ",
          "WS-CA-ROW-TR-CODE-OUT(3)": "03",
          "WS-CA-ROW-TR-DESC-OUT(3)": "Sale                                              "
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL2": "U", "TRTTYP2": "02", "TRTYPD2": "Edited Sale", "TRTSEL3": "U", "TRTTYP3": "03", "TRTYPD3": "Edited Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": " ",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTSEL2": "U",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTSEL3": "U",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Please select only 1 action                                                   "
          },
          "attributes": {
            "TRTSEL2": {"color": "RED", "protected": false},
            "TRTSEL3": {"color": "RED", "protected": false},
            "TRTYPD2": {"protected": true},
            "TRTYPD3": {"protected": true},
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 2, "WS-CA-DELETE-FLAG": "\u0000", "WS-CA-UPDATE-FLAG": "\u0000"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1052",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1504-1579"
      ]
    },
    {
      "id": "two-valid-actions-two-deletes",
      "purpose": "D on rows 1 and 4 leaves row 1 selected without arming a delete or displaying confirmation, as the source does; cursor omitted because multiple fields are marked.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 4,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "\u0000"
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTSEL4": "D", "TRTTYP4": "04"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": "D",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTSEL2": " ",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTSEL3": " ",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "TRTSEL4": "D",
            "TRTTYP4": "04",
            "TRTYPD4": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Please select only 1 action                                                   "
          },
          "attributes": {
            "TRTSEL1": {"color": "RED", "protected": false},
            "TRTSEL4": {"color": "RED", "protected": false},
            "TRTYPD1": {"protected": true},
            "TRTYPD4": {"protected": true},
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"}
          }
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 1, "WS-CA-DELETE-FLAG": "\u0000", "WS-CA-UPDATE-FLAG": "\u0000"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1052",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1504-1579"
      ]
    },
    {
      "id": "update-deadlock-message",
      "purpose": "UPDATE -911 keeps U pending and displays the complete deadlock message with the DSNTIAC return-code-8 fallback.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "UPDATE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": -911},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Deadlock. Someone else updating ? SQLCODE: -911 DSNTIAC CD08                  "
          },
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1870-1879",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-893",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "update-other-negative-sqlcode-message",
      "purpose": "UPDATE -204 keeps the edit pending and displays the complete generic update-failure message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "UPDATE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": -204},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Update failed with SQLCODE: -204 DSNTIAC CD08                                 "
          },
          "cursor": "TRTYPD1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1880-1889",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:863-868",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "delete-has-dependent-children-message",
      "purpose": "DELETE -532 leaves the row and pending request intact and displays the complete child-record message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "DELETE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": -532},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "D",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Please delete associated child records first: SQLCODE: -532 DSNTIAC CD08      "
          },
          "cursor": "TRTSEL1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1914-1925",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:817-834",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "delete-record-already-absent-message",
      "purpose": "DELETE +100 displays the generic failure message and keeps the stale row without rereading, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [],
        "responses": [
          {"command": "DELETE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": 100},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "D",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Delete failed with message: SQLCODE:  100 DSNTIAC CD08                        "
          },
          "cursor": "TRTSEL1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1926-1934",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:810-834",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "forward-open-failure-message",
      "purpose": "A failed forward OPEN clears the cached rows and displays its complete diagnostic.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "OPEN", "resource": "C-TR-TYPE-FORWARD", "occurrence": 1, "response": -805},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTTYP1": "  ",
            "TRTYPD1": "                                                  ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-FORWARD Open SQLCODE: -805 DSNTIAC CD08                             "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1603-1614",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1942-1963",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "forward-main-fetch-failure-message",
      "purpose": "A failed main FETCH retains the earlier row and displays a diagnostic labelled close, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "FETCH", "resource": "C-TR-TYPE-FORWARD", "occurrence": 2, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-FORWARD close SQLCODE: -501 DSNTIAC CD08                            "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-FIRST-TR-CODE": "01", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1634-1650",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1706-1722",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "forward-lookahead-failure-message",
      "purpose": "The eighth FETCH failure displays fetch in the diagnostic and preserves the seventh key and next-page Y, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "05", "fields": {"TR_TYPE": "05", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "06", "fields": {"TR_TYPE": "06", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Sale"}}
        ],
        "responses": [
          {"command": "FETCH", "resource": "C-TR-TYPE-FORWARD", "occurrence": 8, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04",
            "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05",
            "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06",
            "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07",
            "TRTYPD7": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-FORWARD fetch SQLCODE: -501 DSNTIAC CD08                            "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-LAST-TR-CODE": "07", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1657-1692",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1721-1722",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "forward-close-failure-message",
      "purpose": "A forward CLOSE failure preserves the retrieved row and displays the complete close diagnostic.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "CLOSE", "resource": "C-TR-TYPE-FORWARD", "occurrence": 1, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-FORWARD close SQLCODE: -501 DSNTIAC CD08                            "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-TR-CODE": "  "},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1970-1991",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "backward-open-failure-still-fetches-message",
      "purpose": "The backward OPEN diagnostic survives subsequent FETCH and CLOSE failures, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "3",
          "WS-CA-FIRST-TR-CODE": "08"
        },
        "data": [],
        "responses": [
          {"command": "OPEN", "resource": "C-TR-TYPE-BACKWARD", "occurrence": 1, "response": -805},
          {"command": "FETCH", "resource": "C-TR-TYPE-BACKWARD", "occurrence": 1, "response": -501},
          {"command": "CLOSE", "resource": "C-TR-TYPE-BACKWARD", "occurrence": 1, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-BACKWARD Open SQLCODE: -805 DSNTIAC CD08                            "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:780-790",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1729-1757",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1997-2019",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1783-1789",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2039-2047",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46"
      ]
    },
    {
      "id": "backward-end-before-seven-rows-message",
      "purpose": "Backward end-of-data is displayed as an error while fetched rows remain at the bottom, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "3",
          "WS-CA-FIRST-TR-CODE": "08"
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "responses": [{"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ",
            "TRTTYP6": "01",
            "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "02",
            "TRTYPD7": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Error on fetch Cursor C-TR-TYPE-BACKWARD SQLCODE:  100 DSNTIAC CD08           "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1731-1739",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1761-1796",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "backward-fetch-negative-error-message",
      "purpose": "A negative backward FETCH result displays the complete fetch diagnostic on the decremented page.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "3",
          "WS-CA-FIRST-TR-CODE": "08"
        },
        "data": [],
        "responses": [
          {"command": "FETCH", "resource": "C-TR-TYPE-BACKWARD", "occurrence": 1, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Error on fetch Cursor C-TR-TYPE-BACKWARD SQLCODE: -501 DSNTIAC CD08           "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:780-790",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1777-1796",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "backward-close-failure-after-full-page-message",
      "purpose": "A backward CLOSE failure preserves the full middle page and displays its complete diagnostic.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "3",
          "WS-CA-FIRST-TR-CODE": "08"
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "05", "fields": {"TR_TYPE": "05", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "06", "fields": {"TR_TYPE": "06", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Sale"}}
        ],
        "responses": [
          {"command": "CLOSE", "resource": "C-TR-TYPE-BACKWARD", "occurrence": 1, "response": -501},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ",
            "TRTTYP1": "01",
            "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02",
            "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03",
            "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04",
            "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05",
            "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06",
            "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07",
            "TRTYPD7": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "C-TR-TYPE-BACKWARD close SQLCODE: -501 DSNTIAC CD08                           "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "01", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1761-1776",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1794-1796",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2026-2047",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "update-record-deleted-by-another-user-message",
      "purpose": "UPDATE +100 keeps its diagnostic when another row survives the reread; that row displays the attempted edit, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "absent": true},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}}
        ],
        "responses": [
          {"command": "UPDATE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": 100},
          {"command": "CALL", "resource": "DSNTIAC", "occurrence": 1, "response": 8}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "U",
            "TRTTYP1": "02",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Record not found. Deleted by others ? SQLCODE:  100 DSNTIAC CD08              "
          },
          "cursor": "TRTYPD1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-FIRST-TR-CODE": "02",
          "WS-CA-ROW-TR-CODE-OUT(1)": "02",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1861-1869",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46"
      ]
    },
    {
      "id": "update-deadlock-formatted-diagnostic-is-truncated",
      "purpose": "With DSNTIAC output fixed by the CALL response, ERRMSG receives the first 75 constructed characters followed by three spaces, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "responses": [
          {"command": "UPDATE", "resource": "CARDDEMO.TRANSACTION_TYPE", "occurrence": 1, "response": -911},
          {
            "command": "CALL",
            "resource": "DSNTIAC",
            "occurrence": 1,
            "response": 0,
            "detail": {"WS-DSNTIAC-FMTD-TEXT-LINE(1)": "012345678901234567890123456789012345678901234567890123456789012345678901"}
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Deadlock. Someone else updating ? SQLCODE: -911 012345678901234567890123456   "
          },
          "cursor": "TRTYPD1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1870-1879",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:249",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557",
        "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:57-84",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22",
        "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:33-39",
        "app/app-transaction-type-db2/cpy-bms/COTRTLI.cpy:470"
      ]
    },
    {
      "id": "varchar-short-description-keeps-fifty-characters",
      "purpose": "A short description stores exactly 50 VARCHAR characters: Refund followed by 44 spaces, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": " ",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "         HIGHLIGHTED row was updated         ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPD1": {"protected": true, "color": "NEUTRAL"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "Refund                                            "},
        "data_changes": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "Refund                                            "}, "committed": true}
        ]
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:171-172",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1507-1510",
        "app/app-transaction-type-db2/dcl/DCLTRTYP.dcl:28-46"
      ]
    },
    {
      "id": "varchar-leading-blanks-trimmed-and-padded",
      "purpose": "Leading blanks are removed and the stored VARCHAR is exactly Refund followed by 44 spaces, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "   Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": " ",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "         HIGHLIGHTED row was updated         ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPD1": {"protected": true, "color": "NEUTRAL"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "Refund                                            "},
        "data_changes": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "Refund                                            "}, "committed": true}
        ]
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:171-172",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1507-1510",
        "app/app-transaction-type-db2/dcl/DCLTRTYP.dcl:28-46"
      ]
    },
    {
      "id": "varchar-trailing-blanks-replaced-by-padding",
      "purpose": "Trailing input blanks do not shorten the stored VARCHAR: Refund is followed by 44 spaces, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund   "}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": " ",
            "TRTTYP1": "01",
            "TRTYPD1": "Refund                                            ",
            "INFOMSG": "         HIGHLIGHTED row was updated         ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPD1": {"protected": true, "color": "NEUTRAL"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "Refund                                            "},
        "data_changes": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "Refund                                            "}, "committed": true}
        ]
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:171-172",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1507-1510",
        "app/app-transaction-type-db2/dcl/DCLTRTYP.dcl:28-46"
      ]
    },
    {
      "id": "varchar-blank-description-is-not-written",
      "purpose": "A blank PF10 description is rejected before 9200-UPDATE-RECORD; the existing four-character VARCHAR Sale remains unchanged, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "                                                  "}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "*                                                 ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Transaction Desc must be supplied.                                            "
          },
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false, "color": "RED"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1062-1089",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1186-1204",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1412-1418",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557"
      ]
    }
  ]
}
```

SEND-LONG-TEXT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2085-2094`: the existing `db2-connectivity-failure` and `diagnostic-formatter-fails` cases send text and return without sending CTRTLIA; the stated screen-field comparison cannot judge their text.

SEND-PLAIN-TEXT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2066-2079`: no reachable caller.

9200-UPDATE-RECORD, blank-description write — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1849`: unreachable through blank terminal input because validation rejects it before UPDATE; the new blank scenario asserts no changes.