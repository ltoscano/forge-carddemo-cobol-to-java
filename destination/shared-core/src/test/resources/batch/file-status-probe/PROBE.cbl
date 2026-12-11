       IDENTIFICATION DIVISION.
       PROGRAM-ID. PROBE.
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT KS-FILE ASSIGN TO KSFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS SEQUENTIAL
                  RECORD KEY   IS KS-KEY
                  FILE STATUS  IS KS-STATUS.
           SELECT KR-FILE ASSIGN TO KRFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS RANDOM
                  RECORD KEY   IS KR-KEY
                  FILE STATUS  IS KR-STATUS.
           SELECT KD-FILE ASSIGN TO KDFILE
                  ORGANIZATION IS INDEXED
                  ACCESS MODE  IS DYNAMIC
                  RECORD KEY   IS KD-KEY
                  FILE STATUS  IS KD-STATUS.
           SELECT PS-FILE ASSIGN TO PSFILE
                  ORGANIZATION IS SEQUENTIAL
                  ACCESS MODE  IS SEQUENTIAL
                  FILE STATUS  IS PS-STATUS.
           SELECT MS-FILE ASSIGN TO MSFILE
                  ORGANIZATION IS SEQUENTIAL
                  FILE STATUS  IS MS-STATUS.
       DATA DIVISION.
       FILE SECTION.
       FD  KS-FILE.
       01  KS-REC.
           05 KS-KEY  PIC X(4).
           05 KS-DATA PIC X(6).
       FD  KR-FILE.
       01  KR-REC.
           05 KR-KEY  PIC X(4).
           05 KR-DATA PIC X(6).
       FD  KD-FILE.
       01  KD-REC.
           05 KD-KEY  PIC X(4).
           05 KD-DATA PIC X(6).
       FD  PS-FILE.
       01  PS-REC     PIC X(10).
       FD  MS-FILE.
       01  MS-REC     PIC X(10).
       WORKING-STORAGE SECTION.
       01  KS-STATUS PIC XX.
       01  KR-STATUS PIC XX.
       01  KD-STATUS PIC XX.
       01  PS-STATUS PIC XX.
       01  MS-STATUS PIC XX.
       PROCEDURE DIVISION.
      * sequential file
           READ PS-FILE
           DISPLAY 'PS READ NOT OPEN         ' PS-STATUS
           CLOSE PS-FILE
           DISPLAY 'PS CLOSE NOT OPEN        ' PS-STATUS
           WRITE PS-REC
           DISPLAY 'PS WRITE NOT OPEN        ' PS-STATUS
           OPEN INPUT MS-FILE
           DISPLAY 'PS OPEN INPUT MISSING    ' MS-STATUS
           OPEN EXTEND MS-FILE
           DISPLAY 'PS OPEN EXTEND MISSING   ' MS-STATUS
           OPEN OUTPUT PS-FILE
           DISPLAY 'PS OPEN OUTPUT           ' PS-STATUS
           OPEN OUTPUT PS-FILE
           DISPLAY 'PS OPEN WHEN OPEN        ' PS-STATUS
           READ PS-FILE
           DISPLAY 'PS READ WHEN OUTPUT      ' PS-STATUS
           MOVE 'AAAA111111' TO PS-REC
           WRITE PS-REC
           DISPLAY 'PS WRITE                 ' PS-STATUS
           CLOSE PS-FILE
           DISPLAY 'PS CLOSE                 ' PS-STATUS
           OPEN EXTEND PS-FILE
           DISPLAY 'PS OPEN EXTEND           ' PS-STATUS
           MOVE 'BBBB222222' TO PS-REC
           WRITE PS-REC
           DISPLAY 'PS WRITE EXTEND          ' PS-STATUS
           CLOSE PS-FILE
           OPEN INPUT PS-FILE
           DISPLAY 'PS OPEN INPUT            ' PS-STATUS
           WRITE PS-REC
           DISPLAY 'PS WRITE WHEN INPUT      ' PS-STATUS
           READ PS-FILE
           DISPLAY 'PS READ 1                ' PS-STATUS ' ' PS-REC
           READ PS-FILE
           DISPLAY 'PS READ 2                ' PS-STATUS ' ' PS-REC
           READ PS-FILE
           DISPLAY 'PS READ 3                ' PS-STATUS
           READ PS-FILE
           DISPLAY 'PS READ AFTER END        ' PS-STATUS
           CLOSE PS-FILE
      * indexed, sequential access
           OPEN INPUT KS-FILE
           DISPLAY 'KS OPEN INPUT MISSING    ' KS-STATUS
           OPEN OUTPUT KS-FILE
           DISPLAY 'KS OPEN OUTPUT           ' KS-STATUS
           MOVE 'BBBB000002' TO KS-REC
           WRITE KS-REC
           DISPLAY 'KS WRITE                 ' KS-STATUS
           MOVE 'AAAA000001' TO KS-REC
           WRITE KS-REC
           DISPLAY 'KS WRITE LOWER KEY       ' KS-STATUS
           MOVE 'BBBB000009' TO KS-REC
           WRITE KS-REC
           DISPLAY 'KS WRITE SAME KEY        ' KS-STATUS
           MOVE 'CCCC000003' TO KS-REC
           WRITE KS-REC
           DISPLAY 'KS WRITE HIGHER KEY      ' KS-STATUS
           CLOSE KS-FILE
           OPEN I-O KS-FILE
           DISPLAY 'KS OPEN I-O              ' KS-STATUS
           MOVE 'BBBB999999' TO KS-REC
           REWRITE KS-REC
           DISPLAY 'KS REWRITE NO READ       ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ 1                ' KS-STATUS ' ' KS-REC
           MOVE 'CCCC999999' TO KS-REC
           REWRITE KS-REC
           DISPLAY 'KS REWRITE OTHER KEY     ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ 2                ' KS-STATUS ' ' KS-REC
           MOVE 'BBBB777777' TO KS-REC
           REWRITE KS-REC
           DISPLAY 'KS REWRITE SAME KEY      ' KS-STATUS
           DELETE KS-FILE
           DISPLAY 'KS DELETE AFTER REWRITE  ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ 3                ' KS-STATUS ' ' KS-REC
           DELETE KS-FILE
           DISPLAY 'KS DELETE AFTER READ     ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ 4                ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ AFTER END        ' KS-STATUS
           MOVE 'BBBB' TO KS-KEY
           START KS-FILE KEY IS >= KS-KEY
           DISPLAY 'KS START GE              ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ AFTER START      ' KS-STATUS ' ' KS-REC
           MOVE 'ZZZZ' TO KS-KEY
           START KS-FILE KEY IS = KS-KEY
           DISPLAY 'KS START EQ NOT FOUND    ' KS-STATUS
           READ KS-FILE
           DISPLAY 'KS READ AFTER FAILED STA ' KS-STATUS
           CLOSE KS-FILE
           OPEN INPUT KS-FILE
           MOVE 'XXXX000000' TO KS-REC
           REWRITE KS-REC
           DISPLAY 'KS REWRITE WHEN INPUT    ' KS-STATUS
           WRITE KS-REC
           DISPLAY 'KS WRITE WHEN INPUT      ' KS-STATUS
           CLOSE KS-FILE
      * indexed, random access
           OPEN OUTPUT KR-FILE
           MOVE 'MMMM000001' TO KR-REC
           WRITE KR-REC
           MOVE 'AAAA000002' TO KR-REC
           WRITE KR-REC
           DISPLAY 'KR WRITE LOWER RANDOM    ' KR-STATUS
           WRITE KR-REC
           DISPLAY 'KR WRITE DUPLICATE       ' KR-STATUS
           CLOSE KR-FILE
           OPEN I-O KR-FILE
           MOVE 'QQQQ' TO KR-KEY
           READ KR-FILE
           DISPLAY 'KR READ NOT FOUND        ' KR-STATUS
           MOVE 'MMMM' TO KR-KEY
           READ KR-FILE
           DISPLAY 'KR READ                  ' KR-STATUS ' ' KR-REC
           MOVE 'AAAA555555' TO KR-REC
           REWRITE KR-REC
           DISPLAY 'KR REWRITE OTHER NO READ ' KR-STATUS
           MOVE 'QQQQ555555' TO KR-REC
           REWRITE KR-REC
           DISPLAY 'KR REWRITE MISSING       ' KR-STATUS
           MOVE 'QQQQ' TO KR-KEY
           DELETE KR-FILE
           DISPLAY 'KR DELETE MISSING        ' KR-STATUS
           MOVE 'MMMM' TO KR-KEY
           DELETE KR-FILE
           DISPLAY 'KR DELETE                ' KR-STATUS
           MOVE 'AAAA' TO KR-KEY
           READ KR-FILE
           DISPLAY 'KR READ AFTER REWRITE    ' KR-STATUS ' ' KR-REC
           CLOSE KR-FILE
           OPEN INPUT KR-FILE
           MOVE 'AAAA' TO KR-KEY
           DELETE KR-FILE
           DISPLAY 'KR DELETE WHEN INPUT     ' KR-STATUS
           CLOSE KR-FILE
      * indexed, dynamic access
           OPEN OUTPUT KD-FILE
           MOVE 'AAAA000001' TO KD-REC
           WRITE KD-REC
           MOVE 'BBBB000002' TO KD-REC
           WRITE KD-REC
           MOVE 'CCCC000003' TO KD-REC
           WRITE KD-REC
           CLOSE KD-FILE
           OPEN INPUT KD-FILE
           READ KD-FILE NEXT
           DISPLAY 'KD READ NEXT AFTER OPEN  ' KD-STATUS ' ' KD-REC
           MOVE 'CCCC' TO KD-KEY
           READ KD-FILE
           DISPLAY 'KD READ KEY              ' KD-STATUS ' ' KD-REC
           READ KD-FILE NEXT
           DISPLAY 'KD READ NEXT AFTER KEY   ' KD-STATUS
           MOVE 'AAAA' TO KD-KEY
           READ KD-FILE
           READ KD-FILE NEXT
           DISPLAY 'KD NEXT AFTER KEY AAAA   ' KD-STATUS ' ' KD-REC
           CLOSE KD-FILE
           STOP RUN.
