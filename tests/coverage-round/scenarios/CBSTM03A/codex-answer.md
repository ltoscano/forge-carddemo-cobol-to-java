`CBSTM03B` return codes are controlled by the fixture. Native output OPEN/CLOSE operations succeed. TIOT values are fixed below; unspecified helper argument fields and platform completion codes are omitted.

```json
{
  "program": "CBSTM03A",
  "scenarios": [
    {
      "id": "altered-open-dispatch-with-mixed-success-codes",
      "purpose": "Retarget 8100-FILE-OPEN for all four input files, as the source does; omit helper argument fields that CBSTM03A does not initialize and platform completion codes.",
      "label": "not verified by execution",
      "given": {
        "commarea": null,
        "platform": {
          "PSA_TCB_TIOT_address_chain": "valid",
          "TIOTNJOB": "CREASTMT",
          "TIOTJSTP": "STEP040 ",
          "TIOT_entries_at_20_byte_strides": [
            {
              "TIO-LEN_hex": "00",
              "TIOCDDNM": "LASTDD  ",
              "UCB-ADDR_hex": "000000",
              "END-OF-TIOT": true
            }
          ],
          "STMTFILE_OPEN_OUTPUT": "success",
          "HTMLFILE_OPEN_OUTPUT": "success",
          "STMTFILE_CLOSE": "success",
          "HTMLFILE_CLOSE": "success"
        },
        "data": [
          {
            "store": "TRNXFILE",
            "key": "00000000000000020000000000000001",
            "fields": {
              "TRNX-CARD-NUM": "0000000000000002",
              "TRNX-ID": "0000000000000001",
              "TRNX-AMT": "+000000000.00"
            },
            "absent": false
          },
          {
            "store": "XREFFILE",
            "records": []
          },
          {
            "store": "CUSTFILE",
            "records": []
          },
          {
            "store": "ACCTFILE",
            "records": []
          }
        ],
        "CBSTM03B_responses": [
          {
            "WS-M03B-DD": "TRNXFILE",
            "WS-M03B-OPER": "O",
            "WS-M03B-RC": "04"
          },
          {
            "WS-M03B-DD": "TRNXFILE",
            "WS-M03B-OPER": "R",
            "occurrence": 1,
            "WS-M03B-RC": "00",
            "WS-M03B-FLDT_from_record": 1
          },
          {
            "WS-M03B-DD": "TRNXFILE",
            "WS-M03B-OPER": "R",
            "occurrence": 2,
            "WS-M03B-RC": "10"
          },
          {
            "WS-M03B-DD": "XREFFILE",
            "WS-M03B-OPER": "O",
            "WS-M03B-RC": "04"
          },
          {
            "WS-M03B-DD": "CUSTFILE",
            "WS-M03B-OPER": "O",
            "WS-M03B-RC": "00"
          },
          {
            "WS-M03B-DD": "ACCTFILE",
            "WS-M03B-OPER": "O",
            "WS-M03B-RC": "04"
          },
          {
            "WS-M03B-DD": "XREFFILE",
            "WS-M03B-OPER": "R",
            "occurrence": 1,
            "WS-M03B-RC": "10"
          },
          {
            "WS-M03B-DD": "TRNXFILE",
            "WS-M03B-OPER": "C",
            "WS-M03B-RC": "00"
          },
          {
            "WS-M03B-DD": "XREFFILE",
            "WS-M03B-OPER": "C",
            "WS-M03B-RC": "00"
          },
          {
            "WS-M03B-DD": "CUSTFILE",
            "WS-M03B-OPER": "C",
            "WS-M03B-RC": "00"
          },
          {
            "WS-M03B-DD": "ACCTFILE",
            "WS-M03B-OPER": "C",
            "WS-M03B-RC": "00"
          }
        ]
      },
      "when": {
        "run": true,
        "parm": ""
      },
      "then": {
        "messages": [
          "Running JCL : CREASTMT Step STEP040 ",
          "DD Names from TIOT: ",
          ": LASTDD   -- null  UCB"
        ],
        "data_changes": [],
        "output_contains": {
          "CBSTM03B_call_sequence": [
            {
              "WS-M03B-DD": "TRNXFILE",
              "WS-M03B-OPER": "O",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "TRNXFILE",
              "WS-M03B-OPER": "R",
              "WS-M03B-RC_before_call": "04",
              "WS-M03B-FLDT_before_call_space_count": 1000
            },
            {
              "WS-M03B-DD": "TRNXFILE",
              "WS-M03B-OPER": "R",
              "WS-M03B-RC_before_call": "00",
              "WS-M03B-FLDT_before_call_space_count": 1000
            },
            {
              "WS-M03B-DD": "XREFFILE",
              "WS-M03B-OPER": "O",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "CUSTFILE",
              "WS-M03B-OPER": "O",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "ACCTFILE",
              "WS-M03B-OPER": "O",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "XREFFILE",
              "WS-M03B-OPER": "R",
              "WS-M03B-RC_before_call": "00",
              "WS-M03B-FLDT_before_call_space_count": 1000
            },
            {
              "WS-M03B-DD": "TRNXFILE",
              "WS-M03B-OPER": "C",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "XREFFILE",
              "WS-M03B-OPER": "C",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "CUSTFILE",
              "WS-M03B-OPER": "C",
              "WS-M03B-RC_before_call": "00"
            },
            {
              "WS-M03B-DD": "ACCTFILE",
              "WS-M03B-OPER": "C",
              "WS-M03B-RC_before_call": "00"
            }
          ],
          "STMTFILE": {
            "dataset": "AWS.M2.CARDDEMO.STATEMNT.PS",
            "record_count": 0
          },
          "HTMLFILE": {
            "dataset": "AWS.M2.CARDDEMO.STATEMNT.HTML",
            "record_count": 0
          },
          "CUSTFILE_keyed_read_count": 0,
          "ACCTFILE_keyed_read_count": 0,
          "output_files_closed": [
            "STMTFILE",
            "HTMLFILE"
          ],
          "CEE3ABD_call_count": 0
        },
        "exit": {
          "statement": "GOBACK"
        }
      },
      "evidence": [
        "app/cbl/CBSTM03A.CBL:67-83",
        "app/cbl/CBSTM03A.CBL:266-314",
        "app/cbl/CBSTM03A.CBL:316-364",
        "app/cbl/CBSTM03A.CBL:726-729",
        "app/cbl/CBSTM03A.CBL:730-816",
        "app/cbl/CBSTM03A.CBL:818-919",
        "app/cpy/COSTM01.CPY:20-36"
      ]
    }
  ]
}
```