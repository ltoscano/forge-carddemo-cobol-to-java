package org.carddemo.cards.api;

/** A record of the card cross-reference ({@code legacy/app/cpy/CVACT03Y.cpy}, 50 bytes; FILLER X(14) not carried). */
public record CardCrossReference(
        /** XREF-CARD-NUM X(16). */
        String cardNumber,
        /** XREF-CUST-ID 9(09). */
        long customerId,
        /** XREF-ACCT-ID 9(11), the key of the alternate index CXACAIX. */
        long accountId) {
}
