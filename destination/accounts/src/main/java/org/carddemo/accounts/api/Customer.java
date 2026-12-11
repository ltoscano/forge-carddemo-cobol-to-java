package org.carddemo.accounts.api;

/** A record of the customer master ({@code legacy/app/cpy/CVCUS01Y.cpy}, 500 bytes; FILLER X(168) not carried). */
public record Customer(
        /** CUST-ID 9(09). */
        long customerId,
        String firstName,
        String middleName,
        String lastName,
        String addressLine1,
        String addressLine2,
        String addressLine3,
        /** CUST-ADDR-STATE-CD X(02). */
        String stateCode,
        /** CUST-ADDR-COUNTRY-CD X(03). */
        String countryCode,
        String addressZip,
        String phoneNumber1,
        String phoneNumber2,
        /** CUST-SSN 9(09). */
        long ssn,
        String governmentIssuedId,
        /** CUST-DOB-YYYY-MM-DD X(10), as stored. */
        String dateOfBirth,
        String eftAccountId,
        /** CUST-PRI-CARD-HOLDER-IND X(01). */
        String primaryCardHolderIndicator,
        /** CUST-FICO-CREDIT-SCORE 9(03). */
        int ficoCreditScore) {
}
