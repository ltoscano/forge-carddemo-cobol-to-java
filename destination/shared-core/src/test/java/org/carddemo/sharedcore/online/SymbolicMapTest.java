package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;
import org.carddemo.sharedcore.online.SymbolicMap.Attribute;
import org.carddemo.sharedcore.online.SymbolicMaps.MapField;
import org.carddemo.sharedcore.program.Reply;
import org.junit.jupiter.api.Test;

/** The symbolic map of COSGN0A as COSGN00C uses it; expected values from COSGN00.CPY, COSGN00.bms and COSGN00C.cbl. */
class SymbolicMapTest {

    @Test
    void the_layout_is_the_copybook() {
        // legacy/app/cpy-bms/COSGN00.CPY:17-152: TRNNAMEI X(4) ... ERRMSGI X(78)
        assertThat(SymbolicMaps.layout("COSGN0A").fields()).extracting(MapField::name).containsExactly(
                "TRNNAME", "TITLE01", "CURDATE", "PGMNAME", "TITLE02", "CURTIME", "APPLID", "SYSID", "USERID", "PASSWD", "ERRMSG");
        assertThat(SymbolicMaps.layout("COSGN0A").fields()).extracting(MapField::length)
                .containsExactly(4, 40, 8, 8, 40, 9, 8, 8, 8, 8, 78);
        // legacy/app/bms/COSGN00.bms:19 CTRL=(ALARM,FREEKB); COTRTUP has no CTRL
        assertThat(SymbolicMaps.layout("COSGN0A").ctrl()).containsExactlyInAnyOrder("ALARM", "FREEKB");
        assertThat(SymbolicMaps.layout("CTRTUPA").ctrl()).isEmpty();
        assertThat(SymbolicMaps.all()).hasSize(21);
        assertThatThrownBy(() -> SymbolicMap.of("NOMAP")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void send_map_carries_fields_cursor_and_the_ctrl_of_the_map_set() {
        SymbolicMap m = SymbolicMap.of("COSGN0A");
        // COSGN00C.cbl:79-81: MOVE LOW-VALUES TO COSGN0AO, MOVE -1 TO USERIDL; :150-156 SEND ... ERASE CURSOR
        m.lowValues();
        m.setLength("USERID", -1);
        m.move("ERRMSG", "Please enter User ID ...");
        Reply.Screen s = m.send("ERASE", "CURSOR");
        assertThat(s.mapset()).isEqualTo("COSGN00");
        assertThat(s.map()).isEqualTo("COSGN0A");
        assertThat(s.cursor()).contains("USERID");
        assertThat(s.options()).containsExactlyInAnyOrder("ERASE", "CURSOR", "ALARM", "FREEKB");
        assertThat(s.fields().get("ERRMSG")).hasSize(78).startsWith("Please enter User ID ...");
        assertThat(s.fields().get("PASSWD")).isEqualTo("\u0000".repeat(8));
        // with CURSOR and no L = -1, and without CURSOR: the field with IC (COSGN00.bms:156 USERID ... IC)
        SymbolicMap n = SymbolicMap.of("COSGN0A");
        n.setLength("PASSWD", -1);
        assertThat(n.send("ERASE", "CURSOR").cursor()).contains("PASSWD");
        assertThat(n.send("ERASE").cursor()).contains("USERID");
    }

    @Test
    void receive_pads_with_blanks_and_sets_low_values_on_fields_not_sent() {
        SymbolicMap m = SymbolicMap.of("COSGN0A");
        m.move("PASSWD", "OLD");
        m.receive(Map.of("USERID", "admin"));
        assertThat(m.get("USERID")).isEqualTo("admin   ");
        assertThat(m.length("USERID")).isEqualTo(5);
        assertThat(m.get("PASSWD")).isEqualTo("\u0000".repeat(8));
        assertThat(m.length("PASSWD")).isZero();
        // a forced RECEIVE states the area after it, by field, with or without the suffix I
        m.setInput(Map.of("PASSWDI", "secret"));
        assertThat(m.get("PASSWD")).isEqualTo("secret  ");
        assertThatThrownBy(() -> m.setInput(Map.of("NOFIELDI", "x"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void assign_sysid_writes_four_of_the_eight_characters() {
        // COSGN00C.cbl:200-202 ASSIGN SYSID(SYSIDO OF COSGN0AO); SYSIDO is X(8), SYSID is 4 characters
        SymbolicMap m = SymbolicMap.of("COSGN0A");
        m.overlay("SYSID", Cics.SYSID);
        assertThat(m.get("SYSID")).isEqualTo(Cics.SYSID + "\u0000".repeat(4));
    }

    @Test
    void picout_fields_take_a_numeric_edited_move_and_attributes_are_kept() {
        // legacy/app/cpy-bms/COACTVW.CPY:302 ACRDLIMO PIC +ZZZ,ZZZ,ZZZ.99
        SymbolicMap m = SymbolicMap.of("CACTVWA");
        m.moveEdited("ACRDLIM", new BigDecimal("1234.50"));
        assertThat(m.get("ACRDLIM")).isEqualTo("+      1,234.50");
        assertThatThrownBy(() -> m.moveEdited("ACCTSID", BigDecimal.ONE)).isInstanceOf(IllegalArgumentException.class);
        m.setAttribute("ACCTSID", Attribute.C, Dfhbmsca.DFHRED);
        assertThat(m.attribute("ACCTSID", Attribute.C)).isEqualTo(Dfhbmsca.DFHRED);
        assertThat(m.attribute("ACCTSID", Attribute.A)).isEqualTo("\u0000");
    }
}
