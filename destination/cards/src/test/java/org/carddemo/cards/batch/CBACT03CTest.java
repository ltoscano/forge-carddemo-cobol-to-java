package org.carddemo.cards.batch;

import static org.assertj.core.api.Assertions.assertThat;

import org.carddemo.cards.api.CardCrossReference;
import org.carddemo.sharedcore.codec.CodePage;
import org.junit.jupiter.api.Test;

/** The record layout CBACT03C displays. Expected values come from the copybook, cited. */
class CBACT03CTest {

    /**
     * CARD-XREF-RECORD of CVACT03Y.cpy:4-8: 16 + 9 + 11 + 14 characters, numbers zero-filled, FILLER X(14)
     * (CVACT03Y.cpy:8) as the record holds it: DISPLAY CARD-XREF-RECORD (CBACT03C.cbl:78, 96) shows the whole group
     * (issue #205; the recording of references/cases/CBACT03C/filler-not-spaces).
     */
    @Test
    void the_record_is_displayed_as_its_50_characters() {
        String line = CBACT03C.cardXrefRecord(new CardCrossReference("0500024453765740", 50, 50),
                CodePage.CP037.encode("FILLER-TEXT-01"));

        assertThat(line).hasSize(50);
        assertThat(line.substring(0, 16)).isEqualTo("0500024453765740");
        assertThat(line.substring(16, 25)).isEqualTo("000000050");
        assertThat(line.substring(25, 36)).isEqualTo("00000000050");
        assertThat(line.substring(36)).isEqualTo("FILLER-TEXT-01");
    }
}
