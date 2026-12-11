These additions cover both requested paragraphs. Unspecified commarea fields use COBOL initialization values; `CA-FROM-PROGRAM` and `CA-FROM-TRANID` are spaces. CICS commands succeed, and link entry has EIBAID ENTER. IBM copybooks `DFHAID` and `DFHBMSCA` are absent; standard CICS key and attribute meanings are assumed.

```json
{
  "program": "COCRDSLC",
  "scenarios": [
    {
      "id": "read-wrapper-list-entry-zero-account-found-card",
      "purpose": "As the source does, read CARDDAT on list entry despite a zero account, display an expired inactive card, and protect the blank account field.",
      "label": "not verified by execution",
      "given": {
        "working_storage": {
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COCRDLIC",
          "CDEMO-FROM-TRANID": "CCLI",
          "CDEMO-PGM-CONTEXT": "0",
          "CDEMO-LAST-MAPSET": "COCRDLI",
          "CDEMO-LAST-MAP": "CCRDLIA",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CARD-NUM": "4000000000002222"
        },
        "data": [
          {
            "store": "CARDDAT",
            "dataset": "AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS",
            "key": "4000000000002222",
            "fields": {
              "CARD-NUM": "4000000000002222",
              "CARD-ACCT-ID": "00000000001",
              "CARD-CVV-CD": "009",
              "CARD-EMBOSSED-NAME": "INACTIVE EXPIRED CARD                             ",
              "CARD-EXPIRAION-DATE": "2020-01-31",
              "CARD-ACTIVE-STATUS": "N"
            },
            "absent": false
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "link": {
          "commarea": {
            "CDEMO-FROM-PROGRAM": "COCRDLIC",
            "CDEMO-FROM-TRANID": "CCLI",
            "CDEMO-PGM-CONTEXT": "0",
            "CDEMO-LAST-MAPSET": "COCRDLI",
            "CDEMO-LAST-MAP": "CCRDLIA",
            "CDEMO-ACCT-ID": "00000000000",
            "CDEMO-CARD-NUM": "4000000000002222"
          }
        }
      },
      "then": {
        "screen": {
          "map": "CCRDSLA",
          "mapset": "COCRDSL",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CCDL",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COCRDSLC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "           ",
            "CARDSID": "4000000000002222",
            "CRDNAME": "INACTIVE EXPIRED CARD                             ",
            "CRDSTCD": "N",
            "EXPMON": "01",
            "EXPYEAR": "2020",
            "INFOMSG": "   Displaying requested details         ",
            "ERRMSG": "                                                                                ",
            "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {
              "protected": true,
              "color": "DEFAULT"
            },
            "CARDSID": {
              "protected": true,
              "color": "DEFAULT"
            },
            "INFOMSG": {
              "color": "NEUTRAL"
            }
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CCDL",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COCRDLIC",
          "CDEMO-FROM-TRANID": "CCLI",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-LAST-MAPSET": "COCRDLI",
          "CDEMO-LAST-MAP": "CCRDLIA",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CARD-NUM": "4000000000002222",
          "CA-FROM-PROGRAM": "        ",
          "CA-FROM-TRANID": "    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COCRDSLC.cbl:254-279",
        "app/cbl/COCRDSLC.cbl:339-348",
        "app/cbl/COCRDSLC.cbl:726-731",
        "app/cbl/COCRDSLC.cbl:740-754",
        "app/cbl/COCRDSLC.cbl:412-422",
        "app/cbl/COCRDSLC.cbl:427-449",
        "app/cbl/COCRDSLC.cbl:459-496",
        "app/cbl/COCRDSLC.cbl:505-557",
        "app/cbl/COCRDSLC.cbl:565-576",
        "app/cbl/COCRDSLC.cbl:394-406",
        "app/cpy/CVACT02Y.cpy:4-11",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy-bms/COCRDSL.CPY:147-200",
        "app/bms/COCRDSL.bms:148-152"
      ]
    },
    {
      "id": "send-wrapper-reentry-zero-account-remains-protected",
      "purpose": "As the source does, reject the zero account on list-origin reentry, clear card details, and display a protected red asterisk where the account must be supplied.",
      "label": "not verified by execution",
      "given": {
        "working_storage": {
          "CDEMO-FROM-PROGRAM": "        ",
          "CDEMO-PGM-CONTEXT": "0"
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COCRDLIC",
          "CDEMO-FROM-TRANID": "CCLI",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-LAST-MAPSET": "COCRDLI",
          "CDEMO-LAST-MAP": "CCRDLIA",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CARD-NUM": "4000000000002222"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CCRDSLA",
        "fields": {
          "ACCTSID": "           ",
          "CARDSID": "4000000000002222"
        }
      },
      "then": {
        "screen": {
          "map": "CCRDSLA",
          "mapset": "COCRDSL",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CCDL",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COCRDSLC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "*          ",
            "CARDSID": "4000000000002222",
            "CRDNAME": "                                                  ",
            "CRDSTCD": " ",
            "EXPMON": "  ",
            "EXPYEAR": "    ",
            "INFOMSG": "Please enter Account and Card Number    ",
            "ERRMSG": "Account number not provided                                                     ",
            "FKEYS": "ENTER=Search Cards  F3=Exit                                                "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {
              "protected": true,
              "color": "RED"
            },
            "CARDSID": {
              "protected": true,
              "color": "DEFAULT"
            },
            "INFOMSG": {
              "color": "NEUTRAL"
            }
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CCDL",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COCRDLIC",
          "CDEMO-FROM-TRANID": "CCLI",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-LAST-MAPSET": "COCRDLI",
          "CDEMO-LAST-MAP": "CCRDLIA",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CARD-NUM": "4000000000002222",
          "CA-FROM-PROGRAM": "        ",
          "CA-FROM-TRANID": "    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COCRDSLC.cbl:268-279",
        "app/cbl/COCRDSLC.cbl:357-363",
        "app/cbl/COCRDSLC.cbl:582-602",
        "app/cbl/COCRDSLC.cbl:608-640",
        "app/cbl/COCRDSLC.cbl:651-660",
        "app/cbl/COCRDSLC.cbl:706-719",
        "app/cbl/COCRDSLC.cbl:412-422",
        "app/cbl/COCRDSLC.cbl:427-449",
        "app/cbl/COCRDSLC.cbl:459-496",
        "app/cbl/COCRDSLC.cbl:505-557",
        "app/cbl/COCRDSLC.cbl:565-576",
        "app/cbl/COCRDSLC.cbl:394-406",
        "app/cbl/COCRDSLC.cbl:138-139",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy-bms/COCRDSL.CPY:147-200",
        "app/bms/COCRDSL.bms:148-152"
      ]
    }
  ]
}
```