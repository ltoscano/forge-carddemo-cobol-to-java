package org.carddemo.sharedcore.subprogram;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * CSUTLDTC with the CEEDAYS of this module, not a forced answer (the parity scenarios force every answer). The layout
 * of the message comes from {@code CSUTLDTC.cbl:42-57}; the feedback codes and the Lilian day from IBM's description
 * of CEEDAYS (z/OS Language Environment Programming Reference): not verified by execution (decision R4).
 */
class CsutldtcTest {

    /** X'000A', the binary Vstring-length of WS-DATE-TO-TEST, as cp037 text: what TstDate begins with (CSUTLDTC.cbl:122). */
    private static final String LENGTH_10 = "\u0000\u008e";

    private static Reply call(String date, String format) {
        Task task = new Task("CR00", Optional.of(Map.of("LS-DATE", date, "LS-DATE-FORMAT", format, "LS-RESULT", " ".repeat(80))),
                new Task.Called(), Clock.systemUTC(), null, FileBarrier.ALWAYS_OPEN, null, Responses.NONE, Map.of());
        return new Csutldtc().handle(task);
    }

    @Test
    void a_valid_date_gives_severity_zero_and_the_valid_message() {
        Reply r = call("2022-06-10", "YYYY-MM-DD");

        assertThat(r.returnCode()).isZero();
        assertThat(r.commarea().get("LS-RESULT"))
                .isEqualTo("0000Mesg Code: 0000 Date is valid   TstDate: " + LENGTH_10 + "2022-06- Mask used:YYYY-MM-DD    ")
                .hasSize(80);
        assertThat(r.commarea()).containsEntry("LS-DATE", "2022-06-10").containsEntry("LS-DATE-FORMAT", "YYYY-MM-DD");
        assertThat(r.sends()).isEmpty();
        assertThat(r.transfer()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "2022-13-10 | YYYY-MM-DD | 2517 | Invalid month  ",
        "2022-02-29 | YYYY-MM-DD | 2508 | Datevalue error",
        "2022-04-31 | YYYY-MM-DD | 2508 | Datevalue error",
        "1582-10-14 | YYYY-MM-DD | 2513 | Unsupp. Range  ",
        "202A-06-10 | YYYY-MM-DD | 2520 | Nonnumeric data",
        "2022/06/10 | YYYY-MM-DD | 2520 | Nonnumeric data",
        "2022       | YYYY-MM-DD | 2507 | Insufficient   ",
        "2022-06-10 | XXXXXXXXXX | 2518 | Bad Pic String ",
    })
    void an_invalid_date_gives_severity_three_and_the_message_of_its_feedback_code(String date, String format, String msgNo, String result) {
        Reply r = call(Text10.pad(date), Text10.pad(format));

        assertThat(r.returnCode()).isEqualTo(3);
        assertThat(r.commarea().get("LS-RESULT")).startsWith("0003Mesg Code: " + msgNo + " " + Text10.pad15(result) + " TstDate: ");
    }

    @Test
    void ceedays_counts_lilian_days_from_15_october_1582() {
        assertThat(Ceedays.call("1582-10-15", "YYYY-MM-DD").lilian()).isEqualTo(1);
        assertThat(Ceedays.call("1582-10-16", "YYYY-MM-DD").lilian()).isEqualTo(2);
        assertThat(Ceedays.call("9999-12-31", "YYYY-MM-DD").feedbackToken()).isEqualTo(new byte[8]);
        assertThat(Ceedays.call("20000229", "YYYYMMDD").feedbackToken()).isEqualTo(new byte[8]);
    }

    @Test
    void the_token_of_a_condition_is_the_one_the_88_levels_name() {
        // FC-INVALID-MONTH VALUE X'000309D559C3C5C5', CSUTLDTC.cbl:67
        assertThat(HexFormat.of().withUpperCase().formatHex(Ceedays.call("2022-00-10", "YYYY-MM-DD").feedbackToken()))
                .isEqualTo("000309D559C3C5C5");
    }

    @Test
    void a_forced_token_with_a_negative_message_number_moves_its_absolute_value() {
        // MOVE MSG-NO (S9(4) BINARY) TO WS-MSG-NO-N (9(4)): the sign is dropped, CSUTLDTC.cbl:124
        Responses forced = (command, resource) -> Optional.of(new Responses.Forced("0003FFFF59C3C5C5", Map.of()));
        Task task = new Task("CR00", Optional.of(Map.of("LS-DATE", "2022-06-10", "LS-DATE-FORMAT", "YYYY-MM-DD")),
                new Task.Called(), Clock.systemUTC(), null, FileBarrier.ALWAYS_OPEN, null, forced, Map.of());

        Reply r = new Csutldtc().handle(task);

        assertThat(r.commarea().get("LS-RESULT")).startsWith("0003Mesg Code: 0001 Date is invalid ");
    }

    /** Padding as the fields of the linkage section hold their values. */
    private static final class Text10 {
        static String pad(String s) {
            return String.format("%-10s", s);
        }

        static String pad15(String s) {
            return String.format("%-15s", s);
        }
    }
}
