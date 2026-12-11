package org.carddemo.accounts.api;

import java.math.BigDecimal;

/** A record of the account master ({@code legacy/app/cpy/CVACT01Y.cpy}, 300 bytes; FILLER X(178) not carried). Amounts have scale 2. */
public record Account(
        /** ACCT-ID 9(11). */
        long accountId,
        /** ACCT-ACTIVE-STATUS X(01). */
        String activeStatus,
        /** ACCT-CURR-BAL S9(10)V99. */
        BigDecimal currentBalance,
        /** ACCT-CREDIT-LIMIT S9(10)V99. */
        BigDecimal creditLimit,
        /** ACCT-CASH-CREDIT-LIMIT S9(10)V99. */
        BigDecimal cashCreditLimit,
        /** ACCT-OPEN-DATE X(10), as stored. */
        String openDate,
        /** ACCT-EXPIRAION-DATE X(10), as stored. */
        String expirationDate,
        /** ACCT-REISSUE-DATE X(10), as stored. */
        String reissueDate,
        /** ACCT-CURR-CYC-CREDIT S9(10)V99. */
        BigDecimal currentCycleCredit,
        /** ACCT-CURR-CYC-DEBIT S9(10)V99. */
        BigDecimal currentCycleDebit,
        /** ACCT-ADDR-ZIP X(10). */
        String addressZip,
        /** ACCT-GROUP-ID X(10), the key of the disclosure group. */
        String groupId) {
}
