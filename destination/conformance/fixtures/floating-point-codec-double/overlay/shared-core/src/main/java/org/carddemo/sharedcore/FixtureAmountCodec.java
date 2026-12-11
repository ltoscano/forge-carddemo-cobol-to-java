package org.carddemo.sharedcore;

public final class FixtureAmountCodec {
    public static double decode(long cents) {
        return cents / 100.0;
    }
}
