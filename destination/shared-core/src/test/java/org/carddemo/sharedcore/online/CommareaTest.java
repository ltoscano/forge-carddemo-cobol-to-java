package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.Commarea.Field;
import org.junit.jupiter.api.Test;

/** CARDDEMO-COMMAREA and the commareas programs extend from it; expected values from COCOM01Y.cpy and the programs. */
class CommareaTest {

    @Test
    void carddemo_commarea_has_the_16_fields_of_cocom01y_in_160_bytes() {
        // COCOM01Y.cpy:21-44; COSGN00C.cbl:98-102 RETURN ... LENGTH(LENGTH OF CARDDEMO-COMMAREA)
        assertThat(CardDemoCommarea.LAYOUT.fields()).extracting(Field::name).containsExactly(
                "CDEMO-FROM-TRANID", "CDEMO-FROM-PROGRAM", "CDEMO-TO-TRANID", "CDEMO-TO-PROGRAM", "CDEMO-USER-ID",
                "CDEMO-USER-TYPE", "CDEMO-PGM-CONTEXT", "CDEMO-CUST-ID", "CDEMO-CUST-FNAME", "CDEMO-CUST-MNAME",
                "CDEMO-CUST-LNAME", "CDEMO-ACCT-ID", "CDEMO-ACCT-STATUS", "CDEMO-CARD-NUM", "CDEMO-LAST-MAP",
                "CDEMO-LAST-MAPSET");
        assertThat(CardDemoCommarea.LAYOUT.byteLength()).isEqualTo(160);
    }

    @Test
    void a_new_area_is_low_values_and_initialize_gives_spaces_and_zeros() {
        Commarea c = CardDemoCommarea.newArea();
        assertThat(c.get(CardDemoCommarea.CDEMO_USER_ID)).isEqualTo("\u0000".repeat(8));
        assertThat(c.isNumeric(CardDemoCommarea.CDEMO_ACCT_ID)).isFalse();
        // COCRDUPC.cbl:391-392 INITIALIZE CARDDEMO-COMMAREA: PIC X(08) to spaces, PIC 9(11) to zeros
        c.initialize();
        assertThat(c.get(CardDemoCommarea.CDEMO_USER_ID)).isEqualTo("        ");
        assertThat(c.get(CardDemoCommarea.CDEMO_ACCT_ID)).isEqualTo("00000000000");
        assertThat(c.number(CardDemoCommarea.CDEMO_ACCT_ID)).isEqualByComparingTo("0");
    }

    @Test
    void moves_and_condition_names() {
        Commarea c = CardDemoCommarea.newArea();
        // COSGN00C.cbl:224-228: MOVE WS-TRANID TO CDEMO-FROM-TRANID ... MOVE ZEROS TO CDEMO-PGM-CONTEXT
        c.move(CardDemoCommarea.CDEMO_USER_ID, "ADMIN001X");
        c.move(CardDemoCommarea.CDEMO_USER_TYPE, "A");
        c.setNumber(CardDemoCommarea.CDEMO_PGM_CONTEXT, BigDecimal.ZERO);
        assertThat(c.get(CardDemoCommarea.CDEMO_USER_ID)).isEqualTo("ADMIN001");
        assertThat(c.get(CardDemoCommarea.CDEMO_PGM_CONTEXT)).isEqualTo("0");
        // COCOM01Y.cpy:27 88 CDEMO-USRTYP-ADMIN VALUE 'A'; :30 88 CDEMO-PGM-ENTER VALUE 0
        assertThat(c.is(CardDemoCommarea.CDEMO_USER_TYPE, CardDemoCommarea.CDEMO_USRTYP_ADMIN)).isTrue();
        assertThat(c.is(CardDemoCommarea.CDEMO_PGM_CONTEXT, CardDemoCommarea.CDEMO_PGM_ENTER)).isTrue();
        // a numeric MOVE to PIC 9(11) keeps the low-order digits
        c.setNumber(CardDemoCommarea.CDEMO_ACCT_ID, new BigDecimal("123456789012"));
        assertThat(c.get(CardDemoCommarea.CDEMO_ACCT_ID)).isEqualTo("23456789012");
        assertThatThrownBy(() -> c.move("CDEMO-NOT-A-FIELD", "x")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void receive_overlays_the_fields_received_and_keeps_the_others() {
        Commarea c = CardDemoCommarea.newArea();
        c.move(CardDemoCommarea.CDEMO_LAST_MAP, "COSGN0A");
        c.receive(Map.of(CardDemoCommarea.CDEMO_FROM_PROGRAM, "COMEN01C", "CCUP-OLD-ACCTID", "00000000001"));
        assertThat(c.get(CardDemoCommarea.CDEMO_FROM_PROGRAM)).isEqualTo("COMEN01C");
        assertThat(c.get(CardDemoCommarea.CDEMO_LAST_MAP)).isEqualTo("COSGN0A");
        assertThat(c.asMap()).doesNotContainKey("CCUP-OLD-ACCTID");
    }

    @Test
    void a_program_extends_the_commarea_with_its_own_fields() {
        // COTRN00C.cbl:60-70: COPY COCOM01Y then 05 CDEMO-CT00-INFO, NEXT-PAGE-FLG with VALUE 'N'
        var cotrn00c = CardDemoCommarea.LAYOUT.with(
                Field.alphanumeric("CDEMO-CT00-TRNID-FIRST", 16), Field.alphanumeric("CDEMO-CT00-TRNID-LAST", 16),
                Field.of("CDEMO-CT00-PAGE-NUM", "9(08)", Usage.DISPLAY),
                Field.alphanumeric("CDEMO-CT00-NEXT-PAGE-FLG", 1).withValue("N"),
                Field.alphanumeric("CDEMO-CT00-TRN-SEL-FLG", 1), Field.alphanumeric("CDEMO-CT00-TRN-SELECTED", 16));
        assertThat(cotrn00c.byteLength()).isEqualTo(160 + 58);
        Commarea c = cotrn00c.newArea();
        assertThat(c.get("CDEMO-CT00-NEXT-PAGE-FLG")).isEqualTo("N");
        c.setNumber("CDEMO-CT00-PAGE-NUM", BigDecimal.ONE);
        assertThat(c.get("CDEMO-CT00-PAGE-NUM")).isEqualTo("00000001");

        // COPAUS1C.cbl:110-121: OCCURS 20 TIMES, PIC S9(04) COMP
        var copaus1c = CardDemoCommarea.LAYOUT.with(Field.alphanumeric("CDEMO-CPVD-PAU-SEL-FLG", 1))
                .with(Field.alphanumeric("CDEMO-CPVD-PAUKEY-PREV-PG", 8).occurs(20))
                .with(Field.of("CDEMO-CPVD-PAGE-NUM", "S9(04)", Usage.COMP));
        assertThat(copaus1c.byteLength()).isEqualTo(160 + 1 + 160 + 2);
        Commarea p = copaus1c.newArea();
        p.receive(Map.of("CDEMO-CPVD-PAUKEY-PREV-PG(20)", "ABC", "CDEMO-CPVD-PAGE-NUM", "1"));
        assertThat(p.get("CDEMO-CPVD-PAUKEY-PREV-PG(20)")).isEqualTo("ABC     ");
        assertThat(p.number("CDEMO-CPVD-PAGE-NUM")).isEqualByComparingTo("1");
        p.setNumber("CDEMO-CPVD-PAGE-NUM", new BigDecimal("-3"));
        assertThat(p.get("CDEMO-CPVD-PAGE-NUM")).isEqualTo("-3");
        assertThatThrownBy(() -> CardDemoCommarea.LAYOUT.with(List.of(Field.alphanumeric("CDEMO-USER-ID", 8))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
