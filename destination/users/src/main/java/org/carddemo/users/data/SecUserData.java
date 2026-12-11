package org.carddemo.users.data;

/**
 * SEC-USER-DATA, the 80-byte record of the user security file USRSEC ({@code legacy/app/cpy/CSUSR01Y.cpy:17-23}).
 * Every field is character data, held at its full length as the record holds it: a shorter value is padded with
 * spaces, as a MOVE to a PIC X field pads it; a longer value is refused (a MOVE would truncate it, and a translated
 * program must do that truncation itself, where its COBOL moves).
 *
 * @param secUsrId     SEC-USR-ID PIC X(08), the key
 * @param secUsrFname  SEC-USR-FNAME PIC X(20)
 * @param secUsrLname  SEC-USR-LNAME PIC X(20)
 * @param secUsrPwd    SEC-USR-PWD PIC X(08)
 * @param secUsrType   SEC-USR-TYPE PIC X(01)
 * @param secUsrFiller SEC-USR-FILLER PIC X(23)
 */
public record SecUserData(String secUsrId, String secUsrFname, String secUsrLname, String secUsrPwd, String secUsrType,
        String secUsrFiller) {

    public static final int SEC_USR_ID_LENGTH = 8;
    public static final int SEC_USR_FNAME_LENGTH = 20;
    public static final int SEC_USR_LNAME_LENGTH = 20;
    public static final int SEC_USR_PWD_LENGTH = 8;
    public static final int SEC_USR_TYPE_LENGTH = 1;
    public static final int SEC_USR_FILLER_LENGTH = 23;

    public SecUserData {
        secUsrId = field("SEC-USR-ID", secUsrId, SEC_USR_ID_LENGTH);
        secUsrFname = field("SEC-USR-FNAME", secUsrFname, SEC_USR_FNAME_LENGTH);
        secUsrLname = field("SEC-USR-LNAME", secUsrLname, SEC_USR_LNAME_LENGTH);
        secUsrPwd = field("SEC-USR-PWD", secUsrPwd, SEC_USR_PWD_LENGTH);
        secUsrType = field("SEC-USR-TYPE", secUsrType, SEC_USR_TYPE_LENGTH);
        secUsrFiller = field("SEC-USR-FILLER", secUsrFiller, SEC_USR_FILLER_LENGTH);
    }

    static String field(String name, String value, int length) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is null");
        }
        if (value.length() > length) {
            throw new IllegalArgumentException(name + " has " + value.length() + " characters, the field " + length);
        }
        return value.length() == length ? value : value + " ".repeat(length - value.length());
    }
}
