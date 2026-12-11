package org.carddemo.sharedcore.online;

/**
 * {@code CCDA-SCREEN-TITLE} ({@code legacy/app/cpy/COTTL01Y.cpy:17-24}), copied by the 21 online programs with a map:
 * the two title lines of every screen header and the thank-you line, each PIC X(40) with its VALUE.
 */
public final class CcdaScreenTitle {

    private CcdaScreenTitle() {
    }

    /** CCDA-TITLE01 ({@code COTTL01Y.cpy:18-19}). */
    public static final String CCDA_TITLE01 = "      AWS Mainframe Modernization       ";
    /** CCDA-TITLE02 ({@code COTTL01Y.cpy:20-22}; the VALUE on line 22, line 21 is a comment). */
    public static final String CCDA_TITLE02 = "              CardDemo                  ";
    /** CCDA-THANK-YOU ({@code COTTL01Y.cpy:23-24}). */
    public static final String CCDA_THANK_YOU = "Thank you for using CCDA application... ";
}
