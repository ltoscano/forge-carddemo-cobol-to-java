*> What DISPLAY shows for the numeric items the online programs of CardDemo display (issue #108).
*> Every line of inputs.txt: columns 1-14 the kind of item (its PICTURE and USAGE), column 16 on a signed decimal
*> value. The value is moved to an item of that kind, then displayed between brackets, so that the line shows every
*> character DISPLAY writes. The kind RESP-REAS also runs the statement of eight online programs,
*> DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD (legacy/app/cbl/COBIL00C.cbl:366), with both items set to the value.
IDENTIFICATION DIVISION.
PROGRAM-ID. DISPLAYP.
ENVIRONMENT DIVISION.
INPUT-OUTPUT SECTION.
FILE-CONTROL.
    SELECT INFILE ASSIGN TO INFILE ORGANIZATION IS LINE SEQUENTIAL.
DATA DIVISION.
FILE SECTION.
FD INFILE.
01 IN-LINE.
   05 IN-KIND        PIC X(14).
   05 FILLER         PIC X(01).
   05 IN-VALUE       PIC X(25).
WORKING-STORAGE SECTION.
01 WS-EOF            PIC X VALUE 'N'.
01 WS-NUM            PIC S9(16)V99 COMP-3.
01 WS-RESP-CD        PIC S9(09) COMP VALUE ZEROS.
01 WS-REAS-CD        PIC S9(09) COMP VALUE ZEROS.
01 B-S9-4            PIC S9(04) COMP.
01 B-S9-8            PIC S9(08) COMP.
01 B-9-9             PIC 9(09) COMP.
01 D-9-2             PIC 9(02).
01 D-9-5             PIC 9(05).
01 D-9-9             PIC 9(09).
01 D-S9-9            PIC S9(09).
01 D-S9-10V99        PIC S9(10)V99.
01 P-S9-15           PIC S9(15) COMP-3.
01 P-S9-9V99         PIC S9(09)V99 COMP-3.
01 P-9-5             PIC 9(05) COMP-3.
PROCEDURE DIVISION.
    OPEN INPUT INFILE
    PERFORM UNTIL WS-EOF = 'Y'
        READ INFILE
            AT END MOVE 'Y' TO WS-EOF
            NOT AT END PERFORM SHOW-ONE
        END-READ
    END-PERFORM
    CLOSE INFILE
    STOP RUN.
SHOW-ONE.
    COMPUTE WS-NUM = FUNCTION NUMVAL(IN-VALUE)
    EVALUATE IN-KIND
        WHEN 'S9(09) COMP'
            MOVE WS-NUM TO WS-RESP-CD
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' WS-RESP-CD ']'
        WHEN 'S9(04) COMP'
            MOVE WS-NUM TO B-S9-4
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' B-S9-4 ']'
        WHEN 'S9(08) COMP'
            MOVE WS-NUM TO B-S9-8
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' B-S9-8 ']'
        WHEN '9(09) COMP'
            MOVE WS-NUM TO B-9-9
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' B-9-9 ']'
        WHEN '9(02)'
            MOVE WS-NUM TO D-9-2
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' D-9-2 ']'
        WHEN '9(05)'
            MOVE WS-NUM TO D-9-5
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' D-9-5 ']'
        WHEN '9(09)'
            MOVE WS-NUM TO D-9-9
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' D-9-9 ']'
        WHEN 'S9(09)'
            MOVE WS-NUM TO D-S9-9
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' D-S9-9 ']'
        WHEN 'S9(10)V99'
            MOVE WS-NUM TO D-S9-10V99
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' D-S9-10V99 ']'
        WHEN 'S9(15) COMP-3'
            MOVE WS-NUM TO P-S9-15
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' P-S9-15 ']'
        WHEN 'S9(09)V99 C-3'
            MOVE WS-NUM TO P-S9-9V99
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' P-S9-9V99 ']'
        WHEN '9(05) COMP-3'
            MOVE WS-NUM TO P-9-5
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' [' P-9-5 ']'
        WHEN 'RESP-REAS'
            MOVE WS-NUM TO WS-RESP-CD WS-REAS-CD
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' ['
                    'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD ']'
        WHEN OTHER
            DISPLAY IN-KIND ' ' IN-VALUE(1:15) ' unknown kind'
    END-EVALUATE.
