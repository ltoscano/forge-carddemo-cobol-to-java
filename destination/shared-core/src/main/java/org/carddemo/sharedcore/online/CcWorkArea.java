package org.carddemo.sharedcore.online;

import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.Task;

/**
 * {@code CC-WORK-AREA} of {@code legacy/app/cpy/CVCRD01Y.cpy:1-42} and the paragraph {@code YYYY-STORE-PFKEY} of
 * {@code legacy/app/cpy/CSSTRPFY.cpy:17-82}, which maps the key pressed (EIBAID) into {@code CCARD-AID}.
 *
 * <p>The seven programs that copy both ({@code issues/common.json}): COACTUPC, COACTVWC, COCRDLIC, COCRDSLC, COCRDUPC,
 * COTRTLIC, COTRTUPC. Here: the storage, the 88 levels of CCARD-AID (the programs test
 * ENTER, PFK02 to PFK05, PFK07, PFK08, PFK10 and PFK12; the others are in the copybook and YYYY-STORE-PFKEY sets them), and
 * the REDEFINES views {@code CC-ACCT-ID-N} and {@code CC-CARD-NUM-N} as the programs test and fill them
 * ({@code EQUAL ZEROS} or {@code = 0}, {@code MOVE CDEMO-... TO CC-...-N}: {@code COCRDSLC.cbl:342-343, 653, 693},
 * {@code COCRDUPC.cbl:490-491, 727, 770, 1087, 1093}, {@code COACTUPC.cbl:1803, 2703, 2712}, {@code COCRDLIC.cbl:1009,
 * 1044}). A program that reads a view as a number ({@code MOVE CC-CARD-NUM-N TO CDEMO-CARD-NUM}, {@code CARD-NUM =
 * CC-CARD-NUM-N}, {@code COCRDLIC.cbl:1064, 1397}) reads the text of the field: the digits are the same. Not here,
 * because no program uses them: CC-CUST-ID-N, the 88 level CCARD-RETURN-MSG-OFF. Written by the pathfinder COCRDSLC
 * (issue #4, decision M59), moved here by issue #85.
 *
 * <p>Fields are text as the legacy field holds it. A new area is working storage before any statement: the three
 * fields with {@code VALUE SPACES} hold spaces, the others LOW-VALUES. {@link #initialize()} is {@code INITIALIZE
 * CC-WORK-AREA}: every PIC X field to spaces (the REDEFINES are not initialized, as INITIALIZE skips them).
 */
public final class CcWorkArea {

    /** 88 levels of {@code CCARD-AID PIC X(5)} ({@code CVCRD01Y.cpy:3-19}). */
    public static final String CCARD_AID_ENTER = "ENTER";
    public static final String CCARD_AID_CLEAR = "CLEAR";
    public static final String CCARD_AID_PA1 = "PA1  ";
    public static final String CCARD_AID_PA2 = "PA2  ";
    public static final String CCARD_AID_PFK01 = "PFK01";
    public static final String CCARD_AID_PFK02 = "PFK02";
    public static final String CCARD_AID_PFK03 = "PFK03";
    public static final String CCARD_AID_PFK04 = "PFK04";
    public static final String CCARD_AID_PFK05 = "PFK05";
    public static final String CCARD_AID_PFK06 = "PFK06";
    public static final String CCARD_AID_PFK07 = "PFK07";
    public static final String CCARD_AID_PFK08 = "PFK08";
    public static final String CCARD_AID_PFK09 = "PFK09";
    public static final String CCARD_AID_PFK10 = "PFK10";
    public static final String CCARD_AID_PFK11 = "PFK11";
    public static final String CCARD_AID_PFK12 = "PFK12";

    public static final int CCARD_AID_LENGTH = 5;
    public static final int CCARD_NEXT_PROG_LENGTH = 8;
    public static final int CCARD_NEXT_MAPSET_LENGTH = 7;
    public static final int CCARD_NEXT_MAP_LENGTH = 7;
    public static final int CCARD_ERROR_MSG_LENGTH = 75;
    public static final int CCARD_RETURN_MSG_LENGTH = 75;
    public static final int CC_ACCT_ID_LENGTH = 11;
    public static final int CC_CARD_NUM_LENGTH = 16;
    public static final int CC_CUST_ID_LENGTH = 9;

    /** CCARD-AID X(5) ({@code CVCRD01Y.cpy:3}). */
    public String ccardAid = Text.lowValues(CCARD_AID_LENGTH);
    /** CCARD-NEXT-PROG X(8) ({@code :21}). */
    public String ccardNextProg = Text.lowValues(CCARD_NEXT_PROG_LENGTH);
    /** CCARD-NEXT-MAPSET X(7) ({@code :23}). */
    public String ccardNextMapset = Text.lowValues(CCARD_NEXT_MAPSET_LENGTH);
    /** CCARD-NEXT-MAP X(7) ({@code :24}). */
    public String ccardNextMap = Text.lowValues(CCARD_NEXT_MAP_LENGTH);
    /** CCARD-ERROR-MSG X(75) ({@code :28}). */
    public String ccardErrorMsg = Text.lowValues(CCARD_ERROR_MSG_LENGTH);
    /** CCARD-RETURN-MSG X(75) ({@code :29}). */
    public String ccardReturnMsg = Text.lowValues(CCARD_RETURN_MSG_LENGTH);
    /** CC-ACCT-ID X(11) VALUE SPACES ({@code :34-35}); redefined by CC-ACCT-ID-N 9(11) ({@code :36}). */
    public String ccAcctId = Text.spaces(CC_ACCT_ID_LENGTH);
    /** CC-CARD-NUM X(16) VALUE SPACES ({@code :37-38}); redefined by CC-CARD-NUM-N 9(16) ({@code :39}). */
    public String ccCardNum = Text.spaces(CC_CARD_NUM_LENGTH);
    /** CC-CUST-ID X(09) VALUE SPACES ({@code :40-41}); redefined by CC-CUST-ID-N 9(9) ({@code :42}). */
    public String ccCustId = Text.spaces(CC_CUST_ID_LENGTH);

    /** INITIALIZE CC-WORK-AREA: every PIC X field to spaces; the VALUE clauses are not applied, REDEFINES are skipped. */
    public void initialize() {
        ccardAid = Text.spaces(CCARD_AID_LENGTH);
        ccardNextProg = Text.spaces(CCARD_NEXT_PROG_LENGTH);
        ccardNextMapset = Text.spaces(CCARD_NEXT_MAPSET_LENGTH);
        ccardNextMap = Text.spaces(CCARD_NEXT_MAP_LENGTH);
        ccardErrorMsg = Text.spaces(CCARD_ERROR_MSG_LENGTH);
        ccardReturnMsg = Text.spaces(CCARD_RETURN_MSG_LENGTH);
        ccAcctId = Text.spaces(CC_ACCT_ID_LENGTH);
        ccCardNum = Text.spaces(CC_CARD_NUM_LENGTH);
        ccCustId = Text.spaces(CC_CUST_ID_LENGTH);
    }

    /** A condition name of CCARD-AID: the field holds {@code value} (one of the constants above). */
    public boolean ccardAidIs(String value) {
        return ccardAid.equals(Text.move(value, CCARD_AID_LENGTH));
    }

    /** SET CCARD-AID-... TO TRUE. */
    public void setCcardAid(String value) {
        ccardAid = Text.move(value, CCARD_AID_LENGTH);
    }

    /**
     * YYYY-STORE-PFKEY ({@code CSSTRPFY.cpy:17-82}): ENTER, CLEAR, PA1, PA2 and PF1 to PF12 set their condition; PF13 to
     * PF24 set the condition of PF1 to PF12. Any other key (PA3) matches no WHEN: CCARD-AID keeps what it held.
     *
     * <p>A task that was not started by a key on a map (it was given control by XCTL or LINK) has no key in its stimulus
     * here: EIBAID then matches no WHEN either, and CCARD-AID keeps what it held (decision recorded in the pull request
     * of issue #4).
     */
    public void storePfKey(Task.Stimulus stimulus) {
        if (!(stimulus instanceof Task.KeyPressed k)) {
            return;
        }
        Aid aid = k.aid();
        switch (aid) {
            case ENTER -> setCcardAid(CCARD_AID_ENTER);
            case CLEAR -> setCcardAid(CCARD_AID_CLEAR);
            case PA1 -> setCcardAid(CCARD_AID_PA1);
            case PA2 -> setCcardAid(CCARD_AID_PA2);
            case PA3 -> {
                // no WHEN for DFHPA3 in CSSTRPFY.cpy:21-78
            }
            default -> {
                int n = Integer.parseInt(aid.name().substring(2));      // PF1 .. PF24
                int pfk = n > 12 ? n - 12 : n;                           // DFHPF13 .. DFHPF24 -> PFK01 .. PFK12
                setCcardAid(String.format("PFK%02d", pfk));
            }
        }
    }

    /** {@code CC-ACCT-ID-N EQUAL ZEROS}: see {@link #displayEqualsZeros}. */
    public boolean ccAcctIdNEqualsZeros() {
        return displayEqualsZeros(ccAcctId);
    }

    /** {@code CC-CARD-NUM-N EQUAL ZEROS}: see {@link #displayEqualsZeros}. */
    public boolean ccCardNumNEqualsZeros() {
        return displayEqualsZeros(ccCardNum);
    }

    /** {@code CC-ACCT-ID IS NUMERIC}: every character a digit 0 to 9. */
    public boolean ccAcctIdIsNumeric() {
        return isNumeric(ccAcctId);
    }

    /** {@code CC-CARD-NUM IS NUMERIC}: every character a digit 0 to 9. */
    public boolean ccCardNumIsNumeric() {
        return isNumeric(ccCardNum);
    }

    /** MOVE an unsigned DISPLAY number of the same picture (its text) TO CC-ACCT-ID-N. */
    public void moveToCcAcctIdN(String digits) {
        ccAcctId = Text.move(digits, CC_ACCT_ID_LENGTH);
    }

    /** MOVE an unsigned DISPLAY number of the same picture (its text) TO CC-CARD-NUM-N. */
    public void moveToCcCardNumN(String digits) {
        ccCardNum = Text.move(digits, CC_CARD_NUM_LENGTH);
    }

    /**
     * A comparison of an unsigned zoned-decimal REDEFINES with ZEROS, when the field may hold what the user typed: equal
     * when every character is the digit 0. A field that holds anything else (spaces, letters, a shorter number padded
     * with spaces) is not equal to zero. What z/OS does with such data depends on the compiler (a packed comparison can
     * end in a data exception); this is the reading the scenarios of COCRDSLC state, not verified by execution on any
     * compiler (decision recorded in the pull request of issue #4).
     */
    public static boolean displayEqualsZeros(String field) {
        return !field.isEmpty() && field.chars().allMatch(c -> c == '0');
    }

    /** IS NUMERIC on a PIC X field: not empty, every character a digit 0 to 9. */
    public static boolean isNumeric(String field) {
        return !field.isEmpty() && field.chars().allMatch(c -> c >= '0' && c <= '9');
    }
}
