package org.carddemo.sharedcore.compare;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The character comparator against COBOL: every pair of 16 keys compared by GnuCOBOL with
 * -fdefault-colseq=EBCDIC (vectors/collation.txt; keys in vectors/collation-keys.txt). The keys avoid the
 * characters whose position differs between EBCDIC code pages ([ ] ! ^ |), so GnuCOBOL's EBCDIC table and cp037
 * agree on them.
 */
class CollationVectorsTest {

    static List<String> lines(String name) throws IOException {
        try (InputStream in = CollationVectorsTest.class.getResourceAsStream("/vectors/" + name)) {
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).lines().toList();
        }
    }

    @Test
    void characters_compare_as_cobol_with_an_ebcdic_collating_sequence() throws IOException {
        List<String> keys = lines("collation-keys.txt").stream().map(l -> l.substring(3, 7)).toList();
        List<String> pairs = lines("collation.txt");
        assertThat(keys).hasSize(16);
        assertThat(pairs).hasSize(256);
        for (String p : pairs) {
            String a = keys.get(Integer.parseInt(p.substring(0, 2)) - 1);
            String b = keys.get(Integer.parseInt(p.substring(3, 5)) - 1);
            int expected = switch (p.charAt(6)) {
                case '<' -> -1;
                case '=' -> 0;
                default -> 1;
            };
            assertThat(Integer.signum(Comparators.characters().compare(a, b))).as("'" + a + "' vs '" + b + "'").isEqualTo(expected);
        }
    }

    @Test
    void shorter_value_compares_as_if_padded_with_spaces() {
        assertThat(Comparators.characters().compare("AB", "AB  ")).isZero();
        assertThat(Comparators.characters().compare("A", "A1")).isNegative();
    }

    @Test
    void a_key_compares_part_by_part_with_the_comparator_of_its_type() {
        KeyLayout layout = KeyLayout.of(KeyType.CHARACTER, KeyType.NUMERIC);
        assertThat(layout.compare(List.of("A", new BigDecimal("-5")), List.of("A", new BigDecimal("3")))).isNegative();
        assertThat(layout.compare(List.of("A", new BigDecimal("1.50")), List.of("A", new BigDecimal("1.5")))).isZero();
        assertThat(layout.compare(List.of("a", BigDecimal.ONE), List.of("A", BigDecimal.ZERO))).isNegative();
        assertThat(layout.compare(List.of("Z", BigDecimal.ONE), List.of("0", BigDecimal.ZERO))).isNegative();
    }
}
