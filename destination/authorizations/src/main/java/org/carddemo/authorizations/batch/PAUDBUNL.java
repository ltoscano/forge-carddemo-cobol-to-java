package org.carddemo.authorizations.batch;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliPcb;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.DliStatus;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.Decoded;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.uow.StepUnitOfWork;

/**
 * PAUDBUNL ({@code legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL}): unloads the pending authorizations
 * database DBPAUTP0 into two flat sequential files. It reads every root PAUTSUM0 in key order (GN, {@code :213-216});
 * for a root whose PA-ACCT-ID is a valid packed number it writes the root, as it is, to OPFILE1 (DD OUTFIL1, 100 bytes,
 * {@code :227}, {@code :233}) and then every child PAUTDTL1 under it (GNP, {@code :257-260}) to OPFILE2 (DD OUTFIL2,
 * 206 bytes: the root's PA-ACCT-ID in ROOT-SEG-KEY S9(11) COMP-3, then the child in CHILD-SEG-REC X(200),
 * {@code :46-48}, {@code :230}, {@code :270-271}). A root GN that answers anything but spaces or GB, and a child GNP
 * that answers anything but spaces or GE, display the status and the key feedback area and end the program with
 * RETURN-CODE 16 ({@code 9999-ABEND}, {@code :308-314}); so does an OPEN that answers anything but spaces or 00. On
 * that path "CLOSING THE FILE" is not displayed and no CLOSE is issued. Started by job UNLDPADB, step STEP01, under
 * {@code DFSRRC00 PARM='DLI,PAUDBUNL,PAUTBUNL,...'} ({@code jcl/UNLDPADB.JCL}): the region controller schedules PSB
 * PAUTBUNL (PROCOPT GOTP) for the whole step.
 *
 * <p>Paragraph names are the COBOL ones. The two DL/I calls on PAUTBPCB (GN PAUTSUM0, GNP PAUTDTL1) are announced to
 * {@link JobStep#responses()} by the data access of the context, which takes the step's responses
 * ({@code Dbpautp0.batch}, the rule of its "Forced answers"); the OPEN, WRITE and CLOSE of the two files by the shared
 * core's {@link SequentialFile}, under their DD names.
 *
 * <p>Oddities of the source kept as they are: SYSIN is not read ({@code ACCEPT PRM-INFO} commented out,
 * {@code :179}); the read counters are incremented for children as for roots and never displayed; the WRITEs are not
 * followed by a test of the FILE STATUS; a nonnumeric PA-ACCT-ID skips the root and its children without a word; a
 * root GE is fatal, not the end of the database; 9999-ABEND displays "IMSUNLOD ABENDING ..." (WS-PGMNAME is
 * 'IMSUNLOD', {@code :54}, though the text is a literal) and GOBACKs, with no CEE3ABD; RETURN-CODE is not set on the
 * normal path (0).
 */
public final class PAUDBUNL implements BatchProgram {

    /** SELECT OPFILE1 ASSIGN TO OUTFIL1 ({@code PAUDBUNL.CBL:26-29}). */
    static final String OUTFIL1 = "OUTFIL1";
    /** SELECT OPFILE2 ASSIGN TO OUTFIL2 ({@code PAUDBUNL.CBL:32-35}). */
    static final String OUTFIL2 = "OUTFIL2";

    /** OPFIL1-REC PIC X(100) ({@code PAUDBUNL.CBL:44}); DCB LRECL=100 ({@code jcl/UNLDPADB.JCL}). */
    private static final int OPFIL1_REC_LENGTH = 100;
    /** ROOT-SEG-KEY PIC S9(11) COMP-3 ({@code PAUDBUNL.CBL:47}), six bytes; also PA-ACCT-ID ({@code cpy/CIPAUSMY.cpy:19}). */
    private static final FieldType PACKED_S9_11 = FieldType.of("S9(11)", Usage.COMP_3);
    /** CHILD-SEG-REC PIC X(200) ({@code PAUDBUNL.CBL:48}). */
    private static final int CHILD_SEG_REC_LENGTH = 200;
    /** OPFIL2-REC, ROOT-SEG-KEY then CHILD-SEG-REC: 206 bytes; DCB LRECL=206 ({@code jcl/UNLDPADB.JCL}). */
    private static final int OPFIL2_REC_LENGTH = 6 + CHILD_SEG_REC_LENGTH;

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final byte EBCDIC_SPACE = 0x40;

    @Override
    public String name() {
        return "PAUDBUNL";
    }

    @Override
    public int run(JobStep step) {
        // the step's unit of work over DBPAUTP0 (F9); PROCOPT GOTP reads only, so it has nothing to commit
        return StepUnitOfWork.run(step.database(), unitOfWork ->
                new Run(step, Dbpautp0.batch(step.database(), Psb.PAUTBUNL, unitOfWork, step.responses()).pcb()).mainPara());
    }

    /** The FILE SECTION and WORKING-STORAGE of one execution, and the PCB the LINKAGE SECTION maps. */
    private static final class Run {

        private final JobStep step;

        // PAUTBPCB (cpy/PAUTBPCB.CPY), the database PCB: the calls go to DliPcb, the program reads status and key feedback
        private final DliPcb pautbpcb;
        private String pautPcbStatus = DliStatus.OK;                    // PAUT-PCB-STATUS X(02)
        private String pautKeyfb = Text.spaces(DliPcb.KEY_FEEDBACK_AREA_LENGTH);   // PAUT-KEYFB X(255)

        private final SequentialFile opfile1;                           // OPFILE1 (:26-29)
        private final SequentialFile opfile2;                           // OPFILE2 (:32-35)

        // FILE SECTION record areas (:43-48), no VALUE clause: LOW-VALUES until moved to (RA3)
        private final byte[] opfil1Rec = new byte[OPFIL1_REC_LENGTH];  // OPFIL1-REC X(100)
        private final byte[] opfil2Rec = new byte[OPFIL2_REC_LENGTH];  // OPFIL2-REC: ROOT-SEG-KEY (1:6), CHILD-SEG-REC (7:200)

        // WORKING-STORAGE (:53-108)
        private String currentDate;                     // CURRENT-DATE 9(06)
        private String wsEndOfRootSeg = " ";            // WS-END-OF-ROOT-SEG X(01) VALUE SPACES
        private String wsEndOfChildSeg = " ";           // WS-END-OF-CHILD-SEG X(01) VALUE SPACES
        private String wsOutfl1Status = "  ";           // WS-OUTFL1-STATUS X(02) VALUE SPACES
        private String wsOutfl2Status = "  ";           // WS-OUTFL2-STATUS X(02) VALUE SPACES

        // PENDING-AUTH-SUMMARY (CIPAUSMY, 100 bytes) and PENDING-AUTH-DETAILS (CIPAUDTY, 200 bytes), the I/O areas
        private byte[] pendingAuthSummary = new byte[Segment.PAUTSUM0.length()];
        private byte[] pendingAuthDetails = new byte[Segment.PAUTDTL1.length()];

        Run(JobStep step, DliPcb pautbpcb) {
            this.step = step;
            this.pautbpcb = pautbpcb;
            this.opfile1 = SequentialFile.fixed(step, OUTFIL1, OPFIL1_REC_LENGTH);
            this.opfile2 = SequentialFile.fixed(step, OUTFIL2, OPFIL2_REC_LENGTH);
        }

        /** MAIN-PARA, {@code PAUDBUNL.CBL:157-170}. */
        int mainPara() {
            Integer rc = initialize1000();
            if (rc != null) {
                return rc;                              // 9999-ABEND: GOBACK
            }
            while (!wsEndOfRootSeg.equals("Y")) {
                rc = findNextAuthSummary2000();
                if (rc != null) {
                    return rc;                          // 9999-ABEND: GOBACK
                }
            }
            fileClose4000();
            return 0;                                   // GOBACK; RETURN-CODE is never set on this path
        }

        /** 1000-INITIALIZE, {@code PAUDBUNL.CBL:173-200}; the RETURN-CODE if it ends the program. */
        private Integer initialize1000() {
            LocalDate today = LocalDate.now(step.clock());
            currentDate = today.format(DateTimeFormatter.ofPattern("yyMMdd"));      // ACCEPT CURRENT-DATE FROM DATE
            // ACCEPT CURRENT-YYDDD FROM DAY (:177): CURRENT-YYDDD is read by no statement
            // ACCEPT PRM-INFO FROM SYSIN is commented out (:179): SYSIN is not read
            display("STARTING PROGRAM PAUDBUNL::");
            display("*-------------------------------------*");
            display("TODAYS DATE            :" + currentDate);
            display(" ");

            wsOutfl1Status = opfile1.open(OpenMode.OUTPUT);                         // OPEN OUTPUT OPFILE1
            if (!statusOk(wsOutfl1Status)) {
                display("ERROR IN OPENING OPFILE1:" + wsOutfl1Status);
                return abend9999();
            }

            wsOutfl2Status = opfile2.open(OpenMode.OUTPUT);                         // OPEN OUTPUT OPFILE2
            if (!statusOk(wsOutfl2Status)) {
                display("ERROR IN OPENING OPFILE2:" + wsOutfl2Status);
                return abend9999();
            }
            return null;
        }

        /** 2000-FIND-NEXT-AUTH-SUMMARY, {@code PAUDBUNL.CBL:207-247}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthSummary2000() {
            pautPcbStatus = DliStatus.OK;                                           // INITIALIZE PAUT-PCB-STATUS
            DliResult root = pautbpcb.getNext(Segment.PAUTSUM0);                   // CALL 'CBLTDLI' USING FUNC-GN PAUTBPCB
            root.segment().ifPresent(s -> pendingAuthSummary = s);                  //   PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
            pcbFeedback();
            if (pautPcbStatus.equals(DliStatus.OK)) {
                // ADD 1 TO WS-NO-SUMRY-READ, WS-AUTH-SMRY-PROC-CNT (:225-226): counters no statement displays
                System.arraycopy(pendingAuthSummary, 0, opfil1Rec, 0, OPFIL1_REC_LENGTH);   // MOVE PENDING-AUTH-SUMMARY TO OPFIL1-REC
                initializeRootSegKey();                                             // INITIALIZE ROOT-SEG-KEY
                Arrays.fill(opfil2Rec, 6, OPFIL2_REC_LENGTH, EBCDIC_SPACE);        // INITIALIZE CHILD-SEG-REC
                moveAcctIdToRootSegKey();                                           // MOVE PA-ACCT-ID TO ROOT-SEG-KEY
                if (paAcctIdIsNumeric()) {
                    opfile1.write(opfil1Rec);                                       // WRITE OPFIL1-REC: status not tested
                    wsOutfl1Status = opfile1.status();
                    wsEndOfChildSeg = " ";                                          // INITIALIZE WS-END-OF-CHILD-SEG
                    while (!wsEndOfChildSeg.equals("Y")) {
                        Integer rc = findNextAuthDtl3000();
                        if (rc != null) {
                            return rc;
                        }
                    }
                }
            }
            if (pautPcbStatus.equals(DliStatus.END_OF_DATABASE)) {
                // SET END-OF-AUTHDB TO TRUE: the flag is tested nowhere
                wsEndOfRootSeg = "Y";
            }
            if (!pautPcbStatus.equals(DliStatus.OK) && !pautPcbStatus.equals(DliStatus.END_OF_DATABASE)) {
                display("AUTH SUM  GN FAILED  :" + pautPcbStatus);
                display("KEY FEEDBACK AREA    :" + pautKeyfb);
                return abend9999();
            }
            return null;
        }

        /** 3000-FIND-NEXT-AUTH-DTL, {@code PAUDBUNL.CBL:253-284}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthDtl3000() {
            DliResult child = pautbpcb.getNextWithinParent(Segment.PAUTDTL1);      // CALL 'CBLTDLI' USING FUNC-GNP
            child.segment().ifPresent(s -> pendingAuthDetails = s);                 //   PAUTBPCB PENDING-AUTH-DETAILS
            pcbFeedback();                                                          //   CHILD-UNQUAL-SSA
            if (pautPcbStatus.equals(DliStatus.OK)) {
                // SET MORE-AUTHS TO TRUE; ADD 1 TO WS-NO-SUMRY-READ, WS-AUTH-SMRY-PROC-CNT (:267-269): a flag and
                // counters no statement reads
                System.arraycopy(pendingAuthDetails, 0, opfil2Rec, 6, CHILD_SEG_REC_LENGTH);  // MOVE PENDING-AUTH-DETAILS TO CHILD-SEG-REC
                opfile2.write(opfil2Rec);                                           // WRITE OPFIL2-REC: status not tested
                wsOutfl2Status = opfile2.status();
            }
            if (pautPcbStatus.equals(DliStatus.NOT_FOUND)) {
                wsEndOfChildSeg = "Y";
                display("CHILD SEG FLAG GE : " + wsEndOfChildSeg);
            }
            if (!pautPcbStatus.equals(DliStatus.OK) && !pautPcbStatus.equals(DliStatus.NOT_FOUND)) {
                display("GNP CALL FAILED  :" + pautPcbStatus);
                display("KFB AREA IN CHILD:" + pautKeyfb);
                return abend9999();
            }
            pautPcbStatus = DliStatus.OK;                                           // INITIALIZE PAUT-PCB-STATUS
            return null;
        }

        /** 4000-FILE-CLOSE, {@code PAUDBUNL.CBL:289-304}. */
        private void fileClose4000() {
            display("CLOSING THE FILE");
            wsOutfl1Status = opfile1.close();                                       // CLOSE OPFILE1
            if (!statusOk(wsOutfl1Status)) {
                display("ERROR IN CLOSING 1ST FILE:" + wsOutfl1Status);
            }
            wsOutfl2Status = opfile2.close();                                       // CLOSE OPFILE2
            if (!statusOk(wsOutfl2Status)) {
                display("ERROR IN CLOSING 2ND FILE:" + wsOutfl2Status);
            }
        }

        /** 9999-ABEND, {@code PAUDBUNL.CBL:308-314}: DISPLAY, MOVE 16 TO RETURN-CODE, GOBACK. */
        private int abend9999() {
            display("IMSUNLOD ABENDING ...");
            return 16;
        }

        /** IF WS-OUTFLn-STATUS = SPACES OR '00' ({@code PAUDBUNL.CBL:187}, {@code :195}, {@code :293}, {@code :300}). */
        private static boolean statusOk(String status) {
            return status.equals("  ") || status.equals("00");
        }

        /** INITIALIZE ROOT-SEG-KEY: zero in S9(11) COMP-3, X'00000000000C'. */
        private void initializeRootSegKey() {
            System.arraycopy(CODEC.encode(PACKED_S9_11, BigDecimal.ZERO), 0, opfil2Rec, 0, 6);
        }

        /**
         * MOVE PA-ACCT-ID TO ROOT-SEG-KEY ({@code PAUDBUNL.CBL:230}), S9(11) COMP-3 to S9(11) COMP-3: a numeric move,
         * so the value is written again with the preferred sign (C or D). Bytes that are not a packed number are
         * moved as they are and the move returns normally, as the reference runtime does and as the scenario
         * {@code nonnumeric-account-is-silently-skipped} states (on z/OS it may end in a data exception); either way
         * the root is then skipped by the NUMERIC test that follows, so ROOT-SEG-KEY is never written with them.
         */
        private void moveAcctIdToRootSegKey() {
            byte[] acctId = Arrays.copyOf(pendingAuthSummary, PACKED_S9_11.byteLength());
            byte[] moved = CODEC.decode(PACKED_S9_11, acctId) instanceof Decoded.Valid v
                    ? CODEC.encode(PACKED_S9_11, v.value()) : acctId;
            System.arraycopy(moved, 0, opfil2Rec, 0, moved.length);
        }

        /** IF PA-ACCT-ID IS NUMERIC ({@code PAUDBUNL.CBL:232}): valid packed digits and sign. */
        private boolean paAcctIdIsNumeric() {
            return CODEC.decode(PACKED_S9_11, Arrays.copyOf(pendingAuthSummary, PACKED_S9_11.byteLength())) instanceof Decoded.Valid;
        }

        /**
         * What the program reads of PAUTBPCB after a call: PAUT-PCB-STATUS and PAUT-KEYFB, as the data access left them
         * (the call's answer, or the one a test forced). The program keeps its own copy of the status, which it
         * INITIALIZEs between calls ({@code PAUDBUNL.CBL:212}, {@code :284}).
         */
        private void pcbFeedback() {
            pautPcbStatus = pautbpcb.status();
            pautKeyfb = CodePage.CP037.decode(pautbpcb.keyFeedbackArea());
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
