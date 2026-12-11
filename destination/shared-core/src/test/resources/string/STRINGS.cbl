       IDENTIFICATION DIVISION.
      *> Applies the STRING statement, in the shapes the legacy writes it, to the inputs of inputs.txt and displays
      *> the receiving field after it, so that the tests of org.carddemo.sharedcore.codec.StringStatement read
      *> expected values produced by COBOL. One input per line, fixed columns:
      *>   1-2     the shape of the statement (see APPLY-ONE; each names the legacy statement it mirrors)
      *>   4-7     the starting value of the POINTER, sign first (+001); used by shapes 5 and 6 only
      *>   9-38    what the receiving field WS-R PIC X(30) holds before the statement
      *>   40-73   sending item A: its width w (2 digits), ':', 30 characters of text, '|'; the item is IN-A(1:w),
      *>           a reference modification, so that trailing spaces of the item count as the programs' fields do
      *>   74-107  sending item B, the same
      *>   108-141 sending item C, the same
      *>   142-175 sending item D, the same
      *> One output line per input: the 175 columns of the input, '|[', WS-R after the statement (30), ']', the
      *> POINTER after it edited +9999, and Y when the overflow condition occurred, N when it did not, '-' when the
      *> statement has no ON OVERFLOW phrase to observe it (shape 6, as the legacy writes it).
       PROGRAM-ID. STRINGS.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT IN-FILE ASSIGN TO INFILE
                  ORGANIZATION IS LINE SEQUENTIAL
                  FILE STATUS  IS IN-STATUS.
       DATA DIVISION.
       FILE SECTION.
       FD  IN-FILE.
       01  IN-RECORD.
           05  IN-SHAPE                 PIC 99.
           05  FILLER                   PIC X.
           05  IN-POINTER               PIC S999 SIGN LEADING SEPARATE.
           05  FILLER                   PIC X.
           05  IN-RECEIVING             PIC X(30).
           05  FILLER                   PIC X.
           05  IN-WA                    PIC 99.
           05  FILLER                   PIC X.
           05  IN-A                     PIC X(30).
           05  FILLER                   PIC X.
           05  IN-WB                    PIC 99.
           05  FILLER                   PIC X.
           05  IN-B                     PIC X(30).
           05  FILLER                   PIC X.
           05  IN-WC                    PIC 99.
           05  FILLER                   PIC X.
           05  IN-C                     PIC X(30).
           05  FILLER                   PIC X.
           05  IN-WD                    PIC 99.
           05  FILLER                   PIC X.
           05  IN-D                     PIC X(30).
           05  FILLER                   PIC X.
       WORKING-STORAGE SECTION.
       01  IN-STATUS                    PIC XX.
       01  WS-R                         PIC X(30).
      *> the POINTER as COPAUA0C declares it (WS-RESP-LENGTH, COPAUA0C.cbl:46)
       01  WS-P                         PIC S9(4).
       01  WS-P-E                       PIC +9999.
       01  WS-OVF                       PIC X.
      *> numeric DISPLAY and numeric-edited sending items, as CODATE01 (WS-CICS-RESP1-CD-D) and COPAUA0C
      *> (WS-APPROVED-AMT-DIS, COPAUA0C.cbl:66) send them
       01  WS-N8                        PIC 9(8).
       01  WS-AMT                       PIC S9(10)V99.
       01  WS-AMT-DIS                   PIC -zzzzzzzzz9.99.
       PROCEDURE DIVISION.
           OPEN INPUT IN-FILE
           PERFORM UNTIL IN-STATUS NOT = '00'
               READ IN-FILE
                   AT END MOVE '10' TO IN-STATUS
                   NOT AT END PERFORM APPLY-ONE
               END-READ
           END-PERFORM
           CLOSE IN-FILE
           STOP RUN.
       APPLY-ONE.
           MOVE IN-RECEIVING TO WS-R
           MOVE IN-POINTER   TO WS-P
           MOVE 'N'          TO WS-OVF
           EVALUATE IN-SHAPE
      *> 1: SIZE, SPACE, SIZE (COUSR01C.cbl:255-258, COUSR02C:372-375, COUSR03C:318-321, COMEN01C:172-176)
             WHEN 1
               STRING IN-A(1:IN-WA) DELIMITED BY SIZE
                      IN-B(1:IN-WB) DELIMITED BY SPACE
                      IN-C(1:IN-WC) DELIMITED BY SIZE
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 2: SIZE, a literal of two spaces, SIZE (COMEN01C.cbl:163-167)
             WHEN 2
               STRING IN-A(1:IN-WA) DELIMITED BY SIZE
                      IN-B(1:IN-WB) DELIMITED BY '  '
                      IN-C(1:IN-WC) DELIMITED BY SIZE
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 3: one SIZE phrase for every item (CODATE01.cbl:152-155, COCRDUPC.cbl:1467-1474, COADM01C.cbl:236-239)
             WHEN 3
               STRING IN-A(1:IN-WA) IN-B(1:IN-WB) IN-C(1:IN-WC)
                      DELIMITED BY SIZE
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 4: '*', two spaces, SIZE, '*' (CBSTM03A.CBL:562-567)
             WHEN 4
               STRING IN-A(1:IN-WA) DELIMITED BY '*'
                      IN-B(1:IN-WB) DELIMITED BY '  '
                      IN-C(1:IN-WC) DELIMITED BY SIZE
                      IN-D(1:IN-WD) DELIMITED BY '*'
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 5: WITH POINTER (COPAUA0C.cbl:722-731), with ON OVERFLOW to observe the condition
             WHEN 5
               STRING IN-A(1:IN-WA) ','
                      IN-B(1:IN-WB) ','
                      IN-C(1:IN-WC) ','
                      DELIMITED BY SIZE
                 INTO WS-R
                 WITH POINTER WS-P
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 6: the same, as COPAUA0C writes it: no ON OVERFLOW
             WHEN 6
               STRING IN-A(1:IN-WA) ','
                      IN-B(1:IN-WB) ','
                      IN-C(1:IN-WC) ','
                      DELIMITED BY SIZE
                 INTO WS-R
                 WITH POINTER WS-P
               END-STRING
               MOVE '-' TO WS-OVF
      *> 7: SPACES, and a literal of one character (',')
             WHEN 7
               STRING IN-A(1:IN-WA) DELIMITED BY SPACES
                      IN-B(1:IN-WB) DELIMITED BY ','
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
      *> 8: a numeric DISPLAY item (A through NUMVAL into PIC 9(8)) and a numeric-edited one (B into
      *>    -zzzzzzzzz9.99): their characters
             WHEN 8
               MOVE FUNCTION NUMVAL(IN-A(1:IN-WA)) TO WS-N8
               COMPUTE WS-AMT = FUNCTION NUMVAL(IN-B(1:IN-WB))
               MOVE WS-AMT TO WS-AMT-DIS
               STRING 'RESP: ' WS-N8 ',' WS-AMT-DIS ','
                      DELIMITED BY SIZE
                 INTO WS-R
                 ON OVERFLOW MOVE 'Y' TO WS-OVF
               END-STRING
           END-EVALUATE
           MOVE WS-P TO WS-P-E
           DISPLAY IN-RECORD '|[' WS-R ']' WS-P-E WS-OVF.
