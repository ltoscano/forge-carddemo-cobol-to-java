These are new cases; both cite both requested paragraphs. Unspecified commarea fields use COBOL `INITIALIZE` defaults and remain unchanged. CICS RECEIVE/SEND succeed; standard AID/BMS meanings are assumed because IBM’s `DFHAID` and `DFHBMSCA` copybooks are absent. Screen strings include padding; hidden fields are identified separately, and `\u0000` denotes LOW-VALUES.

```json
{
  "program": "COCRDUPC",
  "scenarios": [
    {
      "id": "simultaneous-invalid-search-keys-account-message-wins",
      "purpose": "Both search keys fail validation, but only the account error is sent; both invalid values remain visible and red, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CCUP-CHANGE-ACTION": " "
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CCRDUPA",
        "fields": {
          "ACCTSID": "12A00000001",
          "CARDSID": "111122223333444X",
          "CRDNAME": "                                                  ",
          "CRDSTCD": " ",
          "EXPMON": "  ",
          "EXPYEAR": "    ",
          "EXPDAY": "  "
        }
      },
      "then": {
        "screen": {
          "map": "CCRDUPA",
          "mapset": "COCRDUP",
          "fields": {
            "TRNNAME": "CCUP",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COCRDUPC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "12A00000001",
            "CARDSID": "111122223333444X",
            "CRDNAME": "                                                  ",
            "CRDSTCD": " ",
            "EXPMON": "  ",
            "EXPYEAR": "    ",
            "EXPDAY": "  ",
            "INFOMSG": "Please enter Account and Card Number    ",
            "ERRMSG": "ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER                            ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEYSC": "F5=Save F12=Cancel"
          },
          "cursor": "ACCTSID",
          "red": ["ACCTSID", "CARDSID", "ERRMSG"],
          "protected": ["CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR", "EXPDAY"],
          "unprotected": ["ACCTSID", "CARDSID"],
          "hidden": ["EXPDAY", "FKEYSC"],
          "erase": true,
          "free_keyboard": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CCUP",
          "commarea_length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000000",
          "CDEMO-CARD-NUM": "0000000000000000",
          "CCUP-CHANGE-ACTION": " ",
          "CCUP-NEW-ACCTID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "CCUP-NEW-CARDID": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000",
          "CCUP-NEW-CVV-CD": "   ",
          "CCUP-NEW-CARDDATA": "\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COCRDUPC.cbl:535-558",
        "app/cbl/COCRDUPC.cbl:564-574",
        "app/cbl/COCRDUPC.cbl:586-605",
        "app/cbl/COCRDUPC.cbl:641-661",
        "app/cbl/COCRDUPC.cbl:721-798",
        "app/cbl/COCRDUPC.cbl:954-966",
        "app/cbl/COCRDUPC.cbl:1035-1047",
        "app/cbl/COCRDUPC.cbl:1052-1074",
        "app/cbl/COCRDUPC.cbl:1082-1106",
        "app/cbl/COCRDUPC.cbl:1138-1180",
        "app/cbl/COCRDUPC.cbl:1215-1260",
        "app/cbl/COCRDUPC.cbl:1324-1336",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COCRDUP.CPY:121-224",
        "app/bms/COCRDUP.bms:142-167"
      ]
    },
    {
      "id": "unchanged-invalid-fetched-details-bypass-all-detail-edits",
      "purpose": "Unchanged saved details containing an invalid name, status, month and year bypass all detail validations and are redisplayed without highlighting those fields, as the source does.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CCUP-CHANGE-ACTION": "S",
          "CCUP-OLD-ACCTID": "00000000001",
          "CCUP-OLD-CARDID": "1111222233334444",
          "CCUP-OLD-CVV-CD": "123",
          "CCUP-OLD-CRDNAME": "BOB2                                              ",
          "CCUP-OLD-EXPYEAR": "2100",
          "CCUP-OLD-EXPMON": "13",
          "CCUP-OLD-EXPDAY": "99",
          "CCUP-OLD-CRDSTCD": "X"
        },
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "ENTER",
        "map": "CCRDUPA",
        "fields": {
          "ACCTSID": "00000000001",
          "CARDSID": "1111222233334444",
          "CRDNAME": "BOB2                                              ",
          "CRDSTCD": "X",
          "EXPMON": "13",
          "EXPYEAR": "2100",
          "EXPDAY": "99"
        }
      },
      "then": {
        "screen": {
          "map": "CCRDUPA",
          "mapset": "COCRDUP",
          "fields": {
            "TRNNAME": "CCUP",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COCRDUPC",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "ACCTSID": "00000000001",
            "CARDSID": "1111222233334444",
            "CRDNAME": "BOB2                                              ",
            "CRDSTCD": "X",
            "EXPMON": "13",
            "EXPYEAR": "2100",
            "EXPDAY": "99",
            "INFOMSG": "Details of selected card shown above    ",
            "ERRMSG": "No change detected with respect to values fetched.                              ",
            "FKEYS": "ENTER=Process F3=Exit",
            "FKEYSC": "F5=Save F12=Cancel"
          },
          "cursor": "CRDNAME",
          "red": ["ERRMSG"],
          "protected": ["ACCTSID", "CARDSID", "EXPDAY"],
          "unprotected": ["CRDNAME", "CRDSTCD", "EXPMON", "EXPYEAR"],
          "hidden": ["EXPDAY", "FKEYSC"],
          "erase": true,
          "free_keyboard": true
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CCUP",
          "commarea_length": 2000
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CARD-NUM": "1111222233334444",
          "CCUP-CHANGE-ACTION": "S",
          "CCUP-OLD-CVV-CD": "123",
          "CCUP-NEW-ACCTID": "00000000001",
          "CCUP-NEW-CARDID": "1111222233334444",
          "CCUP-NEW-CVV-CD": "   ",
          "CCUP-NEW-CRDNAME": "BOB2                                              ",
          "CCUP-NEW-EXPYEAR": "2100",
          "CCUP-NEW-EXPMON": "13",
          "CCUP-NEW-EXPDAY": "99",
          "CCUP-NEW-CRDSTCD": "X"
        },
        "data_changes": []
      },
      "evidence": [
        "app/cbl/COCRDUPC.cbl:187-188",
        "app/cbl/COCRDUPC.cbl:535-558",
        "app/cbl/COCRDUPC.cbl:564-574",
        "app/cbl/COCRDUPC.cbl:586-635",
        "app/cbl/COCRDUPC.cbl:643-708",
        "app/cbl/COCRDUPC.cbl:971-977",
        "app/cbl/COCRDUPC.cbl:1035-1047",
        "app/cbl/COCRDUPC.cbl:1052-1074",
        "app/cbl/COCRDUPC.cbl:1107-1112",
        "app/cbl/COCRDUPC.cbl:1145-1163",
        "app/cbl/COCRDUPC.cbl:1181-1190",
        "app/cbl/COCRDUPC.cbl:1211-1235",
        "app/cbl/COCRDUPC.cbl:1263-1317",
        "app/cbl/COCRDUPC.cbl:1324-1336",
        "app/cpy/COTTL01Y.cpy:17-22",
        "app/cpy/CSDAT01Y.cpy:17-41",
        "app/cpy-bms/COCRDUP.CPY:121-224",
        "app/bms/COCRDUP.bms:142-167"
      ]
    }
  ]
}
```