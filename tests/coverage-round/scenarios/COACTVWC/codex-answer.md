`CACTVWA` is the map; `COACTVW` is its mapset. `\u0000` denotes LOW-VALUES in the outgoing symbolic map; terminal rendering is platform-dependent. CICS commands are assumed successful. Unspecified incoming COMMAREA fields contain spaces or numeric zeroes. IBM copybooks `DFHAID` and `DFHBMSCA` are absent; their standard named constants are assumed.

```json
{
  "program": "COACTVWC",
  "scenarios": [
    {
      "id": "send-map-clears-edited-details-on-validation-failure",
      "purpose": "On invalid account input, 1000-SEND-MAP rebuilds the shared map buffer before setting attributes and sending: edited detail fields disappear, the rejected account survives, and no files are read or changed, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CARD-NUM": "4444333322221111",
          "CA-FROM-PROGRAM": "COMEN01C",
          "CA-FROM-TRANID": "CM00"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CACTVWA",
        "fields": {
          "ACCTSID": "00000000000",
          "ADTOPEN": "1990-01-01",
          "ACRDLIM": "+999,999,999.99",
          "AEXPDT": "2099-12-31",
          "ACSHLIM": "+999,999,999.99",
          "AREISDT": "2000-01-01",
          "ACURBAL": "-999,999,999.99",
          "ACRCYCR": "+999,999,999.99",
          "AADDGRP": "EDITED0001",
          "ACRCYDB": "+999,999,999.99",
          "ACSTNUM": "999999999",
          "ACSTSSN": "999-99-9999  ",
          "ACSTDOB": "1900-01-01",
          "ACSTFCO": "999",
          "ACSFNAM": "EDITED                   ",
          "ACSMNAM": "EDITED                   ",
          "ACSLNAM": "EDITED                   ",
          "ACSADL1": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
          "ACSSTTE": "ZZ",
          "ACSADL2": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
          "ACSZIPC": "99999",
          "ACSCITY": "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",
          "ACSCTRY": "ZZZ",
          "ACSPHN1": "9999999999999",
          "ACSGOVT": "XXXXXXXXXXXXXXXXXXXX",
          "ACSPHN2": "9999999999999",
          "ACSEFTC": "XXXXXXXXXX",
          "ACSPFLG": "Y"
        }
      },
      "then": {
        "screen": {
          "map": "CACTVWA",
          "mapset": "COACTVW",
          "erase": true,
          "freekb": true,
          "fields": {
            "TRNNAME": "CAVW",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COACTVWC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000000",
            "ACSTTUS": "\u0000",
            "ADTOPEN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACRDLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "AEXPDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSHLIM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "AREISDT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACURBAL": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACRCYCR": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "AADDGRP": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACRCYDB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSTNUM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSTSSN": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSTDOB": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSTFCO": "\u0000\u0000\u0000",
            "ACSFNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSMNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSLNAM": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSADL1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSSTTE": "\u0000\u0000",
            "ACSADL2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSZIPC": "\u0000\u0000\u0000\u0000\u0000",
            "ACSCITY": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSCTRY": "\u0000\u0000\u0000",
            "ACSPHN1": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSGOVT": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSPHN2": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSEFTC": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
            "ACSPFLG": "\u0000",
            "INFOMSG": "Enter or update id of account to display     ",
            "ERRMSG": "Account Filter must  be a non-zero 11 digit number                            "
          },
          "cursor": "ACCTSID",
          "attributes": {
            "ACCTSID": {
              "color": "RED",
              "attribute": "DFHBMFSE"
            },
            "INFOMSG": {
              "color": "NEUTRAL"
            }
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CAVW",
          "length": 2000
        },
        "commarea": {
          "CDEMO-FROM-TRANID": "    ",
          "CDEMO-FROM-PROGRAM": "COACTVWC",
          "CDEMO-TO-TRANID": "    ",
          "CDEMO-TO-PROGRAM": "        ",
          "CDEMO-USER-ID": "USER0001",
          "CDEMO-USER-TYPE": " ",
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CUST-ID": "000000123",
          "CDEMO-CUST-FNAME": "                         ",
          "CDEMO-CUST-MNAME": "                         ",
          "CDEMO-CUST-LNAME": "                         ",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-ACCT-STATUS": " ",
          "CDEMO-CARD-NUM": "4444333322221111",
          "CDEMO-LAST-MAP": "       ",
          "CDEMO-LAST-MAPSET": "       ",
          "CA-FROM-PROGRAM": "COMEN01C",
          "CA-FROM-TRANID": "CM00"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COACTVWC.cbl:268-292",
        "app/cbl/COACTVWC.cbl:361-367",
        "app/cbl/COACTVWC.cbl:394-406",
        "app/cbl/COACTVWC.cbl:416-426",
        "app/cbl/COACTVWC.cbl:431-453",
        "app/cbl/COACTVWC.cbl:460-535",
        "app/cbl/COACTVWC.cbl:541-590",
        "app/cbl/COACTVWC.cbl:596-616",
        "app/cbl/COACTVWC.cbl:622-679",
        "app/cpy/COCOM01Y.cpy:19-44",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy/CSSTRPFY.cpy:21-23",
        "app/cpy-bms/COACTVW.CPY:55-240",
        "app/cpy-bms/COACTVW.CPY:241-464"
      ]
    }
  ]
}
```

Uncovered requested paragraphs: none.