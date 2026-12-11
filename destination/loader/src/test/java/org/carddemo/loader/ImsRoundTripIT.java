package org.carddemo.loader;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Column;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The IMS database DBPAUTP0 in its segment tables (migration V6), against the real database (unit
 * loader-ims-database, decisions S2, D13, I2, I16).
 *
 * <p>Oracle: the legacy file {@value ImsDatabaseLoader#SAMPLE} (the unload of DBPAUTP0, written by
 * {@code jcl/DBPAUTP0.jcl}), read-only under $LEGACY_DIR. Every expected value below was read by hand from that file
 * and is written with its offset in the file (0-based) and its bytes; each test first checks that the file holds those
 * bytes there, then that the table holds the value: a loader that stores opaque bytes has no value to show, and a
 * reader and a writer wrong in the same way still fail on the value. The layouts are the segment copybooks as
 * {@code data/layouts.json} reads them (mounted at $METHOD_DATA_DIR).
 */
@SpringBootTest
@Testcontainers
class ImsRoundTripIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(ServiceImages.postgres());

    static final HexFormat HEX = HexFormat.of().withUpperCase();
    static final TableMap SEGMENTS = ImsDatabaseLoader.segmentMap();

    @Autowired
    JdbcTemplate jdbc;

    ImsDatabaseLoader ims;
    byte[] oracle;

    static Path legacy() {
        String dir = System.getenv("LEGACY_DIR");
        assertThat(dir).as("LEGACY_DIR (set by the test service of compose.yaml)").isNotBlank();
        return Path.of(dir);
    }

    @BeforeEach
    void emptyThenLoad() throws Exception {
        jdbc.execute("TRUNCATE authorizations.pautsum0, authorizations.pautdtl1, authorizations.dbpautp0_unload_control");
        ims = new ImsDatabaseLoader(jdbc, SEGMENTS);
        oracle = Files.readAllBytes(legacy().resolve(ImsDatabaseLoader.SAMPLE));
    }

    /** The file holds these bytes at this offset: the expected value next to it was read from there. */
    void fileHolds(int offset, String hex) {
        byte[] b = HEX.parseHex(hex);
        assertThat(HEX.formatHex(oracle, offset, offset + b.length)).as("oracle bytes at offset " + offset).isEqualTo(hex);
    }

    Map<String, Object> rootRow(String accntidHex) {
        return jdbc.queryForMap("SELECT * FROM authorizations.pautsum0 WHERE accntid = decode(?, 'hex')", accntidHex);
    }

    // ------------------------------------------------------------------------------------------- the whole file

    @Test
    void load_then_unload_gives_the_file_back_byte_for_byte() throws Exception {
        ImsDatabaseLoader.Loaded loaded = ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImsDatabaseLoader.Loaded unloaded = ims.unload(out);

        // 22 records with segment code X'01' and 202 with X'02' in the file (counted with the command in the pull
        // request); the statistics trailer at offset 51648 holds X'00000016' (22) at 51668 and X'000000CA' (202) at 51680.
        fileHolds(51668, "00000016");
        fileHolds(51680, "000000CA");
        assertThat(loaded).isEqualTo(new ImsDatabaseLoader.Loaded(22, 202));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM authorizations.pautsum0", Long.class)).isEqualTo(22);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM authorizations.pautdtl1", Long.class)).isEqualTo(202);
        assertThat(unloaded).isEqualTo(loaded);
        assertThat(out.size()).isEqualTo(51736); // the size of the file
        assertThat(HEX.formatHex(out.toByteArray())).isEqualTo(HEX.formatHex(oracle));
    }

    /** {@code loader load} and {@code loader unload DBPAUTP0 <file>}, the commands of the loader service. */
    @Test
    void the_commands_load_then_unload_the_database(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("DBPAUTP0.unload");
        LoaderApplication.run(new DefaultApplicationArguments("load"), new TableRecords(jdbc), TableMap.fromResource(),
                new Db2InsertCards(jdbc), ims);
        LoaderApplication.run(new DefaultApplicationArguments("load"), new TableRecords(jdbc), TableMap.fromResource(),
                new Db2InsertCards(jdbc), ims); // a second load leaves the database as it is
        LoaderApplication.run(new DefaultApplicationArguments("unload", "DBPAUTP0", file.toString()), new TableRecords(jdbc),
                TableMap.fromResource(), new Db2InsertCards(jdbc), ims);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM authorizations.pautsum0", Long.class)).isEqualTo(22);
        assertThat(HEX.formatHex(Files.readAllBytes(file))).isEqualTo(HEX.formatHex(oracle));
    }

    // ------------------------------------------------------------------------------- the first root, field by field

    /** First segment record: file offset 88 (record descriptor X'008C0000', 140 bytes); the segment starts at 127. */
    @Test
    void the_first_root_field_by_field() throws Exception {
        ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        fileHolds(88, "008C0000" + "01");                           // record of 140 bytes, segment code 1
        fileHolds(98, "D7C1E4E3E2E4D4F0");                          // segment name PAUTSUM0
        Map<String, Object> r = rootRow("00000000001C");

        fileHolds(127, "00000000001C");                             // PA-ACCT-ID   S9(11) COMP-3
        assertThat(r.get("pa_acct_id")).isEqualTo(new BigDecimal("1"));
        fileHolds(133, "F0F0F0F0F0F0F0F0F1");                       // PA-CUST-ID   9(09)
        assertThat(r.get("pa_cust_id")).isEqualTo(new BigDecimal("1"));
        fileHolds(142, "40");                                       // PA-AUTH-STATUS X(01)
        assertThat(r.get("pa_auth_status")).isEqualTo(" ");
        fileHolds(143, "4040404040404040F0F0");                     // PA-ACCOUNT-STATUS X(02) OCCURS 5
        assertThat(List.of(r.get("pa_account_status_1"), r.get("pa_account_status_2"), r.get("pa_account_status_3"),
                r.get("pa_account_status_4"), r.get("pa_account_status_5"))).containsExactly("  ", "  ", "  ", "  ", "00");
        fileHolds(153, "00000202200C");                             // PA-CREDIT-LIMIT S9(09)V99 COMP-3
        assertThat(r.get("pa_credit_limit")).isEqualTo(new BigDecimal("2022.00"));
        fileHolds(159, "00000102000C");                             // PA-CASH-LIMIT
        assertThat(r.get("pa_cash_limit")).isEqualTo(new BigDecimal("1020.00"));
        fileHolds(165, "00000000944C");                             // PA-CREDIT-BALANCE
        assertThat(r.get("pa_credit_balance")).isEqualTo(new BigDecimal("9.44"));
        fileHolds(171, "00000000000C");                             // PA-CASH-BALANCE
        assertThat(r.get("pa_cash_balance")).isEqualTo(new BigDecimal("0.00"));
        fileHolds(177, "0006");                                     // PA-APPROVED-AUTH-CNT S9(04) COMP
        assertThat(r.get("pa_approved_auth_cnt")).isEqualTo(new BigDecimal("6"));
        fileHolds(179, "0000");                                     // PA-DECLINED-AUTH-CNT
        assertThat(r.get("pa_declined_auth_cnt")).isEqualTo(new BigDecimal("0"));
        fileHolds(181, "00000000944C");                             // PA-APPROVED-AUTH-AMT
        assertThat(r.get("pa_approved_auth_amt")).isEqualTo(new BigDecimal("9.44"));
        fileHolds(187, "00000000000C");                             // PA-DECLINED-AUTH-AMT
        assertThat(r.get("pa_declined_auth_amt")).isEqualTo(new BigDecimal("0.00"));
        String filler = "40".repeat(20) + "C2D6D4D4" + "40".repeat(10); // FILLER X(34): "BOMM" among spaces
        fileHolds(193, filler);
        assertThat(HEX.formatHex((byte[]) r.get("filler_bytes"))).isEqualTo(filler);
        assertThat((byte[]) r.get("raw_numeric_bytes")).isEmpty(); // every numeric field holds a value
        // the bytes of the record around the segment: 92 to 126 (35) and 227 (1)
        assertThat(HEX.formatHex((byte[]) r.get("unload_bytes")))
                .isEqualTo(HEX.formatHex(oracle, 92, 127) + HEX.formatHex(oracle, 227, 228));
        fileHolds(92, "018000230064");                              // segment code 1, X'80', X'0023', length 100
    }

    // --------------------------------------------------------------------------------- the children of the first root

    /** The six segments after the first root (offsets 228 to 1428, 240 bytes each), in the order of the file. */
    @Test
    void the_children_of_the_first_root() throws Exception {
        ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        String[][] keys = { // offset of the record, PAUT9CTS (PA-AUTH-DATE-9C S9(5) COMP-3, PA-AUTH-TIME-9C S9(9) COMP-3)
            {"228", "76699C", "998747444C"}, {"468", "76699C", "998748388C"}, {"708", "76700C", "769089115C"},
            {"948", "76700C", "769090347C"}, {"1188", "76700C", "769091469C"}, {"1428", "76700C", "837391279C"}};
        List<String> expected = new ArrayList<>();
        for (String[] k : keys) {
            int at = Integer.parseInt(k[0]);
            fileHolds(at, "00F0000002");                            // record of 240 bytes, segment code 2
            fileHolds(at + 39, k[1] + k[2]);
            expected.add(k[1] + k[2] + " " + Long.parseLong(k[1].substring(0, 5)) + " " + Long.parseLong(k[2].substring(0, 9)));
        }
        fileHolds(1668 + 4, "01");                                  // then the next root
        List<String> children = jdbc.query("SELECT encode(paut9cts, 'hex'), pa_auth_date_9c, pa_auth_time_9c "
                + "FROM authorizations.pautdtl1 WHERE accntid = decode('00000000001C', 'hex')",
                (rs, i) -> rs.getString(1).toUpperCase() + " " + rs.getBigDecimal(2).toPlainString() + " " + rs.getBigDecimal(3).toPlainString());
        assertThat(children).containsExactlyInAnyOrderElementsOf(expected);
    }

    /** The first child of the first root: record at offset 228, the segment starts at 267. */
    @Test
    void the_first_child_field_by_field() throws Exception {
        ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        fileHolds(238, "D7C1E4E3C4E3D3F1");                         // segment name PAUTDTL1
        Map<String, Object> c = jdbc.queryForMap("SELECT * FROM authorizations.pautdtl1 "
                + "WHERE accntid = decode('00000000001C', 'hex') AND paut9cts = decode('76699C998747444C', 'hex')");
        Object[][] fields = { // offset, bytes, column, value
            {267, "76699C", "pa_auth_date_9c", new BigDecimal("76699")},
            {270, "998747444C", "pa_auth_time_9c", new BigDecimal("998747444")},
            {275, "F2F3F1F0F2F7", "pa_auth_orig_date", "231027"},
            {281, "F0F4F1F2F5F2", "pa_auth_orig_time", "041252"},
            {287, "F9F6F8F0F2F9F4F1F5F4F6F0F3F6F9F7", "pa_card_num", "9680294154603697"},
            {303, "F0F1F0F0", "pa_auth_type", "0100"},
            {307, "F1F1F2F2", "pa_card_expiry_date", "1122"},
            {311, "F1F2F3F44040", "pa_message_type", "1234  "},
            {317, "F1F0F2F0F3F0", "pa_message_source", "102030"},
            {323, "F0F4F1F2F5F2", "pa_auth_id_code", "041252"},
            {329, "F0F0", "pa_auth_resp_code", "00"},
            {331, "F0F0F0F0", "pa_auth_resp_reason", "0000"},
            {335, "F0F0F0F0F0F0", "pa_processing_code", new BigDecimal("0")},
            {341, "0000000000124C", "pa_transaction_amt", new BigDecimal("1.24")},
            {348, "0000000000124C", "pa_approved_amt", new BigDecimal("1.24")},
            {355, "F5F4F4F2", "pa_merchant_catagory_code", "5442"},
            {359, "E4E2C1", "pa_acqr_country_code", "USA"},
            {362, "F0F0", "pa_pos_entry_mode", new BigDecimal("0")},
            {364, "F1F2F3F5F0F1F0F0F0F6F7F5F4F2F3", "pa_merchant_id", "123501000675423"},
            {379, "C19481A996954B839694404040404040404040404040", "pa_merchant_name", "Amazon.com            "},
            {401, "E6899394899587A39695404040", "pa_merchant_city", "Wilmington   "},
            {414, "C4C5", "pa_merchant_state", "DE"},
            {416, "F1F9F8F0F140404040", "pa_merchant_zip", "19801    "},
            {425, "F9F6F082F982F5F4F8F084F0F4F581", "pa_transaction_id", "960b9b5480d045a"},
            {440, "D7", "pa_match_status", "P"},
            {441, "40", "pa_auth_fraud", " "},
            {442, "4040404040404040", "pa_fraud_rpt_date", "        "},
        };
        for (Object[] f : fields) {
            fileHolds((Integer) f[0], (String) f[1]);
            assertThat(c.get((String) f[2])).as((String) f[2]).isEqualTo(f[3]);
        }
        String filler = "404DF9F0F85DF6F9F360F8F6F8F44040F0";    // FILLER X(17) at 450: " (908)693-8684  0"
        fileHolds(450, filler);
        assertThat(HEX.formatHex((byte[]) c.get("filler_bytes"))).isEqualTo(filler);
        assertThat((byte[]) c.get("raw_numeric_bytes")).isEmpty();
        assertThat(fields.length).isEqualTo(SEGMENTS.table("authorizations.pautdtl1").columns().size()); // every column asserted
    }

    // ------------------------------------------------------------------ the root whose numeric fields are spaces

    /**
     * The last segment record (offset 51508, the segment at 51547): PA-ACCT-ID and the other packed fields hold spaces,
     * the two halfword counts X'4040' (16448, more than PIC S9(04)). It is carried, not repaired: the numeric columns
     * are null and their bytes are in raw_numeric_bytes, in offset order; its key is the six spaces, last in byte order.
     */
    @Test
    void the_root_whose_numeric_fields_are_spaces() throws Exception {
        ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        fileHolds(51508, "008C000001");
        fileHolds(51547, "404040404040");                           // PA-ACCT-ID
        fileHolds(51553, "F0F0F0F0F0F0F0F0F0");                     // PA-CUST-ID
        fileHolds(51562, "F0" + "F0F0F0F0F0F040404040");            // PA-AUTH-STATUS, PA-ACCOUNT-STATUS x5
        fileHolds(51573, "40".repeat(24));                          // credit limit, cash limit, credit balance, cash balance
        fileHolds(51597, "40404040");                               // the two counts
        fileHolds(51601, "40".repeat(12));                          // approved and declined amounts
        fileHolds(51613, "40".repeat(34));                          // FILLER
        fileHolds(51647, "00");                                     // the byte after the segment
        fileHolds(51648, "00580000");                               // then the trailer
        Map<String, Object> r = rootRow("404040404040");

        assertThat(r.get("pa_cust_id")).isEqualTo(new BigDecimal("0"));
        assertThat(List.of(r.get("pa_auth_status"), r.get("pa_account_status_1"), r.get("pa_account_status_2"),
                r.get("pa_account_status_3"), r.get("pa_account_status_4"), r.get("pa_account_status_5")))
                .containsExactly("0", "00", "00", "00", "  ", "  ");
        for (String col : List.of("pa_acct_id", "pa_credit_limit", "pa_cash_limit", "pa_credit_balance", "pa_cash_balance",
                "pa_approved_auth_cnt", "pa_declined_auth_cnt", "pa_approved_auth_amt", "pa_declined_auth_amt")) {
            assertThat(r.get(col)).as(col).isNull();
        }
        // 6 + 4 x 6 + 2 x 2 + 2 x 6 = 46 bytes of spaces
        assertThat(HEX.formatHex((byte[]) r.get("raw_numeric_bytes"))).isEqualTo("40".repeat(46));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM authorizations.pautdtl1 WHERE accntid = decode('404040404040', 'hex')",
                Long.class)).isZero();                              // no child follows it in the file
    }

    // ------------------------------------------------------------------------ the shape: DBD, index, layouts

    /** DBPAUTX0.dbd:27-31: one index entry per root on ACCNTID, unique; DBPAUTP0.dbd:36: PAUTDTL1 under PAUTSUM0. */
    @Test
    void the_index_and_the_hierarchy() throws Exception {
        assertThat(jdbc.queryForObject("SELECT indexdef FROM pg_indexes WHERE schemaname = 'authorizations' AND indexname = 'pautindx'",
                String.class)).isEqualTo("CREATE UNIQUE INDEX pautindx ON authorizations.pautsum0 USING btree (accntid)");
        ims.load(legacy().resolve(ImsDatabaseLoader.SAMPLE));
        // deleting the first root deletes its six children (offsets 228 to 1428), as DL/I DLET does
        jdbc.update("DELETE FROM authorizations.pautsum0 WHERE accntid = decode('00000000001C', 'hex')");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM authorizations.pautdtl1", Long.class)).isEqualTo(202 - 6);
    }

    /** The columns of the map are the elementary fields of CIPAUSMY and CIPAUDTY as data/layouts.json reads them. */
    @Test
    void the_columns_are_the_fields_of_the_segment_copybooks() throws Exception {
        String dir = System.getenv("METHOD_DATA_DIR");
        assertThat(dir).as("METHOD_DATA_DIR (set by the test service of compose.yaml)").isNotBlank();
        JsonNode records = JsonMapper.shared().readTree(Files.readString(Path.of(dir, "layouts.json"))).get("records");
        for (String[] t : new String[][] {{"authorizations.pautsum0", "CIPAUSMY:CIPAUSMY"}, {"authorizations.pautdtl1", "CIPAUDTY:CIPAUDTY"}}) {
            Table table = SEGMENTS.table(t[0]);
            JsonNode layout = records.get(t[1]);
            assertThat(table.layout()).isEqualTo(t[1]);
            assertThat(table.recordLength()).isEqualTo(layout.get("length").asInt());
            List<String> fromLayouts = new ArrayList<>();
            for (JsonNode e : layout.get("elements").values()) {
                fromLayouts.add(e.get("name").asString() + " " + e.get("offset").asInt() + " " + e.get("length").asInt() + " "
                        + e.get("kind").asString() + " " + e.get("digits").asInt() + " " + e.get("scale").asInt() + " " + e.get("signed").asBoolean());
            }
            List<String> fromMap = new ArrayList<>();
            for (Column c : table.columns()) {
                fromMap.add(c.field() + " " + c.offset() + " " + c.length() + " " + c.kind() + " " + c.digits() + " " + c.scale() + " " + c.signed());
            }
            table.noColumn().forEach(r -> fromMap.add(r.field() + " " + r.offset() + " " + r.length() + " alnum 0 0 false"));
            assertThat(fromMap).containsExactlyElementsOf(fromLayouts);
        }
    }
}
