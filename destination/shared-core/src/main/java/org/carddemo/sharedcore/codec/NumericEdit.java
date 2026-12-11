package org.carddemo.sharedcore.codec;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * MOVE to a numeric-edited field (reports, screens). Supports the symbols of the 15 edited pictures the legacy
 * uses (census in foundation/REPORT.md): {@code 9}, {@code Z}, {@code ,}, {@code .}, a fixed leading or trailing
 * {@code +} or {@code -}, and a floating {@code -} or {@code +} string ({@code ----9}). Other symbols (CR, DB, *, $,
 * B, 0, /) are refused: nothing uses them. Expected results come from executing COBOL (vectors, ids 1-1 to 14-1).
 */
public final class NumericEdit {

    private NumericEdit() {
    }

    public static String format(BigDecimal value, String picture) {
        String p = expandAll(picture.strip().toUpperCase());
        if (!p.matches("[9Z,.+\\-]+")) {
            throw new IllegalArgumentException("edit symbols not used by the legacy: " + picture);
        }
        char leading = 0;
        char trailing = 0;
        boolean floating = false;
        String body = p;
        if (body.length() > 1 && (body.endsWith("+") || body.endsWith("-")) && body.charAt(body.length() - 2) != body.charAt(body.length() - 1)) {
            trailing = body.charAt(body.length() - 1);
            body = body.substring(0, body.length() - 1);
        }
        if (body.startsWith("+") || body.startsWith("-")) {
            leading = body.charAt(0);
            floating = body.length() > 1 && body.charAt(1) == leading;
            if (!floating) {
                body = body.substring(1);
            }
        }
        // positions: digit positions are 9, Z and (when floating) every sign symbol after the first
        int point = body.indexOf('.');
        String intPart = point < 0 ? body : body.substring(0, point);
        String fracPart = point < 0 ? "" : body.substring(point + 1);
        final boolean isFloating = floating;
        final char floatChar = leading;
        int intDigits = (int) intPart.chars().filter(c -> c == '9' || c == 'Z' || (isFloating && c == floatChar)).count() - (floating ? 1 : 0);
        int fracDigits = (int) fracPart.chars().filter(c -> c == '9' || c == 'Z').count();

        BigDecimal v = Store.truncateHighOrder(value.setScale(fracDigits, RoundingMode.DOWN), intDigits);
        boolean negative = v.signum() < 0;
        String digits = String.format("%0" + (intDigits + fracDigits) + "d", v.unscaledValue().abs());
        String intDigitsText = digits.substring(0, intDigits);
        String fracDigitsText = digits.substring(intDigits);

        boolean allZ = body.chars().noneMatch(c -> c == '9');
        if (allZ && v.signum() == 0) {
            return " ".repeat(p.length());
        }
        char signChar = negative ? '-' : (leading == '+' || trailing == '+' ? '+' : ' ');

        StringBuilder out = new StringBuilder();
        // integer part, left to right; suppression lasts until the first non-zero digit or the first 9
        boolean suppressing = true;
        int di = 0;
        boolean floatSignPending = floating;
        boolean firstFloat = floating;
        StringBuilder intOut = new StringBuilder();
        for (char c : intPart.toCharArray()) {
            if (floating && c == leading && firstFloat) {
                firstFloat = false;
                intOut.append(' ');
                continue;
            }
            if (c == '9' || c == 'Z' || (floating && c == leading)) {
                char d = intDigitsText.charAt(di++);
                if (suppressing && (c == '9' || d != '0')) {
                    suppressing = false;
                }
                intOut.append(suppressing ? ' ' : d);
            } else if (c == ',') {
                intOut.append(suppressing ? ' ' : ',');
            }
        }
        // a whole-zero value with only suppressing positions before the point and digits after it
        if (suppressing && fracDigits > 0 && fracPart.chars().anyMatch(c -> c == 'Z') && v.signum() == 0) {
            return " ".repeat(p.length());
        }
        if (floatSignPending) {
            int firstDigit = 0;
            while (firstDigit < intOut.length() && intOut.charAt(firstDigit) == ' ') {
                firstDigit++;
            }
            intOut.setCharAt(firstDigit - 1, signChar == '+' && leading == '-' ? ' ' : signChar);
        }
        if (leading != 0 && !floating) {
            out.append(leading == '-' ? (negative ? '-' : ' ') : signChar);
        }
        out.append(intOut);
        if (point >= 0) {
            out.append('.');
            int fi = 0;
            for (char c : fracPart.toCharArray()) {
                if (c == '9' || c == 'Z') {
                    out.append(fracDigitsText.charAt(fi++));
                }
            }
        }
        if (trailing != 0) {
            out.append(trailing == '-' ? (negative ? '-' : ' ') : signChar);
        }
        return out.toString();
    }

    /** {@code Z(9).99-} becomes {@code ZZZZZZZZZ.99-}; {@code +9(06)} becomes {@code +999999}. */
    static String expandAll(String p) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (i + 1 < p.length() && p.charAt(i + 1) == '(') {
                int close = p.indexOf(')', i);
                out.append(String.valueOf(c).repeat(Integer.parseInt(p.substring(i + 2, close))));
                i = close;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
