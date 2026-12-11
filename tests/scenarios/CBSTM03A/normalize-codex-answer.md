The TIOT control-block conditions require `platform`, so those scenarios remain non-runnable. The first scenario, including its existing `platform` object, is copied unchanged as required. No files were modified.

```json
{
 "program": "CBSTM03A",
 "scenarios": [
  {
   "id": "first-entry-empty-xref",
   "purpose": "First entry replaces both outputs, inventories TIOT, loads transactions, and returns without statements when XREFFILE is empty.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": {
     "PSA_TCB_TIOT_address_chain": "valid",
     "TIOTNJOB": "CREASTMT",
     "TIOTJSTP": "STEP040 ",
     "TIOT_entries_at_20_byte_strides": [
      {
       "TIO-LEN_hex": "14",
       "TIOCDDNM": "TRNXFILE",
       "UCB-ADDR_hex": "000001",
       "END-OF-TIOT": false
      },
      {
       "TIO-LEN_hex": "14",
       "TIOCDDNM": "HTMLFILE",
       "UCB-ADDR_hex": "000000",
       "END-OF-TIOT": false
      },
      {
       "TIO-LEN_hex": "14",
       "TIOCDDNM": "LASTDD  ",
       "UCB-ADDR_hex": "000000",
       "END-OF-TIOT": true
      }
     ]
    },
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     },
     {
      "store": "STMTFILE",
      "fields": {
       "FD-STMTFILE-REC": "OLD                                                                             "
      }
     },
     {
      "store": "HTMLFILE",
      "fields": {
       "FD-HTMLFILE-REC": "OLD                                                                                                 "
      }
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
     ": TRNXFILE -- valid UCB",
     ": HTMLFILE --  null UCB",
     ": LASTDD   -- null  UCB"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 0
     },
     "HTMLFILE": {
      "record_count": 0
     },
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "CUSTFILE_keyed_read_count": 0,
     "ACCTFILE_keyed_read_count": 0,
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:59-83",
    "app/cbl/CBSTM03A.CBL:247-294",
    "app/cbl/CBSTM03A.CBL:296-364",
    "app/cbl/CBSTM03A.CBL:730-919"
   ]
  },
  {
   "id": "accept-04-on-opens-first-read-and-closes",
   "purpose": "Accept 04 on every helper open/close and the initial transaction read, as the source does; a zero TIO-LEN still produces the final valid-UCB display.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": "{\"PSA_TCB_TIOT_address_chain\":\"valid\",\"TIOTNJOB\":\"CREASTMT\",\"TIOTJSTP\":\"STEP040 \",\"TIOT_entries_at_20_byte_strides\":[{\"TIO-LEN_hex\":\"00\",\"TIOCDDNM\":\"ZERO    \",\"UCB-ADDR_hex\":\"000001\",\"END-OF-TIOT\":false}]}",
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 1,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 2,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R",
       "WS-M03B-FLDT": {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000001",
        "TRNX-AMT": "+000000000.00"
       }
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 4,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 5,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 6,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 8,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 9,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 10,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 11,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": "IGNORED"
   },
   "then": {
    "messages": [
     "Running JCL : CREASTMT Step STEP040 ",
     "DD Names from TIOT: ",
     ": ZERO     -- valid UCB"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 0
     },
     "HTMLFILE": {
      "record_count": 0
     },
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:266-291",
    "app/cbl/CBSTM03A.CBL:730-816",
    "app/cbl/CBSTM03A.CBL:818-919"
   ]
  },
  {
   "id": "literal-report",
   "purpose": "Write exact text and HTML statements with positive, negative and zero transactions, a truncated description and city, an inactive account, and no date filtering; platform TIOT values are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-DESC": "PURCHASE",
       "TRNX-AMT": "+000000012.34",
       "TRNX-ORIG-TS": "1900-01-01 00:00:00.000000"
      }
     },
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000002",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000002",
       "TRNX-DESC": "REFUND",
       "TRNX-AMT": "-000000002.34",
       "TRNX-ORIG-TS": "2099-12-31 23:59:59.999999"
"
      }
     },
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000003",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000003",
       "TRNX-DESC": "1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001",
       "CUST-FIRST-NAME": "Ada",
       "CUST-MIDDLE-NAME": "Jane",
       "CUST-LAST-NAME": "Lovelace",
       "CUST-ADDR-LINE-1": "1 Main St",
       "CUST-ADDR-LINE-2": "Suite 2",
       "CUST-ADDR-LINE-3": "New York",
       "CUST-ADDR-STATE-CD": "NY",
       "CUST-ADDR-COUNTRY-CD": "USA",
       "CUST-ADDR-ZIP": "10001",
       "CUST-FICO-CREDIT-SCORE": "007"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-ACTIVE-STATUS": "N",
       "ACCT-CURR-BAL": "-0000000123.45"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [],
    "data_changes": [
     {
      "store": "STMTFILE",
      "dataset": "AWS.M2.CARDDEMO.STATEMNT.PS",
      "operation": "WRITE",
      "record_length": 80,
      "records": [
       "*******************************START OF STATEMENT*******************************",
       "Ada Jane Lovelace                                                               ",
       "1 Main St                                                                       ",
       "Suite 2                                                                         ",
       "New NY USA 10001                                                                ",
       "--------------------------------------------------------------------------------",
       "                                 Basic Details                                  ",
       "--------------------------------------------------------------------------------",
       "Account ID         :00000000101                                                 ",
       "Current Balance    :000000123.45-                                               ",
       "FICO Score         :007                                                         ",
       "--------------------------------------------------------------------------------",
       "                              TRANSACTION SUMMARY                               ",
       "--------------------------------------------------------------------------------",
       "Tran ID         Tran Details                                         Tran Amount",
       "--------------------------------------------------------------------------------",
       "0000000000000001 PURCHASE                                         $       12.34 ",
       "0000000000000002 REFUND                                           $        2.34-",
       "0000000000000003 1234567890123456789012345678901234567890123456789$         .00 ",
       "--------------------------------------------------------------------------------",
       "Total EXP:                                                        $       10.00 ",
       "********************************END OF STATEMENT********************************"
      ]
     },
     {
      "store": "HTMLFILE",
      "dataset": "AWS.M2.CARDDEMO.STATEMNT.HTML",
      "operation": "WRITE",
      "record_length": 100,
      "records": [
       "<!DOCTYPE html>                                                                                     ",
       "<html lang=\"en\">                                                                                    ",
       "<head>                                                                                              ",
       "<meta charset=\"utf-8\">                                                                              ",
       "<title>HTML Table Layout</title>                                                                    ",
       "</head>                                                                                             ",
       "<body style=\"margin:0px;\">                                                                          ",
       "<table  align=\"center\" frame=\"box\" style=\"width:70%; font:12px Segoe UI,sans-serif;\">               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#1d1d96b3;\">                                ",
       "<h3>Statement for Account Number: 00000000101         </h3>                                         ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#FFAF33;\">                                  ",
       "<p style=\"font-size:16px\">Bank of XYZ</p>                                                           ",
       "<p>410 Terry Ave N</p>                                                                              ",
       "<p>Seattle WA 99999</p>                                                                             ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#f2f2f2;\">                                  ",
       "<p style=\"font-size:16px\">Ada Jane Lovelace  </p>                                                   ",
       "<p>1 Main St  </p>                                                                                  ",
       "<p>Suite 2  </p>                                                                                    ",
       "<p>New NY USA 10001  </p>                                                                           ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#33FFD1; text-align:center;\">               ",
       "<p style=\"font-size:16px\">Basic Details</p>                                                         ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#f2f2f2;\">                                  ",
       "<p>Account ID         : 00000000101         </p>                                                    ",
       "<p>Current Balance    : 000000123.45-</p>                                                           ",
       "<p>FICO Score         : 007                 </p>                                                    ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#33FFD1; text-align:center;\">               ",
       "<p style=\"font-size:16px\">Transaction Summary</p>                                                   ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td style=\"width:25%; padding:0px 5px; background-color:#33FF5E; text-align:left;\">                 ",
       "<p style=\"font-size:16px\">Tran ID</p>                                                               ",
       "</td>                                                                                               ",
       "<td style=\"width:55%; padding:0px 5px; background-color:#33FF5E; text-align:left;\">                 ",
       "<p style=\"font-size:16px\">Tran Details</p>                                                          ",
       "</td>                                                                                               ",
       "<td style=\"width:20%; padding:0px 5px; background-color:#33FF5E; text-align:right;\">                ",
       "<p style=\"font-size:16px\">Amount</p>                                                                ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>0000000000000001</p>                                                                             ",
       "</td>                                                                                               ",
       "<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>PURCHASE                                         </p>                                            ",
       "</td>                                                                                               ",
       "<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\">                ",
       "<p>       12.34 </p>                                                                                ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>0000000000000002</p>                                                                             ",
       "</td>                                                                                               ",
       "<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>REFUND                                           </p>                                            ",
       "</td>                                                                                               ",
       "<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\">                ",
       "<p>        2.34-</p>                                                                                ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>0000000000000003</p>                                                                             ",
       "</td>                                                                                               ",
       "<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2; text-align:left;\">                 ",
       "<p>1234567890123456789012345678901234567890123456789</p>                                            ",
       "</td>                                                                                               ",
       "<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\">                ",
       "<p>         .00 </p>                                                                                ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "<tr>                                                                                                ",
       "<td colspan=\"3\" style=\"padding:0px 5px;background-color:#1d1d96b3;\">                                ",
       "<h3>End of Statement</h3>                                                                           ",
       "</td>                                                                                               ",
       "</tr>                                                                                               ",
       "</table>                                                                                            ",
       "</body>                                                                                             ",
       "</html>                                                                                             "
      ]
     }
    ],
    "output_contains": {
     "STMTFILE_record_count": 22,
     "HTMLFILE_record_count": 97,
     "HTMLFILE_total_amount_record_count": 0,
     "CBSTM03B_keyed_reads": [
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "K",
       "WS-M03B-RC_before_call": "00",
       "WS-M03B-KEY": "000000001                ",
       "WS-M03B-KEY-LN": "+0009",
       "WS-M03B-FLDT_before_call_space_count": 1000
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "K",
       "WS-M03B-RC_before_call": "00",
       "WS-M03B-KEY": "00000000101              ",
       "WS-M03B-KEY-LN": "+0011",
       "WS-M03B-FLDT_before_call_space_count": 1000
      }
     ],
     "input_record_update_count": 0,
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:85-223",
    "app/cbl/CBSTM03A.CBL:316-339",
    "app/cbl/CBSTM03A.CBL:368-723",
    "app/cbl/CBSTM03A.CBL:818-852",
    "app/cpy/COSTM01.CPY:20-36",
    "app/cpy/CUSTREC.cpy:4-23",
    "app/cpy/CVACT01Y.cpy:4-17",
    "app/cpy/CVACT03Y.cpy:4-8"
   ]
  },
  {
   "id": "card-matches-gaps-and-per-card-total-reset",
   "purpose": "Create a statement for every XREFFILE card, including cards below, between and above transaction groups; repeat an account header and reset totals per card, as the source does. Platform TIOT values are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-DESC": "FIRST",
       "TRNX-AMT": "+000000001.00"
      }
     },
     {
      "store": "TRNXFILE",
      "key": "00000000000000040000000000000002",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000004",
       "TRNX-ID": "0000000000000002",
       "TRNX-DESC": "SECOND",
       "TRNX-AMT": "-000000002.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000001",
      "fields": {
       "XREF-CARD-NUM": "0000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000003",
      "fields": {
       "XREF-CARD-NUM": "0000000000000003",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000004",
      "fields": {
       "XREF-CARD-NUM": "0000000000000004",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000005",
      "fields": {
       "XREF-CARD-NUM": "0000000000000005",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001",
       "CUST-FIRST-NAME": "Ada",
       "CUST-MIDDLE-NAME": "Jane",
       "CUST-LAST-NAME": "Lovelace",
       "CUST-ADDR-LINE-1": "1 Main St",
       "CUST-ADDR-LINE-2": "Suite 2",
       "CUST-ADDR-LINE-3": "New York",
       "CUST-ADDR-STATE-CD": "NY",
       "CUST-ADDR-COUNTRY-CD": "USA",
       "CUST-ADDR-ZIP": "10001",
       "CUST-FICO-CREDIT-SCORE": "007"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-CURR-BAL": "-0000000123.45"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 97,
      "statement_record_counts": [
       19,
       20,
       19,
       20,
       19
      ],
      "records_at": {
       "18": "Total EXP:                                                        $         .00 ",
       "36": "0000000000000001 FIRST                                            $        1.00 ",
       "38": "Total EXP:                                                        $        1.00 ",
       "57": "Total EXP:                                                        $         .00 ",
       "75": "0000000000000002 SECOND                                           $        2.00-",
       "77": "Total EXP:                                                        $        2.00-",
       "96": "Total EXP:                                                        $         .00 "
      },
      "ST-ACCT-ID_for_each_statement": [
       "00000000101         ",
       "00000000101         ",
       "00000000101         ",
       "00000000101         ",
       "00000000101         "
      ]
     },
     "HTMLFILE": {
      "record_count": 342,
      "document_record_counts": [
       64,
       75,
       64,
       75,
       64
      ],
      "transaction_counts_by_document": [
       0,
       1,
       0,
       1,
       0
      ],
      "records_at": {
       "123": "<p>0000000000000001</p>                                                                             ",
       "126": "<p>FIRST                                            </p>                                            ",
       "129": "<p>        1.00 </p>                                                                                ",
       "262": "<p>0000000000000002</p>                                                                             ",
       "265": "<p>SECOND                                           </p>                                            ",
       "268": "<p>        2.00-</p>                                                                                "
      },
      "total_amount_record_count": 0
     },
     "CUSTFILE_keyed_read_count": 5,
     "ACCTFILE_keyed_read_count": 5,
     "input_record_update_count": 0,
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:316-339",
    "app/cbl/CBSTM03A.CBL:368-454",
    "app/cbl/CBSTM03A.CBL:458-723",
    "app/cbl/CBSTM03A.CBL:818-852",
    "app/cpy/CVACT03Y.cpy:4-8"
   ]
  },
  {
   "id": "string-delimiters-and-balance-digit-loss",
   "purpose": "Preserve source quirks: blank middle names truncate HTML names, double spaces truncate HTML addresses, asterisks truncate HTML transaction fields, markup is unescaped, and the balance loses its highest digit. Platform TIOT values are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "0000000000000002ID*<&12345678901",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "ID*<&12345678901",
       "TRNX-DESC": "A<&*B",
       "TRNX-AMT": "-000000002.34"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001",
       "CUST-FIRST-NAME": "Mary Ann",
       "CUST-MIDDLE-NAME": "",
       "CUST-LAST-NAME": "O<&Neil",
       "CUST-ADDR-LINE-1": "A  B<&",
       "CUST-ADDR-LINE-2": "",
       "CUST-ADDR-LINE-3": "Los Angeles",
       "CUST-ADDR-STATE-CD": "CA",
       "CUST-ADDR-COUNTRY-CD": "USA",
       "CUST-ADDR-ZIP": "90001",
       "CUST-FICO-CREDIT-SCORE": "007"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-CURR-BAL": "+1234567890.12"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 20,
      "fields_by_record": [
       {
        "record": 2,
        "ST-NAME": "Mary  O<&Neil                                                              "
       },
       {
        "record": 3,
        "ST-ADD1": "A  B<&                                            "
       },
       {
        "record": 4,
        "ST-ADD2": "                                                  "
       },
       {
        "record": 5,
        "ST-ADD3": "Los CA USA 90001                                                                "
       },
       {
        "record": 9,
        "ST-ACCT-ID": "00000000101         "
       },
       {
        "record": 10,
        "ST-CURR-BAL": "234567890.12 "
       },
       {
        "record": 11,
        "ST-FICO-SCORE": "007                 "
       },
       {
        "record": 17,
        "ST-TRANID": "ID*<&12345678901",
        "ST-TRANDT": "A<&*B                                            ",
        "ST-TRANAMT": "        2.34-"
       },
       {
        "record": 19,
        "ST-TOTAL-TRAMT": "        2.34-"
       }
      ]
     },
     "HTMLFILE": {
      "record_count": 75,
      "records_at": {
       "23": "<p style=\"font-size:16px\">Mary  </p>                                                                ",
       "24": "<p>A  </p>                                                                                          ",
       "25": "<p>  </p>                                                                                           ",
       "26": "<p>Los CA USA 90001  </p>                                                                           ",
       "37": "<p>Current Balance    : 234567890.12 </p>                                                           ",
       "59": "<p>ID</p>                                                                                           ",
       "62": "<p>A<&</p>                                                                                          ",
       "65": "<p>        2.34-</p>                                                                                "
      },
      "total_amount_record_count": 0
     },
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:90-142",
    "app/cbl/CBSTM03A.CBL:217-223",
    "app/cbl/CBSTM03A.CBL:458-485",
    "app/cbl/CBSTM03A.CBL:558-633",
    "app/cbl/CBSTM03A.CBL:675-721",
    "app/cpy/CUSTREC.cpy:6-14",
    "app/cpy/CVACT01Y.cpy:7"
   ]
  },
  {
   "id": "name-overflow-and-html-name-width",
   "purpose": "Truncate the constructed name to ST-NAME's 75 characters and then to L23-NAME's 50 characters, as the source does; platform TIOT values are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000001",
      "fields": {
       "XREF-CARD-NUM": "0000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001",
       "CUST-FIRST-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXY",
       "CUST-MIDDLE-NAME": "abcdefghijklmnopqrstuvwxy",
       "CUST-LAST-NAME": "0123456789012345678901234"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-CURR-BAL": "+0000000000.00"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 19,
      "fields_by_record": [
       {
        "record": 2,
        "ST-NAME": "ABCDEFGHIJKLMNOPQRSTUVWXY abcdefghijklmnopqrstuvwxy 01234567890123456789012"
       },
       {
        "record": 3,
        "ST-ADD1": "                                                  "
       },
       {
        "record": 4,
        "ST-ADD2": "                                                  "
       },
       {
        "record": 5,
        "ST-ADD3": "                                                                                "
       },
       {
        "record": 9,
        "ST-ACCT-ID": "00000000101         "
       },
       {
        "record": 10,
        "ST-CURR-BAL": "000000000.00 "
       },
       {
        "record": 11,
        "ST-FICO-SCORE": "000                 "
       },
       {
        "record": 18,
        "ST-TOTAL-TRAMT": "         .00 "
       }
      ],
      "transaction_record_count": 0
     },
     "HTMLFILE": {
      "record_count": 64,
      "records_at": {
       "23": "<p style=\"font-size:16px\">ABCDEFGHIJKLMNOPQRSTUVWXY abcdefghijklmnopqrstuvwx  </p>                  ",
       "24": "<p>  </p>                                                                                           ",
       "25": "<p>  </p>                                                                                           ",
       "26": "<p>  </p>                                                                                           ",
       "37": "<p>Current Balance    : 000000000.00 </p>                                                           ",
       "38": "<p>FICO Score         : 000                 </p>                                                    "
      },
      "transaction_record_count": 0
     },
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:90-119",
    "app/cbl/CBSTM03A.CBL:217-220",
    "app/cbl/CBSTM03A.CBL:458-485",
    "app/cbl/CBSTM03A.CBL:558-592",
    "app/cpy/CUSTREC.cpy:6-8"
   ]
  },
  {
   "id": "ten-transactions-and-total-overflow",
   "purpose": "Include all ten allowed transactions and discard high-order total digits on overflow without a size-error handler, as the source does; platform TIOT values are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "records": [
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000001",
        "TRNX-AMT": "+999999999.99"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000002",
        "TRNX-AMT": "+000000000.02"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000003",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000004",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000005",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000006",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000007",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000008",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000009",
        "TRNX-AMT": "+000000000.00"
       },
       {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000010",
        "TRNX-AMT": "+000000000.00"
       }
      ]
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-CURR-BAL": "+0000000000.00"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [],
    "output_contains": {
     "STMTFILE": {
      "record_count": 29,
      "fields_by_record": [
       {
        "record": 2,
        "ST-NAME": "                                                                           "
       },
       {
        "record": 3,
        "ST-ADD1": "                                                  "
       },
       {
        "record": 4,
        "ST-ADD2": "                                                  "
       },
       {
        "record": 5,
        "ST-ADD3": "                                                                                "
       },
       {
        "record": 9,
        "ST-ACCT-ID": "00000000101         "
       },
       {
        "record": 10,
        "ST-CURR-BAL": "000000000.00 "
       },
       {
        "record": 11,
        "ST-FICO-SCORE": "000                 "
       },
       {
        "record": 17,
        "ST-TRANID": "0000000000000001",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "999999999.99 "
       },
       {
        "record": 18,
        "ST-TRANID": "0000000000000002",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .02 "
       },
       {
        "record": 19,
        "ST-TRANID": "0000000000000003",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 20,
        "ST-TRANID": "0000000000000004",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 21,
        "ST-TRANID": "0000000000000005",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 22,
        "ST-TRANID": "0000000000000006",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 23,
        "ST-TRANID": "0000000000000007",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 24,
        "ST-TRANID": "0000000000000008",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 25,
        "ST-TRANID": "0000000000000009",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 26,
        "ST-TRANID": "0000000000000010",
        "ST-TRANDT": "                                                 ",
        "ST-TRANAMT": "         .00 "
       },
       {
        "record": 28,
        "ST-TOTAL-TRAMT": "         .01 "
       }
      ]
     },
     "HTMLFILE": {
      "record_count": 174,
      "transaction_count": 10,
      "records_at": {
       "23": "<p style=\"font-size:16px\">  </p>                                                                    ",
       "65": "<p>999999999.99 </p>                                                                                ",
       "76": "<p>         .02 </p>                                                                                ",
       "158": "<p>0000000000000010</p>                                                                             ",
       "161": "<p>                                                 </p>                                            ",
       "164": "<p>         .00 </p>                                                                                "
      },
      "total_amount_record_count": 0
     },
     "TRNXFILE_sequential_read_count": 11,
     "output_files_closed": [
      "STMTFILE",
      "HTMLFILE"
     ]
    },
    "exit": {
     "statement": "GOBACK"
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:64-68",
    "app/cbl/CBSTM03A.CBL:225-233",
    "app/cbl/CBSTM03A.CBL:325-326",
    "app/cbl/CBSTM03A.CBL:416-437",
    "app/cbl/CBSTM03A.CBL:675-721",
    "app/cbl/CBSTM03A.CBL:818-852",
    "app/cpy/COSTM01.CPY:29"
   ]
  },
  {
   "id": "empty-transaction-file-abends",
   "purpose": "Treat first-read EOF as ERROR READING TRNXFILE, as the source does; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "records": []
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING TRNXFILE",
     "RETURN CODE: 10",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      }
     ],
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:293-294",
    "app/cbl/CBSTM03A.CBL:730-754",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "transaction-open-fails",
   "purpose": "Abort on a TRNXFILE open failure; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 1,
      "response": "35",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR OPENING TRNXFILE",
     "RETURN CODE: 35",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      }
     ],
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:293-301",
    "app/cbl/CBSTM03A.CBL:730-742",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "xref-open-fails-after-transaction-load",
   "purpose": "Abort on XREFFILE open failure after loading transactions; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 4,
      "response": "35",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR OPENING XREFFILE",
     "RETURN CODE: 35",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      }
     ],
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:302-304",
    "app/cbl/CBSTM03A.CBL:765-780",
    "app/cbl/CBSTM03A.CBL:849-852",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "customer-open-fails",
   "purpose": "Abort on CUSTFILE open failure before opening ACCTFILE or reading XREFFILE; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "CUSTFILE",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 5,
      "response": "35",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "O"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR OPENING CUSTFILE",
     "RETURN CODE: 35",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "CUSTFILE",
      "WS-M03B-OPER": "O"
     },
     "ACCTFILE_OPEN_call_count": 0,
     "XREFFILE_READ_call_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:305-307",
    "app/cbl/CBSTM03A.CBL:779-798",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "account-open-fails",
   "purpose": "Abort on ACCTFILE open failure before reading XREFFILE; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "ACCTFILE",
      "absent": true
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 6,
      "response": "35",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "O"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR OPENING ACCTFILE",
     "RETURN CODE: 35",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "ACCTFILE",
      "WS-M03B-OPER": "O"
     },
     "XREFFILE_READ_call_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:308-310",
    "app/cbl/CBSTM03A.CBL:801-815",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "later-transaction-read-rejects-04",
   "purpose": "Reject 04 on a later transaction read even though the first read accepts it, as the source does; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 3,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING TRNXFILE",
     "RETURN CODE: 04",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      },
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      }
     ],
     "XREFFILE_OPEN_call_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:744-754",
    "app/cbl/CBSTM03A.CBL:818-846",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "xref-read-error-after-completed-statement",
   "purpose": "Reject XREFFILE read 04 after writing an earlier statement; previously issued WRITEs remain observable, while persistence after LE failure is platform-defined and omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000001",
      "fields": {
       "XREF-CARD-NUM": "0000000000000001",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101"
      }
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 10,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "R"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING XREFFILE",
     "RETURN CODE: 04",
     "ABENDING PROGRAM"
    ],
    "output_contains": {
     "STMTFILE": {
      "WRITE_count": 19,
      "fields_by_record": [
       {
        "record": 2,
        "ST-NAME": "                                                                           "
       },
       {
        "record": 3,
        "ST-ADD1": "                                                  "
       },
       {
        "record": 4,
        "ST-ADD2": "                                                  "
       },
       {
        "record": 5,
        "ST-ADD3": "                                                                                "
       },
       {
        "record": 9,
        "ST-ACCT-ID": "00000000101         "
       },
       {
        "record": 10,
        "ST-CURR-BAL": "000000000.00 "
       },
       {
        "record": 11,
        "ST-FICO-SCORE": "000                 "
       },
       {
        "record": 18,
        "ST-TOTAL-TRAMT": "         .00 "
       }
      ]
     },
     "HTMLFILE": {
      "WRITE_count": 64,
      "records_at": {
       "23": "<p style=\"font-size:16px\">  </p>                                                                    ",
       "24": "<p>  </p>                                                                                           ",
       "25": "<p>  </p>                                                                                           ",
       "26": "<p>  </p>                                                                                           ",
       "37": "<p>Current Balance    : 000000000.00 </p>                                                           ",
       "38": "<p>FICO Score         : 000                 </p>                                                    "
      }
     },
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "XREFFILE",
      "WS-M03B-OPER": "R"
     },
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:316-329",
    "app/cbl/CBSTM03A.CBL:345-364",
    "app/cbl/CBSTM03A.CBL:416-454",
    "app/cbl/CBSTM03A.CBL:458-669",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "customer-not-found",
   "purpose": "Missing customer is fatal rather than skipped; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "absent": true
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING CUSTFILE",
     "RETURN CODE: 23",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "CUSTFILE",
      "WS-M03B-OPER": "K",
      "WS-M03B-KEY": "000000001                ",
      "WS-M03B-KEY-LN": "+0009",
      "WS-M03B-RC_before_call": "00",
      "WS-M03B-FLDT_before_call_space_count": 1000
     },
     "ACCTFILE_keyed_read_count": 0,
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:319-326",
    "app/cbl/CBSTM03A.CBL:368-388",
    "app/cbl/CBSTM03A.CBL:921-923",
    "app/cbl/CBSTM03B.CBL:188-201",
    "app/cpy/CVACT03Y.cpy:6"
   ]
  },
  {
   "id": "customer-read-rejects-04",
   "purpose": "Reject customer read 04 even when returned customer data is available; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001",
       "CUST-FIRST-NAME": "AVAILABLE"
      }
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 8,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "K",
       "WS-M03B-FLDT": {
        "CUST-ID": "000000001",
        "CUST-FIRST-NAME": "AVAILABLE"
       }
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING CUSTFILE",
     "RETURN CODE: 04",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "CUSTFILE",
      "WS-M03B-OPER": "K",
      "WS-M03B-KEY": "000000001                ",
      "WS-M03B-KEY-LN": "+0009"
     },
     "ACCTFILE_keyed_read_count": 0,
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:368-388",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "account-not-found",
   "purpose": "Missing account is fatal after successful customer lookup; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "absent": true
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING ACCTFILE",
     "RETURN CODE: 23",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "CUSTFILE_keyed_read_count": 1,
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "ACCTFILE",
      "WS-M03B-OPER": "K",
      "WS-M03B-KEY": "00000000101              ",
      "WS-M03B-KEY-LN": "+0011",
      "WS-M03B-RC_before_call": "00",
      "WS-M03B-FLDT_before_call_space_count": 1000
     },
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:319-326",
    "app/cbl/CBSTM03A.CBL:392-412",
    "app/cbl/CBSTM03A.CBL:921-923",
    "app/cbl/CBSTM03B.CBL:213-226",
    "app/cpy/CVACT03Y.cpy:7"
   ]
  },
  {
   "id": "account-read-rejects-04",
   "purpose": "Reject account read 04 even when returned account data is available; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "key": "0000000000000002",
      "fields": {
       "XREF-CARD-NUM": "0000000000000002",
       "XREF-CUST-ID": "000000001",
       "XREF-ACCT-ID": "00000000101"
      }
     },
     {
      "store": "CUSTFILE",
      "key": "000000001",
      "fields": {
       "CUST-ID": "000000001"
      }
     },
     {
      "store": "ACCTFILE",
      "key": "00000000101",
      "fields": {
       "ACCT-ID": "00000000101",
       "ACCT-CURR-BAL": "+0000000001.00"
      }
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 9,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "K",
       "WS-M03B-FLDT": {
        "ACCT-ID": "00000000101",
        "ACCT-CURR-BAL": "+0000000001.00"
       }
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR READING ACCTFILE",
     "RETURN CODE: 04",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "last_CBSTM03B_call": {
      "WS-M03B-DD": "ACCTFILE",
      "WS-M03B-OPER": "K",
      "WS-M03B-KEY": "00000000101              ",
      "WS-M03B-KEY-LN": "+0011"
     },
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_count": 0,
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:392-412",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "transaction-close-fails",
   "purpose": "Stop cleanup at a TRNXFILE close failure; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 8,
      "response": "30",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR CLOSING TRNXFILE",
     "RETURN CODE: 30",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:331-339",
    "app/cbl/CBSTM03A.CBL:856-870",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "xref-close-fails",
   "purpose": "Close TRNXFILE, then stop cleanup at an XREFFILE close failure; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 9,
      "response": "30",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR CLOSING XREFFILE",
     "RETURN CODE: 30",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:331-339",
    "app/cbl/CBSTM03A.CBL:873-887",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "customer-close-fails",
   "purpose": "Close TRNXFILE and XREFFILE, then stop cleanup at a CUSTFILE close failure; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 10,
      "response": "30",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR CLOSING CUSTFILE",
     "RETURN CODE: 30",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:331-339",
    "app/cbl/CBSTM03A.CBL:889-903",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "account-close-fails",
   "purpose": "Stop at the final helper close failure before explicitly closing either output; platform TIOT displays and LE abend details are omitted.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "data": [
     {
      "store": "TRNXFILE",
      "key": "00000000000000020000000000000001",
      "fields": {
       "TRNX-CARD-NUM": "0000000000000002",
       "TRNX-ID": "0000000000000001",
       "TRNX-AMT": "+000000000.00"
      }
     },
     {
      "store": "XREFFILE",
      "records": []
     }
    ],
    "responses": [
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 11,
      "response": "30",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     }
    ]
   },
   "when": {
    "run": true,
    "parm": ""
   },
   "then": {
    "messages": [
     "ERROR CLOSING ACCTFILE",
     "RETURN CODE: 30",
     "ABENDING PROGRAM"
    ],
    "data_changes": [],
    "output_contains": {
     "STMTFILE_WRITE_count": 0,
     "HTMLFILE_WRITE_count": 0,
     "CBSTM03B_CLOSE_call_sequence": [
      {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      },
      {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     ],
     "explicit_output_CLOSE_count": 0
    },
    "exit": {
     "call": "CEE3ABD",
     "arguments": []
    }
   },
   "evidence": [
    "app/cbl/CBSTM03A.CBL:331-339",
    "app/cbl/CBSTM03A.CBL:905-919",
    "app/cbl/CBSTM03A.CBL:921-923"
   ]
  },
  {
   "id": "altered-open-dispatch-with-mixed-success-codes",
   "purpose": "Retarget 8100-FILE-OPEN for all four input files, as the source does; omit helper argument fields that CBSTM03A does not initialize and platform completion codes.",
   "label": "not verified by execution",
   "given": {
    "commarea": null,
    "platform": "{\"PSA_TCB_TIOT_address_chain\":\"valid\",\"TIOTNJOB\":\"CREASTMT\",\"TIOTJSTP\":\"STEP040 \",\"TIOT_entries_at_20_byte_strides\":[{\"TIO-LEN_hex\":\"00\",\"TIOCDDNM\":\"LASTDD  \",\"UCB-ADDR_hex\":\"000000\",\"END-OF-TIOT\":true}]}",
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
    "responses": [
     {
      "command": "OPEN",
      "resource": "STMTFILE",
      "occurrence": 1,
      "response": "00"
     },
     {
      "command": "OPEN",
      "resource": "HTMLFILE",
      "occurrence": 1,
      "response": "00"
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 1,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 2,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R",
       "WS-M03B-FLDT": {
        "TRNX-CARD-NUM": "0000000000000002",
        "TRNX-ID": "0000000000000001",
        "TRNX-AMT": "+000000000.00"
       }
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 3,
      "response": "10",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "R"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 4,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 5,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 6,
      "response": "04",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "O"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 7,
      "response": "10",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "R"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 8,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "TRNXFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 9,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "XREFFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 10,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "CUSTFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CALL",
      "resource": "CBSTM03B",
      "occurrence": 11,
      "response": "00",
      "detail": {
       "WS-M03B-DD": "ACCTFILE",
       "WS-M03B-OPER": "C"
      }
     },
     {
      "command": "CLOSE",
      "resource": "STMTFILE",
      "occurrence": 1,
      "response": "00"
     },
     {
      "command": "CLOSE",
      "resource": "HTMLFILE",
      "occurrence": 1,
      "response": "00"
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
   ],
   "asked_in": "coverage round: tests/coverage-round/scenarios/CBSTM03A/ (prompt, answer, log)"
  }
 ]
}
```