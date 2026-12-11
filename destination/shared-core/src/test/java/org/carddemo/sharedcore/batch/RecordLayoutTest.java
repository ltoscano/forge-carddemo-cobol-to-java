package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.carddemo.sharedcore.codec.CodePage;
import org.junit.jupiter.api.Test;

/**
 * The image of a record from its layout. Expected values from the copybooks ({@code legacy/app/cpy/CVACT02Y.cpy},
 * {@code CVACT01Y.cpy}); a record of the sample data is read in {@link RecordLayoutSampleDataIT}.
 */
class RecordLayoutTest {

    private static final RecordLayout CARD = RecordLayout.of("CVACT02Y:CARD-RECORD");
    private static final RecordLayout ACCOUNT = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");

    private static Map<String, Object> card() {
        return Map.of("CARD-NUM", "0500024453765740", "CARD-ACCT-ID", 50L, "CARD-CVV-CD", 747, "CARD-EMBOSSED-NAME", "Aniya Von",
                "CARD-EXPIRAION-DATE", "2023-03-09", "CARD-ACTIVE-STATUS", "Y");
    }

    /** CVACT02Y.cpy:4-11: X(16), 9(11), 9(03), X(50), X(10), X(01), FILLER X(59): 150 characters, numbers zero-filled. */
    @Test
    void card_record_is_displayed_as_its_150_characters() {
        String line = CARD.characters(card());

        assertThat(CARD.length()).isEqualTo(150);
        assertThat(line).isEqualTo("0500024453765740" + "00000000050" + "747" + "Aniya Von" + " ".repeat(41) + "2023-03-09" + "Y" + " ".repeat(59));
    }

    /** The bytes are cp037: digits X'F0'-X'F9', a space X'40' (unsigned zoned 9(11) ends in X'F0', CVACT02Y.cpy:6). */
    @Test
    void card_record_bytes_are_ebcdic_and_read_back_to_the_same_values() {
        byte[] b = CARD.bytes(card());

        assertThat(b).hasSize(150);
        assertThat(b[16] & 0xff).isEqualTo(0xF0);
        assertThat(b[26] & 0xff).isEqualTo(0xF0);
        assertThat(b[149] & 0xff).isEqualTo(0x40);
        Map<String, Object> v = CARD.values(b);
        assertThat(v).containsEntry("CARD-ACCT-ID", new BigDecimal("50")).containsEntry("CARD-CVV-CD", new BigDecimal("747"))
                .containsEntry("CARD-EMBOSSED-NAME", "Aniya Von" + " ".repeat(41)).doesNotContainKey("FILLER");
    }

    /** A signed zoned field S9(10)V99 (CVACT01Y.cpy:7): -12.34 ends in X'D4', 'M' in cp037; +12.34 in X'C4', 'D'. */
    @Test
    void a_signed_amount_carries_its_sign_in_the_last_byte() {
        Map<String, Object> v = new HashMap<>(ACCOUNT.values(blankAccount()));
        v.put("ACCT-CURR-BAL", new BigDecimal("-12.34"));
        v.put("ACCT-CREDIT-LIMIT", new BigDecimal("12.34"));

        String s = CodePage.CP037.decode(ACCOUNT.bytes(v));

        assertThat(s.substring(12, 24)).isEqualTo("00000000123M");
        assertThat(s.substring(24, 36)).isEqualTo("00000000123D");
    }

    @Test
    void what_a_field_cannot_hold_is_refused() {
        Map<String, Object> v = new HashMap<>(card());
        v.put("CARD-CVV-CD", 1000);                                   // 9(03), CVACT02Y.cpy:7
        assertThatThrownBy(() -> CARD.bytes(v)).isInstanceOf(IllegalArgumentException.class);
        v.put("CARD-CVV-CD", 7.5);                                    // never a double
        assertThatThrownBy(() -> CARD.bytes(v)).isInstanceOf(IllegalArgumentException.class);
        v.remove("CARD-CVV-CD");
        assertThatThrownBy(() -> CARD.bytes(v)).hasMessageContaining("no value for CARD-CVV-CD");
        assertThatThrownBy(() -> CARD.bytes(Map.of("CARD-NUMBER", "1"))).hasMessageContaining("no field CARD-NUMBER");
        assertThatThrownBy(() -> RecordLayout.of("CVACT02Y:CARD")).isInstanceOf(IllegalArgumentException.class);
    }

    /** A text longer than its field is cut, a shorter one padded (MOVE). */
    @Test
    void text_is_moved_into_its_field() {
        Map<String, Object> v = new HashMap<>(card());
        v.put("CARD-ACTIVE-STATUS", "YES");
        v.put("CARD-NUM", "42");

        String s = CARD.characters(v);

        assertThat(s.substring(0, 16)).isEqualTo("42" + " ".repeat(14));
        assertThat(s.substring(90, 91)).isEqualTo("Y");
    }

    private static byte[] blankAccount() {
        Map<String, Object> v = new HashMap<>();
        for (RecordLayout.Element e : ACCOUNT.elements()) {
            if (!e.name().equals("FILLER")) {
                v.put(e.name(), e.numeric() ? BigDecimal.ZERO : "");
            }
        }
        return ACCOUNT.bytes(v);
    }
}
