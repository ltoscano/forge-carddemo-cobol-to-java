       IDENTIFICATION DIVISION.
       PROGRAM-ID. PROBE.
       DATA DIVISION.
       WORKING-STORAGE SECTION.
       01 WS-TS.
          10 TS-YYYY PIC 9(04).
          10 FILLER  PIC X VALUE '-'.
          10 TS-MM   PIC 9(02).
          10 FILLER  PIC X VALUE '-'.
          10 TS-DD   PIC 9(02).
       01 WS-D.
          10 D-MM PIC 9(02).
          10 FILLER PIC X VALUE '/'.
          10 D-DD PIC 9(02).
          10 FILLER PIC X VALUE '/'.
          10 D-YY PIC 9(02).
       01 SRC PIC X(10) VALUE LOW-VALUES.
       01 OUT8 PIC X(08).
       PROCEDURE DIVISION.
           MOVE SRC TO WS-TS
           MOVE TS-YYYY(3:2) TO D-YY
           MOVE TS-MM TO D-MM
           MOVE TS-DD TO D-DD
           MOVE WS-D TO OUT8
           DISPLAY FUNCTION HEX-OF(OUT8)
           STOP RUN.
