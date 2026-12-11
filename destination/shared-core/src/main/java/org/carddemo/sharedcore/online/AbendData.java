package org.carddemo.sharedcore.online;

import org.carddemo.sharedcore.codec.Text;

/**
 * {@code ABEND-DATA} of {@code legacy/app/cpy/CSMSG02Y.cpy:21-29}: the work area of the abend routine, 134 bytes, every
 * field with {@code VALUE SPACES}. A new area is working storage before any statement.
 *
 * <p>Copied by seven programs ({@code issues/common.json}): COACTUPC, COACTVWC, COCRDSLC, COCRDUPC, COTRTUPC fill it
 * (ABEND-CULPRIT, ABEND-CODE '0001', ABEND-REASON before an abend of their own, {@code COCRDSLC.cbl:374-376},
 * {@code COACTUPC.cbl:2634-2638}) and send it from {@link AbendRoutine}; COPAUS0C and COPAUS1C copy it
 * ({@code COPAUS0C.cbl:141}, {@code COPAUS1C.cbl:135}) and never use it. Written by the pathfinder COCRDSLC (issue #4,
 * decision M59), moved here by issue #85.
 */
public final class AbendData {

    public static final int ABEND_CODE_LENGTH = 4;
    public static final int ABEND_CULPRIT_LENGTH = 8;
    public static final int ABEND_REASON_LENGTH = 50;
    public static final int ABEND_MSG_LENGTH = 72;
    /** LENGTH OF ABEND-DATA. */
    public static final int LENGTH = ABEND_CODE_LENGTH + ABEND_CULPRIT_LENGTH + ABEND_REASON_LENGTH + ABEND_MSG_LENGTH;

    /** ABEND-CODE X(4) VALUE SPACES ({@code CSMSG02Y.cpy:22-23}). */
    public String abendCode = Text.spaces(ABEND_CODE_LENGTH);
    /** ABEND-CULPRIT X(8) VALUE SPACES ({@code :24-25}). */
    public String abendCulprit = Text.spaces(ABEND_CULPRIT_LENGTH);
    /** ABEND-REASON X(50) VALUE SPACES ({@code :26-27}). */
    public String abendReason = Text.spaces(ABEND_REASON_LENGTH);
    /** ABEND-MSG X(72) VALUE SPACES ({@code :28-29}). */
    public String abendMsg = Text.spaces(ABEND_MSG_LENGTH);

    /** MOVE ... TO ABEND-CODE (alphanumeric MOVE). */
    public void moveAbendCode(String value) {
        abendCode = Text.move(value, ABEND_CODE_LENGTH);
    }

    /** MOVE ... TO ABEND-CULPRIT. */
    public void moveAbendCulprit(String value) {
        abendCulprit = Text.move(value, ABEND_CULPRIT_LENGTH);
    }

    /** MOVE ... TO ABEND-REASON. */
    public void moveAbendReason(String value) {
        abendReason = Text.move(value, ABEND_REASON_LENGTH);
    }

    /** MOVE ... TO ABEND-MSG. */
    public void moveAbendMsg(String value) {
        abendMsg = Text.move(value, ABEND_MSG_LENGTH);
    }

    /** The group ABEND-DATA as it is sent: its four fields one after the other, {@link #LENGTH} characters. */
    public String asText() {
        return abendCode + abendCulprit + abendReason + abendMsg;
    }
}
