package org.carddemo.sharedcore.sql;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * The SQLCA and the table of codes, without a database. Expected SQLSTATEs: IBM, Db2 13 for z/OS, SQL codes
 * ({@code https://www.ibm.com/docs/en/db2-for-zos/13.0.0?topic=codes-<n>}); the layout of SQLERRM: IBM, "Description
 * of SQLCA fields" (SQLERRML "Length indicator for SQLERRMC, in the range 0 through 70", SQLERRMC VARCHAR(70), note 3
 * "In COBOL, SQLERRM includes SQLERRML and SQLERRMC"). Not verified by execution (no DB2 here).
 */
class SqlcaTest {

    @Test
    void sqlerrm_is_the_cobol_group_of_72_the_halfword_length_first() {
        Sqlca s = new Sqlca(-532, "23504", "23503");
        assertThat(s.sqlerrml()).isEqualTo(5);
        String group = s.sqlerrm();
        assertThat(group).hasSize(72);
        assertThat((int) group.charAt(0)).isZero();
        assertThat((int) group.charAt(1)).isEqualTo(5);
        assertThat(group.substring(2)).isEqualTo("23503" + " ".repeat(65));
    }

    @Test
    void sqlerrmc_is_cut_at_70() {
        Sqlca s = new Sqlca(-901, "58004", "x".repeat(80));
        assertThat(s.sqlerrml()).isEqualTo(70);
        assertThat(s.sqlerrm().substring(0, 2)).isEqualTo("\u0000F");
    }

    @Test
    void db2_sqlstate_of_the_codes_the_programs_test_and_the_scenarios_force() {
        assertThat(SqlCodes.sqlstateOf(0)).isEqualTo("00000");
        assertThat(SqlCodes.sqlstateOf(100)).isEqualTo("02000");
        assertThat(SqlCodes.sqlstateOf(-803)).isEqualTo("23505");
        assertThat(SqlCodes.sqlstateOf(-532)).isEqualTo("23504");
        assertThat(SqlCodes.sqlstateOf(-911)).isEqualTo("40001");
        assertThat(SqlCodes.sqlstateOf(-913)).isEqualTo("57033");
        assertThat(SqlCodes.sqlstateOf(-180)).isEqualTo("22007");
        assertThat(SqlCodes.sqlstateOf(-501)).isEqualTo("24501");
        assertThat(SqlCodes.sqlstateOf(-805)).isEqualTo("51002");
        assertThat(SqlCodes.sqlstateOf(-904)).isEqualTo("57011");
        assertThat(SqlCodes.sqlstateOf(1)).isEqualTo("01000");
        assertThat(SqlCodes.sqlstateOf(-12345)).isEqualTo("58004");
    }

    @Test
    void a_foreign_key_refusal_is_532_on_delete_531_on_a_parent_update_and_530_otherwise() {
        assertThat(SqlCodes.codeOf("23503", "DELETE")).isEqualTo(-532);
        assertThat(SqlCodes.codeOf("23001", "DELETE")).isEqualTo(-532);
        assertThat(SqlCodes.codeOf("23001", "UPDATE")).isEqualTo(-531);
        assertThat(SqlCodes.codeOf("23503", "INSERT")).isEqualTo(-530);
        assertThat(SqlCodes.codeOf("40P01", "UPDATE")).isEqualTo(-911);
        assertThat(SqlCodes.codeOf("55P03", "UPDATE")).isEqualTo(-911);
        assertThat(SqlCodes.codeOf("XX000", "UPDATE")).isEqualTo(-901);
        assertThat(SqlCodes.codeOf(null, "UPDATE")).isEqualTo(-901);
    }
}
