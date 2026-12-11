package org.carddemo.sharedcore.online;

import org.carddemo.sharedcore.codec.Text;

/**
 * {@code CCDA-COMMON-MESSAGES} ({@code legacy/app/cpy/CSMSG01Y.cpy:17-21}), copied by the 21 online programs with a map:
 * two PIC X(50) messages. Each VALUE literal is 49 characters, so the field holds it followed by one more space.
 */
public final class CcdaCommonMessages {

    private CcdaCommonMessages() {
    }

    /** CCDA-MSG-THANK-YOU ({@code CSMSG01Y.cpy:18-19}). */
    public static final String CCDA_MSG_THANK_YOU = Text.move("Thank you for using CardDemo application...      ", 50);
    /** CCDA-MSG-INVALID-KEY ({@code CSMSG01Y.cpy:20-21}). */
    public static final String CCDA_MSG_INVALID_KEY = Text.move("Invalid key pressed. Please see below...         ", 50);
}
