package org.carddemo.sharedcore.codec;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import org.carddemo.sharedcore.profile.CompilerProfile;

/**
 * What a numeric field holds after a value is stored in it, as COBOL does it and not as Java would. The value
 * given is the exact result of the statement (a literal, a field, or an arithmetic expression computed in
 * {@link BigDecimal}); each named operation applies one rule of the receiving field. Expected values of the tests
 * come from executing COBOL (shared-core/src/test/resources/vectors).
 */
public final class Store {

    private Store() {
    }

    /** MOVE, or COMPUTE/ADD/... without ROUNDED: low-order decimals truncated, then the other rules. */
    public static BigDecimal move(BigDecimal value, FieldType target, CompilerProfile profile) {
        return fit(truncateDecimals(value, target.picture().scale()), target, profile);
    }

    /** COMPUTE ... ROUNDED: low-order decimals rounded half away from zero (-0.005 becomes -0.01), then the other rules. */
    public static BigDecimal moveRounded(BigDecimal value, FieldType target, CompilerProfile profile) {
        return fit(roundDecimals(value, target.picture().scale()), target, profile);
    }

    /** Decimals beyond the scale of the picture are dropped (toward zero). */
    public static BigDecimal truncateDecimals(BigDecimal value, int scale) {
        return value.setScale(scale, RoundingMode.DOWN);
    }

    /** Decimals beyond the scale of the picture are rounded half away from zero. */
    public static BigDecimal roundDecimals(BigDecimal value, int scale) {
        return value.setScale(scale, RoundingMode.HALF_UP);
    }

    /** An unsigned field holds the absolute value (MOVE -42 TO PIC 9(4) gives 0042). */
    public static BigDecimal dropSignIfUnsigned(BigDecimal value, Picture picture) {
        return picture.signed() ? value : value.abs();
    }

    /** Integer digits beyond the picture are lost (no ON SIZE ERROR anywhere in the legacy): 123456 in 9(4) is 3456. */
    public static BigDecimal truncateHighOrder(BigDecimal value, int integerDigits) {
        BigInteger unscaled = value.unscaledValue();
        BigInteger modulus = BigInteger.TEN.pow(integerDigits + Math.max(value.scale(), 0));
        BigInteger kept = unscaled.abs().mod(modulus);
        return new BigDecimal(unscaled.signum() < 0 ? kept.negate() : kept, value.scale());
    }

    /**
     * A binary field that is not truncated to its picture (COMP-5, or COMP with TRUNC(BIN)) keeps the low-order
     * bytes of the two's-complement value (unsigned fields: of the absolute value).
     */
    public static BigDecimal wrapToBinaryCapacity(BigDecimal value, int bytes, boolean signed) {
        BigInteger unscaled = value.unscaledValue();
        BigInteger range = BigInteger.ONE.shiftLeft(bytes * 8);
        BigInteger kept = unscaled.mod(range);
        if (signed && kept.testBit(bytes * 8 - 1)) {
            kept = kept.subtract(range);
        }
        return new BigDecimal(kept, value.scale());
    }

    private static BigDecimal fit(BigDecimal scaled, FieldType target, CompilerProfile profile) {
        Picture p = target.picture();
        if (p.alphanumeric()) {
            throw new IllegalArgumentException("not a numeric field: use Text.move");
        }
        BigDecimal v = dropSignIfUnsigned(scaled, p);
        boolean binaryCapacity = target.usage() == Usage.COMP_5
                || (target.usage() == Usage.COMP && profile.trunc() == CompilerProfile.Trunc.BIN);
        v = binaryCapacity ? wrapToBinaryCapacity(v, target.byteLength(), p.signed()) : truncateHighOrder(v, p.integerDigits());
        return v.signum() == 0 ? v.abs() : v;
    }
}
