package org.carddemo.cards.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.cards.api.Card;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Responses;
import org.junit.jupiter.api.Test;

/**
 * What the recorded cases of CBACT02C do not reach (they cover the OPEN failure with status 35 and the full read):
 * the display of a status that is not '0n'-'8n' and the record layout. Expected values come from the source, cited.
 */
class CBACT02CTest {

    /** A database that fails if it is ever used: these cases never reach a read that is performed. */
    private static final DataSource NO_DATABASE = (DataSource) Proxy.newProxyInstance(CBACT02CTest.class.getClassLoader(),
            new Class<?>[] {DataSource.class}, (proxy, method, args) -> {
                throw new AssertionError("the database is used: " + method.getName());
            });

    private final List<String> log = new ArrayList<>();

    private final Platform platform = new Platform() {
        @Override
        public Abend abend(int code, int timing) {
            log.add("abend " + code + " " + timing);
            throw new Abend(Integer.toString(code), timing);
        }

        @Override
        public void waitCentiseconds(long centiseconds) {
            throw new AssertionError("CBACT02C does not call MVSWAIT");
        }
    };

    private JobStep step(Responses responses) {
        return new JobStep("CBACT02C", Optional.empty(), Clock.systemUTC(), new BufferedReader(new StringReader("")),
                Map.of("CARDFILE", Dataset.table("CARDFILE", "cards.carddata", true)), log::add, platform, NO_DATABASE, responses);
    }

    /**
     * A status starting with '9' (CBACT02C.cbl:162-167): IO-STAT1, then TWO-BYTES-BINARY, whose right byte is IO-STAT2,
     * in three digits. '3' is X'F3' in code page 037, 243. Then the abend with code 999 and timing 0 (CBACT02C.cbl:154-158).
     */
    @Test
    void a_status_starting_with_9_shows_the_binary_value_of_its_second_byte() {
        Responses openAnswers93 = (command, resource) -> command.equals("OPEN") && resource.equals("CARDFILE")
                ? Optional.of(new Responses.Forced("93", Map.of())) : Optional.empty();

        assertThatThrownBy(() -> new CBACT02C().run(step(openAnswers93))).isInstanceOf(Abend.class);

        assertThat(log).containsExactly("START OF EXECUTION OF PROGRAM CBACT02C", "ERROR OPENING CARDFILE",
                "FILE STATUS IS: NNNN9243", "ABENDING PROGRAM", "abend 999 0");
    }

    /** Any other status (CBACT02C.cbl:168-171): '00' and the two digits; a READ error is announced as such (CBACT02C.cbl:108-112). */
    @Test
    void a_numeric_status_is_shown_after_two_zeros() {
        Responses readAnswers46 = (command, resource) -> command.equals("READ")
                ? Optional.of(new Responses.Forced("46", Map.of())) : Optional.empty();
        Responses openAnswers00 = (command, resource) -> command.equals("OPEN")
                ? Optional.of(new Responses.Forced("00", Map.of())) : readAnswers46.at(command, resource);

        // OPEN forced to 00 is performed (the browse is created); the READ forced to 46 is not performed
        assertThatThrownBy(() -> new CBACT02C().run(step(openAnswers00))).isInstanceOf(Abend.class);

        assertThat(log).containsExactly("START OF EXECUTION OF PROGRAM CBACT02C", "ERROR READING CARDFILE",
                "FILE STATUS IS: NNNN0046", "ABENDING PROGRAM", "abend 999 0");
    }

    /**
     * CARD-RECORD of CVACT02Y.cpy:4-11: 16 + 11 + 3 + 50 + 10 + 1 + 59 characters, numbers zero-filled, FILLER X(59)
     * (CVACT02Y.cpy:11) as the record holds it: DISPLAY CARD-RECORD (CBACT02C.cbl:78) shows the whole group (issue
     * #224; the recording of references/cases/CBACT02C/filler-not-spaces).
     */
    @Test
    void the_record_is_displayed_as_its_150_characters() {
        String line = CBACT02C.cardRecord(new Card("0500024453765740", 50, 747, "Aniya Von", "2023-03-09", "Y"),
                CodePage.CP037.encode("FILLER-TEXT-01" + " ".repeat(45)));

        assertThat(line).hasSize(150);
        assertThat(line.substring(0, 16)).isEqualTo("0500024453765740");
        assertThat(line.substring(16, 27)).isEqualTo("00000000050");
        assertThat(line.substring(27, 30)).isEqualTo("747");
        assertThat(line.substring(30, 80)).isEqualTo("Aniya Von" + " ".repeat(41));
        assertThat(line.substring(80, 91)).isEqualTo("2023-03-09Y");
        assertThat(line.substring(91)).isEqualTo("FILLER-TEXT-01" + " ".repeat(45));
    }
}
