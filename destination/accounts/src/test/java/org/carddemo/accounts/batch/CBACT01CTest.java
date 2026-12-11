package org.carddemo.accounts.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HexFormat;
import org.carddemo.accounts.api.Account;
import org.carddemo.sharedcore.codec.CodePage;
import org.junit.jupiter.api.Test;

/** The records CBACT01C displays and initializes. Expected values come from the copybook and the source, cited. */
class CBACT01CTest {

    /**
     * ACCOUNT-RECORD of CVACT01Y.cpy:4-17: 300 characters, ACCT-ID 9(11) at 0, ACCT-ACTIVE-STATUS at 11, ACCT-CURR-BAL
     * S9(10)V99 at 12 (zoned, the sign as the overpunch of the last digit: '{' for +0, 'D' for +4, '}' for -0), the dates
     * at 48, 58, 68, ACCT-ADDR-ZIP at 102, ACCT-GROUP-ID at 112, FILLER X(178) (CVACT01Y.cpy:17) as the record holds
     * it: DISPLAY ACCOUNT-RECORD (CBACT01C.cbl:151) shows the whole group (issue #224; the recording of
     * references/cases/CBACT01C/filler-not-spaces).
     */
    @Test
    void the_account_record_is_displayed_as_its_300_characters() {
        String line = CBACT01C.accountRecord(new Account(7, "Y", new BigDecimal("194.00"), new BigDecimal("2020.04"),
                new BigDecimal("-10.20"), "2014-11-20", "2025-05-20", "2025-05-21", BigDecimal.ZERO.setScale(2),
                BigDecimal.ZERO.setScale(2), "A000000000", "G1"), CodePage.CP037.encode("NOTE 123" + " ".repeat(170)));

        assertThat(line).hasSize(300);
        assertThat(line.substring(0, 11)).isEqualTo("00000000007");
        assertThat(line.substring(11, 12)).isEqualTo("Y");
        assertThat(line.substring(12, 24)).isEqualTo("00000001940{");
        assertThat(line.substring(24, 36)).isEqualTo("00000020200D");
        assertThat(line.substring(36, 48)).isEqualTo("00000000102}");
        assertThat(line.substring(48, 78)).isEqualTo("2014-11-202025-05-202025-05-21");
        assertThat(line.substring(102, 112)).isEqualTo("A000000000");
        assertThat(line.substring(112, 122)).isEqualTo("G1" + " ".repeat(8));
        assertThat(line.substring(122)).isEqualTo("NOTE 123" + " ".repeat(170));
    }

    /**
     * INITIALIZE ARR-ARRAY-REC (CBACT01C.cbl:169) on the layout of CBACT01C.cbl:72-78: ARR-ACCT-ID 9(11) zero, five pairs
     * of ARR-ACCT-CURR-BAL S9(10)V99 (twelve X'F0', see {@link CBACT01C#initializedArrArrayRec}) and
     * ARR-ACCT-CURR-CYC-DEBIT S9(10)V99 COMP-3 (+0, seven bytes ending in X'0C'), ARR-FILLER X(04) spaces.
     */
    @Test
    void initialize_leaves_zeros_and_spaces() {
        byte[] b = CBACT01C.initializedArrArrayRec();
        String pair = "f0".repeat(12) + "00".repeat(6) + "0c";

        assertThat(b).hasSize(110);
        assertThat(HexFormat.of().formatHex(b)).isEqualTo("f0".repeat(11) + pair.repeat(5) + "40".repeat(4));
    }
}
