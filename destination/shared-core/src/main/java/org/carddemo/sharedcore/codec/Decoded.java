package org.carddemo.sharedcore.codec;

import java.math.BigDecimal;
import java.util.HexFormat;

/**
 * The result of reading a numeric field: a valid value, or invalid data reported with its bytes. The codec neither
 * repairs nor rejects invalid data: the caller decides, because the legacy behaviour differs by statement.
 */
public sealed interface Decoded {

    record Valid(BigDecimal value) implements Decoded {
    }

    record Invalid(byte[] bytes, String reason) implements Decoded {
        @Override
        public String toString() {
            return "Invalid[" + HexFormat.of().formatHex(bytes) + ": " + reason + "]";
        }
    }

    /** The value, or an exception naming the invalid bytes: for callers whose legacy statement would abend. */
    default BigDecimal orThrow() {
        return switch (this) {
            case Valid v -> v.value();
            case Invalid i -> throw new IllegalStateException("invalid numeric data " + i);
        };
    }
}
