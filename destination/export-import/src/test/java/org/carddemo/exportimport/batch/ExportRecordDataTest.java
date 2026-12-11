package org.carddemo.exportimport.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HexFormat;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Usage;
import org.junit.jupiter.api.Test;

/**
 * The readings of EXPORT-RECORD-DATA and the MOVEs CBIMPORT makes from them. Expected offsets are summed by hand from
 * the lengths in {@code legacy/app/cpy/CVEXPORT.cpy} (line cited); the same offsets plus 40 are those of
 * {@code data/layouts.json}, record {@code CVEXPORT:EXPORT-RECORD}.
 */
class ExportRecordDataTest {

    private static final HexFormat HEX = HexFormat.of();

    /** CVEXPORT.cpy:25-41: 4 + 3*25 + 3*50 + 2 + 3 + 10 + 2*15 = 274 for the SSN; + 9 + 20 + 10 + 10 + 1 = 324 for the score. */
    @Test
    void the_customer_reading_lays_out_ssn_and_score_after_the_names_addresses_and_phones() {
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-ID").offset()).isZero();
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-ID").length()).isEqualTo(4);
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-ADDR-LINE(3)").offset()).isEqualTo(179);
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-SSN").offset()).isEqualTo(274);
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-FICO-CREDIT-SCORE").offset()).isEqualTo(324);
        assertThat(ExportRecordData.CUSTOMER.get("EXP-CUST-FICO-CREDIT-SCORE").length()).isEqualTo(2);
    }

    /**
     * CVEXPORT.cpy:48-57: 11 + 1 + 7 (S9(10)V99 COMP-3) + 12 + 7 + 3*10 + 12 = 80 for the debit, an S9(10)V99 COMP of 8
     * bytes; CVEXPORT.cpy:66-71: 16 + 2 + 4 + 10 + 100 + 6 = 138 for the merchant id; CVEXPORT.cpy:85-87 and :94-96.
     */
    @Test
    void the_account_transaction_xref_and_card_readings_put_their_binary_fields_where_the_copybook_does() {
        assertThat(ExportRecordData.ACCOUNT.get("EXP-ACCT-CURR-CYC-DEBIT").offset()).isEqualTo(80);
        assertThat(ExportRecordData.ACCOUNT.get("EXP-ACCT-CURR-CYC-DEBIT").length()).isEqualTo(8);
        assertThat(ExportRecordData.TRANSACTION.get("EXP-TRAN-MERCHANT-ID").offset()).isEqualTo(138);
        assertThat(ExportRecordData.TRANSACTION.get("EXP-TRAN-PROC-TS").offset()).isEqualTo(294);
        assertThat(ExportRecordData.CARD_XREF.get("EXP-XREF-ACCT-ID").offset()).isEqualTo(25);
        assertThat(ExportRecordData.CARD_XREF.get("EXP-XREF-ACCT-ID").length()).isEqualTo(8);
        assertThat(ExportRecordData.CARD.get("EXP-CARD-CVV-CD").offset()).isEqualTo(24);
        assertThat(ExportRecordData.CARD.get("EXP-CARD-ACTIVE-STATUS").offset()).isEqualTo(86);
    }

    /**
     * MOVE EXP-CUST-ID (9(09) COMP) TO CUST-ID (9(09)), CBIMPORT.cbl:293: a fullword may hold ten digits; the high-order
     * one is lost (no ON SIZE ERROR applies to MOVE). 1234567890 is X'499602D2'.
     */
    @Test
    void a_binary_value_with_more_digits_than_the_target_loses_the_high_order_ones() {
        byte[] zoned = CBIMPORT.moveNumeric(HEX.parseHex("499602d2"), FieldType.of("9(09)", Usage.COMP),
                FieldType.of("9(09)", Usage.DISPLAY));
        assertThat(HEX.formatHex(zoned)).isEqualTo("f2f3f4f5f6f7f8f9f0");
    }

    /**
     * MOVE EXP-ACCT-CURR-BAL (S9(10)V99 COMP-3) TO ACCT-CURR-BAL (S9(10)V99), CBIMPORT.cbl:330: -123.45 is the packed
     * X'0000000012345D' and the zoned twelve digits with sign D on the last (cp037).
     */
    @Test
    void a_negative_packed_amount_keeps_its_sign_and_scale() {
        byte[] zoned = CBIMPORT.moveNumeric(HEX.parseHex("0000000012345d"), FieldType.of("S9(10)V99", Usage.COMP_3),
                FieldType.of("S9(10)V99", Usage.DISPLAY));
        assertThat(HEX.formatHex(zoned)).isEqualTo("f0f0f0f0f0f0f0f1f2f3f4d5");
    }

    /** A zoned source that holds no number (LOW-VALUES) moved to a zoned field of the same length: its bytes (TLR3). */
    @Test
    void a_zoned_source_that_holds_no_number_is_moved_as_its_bytes() {
        byte[] zoned = CBIMPORT.moveNumeric(HEX.parseHex("000000000000000000"), FieldType.of("9(09)", Usage.DISPLAY),
                FieldType.of("9(09)", Usage.DISPLAY));
        assertThat(HEX.formatHex(zoned)).isEqualTo("000000000000000000");
    }
}
