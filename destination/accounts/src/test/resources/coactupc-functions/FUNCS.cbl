       IDENTIFICATION DIVISION.
      *> Applies FUNCTION TEST-NUMVAL-C and FUNCTION LOWER-CASE, the two intrinsic functions COACTUPC uses that the
      *> shared core does not hold, to the inputs of inputs.txt and displays each result, so that the test of
      *> org.carddemo.accounts.online.LocalFunctions reads expected values produced by COBOL. One input per line:
      *>   1-8   the function: TESTNUMC (TEST-NUMVAL-C), LOWERCAS (LOWER-CASE)
      *>   10-11 the width w: the argument is IN-TEXT(1:w) (COACTUPC passes X(15) fields to TEST-NUMVAL-C,
      *>         COACTUPC.cbl:412-416, and X(10) fields to LOWER-CASE, :4139-4140)
      *>   13-52 the text; <LOW-VALUES> stands for w bytes of LOW-VALUES
      *> One output line per input: columns 1-52 of the input, '|', then the result:
      *>   TESTNUMC  FUNCTION TEST-NUMVAL-C of IN-TEXT(1:w), in 4 digits
      *>   LOWERCAS  FUNCTION LOWER-CASE of IN-TEXT(1:w) between [ and ]
       PROGRAM-ID. FUNCS.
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
           05  IN-FUNCTION              PIC X(8).
           05  FILLER                   PIC X.
           05  IN-WIDTH                 PIC 99.
           05  FILLER                   PIC X.
           05  IN-TEXT                  PIC X(40).
       WORKING-STORAGE SECTION.
       01  IN-STATUS                    PIC XX.
       01  WS-ARG                       PIC X(40).
       01  WS-W                         PIC 99.
       01  WS-LEN                       PIC 9(4).
       01  WS-OUT                       PIC X(60).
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
           MOVE IN-WIDTH TO WS-W
           IF IN-TEXT = '<LOW-VALUES>'
               MOVE LOW-VALUES TO WS-ARG
           ELSE
               MOVE IN-TEXT TO WS-ARG
           END-IF
           MOVE SPACES TO WS-OUT
           EVALUATE IN-FUNCTION
             WHEN 'TESTNUMC'
               MOVE FUNCTION TEST-NUMVAL-C(WS-ARG(1:WS-W)) TO WS-LEN
               MOVE WS-LEN TO WS-OUT
             WHEN 'LOWERCAS'
               STRING '[' FUNCTION LOWER-CASE(WS-ARG(1:WS-W)) ']'
                      DELIMITED BY SIZE INTO WS-OUT
           END-EVALUATE
           DISPLAY IN-RECORD '|' WS-OUT.
