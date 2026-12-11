package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.carddemo.sharedcore.codec.NumericDisplay;
import org.carddemo.sharedcore.codec.Text;
import org.junit.jupiter.api.Test;

/**
 * The small helpers the reviews of #31 and #32 owed to the shared core (decisions CBR2, TVR2, NW9-1): a field of a
 * record layout by its copybook name and its characters, INVALID KEY and NOT INVALID KEY, the DISPLAY of an unsigned
 * PIC 9(n), {@code = SPACES OR LOW-VALUES}. Expected values come from the copybooks, the COBOL rules and the reference
 * runtime cited on each test, not from what the code answers.
 */
class SharedHelpersTest {

    private static final RecordLayout DALYTRAN = RecordLayout.of("CVTRA06Y:DALYTRAN-RECORD");
    private static final RecordLayout REPORT_NAME_HEADER = RecordLayout.of("CVTRA07Y:REPORT-NAME-HEADER");

    /**
     * A DALYTRAN-RECORD written field by field from {@code legacy/app/cpy/CVTRA06Y.cpy:5-18}, each field with
     * characters of its own, so that a field cut one position off shows a character of its neighbour.
     */
    private static String dalytranRecord() {
        String r = "TX00000000000001"          // DALYTRAN-ID X(16), :5
                + "01"                          // DALYTRAN-TYPE-CD X(02), :6
                + "0005"                        // DALYTRAN-CAT-CD 9(04), :7
                + "POS TERM  "                  // DALYTRAN-SOURCE X(10), :8
                + "D".repeat(100)               // DALYTRAN-DESC X(100), :9
                + "00000012345"                 // DALYTRAN-AMT S9(09)V99, :10
                + "800000001"                   // DALYTRAN-MERCHANT-ID 9(09), :11
                + "N".repeat(50)                // DALYTRAN-MERCHANT-NAME X(50), :12
                + "C".repeat(50)                // DALYTRAN-MERCHANT-CITY X(50), :13
                + "Z".repeat(10)                // DALYTRAN-MERCHANT-ZIP X(10), :14
                + "4111111111111111"            // DALYTRAN-CARD-NUM X(16), :15
                + "O".repeat(26)                // DALYTRAN-ORIG-TS X(26), :16
                + "P".repeat(26)                // DALYTRAN-PROC-TS X(26), :17
                + " ".repeat(20);               // FILLER X(20), :18
        assertThat(r).hasSize(350);             // RECLN = 350, :2
        return r;
    }

    // --- 1. a field of a record layout by its copybook name, and its characters ---

    /** DALYTRAN-ID is the first field of CVTRA06Y.cpy:5, X(16): positions 1-16. */
    @Test
    void the_characters_of_the_first_field_of_a_record() {
        RecordLayout.Element id = DALYTRAN.element("DALYTRAN-ID");

        assertThat(id.offset()).isEqualTo(0);
        assertThat(id.length()).isEqualTo(16);
        assertThat(DALYTRAN.field(dalytranRecord(), id)).isEqualTo("TX00000000000001");
    }

    /** DALYTRAN-CARD-NUM, CVTRA06Y.cpy:15, X(16) after 16+2+4+10+100+11+9+50+50+10 = 262 bytes: positions 263-278. */
    @Test
    void the_characters_of_a_field_in_the_middle_of_a_record() {
        RecordLayout.Element card = DALYTRAN.element("DALYTRAN-CARD-NUM");

        assertThat(card.offset()).isEqualTo(262);
        assertThat(DALYTRAN.field(dalytranRecord(), card)).isEqualTo("4111111111111111");
    }

    /**
     * REPT-END-DATE, the last field of REPORT-NAME-HEADER ({@code legacy/app/cpy/CVTRA07Y.cpy:4-13}): X(10) after
     * 38+41+12+10+4 = 105 bytes, the last 10 of 115.
     */
    @Test
    void the_characters_of_the_last_field_of_a_record() {
        String header = "S".repeat(38) + "L".repeat(41) + "Date Range: " + "2022-01-01" + " to " + "2022-12-31";
        RecordLayout.Element end = REPORT_NAME_HEADER.element("REPT-END-DATE");

        assertThat(REPORT_NAME_HEADER.length()).isEqualTo(115);
        assertThat(REPORT_NAME_HEADER.field(header, end)).isEqualTo("2022-12-31");
    }

    /** A name that is not a field of CVTRA06Y is a programming error that names the layout and the field. */
    @Test
    void a_field_not_found_is_refused_naming_the_layout_and_the_field() {
        assertThatThrownBy(() -> DALYTRAN.element("DALYTRAN-CARD-NUMBER"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("CVTRA06Y:DALYTRAN-RECORD")
                .hasMessageContaining("DALYTRAN-CARD-NUMBER");
        assertThatThrownBy(() -> DALYTRAN.element("FILLER")).isInstanceOf(IllegalArgumentException.class);
    }

    /** A record of another length, or a field of another layout, is refused rather than cut at the wrong place. */
    @Test
    void a_record_of_another_length_or_a_field_of_another_layout_is_refused() {
        RecordLayout.Element card = DALYTRAN.element("DALYTRAN-CARD-NUM");
        RecordLayout.Element end = REPORT_NAME_HEADER.element("REPT-END-DATE");

        assertThatThrownBy(() -> DALYTRAN.field(dalytranRecord().substring(1), card)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> DALYTRAN.field(dalytranRecord(), end)).isInstanceOf(IllegalArgumentException.class);
    }

    // --- 2. INVALID KEY and NOT INVALID KEY ---

    /** Class 2 of the standard: 21 sequence error, 22 duplicate key, 23 record not found run INVALID KEY only. */
    @Test
    void invalid_key_on_a_status_of_class_2() {
        for (String status : new String[] {"23", "22", "21"}) {
            assertThat(FileStatus.invalidKey(status)).as(status).isTrue();
            assertThat(FileStatus.notInvalidKey(status)).as(status).isFalse();
        }
    }

    /** Class 0: 00 successful, 02 duplicate alternate key, run NOT INVALID KEY only. */
    @Test
    void not_invalid_key_on_a_successful_status() {
        for (String status : new String[] {"00", "02"}) {
            assertThat(FileStatus.notInvalidKey(status)).as(status).isTrue();
            assertThat(FileStatus.invalidKey(status)).as(status).isFalse();
        }
    }

    /** 10 end of file (class 1), 35 not there (class 3), 46 no next record (class 4): neither phrase runs. */
    @Test
    void neither_phrase_on_any_other_status() {
        for (String status : new String[] {"10", "35", "46"}) {
            assertThat(FileStatus.invalidKey(status)).as(status).isFalse();
            assertThat(FileStatus.notInvalidKey(status)).as(status).isFalse();
        }
    }

    // --- 3. DISPLAY of an unsigned PIC 9(n) DISPLAY item ---

    /**
     * The reference runtime: 0 in a 9(09) shows {@code 000000000}, 2 in a 9(02) shows {@code 02}
     * ({@code destination/shared-core/src/test/resources/display/output.txt:21, 26}); XREF-ACCT-ID 9(11) holding 0
     * shows eleven zeros.
     */
    @Test
    void display_of_zero_and_of_a_small_value_has_leading_zeros() {
        assertThat(NumericDisplay.unsigned(0, 9)).isEqualTo("000000000");
        assertThat(NumericDisplay.unsigned(0, 11)).isEqualTo("00000000000");
        assertThat(NumericDisplay.unsigned(2, 2)).isEqualTo("02");
        assertThat(NumericDisplay.unsigned(2033, 5)).isEqualTo("02033");
    }

    /** 123456789 in a 9(09) shows {@code 123456789} ({@code display/output.txt:27}): all n digits, no sign. */
    @Test
    void display_of_a_value_that_fills_the_digits() {
        assertThat(NumericDisplay.unsigned(123456789, 9)).isEqualTo("123456789");
        assertThat(NumericDisplay.unsigned(99999999999L, 11)).isEqualTo("99999999999");
    }

    /** An unsigned item holds no sign: a negative value cannot be in it, a programming error. */
    @Test
    void display_of_a_negative_value_is_refused() {
        assertThatThrownBy(() -> NumericDisplay.unsigned(-1, 9)).isInstanceOf(IllegalArgumentException.class);
    }

    /** A 9(09) holds nine digits: 1000000000 cannot be in it, a programming error. */
    @Test
    void display_of_a_value_too_long_for_the_item_is_refused() {
        assertThatThrownBy(() -> NumericDisplay.unsigned(1_000_000_000L, 9)).isInstanceOf(IllegalArgumentException.class);
    }

    // --- 4. = SPACES OR LOW-VALUES ---

    /**
     * A figurative constant compares with every character of the field: all spaces equals SPACES, all X'00' equals
     * LOW-VALUES; a field that mixes them equals neither; a field of length 0 is equal to SPACES.
     */
    @Test
    void spaces_or_low_values() {
        assertThat(Text.isSpacesOrLowValues("        ")).isTrue();
        assertThat(Text.isSpacesOrLowValues("\u0000\u0000\u0000\u0000")).isTrue();
        assertThat(Text.isSpacesOrLowValues(" \u0000 \u0000")).isFalse();
        assertThat(Text.isSpacesOrLowValues("")).isTrue();
        assertThat(Text.isSpacesOrLowValues("USER0001")).isFalse();
    }
}
