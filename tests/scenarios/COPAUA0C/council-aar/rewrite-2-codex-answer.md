```json
{
  "scenarios": [
    {
      "program": "COPAUS1C",
      "id": "pf8-continues-after-selected-detail-not-found",
      "purpose": "Accept FW on the summary GU without performing that read. The qualified detail GNP returns GE, but PF8 still issues the unqualified GNP; its forced spaces supplies the stated detail area, including initialized numeric fields. Display that authorization, return its key, and leave ERRMSG blank. This judges FW acceptance; under the permitted changes, the GU's non-performance cannot be made observable.",
      "label": "not verified by execution",
      "given": {
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-ACCT-ID": "00000000001",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123456C"
          }
        },
        "responses": [
          {
            "command": "SCHD",
            "resource": "PSBPAUTB",
            "occurrence": 1,
            "response": "  "
          },
          {
            "command": "GU",
            "resource": "PAUTSUM0",
            "occurrence": 1,
            "response": "FW"
          },
          {
            "command": "GNP",
            "resource": "PAUTDTL1",
            "occurrence": 1,
            "response": "GE"
          },
          {
            "command": "GNP",
            "resource": "PAUTDTL1",
            "occurrence": 2,
            "response": "  ",
            "detail": {
              "fields": {
                "PA-AUTHORIZATION-KEY": {
                  "hex": "07766C000123455C"
                },
                "PA-AUTH-ORIG-DATE": "220608",
                "PA-AUTH-ORIG-TIME": "010203",
                "PA-CARD-NUM": "5555555555554444",
                "PA-AUTH-RESP-CODE": "00",
                "PA-AUTH-RESP-REASON": "0000"
              }
            }
          },
          {
            "command": "SYNCPOINT",
            "occurrence": 1,
            "response": "NORMAL"
          }
        ],
        "clock": "2022-06-10 10:00:00"
      },
      "when": {
        "aid": "PF8",
        "map": "COPAU1A",
        "fields": {}
      },
      "then": {
        "screen": {
          "map": "COPAU1A",
          "erase": true,
          "cursor": "CARDNUM",
          "fields": {
            "TRNNAME": "CPVD",
            "TITLE01": "      AWS Mainframe Modernization       ",
            "CURDATE": "06/10/22",
            "PGMNAME": "COPAUS1C",
            "TITLE02": "              CardDemo                  ",
            "CURTIME": "10:00:00",
            "CARDNUM": "5555555555554444",
            "AUTHDT": "06/08/22  ",
            "AUTHTM": "01:02:03  ",
            "AUTHRSP": "A",
            "AUTHRSN": "0000-APPROVED       ",
            "AUTHCD": "000000",
            "AUTHAMT": "        0.00",
            "POSEMD": "00  ",
            "AUTHSRC": "          ",
            "MCCCD": "    ",
            "CRDEXP": "  /  ",
            "AUTHTYP": "              ",
            "TRNID": "               ",
            "AUTHMTC": " ",
            "AUTHFRD": "-         ",
            "MERNAME": "                         ",
            "MERID": "               ",
            "MERCITY": "                         ",
            "MERST": "  ",
            "MERZIP": "          ",
            "ERRMSG": "                                                                              "
          },
          "colors": {
            "AUTHRSP": "GREEN"
          }
        },
        "transfer": {
          "kind": "RETURN",
          "transid": "CPVD"
        },
        "commarea": {
          "CDEMO-PGM-CONTEXT": "1",
          "CDEMO-CPVD-PAU-SELECTED": {
            "hex": "07766C000123455C"
          },
          "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
        },
        "data_changes": []
      },
      "evidence": [
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:32-54",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:56-73",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:79-84",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:141-146",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:159-205",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:268-288",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:294-357",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:431-489",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:493-517",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:557-559",
        "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:574-602",
        "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
      ]
    }
  ],
  "notes": [
    "The objection holds. With FW on GNP occurrence 2, neither detail read writes PENDING-AUTH-DETAILS beyond the key previously moved at COPAUS1C.cbl:437. POPULATE-AUTH-DETAILS then reads the unwritten packed PA-APPROVED-AMT at :308. Omitting its displayed value does not make normal completion defined.",
    "Changed GNP occurrence 2 from FW to spaces and GU occurrence 1 from spaces to FW. Under Rule A and ForcedIoArea.java, the performed GNP supplies detail.fields over an initialized segment when the database returns none: omitted numeric fields, including PA-APPROVED-AMT, are valid zero values. These are supplied I/O bytes, not assumptions about initial WORKING-STORAGE. The summary area is not subsequently read for display or arithmetic. The returned selected key is now 07766C000123455C.",
    "No placement meets every part of Rule A under the permitted changes. GNP occurrence 2 must supply the detail area; occurrence 1 must remain GE. FW can safely move to GU or SCHD, but neither call's non-performance is observable here: no summary is displayed, and the forced detail responses mask the missing parentage or scheduling. The unmet requirement is visible non-performance. The fallback keeps FW on GU and still judges STATUS-OK acceptance: rejecting FW takes the summary-error branch at :452-461, sets WS-ERR-FLG, leaves a nonblank error message, and suppresses detail population at :294, failing these expectations."
  ]
}
```