package org.carddemo.sharedcore.online;

import java.util.List;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.Commarea.Field;
import org.carddemo.sharedcore.online.Commarea.Layout;

/**
 * {@code CARDDEMO-COMMAREA}, the commarea every online program of CardDemo passes to the next one
 * ({@code legacy/app/cpy/COCOM01Y.cpy:19-44}, copied by the 21 programs with a map): its 16 elementary fields in the
 * order of the copybook, 160 bytes, the names of its fields, and the values of its condition names (88). A program
 * that writes its own fields after the {@code COPY} extends {@link #LAYOUT} with {@link Layout#with}.
 */
public final class CardDemoCommarea {

    private CardDemoCommarea() {
    }

    public static final String CDEMO_FROM_TRANID = "CDEMO-FROM-TRANID";
    public static final String CDEMO_FROM_PROGRAM = "CDEMO-FROM-PROGRAM";
    public static final String CDEMO_TO_TRANID = "CDEMO-TO-TRANID";
    public static final String CDEMO_TO_PROGRAM = "CDEMO-TO-PROGRAM";
    public static final String CDEMO_USER_ID = "CDEMO-USER-ID";
    public static final String CDEMO_USER_TYPE = "CDEMO-USER-TYPE";
    public static final String CDEMO_PGM_CONTEXT = "CDEMO-PGM-CONTEXT";
    public static final String CDEMO_CUST_ID = "CDEMO-CUST-ID";
    public static final String CDEMO_CUST_FNAME = "CDEMO-CUST-FNAME";
    public static final String CDEMO_CUST_MNAME = "CDEMO-CUST-MNAME";
    public static final String CDEMO_CUST_LNAME = "CDEMO-CUST-LNAME";
    public static final String CDEMO_ACCT_ID = "CDEMO-ACCT-ID";
    public static final String CDEMO_ACCT_STATUS = "CDEMO-ACCT-STATUS";
    public static final String CDEMO_CARD_NUM = "CDEMO-CARD-NUM";
    public static final String CDEMO_LAST_MAP = "CDEMO-LAST-MAP";
    public static final String CDEMO_LAST_MAPSET = "CDEMO-LAST-MAPSET";

    /** 88 CDEMO-USRTYP-ADMIN VALUE 'A' ({@code COCOM01Y.cpy:27}). */
    public static final String CDEMO_USRTYP_ADMIN = "A";
    /** 88 CDEMO-USRTYP-USER VALUE 'U' ({@code COCOM01Y.cpy:28}). */
    public static final String CDEMO_USRTYP_USER = "U";
    /** 88 CDEMO-PGM-ENTER VALUE 0 ({@code COCOM01Y.cpy:30}). */
    public static final String CDEMO_PGM_ENTER = "0";
    /** 88 CDEMO-PGM-REENTER VALUE 1 ({@code COCOM01Y.cpy:31}). */
    public static final String CDEMO_PGM_REENTER = "1";

    /** The fields of COCOM01Y, no VALUE clause on any of them. */
    public static final Layout LAYOUT = new Layout(List.of(
            Field.alphanumeric(CDEMO_FROM_TRANID, 4),               // COCOM01Y.cpy:21
            Field.alphanumeric(CDEMO_FROM_PROGRAM, 8),              // :22
            Field.alphanumeric(CDEMO_TO_TRANID, 4),                 // :23
            Field.alphanumeric(CDEMO_TO_PROGRAM, 8),                // :24
            Field.alphanumeric(CDEMO_USER_ID, 8),                   // :25
            Field.alphanumeric(CDEMO_USER_TYPE, 1),                 // :26
            Field.of(CDEMO_PGM_CONTEXT, "9(01)", Usage.DISPLAY),    // :29
            Field.of(CDEMO_CUST_ID, "9(09)", Usage.DISPLAY),        // :33
            Field.alphanumeric(CDEMO_CUST_FNAME, 25),               // :34
            Field.alphanumeric(CDEMO_CUST_MNAME, 25),               // :35
            Field.alphanumeric(CDEMO_CUST_LNAME, 25),               // :36
            Field.of(CDEMO_ACCT_ID, "9(11)", Usage.DISPLAY),        // :38
            Field.alphanumeric(CDEMO_ACCT_STATUS, 1),               // :39
            Field.of(CDEMO_CARD_NUM, "9(16)", Usage.DISPLAY),       // :41
            Field.alphanumeric(CDEMO_LAST_MAP, 7),                  // :43
            Field.alphanumeric(CDEMO_LAST_MAPSET, 7)));             // :44

    /** A new CARDDEMO-COMMAREA in working storage: every field at LOW-VALUES. */
    public static Commarea newArea() {
        return LAYOUT.newArea();
    }
}
