package org.carddemo.sharedcore.codec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The COBOL {@code STRING} statement, as the legacy writes it: sending items that are literals or identifiers (whole or
 * reference-modified, alphanumeric, numeric DISPLAY or numeric-edited: the caller passes their characters, at the
 * length of the field), each phrase {@code DELIMITED BY SIZE}, {@code SPACE} / {@code SPACES} or a literal, one phrase
 * often shared by several items, {@code INTO} an alphanumeric receiving field, with or without {@code WITH POINTER}
 * ({@code legacy/app/cbl/COUSR01C.cbl:255-258}, {@code COMEN01C.cbl:163-167}, {@code CODATE01.cbl:152-155},
 * {@code CBSTM03A.CBL:562-567}, {@code COPAUA0C.cbl:722-731}; no program uses ON OVERFLOW). The items are taken in order:
 * of each, the characters before the first occurrence of its delimiter (all of them when it does not occur or the
 * phrase is SIZE; none when the item starts with it). They are written into the receiving field from the position of
 * the pointer (1 without POINTER), one after the other; what is not written keeps what it held: STRING does not pad.
 * When the next character would go past the end of the field, the statement stops there with the overflow condition:
 * the field holds what fitted; a field filled exactly, with nothing more to write, is not an overflow. A pointer less
 * than 1 or greater than the length of the field at the start is the overflow condition at once: nothing is written,
 * the pointer is left as it was. After the statement the pointer is the position after the last character written.
 * Expected values come from executing COBOL: {@code src/test/resources/string/STRINGS.cbl}, run in the reference image,
 * and its output {@code string/output.txt}, read by {@code StringStatementTest}.
 *
 * <pre>{@code
 * // STRING 'User ' DELIMITED BY SIZE SEC-USR-ID DELIMITED BY SPACE ' has been added ...' DELIMITED BY SIZE
 * //   INTO WS-MESSAGE
 * wsMessage = StringStatement.string()
 *         .delimitedBySize("User ").delimitedBySpace(secUsrId).delimitedBySize(" has been added ...")
 *         .into(wsMessage);
 * }</pre>
 */
public final class StringStatement {

    private final List<String> parts = new ArrayList<>();

    private StringStatement() {
    }

    /** {@code STRING}: a statement with no sending item yet; add the phrases in the order of the source. */
    public static StringStatement string() {
        return new StringStatement();
    }

    /** Sending items {@code DELIMITED BY SIZE}: each one whole. */
    public StringStatement delimitedBySize(String... items) {
        for (String item : items) {
            parts.add(Objects.requireNonNull(item, "sending item"));
        }
        return this;
    }

    /** Sending items {@code DELIMITED BY SPACE} or {@code DELIMITED BY SPACES} (the same: one space): each up to its first space. */
    public StringStatement delimitedBySpace(String... items) {
        return delimitedBy(" ", items);
    }

    /** Sending items {@code DELIMITED BY literal} ({@code '  '}, {@code '*'}, {@code ','}): each up to the first occurrence of the literal. */
    public StringStatement delimitedBy(String literal, String... items) {
        if (literal == null || literal.isEmpty()) {
            throw new IllegalArgumentException("a delimiter literal has at least one character");
        }
        for (String item : items) {
            int at = Objects.requireNonNull(item, "sending item").indexOf(literal);
            parts.add(at < 0 ? item : item.substring(0, at));
        }
        return this;
    }

    /** {@code INTO receiving}, no POINTER: the receiving field after the statement, of the same length. */
    public String into(String receiving) {
        return intoWithPointer(receiving, 1).receiving();
    }

    /** {@code INTO receiving WITH POINTER pointer}: the field, the pointer and the overflow condition after the statement. */
    public Result intoWithPointer(String receiving, int pointer) {
        int length = receiving.length();
        if (pointer < 1 || pointer > length) {
            return new Result(receiving, pointer, true);
        }
        char[] field = receiving.toCharArray();
        int p = pointer;
        for (String part : parts) {
            for (int i = 0; i < part.length(); i++) {
                if (p > length) {
                    return new Result(new String(field), p, true);
                }
                field[p - 1] = part.charAt(i);
                p++;
            }
        }
        return new Result(new String(field), p, false);
    }

    /**
     * What {@code STRING ... INTO receiving WITH POINTER pointer} leaves: the receiving field, the value of the pointer,
     * and whether the overflow condition occurred (what {@code ON OVERFLOW} would test; no program of the legacy does).
     */
    public record Result(String receiving, int pointer, boolean overflow) {
    }
}
