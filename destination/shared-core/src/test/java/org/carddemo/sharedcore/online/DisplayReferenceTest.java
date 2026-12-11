package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.assertj.core.api.SoftAssertions;
import org.carddemo.sharedcore.codec.Usage;
import org.junit.jupiter.api.Test;

/**
 * DISPLAY of the numeric items against what COBOL shows: {@code display/output.txt} is the output of
 * {@code display/DISPLAY.cbl} run in the reference image on {@code display/inputs.txt} (command in
 * {@code display/README.md}). Each line: the kind of item (columns 1-14), the value (16-30), then the characters DISPLAY
 * wrote, between brackets.
 */
class DisplayReferenceTest {

    private record Line(String kind, BigDecimal value, String shown) {
    }

    /** The kinds of DISPLAY.cbl: picture and usage of the item each one moves the value to. */
    private static final Map<String, Object[]> KINDS = Map.ofEntries(
            Map.entry("S9(09) COMP", new Object[] {"S9(09)", Usage.COMP}),
            Map.entry("S9(04) COMP", new Object[] {"S9(04)", Usage.COMP}),
            Map.entry("S9(08) COMP", new Object[] {"S9(08)", Usage.COMP}),
            Map.entry("9(09) COMP", new Object[] {"9(09)", Usage.COMP}),
            Map.entry("9(02)", new Object[] {"9(02)", Usage.DISPLAY}),
            Map.entry("9(05)", new Object[] {"9(05)", Usage.DISPLAY}),
            Map.entry("9(09)", new Object[] {"9(09)", Usage.DISPLAY}),
            Map.entry("S9(09)", new Object[] {"S9(09)", Usage.DISPLAY}),
            Map.entry("S9(10)V99", new Object[] {"S9(10)V99", Usage.DISPLAY}),
            Map.entry("S9(15) COMP-3", new Object[] {"S9(15)", Usage.COMP_3}),
            Map.entry("S9(09)V99 C-3", new Object[] {"S9(09)V99", Usage.COMP_3}),
            Map.entry("9(05) COMP-3", new Object[] {"9(05)", Usage.COMP_3}));

    private static List<Line> lines() throws IOException {
        List<Line> out = new ArrayList<>();
        for (String l : resource("/display/output.txt").split("\n")) {
            if (l.isEmpty()) {
                continue;
            }
            int open = l.indexOf('[');
            out.add(new Line(l.substring(0, 14).strip(), new BigDecimal(l.substring(15, 30).strip()),
                    l.substring(open + 1, l.lastIndexOf(']'))));
        }
        return out;
    }

    private static String resource(String name) throws IOException {
        try (InputStream in = DisplayReferenceTest.class.getResourceAsStream(name)) {
            assertThat(in).as(name).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
    }

    @Test
    void every_input_was_run() throws IOException {
        long inputs = resource("/display/inputs.txt").lines().filter(l -> !l.isEmpty()).count();
        assertThat(lines()).hasSize((int) inputs);
    }

    @Test
    void numeric_items_are_shown_as_cobol_shows_them() throws IOException {
        SoftAssertions soft = new SoftAssertions();
        int n = 0;
        for (Line l : lines()) {
            if (l.kind().equals("RESP-REAS")) {
                continue;
            }
            Object[] k = KINDS.get(l.kind());
            assertThat(k).as("kind " + l.kind()).isNotNull();
            soft.assertThat(Display.line(Display.numeric(l.value(), (String) k[0], (Usage) k[1])))
                    .as(l.kind() + " " + l.value()).isEqualTo(l.shown());
            n++;
        }
        soft.assertAll();
        assertThat(n).isEqualTo(42);
    }

    @Test
    void the_resp_reas_line_of_eight_online_programs() throws IOException {
        // DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD, both PIC S9(09) COMP (COBIL00C.cbl:366, :46-47)
        int n = 0;
        for (Line l : lines()) {
            if (l.kind().equals("RESP-REAS")) {
                long v = l.value().longValueExact();
                assertThat(Display.line("RESP:", Display.numeric(v, "S9(09)", Usage.COMP), "REAS:", Display.numeric(v, "S9(09)", Usage.COMP)))
                        .isEqualTo(l.shown());
                n++;
            }
        }
        assertThat(n).isEqualTo(4);
    }

    @Test
    void the_line_goes_to_standard_output_alphanumeric_items_as_they_are() {
        // decision CD5; DISPLAY MQ-ERR-DISPLAY (CODATE01.cbl:269), a group: its characters as they are
        PrintStream before = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            Display.display("ERR MQOPEN ERR  ", "02");
        } finally {
            System.setOut(before);
        }
        assertThat(captured.toString(StandardCharsets.UTF_8)).isEqualTo("ERR MQOPEN ERR  02" + System.lineSeparator());
    }
}
