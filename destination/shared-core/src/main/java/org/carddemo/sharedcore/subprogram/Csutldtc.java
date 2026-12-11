package org.carddemo.sharedcore.subprogram;

import java.math.BigDecimal;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.FieldCodec;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * CSUTLDTC ({@code legacy/app/cbl/CSUTLDTC.cbl}), the subprogram that checks a date with the Language Environment
 * service CEEDAYS: CALL 'CSUTLDTC' USING LS-DATE, LS-DATE-FORMAT, LS-RESULT ({@code CORPT00C.cbl:392},
 * {@code COTRN02C.cbl:393}). The USING parameters arrive as the commarea of the task and go back, with the
 * RETURN-CODE, in the reply. Paragraphs and working-storage names are those of the source.
 *
 * <p>Oddities of the source kept as they are: TstDate in the message is not the date but the first 10 bytes of the
 * Vstring WS-DATE-TO-TEST, that is its binary length X'000A' followed by the first 8 characters of the date
 * ({@code CSUTLDTC.cbl:122}); FC-INVALID-DATE is the token of success ({@code :62}, {@code :128-129}).
 *
 * <p>The working storage is the instance's, as a COBOL run unit keeps a called program loaded (contract of
 * {@link OnlineProgram}); every field the result depends on is set again by each call.
 */
public final class Csutldtc implements OnlineProgram {

    private static final FieldCodec CODEC = new FieldCodec(CodePage.CP037, CompilerProfile.PROVISIONAL);
    private static final FieldType S9_4_BINARY = FieldType.of("S9(4)", Usage.COMP);
    private static final FieldType NINE_4 = FieldType.of("9(4)", Usage.DISPLAY);

    // FEEDBACK-CODE 88 levels, CSUTLDTC.cbl:62-70: the value of FEEDBACK-TOKEN-VALUE, in hexadecimal
    private static final String FC_INVALID_DATE = "0000000000000000";
    private static final String FC_INSUFFICIENT_DATA = "000309CB59C3C5C5";
    private static final String FC_BAD_DATE_VALUE = "000309CC59C3C5C5";
    private static final String FC_INVALID_ERA = "000309CD59C3C5C5";
    private static final String FC_UNSUPP_RANGE = "000309D159C3C5C5";
    private static final String FC_INVALID_MONTH = "000309D559C3C5C5";
    private static final String FC_BAD_PIC_STRING = "000309D659C3C5C5";
    private static final String FC_NON_NUMERIC_DATA = "000309D859C3C5C5";
    private static final String FC_YEAR_IN_ERA_ZERO = "000309D959C3C5C5";

    // LINKAGE SECTION, CSUTLDTC.cbl:88-91
    private static final int LENGTH_OF_LS_DATE = 10;
    private static final int LENGTH_OF_LS_DATE_FORMAT = 10;
    private static final int LENGTH_OF_LS_RESULT = 80;

    // ------------------------------------------------------------ WORKING-STORAGE, CSUTLDTC.cbl:22-84
    // WS-DATE-TO-TEST: Vstring-length PIC S9(4) BINARY, Vstring-text OCCURS 0 TO 256 DEPENDING ON Vstring-length
    private int wsDateToTestLength;
    private String wsDateToTestText = "";
    // WS-DATE-FORMAT: the same Vstring
    private int wsDateFormatLength;
    private String wsDateFormatText = "";
    // OUTPUT-LILLIAN PIC S9(9) BINARY
    private int outputLillian;
    // WS-MESSAGE, CSUTLDTC.cbl:42-57 (the FILLERs hold their VALUE and are never changed)
    private String wsSeverity = Text.lowValues(4);
    private String wsMsgNo = Text.lowValues(4);
    private String wsResult = Text.lowValues(15);
    private String wsDate = Text.spaces(10);
    private String wsDateFmt = Text.lowValues(10);
    // FEEDBACK-CODE: FEEDBACK-TOKEN-VALUE (SEVERITY, MSG-NO, CASE-SEV-CTL, FACILITY-ID) and I-S-INFO
    private byte[] feedbackTokenValue = new byte[8];
    private int iSInfo;

    @Override
    public String name() {
        return "CSUTLDTC";
    }

    @Override
    public Reply handle(Task task) {
        task.state().forEach(this::setState);
        Map<String, String> using = task.commarea().orElse(Map.of());
        String lsDate = Text.move(using.getOrDefault("LS-DATE", ""), LENGTH_OF_LS_DATE);
        String lsDateFormat = Text.move(using.getOrDefault("LS-DATE-FORMAT", ""), LENGTH_OF_LS_DATE_FORMAT);

        // PROCEDURE DIVISION USING LS-DATE, LS-DATE-FORMAT, LS-RESULT, CSUTLDTC.cbl:93-105
        initializeWsMessage();                                      // INITIALIZE WS-MESSAGE
        wsDate = Text.spaces(10);                                   // MOVE SPACES TO WS-DATE

        a000Main(task, lsDate, lsDateFormat);                      // PERFORM A000-MAIN THRU A000-MAIN-EXIT

        String lsResult = Text.move(wsMessage(), LENGTH_OF_LS_RESULT);   // MOVE WS-MESSAGE TO LS-RESULT
        int returnCode = Integer.parseInt(wsSeverity);              // MOVE WS-SEVERITY-N TO RETURN-CODE

        Map<String, String> parameters = new LinkedHashMap<>();     // EXIT PROGRAM
        parameters.put("LS-DATE", lsDate);
        parameters.put("LS-DATE-FORMAT", lsDateFormat);
        parameters.put("LS-RESULT", lsResult);
        return new Reply(List.of(), Optional.empty(), parameters, List.of(), returnCode);
    }

    // ------------------------------------------------------------ A000-MAIN, CSUTLDTC.cbl:106-151
    private void a000Main(Task task, String lsDate, String lsDateFormat) {
        wsDateToTestLength = LENGTH_OF_LS_DATE;                     // MOVE LENGTH OF LS-DATE TO VSTRING-LENGTH
        wsDateToTestText = Text.move(lsDate, wsDateToTestLength);   // MOVE LS-DATE TO VSTRING-TEXT OF WS-DATE-TO-TEST
        wsDate = Text.move(lsDate, 10);                             //                WS-DATE
        wsDateFormatLength = LENGTH_OF_LS_DATE_FORMAT;              // MOVE LENGTH OF LS-DATE-FORMAT TO VSTRING-LENGTH
        wsDateFormatText = Text.move(lsDateFormat, wsDateFormatLength);  // MOVE LS-DATE-FORMAT TO VSTRING-TEXT
        wsDateFmt = Text.move(lsDateFormat, 10);                    //                       WS-DATE-FMT
        outputLillian = 0;                                          // MOVE 0 TO OUTPUT-LILLIAN

        // CALL "CEEDAYS" USING WS-DATE-TO-TEST, WS-DATE-FORMAT, OUTPUT-LILLIAN, FEEDBACK-CODE
        callCeedays(task);

        wsDate = Text.move(wsDateToTestGroup(), 10);                // MOVE WS-DATE-TO-TEST TO WS-DATE
        wsSeverity = nine4(feedbackTokenValue, 0);                  // MOVE SEVERITY OF FEEDBACK-CODE TO WS-SEVERITY-N
        wsMsgNo = nine4(feedbackTokenValue, 2);                     // MOVE MSG-NO OF FEEDBACK-CODE TO WS-MSG-NO-N

        String token = HexFormat.of().withUpperCase().formatHex(feedbackTokenValue);
        wsResult = Text.move(switch (token) {                       // EVALUATE TRUE
            case FC_INVALID_DATE -> "Date is valid";
            case FC_INSUFFICIENT_DATA -> "Insufficient";
            case FC_BAD_DATE_VALUE -> "Datevalue error";
            case FC_INVALID_ERA -> "Invalid Era    ";
            case FC_UNSUPP_RANGE -> "Unsupp. Range  ";
            case FC_INVALID_MONTH -> "Invalid month  ";
            case FC_BAD_PIC_STRING -> "Bad Pic String ";
            case FC_NON_NUMERIC_DATA -> "Nonnumeric data";
            case FC_YEAR_IN_ERA_ZERO -> "YearInEra is 0 ";
            default -> "Date is invalid";
        }, 15);
    }

    /**
     * The CALL of CEEDAYS, announced to {@link Task#responses()} as CALL CEEDAYS: a forced answer is the feedback token
     * in hexadecimal, with OUTPUT-LILLIAN and I-S-INFO in its detail; otherwise the service answers ({@link Ceedays}).
     */
    private void callCeedays(Task task) {
        Optional<Responses.Forced> forced = task.responses().at("CALL", "CEEDAYS");
        if (forced.isPresent()) {
            feedbackTokenValue = HexFormat.of().parseHex(forced.get().response().strip());
            if (feedbackTokenValue.length != 8) {
                throw new IllegalArgumentException("the feedback token of CEEDAYS has 8 bytes: " + forced.get().response());
            }
            Map<String, String> detail = forced.get().detail();
            outputLillian = intOr(detail.get("OUTPUT-LILLIAN"), outputLillian);
            iSInfo = intOr(detail.get("I-S-INFO"), 0);
        } else {
            Ceedays.Result r = Ceedays.call(wsDateToTestText.substring(0, wsDateToTestLength),
                    wsDateFormatText.substring(0, wsDateFormatLength));
            outputLillian = r.lilian();
            feedbackTokenValue = r.feedbackToken();
            iSInfo = r.iSInfo();
        }
    }

    /** INITIALIZE WS-MESSAGE: the named alphanumeric fields to spaces; the FILLERs are left as they are. */
    private void initializeWsMessage() {
        wsSeverity = Text.spaces(4);
        wsMsgNo = Text.spaces(4);
        wsResult = Text.spaces(15);
        wsDate = Text.spaces(10);
        wsDateFmt = Text.spaces(10);
    }

    /** WS-MESSAGE as one 80-character group, CSUTLDTC.cbl:42-57. */
    private String wsMessage() {
        return wsSeverity
                + Text.move("Mesg Code:", 11)
                + wsMsgNo
                + " "
                + wsResult
                + " "
                + Text.move("TstDate:", 9)
                + wsDate
                + " "
                + Text.move("Mask used:", 10)
                + wsDateFmt
                + " "
                + Text.spaces(3);
    }

    /** WS-DATE-TO-TEST as a group: the two bytes of the binary Vstring-length, then Vstring-text. */
    private String wsDateToTestGroup() {
        byte[] length = CODEC.encode(S9_4_BINARY, BigDecimal.valueOf(wsDateToTestLength));
        return CODEC.codePage().decode(length) + wsDateToTestText.substring(0, wsDateToTestLength);
    }

    /** MOVE of a PIC S9(4) BINARY half of the token to a PIC 9(4) field: sign dropped, high-order digits lost. */
    private static String nine4(byte[] token, int offset) {
        BigDecimal binary = CODEC.decode(S9_4_BINARY, new byte[] {token[offset], token[offset + 1]}).orThrow();
        BigDecimal stored = Store.move(binary, NINE_4, CompilerProfile.PROVISIONAL);
        return String.format("%04d", stored.intValueExact());
    }

    private static int intOr(String value, int otherwise) {
        return value == null || value.isBlank() ? otherwise : Integer.parseInt(value.strip());
    }

    /** given.state of a test (decision PC4): a field of the working storage, by its legacy name, before the call. */
    private void setState(String field, String value) {
        switch (field) {
            case "OUTPUT-LILLIAN" -> outputLillian = Integer.parseInt(value.strip());
            case "I-S-INFO" -> iSInfo = Integer.parseInt(value.strip());
            case "FEEDBACK-TOKEN-VALUE" -> feedbackTokenValue = HexFormat.of().parseHex(value.strip());
            case "WS-SEVERITY" -> wsSeverity = Text.move(value, 4);
            case "WS-MSG-NO" -> wsMsgNo = Text.move(value, 4);
            case "WS-RESULT" -> wsResult = Text.move(value, 15);
            case "WS-DATE" -> wsDate = Text.move(value, 10);
            case "WS-DATE-FMT" -> wsDateFmt = Text.move(value, 10);
            default -> throw new IllegalArgumentException("CSUTLDTC has no working-storage field " + field + " a test may set");
        }
    }
}
