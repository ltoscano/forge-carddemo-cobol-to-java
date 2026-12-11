package org.carddemo.sharedcore.file.table;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** How a key the program gives becomes the values of the columns, without a database. */
class TableKeyTest {

    record CatKey(long accountId, String typeCode, int categoryCode) {
    }

    /** TRAN-CAT-KEY, legacy/app/cpy/CVTRA01Y.cpy:5-8: TRANCAT-ACCT-ID 9(11), TRANCAT-TYPE-CD X(02), TRANCAT-CD 9(04). */
    static final TableKey<CatKey> TRAN_CAT_KEY = TableKey.of(CatKey.class, k -> List.of(k.accountId(), k.typeCode(), k.categoryCode()),
            TableKey.Part.numeric("trancat_acct_id", 11), TableKey.Part.character("trancat_type_cd", 2), TableKey.Part.numeric("trancat_cd", 4));

    /** RIDFLD with KEYLENGTH 8 (COUSR00C.cbl:588-591, SEC-USR-ID PIC X(08), CSUSR01Y.cpy:18): a shorter id is padded with spaces. */
    @Test
    void a_character_key_is_padded_with_spaces_and_a_longer_one_refused() {
        TableKey<String> secUsrId = TableKey.character("sec_usr_id", 8);
        assertThat(secUsrId.normalize("USER1")).containsExactly("USER1   ");
        assertThat(secUsrId.toColumns("\u0000\u0000")).as("LOW-VALUES as the column holds them (D15)").containsExactly("␀␀      ");
        assertThatThrownBy(() -> secUsrId.normalize("USER00001")).isInstanceOf(IllegalArgumentException.class);
    }

    /** ACCT-ID PIC 9(11) (CVACT01Y.cpy:5): an unsigned whole number of at most 11 digits. */
    @Test
    void a_numeric_key_is_an_unsigned_whole_number_of_its_digits() {
        TableKey<Long> acctId = TableKey.numeric("acct_id", 11);
        assertThat(acctId.normalize(99_999_999_999L)).containsExactly(new BigDecimal("99999999999"));
        assertThatThrownBy(() -> acctId.normalize(100_000_000_000L)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> acctId.normalize(-1L)).isInstanceOf(IllegalArgumentException.class);
        TableKey<BigDecimal> withFraction = TableKey.of(BigDecimal.class, List::of, TableKey.Part.numeric("acct_id", 11));
        assertThatThrownBy(() -> withFraction.normalize(new BigDecimal("1.5"))).isInstanceOf(IllegalArgumentException.class);
        assertThat(withFraction.normalize(new BigDecimal("1.00"))).hasSize(1);
    }

    /** Field after field, each in its own order: 'A' before '0' (vectors/collation.txt line 5), 0002 before 0010. */
    @Test
    void a_key_of_several_fields_compares_field_after_field() {
        List<Object> a1 = TRAN_CAT_KEY.normalize(new CatKey(1, "A1", 1));
        List<Object> zero1 = TRAN_CAT_KEY.normalize(new CatKey(1, "01", 2));
        List<Object> zero10 = TRAN_CAT_KEY.normalize(new CatKey(1, "01", 10));
        List<Object> two = TRAN_CAT_KEY.normalize(new CatKey(2, "01", 1));
        assertThat(TRAN_CAT_KEY.layout().compare(a1, zero1)).isNegative();
        assertThat(TRAN_CAT_KEY.layout().compare(zero1, zero10)).isNegative();
        assertThat(TRAN_CAT_KEY.layout().compare(zero10, two)).isNegative();
        assertThat(TRAN_CAT_KEY.equalToParameters())
                .isEqualTo("trancat_acct_id = ? AND trancat_type_cd = CAST(? AS char(2)) AND trancat_cd = ?");
    }

    @Test
    void a_layout_refuses_a_key_column_it_does_not_hold() {
        assertThatThrownBy(() -> new TableLayout<String, String>("s.t", TableKey.character("k", 2), s -> s, null, List.of("other"),
                (rs, i) -> "", s -> new Object[] {s}, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
