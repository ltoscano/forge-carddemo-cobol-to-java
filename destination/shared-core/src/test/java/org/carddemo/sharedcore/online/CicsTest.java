package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.junit.jupiter.api.Test;

/** EIBRESP numbers and forced answers. The source tests WS-RESP-CD against 0 and 13 (COSGN00C.cbl:221-252). */
class CicsTest {

    @Test
    void the_numbers_the_sources_test() {
        // COSGN00C.cbl:222 WHEN 0 (NORMAL), :247 WHEN 13 (NOTFND)
        assertThat(Dfhresp.of("NORMAL")).contains(0);
        assertThat(Dfhresp.of("DFHRESP(NOTFND)")).contains(13);
        assertThat(Cics.resp(FileCondition.NOT_FOUND)).isEqualTo(13);
        assertThat(Cics.resp(FileCondition.NORMAL)).isEqualTo(0);
        assertThat(Cics.resp(FileCondition.END_OF_FILE)).isEqualTo(Dfhresp.ENDFILE);
        assertThat(Dfhresp.of("NOSUCHCONDITION")).isEmpty();
    }

    @Test
    void a_forced_answer_by_name_or_number() {
        assertThat(Cics.resp(new Forced("NOTFND", Map.of()))).isEqualTo(13);
        assertThat(Cics.resp(new Forced("+13", Map.of()))).isEqualTo(13);
        assertThat(Cics.resp(new Forced("mapfail", Map.of()))).isEqualTo(36);
        assertThatThrownBy(() -> Cics.resp(new Forced("ABEND", Map.of()))).isInstanceOf(IllegalArgumentException.class);
        assertThat(Cics.resp2(Optional.of(new Forced("IOERR", Map.of("RESP2", "110"))))).isEqualTo(110);
        assertThat(Cics.resp2(Optional.empty())).isZero();
    }

    @Test
    void the_area_a_forced_receive_gives_back() {
        // the harness passes an object detail as its JSON text (ScenarioHarness.strings)
        Forced f = new Forced("MAPFAIL", Map.of("COSGN0AI", "{\"USERIDI\":\"admin001\",\"PASSWDI\":null,\"N\":1}"));
        Map<String, String> area = Cics.area(Optional.of(f), "COSGN0AI");
        assertThat(area).containsEntry("USERIDI", "admin001").containsEntry("N", "1").containsKey("PASSWDI");
        assertThat(area.get("PASSWDI")).isNull();
        assertThat(Cics.area(Optional.of(f), "fields")).isEmpty();
    }

    @Test
    void the_region_identity_has_the_lengths_of_assign() {
        // COSGN00C.cbl:196-202: APPLIDO is 8 characters, SYSID is 4 (COSGN00.CPY SYSIDO PIC X(8))
        assertThat(Cics.APPLID).hasSize(8);
        assertThat(Cics.SYSID).hasSize(4);
    }
}
