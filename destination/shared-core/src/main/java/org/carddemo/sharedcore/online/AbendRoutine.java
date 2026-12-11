package org.carddemo.sharedcore.online;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;

/**
 * {@code EXEC CICS HANDLE ABEND LABEL(ABEND-ROUTINE)} and the paragraph {@code ABEND-ROUTINE} of the programs that copy
 * {@code CSMSG02Y} and fill {@link AbendData}. The five paragraphs are the same but for two points, which {@link Form}
 * names:
 * <ul>
 *   <li>COACTVWC ({@code legacy/app/cbl/COACTVWC.cbl:916-937}) and COCRDSLC ({@code COCRDSLC.cbl:857-878}): SEND
 *       without ERASE, {@code ABEND ABCODE('9999')}: {@link Form#SEND};</li>
 *   <li>COACTUPC ({@code COACTUPC.cbl:4203-4225}) and COCRDUPC ({@code COCRDUPC.cbl:1531-1553}): SEND with ERASE:
 *       {@link Form#SEND_ERASE};</li>
 *   <li>COTRTUPC ({@code app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1675-1698}): {@code MOVE '9999' TO ABEND-CODE}
 *       before the SEND (so ABEND-DATA goes out with '9999' in its first four characters), SEND with ERASE,
 *       {@code ABEND ABCODE(ABEND-CODE)}: {@link Form#MOVE_CODE_SEND_ERASE}.</li>
 * </ul>
 * All five set HANDLE ABEND LABEL(ABEND-ROUTINE) at the start of the task (COACTUPC:862, COACTVWC:264, COCRDSLC:250,
 * COCRDUPC:370, COTRTUPC:348). COPAUS0C and COPAUS1C copy CSMSG02Y but have no ABEND-ROUTINE. Written by the pathfinder
 * COCRDSLC (issue #4, decision M59), moved here and given the forms of the other programs by issue #85.
 *
 * <p>How a translation uses it: the program announces each command through {@link #at}; when a test forces the answer
 * {@code ABEND} (the platform abends the task at that command: the form of every scenario of the seven programs that
 * states one), {@link #at} throws {@link Raised}. The program catches it where its task starts, as HANDLE ABEND gives
 * control to the label, and throws what {@link #run} returns. Only an abend of the platform is handled so: a defect of
 * the Java code is not turned into the legacy's abend screen (decision recorded in the pull request of issue #4).
 */
public final class AbendRoutine {

    private AbendRoutine() {
    }

    /** The two points in which the ABEND-ROUTINE paragraphs of the programs differ (see the class description). */
    public enum Form {
        /** COACTVWC, COCRDSLC: SEND FROM(ABEND-DATA) NOHANDLE, then ABEND ABCODE('9999'). */
        SEND,
        /** COACTUPC, COCRDUPC: SEND FROM(ABEND-DATA) NOHANDLE ERASE, then ABEND ABCODE('9999'). */
        SEND_ERASE,
        /** COTRTUPC: MOVE '9999' TO ABEND-CODE, SEND FROM(ABEND-DATA) NOHANDLE ERASE, then ABEND ABCODE(ABEND-CODE). */
        MOVE_CODE_SEND_ERASE
    }

    /** The task abended at a command while HANDLE ABEND LABEL is active: control goes to ABEND-ROUTINE. */
    public static final class Raised extends RuntimeException {
        private final String command;

        public Raised(String command) {
            super("abend at " + command, null, false, false);
            this.command = command;
        }

        /** The command, and its resource, at which the task abended. */
        public String command() {
            return command;
        }
    }

    /** The test forces the answer ABEND: the platform abends the task at this command. */
    public static boolean abends(Optional<Responses.Forced> forced) {
        return forced.map(f -> f.response() != null && f.response().strip().toUpperCase(Locale.ROOT).equals("ABEND")).orElse(false);
    }

    /**
     * Announces a command ({@link Responses#at}) and returns the answer a test forces, if any; throws {@link Raised} when
     * that answer is an abend of the task.
     */
    public static Optional<Responses.Forced> at(Responses responses, String command, String resource) {
        Optional<Responses.Forced> forced = responses.at(command, resource);
        if (abends(forced)) {
            throw new Raised(command + " " + resource.strip());
        }
        return forced;
    }

    /**
     * ABEND-ROUTINE: ABEND-MSG gets 'UNEXPECTED ABEND OCCURRED.' if it holds LOW-VALUES (it starts at SPACES, so only a
     * program that moved LOW-VALUES to it sees the text), ABEND-CULPRIT gets the program's name, in the form
     * {@link Form#MOVE_CODE_SEND_ERASE} ABEND-CODE gets '9999'; ABEND-DATA is sent to the terminal
     * ({@code SEND FROM(ABEND-DATA) LENGTH(134) NOHANDLE}, with ERASE in two forms), HANDLE ABEND CANCEL, then
     * {@code ABEND ABCODE('9999')} (in the third form ABCODE(ABEND-CODE), which then holds '9999'). Returns that abend,
     * carrying what the task sent before it and the ABEND-DATA (decision PC8); the caller throws it.
     *
     * @param litThisPgm the program's name, LIT-THISPGM
     * @param form       how the program writes the paragraph
     * @param sentBefore what the task had sent to the terminal before it abended, in order
     */
    public static Abend run(AbendData abendData, String litThisPgm, Form form, Responses responses, List<Reply.Send> sentBefore) {
        if (Text.isLowValues(abendData.abendMsg)) {
            abendData.moveAbendMsg("UNEXPECTED ABEND OCCURRED.");
        }
        abendData.moveAbendCulprit(litThisPgm);
        if (form == Form.MOVE_CODE_SEND_ERASE) {
            abendData.moveAbendCode("9999");
        }

        List<Reply.Send> sends = new ArrayList<>(sentBefore);
        // EXEC CICS SEND FROM(ABEND-DATA) LENGTH(LENGTH OF ABEND-DATA) NOHANDLE [ERASE]: whatever it answers, the routine
        // goes on; a forced failure is not performed (decision PC1)
        Optional<Responses.Forced> forced = responses.at("SEND", "ABEND-DATA");
        if (forced.isEmpty() || normal(forced.get())) {
            sends.add(new Reply.Text(abendData.asText(), form == Form.SEND ? Set.of() : Set.of("ERASE")));
        }
        // EXEC CICS HANDLE ABEND CANCEL: the abend that follows is not given to the label again
        // EXEC CICS ABEND ABCODE('9999'), or ABCODE(ABEND-CODE) in COTRTUPC
        String abcode = form == Form.MOVE_CODE_SEND_ERASE ? abendData.abendCode : "9999";
        return new Abend(abcode, 0, new Reply(List.copyOf(sends), Optional.empty(), Map.of(), List.of(), 0));
    }

    private static boolean normal(Responses.Forced forced) {
        return !abends(Optional.of(forced)) && Cics.resp(forced) == Dfhresp.NORMAL;
    }
}
