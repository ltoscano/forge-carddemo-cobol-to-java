package org.carddemo.transactiontypes.data;

import org.carddemo.sharedcore.codec.Text;

/**
 * The host structure DCLTRANSACTION-TYPE that {@code EXEC SQL INCLUDE DCLTRTYP} brings into COTRTLIC
 * ({@code legacy/app/app-transaction-type-db2/cbl/COTRTLIC.cbl:333}) and COTRTUPC ({@code COTRTUPC.cbl:286}), made by
 * DCLGEN from the table ({@code legacy/app/app-transaction-type-db2/dcl/DCLTRTYP.dcl}):
 *
 * <pre>
 * 01  DCLTRANSACTION-TYPE.
 *     10 DCL-TR-TYPE          PIC X(2).                      TR_TYPE CHAR(2)
 *     10 DCL-TR-DESCRIPTION.                                 TR_DESCRIPTION VARCHAR(50)
 *        49 DCL-TR-DESCRIPTION-LEN  PIC S9(4) USAGE COMP.
 *        49 DCL-TR-DESCRIPTION-TEXT PIC X(50).
 * </pre>
 *
 * DCL-TR-DESCRIPTION is a varying-length host variable: as a value given to a statement it is the first
 * DCL-TR-DESCRIPTION-LEN characters of DCL-TR-DESCRIPTION-TEXT ({@link #trDescription()}); a SELECT INTO or FETCH sets
 * the length to that of the value and writes the value at the start of the text ({@link #receive}). The programs set
 * the fields as their COBOL does (MOVE to the type and to the text, COMPUTE of the length:
 * {@code COTRTUPC.cbl:1538-1542}, {@code COTRTLIC.cbl:1838-1844}) and read them where it reads them.
 */
public final class DclTransactionType {

    /** PIC X(2) of DCL-TR-TYPE, the length of TR_TYPE CHAR(2). */
    public static final int TR_TYPE_LENGTH = 2;
    /** PIC X(50) of DCL-TR-DESCRIPTION-TEXT, the longest TR_DESCRIPTION VARCHAR(50). */
    public static final int TR_DESCRIPTION_LENGTH = 50;

    private String trType;
    private int trDescriptionLen;
    private String trDescriptionText;

    /** The structure after {@code INITIALIZE DCLTRANSACTION-TYPE}. */
    public DclTransactionType() {
        initialize();
    }

    /**
     * {@code INITIALIZE DCLTRANSACTION-TYPE} ({@code COTRTLIC.cbl:1624, 1751}): alphanumeric fields to spaces, the
     * numeric length to zero.
     */
    public void initialize() {
        trType = Text.spaces(TR_TYPE_LENGTH);
        trDescriptionLen = 0;
        trDescriptionText = Text.spaces(TR_DESCRIPTION_LENGTH);
    }

    /** DCL-TR-TYPE. */
    public String trType() {
        return trType;
    }

    /** {@code MOVE value TO DCL-TR-TYPE}. */
    public void trType(String value) {
        trType = Text.move(value, TR_TYPE_LENGTH);
    }

    /** DCL-TR-DESCRIPTION-LEN. */
    public int trDescriptionLen() {
        return trDescriptionLen;
    }

    /** {@code COMPUTE DCL-TR-DESCRIPTION-LEN = value}. */
    public void trDescriptionLen(int value) {
        trDescriptionLen = value;
    }

    /** DCL-TR-DESCRIPTION-TEXT, all 50 characters. */
    public String trDescriptionText() {
        return trDescriptionText;
    }

    /** {@code MOVE value TO DCL-TR-DESCRIPTION-TEXT}. */
    public void trDescriptionText(String value) {
        trDescriptionText = Text.move(value, TR_DESCRIPTION_LENGTH);
    }

    /**
     * The value of the varying-length host variable :DCL-TR-DESCRIPTION: the first DCL-TR-DESCRIPTION-LEN characters of
     * the text. A length below 0 or above 50 is DB2's -311 at the statement; no program of the legacy computes one (both
     * set it to the length of an X(50) field, {@code COTRTUPC.cbl:1541-1542}, {@code COTRTLIC.cbl:1843-1844}), so it
     * is refused here instead of being answered.
     */
    public String trDescription() {
        if (trDescriptionLen < 0 || trDescriptionLen > TR_DESCRIPTION_LENGTH) {
            throw new IllegalStateException("DCL-TR-DESCRIPTION-LEN " + trDescriptionLen + " is outside 0 to "
                    + TR_DESCRIPTION_LENGTH + " (DB2 -311, not answered here)");
        }
        return trDescriptionText.substring(0, trDescriptionLen);
    }

    /**
     * A row received INTO :DCL-TR-TYPE, :DCL-TR-DESCRIPTION: the type moved to its field; the length set to the length
     * of the description and the description written at the start of the text, the characters after it left as they
     * were (decision TT2 of the pull request: DB2 writes only the value into a varying-length host variable).
     */
    void receive(String type, String description) {
        trType(type);
        trDescriptionLen = description.length();
        trDescriptionText = description + trDescriptionText.substring(description.length());
    }

    @Override
    public String toString() {
        return "DCLTRANSACTION-TYPE[" + trType + "|" + trDescriptionLen + "|" + trDescriptionText + "]";
    }
}
