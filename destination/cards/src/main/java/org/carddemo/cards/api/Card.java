package org.carddemo.cards.api;

/** A record of the card master ({@code legacy/app/cpy/CVACT02Y.cpy}, 150 bytes; FILLER X(59) not carried). */
public record Card(
        /** CARD-NUM X(16). */
        String cardNumber,
        /** CARD-ACCT-ID 9(11). */
        long accountId,
        /** CARD-CVV-CD 9(03). */
        int cvvCode,
        /** CARD-EMBOSSED-NAME X(50). */
        String embossedName,
        /** CARD-EXPIRAION-DATE X(10), as stored. */
        String expirationDate,
        /** CARD-ACTIVE-STATUS X(01). */
        String activeStatus) {
}
