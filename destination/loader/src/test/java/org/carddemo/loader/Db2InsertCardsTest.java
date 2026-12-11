package org.carddemo.loader;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The reading of a control card: what it accepts and what stops the load instead of losing a row. */
class Db2InsertCardsTest {

    @Test
    void reads_the_shape_of_db2ltcat() {
        // the shape of legacy/app/app-transaction-type-db2/ctl/DB2LTCAT.ctl:15-21 and 39, with an embedded quote added
        Db2InsertCards.Statement s = Db2InsertCards.parse("""
                /* comment SELECT 'x' FROM */
                 INSERT INTO CARDDEMO.TRANSACTION_TYPE_CATEGORY
                      (TRC_TYPE_CODE    ,
                       TRC_TYPE_CATEGORY,
                       TRC_CAT_DATA     )
                 WITH DMY AS (SELECT * FROM SYSIBM.SYSDUMMY1)
                 SELECT '01','0001','REGULAR SALES DRAFT'           FROM DMY UNION ALL
                 SELECT '01','0002','IT''S'                         FROM DMY

                 COMMIT;
                """);
        assertThat(s.db2Table()).isEqualTo("CARDDEMO.TRANSACTION_TYPE_CATEGORY");
        assertThat(s.columns()).containsExactly("TRC_TYPE_CODE", "TRC_TYPE_CATEGORY", "TRC_CAT_DATA");
        assertThat(s.rows()).containsExactly(List.of("01", "0001", "REGULAR SALES DRAFT"), List.of("01", "0002", "IT'S"));
    }

    @Test
    void a_row_that_is_not_all_literals_stops_the_load() {
        assertThatThrownBy(() -> Db2InsertCards.parse("""
                 INSERT INTO CARDDEMO.TRANSACTION_TYPE (TR_TYPE,TR_DESCRIPTION)
                 SELECT '01','PURCHASE' FROM SYSIBM.SYSDUMMY1 UNION ALL
                 SELECT '02',CURRENT DATE FROM SYSIBM.SYSDUMMY1
                 COMMIT;
                """)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("2 SELECT");
    }

    @Test
    void a_row_with_a_value_missing_stops_the_load() {
        assertThatThrownBy(() -> Db2InsertCards.parse("""
                 INSERT INTO CARDDEMO.TRANSACTION_TYPE (TR_TYPE,TR_DESCRIPTION)
                 SELECT '01' FROM SYSIBM.SYSDUMMY1
                 COMMIT;
                """)).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("1 values for 2 columns");
    }
}
