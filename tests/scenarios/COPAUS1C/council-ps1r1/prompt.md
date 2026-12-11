# Five PF5 scenarios of COPAUS1C: restate `then.transfer` (decision PS1R1, part 2)

You are in a read-only copy of a repository that migrates AWS CardDemo (COBOL) to Java. Do not modify anything.
You wrote the scenarios of `tests/scenarios/COPAUS1C/scenarios.json` (your answer: `tests/scenarios/COPAUS1C/codex-answer.md`).
The translation of COPAUS1C (issue #54) stopped on five of them, and the review of the stop (row PS1R1 of
`decision-log.md`, `issues/reviews/prog-COPAUS1C.md`) found that they state something the harness reads otherwise
than you meant. You are asked to restate them, because the expected values are yours, not the reviewer's.

## The facts

- PF5 performs MARK-AUTH-FRAUD, which issues `EXEC CICS LINK PROGRAM(WS-PGM-AUTH-FRAUD) COMMAREA(WS-FRAUD-DATA)
  NOHANDLE` (`legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:248-252`). A LINK returns to the caller: the
  task goes on (`:253-265`, SEND-AUTHVIEW-SCREEN) and ends with `EXEC CICS RETURN TRANSID(WS-CICS-TRANID)
  COMMAREA(CARDDEMO-COMMAREA)` (`:202-205`), WS-CICS-TRANID being 'CPVD'.
- The five scenarios below state `then.transfer` as `{"kind": "LINK", "program": "COPAUS2C", ...}` and the RETURN
  under `then.exit`. Your answer says so (`codex-answer.md:3`: "PF5's single `transfer` object describes its LINK;
  `exit` describes the subsequent RETURN").
- The harness reads `then.transfer` otherwise. The reply of a task (`destination/shared-core/src/main/java/org/carddemo/sharedcore/program/Reply.java`)
  carries one transfer, "how control left the program": XCTL, RETURN (with or without a transaction), START. The
  harness compares its kind, program and transaction (`then.transfer` keys `kind`, `program`, `transid`); other keys
  of `transfer` are listed as not compared. `then.exit` is compared only for an abend or a RETURN-CODE; its `transid`
  is not compared. The region that runs the tasks abends a reply that ends with LINK (ASRA): a LINK is never how
  control leaves a task. So a faithful translation fails these scenarios with "transfer: LINK expected, got RETURN".
- How the LINK is judged instead (rule written by PS1R1, part 3): each of these scenarios forces the answer of the
  LINK in `given.responses` (`{"command": "LINK", "resource": "COPAUS2C", "response": ...}`). The harness fails a
  scenario whose forced answer the program never asks for, so a translation that does not LINK fails. A forced LINK
  answer is **not performed**: COPAUS2C is not run, and nothing it would write (table AUTHFRDS) changes. With
  `NORMAL`, the fields named in `detail.commarea` are set over the area the caller passed (WS-FRAUD-DATA), and the
  caller reads that area back; any other response only sets EIBRESP. An item `{"command": "LINK", "store":
  "COPAUS2C", "count": 1}` in `then.output_contains` is also compared, against the commands the program announced.
- The area the caller passes to the LINK (what you state under `then.transfer.commarea`) is not observable by any
  contract: the hook sees the verb and the resource only. It was never compared.
- Keys of `then` the format names: `screen`, `transfer`, `commarea`, `data_changes`, `messages`, `exit`,
  `output_contains`. Any other key is kept and listed as not compared.

## The source lines

```cobol
93:        01 WS-FRAUD-DATA.
94:           02 WS-FRD-ACCT-ID                PIC 9(11).
95:           02 WS-FRD-CUST-ID                PIC 9(9).
96:           02 WS-FRAUD-AUTH-RECORD          PIC X(200).
97:           02 WS-FRAUD-STATUS-RECORD.
98:              05 WS-FRD-ACTION              PIC X(01).
99:                 88 WS-REPORT-FRAUD         VALUE 'F'.
100:                 88 WS-REMOVE-FRAUD         VALUE 'R'.
101:              05 WS-FRD-UPDATE-STATUS       PIC X(01).
102:                 88 WS-FRD-UPDT-SUCCESS     VALUE 'S'.
103:                 88 WS-FRD-UPDT-FAILED      VALUE 'F'.
104:              05 WS-FRD-ACT-MSG             PIC X(50).
...
165:            IF EIBCALEN = 0
166:                INITIALIZE CARDDEMO-COMMAREA
167:
168:                MOVE WS-PGM-AUTH-SMRY        TO CDEMO-TO-PROGRAM
169:                PERFORM RETURN-TO-PREV-SCREEN
170:            ELSE
171:                MOVE DFHCOMMAREA(1:EIBCALEN) TO CARDDEMO-COMMAREA
172:                MOVE SPACES                  TO CDEMO-CPVD-FRAUD-DATA
173:                IF NOT CDEMO-PGM-REENTER
174:                    SET CDEMO-PGM-REENTER    TO TRUE
175:                    PERFORM PROCESS-ENTER-KEY
176:
177:                    PERFORM SEND-AUTHVIEW-SCREEN
178:                ELSE
179:                    PERFORM RECEIVE-AUTHVIEW-SCREEN
180:                    EVALUATE EIBAID
181:                        WHEN DFHENTER
182:                            PERFORM PROCESS-ENTER-KEY
183:                            PERFORM SEND-AUTHVIEW-SCREEN
184:                        WHEN DFHPF3
185:                            MOVE WS-PGM-AUTH-SMRY     TO CDEMO-TO-PROGRAM
186:                            PERFORM RETURN-TO-PREV-SCREEN
187:                        WHEN DFHPF5
188:                            PERFORM MARK-AUTH-FRAUD
189:                            PERFORM SEND-AUTHVIEW-SCREEN
190:                        WHEN DFHPF8
191:                            PERFORM PROCESS-PF8-KEY
192:                            PERFORM SEND-AUTHVIEW-SCREEN
193:                        WHEN OTHER
194:                            PERFORM PROCESS-ENTER-KEY
195:
196:                            MOVE CCDA-MSG-INVALID-KEY TO WS-MESSAGE
197:                            PERFORM SEND-AUTHVIEW-SCREEN
198:                    END-EVALUATE
199:                END-IF
200:            END-IF
201:
202:            EXEC CICS RETURN
203:                      TRANSID (WS-CICS-TRANID)
204:                      COMMAREA (CARDDEMO-COMMAREA)
205:            END-EXEC
...
236:            IF PA-FRAUD-CONFIRMED
237:               SET PA-FRAUD-REMOVED          TO TRUE
238:               SET WS-REMOVE-FRAUD           TO TRUE
239:            ELSE
240:               SET PA-FRAUD-CONFIRMED        TO TRUE
241:               SET WS-REPORT-FRAUD           TO TRUE
242:            END-IF
243:
244:            MOVE PENDING-AUTH-DETAILS        TO WS-FRAUD-AUTH-RECORD
245:            MOVE CDEMO-ACCT-ID               TO WS-FRD-ACCT-ID
246:            MOVE CDEMO-CUST-ID               TO WS-FRD-CUST-ID
247:
248:            EXEC CICS LINK
249:                 PROGRAM(WS-PGM-AUTH-FRAUD)
250:                 COMMAREA(WS-FRAUD-DATA)
251:                 NOHANDLE
252:            END-EXEC
253:            IF EIBRESP = DFHRESP(NORMAL)
254:               IF WS-FRD-UPDT-SUCCESS
255:                  PERFORM UPDATE-AUTH-DETAILS
256:               ELSE
257:                  MOVE WS-FRD-ACT-MSG     TO WS-MESSAGE
258:                  PERFORM ROLL-BACK
259:               END-IF
260:            ELSE
261:               PERFORM ROLL-BACK
262:            END-IF
...
520:        UPDATE-AUTH-DETAILS.
521:
522:            MOVE WS-FRAUD-AUTH-RECORD           TO PENDING-AUTH-DETAILS
523:            DISPLAY 'RPT DT: ' PA-FRAUD-RPT-DATE
524:
525:            EXEC DLI REPL USING PCB(PAUT-PCB-NUM)
526:                 SEGMENT (PAUTDTL1)
527:                 FROM (PENDING-AUTH-DETAILS)
528:            END-EXEC
529:
530:            MOVE DIBSTAT                        TO IMS-RETURN-CODE
531:            EVALUATE TRUE
532:                WHEN STATUS-OK
533:                   PERFORM TAKE-SYNCPOINT
534:                   IF PA-FRAUD-REMOVED
535:                      MOVE 'AUTH FRAUD REMOVED...'   TO WS-MESSAGE
536:                   ELSE
537:                      MOVE 'AUTH MARKED FRAUD...'    TO WS-MESSAGE
538:                   END-IF
539:                WHEN OTHER
540:                   PERFORM ROLL-BACK
541:
542:                   MOVE 'Y'     TO WS-ERR-FLG
543:
544:                   STRING
545:                   ' System error while FRAUD Tagging, ROLLBACK||'
546:                   IMS-RETURN-CODE
547:                   DELIMITED BY SIZE
548:                   INTO WS-MESSAGE
549:                   END-STRING
550:                   PERFORM SEND-AUTHVIEW-SCREEN
...
557:        TAKE-SYNCPOINT.
558:            EXEC CICS SYNCPOINT
559:            END-EXEC
560:            .
561:
562:       *****************************************************************
563:       * ROLLBACK THE DB CHANGES                                       *
564:       *****************************************************************
565:        ROLL-BACK.
566:            EXEC CICS
567:               SYNCPOINT ROLLBACK
568:            END-EXEC
569:            .
```

## The five scenarios as they are

```json
[
 {
  "id": "pf5-report-fraud-commits-returned-record",
  "purpose": "Pass action F and the toggled record; replace the entire child with the returned record and commit. Incoming LINK status/message bytes are uninitialized and omitted.",
  "label": "not verified by execution",
  "given": {
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-ACCT-ID": "00000000001",
    "CDEMO-CUST-ID": "000000123",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    }
   },
   "data": [
    {
     "store": "IMS",
     "segment": "PAUTSUM0",
     "key": {
      "ACCNTID": "00000000001"
     },
     "fields": {
      "PA-CUST-ID": "999999999"
     },
     "absent": false
    },
    {
     "store": "IMS",
     "segment": "PAUTDTL1",
     "key": {
      "ACCNTID": "00000000001",
      "PAUT9CTS": {
       "hex": "07766C000123456C"
      }
     },
     "fields": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4300",
      "PA-FRAUD-RPT-DATE": "20220101"
     },
     "absent": false
    }
   ],
   "responses": [
    {
     "command": "LINK",
     "resource": "COPAUS2C",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "commarea": {
       "WS-FRD-UPDATE-STATUS": "S",
       "WS-FRAUD-AUTH-RECORD": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "4300",
        "PA-APPROVED-AMT": "+0000000042.75",
        "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
        "PA-AUTH-FRAUD": "F",
        "PA-FRAUD-RPT-DATE": "20220610",
        "FILLER": "ABCDEFGHIJKLMNOPQ"
       }
      }
     }
    },
    {
     "command": "REPL",
     "resource": "PAUTDTL1",
     "occurrence": 1,
     "response": "  "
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
   "aid": "PF5",
   "map": "COPAU1A",
   "fields": {}
  },
  "then": {
   "transfer": {
    "kind": "LINK",
    "program": "COPAUS2C",
    "commarea_name": "WS-FRAUD-DATA",
    "length": 272,
    "commarea": {
     "WS-FRD-ACCT-ID": "00000000001",
     "WS-FRD-CUST-ID": "000000123",
     "WS-FRD-ACTION": "F",
     "WS-FRAUD-AUTH-RECORD": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4300",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220101",
      "FILLER": "                 "
     }
    }
   },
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
     "CARDNUM": "4111111111111111",
     "AUTHDT": "06/09/22  ",
     "AUTHTM": "12:34:56  ",
     "AUTHRSP": "D",
     "AUTHRSN": "4300-ACCOUNT CLOSED ",
     "AUTHCD": "000000",
     "AUTHAMT": "       42.75",
     "POSEMD": "00  ",
     "AUTHSRC": "          ",
     "MCCCD": "    ",
     "CRDEXP": "  /  ",
     "AUTHTYP": "              ",
     "TRNID": "               ",
     "AUTHMTC": " ",
     "AUTHFRD": "F-20220610",
     "MERNAME": "ABCDEFGHIJKLMNOPQRSTUV   ",
     "MERID": "               ",
     "MERCITY": "                         ",
     "MERST": "  ",
     "MERZIP": "          ",
     "ERRMSG": "AUTH MARKED FRAUD...                                                          "
    },
    "colors": {
     "AUTHRSP": "RED"
    }
   },
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    },
    "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
   },
   "data_changes": [
    {
     "store": "IMS",
     "segment": "PAUTDTL1",
     "operation": "UPDATE",
     "key": {
      "ACCNTID": "00000000001",
      "PAUT9CTS": {
       "hex": "07766C000123456C"
      }
     },
     "fields": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4300",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000042.75",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "ABCDEFGHIJKLMNOPQRSTUV",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220610",
      "FILLER": "ABCDEFGHIJKLMNOPQ"
     }
    }
   ],
   "output_contains": [
    "RPT DT: 20220610"
   ],
   "exit": {
    "kind": "RETURN",
    "transid": "CPVD",
    "commarea_name": "CARDDEMO-COMMAREA"
   }
  },
  "evidence": [
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:62",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:93-104",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:230-265",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:520-538",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:557-559",
   "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:19-54"
  ]
 },
 {
  "id": "pf5-remove-confirmed-fraud",
  "purpose": "Toggle F to R, pass removal action, and commit the returned record; omit uninitialized incoming LINK status/message bytes.",
  "label": "not verified by execution",
  "given": {
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-ACCT-ID": "00000000001",
    "CDEMO-CUST-ID": "000000123",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    }
   },
   "data": [
    {
     "store": "IMS",
     "segment": "PAUTSUM0",
     "key": {
      "ACCNTID": "00000000001"
     },
     "fields": {},
     "absent": false
    },
    {
     "store": "IMS",
     "segment": "PAUTDTL1",
     "key": {
      "ACCNTID": "00000000001",
      "PAUT9CTS": {
       "hex": "07766C000123456C"
      }
     },
     "fields": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4400",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220601"
     },
     "absent": false
    }
   ],
   "responses": [
    {
     "command": "LINK",
     "resource": "COPAUS2C",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "commarea": {
       "WS-FRD-UPDATE-STATUS": "S",
       "WS-FRAUD-AUTH-RECORD": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "4400",
        "PA-AUTH-FRAUD": "R",
        "PA-FRAUD-RPT-DATE": "20220610"
       }
      }
     }
    },
    {
     "command": "REPL",
     "resource": "PAUTDTL1",
     "occurrence": 1,
     "response": "  "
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
   "aid": "PF5",
   "map": "COPAU1A",
   "fields": {}
  },
  "then": {
   "transfer": {
    "kind": "LINK",
    "program": "COPAUS2C",
    "commarea_name": "WS-FRAUD-DATA",
    "length": 272,
    "commarea": {
     "WS-FRD-ACCT-ID": "00000000001",
     "WS-FRD-CUST-ID": "000000123",
     "WS-FRD-ACTION": "R",
     "WS-FRAUD-AUTH-RECORD": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4400",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "R",
      "PA-FRAUD-RPT-DATE": "20220601",
      "FILLER": "                 "
     }
    }
   },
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
     "CARDNUM": "4111111111111111",
     "AUTHDT": "06/09/22  ",
     "AUTHTM": "12:34:56  ",
     "AUTHRSP": "D",
     "AUTHRSN": "4400-EXCED DAILY LMT",
     "AUTHCD": "000000",
     "AUTHAMT": "        0.00",
     "POSEMD": "00  ",
     "AUTHSRC": "          ",
     "MCCCD": "    ",
     "CRDEXP": "  /  ",
     "AUTHTYP": "              ",
     "TRNID": "               ",
     "AUTHMTC": " ",
     "AUTHFRD": "R-20220610",
     "MERNAME": "                         ",
     "MERID": "               ",
     "MERCITY": "                         ",
     "MERST": "  ",
     "MERZIP": "          ",
     "ERRMSG": "AUTH FRAUD REMOVED...                                                         "
    },
    "colors": {
     "AUTHRSP": "RED"
    }
   },
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    },
    "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
   },
   "data_changes": [
    {
     "store": "IMS",
     "segment": "PAUTDTL1",
     "operation": "UPDATE",
     "key": {
      "ACCNTID": "00000000001",
      "PAUT9CTS": {
       "hex": "07766C000123456C"
      }
     },
     "fields": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "4400",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "R",
      "PA-FRAUD-RPT-DATE": "20220610",
      "FILLER": "                 "
     }
    }
   ],
   "output_contains": [
    "RPT DT: 20220610"
   ],
   "exit": {
    "kind": "RETURN",
    "transid": "CPVD",
    "commarea_name": "CARDDEMO-COMMAREA"
   }
  },
  "evidence": [
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:63",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:522-538",
   "app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy:50-54"
  ]
 },
 {
  "id": "pf5-rereports-removed-fraud-and-accepts-fw",
  "purpose": "Treat R as reportable again and accept FW at every DL/I success check; omit uninitialized incoming LINK status/message bytes.",
  "label": "not verified by execution",
  "given": {
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-ACCT-ID": "00000000001",
    "CDEMO-CUST-ID": "000000123",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    }
   },
   "responses": [
    {
     "command": "SCHD",
     "resource": "PSBPAUTB",
     "occurrence": 1,
     "response": "FW"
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
     "response": "FW",
     "detail": {
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "5100",
       "PA-AUTH-FRAUD": "R",
       "PA-FRAUD-RPT-DATE": "20220601"
      }
     }
    },
    {
     "command": "LINK",
     "resource": "COPAUS2C",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "commarea": {
       "WS-FRD-UPDATE-STATUS": "S",
       "WS-FRAUD-AUTH-RECORD": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123456C"
        },
        "PA-AUTH-ORIG-DATE": "220609",
        "PA-AUTH-ORIG-TIME": "123456",
        "PA-CARD-NUM": "4111111111111111",
        "PA-AUTH-RESP-CODE": "05",
        "PA-AUTH-RESP-REASON": "5100",
        "PA-AUTH-FRAUD": "F",
        "PA-FRAUD-RPT-DATE": "20220610"
       }
      }
     }
    },
    {
     "command": "REPL",
     "resource": "PAUTDTL1",
     "occurrence": 1,
     "response": "FW"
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
   "aid": "PF5",
   "map": "COPAU1A",
   "fields": {}
  },
  "then": {
   "transfer": {
    "kind": "LINK",
    "program": "COPAUS2C",
    "commarea_name": "WS-FRAUD-DATA",
    "length": 272,
    "commarea": {
     "WS-FRD-ACCT-ID": "00000000001",
     "WS-FRD-CUST-ID": "000000123",
     "WS-FRD-ACTION": "F",
     "WS-FRAUD-AUTH-RECORD": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "5100",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220601",
      "FILLER": "                 "
     }
    }
   },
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
     "CARDNUM": "4111111111111111",
     "AUTHDT": "06/09/22  ",
     "AUTHTM": "12:34:56  ",
     "AUTHRSP": "D",
     "AUTHRSN": "5100-CARD FRAUD     ",
     "AUTHCD": "000000",
     "AUTHAMT": "        0.00",
     "POSEMD": "00  ",
     "AUTHSRC": "          ",
     "MCCCD": "    ",
     "CRDEXP": "  /  ",
     "AUTHTYP": "              ",
     "TRNID": "               ",
     "AUTHMTC": " ",
     "AUTHFRD": "F-20220610",
     "MERNAME": "                         ",
     "MERID": "               ",
     "MERCITY": "                         ",
     "MERST": "  ",
     "MERZIP": "          ",
     "ERRMSG": "AUTH MARKED FRAUD...                                                          "
    },
    "colors": {
     "AUTHRSP": "RED"
    }
   },
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    },
    "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
   },
   "data_changes": [
    {
     "store": "IMS",
     "segment": "PAUTDTL1",
     "operation": "UPDATE",
     "key": {
      "ACCNTID": "00000000001",
      "PAUT9CTS": {
       "hex": "07766C000123456C"
      }
     },
     "fields": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "5100",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220610",
      "FILLER": "                 "
     }
    }
   ],
   "output_contains": [
    "RPT DT: 20220610"
   ],
   "exit": {
    "kind": "RETURN",
    "transid": "CPVD",
    "commarea_name": "CARDDEMO-COMMAREA"
   }
  },
  "evidence": [
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:64",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:79-80",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-255",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:447-448",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:473-474",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:530-538",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:590-591"
  ]
 },
 {
  "id": "pf5-linked-application-failure",
  "purpose": "A normal LINK with non-success status copies its message, rolls back, skips REPL, and displays the locally toggled record as the source does; omit uninitialized incoming LINK status/message bytes.",
  "label": "not verified by execution",
  "given": {
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-ACCT-ID": "00000000001",
    "CDEMO-CUST-ID": "000000123",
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
     "response": "  "
    },
    {
     "command": "GNP",
     "resource": "PAUTDTL1",
     "occurrence": 1,
     "response": "  ",
     "detail": {
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "5200",
       "PA-FRAUD-RPT-DATE": "20220101"
      }
     }
    },
    {
     "command": "LINK",
     "resource": "COPAUS2C",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "commarea": {
       "WS-FRD-UPDATE-STATUS": "F",
       "WS-FRD-ACT-MSG": "12345678901234567890123456789012345678901234567890",
       "WS-FRAUD-AUTH-RECORD": {
        "PA-AUTHORIZATION-KEY": {
         "hex": "07766C000123455C"
        },
        "PA-APPROVED-AMT": "+0000000999.99",
        "PA-AUTH-FRAUD": "R",
        "PA-FRAUD-RPT-DATE": "20220610"
       }
      }
     }
    },
    {
     "command": "SYNCPOINT",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "ROLLBACK": true
     }
    }
   ],
   "clock": "2022-06-10 10:00:00"
  },
  "when": {
   "aid": "PF5",
   "map": "COPAU1A",
   "fields": {}
  },
  "then": {
   "transfer": {
    "kind": "LINK",
    "program": "COPAUS2C",
    "commarea_name": "WS-FRAUD-DATA",
    "length": 272,
    "commarea": {
     "WS-FRD-ACCT-ID": "00000000001",
     "WS-FRD-CUST-ID": "000000123",
     "WS-FRD-ACTION": "F",
     "WS-FRAUD-AUTH-RECORD": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "5200",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "F",
      "PA-FRAUD-RPT-DATE": "20220101",
      "FILLER": "                 "
     }
    }
   },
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
     "CARDNUM": "4111111111111111",
     "AUTHDT": "06/09/22  ",
     "AUTHTM": "12:34:56  ",
     "AUTHRSP": "D",
     "AUTHRSN": "5200-MERCHANT FRAUD ",
     "AUTHCD": "000000",
     "AUTHAMT": "        0.00",
     "POSEMD": "00  ",
     "AUTHSRC": "          ",
     "MCCCD": "    ",
     "CRDEXP": "  /  ",
     "AUTHTYP": "              ",
     "TRNID": "               ",
     "AUTHMTC": " ",
     "AUTHFRD": "F-20220101",
     "MERNAME": "                         ",
     "MERID": "               ",
     "MERCITY": "                         ",
     "MERST": "  ",
     "MERZIP": "          ",
     "ERRMSG": "12345678901234567890123456789012345678901234567890                            "
    },
    "colors": {
     "AUTHRSP": "RED"
    }
   },
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    },
    "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
   },
   "data_changes": [],
   "exit": {
    "kind": "RETURN",
    "transid": "CPVD",
    "commarea_name": "CARDDEMO-COMMAREA"
   }
  },
  "evidence": [
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:65",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:344-347",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
  ]
 },
 {
  "id": "pf5-link-platform-failure",
  "purpose": "A nonnormal LINK rolls back without a message or REPL but displays the locally toggled R as the source does; omit uninitialized incoming LINK status/message bytes.",
  "label": "not verified by execution",
  "given": {
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-ACCT-ID": "00000000001",
    "CDEMO-CUST-ID": "000000123",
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
     "response": "  "
    },
    {
     "command": "GNP",
     "resource": "PAUTDTL1",
     "occurrence": 1,
     "response": "  ",
     "detail": {
      "fields": {
       "PA-AUTHORIZATION-KEY": {
        "hex": "07766C000123456C"
       },
       "PA-AUTH-ORIG-DATE": "220609",
       "PA-AUTH-ORIG-TIME": "123456",
       "PA-CARD-NUM": "4111111111111111",
       "PA-AUTH-RESP-CODE": "05",
       "PA-AUTH-RESP-REASON": "5300",
       "PA-AUTH-FRAUD": "F",
       "PA-FRAUD-RPT-DATE": "20220601"
      }
     }
    },
    {
     "command": "LINK",
     "resource": "COPAUS2C",
     "occurrence": 1,
     "response": "PGMIDERR"
    },
    {
     "command": "SYNCPOINT",
     "occurrence": 1,
     "response": "NORMAL",
     "detail": {
      "ROLLBACK": true
     }
    }
   ],
   "clock": "2022-06-10 10:00:00"
  },
  "when": {
   "aid": "PF5",
   "map": "COPAU1A",
   "fields": {}
  },
  "then": {
   "transfer": {
    "kind": "LINK",
    "program": "COPAUS2C",
    "commarea_name": "WS-FRAUD-DATA",
    "length": 272,
    "commarea": {
     "WS-FRD-ACCT-ID": "00000000001",
     "WS-FRD-CUST-ID": "000000123",
     "WS-FRD-ACTION": "R",
     "WS-FRAUD-AUTH-RECORD": {
      "PA-AUTHORIZATION-KEY": {
       "hex": "07766C000123456C"
      },
      "PA-AUTH-ORIG-DATE": "220609",
      "PA-AUTH-ORIG-TIME": "123456",
      "PA-CARD-NUM": "4111111111111111",
      "PA-AUTH-TYPE": "    ",
      "PA-CARD-EXPIRY-DATE": "    ",
      "PA-MESSAGE-TYPE": "      ",
      "PA-MESSAGE-SOURCE": "      ",
      "PA-AUTH-ID-CODE": "      ",
      "PA-AUTH-RESP-CODE": "05",
      "PA-AUTH-RESP-REASON": "5300",
      "PA-PROCESSING-CODE": "000000",
      "PA-TRANSACTION-AMT": "+0000000000.00",
      "PA-APPROVED-AMT": "+0000000000.00",
      "PA-MERCHANT-CATAGORY-CODE": "    ",
      "PA-ACQR-COUNTRY-CODE": "   ",
      "PA-POS-ENTRY-MODE": "00",
      "PA-MERCHANT-ID": "               ",
      "PA-MERCHANT-NAME": "                      ",
      "PA-MERCHANT-CITY": "             ",
      "PA-MERCHANT-STATE": "  ",
      "PA-MERCHANT-ZIP": "         ",
      "PA-TRANSACTION-ID": "               ",
      "PA-MATCH-STATUS": " ",
      "PA-AUTH-FRAUD": "R",
      "PA-FRAUD-RPT-DATE": "20220601",
      "FILLER": "                 "
     }
    }
   },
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
     "CARDNUM": "4111111111111111",
     "AUTHDT": "06/09/22  ",
     "AUTHTM": "12:34:56  ",
     "AUTHRSP": "D",
     "AUTHRSN": "5300-LOST CARD      ",
     "AUTHCD": "000000",
     "AUTHAMT": "        0.00",
     "POSEMD": "00  ",
     "AUTHSRC": "          ",
     "MCCCD": "    ",
     "CRDEXP": "  /  ",
     "AUTHTYP": "              ",
     "TRNID": "               ",
     "AUTHMTC": " ",
     "AUTHFRD": "R-20220601",
     "MERNAME": "                         ",
     "MERID": "               ",
     "MERCITY": "                         ",
     "MERST": "  ",
     "MERZIP": "          ",
     "ERRMSG": "                                                                              "
    },
    "colors": {
     "AUTHRSP": "RED"
    }
   },
   "commarea": {
    "CDEMO-PGM-CONTEXT": "1",
    "CDEMO-CPVD-PAU-SELECTED": {
     "hex": "07766C000123456C"
    },
    "CDEMO-CPVD-FRAUD-DATA": "                                                                                                    "
   },
   "data_changes": [],
   "exit": {
    "kind": "RETURN",
    "transid": "CPVD",
    "commarea_name": "CARDDEMO-COMMAREA"
   }
  },
  "evidence": [
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:66",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:202-205",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:236-265",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:373-428",
   "app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:565-568"
  ]
 }
]
```

## What is asked

Restate the five scenarios so that `then.transfer` states how control leaves the task, as the source does it. Keep
the LINK judged where the harness can judge it (the forced answer is already there; add the `output_contains` item
above if you think it adds something). Decide what becomes of the description of the area passed to COPAUS2C (now
under `then.transfer`): drop it, or keep it under a key of `then` the format lists as not compared; say which and why.

Rules:
- `given` and `when` stay byte for byte. Change only `then`, and `purpose` or `evidence` where they describe the
  transfer.
- Inside `then`, change only what the restatement of the transfer needs. If you find another expected value that the
  source contradicts, do **not** change it: list it in `notes` with the lines of the source.
- `pf5-rereports-removed-fraud-and-accepts-fw` cannot be run today for another reason (its expected UPDATE of a
  segment the given data does not hold); restate its transfer all the same.
- If you think the restatement itself is wrong on the source (that the transfer of these tasks is not RETURN TRANSID
  CPVD), say so in `notes` with the lines, and return the scenarios unchanged.

Answer with **one JSON object and nothing else**, in a fenced `json` block:
`{"scenarios": [ the five scenario objects, complete, each with "program": "COPAUS1C" as its first key ], "notes":
["what changed and why"]}`.
