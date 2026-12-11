package org.carddemo.authorizations.batch;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;
import org.carddemo.authorizations.data.Dbpautp0;
import org.carddemo.authorizations.data.Dbpautp0.Psb;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.authorizations.data.DliPcb;
import org.carddemo.authorizations.data.DliResult;
import org.carddemo.authorizations.data.DliStatus;
import org.carddemo.sharedcore.batch.FileStatus;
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
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.uow.StepUnitOfWork;

/**
 * DBUNLDGS ({@code legacy/app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL}): unloads the pending authorizations
 * database DBPAUTP0 into two GSAM datasets. It reads every root PAUTSUM0 in key order (GN, {@code :222-225}); for a
 * root whose PA-ACCT-ID is a valid packed number it inserts the root into the GSAM PCB PASFLPCB ({@code :302-304})
 * and then every child PAUTDTL1 under it (GNP, {@code :267-270}) into the GSAM PCB PADFLPCB ({@code :321-323}). A
 * root GN that answers anything but spaces or GB, a child GNP that answers anything but spaces or GE, and a GSAM
 * insert that answers anything but spaces display the status and the key feedback area and end the program with
 * RETURN-CODE 16 ({@code 9999-ABEND}, {@code :357-363}); on that path "CLOSING THE FILE" is not displayed. Started
 * by job UNLDGSAM, step STEP01, under {@code DFSRRC00 PARM='DLI,DBUNLDGS,DLIGSAMP,...'}
 * ({@code jcl/UNLDGSAM.JCL:26-27}): the region controller schedules PSB DLIGSAMP for the whole step.
 *
 * <p>Paragraph names are the COBOL ones. Each {@code CALL 'CBLTDLI'} is announced to {@link JobStep#responses()}
 * before it takes effect: those on PAUTBPCB (GN PAUTSUM0, GNP PAUTDTL1) by the data access of the context, which takes
 * the step's responses ({@code Dbpautp0.batch}, the rule of its "Forced answers"); the GSAM inserts (ISRT PASFILOP,
 * ISRT PADFILOP) here, as the GSAM PCBs are not part of it: a forced status of spaces is performed, any other is not
 * and is the status; a forced {@code PASFL-KEYFB} or {@code PADFL-KEYFB} is what the PCB's key feedback area holds.
 *
 * <p>Oddities of the source kept as they are: SYSIN is not read ({@code ACCEPT PRM-INFO} commented out,
 * {@code :188}); the output files OPFILE1 and OPFILE2 are commented out, so OPFIL1-REC and OPFIL2-REC are moved to
 * and never written; the read counters are never displayed; a nonnumeric PA-ACCT-ID skips the root and its children
 * without a word; a root GE is fatal, not the end of the database; a failed child insert displays "GSAM PARENT
 * FAIL"; RETURN-CODE is not set on the normal path (0).
 */
public final class DBUNLDGS implements BatchProgram {

    /** DD2 of the GSAM DBD PASFLDBD, the roots, RECORD=(100), RECFM=F ({@code ims/PASFLDBD.DBD:27}). */
    static final String ROOT_GSAM_DD = "PASFILOP";
    /** DD2 of the GSAM DBD PADFLDBD, the children, RECORD=(200), RECFM=F ({@code ims/PADFLDBD.DBD:27}). */
    static final String CHILD_GSAM_DD = "PADFILOP";

    /** PA-ACCT-ID PIC S9(11) COMP-3, the first six bytes of PENDING-AUTH-SUMMARY ({@code cpy/CIPAUSMY.cpy:19}). */
    private static final FieldType PA_ACCT_ID = FieldType.of("S9(11)", Usage.COMP_3);
    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);

    /** PAUT-KEYFB X(255) ({@code cpy/PAUTBPCB.CPY:26}). */
    private static final int PAUT_KEYFB_LENGTH = 255;
    /** PASFL-KEYFB X(100) ({@code cpy/PASFLPCB.CPY:26}). */
    private static final int PASFL_KEYFB_LENGTH = 100;
    /** PADFL-KEYFB X(255) ({@code cpy/PADFLPCB.CPY:26}). */
    private static final int PADFL_KEYFB_LENGTH = 255;

    @Override
    public String name() {
        return "DBUNLDGS";
    }

    @Override
    public int run(JobStep step) {
        // the step's unit of work over DBPAUTP0 (F9); PROCOPT GOTP reads only, so it has nothing to commit
        return StepUnitOfWork.run(step.database(), unitOfWork -> {
            Run run = new Run(step, Dbpautp0.batch(step.database(), Psb.DLIGSAMP, unitOfWork, step.responses()).pcb());
            try {
                return run.mainPara();
            } finally {
                run.closeGsam();
            }
        });
    }

    /** The WORKING-STORAGE of one execution, and the three PCBs of DLIGSAMP the LINKAGE SECTION maps. */
    private static final class Run {

        private final JobStep step;

        // PAUTBPCB (cpy/PAUTBPCB.CPY), the database PCB: the calls go to DliPcb, the program reads status and key feedback
        private final DliPcb pautbpcb;
        private String pautPcbStatus = DliStatus.OK;                    // PAUT-PCB-STATUS X(02)
        private String pautKeyfb = Text.spaces(PAUT_KEYFB_LENGTH);      // PAUT-KEYFB X(255)

        // PASFLPCB and PADFLPCB (cpy/PASFLPCB.CPY, cpy/PADFLPCB.CPY), the GSAM PCBs (PROCOPT=LS, ims/DLIGSAMP.PSB:21-22)
        private final Gsam pasflpcb;
        private final Gsam padflpcb;

        private String currentDate;                     // CURRENT-DATE 9(06)
        private String wsEndOfRootSeg = " ";            // WS-END-OF-ROOT-SEG X(01) VALUE SPACES
        private String wsEndOfChildSeg = " ";           // WS-END-OF-CHILD-SEG X(01) VALUE SPACES

        // PENDING-AUTH-SUMMARY (CIPAUSMY, 100 bytes) and PENDING-AUTH-DETAILS (CIPAUDTY, 200 bytes), the I/O areas
        private byte[] pendingAuthSummary = new byte[Segment.PAUTSUM0.length()];
        private byte[] pendingAuthDetails = new byte[Segment.PAUTDTL1.length()];

        Run(JobStep step, DliPcb pautbpcb) {
            this.step = step;
            this.pautbpcb = pautbpcb;
            this.pasflpcb = new Gsam(step, ROOT_GSAM_DD, Segment.PAUTSUM0.length(), PASFL_KEYFB_LENGTH, "PASFL-KEYFB");
            this.padflpcb = new Gsam(step, CHILD_GSAM_DD, Segment.PAUTDTL1.length(), PADFL_KEYFB_LENGTH, "PADFL-KEYFB");
        }

        /** MAIN-PARA, {@code DBUNLDGS.CBL:164-179}. */
        int mainPara() {
            initialize1000();
            while (!wsEndOfRootSeg.equals("Y")) {
                Integer rc = findNextAuthSummary2000();
                if (rc != null) {
                    return rc;                          // 9999-ABEND: GOBACK
                }
            }
            fileClose4000();
            return 0;                                   // GOBACK; RETURN-CODE is never set on this path
        }

        /** 1000-INITIALIZE, {@code DBUNLDGS.CBL:182-213}. */
        private void initialize1000() {
            LocalDate today = LocalDate.now(step.clock());
            currentDate = today.format(DateTimeFormatter.ofPattern("yyMMdd"));      // ACCEPT CURRENT-DATE FROM DATE
            // ACCEPT CURRENT-YYDDD FROM DAY (:186): CURRENT-YYDDD is read by no statement
            // ACCEPT PRM-INFO FROM SYSIN is commented out (:188): SYSIN is not read
            display("STARTING PROGRAM DBUNLDGS::");
            display("*-------------------------------------*");
            display("TODAYS DATE            :" + currentDate);
            display(" ");
            // the OPEN of OPFILE1 and OPFILE2 is commented out (:195-210)
        }

        /** 2000-FIND-NEXT-AUTH-SUMMARY, {@code DBUNLDGS.CBL:216-259}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthSummary2000() {
            pautPcbStatus = DliStatus.OK;                                           // INITIALIZE PAUT-PCB-STATUS
            DliResult root = pautbpcb.getNext(Segment.PAUTSUM0);                   // CALL 'CBLTDLI' USING FUNC-GN PAUTBPCB
            root.segment().ifPresent(s -> pendingAuthSummary = s);                  //   PENDING-AUTH-SUMMARY ROOT-UNQUAL-SSA
            pcbFeedback();
            if (pautPcbStatus.equals(DliStatus.OK)) {
                // ADD 1 TO WS-NO-SUMRY-READ, WS-AUTH-SMRY-PROC-CNT; MOVE PENDING-AUTH-SUMMARY TO OPFIL1-REC;
                // INITIALIZE ROOT-SEG-KEY, CHILD-SEG-REC; MOVE PA-ACCT-ID TO ROOT-SEG-KEY (:234-240): counters and
                // records that no statement displays or writes (WRITE OPFIL1-REC is commented out, :242)
                if (paAcctIdIsNumeric()) {
                    Integer rc = insertParentSegGsam3100();
                    if (rc != null) {
                        return rc;
                    }
                    wsEndOfChildSeg = " ";                                          // INITIALIZE WS-END-OF-CHILD-SEG
                    while (!wsEndOfChildSeg.equals("Y")) {
                        rc = findNextAuthDtl3000();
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

        /** 3000-FIND-NEXT-AUTH-DTL, {@code DBUNLDGS.CBL:263-297}; the RETURN-CODE if it ends the program. */
        private Integer findNextAuthDtl3000() {
            DliResult child = pautbpcb.getNextWithinParent(Segment.PAUTDTL1);      // CALL 'CBLTDLI' USING FUNC-GNP
            child.segment().ifPresent(s -> pendingAuthDetails = s);                 //   PAUTBPCB PENDING-AUTH-DETAILS
            pcbFeedback();
            if (pautPcbStatus.equals(DliStatus.OK)) {
                // SET MORE-AUTHS TO TRUE; ADD 1 TO WS-NO-SUMRY-READ, WS-AUTH-SMRY-PROC-CNT; MOVE PENDING-AUTH-DETAILS
                // TO CHILD-SEG-REC (:276-280): a flag, counters and a record that no statement reads or writes
                Integer rc = insertChildSegGsam3200();
                if (rc != null) {
                    return rc;
                }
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

        /** 3100-INSERT-PARENT-SEG-GSAM, {@code DBUNLDGS.CBL:300-317}; the RETURN-CODE if it ends the program. */
        private Integer insertParentSegGsam3100() {
            pasflpcb.insert(pendingAuthSummary);        // CALL 'CBLTDLI' USING FUNC-ISRT PASFLPCB PENDING-AUTH-SUMMARY
            if (!pasflpcb.status.equals(DliStatus.OK)) {
                display("GSAM PARENT FAIL :" + pasflpcb.status);
                display("KFB AREA IN GSAM:" + pasflpcb.keyfb);
                return abend9999();
            }
            return null;
        }

        /** 3200-INSERT-CHILD-SEG-GSAM, {@code DBUNLDGS.CBL:319-336}; the RETURN-CODE if it ends the program. */
        private Integer insertChildSegGsam3200() {
            padflpcb.insert(pendingAuthDetails);        // CALL 'CBLTDLI' USING FUNC-ISRT PADFLPCB PENDING-AUTH-DETAILS
            if (!padflpcb.status.equals(DliStatus.OK)) {
                display("GSAM PARENT FAIL :" + padflpcb.status);        // sic: the child paragraph says PARENT
                display("KFB AREA IN GSAM:" + padflpcb.keyfb);
                return abend9999();
            }
            return null;
        }

        /** 4000-FILE-CLOSE, {@code DBUNLDGS.CBL:338-355}: the CLOSE of OPFILE1 and OPFILE2 is commented out. */
        private void fileClose4000() {
            display("CLOSING THE FILE");
        }

        /** 9999-ABEND, {@code DBUNLDGS.CBL:357-363}: MOVE 16 TO RETURN-CODE, GOBACK. */
        private int abend9999() {
            display("DBUNLDGS ABENDING ...");
            return 16;
        }

        /**
         * What the program reads of PAUTBPCB after a call: PAUT-PCB-STATUS and PAUT-KEYFB, as the data access left them
         * (the call's answer, or the one a test forced). The program keeps its own copy of the status, which it
         * INITIALIZEs between calls ({@code DBUNLDGS.CBL:221}, {@code :295}).
         */
        private void pcbFeedback() {
            pautPcbStatus = pautbpcb.status();
            pautKeyfb = CodePage.CP037.decode(pautbpcb.keyFeedbackArea());
        }

        /** IF PA-ACCT-ID IS NUMERIC ({@code DBUNLDGS.CBL:241}): valid packed digits and sign. */
        private boolean paAcctIdIsNumeric() {
            return CODEC.decode(PA_ACCT_ID, Arrays.copyOf(pendingAuthSummary, PA_ACCT_ID.byteLength())) instanceof Decoded.Valid;
        }

        void closeGsam() {
            pasflpcb.close();
            padflpcb.close();
        }

        private void display(String line) {
            step.log().line(line);
        }
    }

    /**
     * A GSAM PCB of DLIGSAMP, PROCOPT=LS: an output dataset of fixed records, the DD2 of its DBD. As IBM documents GSAM
     * (not verified by execution: there is no IMS here), the dataset is opened by the first call and closed when the
     * program ends, normally or not; an ISRT adds the record at the end and answers spaces. The open, write and close
     * go through the shared core's {@link SequentialFile} (OPEN OUTPUT empties the dataset, as DISP=OLD opened for
     * output does); a FILE STATUS other than 00 answers AO, IMS's status for an I/O error on a GSAM dataset. The key
     * feedback area (the record search argument of the record inserted, in IMS) is read by the program only after a
     * failed call: it holds spaces, or what a test forces.
     */
    private static final class Gsam {

        /** AO: a physical I/O error on the dataset (IBM, DL/I status codes). */
        static final String IO_ERROR = "AO";

        private final JobStep step;
        private final SequentialFile file;
        private final int keyfbLength;
        private final String keyfbName;
        String status = DliStatus.OK;
        String keyfb;

        Gsam(JobStep step, String ddName, int recordLength, int keyfbLength, String keyfbName) {
            this.step = step;
            this.file = SequentialFile.fixed(step, ddName, recordLength);
            this.keyfbLength = keyfbLength;
            this.keyfbName = keyfbName;
            this.keyfb = Text.spaces(keyfbLength);
        }

        /** ISRT of one record, announced as (ISRT, DD name). */
        void insert(byte[] record) {
            Optional<Forced> forced = step.responses().at("ISRT", file.ddName());
            if (forced.isEmpty() || Text.isSpaces(forced.get().response())) {
                status = write(record);
            }
            forced.ifPresent(f -> {
                status = Text.move(f.response(), 2);
                Optional.ofNullable(f.detail().get(keyfbName)).ifPresent(k -> keyfb = Text.move(k, keyfbLength));
            });
        }

        private String write(byte[] record) {
            if (!file.isOpen() && !file.open(OpenMode.OUTPUT).equals(FileStatus.OK)) {
                return IO_ERROR;
            }
            return file.write(record).equals(FileStatus.OK) ? DliStatus.OK : IO_ERROR;
        }

        void close() {
            if (file.isOpen()) {
                file.close();
            }
        }
    }
}
