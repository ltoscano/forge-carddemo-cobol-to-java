package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Aid;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.junit.jupiter.api.Test;

/**
 * {@link CcWorkArea}, {@link AbendData}, {@link AbendRoutine} and {@link SymbolicMap#csSetAty}: expected values come from
 * the copybooks and the paragraphs they translate, cited. The first nine tests are those the pathfinder COCRDSLC wrote
 * (PathfinderPiecesTest of issue #4), moved with the pieces by issue #85.
 */
class AbendAndKeysTest {

    private static Task.Stimulus key(Aid aid) {
        return new Task.KeyPressed(aid, Optional.of("CCRDSLA"), Map.of());
    }

    @Test
    void store_pfkey_maps_keys_as_csstrpfy_does() {
        CcWorkArea a = new CcWorkArea();
        a.initialize();
        a.storePfKey(key(Aid.ENTER));
        assertThat(a.ccardAid).isEqualTo("ENTER");            // CSSTRPFY.cpy:22-23
        a.storePfKey(key(Aid.PA1));
        assertThat(a.ccardAid).isEqualTo("PA1  ");            // :26-27, CVCRD01Y.cpy:6
        a.storePfKey(key(Aid.PF3));
        assertThat(a.ccardAidIs(CcWorkArea.CCARD_AID_PFK03)).isTrue();   // :34-35
        a.storePfKey(key(Aid.PF12));
        assertThat(a.ccardAid).isEqualTo("PFK12");            // :52-53
        a.storePfKey(key(Aid.PF15));
        assertThat(a.ccardAid).isEqualTo("PFK03");            // :58-59: PF15 sets PFK03
        a.storePfKey(key(Aid.PF24));
        assertThat(a.ccardAid).isEqualTo("PFK12");            // :76-77
    }

    @Test
    void a_key_without_a_when_and_a_task_without_a_key_leave_ccard_aid_as_it_was() {
        CcWorkArea a = new CcWorkArea();
        a.initialize();
        a.storePfKey(key(Aid.PA3));                            // no WHEN DFHPA3 in CSSTRPFY.cpy:21-78
        assertThat(a.ccardAid).isEqualTo("     ");
        a.storePfKey(new Task.Called());
        assertThat(a.ccardAid).isEqualTo("     ");
    }

    @Test
    void a_new_work_area_and_an_initialized_one() {
        CcWorkArea a = new CcWorkArea();
        assertThat(a.ccAcctId).isEqualTo(Text.spaces(11));    // VALUE SPACES, CVCRD01Y.cpy:34-35
        assertThat(Text.isLowValues(a.ccardAid)).isTrue();     // no VALUE, CVCRD01Y.cpy:3
        a.initialize();
        assertThat(a.ccardAid).isEqualTo(Text.spaces(5));
        assertThat(a.ccardErrorMsg).isEqualTo(Text.spaces(75));
    }

    @Test
    void the_numeric_views_of_cc_acct_id() {
        CcWorkArea a = new CcWorkArea();
        a.ccAcctId = "00000000000";
        assertThat(a.ccAcctIdNEqualsZeros()).isTrue();
        assertThat(a.ccAcctIdIsNumeric()).isTrue();
        a.ccAcctId = "12345      ";
        assertThat(a.ccAcctIdNEqualsZeros()).isFalse();
        assertThat(a.ccAcctIdIsNumeric()).isFalse();
        a.ccAcctId = Text.lowValues(11);
        assertThat(a.ccAcctIdIsNumeric()).isFalse();
        a.moveToCcCardNumN("4000000000000001");
        assertThat(a.ccCardNum).isEqualTo("4000000000000001");
        assertThat(a.ccCardNumIsNumeric()).isTrue();
    }

    @Test
    void abend_data_is_134_characters_of_spaces_until_moved() {
        AbendData d = new AbendData();
        assertThat(AbendData.LENGTH).isEqualTo(134);           // 4 + 8 + 50 + 72, CSMSG02Y.cpy:22-29
        assertThat(d.asText()).isEqualTo(Text.spaces(134));
        d.moveAbendCode("0001");
        d.moveAbendCulprit("COCRDSLC");
        assertThat(d.asText()).startsWith("0001COCRDSLC ");
    }

    @Test
    void the_routine_sends_abend_data_after_what_was_sent_and_abends_9999() {
        AbendData d = new AbendData();
        Reply.Text earlier = new Reply.Text("earlier", Set.of());
        Abend a = AbendRoutine.run(d, "COCRDSLC", AbendRoutine.Form.SEND, Responses.NONE, List.of(earlier));
        assertThat(a.code()).isEqualTo("9999");                // COCRDSLC.cbl:875-877
        Reply before = a.before().orElseThrow();
        assertThat(before.transfer()).isEmpty();
        assertThat(before.sends()).hasSize(2);
        assertThat(before.sends().get(0)).isEqualTo(earlier);
        // ABEND-MSG holds SPACES (VALUE SPACES), not LOW-VALUES: the default text is not moved (:859-861)
        assertThat(before.lastText().orElseThrow().text())
                .isEqualTo(Text.spaces(4) + "COCRDSLC" + Text.spaces(50) + Text.spaces(72));
        assertThat(before.lastText().orElseThrow().options()).isEmpty();   // no ERASE on this SEND (:865-869)
    }

    @Test
    void abend_msg_at_low_values_gets_the_default_text_and_erase_is_passed_on() {
        AbendData d = new AbendData();
        d.abendMsg = Text.lowValues(72);
        Abend a = AbendRoutine.run(d, "COCRDUPC", AbendRoutine.Form.SEND_ERASE, Responses.NONE, List.of());   // COCRDUPC.cbl:1533-1544
        Reply.Text sent = a.before().orElseThrow().lastText().orElseThrow();
        assertThat(sent.text()).endsWith(Text.move("UNEXPECTED ABEND OCCURRED.", 72));
        assertThat(sent.options()).containsExactly("ERASE");
    }

    @Test
    void a_forced_failure_of_the_nohandle_send_is_not_performed_and_the_task_still_abends() {
        Responses failSend = (c, r) -> c.equals("SEND") ? Optional.of(new Responses.Forced("IOERR", Map.of())) : Optional.empty();
        Abend a = AbendRoutine.run(new AbendData(), "COCRDSLC", AbendRoutine.Form.SEND, failSend, List.of());
        assertThat(a.code()).isEqualTo("9999");
        assertThat(a.before().orElseThrow().sends()).isEmpty();
    }

    @Test
    void a_forced_abend_at_a_command_raises_and_any_other_answer_is_returned() {
        Responses abend = (c, r) -> Optional.of(new Responses.Forced("ABEND", Map.of()));
        assertThatThrownBy(() -> AbendRoutine.at(abend, "RECEIVE", "CCRDSLA"))
                .isInstanceOf(AbendRoutine.Raised.class);
        Responses notfnd = (c, r) -> Optional.of(new Responses.Forced("NOTFND", Map.of()));
        assertThat(AbendRoutine.at(notfnd, "READ", "CARDDAT ")).map(Responses.Forced::response).contains("NOTFND");
        assertThat(AbendRoutine.at(Responses.NONE, "READ", "CARDDAT ")).isEmpty();
    }

    @Test
    void every_pf_key_sets_the_88_level_of_its_number_modulo_12() {
        CcWorkArea a = new CcWorkArea();
        String[] pfk = {CcWorkArea.CCARD_AID_PFK01, CcWorkArea.CCARD_AID_PFK02, CcWorkArea.CCARD_AID_PFK03,
            CcWorkArea.CCARD_AID_PFK04, CcWorkArea.CCARD_AID_PFK05, CcWorkArea.CCARD_AID_PFK06, CcWorkArea.CCARD_AID_PFK07,
            CcWorkArea.CCARD_AID_PFK08, CcWorkArea.CCARD_AID_PFK09, CcWorkArea.CCARD_AID_PFK10, CcWorkArea.CCARD_AID_PFK11,
            CcWorkArea.CCARD_AID_PFK12};
        for (int n = 1; n <= 24; n++) {
            a.storePfKey(key(Aid.valueOf("PF" + n)));
            // CSSTRPFY.cpy:30-77: DFHPFn and DFHPF(n+12) both set CCARD-AID-PFKnn; values of CVCRD01Y.cpy:8-19
            assertThat(a.ccardAidIs(pfk[(n - 1) % 12])).as("PF%d", n).isTrue();
            assertThat(a.ccardAid).isEqualTo(String.format("PFK%02d", (n - 1) % 12 + 1));
        }
        a.storePfKey(key(Aid.CLEAR));
        assertThat(a.ccardAidIs(CcWorkArea.CCARD_AID_CLEAR)).isTrue();   // CSSTRPFY.cpy:24-25
        a.storePfKey(key(Aid.PA2));
        assertThat(a.ccardAid).isEqualTo("PA2  ");                       // :28-29, CVCRD01Y.cpy:7
    }

    @Test
    void the_form_of_cotrtupc_moves_9999_to_abend_code_before_the_send_and_abends_with_it() {
        // COTRTUPC.cbl:1681-1697: MOVE '9999' TO ABEND-CODE, SEND ... ERASE, ABEND ABCODE(ABEND-CODE)
        AbendData d = new AbendData();
        d.moveAbendCode("0001");
        Abend a = AbendRoutine.run(d, "COTRTUPC", AbendRoutine.Form.MOVE_CODE_SEND_ERASE, Responses.NONE, List.of());
        assertThat(a.code()).isEqualTo("9999");
        Reply.Text sent = a.before().orElseThrow().lastText().orElseThrow();
        assertThat(sent.text()).startsWith("9999COTRTUPC");
        assertThat(sent.options()).containsExactly("ERASE");
        // the other forms leave ABEND-CODE as the program set it (COACTUPC.cbl:4203-4224, no MOVE to ABEND-CODE)
        AbendData e = new AbendData();
        e.moveAbendCode("0001");
        Abend b = AbendRoutine.run(e, "COACTUPC", AbendRoutine.Form.SEND_ERASE, Responses.NONE, List.of());
        assertThat(b.code()).isEqualTo("9999");
        assertThat(b.before().orElseThrow().lastText().orElseThrow().text()).startsWith("0001COACTUPC");
    }

    @Test
    void cssetaty_turns_a_field_in_error_red_at_reenter_and_marks_a_blank_one() {
        // CSSETATY.cpy:18-27 as COPY'd at COACTUPC.cbl:3208-3211 (ACCT-STATUS, ACSTTUS, CACTUPA)
        SymbolicMap m = SymbolicMap.of("CACTUPA");
        m.move("ACSTTUS", "X");
        m.csSetAty("ACSTTUS", true, false, false);            // not reentered: nothing (:20)
        assertThat(m.attribute("ACSTTUS", SymbolicMap.Attribute.C)).isEqualTo(Text.lowValues(1));
        m.csSetAty("ACSTTUS", false, false, true);            // neither NOT-OK nor BLANK: nothing (:18-19)
        assertThat(m.attribute("ACSTTUS", SymbolicMap.Attribute.C)).isEqualTo(Text.lowValues(1));
        m.csSetAty("ACSTTUS", true, false, true);             // NOT-OK at reenter: red, value kept (:21-22)
        assertThat(m.attribute("ACSTTUS", SymbolicMap.Attribute.C)).isEqualTo(Dfhbmsca.DFHRED);
        assertThat(m.get("ACSTTUS")).isEqualTo("X");
        // COTRTUPC.cbl:1358-1361 (DESCRIPTION, TRTYDSC, CTRTUPA): BLANK at reenter: red and '*' (:23-26)
        SymbolicMap t = SymbolicMap.of("CTRTUPA");
        t.csSetAty("TRTYDSC", false, true, true);
        assertThat(t.attribute("TRTYDSC", SymbolicMap.Attribute.C)).isEqualTo(Dfhbmsca.DFHRED);
        assertThat(t.get("TRTYDSC")).isEqualTo(Text.move("*", 50));
        assertThatThrownBy(() -> t.csSetAty("NOSUCH", true, true, true)).isInstanceOf(IllegalArgumentException.class);
    }
}
