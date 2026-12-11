package org.carddemo.accounts.batch;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * COBDATFT on CODATECN-REC (80 characters: type at 0, input date at 1, output type at 21, output date at 22, error
 * message at 42; {@code legacy/app/cpy/CODATECN.cpy:17-52}). Expected values come from the assembler, cited.
 */
class COBDATFTTest {

    private static char[] corec(char inType, String inDate, char outType) {
        char[] r = "\0".repeat(COBDATFT.LENGTH).toCharArray();
        r[0] = inType;
        String d = (inDate + " ".repeat(20)).substring(0, 20);
        d.getChars(0, 20, r, 1);
        r[21] = outType;
        return r;
    }

    private static String out(char[] r) {
        return new String(r, 22, 20);
    }

    private static String error(char[] r) {
        return new String(r, 42, 38);
    }

    /** VALIDIN2, {@code legacy/app/asm/COBDATFT.asm:52-54}: YYYY, then MM from +5, DD from +8; the other 12 bytes untouched. */
    @Test
    void type_2_to_2_drops_the_dashes_and_leaves_the_rest_of_the_output() {
        char[] r = corec('2', "2025-05-20", '2');
        COBDATFT.call(r);
        assertThat(out(r)).isEqualTo("20250520" + "\0".repeat(12));
        assertThat(error(r)).isEqualTo("\0".repeat(38));
    }

    /** VALIDIN2 with output type '1': {@code COBDATFT.asm:49-50} branch to GOTOERR, {@code :56}; the output is untouched. */
    @Test
    void type_2_to_1_is_an_error() {
        char[] r = corec('2', "2025-05-20", '1');
        COBDATFT.call(r);
        assertThat(out(r)).isEqualTo("\0".repeat(20));
        assertThat(error(r)).startsWith("INVALID INPUT");
    }

    /** VALIDIN1, {@code COBDATFT.asm:40-44}: YYYY-MM-DD from YYYYMMDD. */
    @Test
    void type_1_to_1_puts_the_dashes() {
        char[] r = corec('1', "20250520", '1');
        COBDATFT.call(r);
        assertThat(out(r).substring(0, 10)).isEqualTo("2025-05-20");
    }

    /** Any other input type, {@code COBDATFT.asm:34}: GOTOERR. */
    @Test
    void another_input_type_is_an_error() {
        char[] r = corec('3', "2025-05-20", '2');
        COBDATFT.call(r);
        assertThat(error(r)).startsWith("INVALID INPUT");
        assertThat(out(r)).isEqualTo("\0".repeat(20));
    }
}
