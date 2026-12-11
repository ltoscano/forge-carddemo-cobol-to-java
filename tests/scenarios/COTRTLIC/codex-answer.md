All scenarios are derived from source and were not executed. `SQLCA`, `DFHAID`, and `DFHBMSCA` are absent; the additional `DCLTRTYP.dcl` was found and read. Platform-generated DB2 diagnostic text and platform-selected cursor positions are omitted where indicated.

Conventions: omitted commarea fields have COBOL `INITIALIZE` values; omitted saved row slots contain LOW-VALUES. Omitted received filters/selectors are spaces; row inputs echo explicitly supplied saved rows. Data lists describe complete table contents. Commands succeed unless a response is specified. `\u0000` means LOW-VALUES.

Every map scenario uses clock `2022-06-10 10:00:00`, mapset `COTRTLI`, ERASE/FREEKB, and these common displayed fields: `TRNNAME="CTLI"`, `PGMNAME="COTRTLIC"`, `TITLE01="      AWS Mainframe Modernization       "`, `TITLE02="              CardDemo                  "`, `CURDATE="06/10/22"`, `CURTIME="10:00:00"`. ERRMSG is 78 characters; INFOMSG is 45. Unlisted screen rows are blank. Populated selectors are editable and descriptions protected unless overridden. Normal RETURN passes 2000 bytes: the 160-byte `CARDDEMO-COMMAREA`, the 427-byte `WS-THIS-PROGCOMMAREA`, then spaces. It sets the from transaction/program and last map/mapset to `CTLI`, `COTRTLIC`, `CTRTLIA`, `COTRTLI`.

PF13–PF24 alias PF1–PF12 respectively. Unsupported keys, including CLEAR, PA1, PA2 and PF1, are processed as ENTER without an invalid-key message. Only `CTRTLIA` is sent by this program; assigning `CTRTUPA` to `CCARD-NEXT-MAP` does not send it.

```json
{
  "program": "COTRTLIC",
  "scenarios": [
    {
      "id": "first-entry-empty-table",
      "purpose": "Initialize a direct CTLI invocation and report an empty first page.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "INFOMSG": "                                             ",
            "ERRMSG": "No records found for this search condition.                                   "
          },
          "cursor": "TRTYPE",
          "attributes": {"TRTSEL1": {"protected": true}, "TRTSEL7": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-USER-TYPE": "A",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAP": "CTRTLIA",
          "CDEMO-LAST-MAPSET": "COTRTLI",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-FIRST-TR-CODE": "  ",
          "WS-CA-LAST-TR-CODE": "  ",
          "WS-CA-NEXT-PAGE-IND": "\u0000",
          "WS-CA-DELETE-FLAG": " ",
          "WS-CA-UPDATE-FLAG": " "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:515-525",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:899-914",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1557-1579",
        "app/cpy/COCOM01Y.cpy:19-44"
      ]
    },
    {
      "id": "first-entry-seven-rows-and-lookahead",
      "purpose": "Display seven rows and save the eighth row's key as the inclusive next-page start.",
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
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "08", "fields": {"TR_TYPE": "08", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTTYP1": "01", "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02", "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03", "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04", "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05", "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06", "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07", "TRTYPD7": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "CDEMO-USER-TYPE": "A",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-LAST-TR-CODE": "08",
          "WS-CA-NEXT-PAGE-IND": "Y"
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:338-352",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1603-1673",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1293-1322",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41"
      ]
    },
    {
      "id": "menu-entry-discards-old-list-context",
      "purpose": "A fresh entry from COADM01C clears filters, paging and pending operations, even when PF2 arrived.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CA00",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-USER-ID": "ADMIN001",
          "CDEMO-USER-TYPE": "A",
          "WS-CA-TYPE-CD": "99",
          "WS-CA-TYPE-DESC": "Old                                               ",
          "WS-CA-SCREEN-NUM": "8",
          "WS-CA-DELETE-FLAG": "Y",
          "WS-CA-UPDATE-FLAG": "Y"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF2", "map": "CTRTLIA", "fields": {"TRTYPE": "99"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ", "TRTYPE": "  ", "TRDESC": "                                                  ",
            "TRTTYP1": "01", "TRTYPD1": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "                                                                              "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "A",
          "WS-CA-TYPE-CD": "  ", "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1", "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-DELETE-FLAG": " ", "WS-CA-UPDATE-FLAG": " "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:544-566",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:630-652",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1438-1444"
      ]
    },
    {
      "id": "foreign-reentry-resets-general-context",
      "purpose": "Reentry from another program clears even user information, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COADM01C", "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "U",
          "WS-CA-TYPE-CD": "99", "WS-CA-SCREEN-NUM": "8"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"CDEMO-USER-ID": "        ", "CDEMO-USER-TYPE": "A", "CDEMO-PGM-CONTEXT": "0", "WS-CA-TYPE-CD": "  ", "WS-CA-SCREEN-NUM": "1"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:738-762"]
    },
    {
      "id": "pf3-returning-from-update-starts-list",
      "purpose": "PF3 with from-transaction CTTU becomes ENTER and restarts the list instead of exiting.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTUPC", "CDEMO-FROM-TRANID": "CTTU",
          "CDEMO-PGM-CONTEXT": "0", "CDEMO-USER-ID": "ADMIN001",
          "WS-CA-TYPE-CD": "99", "WS-CA-SCREEN-NUM": "5"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF3", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"CDEMO-USER-ID": "ADMIN001", "CDEMO-PGM-CONTEXT": "0", "WS-CA-TYPE-CD": "  ", "WS-CA-SCREEN-NUM": "1"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:544-554", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:591-625", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:870-878"]
    },
    {
      "id": "pf3-exits-to-administration",
      "purpose": "PF3 from this program commits the unit of work and transfers only the common commarea to COADM01C.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-DELETE-FLAG": "Y"
        }
      },
      "when": {"aid": "PF3", "map": "CTRTLIA", "fields": {"TRTYPE": "Q"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COADM01C", "commarea_length": 160, "syncpoint_before": true},
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI", "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-TO-TRANID": "CA00", "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "A", "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAP": "CTRTLIA", "CDEMO-LAST-MAPSET": "COTRTLI"
        },
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:561-566", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:591-625", "app/cpy/COCOM01Y.cpy:19-44"]
    },
    {
      "id": "pf3-returns-to-explicit-caller",
      "purpose": "PF3 retains a nonblank external caller as its destination.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COADM01C", "CDEMO-FROM-TRANID": "ABCD",
          "CDEMO-PGM-CONTEXT": "1", "CDEMO-USER-ID": "ADMIN001"
        }
      },
      "when": {"aid": "PF3", "map": "CTRTLIA", "fields": {}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COADM01C", "commarea_length": 160, "syncpoint_before": true},
        "commarea": {
          "CDEMO-TO-TRANID": "ABCD", "CDEMO-TO-PROGRAM": "COADM01C",
          "CDEMO-FROM-TRANID": "CTLI", "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "A", "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAP": "CTRTLIA", "CDEMO-LAST-MAPSET": "COTRTLI"
        },
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:591-623"]
    },
    {
      "id": "pf2-transfers-to-add-program",
      "purpose": "PF2 transfers despite input validation errors; CTRTUPA is assigned locally but is not sent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-TO-TRANID": "ZZZZ", "CDEMO-USER-ID": "ADMIN001"
        }
      },
      "when": {"aid": "PF2", "map": "CTRTLIA", "fields": {"TRTYPE": "Q"}},
      "then": {
        "transfer": {"kind": "XCTL", "program": "COTRTUPC", "commarea_length": 160},
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI", "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-TO-PROGRAM": "COTRTUPC", "CDEMO-TO-TRANID": "ZZZZ",
          "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "U", "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAP": "CTRTLIA", "CDEMO-LAST-MAPSET": "COTRTLI"
        },
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:50-53", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:630-652"]
    },
    {
      "id": "unsupported-pf1-is-enter",
      "purpose": "An unsupported PF1 processes a D selection as ENTER without reporting an invalid key.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF1", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "Delete HIGHLIGHTED row ? Press F10 to confirm", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTTYP1": {"color": "NEUTRAL"}, "TRTYPD1": {"color": "NEUTRAL"}, "TRTYPE": {"protected": true, "color": "BLUE"}, "TRDESC": {"protected": true, "color": "BLUE"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 1, "WS-CA-DELETE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:574-587", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:794-806", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1514-1522", "app/cpy/CSSTRPFY.cpy:30-31"]
    },
    {
      "id": "pf10-without-pending-request-does-not-delete",
      "purpose": "PF10 without a pending request becomes ENTER and asks for confirmation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "Delete HIGHLIGHTED row ? Press F10 to confirm", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:574-587", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:794-806", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1391-1398"]
    },
    {
      "id": "pf7-already-on-first-page",
      "purpose": "PF7 rereads the first page and reports that there are no previous pages.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "                                             ", "ERRMSG": "No previous pages to display                                                  "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "1", "WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-PAGE-DISPLAYED": "9"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:721-734", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1532-1535"]
    },
    {
      "id": "pf8-loads-partial-next-page",
      "purpose": "PF8 starts inclusively at the saved lookahead key and marks the partial last page as shown.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01", "WS-CA-LAST-TR-CODE": "08",
          "WS-CA-NEXT-PAGE-IND": "Y", "WS-CA-LAST-PAGE-DISPLAYED": "9"
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Earlier"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "08", "fields": {"TR_TYPE": "08", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "09", "fields": {"TR_TYPE": "09", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ", "TRTSEL1": " ", "TRTTYP1": "08", "TRTYPD1": "Sale                                              ",
            "TRTSEL2": " ", "TRTTYP2": "09", "TRTYPD2": "Refund                                            ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "No more pages for these search conditions                                     "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "  ", "WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-PAGE-DISPLAYED": "0"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:766-776", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1541-1549"]
    },
    {
      "id": "pf8-without-next-page-first-time",
      "purpose": "The first PF8 with no next page rereads the current page and changes the last-page marker.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-PAGE-DISPLAYED": "9"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "No more pages for these search conditions                                     "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "1", "WS-CA-LAST-PAGE-DISPLAYED": "0", "WS-CA-NEXT-PAGE-IND": "\u0000"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:657-661", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:870-878", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1541-1549"]
    },
    {
      "id": "pf8-repeated-after-last-page-shown",
      "purpose": "A repeated PF8 replaces the search-condition message with the shorter last-page message.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-PAGE-DISPLAYED": "0"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "                                             ", "ERRMSG": "No more pages to display                                                      "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "1", "WS-CA-LAST-PAGE-DISPLAYED": "0"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:870-878", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1536-1540"]
    },
    {
      "id": "pf7-successfully-returns-to-first-page",
      "purpose": "Backward fetch reverses seven descending rows into ascending screen order, but reports no previous pages after reaching page 1, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "05", "fields": {"TR_TYPE": "05", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "06", "fields": {"TR_TYPE": "06", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Sale"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTTYP1": "01", "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02", "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03", "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04", "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05", "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06", "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07", "TRTYPD7": "Sale                                              ",
            "INFOMSG": "                                             ",
            "ERRMSG": "No previous pages to display                                                  "
          },
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y", "WS-CA-LAST-PAGE-DISPLAYED": "9"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:354-368", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:780-790", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1727-1776", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1532-1535"]
    },
    {
      "id": "pf8-page-number-wraps",
      "purpose": "The one-digit page number wraps from 9 to 0 and is then increased to 1 by the first successful fetch, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "9", "WS-CA-FIRST-TR-CODE": "07",
          "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y", "WS-CA-LAST-PAGE-DISPLAYED": "9"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "08", "fields": {"TR_TYPE": "08", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF8", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "08", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "No more pages for these search conditions                                     "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-PAGE-DISPLAYED": "0"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:403-410", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:766-772", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1644-1650"]
    },
    {
      "id": "valid-type-filter-restarts-pagination",
      "purpose": "A changed two-digit type filter selects only its exact key and restarts at page 1.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "4", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "02"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTYPE": "02", "TRTTYP1": "02", "TRTYPD1": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "02", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "02", "WS-CA-LAST-TR-CODE": "  ", "WS-CA-NEXT-PAGE-IND": "\u0000"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1096-1137", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1239-1267", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1803-1815"]
    },
    {
      "id": "zero-type-means-no-filter",
      "purpose": "00 is equivalent to a blank type filter and does not reset an otherwise unchanged page number.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "00"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "2  ", "TRTYPE": "  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "  ", "WS-CA-SCREEN-NUM": "2"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1100-1107", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1127-1137", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1454-1458"]
    },
    {
      "id": "description-filter-preserves-sql-wildcards",
      "purpose": "Description filters receive surrounding percent signs without escaping user wildcards or validating punctuation.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "3"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRDESC": "%"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRDESC": "%                                                 ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "TRTTYP2": "02", "TRTYPD2": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-DESC": "%                                                 ", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1142-1175", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:347-350", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1810-1814"]
    },
    {
      "id": "type-filter-must-have-two-digits",
      "purpose": "A one-digit type padded with a space is invalid; the old list is retained and protected.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "1"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "0  ", "TRTYPE": "1 ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "                                             ", "ERRMSG": "TYPE CODE FILTER,IF SUPPLIED MUST BE A 2 DIGIT NUMBER                         "},
          "cursor": "TRTYPE",
          "attributes": {"TRTYPE": {"color": "RED", "protected": false}, "TRTSEL1": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "1 ", "WS-CA-SCREEN-NUM": "0", "WS-CA-FIRST-TR-CODE": "  ", "WS-CA-LAST-TR-CODE": "  ", "WS-CA-NEXT-PAGE-IND": " "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1111-1137", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1337-1342", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1477-1480"]
    },
    {
      "id": "valid-filter-matches-no-records",
      "purpose": "A valid filter with COUNT zero retains the old rows and protects their selectors.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "99"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "0  ", "TRTYPE": "99", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "                                             ", "ERRMSG": "No Records found for these filter conditions                                  "},
          "cursor": "TRTYPE",
          "attributes": {"TRTYPE": {"color": "RED"}, "TRTSEL1": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "99", "WS-CA-SCREEN-NUM": "0", "WS-CA-NEXT-PAGE-IND": " "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1241-1267", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:713-717", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1511-1513"]
    },
    {
      "id": "later-filter-errors-overwrite-row-errors",
      "purpose": "Array edits precede filter edits; the no-records message overwrites missing-description and invalid-type messages, as the source does. Multiple cursor flags make the final cursor platform-dependent.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "X", "TRDESC": "Missing", "TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": ""}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "0  ", "TRTYPE": "X ", "TRDESC": "Missing                                           ", "TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "*                                                 ", "INFOMSG": "                                             ", "ERRMSG": "No Records found for these filter conditions                                  "},
          "attributes": {"TRTYPE": {"protected": true, "color": "RED"}, "TRDESC": {"protected": true, "color": "RED"}, "TRTSEL1": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "X ", "WS-CA-TYPE-DESC": "Missing                                           ", "WS-CA-SCREEN-NUM": "0", "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:965-975", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1111-1118", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1251-1266", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1418", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1445-1485"]
    },
    {
      "id": "count-error-is-overwritten",
      "purpose": "A failed COUNT leaves its initialized count zero and its DB2 message is overwritten by the no-records validation message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}],
        "db2_responses": [{"command": "SELECT COUNT(1)", "sqlcode": -204, "host_variables_unchanged": true}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "02"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "0  ", "TRTYPE": "02", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "                                             ", "ERRMSG": "No Records found for these filter conditions                                  "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "02", "WS-CA-SCREEN-NUM": "0"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:155-156", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1248-1266", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1819-1832"]
    },
    {
      "id": "row-disappears-after-filter-count",
      "purpose": "COUNT succeeds before the row disappears; the reset page remains 0 and no empty-search message is produced, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "2"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}],
        "db2_responses": [
          {"command": "SELECT COUNT(1)", "sqlcode": 0, "WS-RECORDS-COUNT": 1},
          {"command": "FETCH C-TR-TYPE-FORWARD", "sqlcode": 100, "cause": "row deleted concurrently after COUNT"}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPE": "02"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "0  ", "TRTYPE": "02", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "02", "WS-CA-SCREEN-NUM": "0", "WS-CA-NEXT-PAGE-IND": "\u0000"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1134-1136", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1644-1650", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705"]
    },
    {
      "id": "lowercase-action-is-invalid",
      "purpose": "Action codes are case-sensitive; lowercase d is invalid.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "d", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "d", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "Action code selected is invalid                                               "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTSEL1": {"color": "RED"}, "TRTYPE": {"protected": true, "color": "BLUE"}, "TRDESC": {"protected": true, "color": "BLUE"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 0},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:181-188", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1017-1047", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1343-1346"]
    },
    {
      "id": "multiple-actions-override-invalid-action-message",
      "purpose": "Multiple nonblank selections produce the one-action message even if one code is invalid, as the source does. Final cursor selection is platform-dependent because several fields are marked.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTSEL2": "X", "TRTTYP2": "02"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "TRTSEL2": "X", "TRTTYP2": "02", "TRTYPD2": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "Please select only 1 action                                                   "},
          "attributes": {"TRTSEL1": {"color": "RED"}, "TRTSEL2": {"color": "RED"}, "TRTYPE": {"protected": true}, "TRDESC": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1012", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1022-1052", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1343-1346"]
    },
    {
      "id": "description-edited-without-u-is-discarded",
      "purpose": "A changed description without U is not validated or saved and is replaced with the database value.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTYPD1": "Bad! value"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": " ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1022-1033", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1425"]
    },
    {
      "id": "enter-repeats-delete-confirmation",
      "purpose": "ENTER with an already pending D request asks again and never performs the delete.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-SELECTED": 1, "WS-CA-DELETE-FLAG": "Y"
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "Delete HIGHLIGHTED row ? Press F10 to confirm", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTTYP1": {"color": "NEUTRAL"}, "TRTYPD1": {"color": "NEUTRAL", "protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:794-806", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1348-1354", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1514-1522"]
    },
    {
      "id": "enter-u-displays-trimmed-edit",
      "purpose": "A valid changed U description is trimmed, displayed for editing, and held for PF10 without writing.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "  New Sale 123  "}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "New Sale 123                                      ", "INFOMSG": "  Update HIGHLIGHTED row. Press F10 to save  ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false}, "TRTTYP1": {"color": "NEUTRAL"}, "TRTYPE": {"protected": true, "color": "BLUE"}, "TRDESC": {"protected": true, "color": "BLUE"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1060-1089", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1356-1368", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1422", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1523-1531"]
    },
    {
      "id": "case-only-edit-reported-unchanged",
      "purpose": "Case-only and surrounding-space changes are reported unchanged and the original description is displayed, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": " sale "}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Update HIGHLIGHTED row. Press F10 to save  ", "ERRMSG": "No change detected with respect to database values.                           "},
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1062-1076", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1422", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1523-1531"]
    },
    {
      "id": "blank-update-description",
      "purpose": "Blank U descriptions are rejected and displayed as an asterisk; a lone asterisk follows the same path.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": ""}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "*                                                 ", "INFOMSG": "  Update HIGHLIGHTED row. Press F10 to save  ", "ERRMSG": "Transaction Desc must be supplied.                                            "},
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false, "color": "RED"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:944-951", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1186-1204", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1364-1368", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1412-1418"]
    },
    {
      "id": "punctuation-in-update-description",
      "purpose": "Only ASCII letters, digits and spaces are accepted in changed descriptions.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Sale!"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Sale!                                             ", "INFOMSG": "  Update HIGHLIGHTED row. Press F10 to save  ", "ERRMSG": "Transaction Desc can have numbers or alphabets only.                          "},
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false, "color": "RED"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:65-72", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1207-1233", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720"]
    },
    {
      "id": "pf10-with-changed-filter-retains-selection",
      "purpose": "Changing the filter downgrades PF10 to ENTER but retains the previously edited selection on the newly fetched row, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTYPE": "02", "TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTYPE": "02", "TRTSEL1": "D", "TRTTYP1": "02", "TRTYPD1": "Refund                                            ", "INFOMSG": "                                             ", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPE": {"protected": true, "color": "BLUE"}, "TRTTYP1": {"color": "NEUTRAL"}, "TRTYPD1": {"color": "NEUTRAL"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-TYPE-CD": "02", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "02", "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:965-975", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:991-995", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:666-675", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1514-1522"]
    },
    {
      "id": "pf10-with-different-selected-row",
      "purpose": "Changing the selected row downgrades PF10 and requests confirmation for that row.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1
        },
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL2": "D", "TRTTYP2": "02", "TRTYPD2": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL2": "D", "TRTTYP2": "02", "TRTYPD2": "Refund                                            ", "INFOMSG": "Delete HIGHLIGHTED row ? Press F10 to confirm", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL2"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 2, "WS-CA-DELETE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1042-1047", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:666-675", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:794-806"]
    },
    {
      "id": "pf10-action-change-on-same-row-is-not-detected",
      "purpose": "A pending delete permits an immediate update on the same row because only the row index is compared, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": " ", "TRTTYP1": "01", "TRTYPD1": "Refund                                            ", "INFOMSG": "         HIGHLIGHTED row was updated         ", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPD1": {"protected": true, "color": "NEUTRAL"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-SELECTED": 1},
        "data_changes": [{"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "Refund                                            "}, "committed": true}]
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:580-581", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1042-1047", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:666-675", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860"]
    },
    {
      "id": "update-trims-and-writes-fifty-characters",
      "purpose": "PF10 writes a 50-character VARCHAR and overwrites a concurrent database change without comparing the saved description.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Changed by another user"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "  New Sale 123  "}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": " ", "TRTTYP1": "01", "TRTYPD1": "New Sale 123                                      ", "INFOMSG": "         HIGHLIGHTED row was updated         ", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTYPD1": {"protected": true, "color": "NEUTRAL"}, "TRTYPE": {"protected": true, "color": "BLUE"}, "TRDESC": {"protected": true, "color": "BLUE"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-SELECTED": 1, "WS-CA-ROW-TR-DESC-OUT(1)": "New Sale 123                                      "},
        "data_changes": [{"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "New Sale 123                                      "}, "committed": true}]
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1356-1368", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1404-1422", "app/app-transaction-type-db2/dcl/DCLTRTYP.dcl:28-46"]
    },
    {
      "id": "update-despite-no-change-message",
      "purpose": "The no-change message does not prevent an UPDATE; a case-only PF10 edit is written, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": " ", "TRTTYP1": "01", "TRTYPD1": "sale                                              ", "INFOMSG": "         HIGHLIGHTED row was updated         ", "ERRMSG": "No change detected with respect to database values.                           "},
          "cursor": "TRTSEL1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "\u0000", "WS-CA-ROW-TR-DESC-OUT(1)": "sale                                              "},
        "data_changes": [{"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "UPDATE", "key": "01", "fields": {"TR_DESCRIPTION": "sale                                              "}, "committed": true}]
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1062-1076", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1839-1860"]
    },
    {
      "id": "update-record-deleted-by-another-user",
      "purpose": "UPDATE SQLCODE +100 leaves the request pending; the empty reread overwrites its diagnostic with the empty-search message, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [],
        "db2_responses": [{"command": "UPDATE CARDDEMO.TRANSACTION_TYPE", "sqlcode": 100}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "INFOMSG": "                                             ", "ERRMSG": "No records found for this search condition.                                   "},
          "attributes": {"TRTSEL1": {"protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1, "WS-CA-NEXT-PAGE-IND": "\u0000"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1861-1869", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:863-868", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705"]
    },
    {
      "id": "update-deadlock",
      "purpose": "SQLCODE -911 keeps U pending and redisplays the attempted edit; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "UPDATE CARDDEMO.TRANSACTION_TYPE", "sqlcode": -911}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   "},
          "cursor": "TRTYPD1",
          "attributes": {"TRTYPD1": {"protected": false}}
        },
        "output_contains": ["Deadlock. Someone else updating ? SQLCODE: -911 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1870-1879", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-893", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:74-84"]
    },
    {
      "id": "update-other-negative-sqlcode",
      "purpose": "Other negative UPDATE results keep the edit pending without committing; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "UPDATE CARDDEMO.TRANSACTION_TYPE", "sqlcode": -204}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   "},
          "cursor": "TRTYPD1"
        },
        "output_contains": ["Update failed with SQLCODE: -204 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1880-1889", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:863-868", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:74-84"]
    },
    {
      "id": "update-positive-warning-is-unhandled",
      "purpose": "A positive UPDATE result other than +100 matches no branch and leaves U pending without a message or explicit commit, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-UPDATE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "UPDATE CARDDEMO.TRANSACTION_TYPE", "sqlcode": 1, "rows_changed": 0}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "U", "TRTTYP1": "01", "TRTYPD1": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPD1"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-UPDATE-FLAG": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1854-1889", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:854-868"]
    },
    {
      "id": "delete-success-shows-old-row-then-clears-context",
      "purpose": "A successful delete commits, displays the deleted row, then clears both commareas before returning, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "CDEMO-USER-ID": "ADMIN001", "CDEMO-USER-TYPE": "A",
          "CDEMO-ACCT-ID": "12345678901", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTSEL1": " ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "HIGHLIGHTED row deleted.Hit Enter to continue", "ERRMSG": "                                                                              "},
          "cursor": "TRTSEL1",
          "attributes": {"TRTTYP1": {"color": "NEUTRAL"}, "TRTYPD1": {"color": "NEUTRAL", "protected": true}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI", "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-TO-TRANID": "    ", "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "        ", "CDEMO-USER-TYPE": " ", "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-CUST-ID": "000000000",
          "CDEMO-CUST-FNAME": "                         ",
          "CDEMO-CUST-MNAME": "                         ",
          "CDEMO-CUST-LNAME": "                         ",
          "CDEMO-ACCT-ID": "00000000000", "CDEMO-ACCT-STATUS": " ", "CDEMO-CARD-NUM": "0000000000000000",
          "CDEMO-LAST-MAP": "CTRTLIA", "CDEMO-LAST-MAPSET": "COTRTLI",
          "WS-CA-TYPE-CD": "  ", "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-ROW-TR-CODE-OUT(1)": "  ", "WS-CA-ROW-TR-DESC-OUT(1)": "                                                  ",
          "WS-CA-ROW-SELECTED": 0, "WS-CA-FIRST-TR-CODE": "  ", "WS-CA-LAST-TR-CODE": "  ",
          "WS-CA-SCREEN-NUM": "1", "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-NEXT-PAGE-IND": " ", "WS-CA-DELETE-FLAG": " ", "WS-CA-UPDATE-FLAG": " "
        },
        "data_changes": [{"store": "CARDDEMO.TRANSACTION_TYPE", "operation": "DELETE", "key": "01", "committed": true}]
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:810-834", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1896-1913", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1391-1398", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:899-914", "app/cpy/COCOM01Y.cpy:19-44"]
    },
    {
      "id": "delete-has-dependent-children",
      "purpose": "DELETE SQLCODE -532 leaves the row and request intact; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "DELETE FROM CARDDEMO.TRANSACTION_TYPE", "sqlcode": -532}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   "},
          "cursor": "TRTSEL1"
        },
        "output_contains": ["Please delete associated child records first: SQLCODE: -532 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1914-1925", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:817-834", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:74-84"]
    },
    {
      "id": "delete-record-already-absent",
      "purpose": "DELETE +100 takes the generic failure path and keeps the stale row displayed without rereading; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-SELECTED": 1,
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [],
        "db2_responses": [{"command": "DELETE FROM CARDDEMO.TRANSACTION_TYPE", "sqlcode": 100}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF10", "map": "CTRTLIA", "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTSEL1": "D", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   "},
          "cursor": "TRTSEL1"
        },
        "output_contains": ["Delete failed with message: SQLCODE:  100 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-DELETE-FLAG": "Y", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1926-1934", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:810-834", "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:22", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:74-84"]
    },
    {
      "id": "enter-after-successful-last-row-delete",
      "purpose": "The continuation ENTER rereads the now-empty table using the reset context.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "CDEMO-FROM-TRANID": "CTLI", "CDEMO-PGM-CONTEXT": "0", "WS-CA-SCREEN-NUM": "1", "WS-CA-LAST-PAGE-DISPLAYED": "9"},
        "data": [],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTTYP1": "01", "TRTYPD1": "Sale"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "INFOMSG": "                                             ", "ERRMSG": "No records found for this search condition.                                   "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"CDEMO-USER-ID": "        ", "CDEMO-USER-TYPE": " ", "WS-CA-NEXT-PAGE-IND": "\u0000"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:826-833", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:870-878", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705"]
    },
    {
      "id": "db2-connectivity-failure",
      "purpose": "A failed priming query sends 800 bytes of plain diagnostic text and returns without CTLI continuation; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "db2_responses": [{"command": "SELECT 1 FROM SYSIBM.SYSDUMMY1", "sqlcode": -805}]
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "messages": [{"kind": "SEND TEXT", "length": 800, "erase": true, "freekb": true}],
        "output_contains": ["Db2 access failure. SQLCODE: -805 "],
        "transfer": {"kind": "RETURN"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:684-691", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2085-2094", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:21-44", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:74-84"]
    },
    {
      "id": "forward-open-failure",
      "purpose": "A forward OPEN failure clears the cached rows and skips FETCH and CLOSE; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "OPEN C-TR-TYPE-FORWARD", "sqlcode": -805}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {"map": "CTRTLIA", "fields": {"PAGENO": "1  ", "INFOMSG": "  Type U to update, D to delete any record   "}, "cursor": "TRTYPE"},
        "output_contains": ["C-TR-TYPE-FORWARD Open SQLCODE: -805 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1603-1614", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1942-1963"]
    },
    {
      "id": "forward-main-fetch-failure",
      "purpose": "A main FETCH failure retains rows fetched earlier but labels the action close, as the source does; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [
          {"command": "FETCH C-TR-TYPE-FORWARD", "occurrence": 1, "sqlcode": 0, "DCL-TR-TYPE": "01", "DCL-TR-DESCRIPTION-TEXT": "Sale                                              "},
          {"command": "FETCH C-TR-TYPE-FORWARD", "occurrence": 2, "sqlcode": -501}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {"map": "CTRTLIA", "fields": {"TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   "}, "cursor": "TRTYPE"},
        "output_contains": ["C-TR-TYPE-FORWARD close SQLCODE: -501 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-FIRST-TR-CODE": "01", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1618-1620", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1634-1650", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1706-1722"]
    },
    {
      "id": "forward-lookahead-failure",
      "purpose": "An eighth-fetch failure leaves seven rows, next-page Y and the seventh key as the next start, as the source does; platform diagnostic text is omitted.",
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
        "db2_responses": [{"command": "FETCH C-TR-TYPE-FORWARD", "occurrence": 8, "sqlcode": -501}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "1  ",
            "TRTTYP1": "01", "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02", "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03", "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04", "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05", "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06", "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07", "TRTYPD7": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   "
          },
          "cursor": "TRTYPE"
        },
        "output_contains": ["C-TR-TYPE-FORWARD fetch SQLCODE: -501 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-LAST-TR-CODE": "07", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1657-1692", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1721-1722"]
    },
    {
      "id": "forward-close-failure",
      "purpose": "A CLOSE failure preserves the retrieved page and formats an error if no earlier message exists; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "db2_responses": [{"command": "CLOSE C-TR-TYPE-FORWARD", "sqlcode": -501}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {"map": "CTRTLIA", "fields": {"TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   "}, "cursor": "TRTYPE"},
        "output_contains": ["C-TR-TYPE-FORWARD close SQLCODE: -501 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-NEXT-PAGE-IND": "\u0000", "WS-CA-LAST-TR-CODE": "  "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1970-1991"]
    },
    {
      "id": "backward-open-failure-still-fetches",
      "purpose": "Backward OPEN failure does not stop FETCH; its first diagnostic is retained over the subsequent fetch error, as the source does. Platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "3", "WS-CA-FIRST-TR-CODE": "08"},
        "data": [],
        "db2_responses": [
          {"command": "OPEN C-TR-TYPE-BACKWARD", "sqlcode": -805},
          {"command": "FETCH C-TR-TYPE-BACKWARD", "sqlcode": -501},
          {"command": "CLOSE C-TR-TYPE-BACKWARD", "sqlcode": -501}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {"map": "CTRTLIA", "fields": {"PAGENO": "2  ", "INFOMSG": "  Type U to update, D to delete any record   "}, "cursor": "TRTYPE"},
        "output_contains": ["C-TR-TYPE-BACKWARD Open SQLCODE: -805 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:780-790", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1729-1757", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1997-2019", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1783-1789"]
    },
    {
      "id": "backward-end-before-seven-rows",
      "purpose": "Backward +100 is treated as an error and leaves rows at the bottom, with the old first key unchanged, as the source does. Platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "3", "WS-CA-FIRST-TR-CODE": "08"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Refund"}}
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "2  ", "TRTTYP6": "01", "TRTYPD6": "Sale                                              ", "TRTTYP7": "02", "TRTYPD7": "Refund                                            ", "INFOMSG": "  Type U to update, D to delete any record   "},
          "cursor": "TRTYPE"
        },
        "output_contains": ["Error on fetch Cursor C-TR-TYPE-BACKWARD SQLCODE:  100 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1731-1739", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1761-1796"]
    },
    {
      "id": "backward-fetch-negative-error",
      "purpose": "A negative backward FETCH result sends the empty decremented page and retains next-page Y; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "3", "WS-CA-FIRST-TR-CODE": "08"},
        "data": [],
        "db2_responses": [{"command": "FETCH C-TR-TYPE-BACKWARD", "sqlcode": -501}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {"map": "CTRTLIA", "fields": {"PAGENO": "2  ", "INFOMSG": "  Type U to update, D to delete any record   "}, "cursor": "TRTYPE"},
        "output_contains": ["Error on fetch Cursor C-TR-TYPE-BACKWARD SQLCODE: -501 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "08", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:780-790", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1777-1796"]
    },
    {
      "id": "backward-close-failure-after-full-page",
      "purpose": "Successful backward paging to a middle page preserves its rows when CLOSE fails; platform diagnostic text is omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "3", "WS-CA-FIRST-TR-CODE": "08"},
        "data": [
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "02", "fields": {"TR_TYPE": "02", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "03", "fields": {"TR_TYPE": "03", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "04", "fields": {"TR_TYPE": "04", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "05", "fields": {"TR_TYPE": "05", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "06", "fields": {"TR_TYPE": "06", "TR_DESCRIPTION": "Sale"}},
          {"store": "CARDDEMO.TRANSACTION_TYPE", "key": "07", "fields": {"TR_TYPE": "07", "TR_DESCRIPTION": "Sale"}}
        ],
        "db2_responses": [{"command": "CLOSE C-TR-TYPE-BACKWARD", "sqlcode": -501}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "PF7", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "PAGENO": "2  ",
            "TRTTYP1": "01", "TRTYPD1": "Sale                                              ",
            "TRTTYP2": "02", "TRTYPD2": "Sale                                              ",
            "TRTTYP3": "03", "TRTYPD3": "Sale                                              ",
            "TRTTYP4": "04", "TRTYPD4": "Sale                                              ",
            "TRTTYP5": "05", "TRTYPD5": "Sale                                              ",
            "TRTTYP6": "06", "TRTYPD6": "Sale                                              ",
            "TRTTYP7": "07", "TRTYPD7": "Sale                                              ",
            "INFOMSG": "  Type U to update, D to delete any record   "
          },
          "cursor": "TRTYPE"
        },
        "output_contains": ["C-TR-TYPE-BACKWARD close SQLCODE: -501 "],
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-SCREEN-NUM": "2", "WS-CA-FIRST-TR-CODE": "01", "WS-CA-LAST-TR-CODE": "08", "WS-CA-NEXT-PAGE-IND": "Y"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1761-1776", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1794-1796", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2026-2047"]
    },
    {
      "id": "diagnostic-formatter-fails",
      "purpose": "A nonzero DSNTIAC return code produces the truncated fallback label DSNTIAC CD followed by two digits, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "data": [],
        "db2_responses": [{"command": "SELECT 1 FROM SYSIBM.SYSDUMMY1", "sqlcode": -805}],
        "platform_responses": [{"call": "DSNTIAC", "RETURN-CODE": 8}]
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "messages": [{"kind": "SEND TEXT", "length": 800, "erase": true, "freekb": true, "padding_after_nonblank_text": "spaces"}],
        "output_contains": ["Db2 access failure. SQLCODE: -805 DSNTIAC CD08"],
        "transfer": {"kind": "RETURN"},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:684-691", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2085-2094", "app/app-transaction-type-db2/cpy/CSDB2RWY.cpy:42-46", "app/app-transaction-type-db2/cpy/CSDB2RPY.cpy:64-84"]
    },
    {
      "id": "clear-and-receive-response-are-not-special-cased",
      "purpose": "CLEAR is remapped to ENTER and a nonnormal RECEIVE response is ignored when the supplied returned buffer is LOW-VALUES.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "cics_responses": [{"command": "RECEIVE MAP", "resp": "MAPFAIL", "returned_buffer": "LOW-VALUES"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "CLEAR", "map": "CTRTLIA", "fields": {}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"PAGENO": "1  ", "TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "INFOMSG": "  Type U to update, D to delete any record   ", "ERRMSG": "                                                                              "},
          "cursor": "TRTYPE"
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:574-587", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:930-953", "app/cpy/CSSTRPFY.cpy:24-25"]
    },
    {
      "id": "send-response-is-ignored",
      "purpose": "A nonnormal SEND response causes no retry or alternate output; actual terminal contents are platform-dependent and omitted.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "cics_responses": [{"command": "SEND MAP CTRTLIA", "resp": "ERROR"}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {}},
      "then": {
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {
          "WS-CA-FIRST-TR-CODE": "01", "WS-CA-LAST-TR-CODE": "  ", "WS-CA-NEXT-PAGE-IND": "\u0000",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01", "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:870-878", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:899-914", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1587-1595"]
    },
    {
      "id": "selection-on-empty-row-is-counted",
      "purpose": "A D on an empty row is counted and produces a confirmation message without highlighting or arming that row, as the source does. No program cursor is specified for this case.",
      "label": "not verified by execution",
      "given": {
        "commarea": {"CDEMO-FROM-PROGRAM": "COTRTLIC", "WS-CA-SCREEN-NUM": "1", "WS-CA-FIRST-TR-CODE": "01"},
        "data": [{"store": "CARDDEMO.TRANSACTION_TYPE", "key": "01", "fields": {"TR_TYPE": "01", "TR_DESCRIPTION": "Sale"}}],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {"aid": "ENTER", "map": "CTRTLIA", "fields": {"TRTSEL7": "D"}},
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {"TRTTYP1": "01", "TRTYPD1": "Sale                                              ", "TRTSEL7": " ", "TRTTYP7": "  ", "TRTYPD7": "                                                  ", "INFOMSG": "Delete HIGHLIGHTED row ? Press F10 to confirm", "ERRMSG": "                                                                              "},
          "attributes": {"TRTSEL7": {"protected": true}, "TRTYPE": {"protected": true, "color": "BLUE"}, "TRDESC": {"protected": true, "color": "BLUE"}}
        },
        "transfer": {"kind": "RETURN", "transid": "CTLI", "length": 2000},
        "commarea": {"WS-CA-ROW-SELECTED": 7, "WS-CA-DELETE-FLAG": " "},
        "data_changes": []
      },
      "evidence": ["app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1047", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1339-1342", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1388-1398", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1489-1497", "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1514-1522"]
    }
  ]
}
```

SEND-PLAIN-TEXT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2066-2076`; no reachable PERFORM or GO TO invokes it.
SEND-PLAIN-TEXT-EXIT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2077-2079`; its routine is uncalled, and its preceding CICS RETURN terminates the task.
SEND-LONG-TEXT-EXIT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:2096-2098`; the preceding CICS RETURN terminates the task.
0000-MAIN-EXIT — `app/app-transaction-type-db2/cbl/COTRTLIC.cbl:916-918`; the preceding terminal CICS RETURN prevents reaching this no-op paragraph.