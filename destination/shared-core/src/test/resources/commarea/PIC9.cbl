       IDENTIFICATION DIVISION.
      *> How a PIC 9(n) DISPLAY field of a commarea that holds bytes which are not digits is read, so that the
      *> tests of org.carddemo.sharedcore.online.Commarea read expected values produced by COBOL (issue #98,
      *> extending issues/reviews/prog-COCRDLIC-pic9.cbl of decision LR3). One input per line of inputs.txt:
      *>   1-2   n, the digits of the field: 01, 09, 11 or 16 (CDEMO-PGM-CONTEXT, CDEMO-CUST-ID, CDEMO-ACCT-ID,
      *>         CDEMO-CARD-NUM of COCOM01Y.cpy)
      *>   4-19  the n bytes the field holds: a digit as itself, ~ for LOW-VALUE (X'00'), _ for a space
      *> The bytes are moved into the field through an X(n) REDEFINES, as MOVE DFHCOMMAREA(1:EIBCALEN) TO
      *> CARDDEMO-COMMAREA puts them there. One output line per input: columns 1-19 of the input, then '|' and:
      *>   EQ0    IF F = 0                         T or F
      *>   EQ1    IF F = 1                         T or F
      *>   ENTER  88 VALUE 0 of F                  T or F   (only n = 1, as CDEMO-PGM-ENTER; '-' otherwise)
      *>   REENT  88 VALUE 1 of F                  T or F   (only n = 1, as CDEMO-PGM-REENTER; '-' otherwise)
      *>   NUM    IF F NUMERIC                     T or F
      *>   VAL    COMPUTE V = F, V PIC S9(18), edited -9(18)
      *>   EQV    IF F = V                         T or F   (the comparison reads the value VAL)
      *>   M9     MOVE F TO a PIC 9(n) field, its bytes in the notation of the input
      *>   MP     MOVE F TO a PIC S9(n) COMP-3 field, its value edited -9(18), then its bytes in hexadecimal
      *>   MX     MOVE F TO a PIC X(n) field, its bytes in the notation of the input
       PROGRAM-ID. PIC9.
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
           05  IN-WIDTH                 PIC 99.
           05  FILLER                   PIC X.
           05  IN-BYTES                 PIC X(16).
       WORKING-STORAGE SECTION.
       01  IN-STATUS                    PIC XX.
       01  WS-W                         PIC 99.
       01  WS-BYTES                     PIC X(16).
       01  X1                           PIC X(1).
       01  F1 REDEFINES X1              PIC 9(1).
           88  F1-ENTER                 VALUE 0.
           88  F1-REENTER               VALUE 1.
       01  X9                           PIC X(9).
       01  F9 REDEFINES X9              PIC 9(9).
       01  X11                          PIC X(11).
       01  F11 REDEFINES X11            PIC 9(11).
       01  X16                          PIC X(16).
       01  F16 REDEFINES X16            PIC 9(16).
       01  M9-1                         PIC 9(1).
       01  M9-9                         PIC 9(9).
       01  M9-11                        PIC 9(11).
       01  M9-16                        PIC 9(16).
       01  MP-1                         PIC S9(1)  COMP-3.
       01  MP-9                         PIC S9(9)  COMP-3.
       01  MP-11                        PIC S9(11) COMP-3.
       01  MP-16                        PIC S9(16) COMP-3.
       01  MX-1                         PIC X(1).
       01  MX-9                         PIC X(9).
       01  MX-11                        PIC X(11).
       01  MX-16                        PIC X(16).
       01  WS-V                         PIC S9(18).
       01  WS-P                         PIC S9(18).
       01  WS-OUT.
           05  O-INPUT                  PIC X(19).
           05  FILLER                   PIC X VALUE '|'.
           05  O-EQ0                    PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-EQ1                    PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-ENTER                  PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-REENTER                PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-NUM                    PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-VAL                    PIC -9(18).
           05  FILLER                   PIC X VALUE '|'.
           05  O-EQV                    PIC X.
           05  FILLER                   PIC X VALUE '|'.
           05  O-M9                     PIC X(16).
           05  FILLER                   PIC X VALUE '|'.
           05  O-MP                     PIC -9(18).
           05  FILLER                   PIC X VALUE '|'.
           05  O-MP-HEX                 PIC X(18).
           05  FILLER                   PIC X VALUE '|'.
           05  O-MX                     PIC X(16).
       PROCEDURE DIVISION.
           OPEN INPUT IN-FILE
           PERFORM UNTIL IN-STATUS NOT = '00'
               READ IN-FILE
                   AT END CONTINUE
                   NOT AT END PERFORM ONE-INPUT
               END-READ
           END-PERFORM
           CLOSE IN-FILE
           STOP RUN.

       ONE-INPUT.
           MOVE IN-RECORD TO O-INPUT
           MOVE IN-WIDTH TO WS-W
           MOVE IN-BYTES TO WS-BYTES
           INSPECT WS-BYTES REPLACING ALL '~' BY LOW-VALUE
                                      ALL '_' BY SPACE
           MOVE '-' TO O-ENTER O-REENTER
           MOVE SPACES TO O-M9 O-MX O-MP-HEX
           EVALUATE WS-W
               WHEN 1  PERFORM WIDTH-1
               WHEN 9  PERFORM WIDTH-9
               WHEN 11 PERFORM WIDTH-11
               WHEN 16 PERFORM WIDTH-16
           END-EVALUATE
           MOVE WS-V TO O-VAL
           MOVE WS-P TO O-MP
           INSPECT O-M9 REPLACING ALL LOW-VALUE BY '~'
                                  ALL SPACE BY '_'
           INSPECT O-MX REPLACING ALL LOW-VALUE BY '~'
                                  ALL SPACE BY '_'
           DISPLAY WS-OUT.

       WIDTH-1.
           MOVE WS-BYTES(1:1) TO X1
           IF F1 = 0 MOVE 'T' TO O-EQ0 ELSE MOVE 'F' TO O-EQ0 END-IF
           IF F1 = 1 MOVE 'T' TO O-EQ1 ELSE MOVE 'F' TO O-EQ1 END-IF
           IF F1-ENTER MOVE 'T' TO O-ENTER ELSE MOVE 'F' TO O-ENTER
           END-IF
           IF F1-REENTER MOVE 'T' TO O-REENTER
           ELSE MOVE 'F' TO O-REENTER END-IF
           IF F1 NUMERIC MOVE 'T' TO O-NUM ELSE MOVE 'F' TO O-NUM END-IF
           COMPUTE WS-V = F1
           IF F1 = WS-V MOVE 'T' TO O-EQV ELSE MOVE 'F' TO O-EQV END-IF
           MOVE F1 TO M9-1
           MOVE M9-1 TO O-M9
           MOVE F1 TO MP-1
           MOVE MP-1 TO WS-P
           MOVE FUNCTION HEX-OF(MP-1) TO O-MP-HEX
           MOVE F1 TO MX-1
           MOVE MX-1 TO O-MX.

       WIDTH-9.
           MOVE WS-BYTES(1:9) TO X9
           IF F9 = 0 MOVE 'T' TO O-EQ0 ELSE MOVE 'F' TO O-EQ0 END-IF
           IF F9 = 1 MOVE 'T' TO O-EQ1 ELSE MOVE 'F' TO O-EQ1 END-IF
           IF F9 NUMERIC MOVE 'T' TO O-NUM ELSE MOVE 'F' TO O-NUM END-IF
           COMPUTE WS-V = F9
           IF F9 = WS-V MOVE 'T' TO O-EQV ELSE MOVE 'F' TO O-EQV END-IF
           MOVE F9 TO M9-9
           MOVE M9-9 TO O-M9
           MOVE F9 TO MP-9
           MOVE MP-9 TO WS-P
           MOVE FUNCTION HEX-OF(MP-9) TO O-MP-HEX
           MOVE F9 TO MX-9
           MOVE MX-9 TO O-MX.

       WIDTH-11.
           MOVE WS-BYTES(1:11) TO X11
           IF F11 = 0 MOVE 'T' TO O-EQ0 ELSE MOVE 'F' TO O-EQ0 END-IF
           IF F11 = 1 MOVE 'T' TO O-EQ1 ELSE MOVE 'F' TO O-EQ1 END-IF
           IF F11 NUMERIC MOVE 'T' TO O-NUM ELSE MOVE 'F' TO O-NUM END-IF
           COMPUTE WS-V = F11
           IF F11 = WS-V MOVE 'T' TO O-EQV ELSE MOVE 'F' TO O-EQV END-IF
           MOVE F11 TO M9-11
           MOVE M9-11 TO O-M9
           MOVE F11 TO MP-11
           MOVE MP-11 TO WS-P
           MOVE FUNCTION HEX-OF(MP-11) TO O-MP-HEX
           MOVE F11 TO MX-11
           MOVE MX-11 TO O-MX.

       WIDTH-16.
           MOVE WS-BYTES(1:16) TO X16
           IF F16 = 0 MOVE 'T' TO O-EQ0 ELSE MOVE 'F' TO O-EQ0 END-IF
           IF F16 = 1 MOVE 'T' TO O-EQ1 ELSE MOVE 'F' TO O-EQ1 END-IF
           IF F16 NUMERIC MOVE 'T' TO O-NUM ELSE MOVE 'F' TO O-NUM END-IF
           COMPUTE WS-V = F16
           IF F16 = WS-V MOVE 'T' TO O-EQV ELSE MOVE 'F' TO O-EQV END-IF
           MOVE F16 TO M9-16
           MOVE M9-16 TO O-M9
           MOVE F16 TO MP-16
           MOVE MP-16 TO WS-P
           MOVE FUNCTION HEX-OF(MP-16) TO O-MP-HEX
           MOVE F16 TO MX-16
           MOVE MX-16 TO O-MX.
