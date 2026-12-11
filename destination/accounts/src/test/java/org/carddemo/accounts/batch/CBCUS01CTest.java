package org.carddemo.accounts.batch;

import static org.assertj.core.api.Assertions.assertThat;

import org.carddemo.accounts.api.Customer;
import org.carddemo.sharedcore.codec.CodePage;
import org.junit.jupiter.api.Test;

/** The record layout CBCUS01C displays. Expected values come from the copybook, cited. */
class CBCUS01CTest {

    /**
     * CUSTOMER-RECORD of CVCUS01Y.cpy:4-23: 500 characters, CUST-ID 9(09) at 0, CUST-SSN 9(09) at 279,
     * CUST-FICO-CREDIT-SCORE 9(03) at 329, numbers zero-filled, text padded with spaces, FILLER X(168)
     * (CVCUS01Y.cpy:23) as the record holds it: DISPLAY CUSTOMER-RECORD (CBCUS01C.cbl:78, 96) shows the whole group
     * (issue #205; the recording of references/cases/CBCUS01C/filler-not-spaces).
     */
    @Test
    void the_record_is_displayed_as_its_500_characters() {
        String line = CBCUS01C.customerRecord(new Customer(7, "Ann", "B", "Cole", "1 Road", "", "Town", "NC", "USA", "12546",
                "(908)119-8310", "", 20973888, "ID", "1961-06-08", "0053581756", "Y", 74),
                CodePage.CP037.encode("NOTE 123" + " ".repeat(160)));

        assertThat(line).hasSize(500);
        assertThat(line.substring(0, 9)).isEqualTo("000000007");
        assertThat(line.substring(9, 34)).isEqualTo("Ann" + " ".repeat(22));
        assertThat(line.substring(234, 236)).isEqualTo("NC");
        assertThat(line.substring(236, 239)).isEqualTo("USA");
        assertThat(line.substring(279, 288)).isEqualTo("020973888");
        assertThat(line.substring(308, 318)).isEqualTo("1961-06-08");
        assertThat(line.substring(328, 329)).isEqualTo("Y");
        assertThat(line.substring(329, 332)).isEqualTo("074");
        assertThat(line.substring(332)).isEqualTo("NOTE 123" + " ".repeat(160));
    }
}
