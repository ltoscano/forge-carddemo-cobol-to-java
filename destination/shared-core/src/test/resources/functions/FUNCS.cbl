       IDENTIFICATION DIVISION.
      *> Applies the intrinsic functions TRIM, LENGTH, NUMVAL, NUMVAL-C, TEST-NUMVAL, INTEGER-OF-DATE and
      *> DATE-OF-INTEGER to the inputs of inputs.txt and displays each result, so that the tests of org.carddemo.sharedcore.codec.Functions read expected values
      *> produced by COBOL. One input per line, fixed columns:
      *>   1-8   the function: TRIM, LENGTH, LENGTHV, NUMVAL, NUMVAL-C, TESTNUMV (TEST-NUMVAL),
      *>         INTOFDAT (INTEGER-OF-DATE), DATOFINT (DATE-OF-INTEGER), PREVDAY (the expression of
      *>         CORPT00C.cbl:229-230, DATE-OF-INTEGER(INTEGER-OF-DATE(date) - 1))
      *>   10-11 the width w: the argument is IN-TEXT(1:w), a reference modification as the programs pass
      *>         WS-EDIT-ALPHANUM-ONLY(1:WS-EDIT-ALPHANUM-LENGTH)
      *>   13-52 the text; <LOW-VALUES> stands for w bytes of LOW-VALUES
      *> One output line per input: columns 1-52 of the input, '|', then the result:
      *>   TRIM      the length of FUNCTION TRIM, then the trimmed text between [ and ]
      *>   LENGTH    FUNCTION LENGTH of a field of w characters, w = 1, 7, 10 or 40
      *>   LENGTHV   FUNCTION LENGTH of WS-ARG(1:WS-W), the length a variable
      *>   NUMVAL... the value through COMPUTE into S9(18)V9(9), edited -9(18).9(9)
      *>   TESTNUMV  FUNCTION TEST-NUMVAL of IN-TEXT(1:w), in 4 digits
      *>   INTOFDAT  FUNCTION INTEGER-OF-DATE of the 8 digits of columns 13-20, in 7 digits
      *>   DATOFINT  FUNCTION DATE-OF-INTEGER of the 7 digits of columns 13-19, in 8 digits
      *>   PREVDAY   the date before the 8 digits of columns 13-20, in 8 digits (PIC 9(08), as
      *>             WS-CURDATE-N of CSDAT01Y.cpy:23 that CORPT00C computes into)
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
       01  WS-ARG-1                     PIC X(1).
       01  WS-ARG-7                     PIC X(7).
       01  WS-ARG-10                    PIC X(10).
       01  WS-W                         PIC 99.
       01  WS-LEN                       PIC 9(4).
       01  WS-NUM                       PIC S9(18)V9(9).
       01  WS-NUM-E                     PIC -9(18).9(9).
       01  WS-OUT                       PIC X(60).
       01  WS-DATE-X                    PIC X(8).
       01  WS-DATE-N REDEFINES WS-DATE-X
                                        PIC 9(8).
       01  WS-INT-X                     PIC X(7).
       01  WS-INT-N REDEFINES WS-INT-X  PIC 9(7).
       01  WS-INT                       PIC 9(7).
       01  WS-DATE                      PIC 9(8).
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
             WHEN 'TRIM'
               MOVE FUNCTION LENGTH(FUNCTION TRIM(WS-ARG(1:WS-W)))
                 TO WS-LEN
               STRING WS-LEN '['
                      FUNCTION TRIM(WS-ARG(1:WS-W)) ']'
                      DELIMITED BY SIZE INTO WS-OUT
             WHEN 'LENGTH'
      *> on a field, as the programs apply it (COTRTLIC:1567, COTRTUPC:1542): on a reference
      *> modification, constant or variable, GnuCOBOL 3.2 answers the length of the whole field (LENGTHV)
               EVALUATE WS-W
                 WHEN 1  MOVE WS-ARG TO WS-ARG-1
                         MOVE FUNCTION LENGTH(WS-ARG-1)  TO WS-LEN
                 WHEN 7  MOVE WS-ARG TO WS-ARG-7
                         MOVE FUNCTION LENGTH(WS-ARG-7)  TO WS-LEN
                 WHEN 10 MOVE WS-ARG TO WS-ARG-10
                         MOVE FUNCTION LENGTH(WS-ARG-10) TO WS-LEN
                 WHEN 40 MOVE FUNCTION LENGTH(WS-ARG)    TO WS-LEN
               END-EVALUATE
               MOVE WS-LEN TO WS-OUT
             WHEN 'LENGTHV'
      *> the reference modification with the variable WS-W, which no program applies LENGTH to
               MOVE FUNCTION LENGTH(WS-ARG(1:WS-W)) TO WS-LEN
               MOVE WS-LEN TO WS-OUT
             WHEN 'NUMVAL'
               COMPUTE WS-NUM = FUNCTION NUMVAL(WS-ARG(1:WS-W))
               MOVE WS-NUM TO WS-NUM-E
               MOVE WS-NUM-E TO WS-OUT
             WHEN 'NUMVAL-C'
               COMPUTE WS-NUM = FUNCTION NUMVAL-C(WS-ARG(1:WS-W))
               MOVE WS-NUM TO WS-NUM-E
               MOVE WS-NUM-E TO WS-OUT
             WHEN 'TESTNUMV'
               MOVE FUNCTION TEST-NUMVAL(WS-ARG(1:WS-W)) TO WS-LEN
               MOVE WS-LEN TO WS-OUT
             WHEN 'INTOFDAT'
               MOVE IN-TEXT(1:8) TO WS-DATE-X
               COMPUTE WS-INT = FUNCTION INTEGER-OF-DATE(WS-DATE-N)
               MOVE WS-INT TO WS-OUT
             WHEN 'DATOFINT'
               MOVE IN-TEXT(1:7) TO WS-INT-X
               COMPUTE WS-DATE = FUNCTION DATE-OF-INTEGER(WS-INT-N)
               MOVE WS-DATE TO WS-OUT
             WHEN 'PREVDAY'
               MOVE IN-TEXT(1:8) TO WS-DATE-X
               COMPUTE WS-DATE = FUNCTION DATE-OF-INTEGER(
                       FUNCTION INTEGER-OF-DATE(WS-DATE-N) - 1)
               MOVE WS-DATE TO WS-OUT
           END-EVALUATE
           DISPLAY IN-RECORD '|' WS-OUT.
