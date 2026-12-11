package org.carddemo.accounts.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * {@link LocalFunctions} against what the reference runtime answered: {@code coactupc-functions/output.txt}, written by
 * running {@code coactupc-functions/FUNCS.cbl} on {@code inputs.txt} in the image {@code carddemo-cobol-reference:local}
 * (GnuCOBOL 3.2) with the options of the reference runs, by the command of {@code coactupc-functions/README.md}.
 */
class LocalFunctionsTest {

    private static List<String> lines() throws IOException {
        try (InputStream in = LocalFunctionsTest.class.getResourceAsStream("/coactupc-functions/output.txt")) {
            assertThat(in).as("coactupc-functions/output.txt").isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1).lines().filter(l -> !l.isBlank()).toList();
        }
    }

    /** The argument of a line: IN-TEXT(1:w), with {@code <LOW-VALUES>} standing for w bytes of LOW-VALUES. */
    private static String argument(String line) {
        int width = Integer.parseInt(line.substring(9, 11));
        String text = line.substring(12, 52);
        return text.startsWith("<LOW-VALUES>") ? "\u0000".repeat(width) : text.substring(0, width);
    }

    private static String result(String line) {
        return line.substring(53);
    }

    /**
     * TEST-NUMVAL-C: valid (0) or not, as the runtime answered, for every input. COACTUPC tests the answer for 0 only
     * ({@code COACTUPC.cbl:1078}, {@code :2201}): the position of an error is not compared.
     */
    @Test
    void test_numval_c_is_valid_exactly_where_the_reference_runtime_says_so() throws IOException {
        List<String> cases = lines().stream().filter(l -> l.startsWith("TESTNUMC")).toList();
        assertThat(cases).hasSize(58);
        for (String line : cases) {
            boolean validInCobol = Integer.parseInt(result(line).strip()) == 0;
            assertThat(LocalFunctions.testNumvalC(argument(line)) == 0).as(line).isEqualTo(validInCobol);
        }
    }

    /** LOWER-CASE: the result between [ and ], character for character (the line with LOW-VALUES is not printable). */
    @Test
    void lower_case_gives_what_the_reference_runtime_gives() throws IOException {
        List<String> cases = lines().stream().filter(l -> l.startsWith("LOWERCAS") && !l.contains("<LOW-VALUES>")).toList();
        assertThat(cases).hasSize(5);
        for (String line : cases) {
            String r = result(line);
            String expected = r.substring(r.indexOf('[') + 1, r.indexOf(']'));
            assertThat(LocalFunctions.lowerCase(argument(line))).as(line).isEqualTo(expected);
        }
    }
}
