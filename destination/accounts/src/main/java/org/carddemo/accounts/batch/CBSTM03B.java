package org.carddemo.accounts.batch;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.accounts.data.TrnxRecord;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.cards.api.CardCrossReferences;
import org.carddemo.sharedcore.batch.AccessMode;
import org.carddemo.sharedcore.batch.IndexedFile;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * CBSTM03B ({@code legacy/app/cbl/CBSTM03B.CBL}), the batch subroutine that does the file handling of the statement
 * program CBSTM03A: {@code CALL 'CBSTM03B' USING WS-M03B-AREA} ({@code CBSTM03A.CBL:351, 377, 401, 734, 746, ...}).
 * Each call names a DD (LK-M03B-DD) and an operation (LK-M03B-OPER); the subroutine performs it on one of its four
 * INDEXED files and gives back the FILE STATUS of that file in LK-M03B-RC, and for a READ the record in LK-M03B-FLDT.
 *
 * <ul>
 *   <li>TRNXFILE, the statement work file of this context, ACCESS SEQUENTIAL: OPEN INPUT, READ, CLOSE
 *       ({@code CBSTM03B.CBL:31-35, 133-155}).</li>
 *   <li>XREFFILE, the card cross-reference of context cards, ACCESS SEQUENTIAL: OPEN INPUT, READ, CLOSE
 *       ({@code :37-41, 157-179}); reached through {@link CardCrossReferences#browseByCardNumber()}
 *       ({@link IndexedFile#sequentialInput}, decision AIR1).</li>
 *   <li>CUSTFILE and ACCTFILE, masters of this context, ACCESS RANDOM: OPEN INPUT, READ by key (operation K), CLOSE
 *       ({@code :43-53, 181-229}).</li>
 * </ul>
 *
 * Oddities of the source kept as they are: an operation a file does not handle (K on TRNXFILE, R on CUSTFILE, W and
 * Z everywhere, a lower-case letter) performs nothing and still copies the status the file has from its last statement
 * to LK-M03B-RC (the IFs fall through to x900-EXIT); a DD the EVALUATE does not know goes straight to GOBACK and leaves
 * LK-M03B-RC as the caller set it ({@code :127-128}); a sequential READ ignores LK-M03B-KEY and LK-M03B-KEY-LN; the
 * keyed READ moves LK-M03B-KEY (1:LK-M03B-KEY-LN) to the key without checking the length ({@code :189, 214}).
 *
 * <p>The subroutine keeps its working storage and its open files from one call to the next of the same caller, as
 * the COBOL run unit keeps it loaded: they are fields of this instance (contract of {@link OnlineProgram}, decision
 * PC4). The files are {@link IndexedFile}s of the shared core, which take a {@link JobStep}: the instance builds one
 * of its own at the first call (see {@link #step}), whose test hook is that of the task of the current call.
 */
public final class CBSTM03B implements OnlineProgram {

    // DD names of the SELECTs (CBSTM03B.CBL:31, 37, 43, 49), decision A7
    private static final String TRNXFILE = "TRNXFILE";
    private static final String XREFFILE = "XREFFILE";
    private static final String CUSTFILE = "CUSTFILE";
    private static final String ACCTFILE = "ACCTFILE";

    // LK-M03B-AREA, CBSTM03B.CBL:100-112
    private static final String LK_M03B_DD = "LK-M03B-DD";          // PIC X(08)
    private static final String LK_M03B_OPER = "LK-M03B-OPER";      // PIC X(01)
    private static final String LK_M03B_RC = "LK-M03B-RC";          // PIC X(02)
    private static final String LK_M03B_KEY = "LK-M03B-KEY";        // PIC X(25)
    private static final String LK_M03B_KEY_LN = "LK-M03B-KEY-LN";  // PIC S9(4)
    private static final String LK_M03B_FLDT = "LK-M03B-FLDT";      // PIC X(1000)
    private static final int LENGTH_OF_LK_M03B_KEY = 25;
    private static final int LENGTH_OF_LK_M03B_FLDT = 1000;

    // 88-levels of LK-M03B-OPER, CBSTM03B.CBL:103-108 (W and Z are declared, no paragraph tests them)
    private static final String M03B_OPEN = "O";
    private static final String M03B_CLOSE = "C";
    private static final String M03B_READ = "R";
    private static final String M03B_READ_K = "K";

    /** FD-CUST-ID PIC X(09) ({@code CBSTM03B.CBL:72}); FD-ACCT-ID PIC 9(11) ({@code :77}). */
    private static final int LENGTH_OF_FD_CUST_ID = 9;
    private static final int DIGITS_OF_FD_ACCT_ID = 11;

    /** COSTM01:TRNX-RECORD, the record of TRNXFILE (decision D4), 350 bytes. */
    private static final RecordLayout TRNX_RECORD = RecordLayout.of("COSTM01:TRNX-RECORD");
    /** CVACT03Y:CARD-XREF-RECORD, the record of XREFFILE, 50 bytes. */
    private static final RecordLayout CARD_XREF_RECORD = RecordLayout.of("CVACT03Y:CARD-XREF-RECORD");

    // WORKING-STORAGE, CBSTM03B.CBL:83-97: no VALUE clause; spaces, as the reference runtime initializes PIC X
    private String trnxfileStatus = "  ";
    private String xreffileStatus = "  ";
    private String custfileStatus = "  ";
    private String acctfileStatus = "  ";

    // FILE SECTION: the four files, built at the first call (see step)
    private IndexedFile<TrnxRecord.Key, TrnxRecord> trnxFile;
    private IndexedFile<Void, CardCrossReference> xrefFile;
    private IndexedFile<String, Customer> custFile;
    private IndexedFile<String, Account> acctFile;

    /** The test hook of the task of the current call: the files announce their statements to it. */
    private Responses responses = Responses.NONE;

    @Override
    public String name() {
        return "CBSTM03B";
    }

    @Override
    public Reply handle(Task task) {
        task.state().forEach(this::setState);
        responses = task.responses();
        if (trnxFile == null) {
            declareFiles(step(task));
        }
        Map<String, String> area = new LinkedHashMap<>(task.commarea().orElse(Map.of()));

        // 0000-START, CBSTM03B.CBL:116-128
        switch (Text.move(area.getOrDefault(LK_M03B_DD, ""), 8)) {
            case "TRNXFILE" -> trnxfileProc1000(area);
            case "XREFFILE" -> xreffileProc2000(area);
            case "CUSTFILE" -> custfileProc3000(area);
            case "ACCTFILE" -> acctfileProc4000(area);
            default -> {
                // WHEN OTHER: GO TO 9999-GOBACK
            }
        }
        // 9999-GOBACK, CBSTM03B.CBL:130-131
        return new Reply(List.of(), Optional.empty(), area, List.of(), 0);
    }

    // ------------------------------------------------------------ 1000-TRNXFILE-PROC, CBSTM03B.CBL:133-155
    private void trnxfileProc1000(Map<String, String> area) {
        String oper = oper(area);
        if (oper.equals(M03B_OPEN)) {
            trnxfileStatus = trnxFile.open(OpenMode.INPUT);            // OPEN INPUT TRNX-FILE
        } else if (oper.equals(M03B_READ)) {
            trnxfileStatus = trnxFile.read();                          // READ TRNX-FILE INTO LK-M03B-FLDT
            trnxFile.recordRead().ifPresent(r -> area.put(LK_M03B_FLDT, fldt(trnxRecord(r))));
        } else if (oper.equals(M03B_CLOSE)) {
            trnxfileStatus = trnxFile.close();                         // CLOSE TRNX-FILE
        }
        area.put(LK_M03B_RC, trnxfileStatus);                          // 1900-EXIT: MOVE TRNXFILE-STATUS TO LK-M03B-RC
    }

    // ------------------------------------------------------------ 2000-XREFFILE-PROC, CBSTM03B.CBL:157-179
    private void xreffileProc2000(Map<String, String> area) {
        String oper = oper(area);
        if (oper.equals(M03B_OPEN)) {
            xreffileStatus = xrefFile.open(OpenMode.INPUT);            // OPEN INPUT XREF-FILE
        } else if (oper.equals(M03B_READ)) {
            xreffileStatus = xrefFile.read();                          // READ XREF-FILE INTO LK-M03B-FLDT
            xrefFile.recordRead().ifPresent(r -> area.put(LK_M03B_FLDT, fldt(cardXrefRecord(r))));
        } else if (oper.equals(M03B_CLOSE)) {
            xreffileStatus = xrefFile.close();                         // CLOSE XREF-FILE
        }
        area.put(LK_M03B_RC, xreffileStatus);                          // 2900-EXIT: MOVE XREFFILE-STATUS TO LK-M03B-RC
    }

    // ------------------------------------------------------------ 3000-CUSTFILE-PROC, CBSTM03B.CBL:181-204
    private void custfileProc3000(Map<String, String> area) {
        String oper = oper(area);
        if (oper.equals(M03B_OPEN)) {
            custfileStatus = custFile.open(OpenMode.INPUT);            // OPEN INPUT CUST-FILE
        } else if (oper.equals(M03B_READ_K)) {
            // MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-CUST-ID: an alphanumeric MOVE, padded or cut on the right
            String fdCustId = Text.move(keySubstring(area), LENGTH_OF_FD_CUST_ID);
            custfileStatus = custFile.read(fdCustId);                  // READ CUST-FILE INTO LK-M03B-FLDT
            custFile.recordRead().ifPresent(r -> area.put(LK_M03B_FLDT, fldt(CBCUS01C.customerRecord(r))));
        } else if (oper.equals(M03B_CLOSE)) {
            custfileStatus = custFile.close();                         // CLOSE CUST-FILE
        }
        area.put(LK_M03B_RC, custfileStatus);                          // 3900-EXIT: MOVE CUSTFILE-STATUS TO LK-M03B-RC
    }

    // ------------------------------------------------------------ 4000-ACCTFILE-PROC, CBSTM03B.CBL:206-229
    private void acctfileProc4000(Map<String, String> area) {
        String oper = oper(area);
        if (oper.equals(M03B_OPEN)) {
            acctfileStatus = acctFile.open(OpenMode.INPUT);            // OPEN INPUT ACCT-FILE
        } else if (oper.equals(M03B_READ_K)) {
            // MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-ACCT-ID: the characters of the key, right-aligned in 9(11)
            String fdAcctId = keySubstring(area);
            acctfileStatus = acctFile.read(fdAcctId);                  // READ ACCT-FILE INTO LK-M03B-FLDT
            acctFile.recordRead().ifPresent(r -> area.put(LK_M03B_FLDT, fldt(CBACT01C.accountRecord(r))));
        } else if (oper.equals(M03B_CLOSE)) {
            acctfileStatus = acctFile.close();                         // CLOSE ACCT-FILE
        }
        area.put(LK_M03B_RC, acctfileStatus);                          // 4900-EXIT: MOVE ACCTFILE-STATUS TO LK-M03B-RC
    }

    // ------------------------------------------------------------ the files

    /**
     * The step the files of this subroutine live in. CBSTM03B is called, so it receives a {@link Task}, while the
     * batch files of the shared core take a {@link JobStep}: this one binds the four DD names of the SELECTs to the
     * tables of their datasets (allocated: the caller's job provides them, {@code legacy/app/jcl/CREASTMT.JCL}), uses
     * the database of the task, and announces every statement to the hook of the call in progress ({@link #responses}),
     * so that a chain of calls is announced call by call. The subroutine has no DISPLAY, no PARM, no SYSIN and calls no
     * service of the platform: what would use them is a programming error.
     */
    private JobStep step(Task task) {
        Map<String, Dataset> datasets = new LinkedHashMap<>();
        datasets.put(TRNXFILE, Dataset.table(TRNXFILE, "accounts.trxfl", true));
        datasets.put(XREFFILE, Dataset.table(XREFFILE, "cards.cardxref", true));
        datasets.put(CUSTFILE, Dataset.table(CUSTFILE, "accounts.custdata", true));
        datasets.put(ACCTFILE, Dataset.table(ACCTFILE, "accounts.acctdata", true));
        Platform none = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new IllegalStateException("CBSTM03B calls no service of the platform");
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
                throw new IllegalStateException("CBSTM03B calls no service of the platform");
            }
        };
        return new JobStep(name(), Optional.empty(), task.clock(), new BufferedReader(new StringReader("")), datasets,
                line -> {
                    throw new IllegalStateException("CBSTM03B has no DISPLAY");
                }, none, task.database(), (command, resource) -> responses.at(command, resource));
    }

    /** The four SELECTs, CBSTM03B.CBL:31-53. */
    private void declareFiles(JobStep step) {
        trnxFile = IndexedFile.of(step, AccountFiles.trnxFile(step.database(), TRNXFILE), AccessMode.SEQUENTIAL,
                TrnxRecord::key);
        xrefFile = IndexedFile.sequentialInput(step, XREFFILE, CardCrossReferences.inBatch(step.database())::browseByCardNumber);
        KeyedFile<Long, Customer> custData = AccountFiles.custData(step.database(), CUSTFILE);
        custFile = IndexedFile.randomInput(step, CUSTFILE,
                fdCustId -> numericKey(fdCustId, LENGTH_OF_FD_CUST_ID).map(custData::read).orElse(FileResult.none(FileCondition.NOT_FOUND)));
        KeyedFile<Long, Account> acctData = AccountFiles.acctData(step.database(), ACCTFILE);
        acctFile = IndexedFile.randomInput(step, ACCTFILE,
                fdAcctId -> numericKey(fdAcctId, DIGITS_OF_FD_ACCT_ID).map(acctData::read).orElse(FileResult.none(FileCondition.NOT_FOUND)));
    }

    /**
     * The value of a key the table holds as an unsigned number of {@code digits} digits (CUST-ID 9(09), ACCT-ID 9(11),
     * {@code AccountFiles}), from the characters the program put in the key field: the last {@code digits} of them,
     * right-aligned (an alphanumeric item moved to a PIC 9 field is aligned on its last character and cut on the left;
     * fewer characters are zeros on the left). The records of the file have digits there and nothing else (the
     * loader refuses anything else in a numeric key), so a key with any other character matches no record: empty, and
     * the READ answers 23. FD-CUST-ID is PIC X(09) and FD-ACCT-ID PIC 9(11): both reach the table through here.
     */
    private static Optional<Long> numericKey(String characters, int digits) {
        String key = characters.length() > digits ? characters.substring(characters.length() - digits) : characters;
        if (key.isEmpty() || !key.chars().allMatch(c -> c >= '0' && c <= '9')) {
            return Optional.empty();
        }
        return Optional.of(Long.parseLong(key));
    }

    // ------------------------------------------------------------ LK-M03B-AREA

    /** LK-M03B-OPER, PIC X(01). */
    private static String oper(Map<String, String> area) {
        return Text.move(area.getOrDefault(LK_M03B_OPER, ""), 1);
    }

    /**
     * LK-M03B-KEY (1:LK-M03B-KEY-LN). The source does not check the length ({@code CBSTM03B.CBL:189, 214}); a length
     * outside the 25 characters of LK-M03B-KEY reaches storage the reference modification does not own, which neither
     * platform defines: here it is held to the field (none below 1, the whole key above 25).
     */
    private static String keySubstring(Map<String, String> area) {
        String key = Text.move(area.getOrDefault(LK_M03B_KEY, ""), LENGTH_OF_LK_M03B_KEY);
        String ln = area.getOrDefault(LK_M03B_KEY_LN, "").strip();
        int length = ln.isEmpty() ? 0 : Integer.parseInt(ln);
        return key.substring(0, Math.max(0, Math.min(length, LENGTH_OF_LK_M03B_KEY)));
    }

    /** READ ... INTO LK-M03B-FLDT: the record moved to the X(1000) field, padded with spaces. */
    private static String fldt(String record) {
        return Text.move(record, LENGTH_OF_LK_M03B_FLDT);
    }

    /** TRNX-RECORD of COSTM01 ({@code legacy/app/cpy/COSTM01.CPY}), 350 characters, FILLER X(20) as spaces. */
    private static String trnxRecord(TrnxRecord t) {
        return TRNX_RECORD.characters(Map.ofEntries(
                Map.entry("TRNX-CARD-NUM", t.cardNum()),
                Map.entry("TRNX-ID", t.id()),
                Map.entry("TRNX-TYPE-CD", t.typeCd()),
                Map.entry("TRNX-CAT-CD", t.catCd()),
                Map.entry("TRNX-SOURCE", t.source()),
                Map.entry("TRNX-DESC", t.desc()),
                Map.entry("TRNX-AMT", t.amt()),
                Map.entry("TRNX-MERCHANT-ID", t.merchantId()),
                Map.entry("TRNX-MERCHANT-NAME", t.merchantName()),
                Map.entry("TRNX-MERCHANT-CITY", t.merchantCity()),
                Map.entry("TRNX-MERCHANT-ZIP", t.merchantZip()),
                Map.entry("TRNX-ORIG-TS", t.origTs()),
                Map.entry("TRNX-PROC-TS", t.procTs())));
    }

    /** CARD-XREF-RECORD of CVACT03Y ({@code legacy/app/cpy/CVACT03Y.cpy}), 50 characters, FILLER X(14) as spaces. */
    private static String cardXrefRecord(CardCrossReference x) {
        return CARD_XREF_RECORD.characters(Map.of(
                "XREF-CARD-NUM", x.cardNumber(),
                "XREF-CUST-ID", x.customerId(),
                "XREF-ACCT-ID", x.accountId()));
    }

    /** {@code given.state} of a test: a status field this instance keeps from an earlier call (decision PC4). */
    private void setState(String field, String value) {
        String status = Text.move(value, 2);
        switch (field) {
            case "TRNXFILE-STATUS" -> trnxfileStatus = status;
            case "XREFFILE-STATUS" -> xreffileStatus = status;
            case "CUSTFILE-STATUS" -> custfileStatus = status;
            case "ACCTFILE-STATUS" -> acctfileStatus = status;
            default -> throw new IllegalArgumentException("CBSTM03B has no working-storage field " + field);
        }
    }
}
