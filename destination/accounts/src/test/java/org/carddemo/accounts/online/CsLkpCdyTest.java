package org.carddemo.accounts.online;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Values of the tables of {@link CsLkpCdy} that a reader can check by eye in {@code legacy/app/cpy/CSLKPCDY.cpy}. Needs
 * no legacy at run time: the comparison with the whole copybook is {@link CsLkpCdyIT}, run by the test service.
 */
class CsLkpCdyTest {

    /** Values a reader can check by eye in the copybook: CSLKPCDY.cpy:521 (201), :1014 (AL), :1074 (AA34), :1313 (WY83). */
    @Test
    void values_read_by_hand_from_the_copybook() {
        assertThat(CsLkpCdy.validGeneralPurpCode("201")).isTrue();
        assertThat(CsLkpCdy.validGeneralPurpCode("200")).isFalse();     // VALID-EASY-RECOG-AREA-CODE only, :931
        assertThat(CsLkpCdy.validUsStateCode("AL")).isTrue();
        assertThat(CsLkpCdy.validUsStateCode("al")).isFalse();
        assertThat(CsLkpCdy.validUsStateZipCd2Combo("AA34")).isTrue();
        assertThat(CsLkpCdy.validUsStateZipCd2Combo("WY83")).isTrue();
        assertThat(CsLkpCdy.validUsStateZipCd2Combo("NY94")).isFalse();
    }
}
