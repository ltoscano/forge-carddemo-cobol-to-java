package org.carddemo.sharedcore.batch;

import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.program.Responses.Forced;

/**
 * The two-character FILE STATUS a batch program tests after each file statement ({@code FILE STATUS IS ...}, for
 * example {@code legacy/app/cbl/CBACT02C.cbl:33}), as the files of this package answer it. The programs test
 * {@code '00'} (every one), {@code '10'} at the end of a sequential READ ({@code CBACT02C.cbl:98}),
 * {@code '23'} for a key not found ({@code CBACT04C.cbl:436}, {@code CBTRN02C.cbl:481}), {@code '04'} passed on by
 * CBSTM03B ({@code CBSTM03A.CBL:771}), and spaces or {@code '00'} ({@code PAUDBLOD.CBL:202}); {@code '35'} is what
 * an OPEN of a dataset that is not there answers (the recorded case {@code references/cases/CBACT02C/no-cardfile}).
 * The other values follow the COBOL standard and were observed on the reference runtime (GnuCOBOL 3.2, probe in
 * {@code shared-core/src/test/resources/batch/file-status-probe/}); where z/OS documentation and that runtime
 * differ, the class that answers says so.
 */
public final class FileStatus {

    /** Successful. */
    public static final String OK = "00";
    /** READ by an alternate key with more records of the same key after it. */
    public static final String DUPLICATE_ALTERNATE_KEY = "02";
    /** End of file on a sequential READ. */
    public static final String END_OF_FILE = "10";
    /** Sequence error: the key of a REWRITE is not the key of the record last read (sequential access). */
    public static final String SEQUENCE_ERROR = "21";
    /** WRITE of a key that exists. */
    public static final String DUPLICATE_KEY = "22";
    /** Record not found: READ, START, REWRITE or DELETE by a key that is not there. */
    public static final String NOT_FOUND = "23";
    /** OPEN INPUT, I-O or EXTEND of a dataset that is not there. */
    public static final String NOT_THERE = "35";
    /** WRITE of a variable-length record shorter or longer than the FD allows. */
    public static final String BOUNDARY_VIOLATION = "44";
    /** OPEN of a file that is open. */
    public static final String ALREADY_OPEN = "41";
    /** CLOSE of a file that is not open. */
    public static final String NOT_OPEN_ON_CLOSE = "42";
    /** REWRITE or DELETE in sequential access with no successful READ before it. */
    public static final String NO_READ_BEFORE = "43";
    /** READ NEXT after the end of file, or after a READ or START that failed. */
    public static final String NO_NEXT_RECORD = "46";
    /** READ or START of a file not open, or not open INPUT or I-O. */
    public static final String NOT_OPEN_FOR_INPUT = "47";
    /** WRITE to a file not open, or not open OUTPUT, EXTEND (or I-O in random or dynamic access). */
    public static final String NOT_OPEN_FOR_OUTPUT = "48";
    /** REWRITE or DELETE of a file not open I-O. */
    public static final String NOT_OPEN_FOR_I_O = "49";

    private static final FieldType STATUS_FIELD = FieldType.alphanumeric(2, false);

    private FileStatus() {
    }

    /** A forced answer as the FILE STATUS X(2) holds it: MOVE, padded with spaces or cut to two characters. */
    public static String of(Forced forced) {
        return Text.move(forced.response(), STATUS_FIELD);
    }

    /**
     * Whether a status says the statement succeeded: its first character is '0' (class 0 of the standard:
     * {@code 00}, {@code 02}, {@code 04}). A forced answer of this class is performed, with its effects; any other
     * is not ({@link org.carddemo.sharedcore.program.Responses}).
     */
    public static boolean successful(String status) {
        return status.length() == 2 && status.charAt(0) == '0';
    }

    /**
     * The INVALID KEY condition of a statement with a key (READ, WRITE, REWRITE, DELETE, START of an indexed or
     * relative file): a status of class 2, its first character '2' ({@code 21} sequence error, {@code 22} duplicate
     * key, {@code 23} not found). The phrase runs on it: {@code READ XREF-FILE ... INVALID KEY DISPLAY 'INVALID CARD
     * NUMBER FOR XREF'} ({@code legacy/app/cbl/CBTRN01C.cbl:229-233}, {@code 243-247}), the READ of XREF-FILE,
     * ACCOUNT-FILE and TCATBAL-FILE and the REWRITE of ACCOUNT-FILE in CBTRN02C ({@code legacy/app/cbl/CBTRN02C.cbl:383-402,
     * 475, 555}). Any status that is neither of class 2 nor successful ({@code 10}, {@code 35}, {@code 46}, ...)
     * runs neither phrase: these programs have no USE procedure, so the statement goes on with the status set, as
     * the source then tests it or not.
     */
    public static boolean invalidKey(String status) {
        return status.length() == 2 && status.charAt(0) == '2';
    }

    /**
     * The NOT INVALID KEY phrase of a statement with a key ({@code legacy/app/cbl/CBTRN01C.cbl:234-238}): it runs when
     * the statement succeeded, a status of class 0 ({@link #successful}: {@code 00}, {@code 02}, {@code 04}). Neither
     * this nor {@link #invalidKey} holds for any other status.
     */
    public static boolean notInvalidKey(String status) {
        return successful(status);
    }

    /**
     * The status of an outcome of the keyed file of the shared core, where it has only one: NORMAL 00,
     * DUPLICATE_ALTERNATE_KEY 02, END_OF_FILE 10, DUPLICATE_KEY 22, NOT_FOUND 23, NOT_OPEN 35 (the statuses
     * {@link FileCondition} names). INVALID_REQUEST depends on the statement and is answered by the file itself.
     */
    public static String of(FileCondition condition) {
        return switch (condition) {
            case NORMAL -> OK;
            case DUPLICATE_ALTERNATE_KEY -> DUPLICATE_ALTERNATE_KEY;
            case END_OF_FILE -> END_OF_FILE;
            case DUPLICATE_KEY -> DUPLICATE_KEY;
            case NOT_FOUND -> NOT_FOUND;
            case NOT_OPEN -> NOT_THERE;
            case INVALID_REQUEST -> throw new IllegalArgumentException("INVALID_REQUEST has no status of its own: it depends on the statement");
        };
    }
}
