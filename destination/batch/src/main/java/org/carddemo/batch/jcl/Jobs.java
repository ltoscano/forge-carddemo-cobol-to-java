package org.carddemo.batch.jcl;

import static org.carddemo.batch.jcl.Dd.concatenation;
import static org.carddemo.batch.jcl.Dd.create;
import static org.carddemo.batch.jcl.Dd.createGeneration;
import static org.carddemo.batch.jcl.Dd.dataset;
import static org.carddemo.batch.jcl.Dd.dummy;
import static org.carddemo.batch.jcl.Dd.inStream;
import static org.carddemo.batch.jcl.Dd.shr;
import static org.carddemo.batch.jcl.Dd.shrGeneration;
import static org.carddemo.batch.jcl.Dd.sysout;
import static org.carddemo.batch.jcl.Step.exec;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.carddemo.batch.jcl.Dd.Disp;
import org.carddemo.batch.jcl.Step.Cond.Op;

/**
 * The jobs of the legacy that run programs or copy and sort ({@code legacy/app/jcl/}), read once from their JCL and
 * written here (decision JR1): every step, every DD statement, PARM, COND and in-stream data as the JCL has them,
 * with the lines they come from. What is left out, everywhere: the JOB statement's accounting and output classes,
 * {@code JOBLIB JCLLIB} and {@code STEPLIB} (the load library: a program is found by its name, {@code Programs}),
 * UNIT, SPACE and BLKSIZE (where a dataset is kept is the {@code Catalog}'s business). Procedure REPROC
 * ({@code legacy/app/proc/REPROC.prc:21-28}) is expanded where a job calls it, its SYSIN {@code &CNTLLIB(REPROCT)}
 * being the one statement of {@code legacy/app/ctl/REPROCT.ctl:15} (the member of
 * {@code app-transaction-type-db2/ctl/REPROCT.ctl} is the same). {@code legacy/app/proc/TRANREPT.prc} is a copy of
 * the steps of {@code TRANREPT.jcl} that no member of the JCL library calls: the job CORPT00C submits through the
 * internal reader calls it ({@code legacy/app/cbl/CORPT00C.cbl:82-125}), so it is kept here as a procedure
 * ({@link #procedures()}, unit batch-internal-reader).
 *
 * <p>The jobs that define and refresh the datasets (unit batch-dataset-jobs, issue #58) follow CBTRN01C's: their
 * IDCAMS commands, IEBGENER copies and SDSF operator commands are the cards of the JCL, line for line. A sequential
 * dataset a utility reads gets the record length of the cluster it is loaded into ({@code RECORDSIZE}) or of the
 * dataset it is copied to ({@code LRECL}), cited at the DD: the label of the dataset, which z/OS reads, has no
 * counterpart here (decision DJ6).
 */
public final class Jobs {

    private static final String HLQ = "AWS.M2.CARDDEMO.";
    private static final String ACCTDATA = HLQ + "ACCTDATA.VSAM.KSDS";
    private static final String CARDDATA = HLQ + "CARDDATA.VSAM.KSDS";
    private static final String CUSTDATA = HLQ + "CUSTDATA.VSAM.KSDS";
    private static final String CARDXREF = HLQ + "CARDXREF.VSAM.KSDS";
    private static final String TRANSACT = HLQ + "TRANSACT.VSAM.KSDS";
    private static final String TCATBALF = HLQ + "TCATBALF.VSAM.KSDS";

    /** {@code legacy/app/ctl/REPROCT.ctl:15}, the SYSIN of procedure REPROC. */
    private static final String REPROCT = "    REPRO INFILE(FILEIN) OUTFILE(FILEOUT)";

    private Jobs() {
    }

    /**
     * The dataset FTPJCLS sends ({@code legacy/app/jcl/FTPJCL.JCL:40}; {@code CARDEMO}, with one D, as the job writes
     * it). No job of the legacy creates it, so nothing in the tree gives its record format: FB 80 is an assumption
     * (decision EE3), the record of a card image.
     */
    static final Dd.DataSet FTP_TEST = new Dd.DataSet("AWS.M2.CARDEMO.FTP.TEST", Optional.empty(), Disp.SHR, "FB", 80);

    /** Every job, CBTRN01C's included. */
    public static List<JobDefinition> all() {
        return List.of(readacct(), readcard(), readcust(), readxref(), posttran(), intcalc(), tranrept(), cbexport(),
                cbimport(), waitstep(), combtran(), prtcatbl(), tranbkp(), creastmt(), cbtrn01c(), ftpjcls(), txt2pdf1(),
                acctfile(), cardfile(), custfile(), xreffile(), tranfile(), discgrp(), tcatbalf(), trancatg(), trantype(),
                dusrsecj(), dalyrejs(), defgdgb(), defgdgd(), reptfile(), tranidx(), intrdrj1(), intrdrj2(), cbpaup0j(),
                dbpautp0(), loadpadb(), unldgsam(), unldpadb(), mnttrdb2(), tranextr(), closefil(), openfil());
    }

    /**
     * The catalogued procedures a job may call with {@code EXEC PROC=} ({@code legacy/app/proc/}), each written as a job
     * whose name is the procedure's and whose steps are its steps: TRANREPT, called by the job CORPT00C submits. REPROC
     * is not here: it is called only from the jobs above and from TRANREPT, and is expanded where it is called.
     */
    public static List<JobDefinition> procedures() {
        return List.of(tranreptProcedure());
    }

    public static Optional<JobDefinition> procedure(String name) {
        return procedures().stream().filter(p -> p.name().equals(name.toUpperCase(Locale.ROOT))).findFirst();
    }

    /**
     * The record format and length of a sequential dataset, as the catalog of z/OS keeps them for a dataset a program
     * opens by its name rather than through a DD (the PUT of FTP): from a DD of these jobs that gives them, else the
     * assumptions written here ({@link #FTP_TEST}); empty when nothing gives them.
     */
    public static Optional<Dd.DataSet> attributes(String dsn) {
        return java.util.stream.Stream.concat(
                        all().stream().flatMap(j -> j.steps().stream()).flatMap(s -> s.dds().stream())
                                .flatMap(d -> d.parts().stream()),
                        java.util.stream.Stream.of(FTP_TEST))
                .filter(p -> p instanceof Dd.DataSet d && d.dsn().equals(dsn) && d.generation().isEmpty() && d.lrecl() > 0)
                .map(p -> (Dd.DataSet) p).findFirst();
    }

    public static Optional<JobDefinition> named(String name) {
        return all().stream().filter(j -> j.name().equals(name.toUpperCase(Locale.ROOT))).findFirst();
    }

    /**
     * Step PRC001 of procedure REPROC called by step {@code step}: IDCAMS REPRO of FILEIN to FILEOUT
     * ({@code REPROC.prc:21-28}, the job overriding FILEIN and FILEOUT).
     */
    private static Step reproc(String step, String source, Dd filein, Dd fileout) {
        return exec(step, "IDCAMS", source + "; legacy/app/proc/REPROC.prc:21-28", sysout("SYSPRINT"), filein, fileout,
                inStream("SYSIN", REPROCT)).inProcedure("PRC001");
    }

    static JobDefinition readacct() {
        String j = "legacy/app/jcl/READACCT.jcl";
        return JobDefinition.of("READACCT", j,
                exec("PREDEL", "IEFBR14", j + ":22-28",
                        dataset("DD01", HLQ + "ACCTDATA.PSCOMP", Disp.MOD_DELETE_DELETE),
                        dataset("DD02", HLQ + "ACCTDATA.ARRYPS", Disp.MOD_DELETE_DELETE),
                        dataset("DD03", HLQ + "ACCTDATA.VBPS", Disp.MOD_DELETE_DELETE)),
                exec("STEP05", "CBACT01C", j + ":32-50",
                        shr("ACCTFILE", ACCTDATA),
                        create("OUTFILE", HLQ + "ACCTDATA.PSCOMP", "FB", 107),
                        create("ARRYFILE", HLQ + "ACCTDATA.ARRYPS", "FB", 110),
                        create("VBRCFILE", HLQ + "ACCTDATA.VBPS", "VB", 84),
                        sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition readcard() {
        String j = "legacy/app/jcl/READCARD.jcl";
        return JobDefinition.of("READCARD", j,
                exec("STEP05", "CBACT02C", j + ":22-28", shr("CARDFILE", CARDDATA), sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition readcust() {
        String j = "legacy/app/jcl/READCUST.jcl";
        return JobDefinition.of("READCUST", j,
                exec("STEP05", "CBCUS01C", j + ":21-27", shr("CUSTFILE", CUSTDATA), sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition readxref() {
        String j = "legacy/app/jcl/READXREF.jcl";
        return JobDefinition.of("READXREF", j,
                exec("STEP05", "CBACT03C", j + ":22-28", shr("XREFFILE", CARDXREF), sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition posttran() {
        String j = "legacy/app/jcl/POSTTRAN.jcl";
        return JobDefinition.of("POSTTRAN", j,
                exec("STEP15", "CBTRN02C", j + ":23-42",
                        sysout("SYSPRINT"), sysout("SYSOUT"),
                        shr("TRANFILE", TRANSACT),
                        shr("DALYTRAN", HLQ + "DALYTRAN.PS"),
                        shr("XREFFILE", CARDXREF),
                        createGeneration("DALYREJS", HLQ + "DALYREJS", 1, "F", 430),
                        shr("ACCTFILE", ACCTDATA),
                        shr("TCATBALF", TCATBALF)));
    }

    static JobDefinition intcalc() {
        String j = "legacy/app/jcl/INTCALC.jcl";
        return JobDefinition.of("INTCALC", j,
                exec("STEP15", "CBACT04C", j + ":22-41",
                        sysout("SYSPRINT"), sysout("SYSOUT"),
                        shr("TCATBALF", TCATBALF),
                        shr("XREFFILE", CARDXREF),
                        shr("XREFFIL1", HLQ + "CARDXREF.VSAM.AIX.PATH"),
                        shr("ACCTFILE", ACCTDATA),
                        shr("DISCGRP", HLQ + "DISCGRP.VSAM.KSDS"),
                        createGeneration("TRANSACT", HLQ + "SYSTRAN", 1, "F", 350)).parm("2022071800"));
    }

    static JobDefinition tranrept() {
        String j = "legacy/app/jcl/TRANREPT.jcl";
        return JobDefinition.of("TRANREPT", j,
                reproc("STEP05R", j + ":23-33",
                        shr("FILEIN", TRANSACT),
                        createGeneration("FILEOUT", HLQ + "TRANSACT.BKUP", 1, "FB", 350)),
                exec("STEP05R", "SORT", j + ":37-55",
                        shrGeneration("SORTIN", HLQ + "TRANSACT.BKUP", 1, "FB", 350),       // created at :29-33
                        inStream("SYMNAMES",
                                "TRAN-CARD-NUM,263,16,ZD",
                                "TRAN-PROC-DT,305,10,CH",
                                "PARM-START-DATE,C'2022-01-01'                                      //Date",
                                "PARM-END-DATE,C'2022-07-06'                                        //Date"),
                        inStream("SYSIN",
                                " SORT FIELDS=(TRAN-CARD-NUM,A)",
                                " INCLUDE COND=(TRAN-PROC-DT,GE,PARM-START-DATE,AND,",
                                "         TRAN-PROC-DT,LE,PARM-END-DATE)"),
                        sysout("SYSOUT"),
                        createGeneration("SORTOUT", HLQ + "TRANSACT.DALY", 1, "FB", 350)),  // DCB=(*.SORTIN)
                exec("STEP10R", "CBTRN03C", j + ":59-80",
                        sysout("SYSOUT"), sysout("SYSPRINT"),
                        shrGeneration("TRANFILE", HLQ + "TRANSACT.DALY", 1, "FB", 350),
                        shr("CARDXREF", CARDXREF),
                        shr("TRANTYPE", HLQ + "TRANTYPE.VSAM.KSDS"),
                        shr("TRANCATG", HLQ + "TRANCATG.VSAM.KSDS"),
                        shr("DATEPARM", HLQ + "DATEPARM"),
                        createGeneration("TRANREPT", HLQ + "TRANREPT", 1, "FB", 133)));
    }

    static JobDefinition cbexport() {
        String j = "legacy/app/jcl/CBEXPORT.jcl";
        return JobDefinition.of("CBEXPORT", j,
                exec("STEP01", "IDCAMS", j + ":24-39",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DELETE AWS.M2.CARDDEMO.EXPORT.DATA CLUSTER PURGE",
                                "  SET MAXCC = 0",
                                "",
                                "  DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.EXPORT.DATA) -",
                                "                  INDEXED -",
                                "                  KEYS(4 28) -",
                                "                  RECORDSIZE(500 500) -",
                                "                  CYLINDERS(10 5) -",
                                "                  FREESPACE(10 10) -",
                                "                  SHAREOPTIONS(2 3)) -",
                                "         DATA (NAME(AWS.M2.CARDDEMO.EXPORT.DATA.DATA)) -",
                                "         INDEX (NAME(AWS.M2.CARDDEMO.EXPORT.DATA.INDEX))")),
                exec("STEP02", "CBEXPORT", j + ":43-68",
                        shr("CUSTFILE", CUSTDATA),
                        shr("ACCTFILE", ACCTDATA),
                        shr("XREFFILE", CARDXREF),
                        shr("TRANSACT", TRANSACT),
                        shr("CARDFILE", CARDDATA),
                        shr("EXPFILE", HLQ + "EXPORT.DATA"),
                        sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition cbimport() {
        String j = "legacy/app/jcl/CBIMPORT.jcl";
        return JobDefinition.of("CBIMPORT", j,
                exec("STEP01", "CBIMPORT", j + ":22-65",
                        shr("EXPFILE", HLQ + "EXPORT.DATA"),
                        create("CUSTOUT", HLQ + "CUSTDATA.IMPORT", "FB", 500),
                        create("ACCTOUT", HLQ + "ACCTDATA.IMPORT", "FB", 300),
                        create("XREFOUT", HLQ + "CARDXREF.IMPORT", "FB", 50),
                        create("TRNXOUT", HLQ + "TRANSACT.IMPORT", "FB", 350),
                        create("ERROUT", HLQ + "IMPORT.ERRORS", "FB", 132),
                        sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    static JobDefinition waitstep() {
        String j = "legacy/app/jcl/WAITSTEP.jcl";
        return JobDefinition.of("WAITSTEP", j,
                exec("WAIT", "COBSWAIT", j + ":22-27",
                        sysout("SYSOUT"),
                        inStream("SYSIN", "00003600      VALUE IN CENTISECONDS                                     00080000")));
    }

    static JobDefinition combtran() {
        String j = "legacy/app/jcl/COMBTRAN.jcl";
        return JobDefinition.of("COMBTRAN", j,
                exec("STEP05R", "SORT", j + ":22-37",
                        concatenation("SORTIN",
                                shrGeneration("SORTIN", HLQ + "TRANSACT.BKUP", 0, "FB", 350),      // TRANBKP.jcl:29-33
                                shrGeneration("SORTIN", HLQ + "SYSTRAN", 0, "F", 350)),            // INTCALC.jcl:37-41
                        inStream("SYMNAMES", "TRAN-ID,1,16,CH"),
                        inStream("SYSIN", " SORT FIELDS=(TRAN-ID,A)"),
                        sysout("SYSOUT"),
                        createGeneration("SORTOUT", HLQ + "TRANSACT.COMBINED", 1, "FB", 350)),  // DCB=(*.SORTIN)
                exec("STEP10", "IDCAMS", j + ":41-49",
                        sysout("SYSPRINT"),
                        shrGeneration("TRANSACT", HLQ + "TRANSACT.COMBINED", 1, "FB", 350),
                        shr("TRANVSAM", TRANSACT),
                        inStream("SYSIN", "   REPRO INFILE(TRANSACT) OUTFILE(TRANVSAM)")));
    }

    static JobDefinition prtcatbl() {
        String j = "legacy/app/jcl/PRTCATBL.jcl";
        return JobDefinition.of("PRTCATBL", j,
                exec("DELDEF", "IEFBR14", j + ":21-25",
                        dataset("THEFILE", HLQ + "TCATBALF.REPT", Disp.MOD_DELETE)),
                reproc("STEP05R", j + ":29-39",
                        shr("FILEIN", TCATBALF),
                        createGeneration("FILEOUT", HLQ + "TCATBALF.BKUP", 1, "FB", 50)),
                exec("STEP10R", "SORT", j + ":43-63",
                        shrGeneration("SORTIN", HLQ + "TCATBALF.BKUP", 1, "FB", 50),         // created at :35-39
                        inStream("SYMNAMES",
                                "TRANCAT-ACCT-ID,1,11,ZD",
                                "TRANCAT-TYPE-CD,12,2,CH",
                                "TRANCAT-CD,14,4,ZD",
                                "TRAN-CAT-BAL,18,11,ZD"),
                        inStream("SYSIN",
                                " SORT FIELDS=(TRANCAT-ACCT-ID,A,TRANCAT-TYPE-CD,A,TRANCAT-CD,A)",
                                " OUTREC FIELDS=(TRANCAT-ACCT-ID,X,",
                                "     TRANCAT-TYPE-CD,X,",
                                "     TRANCAT-CD,X,",
                                "     TRAN-CAT-BAL,EDIT=(TTTTTTTTT.TT),9X)"),
                        sysout("SYSOUT"),
                        create("SORTOUT", HLQ + "TCATBALF.REPT", "FB", 40)));
    }

    static JobDefinition tranbkp() {
        String j = "legacy/app/jcl/TRANBKP.jcl";
        return JobDefinition.of("TRANBKP", j,
                reproc("STEP05R", j + ":23-33",
                        shr("FILEIN", TRANSACT),
                        createGeneration("FILEOUT", HLQ + "TRANSACT.BKUP", 1, "FB", 350)),
                exec("STEP05", "IDCAMS", j + ":37-46",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0",
                                "   DELETE AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX -",
                                "          ALTERNATEINDEX",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":51-68",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(16 0) -",
                                "          RECORDSIZE(350 350) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.INDEX) -",
                                "          )")).cond(4, Op.LT));
    }

    static JobDefinition creastmt() {
        String j = "legacy/app/jcl/CREASTMT.JCL";
        return JobDefinition.of("CREASTMT", j,
                exec("DELDEF01", "IDCAMS", j + ":22-40",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DELETE    AWS.M2.CARDDEMO.TRXFL.SEQ",
                                "  DELETE    AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS                     -",
                                "            CLUSTER",
                                "  SET       MAXCC = 0",
                                "  DEFINE    CLUSTER  (NAME(AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS)     -",
                                "                      KEYS(32 0)                                -",
                                "                      VOLUMES(TSU023)                           -",
                                "                      RECORDSIZE(350 350)                       -",
                                "                      SHAREOPTIONS(2 3)                         -",
                                "                      ERASE                                     -",
                                "                      INDEXED                                   -",
                                "                      CYL(1 5))                                 -",
                                "            DATA      (NAME(AWS.M2.CARDDEMO.TRXFL.DATA)         -",
                                "                      CISZ(4096))                               -",
                                "            INDEX     (NAME(AWS.M2.CARDDEMO.TRXFL.INDEX))")),
                exec("STEP010", "SORT", j + ":44-55",
                        shr("SORTIN", TRANSACT),
                        sysout("SYSPRINT"), sysout("SYSOUT"),
                        create("SORTOUT", HLQ + "TRXFL.SEQ", "FB", 350),
                        inStream("SYSIN",
                                "  SORT FIELDS=(263,16,CH,A,1,16,CH,A)",
                                "  OUTREC FIELDS=(1:263,16,17:1,262,279:279,50)")),
                exec("STEP020", "IDCAMS", j + ":56-62",
                        sysout("SYSPRINT"),
                        shr("INFILE", HLQ + "TRXFL.SEQ", "FB", 350),                          // created at :48-51
                        shr("OUTFILE", HLQ + "TRXFL.VSAM.KSDS"),
                        inStream("SYSIN", "  REPRO INFILE(INFILE) OUTFILE(OUTFILE)")).cond(0, Op.NE),
                exec("STEP030", "IEFBR14", j + ":66-75",
                        dataset("HTMLFILE", HLQ + "STATEMNT.HTML", Disp.MOD_DELETE_DELETE),
                        dataset("STMTFILE", HLQ + "STATEMNT.PS", Disp.MOD_DELETE_DELETE)).cond(0, Op.NE),
                exec("STEP040", "CBSTM03A", j + ":79-96",
                        sysout("SYSPRINT"), sysout("SYSOUT"),
                        shr("TRNXFILE", HLQ + "TRXFL.VSAM.KSDS"),
                        shr("XREFFILE", CARDXREF),
                        shr("ACCTFILE", ACCTDATA),
                        shr("CUSTFILE", CUSTDATA),
                        create("STMTFILE", HLQ + "STATEMNT.PS", "FB", 80),
                        create("HTMLFILE", HLQ + "STATEMNT.HTML", "FB", 100)).cond(0, Op.NE));
    }

    /**
     * CBTRN01C, which no job runs: a job without schedule under its launch contract (decision S6), the bindings of
     * {@code bounded-contexts/decisions.json} (aliases of CBTRN01C): DALYTRAN, TRANFILE, XREFFILE and ACCTFILE as
     * POSTTRAN binds them for CBTRN02C ({@code POSTTRAN.jcl:28-42}), CUSTFILE and CARDFILE the customer and card
     * masters. The binding is an assumption, proven by no job. The job and its step are named after the program
     * (decision JR2).
     */
    static JobDefinition cbtrn01c() {
        return JobDefinition.of("CBTRN01C", "decision S6; bounded-contexts/decisions.json",
                exec("STEP01", "CBTRN01C", "decision S6",
                        shr("DALYTRAN", HLQ + "DALYTRAN.PS"),
                        shr("CUSTFILE", CUSTDATA),
                        shr("XREFFILE", CARDXREF),
                        shr("CARDFILE", CARDDATA),
                        shr("ACCTFILE", ACCTDATA),
                        shr("TRANFILE", TRANSACT),
                        sysout("SYSOUT"), sysout("SYSPRINT")));
    }

    /**
     * FTPJCLS, member FTPJCL ({@code legacy/app/jcl/FTPJCL.JCL:1}: the JOB statement names it FTPJCLS, decision EE1):
     * one FTP step whose input is the server, the user, the password, then the subcommands. The PARM of the step is
     * commented out in the job ({@code :31}); REGION is left out as everywhere.
     */
    static JobDefinition ftpjcls() {
        String j = "legacy/app/jcl/FTPJCL.JCL";
        return JobDefinition.of("FTPJCLS", j,
                exec("STEP1", "FTP", j + ":30-41",
                        inStream("SYSIN",
                                " 172.31.21.124",
                                " carddemousr",
                                " ftpdemo1",
                                " ASCII",
                                " pwd",
                                " dir",
                                " cd /ftpfolder",
                                " PUT 'AWS.M2.CARDEMO.FTP.TEST' welcome.txt",
                                " QUIT")));
    }

    /**
     * TXT2PDF1 ({@code legacy/app/jcl/TXT2PDF1.JCL}): TSO in batch (IKJEFT1B) runs the exec TXT2PDF on the statements
     * CBSTM03A writes (INDD, FB 80 as created at {@code CREASTMT.JCL:79-96}) into
     * {@code AWS.M2.CARDDEMO.STATEMNT.PS.PDF}. STEPLIB and SYSEXEC (the load and exec libraries of TXT2PDF, {@code :28-31})
     * are left out: the converter is {@code org.carddemo.batch.utility.Tso} (decision S15). COND=(0,NE) on the first
     * step of the job tests nothing.
     */
    static JobDefinition txt2pdf1() {
        String j = "legacy/app/jcl/TXT2PDF1.JCL";
        return JobDefinition.of("TXT2PDF1", j,
                exec("TXT2PDF", "IKJEFT1B", j + ":24-40",
                        shr("INDD", HLQ + "STATEMNT.PS", "FB", 80),                         // created at CREASTMT.JCL:79-96
                        sysout("SYSPRINT"), sysout("SYSTSPRT"),
                        inStream("SYSTSIN",
                                " %TXT2PDF BROWSE Y IN DD:INDD +",
                                " OUT 'AWS.M2.CARDDEMO.STATEMNT.PS.PDF'")).cond(0, Op.NE));
    }

    /**
     * ACCTFILE: the account cluster deleted, defined and reloaded from the sample ({@code :54-62}); the online file is
     * not closed around it.
     */
    static JobDefinition acctfile() {
        String j = "legacy/app/jcl/ACCTFILE.jcl";
        return JobDefinition.of("ACCTFILE", j,
                exec("STEP05", "IDCAMS", j + ":22-28",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":33-50",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(11 0) -",
                                "          RECORDSIZE(300 300) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":54-62",
                        sysout("SYSPRINT"),
                        shr("ACCTDATA", HLQ + "ACCTDATA.PS", "FB", 300),          // RECORDSIZE(300 300), :41
                        shr("ACCTVSAM", ACCTDATA),
                        inStream("SYSIN",
                                "   REPRO INFILE(ACCTDATA) OUTFILE(ACCTVSAM)")));
    }

    /**
     * CARDFILE: CARDDAT and CARDAIX closed in the region, the card cluster and its alternate index deleted, defined,
     * reloaded and the index built, the files opened again.
     */
    static JobDefinition cardfile() {
        String j = "legacy/app/jcl/CARDFILE.jcl";
        return JobDefinition.of("CARDFILE", j,
                exec("CLCIFIL", "SDSF", j + ":22-28",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(CARDDAT ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(CARDAIX ) CLO'")),
                exec("STEP05", "IDCAMS", j + ":33-42",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0",
                                "   DELETE AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX -",
                                "          ALTERNATEINDEX",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":47-64",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(16 0) -",
                                "          RECORDSIZE(150 150) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":68-76",
                        sysout("SYSPRINT"),
                        shr("CARDDATA", HLQ + "CARDDATA.PS", "FB", 150),          // RECORDSIZE(150 150), :55
                        shr("CARDVSAM", CARDDATA),
                        inStream("SYSIN",
                                "   REPRO INFILE(CARDDATA) OUTFILE(CARDVSAM)")),
                exec("STEP40", "IDCAMS", j + ":80-93",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE ALTERNATEINDEX (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX)-",
                                "   RELATE(AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS)                    -",
                                "   KEYS(11 16)                                                   -",
                                "   NONUNIQUEKEY                                                  -",
                                "   UPGRADE                                                       -",
                                "   RECORDSIZE(150,150)                                           -",
                                "   VOLUMES(AWSHJ1)                                               -",
                                "   CYLINDERS(5,1))                                               -",
                                "   DATA (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.DATA))           -",
                                "   INDEX (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.INDEX))")),
                exec("STEP50", "IDCAMS", j + ":97-103",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DEFINE PATH                                           -",
                                "   (NAME(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.PATH)        -",
                                "    PATHENTRY(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX))")),
                exec("STEP60", "IDCAMS", j + ":107-113",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   BLDINDEX                                                      -",
                                "   INDATASET(AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS)                 -",
                                "   OUTDATASET(AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX)")),
                exec("OPCIFIL", "SDSF", j + ":118-124",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(CARDDAT ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(CARDAIX ) OPE'")));
    }

    /**
     * CUSTFILE: CUSTDAT closed in the region, the customer cluster deleted, defined and reloaded, CUSTDAT opened
     * again.
     */
    static JobDefinition custfile() {
        String j = "legacy/app/jcl/CUSTFILE.jcl";
        return JobDefinition.of("CUSTFILE", j,
                exec("CLCIFIL", "SDSF", j + ":22-27",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(CUSTDAT ) CLO'")),
                exec("STEP05", "IDCAMS", j + ":32-38",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":43-60",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(9 0) -",
                                "          RECORDSIZE(500 500) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":64-72",
                        sysout("SYSPRINT"),
                        shr("CUSTDATA", HLQ + "CUSTDATA.PS", "FB", 500),          // RECORDSIZE(500 500), :51
                        shr("CUSTVSAM", CUSTDATA),
                        inStream("SYSIN",
                                "   REPRO INFILE(CUSTDATA) OUTFILE(CUSTVSAM)")),
                exec("OPCIFIL", "SDSF", j + ":76-81",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(CUSTDAT ) OPE'")));
    }

    /**
     * XREFFILE: the cross-reference cluster and its alternate index deleted, defined, reloaded, the index built; the
     * online files are not closed around it.
     */
    static JobDefinition xreffile() {
        String j = "legacy/app/jcl/XREFFILE.jcl";
        return JobDefinition.of("XREFFILE", j,
                exec("STEP05", "IDCAMS", j + ":22-31",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0",
                                "   DELETE  AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX  -",
                                "          ALTERNATEINDEX",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":36-53",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(16 0) -",
                                "          RECORDSIZE(50 50) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":57-65",
                        sysout("SYSPRINT"),
                        shr("XREFDATA", HLQ + "CARDXREF.PS", "FB", 50),           // RECORDSIZE(50 50), :44
                        shr("XREFVSAM", CARDXREF),
                        inStream("SYSIN",
                                "   REPRO INFILE(XREFDATA) OUTFILE(XREFVSAM)")),
                exec("STEP20", "IDCAMS", j + ":69-83",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE ALTERNATEINDEX (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX)-",
                                "   RELATE(AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS)                    -",
                                "   KEYS(11,25)                                                   -",
                                "   NONUNIQUEKEY                                                  -",
                                "   UPGRADE                                                       -",
                                "   RECORDSIZE(50,50)                                             -",
                                "   FREESPACE(10,20)                                              -",
                                "   VOLUMES(AWSHJ1)                                               -",
                                "   CYLINDERS(5,1))                                               -",
                                "   DATA (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.DATA))           -",
                                "   INDEX (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.INDEX))")),
                exec("STEP25", "IDCAMS", j + ":87-93",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DEFINE PATH                                           -",
                                "   (NAME(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH)        -",
                                "    PATHENTRY(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX))")),
                exec("STEP30", "IDCAMS", j + ":97-103",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   BLDINDEX                                                      -",
                                "   INDATASET(AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS)                 -",
                                "   OUTDATASET(AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX)")));
    }

    /**
     * TRANFILE: TRANSACT and CXACAIX closed, the transaction cluster and its alternate index deleted, defined,
     * reloaded from {@code DALYTRAN.PS.INIT} ({@code :70}), the index built, the files opened again.
     */
    static JobDefinition tranfile() {
        String j = "legacy/app/jcl/TRANFILE.jcl";
        return JobDefinition.of("TRANFILE", j,
                exec("CLCIFIL", "SDSF", j + ":22-28",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(TRANSACT ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(CXACAIX ) CLO'")),
                exec("STEP05", "IDCAMS", j + ":32-41",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS -",
                                "          CLUSTER",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0",
                                "   DELETE AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX -",
                                "          ALTERNATEINDEX",
                                "   IF MAXCC LE 08 THEN SET MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":46-63",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(16 0) -",
                                "          RECORDSIZE(350 350) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":67-75",
                        sysout("SYSPRINT"),
                        shr("TRANSACT", HLQ + "DALYTRAN.PS.INIT", "FB", 350),     // RECORDSIZE(350 350), :54
                        shr("TRANVSAM", TRANSACT),
                        inStream("SYSIN",
                                "   REPRO INFILE(TRANSACT) OUTFILE(TRANVSAM)")),
                exec("STEP20", "IDCAMS", j + ":79-92",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE ALTERNATEINDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX)-",
                                "   RELATE(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS)                    -",
                                "   KEYS(26 304)                                                  -",
                                "   NONUNIQUEKEY                                                  -",
                                "   UPGRADE                                                       -",
                                "   RECORDSIZE(350,350)                                           -",
                                "   VOLUMES(AWSHJ1)                                               -",
                                "   CYLINDERS(5,1))                                               -",
                                "   DATA (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.DATA))           -",
                                "   INDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.INDEX))")),
                exec("STEP25", "IDCAMS", j + ":96-102",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DEFINE PATH                                           -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.PATH)        -",
                                "    PATHENTRY(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX))")),
                exec("STEP30", "IDCAMS", j + ":106-112",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   BLDINDEX                                                      -",
                                "   INDATASET(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS)                 -",
                                "   OUTDATASET(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX)")),
                exec("OPCIFIL", "SDSF", j + ":116-122",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(TRANSACT ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(CXACAIX ) OPE'")));
    }

    /**
     * DISCGRP: the cluster deleted ({@code SET MAXCC = 0} whatever the DELETE gave), defined and reloaded from {@code
     * DISCGRP.PS}, the output DD with DISP=OLD.
     */
    static JobDefinition discgrp() {
        String j = "legacy/app/jcl/DISCGRP.jcl";
        return JobDefinition.of("DISCGRP", j,
                exec("STEP05", "IDCAMS", j + ":22-28",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS -",
                                "          CLUSTER",
                                "   SET    MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":33-50",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(16 0) -",
                                "          RECORDSIZE(50 50) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":54-62",
                        sysout("SYSPRINT"),
                        shr("DISCGRP", HLQ + "DISCGRP.PS", "FB", 50),           // RECORDSIZE(50 50), :41
                        dataset("DISCVSAM", HLQ + "DISCGRP.VSAM.KSDS", Disp.OLD),
                        inStream("SYSIN",
                                "   REPRO INFILE(DISCGRP) OUTFILE(DISCVSAM)")));
    }

    /**
     * TCATBALF: the cluster deleted ({@code SET MAXCC = 0} whatever the DELETE gave), defined and reloaded from {@code
     * TCATBALF.PS}, the output DD with DISP=OLD.
     */
    static JobDefinition tcatbalf() {
        String j = "legacy/app/jcl/TCATBALF.jcl";
        return JobDefinition.of("TCATBALF", j,
                exec("STEP05", "IDCAMS", j + ":22-28",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS -",
                                "          CLUSTER",
                                "   SET    MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":33-50",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(17 0) -",
                                "          RECORDSIZE(50 50) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":54-62",
                        sysout("SYSPRINT"),
                        shr("TCATBAL", HLQ + "TCATBALF.PS", "FB", 50),          // RECORDSIZE(50 50), :41
                        dataset("TCATBALV", HLQ + "TCATBALF.VSAM.KSDS", Disp.OLD),
                        inStream("SYSIN",
                                "   REPRO INFILE(TCATBAL) OUTFILE(TCATBALV)")));
    }

    /**
     * TRANCATG: the cluster deleted ({@code SET MAXCC = 0} whatever the DELETE gave), defined and reloaded from {@code
     * TRANCATG.PS}, the output DD with DISP=OLD.
     */
    static JobDefinition trancatg() {
        String j = "legacy/app/jcl/TRANCATG.jcl";
        return JobDefinition.of("TRANCATG", j,
                exec("STEP05", "IDCAMS", j + ":22-28",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS -",
                                "          CLUSTER",
                                "   SET    MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":33-50",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(6 0) -",
                                "          RECORDSIZE(60 60) -",
                                "          SHAREOPTIONS(2 3) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":54-62",
                        sysout("SYSPRINT"),
                        shr("TRANCATG", HLQ + "TRANCATG.PS", "FB", 60),         // RECORDSIZE(60 60), :41
                        dataset("TCATVSAM", HLQ + "TRANCATG.VSAM.KSDS", Disp.OLD),
                        inStream("SYSIN",
                                "   REPRO INFILE(TRANCATG) OUTFILE(TCATVSAM)")));
    }

    /**
     * TRANTYPE: the cluster deleted ({@code SET MAXCC = 0} whatever the DELETE gave), defined and reloaded from {@code
     * TRANTYPE.PS}, the output DD with DISP=OLD.
     */
    static JobDefinition trantype() {
        String j = "legacy/app/jcl/TRANTYPE.jcl";
        return JobDefinition.of("TRANTYPE", j,
                exec("STEP05", "IDCAMS", j + ":22-28",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DELETE AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS -",
                                "          CLUSTER",
                                "   SET    MAXCC = 0")),
                exec("STEP10", "IDCAMS", j + ":33-50",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE CLUSTER (NAME(AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS) -",
                                "          CYLINDERS(1 5) -",
                                "          VOLUMES(AWSHJ1 -",
                                "          ) -",
                                "          KEYS(2 0) -",
                                "          RECORDSIZE(60 60) -",
                                "          SHAREOPTIONS(1 4) -",
                                "          ERASE -",
                                "          INDEXED -",
                                "          ) -",
                                "          DATA (NAME(AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS.DATA) -",
                                "          ) -",
                                "          INDEX (NAME(AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS.INDEX) -",
                                "          )")),
                exec("STEP15", "IDCAMS", j + ":54-62",
                        sysout("SYSPRINT"),
                        shr("TRANTYPE", HLQ + "TRANTYPE.PS", "FB", 60),         // RECORDSIZE(60 60), :41
                        dataset("TTYPVSAM", HLQ + "TRANTYPE.VSAM.KSDS", Disp.OLD),
                        inStream("SYSIN",
                                "   REPRO INFILE(TRANTYPE) OUTFILE(TTYPVSAM)")));
    }

    /**
     * DUSRSECJ: the user security file written from the in-stream records of the job ({@code :34-45}) by IEBGENER, the
     * cluster deleted and defined in one step, and reloaded from that file.
     */
    static JobDefinition dusrsecj() {
        String j = "legacy/app/jcl/DUSRSECJ.jcl";
        return JobDefinition.of("DUSRSECJ", j,
                exec("PREDEL", "IEFBR14", j + ":23-26",
                        dataset("DD01", HLQ + "USRSEC.PS", Disp.MOD_DELETE_DELETE)),
                exec("STEP01", "IEBGENER", j + ":32-52",
                        inStream("SYSUT1",
                                "ADMIN001MARGARET            GOLD                PASSWORDA",
                                "ADMIN002RUSSELL             RUSSELL             PASSWORDA",
                                "ADMIN003RAYMOND             WHITMORE            PASSWORDA",
                                "ADMIN004EMMANUEL            CASGRAIN            PASSWORDA",
                                "ADMIN005GRANVILLE           LACHAPELLE          PASSWORDA",
                                "USER0001LAWRENCE            THOMAS              PASSWORDU",
                                "USER0002AJITH               KUMAR               PASSWORDU",
                                "USER0003LAURITZ             ALME                PASSWORDU",
                                "USER0004AVERARDO            MAZZI               PASSWORDU",
                                "USER0005LEE                 TING                PASSWORDU"),
                        create("SYSUT2", HLQ + "USRSEC.PS", "FB", 80),
                        sysout("SYSPRINT"),
                        dummy("SYSIN")),
                exec("STEP02", "IDCAMS", j + ":58-74",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                " DELETE                  AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS",
                                " SET       MAXCC = 0",
                                " DEFINE    CLUSTER (NAME(AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS)    -",
                                "                    KEYS(8,0)                                 -",
                                "                    RECORDSIZE(80,80)                         -",
                                "                    REUSE                                     -",
                                "                    INDEXED                                   -",
                                "                    TRACKS(45,15)                             -",
                                "                    FREESPACE(10,15)                          -",
                                "                    CISZ(8192))                               -",
                                "           DATA    (NAME(AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS.DAT)) -",
                                "           INDEX   (NAME(AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS.IDX))")),
                exec("STEP03", "IDCAMS", j + ":80-88",
                        shr("IN", HLQ + "USRSEC.PS", "FB", 80),                               // created at :46-49
                        shr("OUT", HLQ + "USRSEC.VSAM.KSDS"),
                        sysout("SYSOUT"), sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  REPRO INFILE(IN) OUTFILE(OUT)")));
    }

    /** DALYREJS: the base of the rejects of POSTTRAN, LIMIT(5) SCRATCH. */
    static JobDefinition dalyrejs() {
        String j = "legacy/app/jcl/DALYREJS.jcl";
        return JobDefinition.of("DALYREJS", j,
                exec("STEP05", "IDCAMS", j + ":21-29",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.DALYREJS) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )")));
    }

    /**
     * DEFGDGB: six bases, LIMIT(5) SCRATCH, each DEFINE followed by {@code IF LASTCC=12 THEN SET MAXCC=0}: a base
     * defined already is not an error.
     */
    static JobDefinition defgdgb() {
        String j = "legacy/app/jcl/DEFGDGB.jcl";
        return JobDefinition.of("DEFGDGB", j,
                exec("STEP05", "IDCAMS", j + ":21-60",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANSACT.BKUP) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANSACT.DALY) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANREPT) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TCATBALF.BKUP) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.SYSTRAN) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANSACT.COMBINED) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )",
                                "   IF LASTCC=12 THEN SET MAXCC=0")));
    }

    /**
     * DEFGDGD: three bases of the reference data, each followed by an IEBGENER copy of the reference file into its
     * first generation; every step but STEP50 has COND=(0,NE), so once a step ends with anything but 0 they are
     * bypassed. SYSUT1 gets the LRECL of the SYSUT2 that copies it ({@code :42, 65, 88}).
     */
    static JobDefinition defgdgd() {
        String j = "legacy/app/jcl/DEFGDGD.jcl";
        return JobDefinition.of("DEFGDGD", j,
                exec("STEP10", "IDCAMS", j + ":24-32",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANTYPE.BKUP) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )")),
                exec("STEP20", "IEBGENER", j + ":36-43",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "TRANTYPE.PS", "FB", 60),
                        createGeneration("SYSUT2", HLQ + "TRANTYPE.BKUP", 1, Disp.NEW_CATLG, "FB", 60)).cond(0, Op.NE),
                exec("STEP30", "IDCAMS", j + ":47-55",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANCATG.PS.BKUP) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )")).cond(0, Op.NE),
                exec("STEP40", "IEBGENER", j + ":59-66",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "TRANCATG.PS", "FB", 60),
                        createGeneration("SYSUT2", HLQ + "TRANCATG.PS.BKUP", 1, Disp.NEW_CATLG, "FB", 60)).cond(0, Op.NE),
                exec("STEP50", "IDCAMS", j + ":70-78",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.DISCGRP.BKUP) -",
                                "    LIMIT(5) -",
                                "    SCRATCH -",
                                "   )")),
                exec("STEP60", "IEBGENER", j + ":82-89",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "DISCGRP.PS", "FB", 50),
                        createGeneration("SYSUT2", HLQ + "DISCGRP.BKUP", 1, Disp.NEW_CATLG, "FB", 50)).cond(0, Op.NE));
    }

    /**
     * REPTFILE: the base of the transaction reports, LIMIT(10), NOSCRATCH by default; DEFGDGB defines the same base
     * with LIMIT(5) SCRATCH, and whichever runs first defines it.
     */
    static JobDefinition reptfile() {
        String j = "legacy/app/jcl/REPTFILE.jcl";
        return JobDefinition.of("REPTFILE", j,
                exec("STEP05", "IDCAMS", j + ":22-29",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE GENERATIONDATAGROUP -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANREPT) -",
                                "    LIMIT(10) -",
                                "   )")));
    }

    /**
     * TRANIDX: the alternate index of the transaction cluster and its path defined, and the index built ({@code :52}).
     */
    static JobDefinition tranidx() {
        String j = "legacy/app/jcl/TRANIDX.jcl";
        return JobDefinition.of("TRANIDX", j,
                exec("STEP20", "IDCAMS", j + ":22-35",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   DEFINE ALTERNATEINDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX)-",
                                "   RELATE(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS)                    -",
                                "   KEYS(26 304)                                                  -",
                                "   NONUNIQUEKEY                                                  -",
                                "   UPGRADE                                                       -",
                                "   RECORDSIZE(350,350)                                           -",
                                "   VOLUMES(AWSHJ1)                                               -",
                                "   CYLINDERS(5,1))                                               -",
                                "   DATA (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.DATA))           -",
                                "   INDEX (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.INDEX))")),
                exec("STEP25", "IDCAMS", j + ":39-45",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "  DEFINE PATH                                           -",
                                "   (NAME(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX.PATH)        -",
                                "    PATHENTRY(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX))")),
                exec("STEP30", "IDCAMS", j + ":49-55",
                        sysout("SYSPRINT"),
                        inStream("SYSIN",
                                "   BLDINDEX                                                      -",
                                "   INDATASET(AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS)                 -",
                                "   OUTDATASET(AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX)")));
    }

    /**
     * Procedure TRANREPT ({@code legacy/app/proc/TRANREPT.prc:21-79}): the steps of {@code TRANREPT.jcl}, its first step
     * named STEP01R where the job names it STEP05R; the SYMNAMES of STEP05R and the DATEPARM of STEP10R are what the job
     * of CORPT00C overrides ({@code CORPT00C.cbl:100-121}). STEPLIB is left out as everywhere.
     */
    static JobDefinition tranreptProcedure() {
        String p = "legacy/app/proc/TRANREPT.prc";
        return JobDefinition.of("TRANREPT", p,
                reproc("STEP01R", p + ":21-31",
                        shr("FILEIN", TRANSACT),
                        createGeneration("FILEOUT", HLQ + "TRANSACT.BKUP", 1, "FB", 350)),
                exec("STEP05R", "SORT", p + ":35-53",
                        shrGeneration("SORTIN", HLQ + "TRANSACT.BKUP", 1, "FB", 350),       // created at :27-31
                        inStream("SYMNAMES",
                                "TRAN-CARD-NUM,263,16,ZD",
                                "TRAN-PROC-DT,305,10,CH",
                                "PARM-START-DATE,C'2022-01-01'                                      //Date",
                                "PARM-END-DATE,C'2022-07-06'                                        //Date"),
                        inStream("SYSIN",
                                " SORT FIELDS=(TRAN-CARD-NUM,A)",
                                " INCLUDE COND=(TRAN-PROC-DT,GE,PARM-START-DATE,AND,",
                                "         TRAN-PROC-DT,LE,PARM-END-DATE)"),
                        sysout("SYSOUT"),
                        createGeneration("SORTOUT", HLQ + "TRANSACT.DALY", 1, "FB", 350)),  // DCB=(*.SORTIN)
                exec("STEP10R", "CBTRN03C", p + ":57-78",
                        sysout("SYSOUT"), sysout("SYSPRINT"),
                        shrGeneration("TRANFILE", HLQ + "TRANSACT.DALY", 1, "FB", 350),
                        shr("CARDXREF", CARDXREF),
                        shr("TRANTYPE", HLQ + "TRANTYPE.VSAM.KSDS"),
                        shr("TRANCATG", HLQ + "TRANCATG.VSAM.KSDS"),
                        shr("DATEPARM", HLQ + "DATEPARM"),
                        createGeneration("TRANREPT", HLQ + "TRANREPT", 1, "FB", 133)));
    }

    /**
     * The datasets of INTRDRJ1 and INTRDRJ2 ({@code CARDEMO}, with one D, as the jobs write them). FTP.TEST is FB 80 by
     * the assumption of decision EE3 ({@link #FTP_TEST}); its backups are copies of it by REPRO, so FB 80 as well. No
     * job of the legacy creates any of the three, nor the JCL library.
     */
    private static final String FTP_TEST_BKUP = "AWS.M2.CARDEMO.FTP.TEST.BKUP";

    /**
     * INTRDRJ1 ({@code legacy/app/jcl/INTRDRJ1.JCL}): a REPRO of FTP.TEST into its backup, then IEBGENER copies member
     * INTRDRJ2 of the JCL library to {@code SYSOUT=(A,INTRDR)}, the internal reader, which runs it (:17-18). The JCL
     * library is FB 80, the card images the internal reader reads (SYSUT2 is LRECL 80, and IEBGENER does not reformat,
     * decision DJ5). DYNAMNBR and REGION are left out.
     */
    static JobDefinition intrdrj1() {
        String j = "legacy/app/jcl/INTRDRJ1.JCL";
        return JobDefinition.of("INTRDRJ1", j,
                exec("IDCAMS", "IDCAMS", j + ":6-12",
                        sysout("SYSPRINT"),
                        shr("IN", FTP_TEST.dsn(), "FB", 80),
                        shr("OUT", FTP_TEST_BKUP, "FB", 80),
                        inStream("SYSIN", "  REPRO IFILE(IN) OFILE(OUT)")),
                exec("STEP01", "IEBGENER", j + ":14-18",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "JCL(INTRDRJ2)", "FB", 80),
                        Dd.internalReader("SYSUT2", "A", 80)));
    }

    /** INTRDRJ2 ({@code legacy/app/jcl/INTRDRJ2.JCL}), the job INTRDRJ1 submits: a REPRO of the backup into another. */
    static JobDefinition intrdrj2() {
        String j = "legacy/app/jcl/INTRDRJ2.JCL";
        return JobDefinition.of("INTRDRJ2", j,
                exec("IDCAMS", "IDCAMS", j + ":7-13",
                        sysout("SYSPRINT"),
                        shr("IN", FTP_TEST_BKUP, "FB", 80),
                        shr("OUT", FTP_TEST_BKUP + ".INTRDR", "FB", 80),
                        inStream("SYSIN", "  REPRO IFILE(IN) OFILE(OUT)")));
    }

    // --- the jobs of the IMS and DB2 modules (unit batch-jobs-ims-db2, issue #60)
    //
    // An IMS step is EXEC PGM=DFSRRC00, the region controller, whose PARM names the region type, the program and the
    // PSB (org.carddemo.batch.runner.ImsRegion). Left out of these steps, as STEPLIB everywhere: the libraries of IMS
    // and of the load modules (DFSRESLB, IMS, PROCLIB, DFSSEL), the buffer pools (DFSVSAMP), the RECON datasets and the
    // database DDs DDPAUTP0 and DDPAUTX0: the database DBPAUTP0 is the tables of the loader's migration V6, reached by
    // the data access of context authorizations (decision IMS2), not through a DD. DB2 steps (IKJEFT01, DSN) leave out
    // STEPLIB and DBRMLIB (the bind library) for the same reason: the subsystem is the database of the runner.

    private static final String IMS_APP = "legacy/app/app-authorization-ims-db2-mq/";
    private static final String ROOT_FILEO = HLQ + "PAUTDB.ROOT.FILEO";
    private static final String CHILD_FILEO = HLQ + "PAUTDB.CHILD.FILEO";

    /**
     * CBPAUP0J: CBPAUP0C under a BMP region with PSB PSBPAUTB ({@code :24-25}), its control card in SYSIN ({@code :36-37}).
     * IEFRDER and IMSLOGR, the IMS log, are DUMMY in the job.
     */
    static JobDefinition cbpaup0j() {
        String j = IMS_APP + "jcl/CBPAUP0J.jcl";
        return JobDefinition.of("CBPAUP0J", j,
                exec("STEP01", "DFSRRC00", j + ":24-47",
                        inStream("SYSIN", "00,00001,00001,Y"),
                        sysout("SYSOUX"), sysout("SYSOUT"), sysout("SYSABOUT"), sysout("ABENDAID"),
                        dummy("IEFRDER"), dummy("IMSLOGR"),
                        sysout("SYSPRINT"), sysout("SYSUDUMP"), sysout("IMSERR")).parm("BMP,CBPAUP0C,PSBPAUTB"));
    }

    /**
     * DBPAUTP0: the unload file deleted ({@code DISP=(MOD,DELETE)}, {@code :7-10}), then the HD reorganization unload
     * DFSURGU0 of database DBPAUTP0 under a ULU region ({@code :15-16}) into it, RECFM=VB LRECL=27990 ({@code :25-29}).
     * DFSURGU0 is a utility of IMS, not a program of the legacy: no translation of it exists, so the step ends as a
     * program that is not found (S806). The destination writes this file with the loader, {@code unload DBPAUTP0
     * <file>} (decisions IMS1, IMS4; decision IJ3 of this unit).
     */
    static JobDefinition dbpautp0() {
        String j = IMS_APP + "jcl/DBPAUTP0.jcl";
        return JobDefinition.of("DBPAUTP0", j,
                exec("STEPDEL", "IEFBR14", j + ":7-10",
                        sysout("SYSPRINT"),
                        dataset("SYSUT1", HLQ + "IMSDATA.DBPAUTP0", Disp.MOD_DELETE)),
                exec("UNLOAD", "DFSRRC00", j + ":15-45",
                        sysout("SYSPRINT"),
                        create("DFSURGU1", HLQ + "IMSDATA.DBPAUTP0", "VB", 27990),
                        inStream("DFSCTL", "SBPARM ACTIV=COND"),
                        sysout("SYSUDUMP"),
                        dummy("DFSWRK01"), dummy("DFSSRT01")).parm("ULU,DFSURGU0,DBPAUTP0"));
    }

    /**
     * LOADPADB: PAUDBLOD under a BMP region with PSB PSBPAUTB ({@code :26-27}) reads the two files UNLDPADB writes
     * (FB 100 and FB 206, as created at {@code UNLDPADB.JCL:48-56}).
     */
    static JobDefinition loadpadb() {
        String j = IMS_APP + "jcl/LOADPADB.JCL";
        return JobDefinition.of("LOADPADB", j,
                exec("STEP01", "DFSRRC00", j + ":26-50",
                        shr("INFILE1", ROOT_FILEO, "FB", 100),
                        shr("INFILE2", CHILD_FILEO, "FB", 206),
                        dummy("IMSLOGR"), dummy("IEFRDER"),
                        sysout("SYSPRINT"), sysout("SYSUDUMP"), sysout("IMSERR")).parm("BMP,PAUDBLOD,PSBPAUTB"));
    }

    /**
     * UNLDGSAM: DBUNLDGS under a DLI region with PSB DLIGSAMP ({@code :26-27}), whose two GSAM PCBs write the GSAM
     * databases PASFLDBD and PADFLDBD: each is the sequential dataset its output DD (DD2) names, with the record of its
     * DBD, fixed 100 and 200 bytes ({@code ims/PASFLDBD.DBD:27}, {@code ims/PADFLDBD.DBD:27}). The DDs give no DCB;
     * DISP=(OLD,KEEP,KEEP): the datasets must exist before the job, which no job of the legacy creates.
     */
    static JobDefinition unldgsam() {
        String j = IMS_APP + "jcl/UNLDGSAM.JCL";
        return JobDefinition.of("UNLDGSAM", j,
                exec("STEP01", "DFSRRC00", j + ":26-52",
                        dataset("PASFILOP", HLQ + "PAUTDB.ROOT.GSAM", Disp.OLD_KEEP_KEEP, "F", 100),
                        dataset("PADFILOP", HLQ + "PAUTDB.CHILD.GSAM", Disp.OLD_KEEP_KEEP, "F", 200),
                        dummy("IMSLOGR"), dummy("IEFRDER"),
                        sysout("SYSPRINT"), sysout("SYSUDUMP"), sysout("IMSERR")).parm("DLI,DBUNLDGS,DLIGSAMP,,,,,,,,,,,N"));
    }

    /**
     * UNLDPADB: the two unload files deleted by IEFBR14 with DISP=(OLD,DELETE,DELETE) ({@code :25-36}), so the job
     * needs them to exist (a first run ends with a JCL error, as on z/OS); then PAUDBUNL under a DLI region with PSB
     * PAUTBUNL ({@code :38-39}) writes them again, FB 100 and FB 206 ({@code :48-56}).
     */
    static JobDefinition unldpadb() {
        String j = IMS_APP + "jcl/UNLDPADB.JCL";
        return JobDefinition.of("UNLDPADB", j,
                exec("STEP0", "IEFBR14", j + ":25-36",
                        sysout("SYSPRINT"), sysout("SYSOUT"), sysout("SYSDUMP"),
                        dataset("DD1", ROOT_FILEO, Disp.OLD_DELETE_DELETE),
                        dataset("DD2", CHILD_FILEO, Disp.OLD_DELETE_DELETE)),
                exec("STEP01", "DFSRRC00", j + ":38-68",
                        create("OUTFIL1", ROOT_FILEO, "FB", 100),
                        create("OUTFIL2", CHILD_FILEO, "FB", 206),
                        dummy("IMSLOGR"), dummy("IEFRDER"),
                        sysout("SYSPRINT"), sysout("SYSUDUMP"), sysout("IMSERR")).parm("DLI,PAUDBUNL,PAUTBUNL,,,,,,,,,,,N"));
    }

    /**
     * MNTTRDB2: TSO in batch runs DSN, which runs COBTUPDT under plan CARDDEMO ({@code :21-30}) on the update cards of
     * the dataset INPFILE (its name, as the job writes it, {@code :27}). The job ends without END: DSN ends at the end of
     * SYSTSIN.
     */
    static JobDefinition mnttrdb2() {
        String j = "legacy/app/app-transaction-type-db2/jcl/MNTTRDB2.jcl";
        return JobDefinition.of("MNTTRDB2", j,
                exec("STEP1", "IKJEFT01", j + ":21-30",
                        sysout("SYSTSPRT"),
                        shr("INPFILE", "INPFILE"),
                        inStream("SYSTSIN",
                                "     DSN SYSTEM(DAZ1)",
                                "          RUN PROGRAM(COBTUPDT) PLAN(CARDDEMO)")));
    }

    /**
     * TRANEXTR: the two reference files backed up to new generations ({@code :31-49}), deleted ({@code :53-61}) and
     * written again by DSNTIAUL from the two DB2 tables ({@code :65-121}). SYSREC00 gives no DCB: DSNTIAUL sets it, fixed
     * records of the length of the selected row, 60 ({@code CAST(... AS CHAR(60))}, {@code :81}, {@code :111}). SYSUT1
     * of each copy gets the LRECL of its SYSUT2 ({@code :37}, {@code :47}; decision DJ6).
     */
    static JobDefinition tranextr() {
        String j = "legacy/app/app-transaction-type-db2/jcl/TRANEXTR.jcl";
        return JobDefinition.of("TRANEXTR", j,
                exec("STEP10", "IEBGENER", j + ":31-38",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "TRANTYPE.PS", "FB", 60),
                        createGeneration("SYSUT2", HLQ + "TRANTYPE.BKUP", 1, Disp.NEW_CATLG, "FB", 60)),
                exec("STEP20", "IEBGENER", j + ":42-49",
                        sysout("SYSPRINT"),
                        dummy("SYSIN"),
                        shr("SYSUT1", HLQ + "TRANCATG.PS", "FB", 60),
                        createGeneration("SYSUT2", HLQ + "TRANCATG.PS.BKUP", 1, Disp.NEW_CATLG, "FB", 60)).cond(0, Op.NE),
                exec("STEP30", "IEFBR14", j + ":53-61",
                        dataset("DD01", HLQ + "TRANTYPE.PS", Disp.MOD_DELETE_DELETE),
                        dataset("DD02", HLQ + "TRANCATG.PS", Disp.MOD_DELETE_DELETE)).cond(0, Op.NE),
                exec("STEP40", "IKJEFT01", j + ":65-91",
                        sysout("SYSTSPRT"), sysout("SYSPRINT"), sysout("SYSUDUMP"),
                        dummy("SYSPUNCH"),
                        create("SYSREC00", HLQ + "TRANTYPE.PS", "FB", 60),
                        inStream("SYSIN",
                                " SELECT CAST(CONCAT(CONCAT(",
                                "   TR_TYPE",
                                "  ,CAST(TR_DESCRIPTION AS CHAR(50))",
                                "   )",
                                "  ,REPEAT('0',8)",
                                " ) AS CHAR(60))",
                                "  FROM",
                                "  CARDDEMO.TRANSACTION_TYPE",
                                "  ORDER BY TR_TYPE;"),
                        inStream("SYSTSIN",
                                "  DSN SYSTEM(DAZ1)",
                                "  RUN PROGRAM(DSNTIAUL) -",
                                "  PLAN(DSNTIAUL) -",
                                "  PARMS('SQL')")).cond(0, Op.NE),
                exec("STEP50", "IKJEFT01", j + ":95-121",
                        sysout("SYSTSPRT"), sysout("SYSPRINT"), sysout("SYSUDUMP"),
                        dummy("SYSPUNCH"),
                        create("SYSREC00", HLQ + "TRANCATG.PS", "FB", 60),
                        inStream("SYSIN",
                                "  SELECT CAST(",
                                "        TRC_TYPE_CODE",
                                "     || TRC_TYPE_CATEGORY",
                                "     || CAST(TRC_CAT_DATA AS CHAR(50))",
                                "     || REPEAT('0',4)",
                                "                      AS CHAR(60))",
                                "  FROM  CARDDEMO.TRANSACTION_TYPE_CATEGORY",
                                "  ORDER BY",
                                "        TRC_TYPE_CODE",
                                "      , TRC_TYPE_CATEGORY;"),
                        inStream("SYSTSIN",
                                "  DSN SYSTEM(DAZ1)",
                                "  RUN PROGRAM(DSNTIAUL) -",
                                "  PLAN(DSNTIAUL) -",
                                "  PARMS('SQL')")).cond(4, Op.LT));
    }

    /**
     * CLOSEFIL, the first job of every chain of the schedulers (unit batch-schedule): one SDSF step that has the
     * online region close the five files the batch jobs update ({@code legacy/app/jcl/CLOSEFIL.jcl:22-30}; decision
     * S5, the barrier per file of the region).
     */
    static JobDefinition closefil() {
        String j = "legacy/app/jcl/CLOSEFIL.jcl";
        return JobDefinition.of("CLOSEFIL", j,
                exec("CLCIFIL", "SDSF", j + ":22-30",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(TRANSACT ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(CCXREF ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(ACCTDAT ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(CXACAIX ) CLO'",
                                " /F CICSAWSA,'CEMT SET FIL(USRSEC ) CLO'")));
    }

    /** OPENFIL, the last job of every chain: the same five files opened again ({@code legacy/app/jcl/OPENFIL.jcl:22-30}). */
    static JobDefinition openfil() {
        String j = "legacy/app/jcl/OPENFIL.jcl";
        return JobDefinition.of("OPENFIL", j,
                exec("OPCIFIL", "SDSF", j + ":22-30",
                        sysout("ISFOUT"), sysout("CMDOUT"),
                        inStream("ISFIN",
                                " /F CICSAWSA,'CEMT SET FIL(TRANSACT ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(CCXREF ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(ACCTDAT ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(CXACAIX ) OPE'",
                                " /F CICSAWSA,'CEMT SET FIL(USRSEC ) OPE'")));
    }
}
