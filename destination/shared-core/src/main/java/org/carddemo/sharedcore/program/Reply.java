package org.carddemo.sharedcore.program;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * What an online task gives back: the interaction contract, output side. Changes to data are not here: they are
 * in the database, where the next task (and the test) reads them.
 *
 * @param sends      everything sent to the terminal, in order (SEND MAP, SEND TEXT): a task may send more than once
 *                   ({@code legacy/app/cbl/COUSR02C.cbl:339} and {@code :171})
 * @param transfer   how control left the program: XCTL, LINK, RETURN (with or without a transaction), START
 * @param commarea   the commarea passed with the transfer, by field (empty map: none); for a called program, the
 *                   USING parameters as the program left them
 * @param messages   the messages put on queues (MQPUT), in order
 * @param returnCode the RETURN-CODE a called program leaves ({@code legacy/app/cbl/CSUTLDTC.cbl:97}); 0 otherwise
 */
public record Reply(List<Send> sends, Optional<Transfer> transfer, Map<String, String> commarea, List<Message> messages,
        int returnCode) {

    /** One SEND to the terminal. */
    public sealed interface Send permits Screen, Text {
    }

    /**
     * SEND MAP: the map and its map set, the output fields of the symbolic map by name as the program set them
     * (a field the program left at LOW-VALUES holds U+0000 characters: BMS does not send it, the screen keeps what it
     * shows), the field the cursor is put on (length set to -1, or named by CURSOR), and the options written on the
     * SEND (ERASE, ERASEAUP, ALARM, FREEKB, DATAONLY, MAPONLY, CURSOR).
     */
    public record Screen(String mapset, String map, Map<String, String> fields, Optional<String> cursor, Set<String> options)
            implements Send {
    }

    /** SEND TEXT: the text as sent (its length is the length of the field sent), and the options (ERASE, FREEKB). */
    public record Text(String text, Set<String> options) implements Send {
    }

    /** A transfer of control. {@code program} for XCTL and LINK; {@code transactionId} for RETURN TRANSID and START. */
    public record Transfer(Kind kind, Optional<String> program, Optional<String> transactionId) {

        public enum Kind { XCTL, LINK, RETURN, START }
    }

    /**
     * A message put on a queue. {@code descriptor} is what the program set in the message descriptor of its MQPUT, by
     * the name of the field: the identity a reply carries ({@code MQMD-MSGID}, {@code MQMD-CORRELID}:
     * {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:373-374}), and any other field of the descriptor the program sets
     * that whoever delivers the message must honour (decision M64). Empty: nothing set.
     */
    public record Message(String queue, String body, Map<String, String> descriptor) {

        /** A message whose descriptor the program left as it was. */
        public Message(String queue, String body) {
            this(queue, body, Map.of());
        }
    }

    /** The last map sent, if any. */
    public Optional<Screen> lastScreen() {
        for (int i = sends.size() - 1; i >= 0; i--) {
            if (sends.get(i) instanceof Screen s) {
                return Optional.of(s);
            }
        }
        return Optional.empty();
    }

    /** The last text sent, if any. */
    public Optional<Text> lastText() {
        for (int i = sends.size() - 1; i >= 0; i--) {
            if (sends.get(i) instanceof Text t) {
                return Optional.of(t);
            }
        }
        return Optional.empty();
    }
}
