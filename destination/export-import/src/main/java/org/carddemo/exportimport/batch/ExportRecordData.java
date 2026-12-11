package org.carddemo.exportimport.batch;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Usage;

/**
 * The five readings of EXPORT-RECORD-DATA X(460) ({@code legacy/app/cpy/CVEXPORT.cpy:19}), each a REDEFINES of it:
 * EXPORT-CUSTOMER-DATA ({@code :24-42}), EXPORT-ACCOUNT-DATA ({@code :47-60}), EXPORT-TRANSACTION-DATA ({@code :65-79}),
 * EXPORT-CARD-XREF-DATA ({@code :84-88}) and EXPORT-CARD-DATA ({@code :93-100}). Each field is laid out at its offset
 * inside EXPORT-RECORD-DATA (the bytes {@code ExportRecord.recordData()} holds, decision X1), with its PICTURE and USAGE
 * as the copybook writes them; the offsets are summed from the lengths in the order of the copybook, and a reading that
 * does not end at byte 460 is refused when the class loads.
 *
 * <p>The packaged record layouts of the shared core ({@code RecordLayout}) lay out a record with REDEFINES by its first
 * definition only (EXPORT-RECORD-DATA as X(460)), so these readings are not there. The two programs of this module use
 * them: CBIMPORT reads the fields of the reading EXPORT-REC-TYPE names ({@code legacy/app/cbl/CBIMPORT.cbl:293-412});
 * CBEXPORT fills them ({@code CBEXPORT.cbl}), and can lay them out from here.
 */
final class ExportRecordData {

    /** A field of a reading: its name, its offset in EXPORT-RECORD-DATA, its picture and usage. */
    record Field(String name, int offset, FieldType type) {

        int length() {
            return type.byteLength();
        }

        boolean numeric() {
            return !type.picture().alphanumeric();
        }

        /** The bytes of the field in the 460 bytes of EXPORT-RECORD-DATA. */
        byte[] bytes(byte[] recordData) {
            return Arrays.copyOfRange(recordData, offset, offset + length());
        }
    }

    /** The length of EXPORT-RECORD-DATA ({@code CVEXPORT.cpy:19}). */
    static final int LENGTH = 460;

    /** EXPORT-CUSTOMER-DATA, {@code CVEXPORT.cpy:24-42}. */
    static final Map<String, Field> CUSTOMER = reading(
            f("EXP-CUST-ID", "9(09)", Usage.COMP),
            f("EXP-CUST-FIRST-NAME", "X(25)"),
            f("EXP-CUST-MIDDLE-NAME", "X(25)"),
            f("EXP-CUST-LAST-NAME", "X(25)"),
            f("EXP-CUST-ADDR-LINE(1)", "X(50)"),          // EXP-CUST-ADDR-LINES OCCURS 3 TIMES (:30-31)
            f("EXP-CUST-ADDR-LINE(2)", "X(50)"),
            f("EXP-CUST-ADDR-LINE(3)", "X(50)"),
            f("EXP-CUST-ADDR-STATE-CD", "X(02)"),
            f("EXP-CUST-ADDR-COUNTRY-CD", "X(03)"),
            f("EXP-CUST-ADDR-ZIP", "X(10)"),
            f("EXP-CUST-PHONE-NUM(1)", "X(15)"),          // EXP-CUST-PHONE-NUMS OCCURS 2 TIMES (:35-36)
            f("EXP-CUST-PHONE-NUM(2)", "X(15)"),
            f("EXP-CUST-SSN", "9(09)", Usage.DISPLAY),
            f("EXP-CUST-GOVT-ISSUED-ID", "X(20)"),
            f("EXP-CUST-DOB-YYYY-MM-DD", "X(10)"),
            f("EXP-CUST-EFT-ACCOUNT-ID", "X(10)"),
            f("EXP-CUST-PRI-CARD-HOLDER-IND", "X(01)"),
            f("EXP-CUST-FICO-CREDIT-SCORE", "9(03)", Usage.COMP_3),
            f("FILLER", "X(134)"));

    /** EXPORT-ACCOUNT-DATA, {@code CVEXPORT.cpy:47-60}. */
    static final Map<String, Field> ACCOUNT = reading(
            f("EXP-ACCT-ID", "9(11)", Usage.DISPLAY),
            f("EXP-ACCT-ACTIVE-STATUS", "X(01)"),
            f("EXP-ACCT-CURR-BAL", "S9(10)V99", Usage.COMP_3),
            f("EXP-ACCT-CREDIT-LIMIT", "S9(10)V99", Usage.DISPLAY),
            f("EXP-ACCT-CASH-CREDIT-LIMIT", "S9(10)V99", Usage.COMP_3),
            f("EXP-ACCT-OPEN-DATE", "X(10)"),
            f("EXP-ACCT-EXPIRAION-DATE", "X(10)"),
            f("EXP-ACCT-REISSUE-DATE", "X(10)"),
            f("EXP-ACCT-CURR-CYC-CREDIT", "S9(10)V99", Usage.DISPLAY),
            f("EXP-ACCT-CURR-CYC-DEBIT", "S9(10)V99", Usage.COMP),
            f("EXP-ACCT-ADDR-ZIP", "X(10)"),
            f("EXP-ACCT-GROUP-ID", "X(10)"),
            f("FILLER", "X(352)"));

    /** EXPORT-TRANSACTION-DATA, {@code CVEXPORT.cpy:65-79}. */
    static final Map<String, Field> TRANSACTION = reading(
            f("EXP-TRAN-ID", "X(16)"),
            f("EXP-TRAN-TYPE-CD", "X(02)"),
            f("EXP-TRAN-CAT-CD", "9(04)", Usage.DISPLAY),
            f("EXP-TRAN-SOURCE", "X(10)"),
            f("EXP-TRAN-DESC", "X(100)"),
            f("EXP-TRAN-AMT", "S9(09)V99", Usage.COMP_3),
            f("EXP-TRAN-MERCHANT-ID", "9(09)", Usage.COMP),
            f("EXP-TRAN-MERCHANT-NAME", "X(50)"),
            f("EXP-TRAN-MERCHANT-CITY", "X(50)"),
            f("EXP-TRAN-MERCHANT-ZIP", "X(10)"),
            f("EXP-TRAN-CARD-NUM", "X(16)"),
            f("EXP-TRAN-ORIG-TS", "X(26)"),
            f("EXP-TRAN-PROC-TS", "X(26)"),
            f("FILLER", "X(140)"));

    /** EXPORT-CARD-XREF-DATA, {@code CVEXPORT.cpy:84-88}. */
    static final Map<String, Field> CARD_XREF = reading(
            f("EXP-XREF-CARD-NUM", "X(16)"),
            f("EXP-XREF-CUST-ID", "9(09)", Usage.DISPLAY),
            f("EXP-XREF-ACCT-ID", "9(11)", Usage.COMP),
            f("FILLER", "X(427)"));

    /** EXPORT-CARD-DATA, {@code CVEXPORT.cpy:93-100}. */
    static final Map<String, Field> CARD = reading(
            f("EXP-CARD-NUM", "X(16)"),
            f("EXP-CARD-ACCT-ID", "9(11)", Usage.COMP),
            f("EXP-CARD-CVV-CD", "9(03)", Usage.COMP),
            f("EXP-CARD-EMBOSSED-NAME", "X(50)"),
            f("EXP-CARD-EXPIRAION-DATE", "X(10)"),
            f("EXP-CARD-ACTIVE-STATUS", "X(01)"),
            f("FILLER", "X(373)"));

    private ExportRecordData() {
    }

    /** A field as the copybook declares it: name, picture, usage; its offset is given by {@link #reading}. */
    private record Declared(String name, FieldType type) {
    }

    private static Declared f(String name, String picture) {
        return new Declared(name, FieldType.of(picture, Usage.DISPLAY));
    }

    private static Declared f(String name, String picture, Usage usage) {
        return new Declared(name, FieldType.of(picture, usage));
    }

    /** The fields in the order given, each at the sum of the lengths before it; FILLER counted, not kept. */
    private static Map<String, Field> reading(Declared... fields) {
        Map<String, Field> out = new LinkedHashMap<>();
        int at = 0;
        for (Declared d : fields) {
            if (!d.name().equals("FILLER")) {
                out.put(d.name(), new Field(d.name(), at, d.type()));
            }
            at += d.type().byteLength();
        }
        if (at != LENGTH) {
            throw new IllegalStateException("a reading of EXPORT-RECORD-DATA covers " + at + " bytes, not " + LENGTH);
        }
        return Collections.unmodifiableMap(out);
    }
}
