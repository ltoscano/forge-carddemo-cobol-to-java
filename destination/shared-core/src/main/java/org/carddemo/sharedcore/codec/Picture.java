package org.carddemo.sharedcore.codec;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A PICTURE clause of the forms the legacy uses for stored data: {@code X(n)} and {@code X...} (alphanumeric),
 * {@code [S]9(n)[V9(m)]} with any repetition style ({@code S9(04)V99}, {@code 9(9)}). Edited pictures are handled
 * by {@link NumericEdit}.
 */
public record Picture(boolean alphanumeric, int length, int digits, int scale, boolean signed) {

    private static final Pattern REPEAT = Pattern.compile("([X9A])\\((\\d+)\\)");

    public static Picture parse(String text) {
        String p = expand(text.strip().toUpperCase());
        if (p.matches("[XA]+")) {
            return new Picture(true, p.length(), 0, 0, false);
        }
        if (!p.matches("S?9+(V9+)?")) {
            throw new IllegalArgumentException("picture not used for stored data by the legacy: " + text);
        }
        boolean signed = p.startsWith("S");
        String body = signed ? p.substring(1) : p;
        int v = body.indexOf('V');
        int scale = v < 0 ? 0 : body.length() - v - 1;
        int digits = body.replace("V", "").length();
        return new Picture(false, digits, digits, scale, signed);
    }

    /** {@code 9(4)V99} becomes {@code 9999V99}. */
    static String expand(String p) {
        Matcher m = REPEAT.matcher(p);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(out, m.group(1).repeat(Integer.parseInt(m.group(2))));
        }
        m.appendTail(out);
        return out.toString();
    }

    public int integerDigits() {
        return digits - scale;
    }
}
