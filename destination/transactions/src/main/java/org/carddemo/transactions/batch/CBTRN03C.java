package org.carddemo.transactions.batch;

import java.math.BigDecimal;
import java.util.Arrays;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.BatchParagraphs;
import org.carddemo.sharedcore.batch.FileStatus;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.online.Display;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.transactions.data.TranCatRecord;
import org.carddemo.transactions.data.TranTypeRecord;
import org.carddemo.transactions.data.TransactionFiles;

/**
 * CBTRN03C, "Print the transaction detail report" ({@code legacy/app/cbl/CBTRN03C.cbl}). It reads the date range of
 * DATEPARM, then the daily transaction file TRANFILE (sorted by card number by the job TRANREPT), and for every
 * transaction looks up its card in CARDXREF (on a change of card), its type in TRANTYPE and its category in TRANCATG,
 * and writes a detail line to the report TRANREPT, with page headers every 20 lines, a total per card ("Account
 * Total") and, at the end, a page total and a grand total.
 *
 * <p>Oddities kept, as the source has them:
 * <ul>
 *   <li>The date filter ({@code CBTRN03C.cbl:173-178}) is an IF whose ELSE is NEXT SENTENCE: the next sentence is
 *       the one after the period that ends the PERFORM UNTIL ({@code :206}), so the first transaction outside the
 *       range ends the loop, and the program closes its files and ends normally, with no total written
 *       ({@code references/cases/CBTRN03C/date-outside-range}, decision R10). An empty TRANFILE ends the loop the
 *       same way: TRAN-PROC-TS still holds spaces, which compare below the start date.</li>
 *   <li>After the READ that reached the end of TRANFILE, the loop adds the amount of the last transaction once more
 *       to the page and account totals ({@code :198-201}) before writing the page total and the grand total; the
 *       account total of the last card is never written.</li>
 *   <li>1110-WRITE-PAGE-TOTALS and 1120-WRITE-ACCOUNT-TOTALS each write a line of dashes after their total
 *       ({@code :300-301}, {@code :312-313}).</li>
 *   <li>The lookups abend on a key not found (INVALID KEY, {@code :484-512}); any other status of those READs is not
 *       tested, and the program goes on with what the record held before.</li>
 * </ul>
 *
 * <p>Paragraph names are the COBOL ones. TRANFILE, DATEPARM and TRANREPT are {@link SequentialFile}s of the shared
 * core (DATEPARM and TRANREPT as text, decision D10); TRANTYPE and TRANCATG, files of this context, are
 * {@link IndexedFile}s over {@link TransactionFiles}; CARDXREF, a file of context cards, is declared from its
 * {@code api} ({@link IndexedFile#randomInput}). 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM are those of
 * {@link BatchParagraphs}.
 */
public final class CBTRN03C implements BatchProgram {

    /** TRAN-RECORD of CVTRA05Y ({@code legacy/app/cpy/CVTRA05Y.cpy:4-18}), 350 bytes. */
    private static final RecordLayout TRAN_RECORD = RecordLayout.of("CVTRA05Y:TRAN-RECORD");
    private static final RecordLayout.Element TRAN_ID = TRAN_RECORD.element("TRAN-ID");
    private static final RecordLayout.Element TRAN_TYPE_CD = TRAN_RECORD.element("TRAN-TYPE-CD");
    private static final RecordLayout.Element TRAN_CAT_CD = TRAN_RECORD.element("TRAN-CAT-CD");
    private static final RecordLayout.Element TRAN_SOURCE = TRAN_RECORD.element("TRAN-SOURCE");
    private static final RecordLayout.Element TRAN_AMT = TRAN_RECORD.element("TRAN-AMT");
    private static final RecordLayout.Element TRAN_CARD_NUM = TRAN_RECORD.element("TRAN-CARD-NUM");
    private static final RecordLayout.Element TRAN_PROC_TS = TRAN_RECORD.element("TRAN-PROC-TS");

    /** FD-TRANFILE-REC: FD-TRANS-DATA X(304), FD-TRAN-PROC-TS X(26), FD-FILLER X(20) ({@code CBTRN03C.cbl:62-65}). */
    private static final int FD_TRANFILE_REC_LENGTH = 304 + 26 + 20;
    /** FD-REPTFILE-REC X(133) ({@code CBTRN03C.cbl:85}). */
    private static final int FD_REPTFILE_REC_LENGTH = 133;
    /** FD-DATEPARM-REC X(80) ({@code CBTRN03C.cbl:88}). */
    private static final int FD_DATEPARM_REC_LENGTH = 80;
    /** WS-DATEPARM-RECORD: WS-START-DATE X(10), FILLER X(01), WS-END-DATE X(10) ({@code CBTRN03C.cbl:122-125}). */
    private static final int WS_DATEPARM_RECORD_LENGTH = 21;

    /** WS-PAGE-TOTAL, WS-ACCOUNT-TOTAL, WS-GRAND-TOTAL PIC S9(09)V99 ({@code CBTRN03C.cbl:134-136}). */
    private static final FieldType WS_TOTAL_TYPE = FieldType.of("S9(09)V99", Usage.DISPLAY);
    private static final String WS_TOTAL_PICTURE = "S9(09)V99";
    /** TRAN-AMT PIC S9(09)V99 ({@code CVTRA05Y.cpy:10}). */
    private static final String TRAN_AMT_PICTURE = "S9(09)V99";
    /** TRAN-REPORT-AMT ({@code CVTRA07Y.cpy:37}). */
    private static final String TRAN_REPORT_AMT_PICTURE = "-ZZZ,ZZZ,ZZZ.ZZ";
    /** REPT-PAGE-TOTAL, REPT-ACCOUNT-TOTAL, REPT-GRAND-TOTAL ({@code CVTRA07Y.cpy:63, 69, 75}). */
    private static final String REPT_TOTAL_PICTURE = "+ZZZ,ZZZ,ZZZ.ZZ";

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final byte EBCDIC_SPACE = 0x40;

    @Override
    public String name() {
        return "CBTRN03C";
    }

    @Override
    public int run(JobStep step) {
        return new Run(step).procedure();
    }

    /** The WORKING-STORAGE of one execution ({@code CBTRN03C.cbl:90-156}). */
    private static final class Run {

        private final JobStep step;
        // FILE-CONTROL, CBTRN03C.cbl:28-57
        private final SequentialFile transactFile;                          // TRANSACT-FILE (TRANFILE), SEQUENTIAL
        private final IndexedFile<String, CardCrossReference> xrefFile;     // XREF-FILE (CARDXREF), RANDOM by FD-XREF-CARD-NUM
        private final IndexedFile<String, TranTypeRecord> trantypeFile;     // TRANTYPE-FILE, RANDOM by FD-TRAN-TYPE
        private final IndexedFile<TranCatRecord.Key, TranCatRecord> trancatgFile;  // TRANCATG-FILE, RANDOM by FD-TRAN-CAT-KEY
        private final SequentialFile reportFile;                            // REPORT-FILE (TRANREPT), SEQUENTIAL
        private final SequentialFile dateParmsFile;                         // DATE-PARMS-FILE (DATEPARM), SEQUENTIAL

        // TRAN-RECORD (CVTRA05Y): its bytes, as READ ... INTO leaves them; no VALUE, spaces until the first READ
        private byte[] tranRecord = spaces(TRAN_RECORD.length());
        private String tranfileStatus = "  ";      // TRANFILE-STATUS X(2)
        // CARD-XREF-RECORD (CVACT03Y): only XREF-ACCT-ID is used
        private long xrefAcctId;                   // XREF-ACCT-ID 9(11)
        private String cardxrefStatus = "  ";      // CARDXREF-STATUS X(2)
        // TRAN-TYPE-RECORD (CVTRA03Y): only TRAN-TYPE-DESC is used
        private String tranTypeDesc = Text.spaces(50);      // TRAN-TYPE-DESC X(50)
        private String trantypeStatus = "  ";      // TRANTYPE-STATUS X(2)
        // TRAN-CAT-RECORD (CVTRA04Y): only TRAN-CAT-TYPE-DESC is used
        private String tranCatTypeDesc = Text.spaces(50);   // TRAN-CAT-TYPE-DESC X(50)
        private String trancatgStatus = "  ";      // TRANCATG-STATUS X(2)
        // CVTRA07Y: REPT-START-DATE and REPT-END-DATE of REPORT-NAME-HEADER, VALUE SPACES
        private String reptStartDate = Text.spaces(10);
        private String reptEndDate = Text.spaces(10);
        private String tranreptStatus = "  ";      // TRANREPT-STATUS X(2)
        private String dateparmStatus = "  ";      // DATEPARM-STATUS X(2)
        // WS-DATEPARM-RECORD, no VALUE: spaces
        private String wsDateparmRecord = Text.spaces(WS_DATEPARM_RECORD_LENGTH);
        // WS-REPORT-VARS
        private String wsFirstTime = "Y";          // WS-FIRST-TIME X VALUE 'Y'
        private long wsLineCounter = 0;            // WS-LINE-COUNTER 9(09) COMP-3 VALUE 0
        private final long wsPageSize = 20;        // WS-PAGE-SIZE 9(03) COMP-3 VALUE 20
        private BigDecimal wsPageTotal = BigDecimal.ZERO.setScale(2);     // WS-PAGE-TOTAL S9(09)V99 VALUE 0
        private BigDecimal wsAccountTotal = BigDecimal.ZERO.setScale(2);  // WS-ACCOUNT-TOTAL S9(09)V99 VALUE 0
        private BigDecimal wsGrandTotal = BigDecimal.ZERO.setScale(2);    // WS-GRAND-TOTAL S9(09)V99 VALUE 0
        private String wsCurrCardNum = Text.spaces(16);   // WS-CURR-CARD-NUM X(16) VALUE SPACES
        private String ioStatus = "  ";            // IO-STATUS X(2)
        private int applResult;                    // APPL-RESULT S9(9) COMP
        private String endOfFile = "N";            // END-OF-FILE X(01) VALUE 'N'
        // the keys of the FDs, moved before each READ by key
        private String fdXrefCardNum = Text.spaces(16);   // FD-XREF-CARD-NUM X(16)
        private String fdTranType = Text.spaces(2);       // FD-TRAN-TYPE X(02)
        private String fdTranTypeCd = Text.spaces(2);     // FD-TRAN-TYPE-CD X(02) of FD-TRAN-CAT-KEY
        private int fdTranCatCd;                          // FD-TRAN-CAT-CD 9(04) of FD-TRAN-CAT-KEY

        Run(JobStep step) {
            this.step = step;
            this.transactFile = SequentialFile.fixed(step, "TRANFILE", FD_TRANFILE_REC_LENGTH);
            this.xrefFile = IndexedFile.randomInput(step, "CARDXREF",
                    CardCrossReferences.inBatch(step.database())::readByCardNumber);
            this.trantypeFile = IndexedFile.of(step, TransactionFiles.tranType(step.database(), "TRANTYPE"),
                    AccessMode.RANDOM, TranTypeRecord::tranType);
            this.trancatgFile = IndexedFile.of(step, TransactionFiles.tranCat(step.database(), "TRANCATG"),
                    AccessMode.RANDOM, TranCatRecord::key);
            this.reportFile = SequentialFile.fixed(step, "TRANREPT", FD_REPTFILE_REC_LENGTH);
            this.dateParmsFile = SequentialFile.fixed(step, "DATEPARM", FD_DATEPARM_REC_LENGTH);
        }

        private boolean applAok() {                // 88 APPL-AOK VALUE 0
            return applResult == 0;
        }

        private boolean applEof() {                // 88 APPL-EOF VALUE 16
            return applResult == 16;
        }

        /** The PROCEDURE DIVISION up to GOBACK, {@code CBTRN03C.cbl:159-217}. */
        int procedure() {
            display("START OF EXECUTION OF PROGRAM CBTRN03C");
            tranfileOpen0000();
            reptfileOpen0100();
            cardxrefOpen0200();
            trantypeOpen0300();
            trancatgOpen0400();
            dateparmOpen0500();

            dateparmRead0550();

            mainLoop:
            while (!endOfFile.equals("Y")) {
                if (endOfFile.equals("N")) {
                    tranfileGetNext1000();
                    String procDate = tranProcTs().substring(0, 10);      // TRAN-PROC-TS (1:10)
                    if (Comparators.characters().compare(procDate, wsStartDate()) >= 0
                            && Comparators.characters().compare(procDate, wsEndDate()) <= 0) {
                        // CONTINUE
                    } else {
                        break mainLoop;    // NEXT SENTENCE: to the sentence after the END-PERFORM (CBTRN03C.cbl:206-208)
                    }
                    if (endOfFile.equals("N")) {
                        display(CodePage.CP037.decode(tranRecord));      // DISPLAY TRAN-RECORD
                        if (!wsCurrCardNum.equals(tranCardNum())) {
                            if (wsFirstTime.equals("N")) {
                                writeAccountTotals1120();
                            }
                            wsCurrCardNum = tranCardNum();
                            fdXrefCardNum = tranCardNum();
                            lookupXref1500A();
                        }
                        fdTranType = tranTypeCd();
                        lookupTrantype1500B();
                        fdTranTypeCd = tranTypeCd();
                        fdTranCatCd = tranCatCd();
                        lookupTrancatg1500C();
                        writeTransactionReport1100();
                    } else {
                        display(Display.line("TRAN-AMT ", Display.numeric(tranAmt(), TRAN_AMT_PICTURE, Usage.DISPLAY)));
                        display(Display.line("WS-PAGE-TOTAL", Display.numeric(wsPageTotal, WS_TOTAL_PICTURE, Usage.DISPLAY)));
                        BigDecimal tranAmt = tranAmt();                   // ADD TRAN-AMT TO WS-PAGE-TOTAL WS-ACCOUNT-TOTAL
                        wsPageTotal = addTo(wsPageTotal, tranAmt);
                        wsAccountTotal = addTo(wsAccountTotal, tranAmt);
                        writePageTotals1110();
                        writeGrandTotals1110();
                    }
                }
            }

            tranfileClose9000();
            reptfileClose9100();
            cardxrefClose9200();
            trantypeClose9300();
            trancatgClose9400();
            dateparmClose9500();

            display("END OF EXECUTION OF PROGRAM CBTRN03C");

            return 0;                              // GOBACK; RETURN-CODE is never set
        }

        /** 0550-DATEPARM-READ, {@code CBTRN03C.cbl:220-243}. */
        private void dateparmRead0550() {
            dateparmStatus = dateParmsFile.read();          // READ DATE-PARMS-FILE INTO WS-DATEPARM-RECORD
            dateParmsFile.recordRead().ifPresent(r ->
                    wsDateparmRecord = Text.move(CodePage.CP037.decode(r), WS_DATEPARM_RECORD_LENGTH));
            if (dateparmStatus.equals("00")) {
                applResult = 0;
            } else if (dateparmStatus.equals("10")) {
                applResult = 16;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                display("Reporting from " + wsStartDate() + " to " + wsEndDate());
            } else {
                if (applEof()) {
                    endOfFile = "Y";
                } else {
                    display("ERROR READING DATEPARM FILE");
                    ioStatus = dateparmStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 1000-TRANFILE-GET-NEXT, {@code CBTRN03C.cbl:248-272}. */
        private void tranfileGetNext1000() {
            tranfileStatus = transactFile.read();           // READ TRANSACT-FILE INTO TRAN-RECORD
            transactFile.recordRead().ifPresent(r -> tranRecord = r);
            if (tranfileStatus.equals("00")) {
                applResult = 0;
            } else if (tranfileStatus.equals("10")) {
                applResult = 16;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                if (applEof()) {
                    endOfFile = "Y";
                } else {
                    display("ERROR READING TRANSACTION FILE");
                    ioStatus = tranfileStatus;
                    displayIoStatus9910();
                    abendProgram9999();
                }
            }
        }

        /** 1100-WRITE-TRANSACTION-REPORT, {@code CBTRN03C.cbl:274-290}. */
        private void writeTransactionReport1100() {
            if (wsFirstTime.equals("Y")) {
                wsFirstTime = "N";
                reptStartDate = wsStartDate();
                reptEndDate = wsEndDate();
                writeHeaders1120();
            }

            if (wsLineCounter % wsPageSize == 0) {           // FUNCTION MOD(WS-LINE-COUNTER, WS-PAGE-SIZE) = 0
                writePageTotals1110();
                writeHeaders1120();
            }

            BigDecimal tranAmt = tranAmt();                   // ADD TRAN-AMT TO WS-PAGE-TOTAL WS-ACCOUNT-TOTAL
            wsPageTotal = addTo(wsPageTotal, tranAmt);
            wsAccountTotal = addTo(wsAccountTotal, tranAmt);
            writeDetail1120();
        }

        /** 1110-WRITE-PAGE-TOTALS, {@code CBTRN03C.cbl:293-304}. */
        private void writePageTotals1110() {
            // REPORT-PAGE-TOTALS (CVTRA07Y.cpy:59-63)
            writeReportRec1111(Text.move("Page Total", 11) + ".".repeat(86) +NumericEdit.format(wsPageTotal, REPT_TOTAL_PICTURE));
            wsGrandTotal = addTo(wsGrandTotal, wsPageTotal);
            wsPageTotal = BigDecimal.ZERO.setScale(2);
            wsLineCounter += 1;
            writeReportRec1111(transactionHeader2());
            wsLineCounter += 1;
        }

        /** 1120-WRITE-ACCOUNT-TOTALS, {@code CBTRN03C.cbl:306-316}. */
        private void writeAccountTotals1120() {
            // REPORT-ACCOUNT-TOTALS (CVTRA07Y.cpy:65-69)
            writeReportRec1111("Account Total" + ".".repeat(84) + NumericEdit.format(wsAccountTotal, REPT_TOTAL_PICTURE));
            wsAccountTotal = BigDecimal.ZERO.setScale(2);
            wsLineCounter += 1;
            writeReportRec1111(transactionHeader2());
            wsLineCounter += 1;
        }

        /** 1110-WRITE-GRAND-TOTALS, {@code CBTRN03C.cbl:318-322}. */
        private void writeGrandTotals1110() {
            // REPORT-GRAND-TOTALS (CVTRA07Y.cpy:71-75)
            writeReportRec1111("Grand Total" + ".".repeat(86) + NumericEdit.format(wsGrandTotal, REPT_TOTAL_PICTURE));
        }

        /** 1120-WRITE-HEADERS, {@code CBTRN03C.cbl:324-341}. */
        private void writeHeaders1120() {
            writeReportRec1111(reportNameHeader());
            wsLineCounter += 1;

            writeReportRec1111(Text.spaces(FD_REPTFILE_REC_LENGTH));      // WS-BLANK-LINE X(133) VALUE SPACES
            wsLineCounter += 1;

            writeReportRec1111(transactionHeader1());
            wsLineCounter += 1;

            writeReportRec1111(transactionHeader2());
            wsLineCounter += 1;
        }

        /**
         * 1111-WRITE-REPORT-REC, {@code CBTRN03C.cbl:343-359}, after the MOVE of a group to FD-REPTFILE-REC: the group
         * is moved as characters, padded with spaces to 133 (every group of CVTRA07Y is shorter, but HEADER-2).
         */
        private void writeReportRec1111(String group) {
            String fdReptfileRec = Text.move(group, FD_REPTFILE_REC_LENGTH);
            tranreptStatus = reportFile.write(CodePage.CP037.encode(fdReptfileRec));
            if (tranreptStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display("ERROR WRITING REPTFILE");
                ioStatus = tranreptStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 1120-WRITE-DETAIL, {@code CBTRN03C.cbl:361-374}: TRANSACTION-DETAIL-REPORT ({@code CVTRA07Y.cpy:20-38}). */
        private void writeDetail1120() {
            // INITIALIZE TRANSACTION-DETAIL-REPORT, then every field but the FILLERs is moved: nothing of the
            // INITIALIZE is left in the line
            String detail = Text.move(CodePage.CP037.decode(field(TRAN_ID)), 16)       // TRAN-REPORT-TRANS-ID X(16)
                    + " "
                    + NumericDisplay.unsigned(xrefAcctId, 11)                         // TRAN-REPORT-ACCOUNT-ID X(11)
                    + " "
                    + Text.move(tranTypeCd(), 2)                                      // TRAN-REPORT-TYPE-CD X(02)
                    + "-"
                    + Text.move(tranTypeDesc, 15)                                     // TRAN-REPORT-TYPE-DESC X(15)
                    + " "
                    + NumericDisplay.unsigned(tranCatCd(), 4)                         // TRAN-REPORT-CAT-CD 9(04)
                    + "-"
                    + Text.move(tranCatTypeDesc, 29)                                  // TRAN-REPORT-CAT-DESC X(29)
                    + " "
                    + Text.move(CodePage.CP037.decode(field(TRAN_SOURCE)), 10)        // TRAN-REPORT-SOURCE X(10)
                    + "    "
                    + NumericEdit.format(tranAmt(), TRAN_REPORT_AMT_PICTURE)          // TRAN-REPORT-AMT
                    + "  ";
            writeReportRec1111(detail);
            wsLineCounter += 1;
        }

        /** 0000-TRANFILE-OPEN, {@code CBTRN03C.cbl:376-392}. */
        private void tranfileOpen0000() {
            applResult = 8;
            tranfileStatus = transactFile.open(OpenMode.INPUT);
            statusOutcome(tranfileStatus, "ERROR OPENING TRANFILE");
        }

        /** 0100-REPTFILE-OPEN, {@code CBTRN03C.cbl:394-410}. */
        private void reptfileOpen0100() {
            applResult = 8;
            tranreptStatus = reportFile.open(OpenMode.OUTPUT);
            statusOutcome(tranreptStatus, "ERROR OPENING REPTFILE");
        }

        /** 0200-CARDXREF-OPEN, {@code CBTRN03C.cbl:412-428}. */
        private void cardxrefOpen0200() {
            applResult = 8;
            cardxrefStatus = xrefFile.open(OpenMode.INPUT);
            statusOutcome(cardxrefStatus, "ERROR OPENING CROSS REF FILE");
        }

        /** 0300-TRANTYPE-OPEN, {@code CBTRN03C.cbl:430-446}. */
        private void trantypeOpen0300() {
            applResult = 8;
            trantypeStatus = trantypeFile.open(OpenMode.INPUT);
            statusOutcome(trantypeStatus, "ERROR OPENING TRANSACTION TYPE FILE");
        }

        /** 0400-TRANCATG-OPEN, {@code CBTRN03C.cbl:448-464}. */
        private void trancatgOpen0400() {
            applResult = 8;
            trancatgStatus = trancatgFile.open(OpenMode.INPUT);
            statusOutcome(trancatgStatus, "ERROR OPENING TRANSACTION CATG FILE");
        }

        /** 0500-DATEPARM-OPEN, {@code CBTRN03C.cbl:466-482}. */
        private void dateparmOpen0500() {
            applResult = 8;
            dateparmStatus = dateParmsFile.open(OpenMode.INPUT);
            statusOutcome(dateparmStatus, "ERROR OPENING DATE PARM FILE");
        }

        /** 1500-A-LOOKUP-XREF, {@code CBTRN03C.cbl:484-492}. */
        private void lookupXref1500A() {
            cardxrefStatus = xrefFile.read(fdXrefCardNum);  // READ XREF-FILE INTO CARD-XREF-RECORD
            if (FileStatus.invalidKey(cardxrefStatus)) {
                display("INVALID CARD NUMBER : " + fdXrefCardNum);
                ioStatus = "23";                            // MOVE 23 TO IO-STATUS
                displayIoStatus9910();
                abendProgram9999();
            }
            xrefFile.recordRead().ifPresent(x -> xrefAcctId = x.accountId());   // the INTO, when a record was read
        }

        /** 1500-B-LOOKUP-TRANTYPE, {@code CBTRN03C.cbl:494-502}. */
        private void lookupTrantype1500B() {
            trantypeStatus = trantypeFile.read(fdTranType); // READ TRANTYPE-FILE INTO TRAN-TYPE-RECORD
            if (FileStatus.invalidKey(trantypeStatus)) {
                display("INVALID TRANSACTION TYPE : " + fdTranType);
                ioStatus = "23";
                displayIoStatus9910();
                abendProgram9999();
            }
            trantypeFile.recordRead().ifPresent(t -> tranTypeDesc = Text.move(t.tranTypeDesc(), 50));
        }

        /** 1500-C-LOOKUP-TRANCATG, {@code CBTRN03C.cbl:504-512}. */
        private void lookupTrancatg1500C() {
            // READ TRANCATG-FILE INTO TRAN-CAT-RECORD, key FD-TRAN-CAT-KEY
            trancatgStatus = trancatgFile.read(new TranCatRecord.Key(fdTranTypeCd, fdTranCatCd));
            if (FileStatus.invalidKey(trancatgStatus)) {
                display("INVALID TRAN CATG KEY : " + fdTranTypeCd + NumericDisplay.unsigned(fdTranCatCd, 4));
                ioStatus = "23";
                displayIoStatus9910();
                abendProgram9999();
            }
            trancatgFile.recordRead().ifPresent(c -> tranCatTypeDesc = Text.move(c.tranCatTypeDesc(), 50));
        }

        /** 9000-TRANFILE-CLOSE, {@code CBTRN03C.cbl:514-530}. */
        private void tranfileClose9000() {
            applResult = 8;                        // ADD 8 TO ZERO GIVING APPL-RESULT
            tranfileStatus = transactFile.close();
            statusOutcome(tranfileStatus, "ERROR CLOSING POSTED TRANSACTION FILE");
        }

        /** 9100-REPTFILE-CLOSE, {@code CBTRN03C.cbl:532-548}. */
        private void reptfileClose9100() {
            applResult = 8;
            tranreptStatus = reportFile.close();
            statusOutcome(tranreptStatus, "ERROR CLOSING REPORT FILE");
        }

        /** 9200-CARDXREF-CLOSE, {@code CBTRN03C.cbl:551-567}. */
        private void cardxrefClose9200() {
            applResult = 8;
            cardxrefStatus = xrefFile.close();
            statusOutcome(cardxrefStatus, "ERROR CLOSING CROSS REF FILE");
        }

        /** 9300-TRANTYPE-CLOSE, {@code CBTRN03C.cbl:569-585}. */
        private void trantypeClose9300() {
            applResult = 8;
            trantypeStatus = trantypeFile.close();
            statusOutcome(trantypeStatus, "ERROR CLOSING TRANSACTION TYPE FILE");
        }

        /** 9400-TRANCATG-CLOSE, {@code CBTRN03C.cbl:587-603}. */
        private void trancatgClose9400() {
            applResult = 8;
            trancatgStatus = trancatgFile.close();
            statusOutcome(trancatgStatus, "ERROR CLOSING TRANSACTION CATG FILE");
        }

        /** 9500-DATEPARM-CLOSE, {@code CBTRN03C.cbl:605-621}. */
        private void dateparmClose9500() {
            applResult = 8;
            dateparmStatus = dateParmsFile.close();
            statusOutcome(dateparmStatus, "ERROR CLOSING DATE PARM FILE");
        }

        /**
         * The body every OPEN and CLOSE paragraph repeats after its statement ({@code CBTRN03C.cbl:379-391}): APPL-RESULT
         * 0 on '00', 12 otherwise; unless APPL-AOK, the message, the file's status into IO-STATUS,
         * 9910-DISPLAY-IO-STATUS and 9999-ABEND-PROGRAM.
         */
        private void statusOutcome(String fileStatus, String message) {
            if (fileStatus.equals("00")) {
                applResult = 0;
            } else {
                applResult = 12;
            }
            if (applAok()) {
                // CONTINUE
            } else {
                display(message);
                ioStatus = fileStatus;
                displayIoStatus9910();
                abendProgram9999();
            }
        }

        /** 9999-ABEND-PROGRAM, {@code CBTRN03C.cbl:626-630}. */
        private void abendProgram9999() {
            throw BatchParagraphs.abendProgram(step);
        }

        /** 9910-DISPLAY-IO-STATUS, {@code CBTRN03C.cbl:633-646}. */
        private void displayIoStatus9910() {
            BatchParagraphs.displayIoStatus(step, ioStatus);
        }

        /** REPORT-NAME-HEADER ({@code CVTRA07Y.cpy:4-14}). */
        private String reportNameHeader() {
            return Text.move("DALYREPT", 38) + Text.move("Daily Transaction Report", 41) + "Date Range: "
                    + reptStartDate + " to " + reptEndDate;
        }

        /** TRANSACTION-HEADER-1 ({@code CVTRA07Y.cpy:40-54}). */
        private static String transactionHeader1() {
            return Text.move("Transaction ID", 17) + Text.move("Account ID", 12) + Text.move("Transaction Type", 19)
                    + Text.move("Tran Category", 35) + Text.move("Tran Source", 14) + " " + Text.move("        Amount", 16);
        }

        /** TRANSACTION-HEADER-2 PIC X(133) VALUE ALL '-' ({@code CVTRA07Y.cpy:56}). */
        private static String transactionHeader2() {
            return "-".repeat(FD_REPTFILE_REC_LENGTH);
        }

        /** ADD to a total S9(09)V99: decimals and high-order digits that do not fit are lost (no ON SIZE ERROR). */
        private static BigDecimal addTo(BigDecimal total, BigDecimal amount) {
            return Store.move(total.add(amount), WS_TOTAL_TYPE, CompilerProfile.PROVISIONAL);
        }

        private String wsStartDate() {             // WS-START-DATE X(10)
            return wsDateparmRecord.substring(0, 10);
        }

        private String wsEndDate() {               // WS-END-DATE X(10)
            return wsDateparmRecord.substring(11, 21);
        }

        /** The bytes of a field of TRAN-RECORD. */
        private byte[] field(RecordLayout.Element e) {
            return Arrays.copyOfRange(tranRecord, e.offset(), e.offset() + e.length());
        }

        private String tranTypeCd() {              // TRAN-TYPE-CD X(02) of TRAN-RECORD
            return CodePage.CP037.decode(field(TRAN_TYPE_CD));
        }

        private int tranCatCd() {                  // TRAN-CAT-CD 9(04) of TRAN-RECORD
            return CODEC.decode(TRAN_CAT_CD.type(), field(TRAN_CAT_CD)).orThrow().intValueExact();
        }

        private BigDecimal tranAmt() {             // TRAN-AMT S9(09)V99 of TRAN-RECORD
            return CODEC.decode(TRAN_AMT.type(), field(TRAN_AMT)).orThrow();
        }

        private String tranCardNum() {             // TRAN-CARD-NUM X(16) of TRAN-RECORD
            return CodePage.CP037.decode(field(TRAN_CARD_NUM));
        }

        private String tranProcTs() {              // TRAN-PROC-TS X(26) of TRAN-RECORD
            return CodePage.CP037.decode(field(TRAN_PROC_TS));
        }

        private static byte[] spaces(int length) {
            byte[] b = new byte[length];
            Arrays.fill(b, EBCDIC_SPACE);
            return b;
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
