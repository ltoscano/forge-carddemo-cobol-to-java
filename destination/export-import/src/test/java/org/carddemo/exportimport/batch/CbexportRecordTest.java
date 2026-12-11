package org.carddemo.exportimport.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HexFormat;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.cards.api.Card;
import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.transactions.api.Transaction;
import org.junit.jupiter.api.Test;

/**
 * The EXPORT-RECORD image CBEXPORT builds: INITIALIZE, then the MOVEs of each create paragraph. Expected bytes are
 * worked out by hand from the pictures and usages of {@code legacy/app/cpy/CVEXPORT.cpy} (line cited), in cp037; offsets
 * are those of EXPORT-RECORD, EXPORT-RECORD-DATA starting at byte 40 ({@code CVEXPORT.cpy:10-19}: 1 + 26 + 4 + 4 + 5).
 * The scenario that would check whole records cannot be set up (tests/cannot-set-up.json, EXPORT-TIMESTAMP(1:22)).
 */
class CbexportRecordTest {

    private static final HexFormat HEX = HexFormat.of();

    private static byte[] initialized() {
        byte[] r = new byte[CBEXPORT.EXPORT_RECORD_LENGTH];
        Arrays.fill(r, (byte) 0x5A);                 // garbage, to see what INITIALIZE writes
        CBEXPORT.initializeExportRecord(r);
        return r;
    }

    private static String hex(byte[] r, int dataOffset, int length) {
        int at = CBEXPORT.EXPORT_RECORD_DATA_OFFSET + dataOffset;
        return HEX.formatHex(Arrays.copyOfRange(r, at, at + length));
    }

    /** INITIALIZE EXPORT-RECORD (CBEXPORT.cbl:271): spaces in the X items, zero in EXPORT-SEQUENCE-NUM 9(9) COMP (CVEXPORT.cpy:16). */
    @Test
    void initialize_gives_spaces_everywhere_but_a_binary_zero_sequence_number() {
        byte[] r = initialized();
        for (int i = 0; i < 27; i++) {
            assertThat(r[i]).isEqualTo((byte) 0x40);
        }
        assertThat(HEX.formatHex(Arrays.copyOfRange(r, 27, 31))).isEqualTo("00000000");
        for (int i = 31; i < 500; i++) {
            assertThat(r[i]).isEqualTo((byte) 0x40);
        }
    }

    /**
     * CVEXPORT.cpy:25 EXP-CUST-ID 9(09) COMP: 123 is X'0000007B'; :41 EXP-CUST-FICO-CREDIT-SCORE 9(03) COMP-3 at 324: 7 is
     * X'007F' (unsigned: sign F); :37 EXP-CUST-SSN 9(09) zoned at 274; :26 the first name padded to X(25); FILLER X(134)
     * at 326 keeps the spaces of INITIALIZE.
     */
    @Test
    void a_customer_is_moved_to_the_customer_reading() {
        byte[] r = initialized();
        CBEXPORT.moveCustomerFields(r, new Customer(123, "ADA", "M", "LOVELACE", "1 MAIN ST", "APT 2", "LONDON", "NY",
                "USA", "12345", "+1-555-0101", "+1-555-0102", 1234, "GOV-123", "1900-02-31", "0123456789", "?", 7));
        assertThat(hex(r, 0, 4)).isEqualTo("0000007b");
        assertThat(hex(r, 4, 4)).isEqualTo("c1c4c140");                     // "ADA "
        assertThat(hex(r, 274, 9)).isEqualTo("f0f0f0f0f0f1f2f3f4");
        assertThat(hex(r, 324, 2)).isEqualTo("007f");
        assertThat(hex(r, 326, 134)).isEqualTo("40".repeat(134));
    }

    /**
     * CVEXPORT.cpy:49 EXP-ACCT-CURR-BAL S9(10)V99 COMP-3 at 12: -9999999999.99 is X'0999999999999D'; :50
     * EXP-ACCT-CREDIT-LIMIT S9(10)V99 zoned at 19: +9876543210.98 ends in X'C8' (sign C on the last digit); :56
     * EXP-ACCT-CURR-CYC-DEBIT S9(10)V99 COMP at 80: -123.45 is -12345 in eight bytes, X'FFFFFFFFFFFFCFC7'.
     */
    @Test
    void an_account_is_moved_with_packed_zoned_and_binary_amounts() {
        byte[] r = initialized();
        CBEXPORT.moveAccountFields(r, new Account(456, "N", new BigDecimal("-9999999999.99"),
                new BigDecimal("9876543210.98"), new BigDecimal("0.01"), "2021-01-01", "2020-01-01", "2022-01-01",
                new BigDecimal("-2.03"), new BigDecimal("-123.45"), "12345", "GROUP1"));
        assertThat(hex(r, 0, 11)).isEqualTo("f0f0f0f0f0f0f0f0f4f5f6");
        assertThat(hex(r, 12, 7)).isEqualTo("0999999999999d");
        assertThat(hex(r, 19, 12)).isEqualTo("f9f8f7f6f5f4f3f2f1f0f9c8");
        assertThat(hex(r, 31, 7)).isEqualTo("0000000000001c");
        assertThat(hex(r, 68, 12)).isEqualTo("f0f0f0f0f0f0f0f0f0f2f0d3");     // :55 -2.03 zoned, sign D
        assertThat(hex(r, 80, 8)).isEqualTo("ffffffffffffcfc7");
    }

    /** CVEXPORT.cpy:86 EXP-XREF-CUST-ID 9(09) zoned at 16; :87 EXP-XREF-ACCT-ID 9(11) COMP at 25, eight bytes. */
    @Test
    void a_cross_reference_is_moved_with_a_binary_account_id() {
        byte[] r = initialized();
        CBEXPORT.moveXrefFields(r, new CardCrossReference("9999999999999999", 999999999, 99999999999L));
        assertThat(hex(r, 16, 9)).isEqualTo("f9".repeat(9));
        assertThat(hex(r, 25, 8)).isEqualTo("000000174876e7ff");
    }

    /** CVEXPORT.cpy:94-95 EXP-CARD-ACCT-ID 9(11) COMP at 16 (eight bytes), EXP-CARD-CVV-CD 9(03) COMP at 24 (two bytes). */
    @Test
    void a_card_is_moved_with_binary_account_id_and_cvv() {
        byte[] r = initialized();
        CBEXPORT.moveCardFields(r, new Card("ABCD000000000001", 99999999998L, 7, "ADA LOVELACE", "not-a-date", "N"));
        assertThat(hex(r, 16, 8)).isEqualTo("000000174876e7fe");
        assertThat(hex(r, 24, 2)).isEqualTo("0007");
        assertThat(hex(r, 86, 1)).isEqualTo("d5");                         // "N"
    }

    /**
     * CVEXPORT.cpy:70 EXP-TRAN-AMT S9(09)V99 COMP-3 at 132: -999999999.99 is X'99999999999D'; :71 EXP-TRAN-MERCHANT-ID
     * 9(09) COMP at 138: 999999999 is X'3B9AC9FF'; :67 EXP-TRAN-CAT-CD 9(04) zoned at 18.
     */
    @Test
    void a_transaction_is_moved_with_packed_amount_and_binary_merchant_id() {
        byte[] r = initialized();
        CBEXPORT.moveTransactionFields(r, transaction(9999, new BigDecimal("-999999999.99"), 999999999L));
        assertThat(hex(r, 18, 4)).isEqualTo("f9f9f9f9");
        assertThat(hex(r, 132, 6)).isEqualTo("99999999999d");
        assertThat(hex(r, 138, 4)).isEqualTo("3b9ac9ff");
    }

    /**
     * The transaction whose three numeric fields are LOW-VALUES (null, decision D15): each target field holds X'00' in
     * every byte, whatever its usage (see {@code CBEXPORT.moveNumber}; not verified by execution).
     */
    @Test
    void a_transaction_with_low_values_numbers_gives_low_values_in_the_three_targets() {
        byte[] r = initialized();
        CBEXPORT.moveTransactionFields(r, transaction(null, null, null));
        assertThat(hex(r, 18, 4)).isEqualTo("00000000");
        assertThat(hex(r, 132, 6)).isEqualTo("000000000000");
        assertThat(hex(r, 138, 4)).isEqualTo("00000000");
    }

    private static Transaction transaction(Integer category, BigDecimal amount, Long merchantId) {
        return new Transaction("0000000000000001", "ZZ", category, "MIGRATION", "TEST PURCHASE", amount, merchantId,
                "SHOP", "ROME", "00100", "NO-CARD-00000000", "2022-06-09 01:02:03.123456", "2022-06-10 04:05:06.654321",
                " ".repeat(Transaction.FILLER_LENGTH));
    }
}
