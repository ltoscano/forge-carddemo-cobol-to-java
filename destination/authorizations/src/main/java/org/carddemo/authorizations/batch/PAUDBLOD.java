package org.carddemo.authorizations.batch;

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
 * PAUDBLOD ({@code legacy/app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL}): loads the pending authorizations
 * database DBPAUTP0 from the two flat files PAUDBUNL writes. First every record of INFILE1 (DD INFILE1, 100 bytes,
 * {@code :43-44}), the root PAUTSUM0 as it is, inserted with ISRT PAUTSUM0 ({@code :226-230}, {@code :244-247}); then
 * every record of INFILE2 (DD INFILE2, 206 bytes: ROOT-SEG-KEY S9(11) COMP-3, then the child in CHILD-SEG-REC X(200),
 * {@code :45-48}): for a ROOT-SEG-KEY that is a valid packed number, GU PAUTSUM0 WHERE ACCNTID = that key
 * ({@code :277}, {@code :296-299}) and, when the GU answers spaces, ISRT PAUTDTL1 under it ({@code :321-324}). A root
 * ISRT that answers anything but spaces or II, and a child ISRT that answers anything but spaces or II, display the
 * status and end the program with RETURN-CODE 16 ({@code 9999-ABEND}, {@code :360-366}); so does an OPEN that answers
 * anything but spaces or 00. Started by job LOADPADB, step STEP01, under {@code DFSRRC00 PARM='BMP,PAUDBLOD,PSBPAUTB'}
 * ({@code jcl/LOADPADB.JCL}): the region controller schedules PSB PSBPAUTB (PROCOPT AP) for the whole step.
 *
 * <p>Paragraph names are the COBOL ones. The three DL/I calls on PAUTBPCB (ISRT PAUTSUM0, GU PAUTSUM0, ISRT PAUTDTL1)
 * are announced to {@link JobStep#responses()} by the data access of the context ({@code Dbpautp0.batch}, the rule of
 * its "Forced answers"); the OPEN, READ and CLOSE of the two files by the shared core's {@link SequentialFile}, under
 * their DD names.
 *
 * <p>Oddities of the source kept as they are: a READ that answers anything but spaces, 00 or 10 displays a message and
 * the loop reads again ({@code :235}, {@code :287}), so an error that repeats never ends the loop; a ROOT-SEG-KEY that
 * is not numeric skips the record without a word ({@code :275}); in 3100-INSERT-CHILD-SEG the IF of the GU has no
 * END-IF and no ELSE ({@code :305-314}), so a GU that answers anything but spaces skips the child without a word, and
 * the test that displays "ROOT GU CALL FAIL" is reached only after a child ISRT that 3200-INSERT-IMS-CALL let through
 * (spaces or II), where it is false; 9999-ABEND displays "IMS LOAD ABENDING ..." and GOBACKs, with no CEE3ABD, so on
 * that path "CLOSING THE FILE" is not displayed and no CLOSE is issued; the counters, flags, PRM-INFO, the checkpoint
 * id and CURRENT-YYDDD are read by no statement; RETURN-CODE is not set on the normal path (0).
 */
public final class PAUDBLOD implements BatchProgram {

    /** SELECT INFILE1 ASSIGN TO INFILE1 ({@code PAUDBLOD.CBL:26-29}). */
    static final String INFILE1 = "INFILE1";
    /** SELECT INFILE2 ASSIGN TO INFILE2 ({@code PAUDBLOD.CBL:32-35}). */
    static final String INFILE2 = "INFILE2";

    /** INFIL1-REC PIC X(100) ({@code PAUDBLOD.CBL:44}). */
    private static final int INFIL1_REC_LENGTH = 100;
    /** ROOT-SEG-KEY PIC S9(11) COMP-3 ({@code PAUDBLOD.CBL:47}), six bytes; also QUAL-SSA-KEY-VALUE ({@code :118}). */
    private static final FieldType PACKED_S9_11 = FieldType.of("S9(11)", Usage.COMP_3);
    /** CHILD-SEG-REC PIC X(200) ({@code PAUDBLOD.CBL:48}). */
    private static final int CHILD_SEG_REC_LENGTH = 200;
    /** INFIL2-REC, ROOT-SEG-KEY then CHILD-SEG-REC: 206 bytes ({@code PAUDBLOD.CBL:46-48}). */
    private static final int INFIL2_REC_LENGTH = 6 + CHILD_SEG_REC_LENGTH;

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    @Override
    public String name() {
        return "PAUDBLOD";
    }

    @Override
    public int run(JobStep step) {
        // the step's unit of work over DBPAUTP0 (F9): a BMP that issues no CHKP commits at its normal end, also after
        // 9999-ABEND, which is a GOBACK
        return StepUnitOfWork.run(step.database(), unitOfWork ->
                new Run(step, Dbpautp0.batch(step.database(), Psb.PSBPAUTB, unitOfWork, step.responses()).pcb()).mainPara());
    }

    /** The FILE SECTION and WORKING-STORAGE of one execution, and the PCB the LINKAGE SECTION maps. */
    private static final class Run {

        private final JobStep step;

        // PAUTBPCB (cpy/PAUTBPCB.CPY), the database PCB: the calls go to DliPcb, the program reads status and key feedback
        private final DliPcb pautbpcb;
        private String pautPcbStatus = DliStatus.OK;                    // PAUT-PCB-STATUS X(02)
        private String pautKeyfb = Text.spaces(DliPcb.KEY_FEEDBACK_AREA_LENGTH);   // PAUT-KEYFB X(255)

        private final SequentialFile infile1;                           // INFILE1 (:26-29)
        private final SequentialFile infile2;                           // INFILE2 (:32-35)

        // FILE SECTION record areas (:43-48), no VALUE clause: LOW-VALUES until a READ fills them (RA3)
        private final byte[] infil1Rec = new byte[INFIL1_REC_LENGTH];  // INFIL1-REC X(100)
        private final byte[] infil2Rec = new byte[INFIL2_REC_LENGTH];  // INFIL2-REC: ROOT-SEG-KEY (1:6), CHILD-SEG-REC (7:200)

        // WORKING-STORAGE (:53-139)
        private String currentDate;                     // CURRENT-DATE 9(06)
        private String wsInfil1Status = "  ";           // WS-INFIL1-STATUS X(02) VALUE SPACES
        private String wsInfil2Status = "  ";           // WS-INFIL2-STATUS X(02) VALUE SPACES
        private String endRootSegFile = " ";            // END-ROOT-SEG-FILE X(01) VALUE SPACES
        private String endChildSegFile = " ";           // END-CHILD-SEG-FILE X(01) VALUE SPACES
        private final byte[] qualSsaKeyValue = new byte[6];             // QUAL-SSA-KEY-VALUE S9(11) COMP-3 of ROOT-QUAL-SSA

        // PENDING-AUTH-SUMMARY (CIPAUSMY, 100 bytes) and PENDING-AUTH-DETAILS (CIPAUDTY, 200 bytes), the I/O areas
        private byte[] pendingAuthSummary = new byte[Segment.PAUTSUM0.length()];
        private byte[] pendingAuthDetails = new byte[Segment.PAUTDTL1.length()];

        Run(JobStep step, DliPcb pautbpcb) {
            this.step = step;
            this.pautbpcb = pautbpcb;
            this.infile1 = SequentialFile.fixed(step, INFILE1, INFIL1_REC_LENGTH);
            this.infile2 = SequentialFile.fixed(step, INFILE2, INFIL2_REC_LENGTH);
        }

        /** MAIN-PARA, {@code PAUDBLOD.CBL:169-187}. */
        int mainPara() {
            // ENTRY 'DLITCBL' USING PAUTBPCB (:171): the entry point IMS calls; falling through it does nothing
            display("STARTING PAUDBLOD");
            Integer rc = initialize1000();
            if (rc != null) {
                return rc;                              // 9999-ABEND: GOBACK
            }
            while (!endRootSegFile.equals("Y")) {
                rc = readRootSegFile2000();
                if (rc != null) {
                    return rc;                          // 9999-ABEND: GOBACK
                }
            }
            while (!endChildSegFile.equals("Y")) {
                rc = readChildSegFile3000();
                if (rc != null) {
                    return rc;                          // 9999-ABEND: GOBACK
                }
            }
            fileClose4000();
            return 0;                                   // GOBACK; RETURN-CODE is never set on this path
        }

        /** 1000-INITIALIZE, {@code PAUDBLOD.CBL:190-219}; the RETURN-CODE if it ends the program. */
        private Integer initialize1000() {
            LocalDate today = LocalDate.now(step.clock());
            currentDate = today.format(DateTimeFormatter.ofPattern("yyMMdd"));      // ACCEPT CURRENT-DATE FROM DATE
            // ACCEPT CURRENT-YYDDD FROM DAY (:194): CURRENT-YYDDD is read by no statement
            display("*-------------------------------------*");
            display("TODAYS DATE            :" + currentDate);
            display(" ");

            wsInfil1Status = infile1.open(OpenMode.INPUT);                          // OPEN INPUT INFILE1
            if (!statusOk(wsInfil1Status)) {
                display("ERROR IN OPENING INFILE1:" + wsInfil1Status);
                return abend9999();
            }

            wsInfil2Status = infile2.open(OpenMode.INPUT);                          // OPEN INPUT INFILE2
            if (!statusOk(wsInfil2Status)) {
                display("ERROR IN OPENING INFILE2:" + wsInfil2Status);
                return abend9999();
            }
            return null;
        }

        /** 2000-READ-ROOT-SEG-FILE, {@code PAUDBLOD.CBL:222-240}; the RETURN-CODE if it ends the program. */
        private Integer readRootSegFile2000() {
            wsInfil1Status = infile1.read();                                        // READ INFILE1
            infile1.recordRead().ifPresent(r -> System.arraycopy(r, 0, infil1Rec, 0, INFIL1_REC_LENGTH));
            if (statusOk(wsInfil1Status)) {
                pendingAuthSummary = infil1Rec.clone();                             // MOVE INFIL1-REC TO PENDING-AUTH-SUMMARY
                return insertRootSeg2100();
            } else if (wsInfil1Status.equals("10")) {
                endRootSegFile = "Y";
            } else {
                display("ERROR READING ROOT SEG INFILE");                           // and the loop reads again
            }
            return null;
        }

        /** 2100-INSERT-ROOT-SEG, {@code PAUDBLOD.CBL:242-265}; the RETURN-CODE if it ends the program. */
        private Integer insertRootSeg2100() {
            pautbpcb.insert(Segment.PAUTSUM0, pendingAuthSummary);                 // CALL 'CBLTDLI' USING FUNC-ISRT PAUTBPCB
            pcbFeedback();                                                          //   PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
            display(" *******************************");
            display(" *******************************");
            if (pautPcbStatus.equals(DliStatus.OK)) {
                display("ROOT INSERT SUCCESS    ");
            }
            if (pautPcbStatus.equals(DliStatus.DUPLICATE)) {
                display("ROOT SEGMENT ALREADY IN DB");
            }
            if (!pautPcbStatus.equals(DliStatus.OK) && !pautPcbStatus.equals(DliStatus.DUPLICATE)) {
                display("ROOT INSERT FAILED  :" + pautPcbStatus);
                return abend9999();
            }
            return null;
        }

        /** 3000-READ-CHILD-SEG-FILE, {@code PAUDBLOD.CBL:269-291}; the RETURN-CODE if it ends the program. */
        private Integer readChildSegFile3000() {
            wsInfil2Status = infile2.read();                                        // READ INFILE2
            infile2.recordRead().ifPresent(r -> System.arraycopy(r, 0, infil2Rec, 0, INFIL2_REC_LENGTH));
            if (statusOk(wsInfil2Status)) {
                if (rootSegKeyIsNumeric()) {
                    moveRootSegKeyToQualSsaKeyValue();                              // MOVE ROOT-SEG-KEY TO QUAL-SSA-KEY-VALUE
                    pendingAuthDetails = Arrays.copyOfRange(infil2Rec, 6, INFIL2_REC_LENGTH);  // MOVE CHILD-SEG-REC TO PENDING-AUTH-DETAILS
                    return insertChildSeg3100();
                }
            } else if (wsInfil2Status.equals("10")) {
                endChildSegFile = "Y";
            } else {
                display("ERROR READING CHILD SEG INFILE");                          // and the loop reads again
            }
            return null;
        }

        /**
         * 3100-INSERT-CHILD-SEG, {@code PAUDBLOD.CBL:292-316}; the RETURN-CODE if it ends the program. The IF of the
         * GU has no END-IF: the period of {@code :314} closes both IFs, so the second is inside the first.
         */
        private Integer insertChildSeg3100() {
            pautPcbStatus = DliStatus.OK;                                           // INITIALIZE PAUT-PCB-STATUS
            DliResult root = pautbpcb.getUnique(Segment.PAUTSUM0, qualSsaKeyValue.clone());   // CALL 'CBLTDLI' USING FUNC-GU
            root.segment().ifPresent(s -> pendingAuthSummary = s);                  //   PAUTBPCB PENDING-AUTH-SUMMARY
            pcbFeedback();                                                          //   ROOT-QUAL-SSA
            display("***************************");
            display("***************************");
            if (pautPcbStatus.equals(DliStatus.OK)) {
                display("GU CALL TO ROOT SEG SUCCESS");
                Integer rc = insertImsCall3200();
                if (rc != null) {
                    return rc;                                                      // 9999-ABEND: GOBACK
                }
                if (!pautPcbStatus.equals(DliStatus.OK) && !pautPcbStatus.equals(DliStatus.DUPLICATE)) {
                    display("ROOT GU CALL FAIL:" + pautPcbStatus);
                    display("KFB AREA IN CHILD:" + pautKeyfb);
                    return abend9999();
                }
            }
            return null;
        }

        /** 3200-INSERT-IMS-CALL, {@code PAUDBLOD.CBL:318-339}; the RETURN-CODE if it ends the program. */
        private Integer insertImsCall3200() {
            pautbpcb.insert(Segment.PAUTDTL1, pendingAuthDetails);                 // CALL 'CBLTDLI' USING FUNC-ISRT PAUTBPCB
            pcbFeedback();                                                          //   PENDING-AUTH-DETAILS CHILD-UNQUAL-SSA
            if (pautPcbStatus.equals(DliStatus.OK)) {
                display("CHILD SEGMENT INSERTED SUCCESS");
            }
            if (pautPcbStatus.equals(DliStatus.DUPLICATE)) {
                display("CHILD SEGMENT ALREADY IN DB");
            }
            if (!pautPcbStatus.equals(DliStatus.OK) && !pautPcbStatus.equals(DliStatus.DUPLICATE)) {
                display("INSERT CALL FAIL FOR CHILD:" + pautPcbStatus);
                display("KFB AREA IN CHILD:" + pautKeyfb);
                return abend9999();
            }
            return null;
        }

        /** 4000-FILE-CLOSE, {@code PAUDBLOD.CBL:341-358}. */
        private void fileClose4000() {
            display("CLOSING THE FILE");
            wsInfil1Status = infile1.close();                                       // CLOSE INFILE1
            if (!statusOk(wsInfil1Status)) {
                display("ERROR IN CLOSING 1ST FILE:" + wsInfil1Status);
            }
            wsInfil2Status = infile2.close();                                       // CLOSE INFILE2
            if (!statusOk(wsInfil2Status)) {
                display("ERROR IN CLOSING 2ND FILE:" + wsInfil2Status);
            }
        }

        /** 9999-ABEND, {@code PAUDBLOD.CBL:360-366}: DISPLAY, MOVE 16 TO RETURN-CODE, GOBACK. */
        private int abend9999() {
            display("IMS LOAD ABENDING ...");
            return 16;
        }

        /** IF WS-INFILn-STATUS = SPACES OR '00' ({@code PAUDBLOD.CBL:202}, {@code :210}, {@code :228}, {@code :274}, ...). */
        private static boolean statusOk(String status) {
            return status.equals("  ") || status.equals("00");
        }

        /** IF ROOT-SEG-KEY IS NUMERIC ({@code PAUDBLOD.CBL:275}): valid packed digits and sign. */
        private boolean rootSegKeyIsNumeric() {
            return CODEC.decode(PACKED_S9_11, Arrays.copyOf(infil2Rec, PACKED_S9_11.byteLength())) instanceof Decoded.Valid;
        }

        /**
         * MOVE ROOT-SEG-KEY TO QUAL-SSA-KEY-VALUE ({@code PAUDBLOD.CBL:277}), S9(11) COMP-3 to S9(11) COMP-3: a numeric
         * move, so the value is written again with the preferred sign (C or D), as the translation of PAUDBUNL moves
         * PA-ACCT-ID to ROOT-SEG-KEY. Reached only after the NUMERIC test, so the bytes are a valid packed number.
         */
        private void moveRootSegKeyToQualSsaKeyValue() {
            Decoded.Valid v = (Decoded.Valid) CODEC.decode(PACKED_S9_11, Arrays.copyOf(infil2Rec, PACKED_S9_11.byteLength()));
            System.arraycopy(CODEC.encode(PACKED_S9_11, v.value()), 0, qualSsaKeyValue, 0, qualSsaKeyValue.length);
        }

        /**
         * What the program reads of PAUTBPCB after a call: PAUT-PCB-STATUS and PAUT-KEYFB, as the data access left them
         * (the call's answer, or the one a test forced).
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
