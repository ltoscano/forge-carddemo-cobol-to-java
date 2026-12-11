These are two new scenarios; both cite the requested paragraphs. Unspecified commarea fields have COBOL `INITIALIZE` values, and unspecified received fields contain LOW-VALUES. The listed table data is complete; CICS commands and DB2 operations succeed normally, with FETCH returning +100 at end of data. IBM-supplied copybooks are absent from `legacy/`; standard CICS symbolic meanings are assumed.

```json
{
  "program": "COTRTLIC",
  "scenarios": [
    {
      "id": "receive-pf10-asterisk-rejects-pending-update",
      "purpose": "Receiving an asterisk on PF10 rejects the pending update as missing a description and shows general action guidance, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-LAST-TR-CODE": "  ",
          "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-NEXT-PAGE-IND": "\u0000",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [
          {
            "store": "CARDDEMO.TRANSACTION_TYPE",
            "key": "01",
            "fields": {
              "TR_TYPE": "01",
              "TR_DESCRIPTION": "Sale"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF10",
        "map": "CTRTLIA",
        "fields": {
          "TRTYPE": "  ",
          "TRDESC": "                                                  ",
          "TRTSEL1": "U",
          "TRTTYP1": "01",
          "TRTYPD1": "*"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRNNAME": "CTLI",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRTLIC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "PAGENO": "1  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": "U",
            "TRTTYP1": "01",
            "TRTYPD1": "*                                                 ",
            "TRTSEL2": " ",
            "TRTTYP2": "  ",
            "TRTYPD2": "                                                  ",
            "TRTSEL3": " ",
            "TRTTYP3": "  ",
            "TRTYPD3": "                                                  ",
            "TRTSEL4": " ",
            "TRTTYP4": "  ",
            "TRTYPD4": "                                                  ",
            "TRTSEL5": " ",
            "TRTTYP5": "  ",
            "TRTYPD5": "                                                  ",
            "TRTSEL6": " ",
            "TRTTYP6": "  ",
            "TRTYPD6": "                                                  ",
            "TRTSEL7": " ",
            "TRTTYP7": "  ",
            "TRTYPD7": "                                                  ",
            "TRTSELA": " ",
            "TRTTYPA": "  ",
            "TRTDSCA": "                                                  ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "Transaction Desc must be supplied.                                            ",
            "BUTNF02": "F2=Add ",
            "BUTNF03": "F3=Exit",
            "BUTNF07": "F7=Page Up",
            "BUTNF08": "F8=Page Dn",
            "BUTNF10": "F10=Save"
          },
          "cursor": "TRTYPD1",
          "attributes": {
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"},
            "TRTSEL1": {"protected": false},
            "TRTTYP1": {"color": "NEUTRAL"},
            "TRTYPD1": {"protected": false, "color": "RED"},
            "TRTSEL2": {"protected": true},
            "TRTYPD2": {"protected": true},
            "TRTSEL3": {"protected": true},
            "TRTYPD3": {"protected": true},
            "TRTSEL4": {"protected": true},
            "TRTYPD4": {"protected": true},
            "TRTSEL5": {"protected": true},
            "TRTYPD5": {"protected": true},
            "TRTSEL6": {"protected": true},
            "TRTYPD6": {"protected": true},
            "TRTSEL7": {"protected": true},
            "TRTYPD7": {"protected": true}
          }
        },
        "messages": [
          {
            "kind": "SEND MAP",
            "map": "CTRTLIA",
            "mapset": "COTRTLI",
            "erase": true,
            "freekb": true
          }
        ],
        "transfer": {
          "kind": "RETURN",
          "transid": "CTLI",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-LAST-MAP": "CTRTLIA",
          "CDEMO-LAST-MAPSET": "COTRTLI",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-LAST-TR-CODE": "  ",
          "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-NEXT-PAGE-IND": "\u0000",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:561-566",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:919-925",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:930-975",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1028-1047",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1062-1089",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1186-1204",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:666-675",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:699-720",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1274-1288",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1293-1322",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1438-1497",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1504-1579",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1587-1595",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1603-1650",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:899-914",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/app-transaction-type-db2/bms/COTRTLI.bms:280-336"
      ]
    },
    {
      "id": "send-next-page-clears-u-but-keeps-update-context",
      "purpose": "PF8 sends the next page without the U selection or edited description but retains the pending-update flag and protected filters, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-PGM-CONTEXT": "1",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "1",
          "WS-CA-FIRST-TR-CODE": "01",
          "WS-CA-LAST-TR-CODE": "08",
          "WS-CA-LAST-PAGE-DISPLAYED": "9",
          "WS-CA-NEXT-PAGE-IND": "Y",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "01",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Sale                                              "
        },
        "data": [
          {
            "store": "CARDDEMO.TRANSACTION_TYPE",
            "key": "01",
            "fields": {
              "TR_TYPE": "01",
              "TR_DESCRIPTION": "Sale"
            },
            "absent": false
          },
          {
            "store": "CARDDEMO.TRANSACTION_TYPE",
            "key": "08",
            "fields": {
              "TR_TYPE": "08",
              "TR_DESCRIPTION": "Refund"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "CTRTLIA",
        "fields": {
          "TRTYPE": "  ",
          "TRDESC": "                                                  ",
          "TRTSEL1": "U",
          "TRTTYP1": "01",
          "TRTYPD1": "New Sale"
        }
      },
      "then": {
        "screen": {
          "map": "CTRTLIA",
          "fields": {
            "TRNNAME": "CTLI",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COTRTLIC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "PAGENO": "2  ",
            "TRTYPE": "  ",
            "TRDESC": "                                                  ",
            "TRTSEL1": " ",
            "TRTTYP1": "08",
            "TRTYPD1": "Refund                                            ",
            "TRTSEL2": " ",
            "TRTTYP2": "  ",
            "TRTYPD2": "                                                  ",
            "TRTSEL3": " ",
            "TRTTYP3": "  ",
            "TRTYPD3": "                                                  ",
            "TRTSEL4": " ",
            "TRTTYP4": "  ",
            "TRTYPD4": "                                                  ",
            "TRTSEL5": " ",
            "TRTTYP5": "  ",
            "TRTYPD5": "                                                  ",
            "TRTSEL6": " ",
            "TRTTYP6": "  ",
            "TRTYPD6": "                                                  ",
            "TRTSEL7": " ",
            "TRTTYP7": "  ",
            "TRTYPD7": "                                                  ",
            "TRTSELA": " ",
            "TRTTYPA": "  ",
            "TRTDSCA": "                                                  ",
            "INFOMSG": "  Type U to update, D to delete any record   ",
            "ERRMSG": "No more pages for these search conditions                                     ",
            "BUTNF02": "F2=Add ",
            "BUTNF03": "F3=Exit",
            "BUTNF07": "F7=Page Up",
            "BUTNF08": "F8=Page Dn",
            "BUTNF10": "F10=Save"
          },
          "cursor": "TRTYPE",
          "attributes": {
            "TRTYPE": {"protected": true, "color": "BLUE"},
            "TRDESC": {"protected": true, "color": "BLUE"},
            "TRTSEL1": {"protected": false},
            "TRTYPD1": {"protected": true},
            "TRTSEL2": {"protected": true},
            "TRTYPD2": {"protected": true},
            "TRTSEL3": {"protected": true},
            "TRTYPD3": {"protected": true},
            "TRTSEL4": {"protected": true},
            "TRTYPD4": {"protected": true},
            "TRTSEL5": {"protected": true},
            "TRTYPD5": {"protected": true},
            "TRTSEL6": {"protected": true},
            "TRTYPD6": {"protected": true},
            "TRTSEL7": {"protected": true},
            "TRTYPD7": {"protected": true}
          }
        },
        "messages": [
          {
            "kind": "SEND MAP",
            "map": "CTRTLIA",
            "mapset": "COTRTLI",
            "erase": true,
            "freekb": true
          }
        ],
        "transfer": {
          "kind": "RETURN",
          "transid": "CTLI",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "CTLI",
          "CDEMO-FROM-PROGRAM": "COTRTLIC",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-LAST-MAP": "CTRTLIA",
          "CDEMO-LAST-MAPSET": "COTRTLI",
          "WS-CA-TYPE-CD": "  ",
          "WS-CA-TYPE-DESC": "                                                  ",
          "WS-CA-SCREEN-NUM": "2",
          "WS-CA-FIRST-TR-CODE": "08",
          "WS-CA-LAST-TR-CODE": "  ",
          "WS-CA-LAST-PAGE-DISPLAYED": "0",
          "WS-CA-NEXT-PAGE-IND": "\u0000",
          "WS-CA-ROW-SELECTED": 1,
          "WS-CA-DELETE-FLAG": "\u0000",
          "WS-CA-UPDATE-FLAG": "Y",
          "WS-CA-ROW-TR-CODE-OUT(1)": "08",
          "WS-CA-ROW-TR-DESC-OUT(1)": "Refund                                            "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:561-566",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:919-925",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:930-975",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:997-1047",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1062-1089",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1207-1233",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:657-661",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:766-776",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:338-352",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1603-1650",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1694-1705",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1274-1288",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1293-1322",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1333-1372",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1386-1428",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1445-1465",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1489-1497",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1541-1579",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:1587-1595",
        "app/app-transaction-type-db2/cbl/COTRTLIC.cbl:899-914",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/app-transaction-type-db2/bms/COTRTLI.bms:280-336"
      ]
    }
  ]
}
```