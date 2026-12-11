package org.carddemo.sharedcore.file.table;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Range;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.junit.jupiter.api.Test;

/**
 * The record codec on records of the legacy, with no database. Every record below is copied byte for byte from a
 * sample file of the legacy (file and offset given) and every expected value is read from the same record in the
 * ASCII copy of that sample and from the copybook that describes it, never from what the codec answers.
 */
class RecordCodecTest {

    static final HexFormat HEX = HexFormat.of().withUpperCase();
    static final TableMap MAP = TableMap.fromResource();

    /**
     * The first record of {@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS} (offset 0, 300 bytes): 122 bytes of
     * fields, then the 178 bytes of FILLER, all X'40' (spaces).
     */
    static final byte[] ACCOUNT_1 = HEX.parseHex("F0F0F0F0F0F0F0F0F0F0F1E8F0F0F0F0F0F0F0F1F9F4F0C0F0F0F0F0F0F0F2F0F2F0F0C0F0"
            + "F0F0F0F0F0F1F0F2F0F0C0F2F0F1F460F1F160F2F0F2F0F2F560F0F560F2F0F2F0F2F560F0F560F2F0F0F0F0F0F0F0F0"
            + "F0F0F0F0C0F0F0F0F0F0F0F0F0F0F0F0C0C1F0F0F0F0F0F0F0F0F040404040404040404040" + "40".repeat(178));

    @Test
    void the_first_account_decodes_to_the_values_of_the_ascii_sample() {
        Table t = MAP.table("accounts.acctdata");
        assertThat(ACCOUNT_1).hasSize(t.recordLength());
        Object[] v = new RecordCodec(t).decode(ACCOUNT_1, 1);

        // legacy/app/data/ASCII/acctdata.txt, line 1:
        // "00000000001Y00000001940{00000020200{00000010200{2014-11-202025-05-202025-05-2000000000000{00000000000{A000000000"
        // fields in the order of legacy/app/cpy/CVACT01Y.cpy:5-16; "{" is a trailing sign of +0 on S9(10)V99.
        assertThat(Arrays.copyOf(v, 12)).containsExactly(
                new BigDecimal("1"),                 // ACCT-ID                PIC 9(11)
                "Y",                                 // ACCT-ACTIVE-STATUS     PIC X(01)
                new BigDecimal("194.00"),            // ACCT-CURR-BAL          PIC S9(10)V99
                new BigDecimal("2020.00"),           // ACCT-CREDIT-LIMIT      PIC S9(10)V99
                new BigDecimal("1020.00"),           // ACCT-CASH-CREDIT-LIMIT PIC S9(10)V99
                "2014-11-20",                        // ACCT-OPEN-DATE         PIC X(10)
                "2025-05-20",                        // ACCT-EXPIRAION-DATE    PIC X(10)
                "2025-05-20",                        // ACCT-REISSUE-DATE      PIC X(10)
                new BigDecimal("0.00"),              // ACCT-CURR-CYC-CREDIT   PIC S9(10)V99
                new BigDecimal("0.00"),              // ACCT-CURR-CYC-DEBIT    PIC S9(10)V99
                "A000000000",                        // ACCT-ADDR-ZIP          PIC X(10): the sample holds the group here
                "          ");                       // ACCT-GROUP-ID          PIC X(10): and spaces here
        // FILLER PIC X(178) (CVACT01Y.cpy:17), kept as its bytes (decision D16).
        assertThat(HEX.formatHex((byte[]) v[12])).isEqualTo("40".repeat(178));
        assertThat(v).hasSize(13);
    }

    @Test
    void the_first_account_encodes_back_to_the_same_bytes() {
        RecordCodec codec = new RecordCodec(MAP.table("accounts.acctdata"));
        assertThat(HEX.formatHex(codec.encode(codec.decode(ACCOUNT_1, 1)))).isEqualTo(HEX.formatHex(ACCOUNT_1));
    }

    /**
     * The first record of {@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.TRANCATG.PS}: its FILLER (CVTRA04Y.cpy:9, PIC
     * X(04), offset 56) holds character zeros, not spaces: a codec that wrote spaces would not give it back.
     */
    @Test
    void the_filler_bytes_of_a_category_are_carried_not_rewritten() {
        byte[] category1 = HEX.parseHex("F0F1F0F0F0F1D98587A493819940E2819385A240C4998186A3" + "40".repeat(31) + "F0F0F0F0");
        RecordCodec codec = new RecordCodec(MAP.table("transactions.trancatg"));
        Object[] v = codec.decode(category1, 1);

        // legacy/app/data/ASCII/trancatg.txt, line 1: "010001Regular Sales Draft ... 0000"
        assertThat(v[0]).isEqualTo("01");
        assertThat(v[1]).isEqualTo(new BigDecimal("1"));
        assertThat(((String) v[2]).strip()).isEqualTo("Regular Sales Draft");
        assertThat(HEX.formatHex((byte[]) v[3])).isEqualTo("F0F0F0F0");
        assertThat(codec.encode(v)).isEqualTo(category1);
    }

    /**
     * A numeric field of LOW-VALUES is carried as null (decision D15: the last record of
     * {@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT} has such fields) and written back as LOW-VALUES;
     * any other bytes that are not a number of the picture are refused, not repaired.
     */
    @Test
    void low_values_in_a_number_are_null_and_other_invalid_numbers_are_refused() {
        RecordCodec codec = new RecordCodec(MAP.table("transactions.trancatg"));
        byte[] lowValues = HEX.parseHex("F0F1" + "00000000" + "40".repeat(50) + "F0F0F0F0");
        Object[] v = codec.decode(lowValues, 7);
        assertThat(v[1]).isNull();
        assertThat(codec.encode(v)).isEqualTo(lowValues);

        byte[] letters = HEX.parseHex("F0F1" + "C1C1C1C1" + "40".repeat(50) + "F0F0F0F0"); // TRAN-CAT-CD "AAAA", PIC 9(04)
        assertThatThrownBy(() -> codec.decode(letters, 7)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("record 7 field TRAN-CAT-CD: not a number");
    }

    @Test
    void a_record_of_another_length_is_refused() {
        RecordCodec codec = new RecordCodec(MAP.table("accounts.acctdata"));
        assertThatThrownBy(() -> codec.decode(Arrays.copyOf(ACCOUNT_1, 299), 3)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("accounts.acctdata record 3: 299 bytes, the record has 300");
    }

    /** A map whose columns and FILLER ranges leave a byte of the record uncovered is refused before any record. */
    @Test
    void a_map_that_leaves_a_byte_without_a_column_is_refused() {
        Table t = new Table("E", "s", "t", "L", 3, null, List.of("a"),
                List.of(new Column("a", "A", "char(1)", 0, 1, "alnum", 0, 0, false, null)), List.of(new Range(2, 1, "FILLER")));
        assertThatThrownBy(() -> new RecordCodec(t)).isInstanceOf(IllegalStateException.class)
                .hasMessage("s.t: byte 1 has neither a column nor a filler range");
    }
}
