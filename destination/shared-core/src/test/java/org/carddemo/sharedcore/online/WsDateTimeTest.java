package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** WS-DATE-TIME of CSDAT01Y.cpy, filled as POPULATE-HEADER-INFO does (COSGN00C.cbl:177-194). */
class WsDateTimeTest {

    @Test
    void header_date_and_time_as_cosgn00c_builds_them() {
        WsDateTime d = new WsDateTime();
        // CSDAT01Y.cpy:30-41: the FILLERs hold '/' and ':' before anything is moved
        assertThat(d.get("WS-CURDATE-MM-DD-YY")).isEqualTo("\u0000\u0000/\u0000\u0000/\u0000\u0000");
        d.moveCurrentDate(Clock.fixed(Instant.parse("2026-03-04T05:06:07.890Z"), ZoneOffset.UTC));
        assertThat(d.get("WS-CURDATE-DATA")).isEqualTo("2026030405060789");
        assertThat(d.get("WS-CURDATE-N")).isEqualTo("20260304");
        d.move("WS-CURDATE-MM", d.get("WS-CURDATE-MONTH"));
        d.move("WS-CURDATE-DD", d.get("WS-CURDATE-DAY"));
        d.move("WS-CURDATE-YY", d.get("WS-CURDATE-YEAR").substring(2, 4));
        d.move("WS-CURTIME-HH", d.get("WS-CURTIME-HOURS"));
        d.move("WS-CURTIME-MM", d.get("WS-CURTIME-MINUTE"));
        d.move("WS-CURTIME-SS", d.get("WS-CURTIME-SECOND"));
        assertThat(d.get("WS-CURDATE-MM-DD-YY")).isEqualTo("03/04/26");
        assertThat(d.get("WS-CURTIME-HH-MM-SS")).isEqualTo("05:06:07");
        // a MOVE to PIC 9(02) keeps the low-order digits
        d.move("WS-CURDATE-YY", "2026");
        assertThat(d.get("WS-CURDATE-YY")).isEqualTo("26");
    }
}
