package org.carddemo.authorizations.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Map;
import org.carddemo.authorizations.data.Dbpautp0.Segment;
import org.carddemo.sharedcore.batch.RecordLayout.Element;
import org.carddemo.sharedcore.codec.CodePage;
import org.junit.jupiter.api.Test;

/**
 * The area a forced NORMAL answer to a LINK states (decision PS1R1): {@code detail.commarea} read by field, and a field
 * that holds a segment set over the bytes the caller passed. The detail is the one of COPAUS1C's scenario
 * {@code pf5-report-fraud-commits-returned-record} ({@code tests/scenarios/COPAUS1C/scenarios.json}), as the harness
 * passes it (an object as its JSON text).
 */
class ForcedIoAreaTest {

    private static final String DETAIL = "{\"WS-FRD-UPDATE-STATUS\":\"S\",\"WS-FRAUD-AUTH-RECORD\":{"
            + "\"PA-AUTHORIZATION-KEY\":{\"hex\":\"07766C000123456C\"},\"PA-AUTH-ORIG-DATE\":\"220609\",\"PA-AUTH-ORIG-TIME\":\"123456\","
            + "\"PA-CARD-NUM\":\"4111111111111111\",\"PA-AUTH-RESP-CODE\":\"05\",\"PA-AUTH-RESP-REASON\":\"4300\",\"PA-APPROVED-AMT\":\"+0000000042.75\","
            + "\"PA-MERCHANT-NAME\":\"ABCDEFGHIJKLMNOPQRSTUV\",\"PA-AUTH-FRAUD\":\"F\",\"PA-FRAUD-RPT-DATE\":\"20220610\",\"FILLER\":\"ABCDEFGHIJKLMNOPQ\"}}";

    private static String text(byte[] area, String field) {
        Element e = element(field);
        return CodePage.CP037.decode(Arrays.copyOfRange(area, e.offset(), e.offset() + e.length()));
    }

    private static Element element(String field) {
        return Segment.PAUTDTL1.table().layout().elements().stream().filter(x -> x.name().equals(field)).findFirst().orElseThrow();
    }

    @Test
    void the_fields_named_are_set_over_the_area_passed_and_the_others_keep_their_bytes() {
        Map<String, Object> area = ForcedIoArea.linkArea(Map.of("commarea", DETAIL));
        assertThat(area).containsEntry("WS-FRD-UPDATE-STATUS", "S").containsKey("WS-FRAUD-AUTH-RECORD");
        // what the caller passed: the record it read, with a value in a field the detail does not name
        byte[] passed = ForcedIoArea.initialized(Segment.PAUTDTL1);
        Element type = element("PA-AUTH-TYPE");
        System.arraycopy(CodePage.CP037.encode("AUTH"), 0, passed, type.offset(), 4);
        byte[] got = ForcedIoArea.overSegment(Segment.PAUTDTL1, area.get("WS-FRAUD-AUTH-RECORD"), passed);
        assertThat(HexFormat.of().withUpperCase().formatHex(Arrays.copyOf(got, 8))).as("the key, in hex").isEqualTo("07766C000123456C");
        assertThat(text(got, "PA-AUTH-FRAUD")).isEqualTo("F");
        assertThat(text(got, "PA-FRAUD-RPT-DATE")).isEqualTo("20220610");
        assertThat(text(got, "PA-MERCHANT-NAME")).isEqualTo("ABCDEFGHIJKLMNOPQRSTUV");
        assertThat(text(got, "FILLER")).as("the one FILLER of CIPAUDTY").isEqualTo("ABCDEFGHIJKLMNOPQ");
        Element amt = element("PA-APPROVED-AMT");
        assertThat(HexFormat.of().withUpperCase().formatHex(Arrays.copyOfRange(got, amt.offset(), amt.offset() + amt.length())))
                .as("S9(10)V99 COMP-3 +42.75").isEqualTo("0000000004275C");
        assertThat(text(got, "PA-AUTH-TYPE")).as("not named: as passed").isEqualTo("AUTH");
        assertThat(passed).as("the area passed is not changed in place").isNotEqualTo(got);
    }

    @Test
    void no_area_named_and_areas_of_another_length() {
        assertThat(ForcedIoArea.linkArea(Map.of())).isEmpty();
        assertThatThrownBy(() -> ForcedIoArea.overSegment(Segment.PAUTDTL1, Map.of(), new byte[199]))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("200 bytes");
        assertThatThrownBy(() -> ForcedIoArea.overSegment(Segment.PAUTDTL1, Map.of("PA-NO-SUCH-FIELD", "X"), ForcedIoArea.initialized(Segment.PAUTDTL1)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("PA-NO-SUCH-FIELD");
    }
}
