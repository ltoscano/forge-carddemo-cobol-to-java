package org.carddemo.sharedcore.online;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import org.carddemo.sharedcore.codec.Picture;
import org.carddemo.sharedcore.codec.Usage;

/**
 * DISPLAY in an online task: one line made of the items the statement names, written where decision CD5 chose, the
 * standard output of the process that runs the region (playing the region's CEEOUT, where Language Environment writes
 * a DISPLAY of a CICS task; nothing of it goes back to the terminal or into the reply). Eleven online programs DISPLAY
 * (decision NW5-1): CODATE01 and COACCT01 a group ({@code DISPLAY MQ-ERR-DISPLAY},
 * {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:269, 438}, {@code COACCT01.cbl:320, 534}), CORPT00C and COPAUS1C a
 * literal and alphanumeric items ({@code legacy/app/cbl/CORPT00C.cbl:210},
 * {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl:523}), and COBIL00C, CORPT00C, COTRN00C, COTRN01C,
 * COTRN02C, COUSR00C, COUSR02C, COUSR03C {@code DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD}
 * ({@code legacy/app/cbl/COBIL00C.cbl:366}) with two PIC S9(09) COMP items.
 *
 * <p>An item is a {@link String} (a literal, an alphanumeric item or a group: shown as it is) or a {@link Numeric}
 * ({@link #numeric}). How a numeric item is shown comes from executing COBOL: the reference runtime (GnuCOBOL 3.2 with
 * the options of {@code destination/tools/cobol-reference/vectors.sh}) run on
 * {@code destination/shared-core/src/test/resources/display/DISPLAY.cbl} (README beside it); the test
 * {@code DisplayReferenceTest} compares every line. What it showed: the digits are all shown, with leading zeros, no
 * decimal point; a signed item shows its sign ({@code +} for zero and positive); USAGE DISPLAY puts the sign after the
 * digits, COMP-3 and COMP before; COMP-3 and DISPLAY show the digits of the picture, COMP the digits its storage can
 * hold (5 for a halfword, PIC 9(1) to 9(4); 10 for a fullword, 9(5) to 9(9)), so {@code WS-RESP-CD} with 13 is shown
 * {@code +0000000013}. z/OS is not executed: Enterprise COBOL may show these forms otherwise (the sign as an overpunch
 * of the last digit); the reference runtime is the oracle of this project.
 */
public final class Display {

    private Display() {
    }

    /**
     * A numeric item as the program holds it: its value, its PICTURE ({@code S9(09)}, {@code S9(10)V99}) and USAGE. A
     * value the item cannot hold is taken as a MOVE to it would leave it: the digits on the left that do not fit are
     * dropped, the sign is dropped by an unsigned picture.
     */
    public record Numeric(BigDecimal value, Picture picture, Usage usage) {

        public Numeric {
            if (picture.alphanumeric()) {
                throw new IllegalArgumentException("not a numeric picture");
            }
            if (usage == Usage.COMP_5 || usage == Usage.COMP && picture.digits() > 9) {
                throw new IllegalArgumentException("DISPLAY of " + usage + " " + picture.digits()
                        + " digits is used by no online program and was not run in the reference runtime");
            }
        }

        /** The characters DISPLAY writes for this item. */
        public String shown() {
            BigInteger unscaled = value.setScale(picture.scale(), RoundingMode.DOWN).unscaledValue();
            BigInteger magnitude = unscaled.abs().mod(BigInteger.TEN.pow(picture.digits()));
            int width = switch (usage) {
                case COMP -> picture.digits() <= 4 ? 5 : 10;
                default -> picture.digits();
            };
            String digits = magnitude.toString();
            digits = "0".repeat(width - digits.length()) + digits;
            if (!picture.signed()) {
                return digits;
            }
            String sign = unscaled.signum() < 0 && magnitude.signum() != 0 ? "-" : "+";
            return usage == Usage.DISPLAY ? digits + sign : sign + digits;
        }
    }

    /** A numeric item: its value, its picture as written in the source, its usage. */
    public static Numeric numeric(BigDecimal value, String picture, Usage usage) {
        return new Numeric(value, Picture.parse(picture), usage);
    }

    /** A numeric item holding an integer ({@code WS-RESP-CD}, PIC S9(09) COMP). */
    public static Numeric numeric(long value, String picture, Usage usage) {
        return numeric(BigDecimal.valueOf(value), picture, usage);
    }

    /** The line a DISPLAY of these items writes, without its line end. */
    public static String line(Object... items) {
        StringBuilder b = new StringBuilder();
        for (Object i : items) {
            if (i instanceof Numeric n) {
                b.append(n.shown());
            } else if (i instanceof String s) {
                b.append(s);
            } else {
                throw new IllegalArgumentException("a DISPLAY item is a String or a Display.Numeric, not " + i);
            }
        }
        return b.toString();
    }

    /** DISPLAY item ...: the line written to the standard output (decision CD5). */
    public static void display(Object... items) {
        System.out.println(line(items));
    }
}
