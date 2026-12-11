package org.carddemo.sharedcore.codec;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * From the bytes of a numeric field to a {@link BigDecimal} with the scale of its picture, and back. Text fields:
 * {@link Text}. Storing a value that does not fit is a {@link Store} operation; {@link #encode} refuses a value the
 * field cannot hold, so that no truncation happens by accident.
 *
 * <p>Packed decimal: an even-digit picture leaves the leftmost half-byte unused; it is written as zero, as
 * Enterprise COBOL truncates to the picture (IBM documentation, not verified by execution: GnuCOBOL leaves a
 * truncated digit there, vector p-s4-4), and ignored when read, as GnuCOBOL does.
 *
 * <p>Zoned decimal (DISPLAY) depends on the code page of the data: in EBCDIC (cp037, decision S8) digits are
 * X'F0'-X'F9' and the last byte carries the sign in its high half-byte: C positive, D negative, F unsigned (NUMPROC
 * NOPFD also accepts A and E as positive, B as negative). In any other code page the last character is the EBCDIC
 * overpunch translated into it ({ and A-I positive, } and J-R negative), which is how the ASCII copies of the data
 * carry it ({@code legacy/app/data/ASCII/discgrp.txt:34}: {@code 00000{}). Packed and binary do not depend on it.
 */
public final class FieldCodec {

    private final CodePage codePage;
    private final CompilerProfile profile;
    private final boolean ebcdic;

    public FieldCodec(CodePage codePage, CompilerProfile profile) {
        this.codePage = codePage;
        this.profile = profile;
        this.ebcdic = (codePage.encode("0")[0] & 0xff) == 0xF0;
    }

    public CodePage codePage() {
        return codePage;
    }

    public CompilerProfile profile() {
        return profile;
    }

    /** The bytes of a value the field holds; a value it cannot hold (too many digits, wrong scale, sign) is refused. */
    public byte[] encode(FieldType type, BigDecimal value) {
        Picture p = type.picture();
        if (p.alphanumeric()) {
            throw new IllegalArgumentException("alphanumeric field: use Text");
        }
        BigDecimal v;
        try {
            v = value.setScale(p.scale(), java.math.RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(value + " has more decimals than " + p + ": store it with Store first", e);
        }
        if (Store.move(v, type, profile).compareTo(v) != 0) {
            throw new IllegalArgumentException(v + " does not fit " + p + " " + type.usage() + ": store it with Store first");
        }
        BigInteger unscaled = v.unscaledValue();
        return switch (type.usage()) {
            case DISPLAY -> zoned(unscaled, p);
            case COMP_3 -> packed(unscaled, p, type.byteLength());
            case COMP, COMP_5 -> binary(unscaled, type.byteLength());
        };
    }

    /** The value held in the bytes, with the scale of the picture, or the invalid data. */
    public Decoded decode(FieldType type, byte[] bytes) {
        Picture p = type.picture();
        if (p.alphanumeric()) {
            throw new IllegalArgumentException("alphanumeric field: use Text");
        }
        if (bytes.length != type.byteLength()) {
            return new Decoded.Invalid(bytes, "length " + bytes.length + ", the field has " + type.byteLength() + " bytes");
        }
        return switch (type.usage()) {
            case DISPLAY -> unzoned(bytes, p);
            case COMP_3 -> unpacked(bytes, p);
            case COMP, COMP_5 -> unbinary(bytes, p);
        };
    }

    // --- zoned

    private static final String POSITIVE = "{ABCDEFGHI";
    private static final String NEGATIVE = "}JKLMNOPQR";

    private byte[] zoned(BigInteger unscaled, Picture p) {
        String digits = String.format("%0" + p.digits() + "d", unscaled.abs());
        int last = digits.charAt(digits.length() - 1) - '0';
        if (ebcdic) {
            byte[] out = new byte[digits.length()];
            for (int i = 0; i < out.length; i++) {
                out[i] = (byte) (0xF0 | (digits.charAt(i) - '0'));
            }
            int zone = !p.signed() ? 0xF0 : unscaled.signum() < 0 ? 0xD0 : 0xC0;
            out[out.length - 1] = (byte) (zone | last);
            return out;
        }
        char sign = !p.signed() ? digits.charAt(digits.length() - 1) : (unscaled.signum() < 0 ? NEGATIVE : POSITIVE).charAt(last);
        return codePage.encode(digits.substring(0, digits.length() - 1) + sign);
    }

    private Decoded unzoned(byte[] bytes, Picture p) {
        StringBuilder digits = new StringBuilder();
        boolean negative = false;
        for (int i = 0; i < bytes.length; i++) {
            boolean lastByte = i == bytes.length - 1;
            int d;
            if (ebcdic) {
                int b = bytes[i] & 0xff;
                int zone = b >> 4;
                d = b & 0x0F;
                if (d > 9) {
                    return new Decoded.Invalid(bytes, "byte " + i + " is not a digit");
                }
                if (!lastByte && zone != 0xF) {
                    return new Decoded.Invalid(bytes, "byte " + i + " has zone " + Integer.toHexString(zone));
                }
                if (lastByte) {
                    if (zone == 0xD || zone == 0xB) {
                        negative = true;
                    } else if (zone < 0xA) {
                        return new Decoded.Invalid(bytes, "invalid sign half-byte " + Integer.toHexString(zone));
                    }
                }
            } else {
                char c = codePage.decode(new byte[] {bytes[i]}).charAt(0);
                if (c >= '0' && c <= '9') {
                    d = c - '0';
                } else if (lastByte && POSITIVE.indexOf(c) >= 0) {
                    d = POSITIVE.indexOf(c);
                } else if (lastByte && NEGATIVE.indexOf(c) >= 0) {
                    d = NEGATIVE.indexOf(c);
                    negative = true;
                } else {
                    return new Decoded.Invalid(bytes, "character " + i + " is not a digit");
                }
            }
            digits.append((char) ('0' + d));
        }
        BigInteger u = new BigInteger(digits.toString());
        return new Decoded.Valid(new BigDecimal(negative && p.signed() ? u.negate() : u, p.scale()));
    }

    // --- packed

    private static byte[] packed(BigInteger unscaled, Picture p, int length) {
        String digits = String.format("%0" + (length * 2 - 1) + "d", unscaled.abs());
        int sign = !p.signed() ? 0xF : unscaled.signum() < 0 ? 0xD : 0xC;
        byte[] out = new byte[length];
        for (int i = 0; i < length; i++) {
            int hi = digits.charAt(2 * i) - '0';
            int lo = i == length - 1 ? sign : digits.charAt(2 * i + 1) - '0';
            out[i] = (byte) (hi << 4 | lo);
        }
        return out;
    }

    private static Decoded unpacked(byte[] bytes, Picture p) {
        StringBuilder digits = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            int hi = (bytes[i] >> 4) & 0x0F;
            int lo = bytes[i] & 0x0F;
            if (hi > 9 || (i < bytes.length - 1 && lo > 9)) {
                return new Decoded.Invalid(bytes, "half-byte of byte " + i + " is not a digit");
            }
            digits.append(hi);
            if (i < bytes.length - 1) {
                digits.append(lo);
            } else if (lo < 0xA) {
                return new Decoded.Invalid(bytes, "invalid sign half-byte " + lo);
            }
        }
        int sign = bytes[bytes.length - 1] & 0x0F;
        // an even-digit picture leaves the leftmost half-byte unused: the value has the digits of the picture only
        // (executed: GnuCOBOL reads 12345C in S9(4) COMP-3 as 2345)
        BigInteger u = new BigInteger(digits.substring(digits.length() - p.digits()));
        boolean negative = sign == 0xD || sign == 0xB;
        return new Decoded.Valid(new BigDecimal(negative && p.signed() ? u.negate() : u, p.scale()));
    }

    // --- binary (big-endian, as on z/Architecture)

    private static byte[] binary(BigInteger unscaled, int length) {
        byte[] full = unscaled.toByteArray();
        byte[] out = new byte[length];
        Arrays.fill(out, unscaled.signum() < 0 ? (byte) 0xFF : 0);
        int n = Math.min(full.length, length);
        System.arraycopy(full, full.length - n, out, length - n, n);
        return out;
    }

    private static Decoded unbinary(byte[] bytes, Picture p) {
        BigInteger u = p.signed() ? new BigInteger(bytes) : new BigInteger(1, bytes);
        return new Decoded.Valid(new BigDecimal(u, p.scale()));
    }
}
