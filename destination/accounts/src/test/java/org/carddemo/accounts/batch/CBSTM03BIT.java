package org.carddemo.accounts.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.accounts.data.TrnxRecord;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CBSTM03B on the real database, for what no scenario of {@code tests/scenarios/CBSTM03B} can set up: a READ that
 * returns a record (the scenarios that do give their rows in the FD fields of CBSTM03B, which the copybook layouts of
 * the stores do not have). Expected values come from the source and the copybooks, cited: READ ... INTO LK-M03B-FLDT
 * PIC X(1000) ({@code legacy/app/cbl/CBSTM03B.CBL:112, 141, 165, 190, 215}) is the record padded with spaces;
 * the records are COSTM01 TRNX-RECORD (350), CVACT03Y CARD-XREF-RECORD (50), CVCUS01Y CUSTOMER-RECORD (500), CVACT01Y
 * ACCOUNT-RECORD (300). The rows are written with the keyed files of the context (shared core), and the one of the
 * card cross-reference, owned by context cards, with plain SQL: set-up only, the program reads it through the api.
 */
class CBSTM03BIT {

    final CBSTM03B program = new CBSTM03B();

    @BeforeEach
    void load() {
        ProductDatabase.jdbc().execute("TRUNCATE accounts.acctdata, accounts.custdata, accounts.trxfl, cards.cardxref");
        var db = ProductDatabase.dataSource();
        AccountFiles.trnxFile(db, "TRNXFILE").write(new TrnxRecord("4000000000000001", "0000000000000002", "01", 5,
                pad("POS TERM", 10), pad("Purchase", 100), new BigDecimal("-12.34"), 800000001, pad("Shop", 50), pad("City", 50),
                pad("12345", 10), pad("2022-06-10 19:27:53.000000", 26), pad("2022-06-10 19:27:53.000000", 26)));
        AccountFiles.trnxFile(db, "TRNXFILE").write(new TrnxRecord("4000000000000001", "0000000000000001", "02", 1,
                pad("", 10), pad("First", 100), new BigDecimal("7.00"), 1, pad("", 50), pad("", 50), pad("", 10), pad("", 26), pad("", 26)));
        AccountFiles.custData(db, "CUSTFILE").write(new Customer(123, pad("Ann", 25), pad("", 25), pad("Cole", 25), pad("", 50),
                pad("", 50), pad("", 50), "NC", "USA", pad("", 10), pad("", 15), pad("", 15), 20973888, pad("", 20), "1961-06-08",
                pad("", 10), "Y", 74));
        AccountFiles.acctData(db, "ACCTFILE").write(new Account(42, "Y", new BigDecimal("194.00"), new BigDecimal("2020.00"),
                new BigDecimal("1020.00"), "2014-11-20", "2025-05-20", "2025-05-20", new BigDecimal("0.00"), new BigDecimal("-5.25"),
                pad("", 10), pad("", 10)));
        ProductDatabase.jdbc().update("INSERT INTO cards.cardxref (xref_card_num, xref_cust_id, xref_acct_id, filler_bytes)"
                + " VALUES (?, ?::numeric, ?::numeric, ?)", "4000000000000001", "123", "42", new byte[14]);
    }

    /** CBSTM03B.CBL:135-152: OPEN, two READs in key order (TRNX-KEY, CREASTMT.JCL sort), end of file, CLOSE. */
    @Test
    void trnxfile_is_read_in_key_order_into_the_area() {
        assertThat(call("TRNXFILE", "O").get("LK-M03B-RC")).isEqualTo("00");
        Map<String, String> first = call("TRNXFILE", "R");
        assertThat(first.get("LK-M03B-RC")).isEqualTo("00");
        String fldt = first.get("LK-M03B-FLDT");
        assertThat(fldt).hasSize(1000);
        assertThat(fldt.substring(0, 32)).isEqualTo("40000000000000010000000000000001");   // TRNX-KEY
        assertThat(fldt.substring(32, 38)).isEqualTo("020001");                            // TRNX-TYPE-CD X(2), TRNX-CAT-CD 9(4)
        // TRNX-AMT S9(09)V99 at 148 (COSTM01.CPY): +7.00, the sign is the zone of the last digit, X'C0', '{' in cp037
        assertThat(fldt.substring(148, 159)).isEqualTo("0000000070{");
        assertThat(fldt.substring(350)).isBlank();
        Map<String, String> second = call("TRNXFILE", "R");
        assertThat(second.get("LK-M03B-FLDT").substring(16, 32)).isEqualTo("0000000000000002");
        // TRNX-AMT -12.34 in zoned decimal: the sign is the zone of the last digit, X'D4', 'M' in cp037
        assertThat(second.get("LK-M03B-FLDT").substring(148, 159)).isEqualTo("0000000123M");
        assertThat(call("TRNXFILE", "R").get("LK-M03B-RC")).isEqualTo("10");
        assertThat(call("TRNXFILE", "C").get("LK-M03B-RC")).isEqualTo("00");
    }

    /** CBSTM03B.CBL:159-176: XREFFILE through the api of cards, CARD-XREF-RECORD (CVACT03Y.cpy) padded to 1000. */
    @Test
    void xreffile_is_read_through_the_api_of_cards() {
        assertThat(call("XREFFILE", "O").get("LK-M03B-RC")).isEqualTo("00");
        Map<String, String> r = call("XREFFILE", "R");
        assertThat(r.get("LK-M03B-RC")).isEqualTo("00");
        assertThat(r.get("LK-M03B-FLDT")).isEqualTo("4000000000000001" + "000000123" + "00000000042" + " ".repeat(964));
        assertThat(call("XREFFILE", "R").get("LK-M03B-RC")).isEqualTo("10");
    }

    /** CBSTM03B.CBL:188-192: MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-CUST-ID X(09), then READ by that key. */
    @Test
    void custfile_is_read_by_the_key_substring() {
        call("CUSTFILE", "O");
        Map<String, String> found = callWithKey("CUSTFILE", "000000123XYZ", 12);   // cut on the right to 9
        assertThat(found.get("LK-M03B-RC")).isEqualTo("00");
        assertThat(found.get("LK-M03B-FLDT").substring(0, 34)).isEqualTo("000000123Ann" + " ".repeat(22));
        assertThat(found.get("LK-M03B-FLDT").substring(500)).isEqualTo(" ".repeat(500));
        // four characters padded with spaces: "0000     " is not a key the numeric table can hold
        assertThat(callWithKey("CUSTFILE", "000000123", 4).get("LK-M03B-RC")).isEqualTo("23");
    }

    /** CBSTM03B.CBL:213-217: MOVE LK-M03B-KEY (1:LK-M03B-KEY-LN) TO FD-ACCT-ID 9(11), aligned on the right. */
    @Test
    void acctfile_is_read_by_the_key_substring() {
        call("ACCTFILE", "O");
        Map<String, String> found = callWithKey("ACCTFILE", "00000000042", 11);
        assertThat(found.get("LK-M03B-RC")).isEqualTo("00");
        assertThat(found.get("LK-M03B-FLDT").substring(0, 12)).isEqualTo("00000000042Y");
        assertThat(found.get("LK-M03B-FLDT").substring(300)).isEqualTo(" ".repeat(700));
        // "42" moved to 9(11) is 00000000042: zeros on the left
        assertThat(callWithKey("ACCTFILE", "42", 2).get("LK-M03B-RC")).isEqualTo("00");
        assertThat(callWithKey("ACCTFILE", "00000000043", 11).get("LK-M03B-RC")).isEqualTo("23");
    }

    /** CBSTM03B.CBL:127-128: a DD the EVALUATE does not know goes to GOBACK; nothing of the area changes. */
    @Test
    void an_unknown_dd_leaves_the_area_as_it_came() {
        Map<String, String> area = new LinkedHashMap<>(Map.of("LK-M03B-DD", "CARDFILE", "LK-M03B-OPER", "O", "LK-M03B-RC", "XY"));
        assertThat(handle(area)).isEqualTo(area);
    }

    private Map<String, String> call(String dd, String oper) {
        return handle(new LinkedHashMap<>(Map.of("LK-M03B-DD", dd, "LK-M03B-OPER", oper, "LK-M03B-RC", "  ")));
    }

    private Map<String, String> callWithKey(String dd, String key, int length) {
        return handle(new LinkedHashMap<>(Map.of("LK-M03B-DD", dd, "LK-M03B-OPER", "K", "LK-M03B-RC", "  ",
                "LK-M03B-KEY", key, "LK-M03B-KEY-LN", Integer.toString(length))));
    }

    private Map<String, String> handle(Map<String, String> area) {
        Task task = new Task("CBSTM03B", Optional.of(area), new Task.Called(), Clock.systemUTC(), ProductDatabase.dataSource(),
                FileBarrier.ALWAYS_OPEN, null, Responses.NONE, Map.of());
        return program.handle(task).commarea();
    }

    private static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }
}
