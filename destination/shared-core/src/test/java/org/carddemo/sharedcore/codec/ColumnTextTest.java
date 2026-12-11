package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** The mapping of LOW-VALUES into a database column (decision D15): one to one over every byte of cp037. */
class ColumnTextTest {

    @Test
    void every_byte_of_cp037_survives_the_column() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        String column = ColumnText.toColumn(CodePage.CP037.decode(all));
        assertThat(column).doesNotContain("\u0000");
        assertThat(CodePage.CP037.encode(ColumnText.fromColumn(column))).isEqualTo(all);
    }

    @Test
    void low_values_become_the_symbol_for_null() {
        assertThat(ColumnText.toColumn("A\u0000\u0000")).isEqualTo("A␀␀");
        assertThat(ColumnText.fromColumn("A␀␀")).isEqualTo("A\u0000\u0000");
    }

    @Test
    void the_substitute_cannot_be_stored_as_it_is() {
        assertThatThrownBy(() -> ColumnText.toColumn("␀")).isInstanceOf(IllegalArgumentException.class);
    }
}
