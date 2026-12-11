package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

/**
 * A numeric field of CARDDEMO-COMMAREA that holds bytes which are not digits, against what COBOL computed:
 * {@code commarea/output.txt} is the output of {@code commarea/PIC9.cbl} run in the reference image on
 * {@code commarea/inputs.txt} (command and columns in {@code commarea/README.md}). Each line: the digits n of the field
 * (columns 1-2), its bytes (4-19, {@code ~} for LOW-VALUE, {@code _} for a space), then after a {@code |} each result.
 * The field of n digits is the field of COCOM01Y with that picture, so the test runs on the area the programs use.
 */
class CommareaNumericReferenceTest {

    private record Line(int width, String bytes, boolean eq0, boolean eq1, String enter, String reenter, boolean numeric,
            BigDecimal computed, boolean comparisonReadsComputed, String moveDisplay, BigDecimal movePacked,
            String moveAlphanumeric) {
    }

    private static String decode(String notation) {
        return notation.replace('~', '\u0000').replace('_', ' ');
    }

    private static List<Line> lines() throws IOException {
        try (InputStream in = CommareaNumericReferenceTest.class.getResourceAsStream("/commarea/output.txt")) {
            assertThat(in).as("commarea/output.txt").isNotNull();
            List<Line> lines = new ArrayList<>();
            for (String l : new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).split("\n")) {
                if (l.isEmpty()) {
                    continue;
                }
                String[] c = l.split("\\|", -1);
                assertThat(c).as(l).hasSize(12);
                int w = Integer.parseInt(c[0].substring(0, 2));
                lines.add(new Line(w, decode(c[0].substring(3, 3 + w)), c[1].equals("T"), c[2].equals("T"), c[3], c[4],
                        c[5].equals("T"), new BigDecimal(c[6].strip()), c[7].equals("T"), decode(c[8].substring(0, w)),
                        new BigDecimal(c[9].strip()), decode(c[11].substring(0, w))));
            }
            return lines;
        }
    }

    /** The field of COCOM01Y with n digits: CDEMO-PGM-CONTEXT 9(01), CDEMO-CUST-ID 9(09), ACCT-ID 9(11), CARD-NUM 9(16). */
    private static String fieldOf(int width) {
        return switch (width) {
            case 1 -> CardDemoCommarea.CDEMO_PGM_CONTEXT;
            case 9 -> CardDemoCommarea.CDEMO_CUST_ID;
            case 11 -> CardDemoCommarea.CDEMO_ACCT_ID;
            case 16 -> CardDemoCommarea.CDEMO_CARD_NUM;
            default -> throw new IllegalArgumentException("no field of COCOM01Y has " + width + " digits");
        };
    }

    /** A received CARDDEMO-COMMAREA whose field of n digits holds the bytes of the line. */
    private static Commarea areaWith(Line l) {
        Commarea c = CardDemoCommarea.newArea();
        c.move(fieldOf(l.width()), l.bytes());
        assertThat(c.get(fieldOf(l.width()))).isEqualTo(l.bytes());
        return c;
    }

    private static String shown(String bytes) {
        return bytes.replace('\u0000', '~').replace(' ', '_');
    }

    @Test
    void every_input_was_run() throws IOException {
        try (InputStream in = CommareaNumericReferenceTest.class.getResourceAsStream("/commarea/inputs.txt")) {
            long inputs = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).lines().filter(l -> !l.isEmpty()).count();
            assertThat(lines()).hasSize((int) inputs);
        }
    }

    @Test
    void a_comparison_reads_the_field_as_cobol_does() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int nonDigits = 0;
        int valueChecked = 0;
        for (Line l : lines()) {
            Commarea c = areaWith(l);
            String f = fieldOf(l.width());
            soft.assertThat(c.equalsNumber(f, 0)).as("%s = 0 holding [%s]", f, shown(l.bytes())).isEqualTo(l.eq0());
            soft.assertThat(c.equalsNumber(f, 1)).as("%s = 1 holding [%s]", f, shown(l.bytes())).isEqualTo(l.eq1());
            soft.assertThat(c.isNumeric(f)).as("%s NUMERIC holding [%s]", f, shown(l.bytes())).isEqualTo(l.numeric());
            if (l.comparisonReadsComputed()) {
                // IF F = V was TRUE for V = COMPUTE F: the comparison reads that value
                soft.assertThat(c.comparisonValue(f)).as("%s holding [%s]", f, shown(l.bytes())).isEqualByComparingTo(l.computed());
                valueChecked++;
            }
            if (!l.numeric()) {
                nonDigits++;
            }
        }
        soft.assertAll();
        assertThat(nonDigits).isGreaterThanOrEqualTo(15);
        assertThat(valueChecked).isGreaterThanOrEqualTo(20);
    }

    @Test
    void a_condition_name_of_cdemo_pgm_context_reads_it_as_cobol_does() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int n = 0;
        for (Line l : lines()) {
            if (l.width() != 1) {
                continue;
            }
            Commarea c = areaWith(l);
            soft.assertThat(c.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_ENTER))
                    .as("CDEMO-PGM-ENTER holding [%s]", shown(l.bytes())).isEqualTo(l.enter().equals("T"));
            soft.assertThat(c.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_REENTER))
                    .as("CDEMO-PGM-REENTER holding [%s]", shown(l.bytes())).isEqualTo(l.reenter().equals("T"));
            n++;
        }
        soft.assertAll();
        assertThat(n).isEqualTo(5);
    }

    @Test
    void a_numeric_move_of_the_field_gives_what_cobol_gives() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int n = 0;
        for (Line l : lines()) {
            Commarea c = areaWith(l);
            String f = fieldOf(l.width());
            soft.assertThat(c.moveToDisplay(f, l.width())).as("MOVE %s [%s] TO 9(%d)", f, shown(l.bytes()), l.width())
                    .isEqualTo(l.moveDisplay());
            soft.assertThat(c.moveToPacked(f, l.width())).as("MOVE %s [%s] TO S9(%d) COMP-3", f, shown(l.bytes()), l.width())
                    .isEqualByComparingTo(l.movePacked());
            soft.assertThat(c.moveToAlphanumeric(f, l.width())).as("MOVE %s [%s] TO X(%d)", f, shown(l.bytes()), l.width())
                    .isEqualTo(l.moveAlphanumeric());
            n++;
        }
        soft.assertAll();
        assertThat(n).isGreaterThanOrEqualTo(25);
    }

    @Test
    void what_no_run_covers_is_refused() {
        Commarea c = CardDemoCommarea.newArea();
        // a letter: its low half differs between EBCDIC and ASCII, and the run has no such input
        c.move(CardDemoCommarea.CDEMO_ACCT_ID, "0000000000J");
        assertThatThrownBy(() -> c.comparisonValue(CardDemoCommarea.CDEMO_ACCT_ID)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> c.is(CardDemoCommarea.CDEMO_ACCT_ID, "0")).isInstanceOf(IllegalStateException.class);
        // LOW-VALUES moved to a 9(n) field of another length: not run
        Commarea low = CardDemoCommarea.newArea();
        assertThatThrownBy(() -> low.moveToDisplay(CardDemoCommarea.CDEMO_ACCT_ID, 16)).isInstanceOf(IllegalStateException.class);
        // a PIC X field has no numeric reading; its condition names stay text
        assertThatThrownBy(() -> low.comparisonValue(CardDemoCommarea.CDEMO_USER_TYPE)).isInstanceOf(IllegalArgumentException.class);
        low.move(CardDemoCommarea.CDEMO_USER_TYPE, "A");
        assertThat(low.is(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN)).isTrue();
    }
}
