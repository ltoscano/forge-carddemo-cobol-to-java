package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

/**
 * The STRING statement against what COBOL computed: {@code string/output.txt} is the output of
 * {@code string/STRINGS.cbl} run in the reference image on {@code string/inputs.txt} (command in
 * {@code string/README.md}). Each line: the shape of the statement (columns 1-2), the starting POINTER (4-7), the
 * receiving field before (9-38), four sending items of 34 columns each from column 40 (width, ':', 30 characters,
 * '|'), then '|[', the receiving field after (30), ']', the POINTER after (+9999) and the overflow condition (Y, N, or
 * '-' when the statement has no ON OVERFLOW phrase).
 */
class StringStatementTest {

    private record Line(int shape, int pointer, String receiving, List<String> items,
                        String expected, int expectedPointer, char overflow) {
    }

    private static List<Line> lines() throws IOException {
        try (InputStream in = StringStatementTest.class.getResourceAsStream("/string/output.txt")) {
            assertThat(in).as("string/output.txt").isNotNull();
            List<Line> lines = new ArrayList<>();
            for (String l : new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).split("\n")) {
                if (l.isEmpty()) {
                    continue;
                }
                List<String> items = new ArrayList<>();
                for (int k = 0; k < 4; k++) {
                    int s = 39 + 34 * k;
                    int w = Integer.parseInt(l.substring(s, s + 2));
                    items.add(l.substring(s + 3, s + 3 + w));
                }
                assertThat(l.substring(175, 177)).isEqualTo("|[");
                assertThat(l.charAt(207)).isEqualTo(']');
                lines.add(new Line(Integer.parseInt(l.substring(0, 2)), Integer.parseInt(l.substring(3, 7).replace("+", "")),
                        l.substring(8, 38), items, l.substring(177, 207),
                        Integer.parseInt(l.substring(208, 213).replace("+", "")), l.charAt(213)));
            }
            return lines;
        }
    }

    /** The statement of each shape of STRINGS.cbl (APPLY-ONE), written with {@link StringStatement}. */
    private static StringStatement statement(Line l) {
        String a = l.items().get(0);
        String b = l.items().get(1);
        String c = l.items().get(2);
        String d = l.items().get(3);
        return switch (l.shape()) {
            case 1 -> StringStatement.string().delimitedBySize(a).delimitedBySpace(b).delimitedBySize(c);
            case 2 -> StringStatement.string().delimitedBySize(a).delimitedBy("  ", b).delimitedBySize(c);
            case 3 -> StringStatement.string().delimitedBySize(a, b, c);
            case 4 -> StringStatement.string().delimitedBy("*", a).delimitedBy("  ", b).delimitedBySize(c).delimitedBy("*", d);
            case 5, 6 -> StringStatement.string().delimitedBySize(a, ",", b, ",", c, ",");
            case 7 -> StringStatement.string().delimitedBySpace(a).delimitedBy(",", b);
            case 8 -> StringStatement.string().delimitedBySize("RESP: ",
                    NumericEdit.format(Functions.numval(a), "9(8)"), ",",
                    NumericEdit.format(Functions.numval(b).setScale(2, RoundingMode.DOWN), "-zzzzzzzzz9.99"), ",");
            default -> throw new IllegalStateException("shape " + l.shape());
        };
    }

    @Test
    void every_input_was_run() throws IOException {
        try (InputStream in = StringStatementTest.class.getResourceAsStream("/string/inputs.txt")) {
            long inputs = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).lines().filter(l -> !l.isEmpty()).count();
            assertThat(lines()).hasSize((int) inputs);
        }
    }

    @Test
    void the_receiving_field_as_cobol_leaves_it() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int n = 0;
        for (Line l : lines()) {
            boolean pointer = l.shape() == 5 || l.shape() == 6;
            String actual = pointer
                    ? statement(l).intoWithPointer(l.receiving(), l.pointer()).receiving()
                    : statement(l).into(l.receiving());
            soft.assertThat(actual).as("shape %d, pointer %d, items %s, into [%s]", l.shape(), l.pointer(), l.items(), l.receiving())
                    .isEqualTo(l.expected());
            n++;
        }
        soft.assertAll();
        assertThat(n).isGreaterThanOrEqualTo(50);
    }

    @Test
    void the_pointer_after_the_statement_as_cobol_leaves_it() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int n = 0;
        for (Line l : lines()) {
            if (l.shape() != 5 && l.shape() != 6) {
                continue;
            }
            soft.assertThat(statement(l).intoWithPointer(l.receiving(), l.pointer()).pointer())
                    .as("shape %d, pointer %d, items %s", l.shape(), l.pointer(), l.items()).isEqualTo(l.expectedPointer());
            n++;
        }
        soft.assertAll();
        assertThat(n).isGreaterThanOrEqualTo(18);
    }

    @Test
    void the_overflow_condition_as_cobol_raises_it() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int raised = 0;
        int notRaised = 0;
        for (Line l : lines()) {
            if (l.overflow() == '-') {
                continue;                                  // shape 6: no ON OVERFLOW, as COPAUA0C.cbl:722-731
            }
            int start = l.shape() == 5 ? l.pointer() : 1;  // without POINTER the statement starts at position 1
            boolean actual = statement(l).intoWithPointer(l.receiving(), start).overflow();
            soft.assertThat(actual).as("shape %d, pointer %d, items %s", l.shape(), start, l.items()).isEqualTo(l.overflow() == 'Y');
            if (l.overflow() == 'Y') {
                raised++;
            } else {
                notRaised++;
            }
        }
        soft.assertAll();
        assertThat(raised).isGreaterThanOrEqualTo(10);
        assertThat(notRaised).isGreaterThanOrEqualTo(10);
    }

    @Test
    void without_on_overflow_the_statement_leaves_the_same_field_and_pointer() throws IOException {
        // shapes 5 and 6 are the statement of COPAUA0C.cbl:722-731 with and without ON OVERFLOW, on the same inputs
        List<Line> with = lines().stream().filter(l -> l.shape() == 5 && !l.items().get(0).startsWith("abcdefghijklmnopqrstuvwxyz0123")).toList();
        List<Line> without = lines().stream().filter(l -> l.shape() == 6).toList();
        assertThat(without).hasSameSizeAs(with);
        for (int i = 0; i < with.size(); i++) {
            assertThat(without.get(i).expected()).isEqualTo(with.get(i).expected());
            assertThat(without.get(i).expectedPointer()).isEqualTo(with.get(i).expectedPointer());
        }
    }

    @Test
    void a_delimiter_literal_has_a_character() {
        assertThatThrownBy(() -> StringStatement.string().delimitedBy("", "x")).isInstanceOf(IllegalArgumentException.class);
    }
}
