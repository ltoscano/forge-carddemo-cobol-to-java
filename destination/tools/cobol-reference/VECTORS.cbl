      *> Reference vectors for the shared core of the destination (foundation step).
      *> Generated once from the list of pictures and usages found in the legacy copybooks and programs;
      *> this file is the artefact. Compile and run: tools/cobol-reference/vectors.sh
       IDENTIFICATION DIVISION.
       PROGRAM-ID. VECTORS.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT VEC-FILE ASSIGN TO "vectors.dat" ORGANIZATION IS SEQUENTIAL.
           SELECT CMP-FILE ASSIGN TO "collation.txt" ORGANIZATION IS LINE SEQUENTIAL.
       DATA DIVISION.
       FILE SECTION.
       FD  VEC-FILE.
       01  VEC-REC.
           05  R-ID       PIC X(24).
           05  R-PIC      PIC X(16).
           05  R-USAGE    PIC X(8).
           05  R-OP       PIC X(8).
           05  R-INPUT    PIC X(32).
           05  R-LEN      PIC 9(2).
           05  R-BYTES    PIC X(20).
           05  R-SHOW     PIC X(24).
           05  FILLER     PIC X(2).
       FD  CMP-FILE.
       01  CMP-REC                PIC X(20).
       WORKING-STORAGE SECTION.
       01  GF-X10.
           05  F-X10      PIC X(10).
       01  GF-X10J.
           05  F-X10J     PIC X(10) JUST RIGHT.
       01  GF-X2J.
           05  F-X2J      PIC X(02) JUST RIGHT.
       01  GF-U4.
           05  F-U4       PIC 9(4).
       01  GF-U11.
           05  F-U11      PIC 9(11).
       01  GF-U16.
           05  F-U16      PIC 9(16).
       01  GF-S4.
           05  F-S4       PIC S9(4).
       01  GF-S4V2.
           05  F-S4V2     PIC S9(4)V99.
       01  GF-S9V2.
           05  F-S9V2     PIC S9(9)V99.
       01  GF-S10V2.
           05  F-S10V2    PIC S9(10)V99.
       01  GF-B-S4.
           05  F-B-S4     PIC S9(4) COMP.
       01  GF-B-S5.
           05  F-B-S5     PIC S9(5) COMP.
       01  GF-B-S9.
           05  F-B-S9     PIC S9(9) COMP.
       01  GF-B-S10V2.
           05  F-B-S10V2  PIC S9(10)V99 COMP.
       01  GF-B-U3.
           05  F-B-U3     PIC 9(3) COMP.
       01  GF-B-U4.
           05  F-B-U4     PIC 9(4) COMP.
       01  GF-B-U9.
           05  F-B-U9     PIC 9(9) COMP.
       01  GF-B-U16.
           05  F-B-U16    PIC 9(16) COMP.
       01  GF-C5-S5.
           05  F-C5-S5    PIC S9(5) COMP-5.
       01  GF-P-S4.
           05  F-P-S4     PIC S9(4) COMP-3.
       01  GF-P-S5.
           05  F-P-S5     PIC S9(5) COMP-3.
       01  GF-P-S9.
           05  F-P-S9     PIC S9(9) COMP-3.
       01  GF-P-S11.
           05  F-P-S11    PIC S9(11) COMP-3.
       01  GF-P-S15.
           05  F-P-S15    PIC S9(15) COMP-3.
       01  GF-P-S9V2.
           05  F-P-S9V2   PIC S9(9)V99 COMP-3.
       01  GF-P-S10V2.
           05  F-P-S10V2  PIC S9(10)V99 COMP-3.
       01  GF-P-U3.
           05  F-P-U3     PIC 9(3) COMP-3.
       01  GF-P-U9.
           05  F-P-U9     PIC 9(9) COMP-3.
       01  GE-1.
           05  E-1        PIC +ZZZ,ZZZ,ZZZ.99.
       01  GE-2.
           05  E-2        PIC +ZZZ,ZZZ,ZZZ.ZZ.
       01  GE-3.
           05  E-3        PIC -ZZZ,ZZZ,ZZZ.ZZ.
       01  GE-4.
           05  E-4        PIC -ZZZZZZZ9.99.
       01  GE-5.
           05  E-5        PIC -ZZZZ9.99.
       01  GE-6.
           05  E-6        PIC -ZZZZZZZZZ9.99.
       01  GE-7.
           05  E-7        PIC ----9.
       01  GE-8.
           05  E-8        PIC 9(9).99-.
       01  GE-9.
           05  E-9        PIC Z(9).99-.
       01  GE-10.
           05  E-10       PIC +99999999.99.
       01  GE-11.
           05  E-11       PIC +9999999999.99.
       01  GE-12.
           05  E-12       PIC +9(06).
       01  GE-13.
           05  E-13       PIC +9(09).
       01  GE-14.
           05  E-14       PIC +9(10).99.
       01  W-SHOW                 PIC -9(17).9(4).
       01  W-KEYS.
           05  FILLER             PIC X(4) VALUE "A   ".
           05  FILLER             PIC X(4) VALUE "a   ".
           05  FILLER             PIC X(4) VALUE "Z   ".
           05  FILLER             PIC X(4) VALUE "z   ".
           05  FILLER             PIC X(4) VALUE "0   ".
           05  FILLER             PIC X(4) VALUE "9   ".
           05  FILLER             PIC X(4) VALUE "    ".
           05  FILLER             PIC X(4) VALUE "-   ".
           05  FILLER             PIC X(4) VALUE "@   ".
           05  FILLER             PIC X(4) VALUE "AB  ".
           05  FILLER             PIC X(4) VALUE "A1  ".
           05  FILLER             PIC X(4) VALUE "1A  ".
           05  FILLER             PIC X(4) VALUE "#   ".
           05  FILLER             PIC X(4) VALUE "$   ".
           05  FILLER             PIC X(4) VALUE ".   ".
           05  FILLER             PIC X(4) VALUE "A B ".
       01  W-KEY-TABLE REDEFINES W-KEYS.
           05  W-KEY              PIC X(4) OCCURS 16 TIMES.
       01  W-I                    PIC 9(2).
       01  W-J                    PIC 9(2).
       01  W-CMP-LINE.
           05  C-I                PIC 9(2).
           05  FILLER             PIC X VALUE SPACE.
           05  C-J                PIC 9(2).
           05  FILLER             PIC X VALUE SPACE.
           05  C-REL              PIC X.
       PROCEDURE DIVISION.
           OPEN OUTPUT VEC-FILE CMP-FILE
           MOVE SPACES TO VEC-REC
           MOVE "ABC" TO F-X10
           MOVE "x10-pad" TO R-ID
           MOVE "X(10)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "ABC" TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GF-X10 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE "ABCDEFGHIJKL" TO F-X10
           MOVE "x10-trunc" TO R-ID
           MOVE "X(10)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "ABCDEFGHIJKL" TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GF-X10 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE "az09 @-#$." TO F-X10
           MOVE "x10-chars" TO R-ID
           MOVE "X(10)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "az09 @-#$." TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GF-X10 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE "ABC" TO F-X10J
           MOVE "x10j-pad" TO R-ID
           MOVE "X(10)J" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "ABC" TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GF-X10J TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE "ABCDEFGHIJKL" TO F-X10J
           MOVE "x10j-trunc" TO R-ID
           MOVE "X(10)J" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "ABCDEFGHIJKL" TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GF-X10J TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE "5" TO F-X2J
           MOVE "x2j-one" TO R-ID
           MOVE "X(02)J" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "5" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-X2J TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234 TO F-U4
           MOVE "u4-1" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-U4 TO R-BYTES
           MOVE F-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456 TO F-U4
           MOVE "u4-2" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-U4 TO R-BYTES
           MOVE F-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -42 TO F-U4
           MOVE "u4-3" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-42" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-U4 TO R-BYTES
           MOVE F-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12.99 TO F-U4
           MOVE "u4-4" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12.99" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-U4 TO R-BYTES
           MOVE F-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO F-U4
           MOVE "u4-5" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-U4 TO R-BYTES
           MOVE F-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345678901 TO F-U11
           MOVE "u11-1" TO R-ID
           MOVE "9(11)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345678901" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-U11 TO R-BYTES
           MOVE F-U11 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456789012 TO F-U11
           MOVE "u11-2" TO R-ID
           MOVE "9(11)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456789012" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-U11 TO R-BYTES
           MOVE F-U11 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234567890123456 TO F-U16
           MOVE "u16-1" TO R-ID
           MOVE "9(16)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234567890123456" TO R-INPUT
           MOVE 16 TO R-LEN
           MOVE GF-U16 TO R-BYTES
           MOVE F-U16 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234 TO F-S4
           MOVE "s4-1" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-S4 TO R-BYTES
           MOVE F-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234 TO F-S4
           MOVE "s4-2" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-S4 TO R-BYTES
           MOVE F-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO F-S4
           MOVE "s4-3" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-S4 TO R-BYTES
           MOVE F-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345 TO F-S4
           MOVE "s4-4" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-S4 TO R-BYTES
           MOVE F-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -5 TO F-S4
           MOVE "s4-5" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-5" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-S4 TO R-BYTES
           MOVE F-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 15.25 TO F-S4V2
           MOVE "s4v2-1" TO R-ID
           MOVE "S9(4)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "15.25" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-S4V2 TO R-BYTES
           MOVE F-S4V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -3.5 TO F-S4V2
           MOVE "s4v2-2" TO R-ID
           MOVE "S9(4)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-3.5" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-S4V2 TO R-BYTES
           MOVE F-S4V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234.567 TO F-S4V2
           MOVE "s4v2-3" TO R-ID
           MOVE "S9(4)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234.567" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-S4V2 TO R-BYTES
           MOVE F-S4V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 98765.43 TO F-S4V2
           MOVE "s4v2-4" TO R-ID
           MOVE "S9(4)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "98765.43" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-S4V2 TO R-BYTES
           MOVE F-S4V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234567.89 TO F-S9V2
           MOVE "s9v2-1" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234567.89" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -0.01 TO F-S9V2
           MOVE "s9v2-2" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-0.01" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345678901.23 TO F-S9V2
           MOVE "s9v2-3" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345678901.23" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 9999999999.99 TO F-S10V2
           MOVE "s10v2-1" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "9999999999.99" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -9999999999.99 TO F-S10V2
           MOVE "s10v2-2" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-9999999999.99" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0.005 TO F-S10V2
           MOVE "s10v2-3" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0.005" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234 TO F-B-S4
           MOVE "b-s4-1" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-S4 TO R-BYTES
           MOVE F-B-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234 TO F-B-S4
           MOVE "b-s4-2" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-S4 TO R-BYTES
           MOVE F-B-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345 TO F-B-S4
           MOVE "b-s4-3" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-S4 TO R-BYTES
           MOVE F-B-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -32768 TO F-B-S4
           MOVE "b-s4-4" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-32768" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-S4 TO R-BYTES
           MOVE F-B-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 99999 TO F-B-S5
           MOVE "b-s5-1" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "99999" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S5 TO R-BYTES
           MOVE F-B-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456 TO F-B-S5
           MOVE "b-s5-2" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S5 TO R-BYTES
           MOVE F-B-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1 TO F-B-S5
           MOVE "b-s5-3" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S5 TO R-BYTES
           MOVE F-B-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456789 TO F-B-S9
           MOVE "b-s9-1" TO R-ID
           MOVE "S9(9)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456789" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S9 TO R-BYTES
           MOVE F-B-S9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1 TO F-B-S9
           MOVE "b-s9-2" TO R-ID
           MOVE "S9(9)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S9 TO R-BYTES
           MOVE F-B-S9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234567890 TO F-B-S9
           MOVE "b-s9-3" TO R-ID
           MOVE "S9(9)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234567890" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-S9 TO R-BYTES
           MOVE F-B-S9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234.56 TO F-B-S10V2
           MOVE "b-s10v2-1" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234.56" TO R-INPUT
           MOVE 8 TO R-LEN
           MOVE GF-B-S10V2 TO R-BYTES
           MOVE F-B-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234.56 TO F-B-S10V2
           MOVE "b-s10v2-2" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234.56" TO R-INPUT
           MOVE 8 TO R-LEN
           MOVE GF-B-S10V2 TO R-BYTES
           MOVE F-B-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 999 TO F-B-U3
           MOVE "b-u3-1" TO R-ID
           MOVE "9(3)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "999" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-U3 TO R-BYTES
           MOVE F-B-U3 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1000 TO F-B-U3
           MOVE "b-u3-2" TO R-ID
           MOVE "9(3)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1000" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-U3 TO R-BYTES
           MOVE F-B-U3 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 9999 TO F-B-U4
           MOVE "b-u4-1" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "9999" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-U4 TO R-BYTES
           MOVE F-B-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -5 TO F-B-U4
           MOVE "b-u4-2" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-5" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-U4 TO R-BYTES
           MOVE F-B-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 65535 TO F-B-U4
           MOVE "b-u4-3" TO R-ID
           MOVE "9(4)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "65535" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-B-U4 TO R-BYTES
           MOVE F-B-U4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 999999999 TO F-B-U9
           MOVE "b-u9-1" TO R-ID
           MOVE "9(9)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "999999999" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-B-U9 TO R-BYTES
           MOVE F-B-U9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234567890123456 TO F-B-U16
           MOVE "b-u16-1" TO R-ID
           MOVE "9(16)" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234567890123456" TO R-INPUT
           MOVE 8 TO R-LEN
           MOVE GF-B-U16 TO R-BYTES
           MOVE F-B-U16 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345 TO F-C5-S5
           MOVE "c5-s5-1" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP-5" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-C5-S5 TO R-BYTES
           MOVE F-C5-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456 TO F-C5-S5
           MOVE "c5-s5-2" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP-5" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-C5-S5 TO R-BYTES
           MOVE F-C5-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -70000 TO F-C5-S5
           MOVE "c5-s5-3" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP-5" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-70000" TO R-INPUT
           MOVE 4 TO R-LEN
           MOVE GF-C5-S5 TO R-BYTES
           MOVE F-C5-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234 TO F-P-S4
           MOVE "p-s4-1" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234" TO R-INPUT
           MOVE 3 TO R-LEN
           MOVE GF-P-S4 TO R-BYTES
           MOVE F-P-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234 TO F-P-S4
           MOVE "p-s4-2" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234" TO R-INPUT
           MOVE 3 TO R-LEN
           MOVE GF-P-S4 TO R-BYTES
           MOVE F-P-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO F-P-S4
           MOVE "p-s4-3" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 3 TO R-LEN
           MOVE GF-P-S4 TO R-BYTES
           MOVE F-P-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12345 TO F-P-S4
           MOVE "p-s4-4" TO R-ID
           MOVE "S9(4)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12345" TO R-INPUT
           MOVE 3 TO R-LEN
           MOVE GF-P-S4 TO R-BYTES
           MOVE F-P-S4 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -12345 TO F-P-S5
           MOVE "p-s5-1" TO R-ID
           MOVE "S9(5)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-12345" TO R-INPUT
           MOVE 3 TO R-LEN
           MOVE GF-P-S5 TO R-BYTES
           MOVE F-P-S5 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456789 TO F-P-S9
           MOVE "p-s9-1" TO R-ID
           MOVE "S9(9)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456789" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GF-P-S9 TO R-BYTES
           MOVE F-P-S9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -987654321 TO F-P-S9
           MOVE "p-s9-2" TO R-ID
           MOVE "S9(9)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-987654321" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GF-P-S9 TO R-BYTES
           MOVE F-P-S9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -12345678901 TO F-P-S11
           MOVE "p-s11-1" TO R-ID
           MOVE "S9(11)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-12345678901" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-P-S11 TO R-BYTES
           MOVE F-P-S11 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456789012345 TO F-P-S15
           MOVE "p-s15-1" TO R-ID
           MOVE "S9(15)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456789012345" TO R-INPUT
           MOVE 8 TO R-LEN
           MOVE GF-P-S15 TO R-BYTES
           MOVE F-P-S15 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234567.89 TO F-P-S9V2
           MOVE "p-s9v2-1" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234567.89" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-P-S9V2 TO R-BYTES
           MOVE F-P-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0.10 TO F-P-S9V2
           MOVE "p-s9v2-2" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0.10" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-P-S9V2 TO R-BYTES
           MOVE F-P-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234.5 TO F-P-S10V2
           MOVE "p-s10v2-1" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234.5" TO R-INPUT
           MOVE 7 TO R-LEN
           MOVE GF-P-S10V2 TO R-BYTES
           MOVE F-P-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -0.01 TO F-P-S10V2
           MOVE "p-s10v2-2" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-0.01" TO R-INPUT
           MOVE 7 TO R-LEN
           MOVE GF-P-S10V2 TO R-BYTES
           MOVE F-P-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123 TO F-P-U3
           MOVE "p-u3-1" TO R-ID
           MOVE "9(3)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-P-U3 TO R-BYTES
           MOVE F-P-U3 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -7 TO F-P-U3
           MOVE "p-u3-2" TO R-ID
           MOVE "9(3)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-7" TO R-INPUT
           MOVE 2 TO R-LEN
           MOVE GF-P-U3 TO R-BYTES
           MOVE F-P-U3 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123456789 TO F-P-U9
           MOVE "p-u9-1" TO R-ID
           MOVE "9(9)" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123456789" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GF-P-U9 TO R-BYTES
           MOVE F-P-U9 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234.5 TO E-1
           MOVE "1-1" TO R-ID
           MOVE "+ZZZ,ZZZ,ZZZ.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234.5" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-1 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -42.1 TO E-1
           MOVE "1-2" TO R-ID
           MOVE "+ZZZ,ZZZ,ZZZ.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-42.1" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-1 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO E-1
           MOVE "1-3" TO R-ID
           MOVE "+ZZZ,ZZZ,ZZZ.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-1 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO E-2
           MOVE "2-1" TO R-ID
           MOVE "+ZZZ,ZZZ,ZZZ.ZZ" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-2 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234567.891 TO E-2
           MOVE "2-2" TO R-ID
           MOVE "+ZZZ,ZZZ,ZZZ.ZZ" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234567.891" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-2 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234567.89 TO E-3
           MOVE "3-1" TO R-ID
           MOVE "-ZZZ,ZZZ,ZZZ.ZZ" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234567.89" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-3 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0.05 TO E-3
           MOVE "3-2" TO R-ID
           MOVE "-ZZZ,ZZZ,ZZZ.ZZ" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0.05" TO R-INPUT
           MOVE 15 TO R-LEN
           MOVE GE-3 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -5.5 TO E-4
           MOVE "4-1" TO R-ID
           MOVE "-ZZZZZZZ9.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-5.5" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GE-4 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 5.5 TO E-4
           MOVE "4-2" TO R-ID
           MOVE "-ZZZZZZZ9.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "5.5" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GE-4 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -12345.678 TO E-5
           MOVE "5-1" TO R-ID
           MOVE "-ZZZZ9.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-12345.678" TO R-INPUT
           MOVE 9 TO R-LEN
           MOVE GE-5 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 7 TO E-5
           MOVE "5-2" TO R-ID
           MOVE "-ZZZZ9.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "7" TO R-INPUT
           MOVE 9 TO R-LEN
           MOVE GE-5 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234567890.12 TO E-6
           MOVE "6-1" TO R-ID
           MOVE "-ZZZZZZZZZ9.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234567890.12" TO R-INPUT
           MOVE 14 TO R-LEN
           MOVE GE-6 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -12 TO E-7
           MOVE "7-1" TO R-ID
           MOVE "----9" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-12" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GE-7 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 12 TO E-7
           MOVE "7-2" TO R-ID
           MOVE "----9" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "12" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GE-7 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO E-7
           MOVE "7-3" TO R-ID
           MOVE "----9" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 5 TO R-LEN
           MOVE GE-7 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1.5 TO E-8
           MOVE "8-1" TO R-ID
           MOVE "9(9).99-" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1.5" TO R-INPUT
           MOVE 13 TO R-LEN
           MOVE GE-8 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1.5 TO E-8
           MOVE "8-2" TO R-ID
           MOVE "9(9).99-" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1.5" TO R-INPUT
           MOVE 13 TO R-LEN
           MOVE GE-8 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1.5 TO E-9
           MOVE "9-1" TO R-ID
           MOVE "Z(9).99-" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1.5" TO R-INPUT
           MOVE 13 TO R-LEN
           MOVE GE-9 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 0 TO E-9
           MOVE "9-2" TO R-ID
           MOVE "Z(9).99-" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "0" TO R-INPUT
           MOVE 13 TO R-LEN
           MOVE GE-9 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234.56 TO E-10
           MOVE "10-1" TO R-ID
           MOVE "+99999999.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234.56" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GE-10 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 1234.56 TO E-10
           MOVE "10-2" TO R-ID
           MOVE "+99999999.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "1234.56" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GE-10 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 9999999999.99 TO E-11
           MOVE "11-1" TO R-ID
           MOVE "+9999999999.99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "9999999999.99" TO R-INPUT
           MOVE 14 TO R-LEN
           MOVE GE-11 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -123 TO E-12
           MOVE "12-1" TO R-ID
           MOVE "+9(06)" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-123" TO R-INPUT
           MOVE 7 TO R-LEN
           MOVE GE-12 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 123 TO E-12
           MOVE "12-2" TO R-ID
           MOVE "+9(06)" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "123" TO R-INPUT
           MOVE 7 TO R-LEN
           MOVE GE-12 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE 42 TO E-13
           MOVE "13-1" TO R-ID
           MOVE "+9(09)" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "42" TO R-INPUT
           MOVE 10 TO R-LEN
           MOVE GE-13 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           MOVE -1234567890.123 TO E-14
           MOVE "14-1" TO R-ID
           MOVE "+9(10).99" TO R-PIC
           MOVE "EDITED" TO R-USAGE
           MOVE "MOVE" TO R-OP
           MOVE "-1234567890.123" TO R-INPUT
           MOVE 14 TO R-LEN
           MOVE GE-14 TO R-BYTES
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S10V2 ROUNDED =
               0.005
           MOVE "s10v2-round-up" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "0.005" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S10V2 ROUNDED =
               -0.005
           MOVE "s10v2-round-neg" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "-0.005" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S10V2 ROUNDED =
               2.345
           MOVE "s10v2-round-2345" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "2.345" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S10V2 ROUNDED =
               -2.345
           MOVE "s10v2-round-neg2345" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "-2.345" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S10V2 ROUNDED =
               2.344
           MOVE "s10v2-round-2344" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "2.344" TO R-INPUT
           MOVE 12 TO R-LEN
           MOVE GF-S10V2 TO R-BYTES
           MOVE F-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-P-S9V2 ROUNDED =
               -1.995
           MOVE "p-s9v2-round" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "-1.995" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-P-S9V2 TO R-BYTES
           MOVE F-P-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S9V2 =
               1000.00 * 12.50 / 1200
           MOVE "int-1" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "1000.00*12.50/1200" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S9V2 =
               2500.75 * 18.99 / 1200
           MOVE "int-2" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "2500.75*18.99/1200" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S9V2 =
               -150.25 * 24.00 / 1200
           MOVE "int-3" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "-150.25*24.00/1200" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S9V2 ROUNDED =
               -150.25 * 24.00 / 1200
           MOVE "int-3-rounded" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "ROUNDED" TO R-OP
           MOVE "-150.25*24.00/1200" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S9V2 =
               999999999.99 * 99.99 / 1200
           MOVE "int-4" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "999999999.99*99.99/1200" TO R-INPUT
           MOVE 11 TO R-LEN
           MOVE GF-S9V2 TO R-BYTES
           MOVE F-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-S4V2 =
               9999.99 + 0.01
           MOVE "add-overflow" TO R-ID
           MOVE "S9(4)V99" TO R-PIC
           MOVE "DISPLAY" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "9999.99+0.01" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-S4V2 TO R-BYTES
           MOVE F-S4V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-P-S9V2 =
               0.10 - 0.25
           MOVE "sub-neg" TO R-ID
           MOVE "S9(9)V99" TO R-PIC
           MOVE "COMP-3" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "0.10-0.25" TO R-INPUT
           MOVE 6 TO R-LEN
           MOVE GF-P-S9V2 TO R-BYTES
           MOVE F-P-S9V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           MOVE SPACES TO VEC-REC
           COMPUTE F-B-S10V2 =
               1.11 * 1.11
           MOVE "mul-trunc" TO R-ID
           MOVE "S9(10)V99" TO R-PIC
           MOVE "COMP" TO R-USAGE
           MOVE "COMPUTE" TO R-OP
           MOVE "1.11*1.11" TO R-INPUT
           MOVE 8 TO R-LEN
           MOVE GF-B-S10V2 TO R-BYTES
           MOVE F-B-S10V2 TO W-SHOW
           MOVE W-SHOW TO R-SHOW
           WRITE VEC-REC
           PERFORM VARYING W-I FROM 1 BY 1 UNTIL W-I > 16
             PERFORM VARYING W-J FROM 1 BY 1 UNTIL W-J > 16
               MOVE W-I TO C-I
               MOVE W-J TO C-J
               EVALUATE TRUE
                 WHEN W-KEY(W-I) < W-KEY(W-J) MOVE "<" TO C-REL
                 WHEN W-KEY(W-I) = W-KEY(W-J) MOVE "=" TO C-REL
                 WHEN OTHER MOVE ">" TO C-REL
               END-EVALUATE
               WRITE CMP-REC FROM W-CMP-LINE
             END-PERFORM
           END-PERFORM
           CLOSE VEC-FILE CMP-FILE
           STOP RUN.
