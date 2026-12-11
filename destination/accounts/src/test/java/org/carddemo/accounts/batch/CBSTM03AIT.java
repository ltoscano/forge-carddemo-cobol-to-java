package org.carddemo.accounts.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.data.AccountFiles;
import org.carddemo.accounts.data.TrnxRecord;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Platform;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * CBSTM03A on the real database, for what the scenarios of {@code tests/scenarios/CBSTM03A} cannot compare: the lines
 * written to STMTFILE and HTMLFILE (text stores, decision D3, which the scenario harness cannot read back). Expected
 * values come from the source, cited: the lines of STATEMENT-LINES ({@code legacy/app/cbl/CBSTM03A.CBL:85-146}) and
 * the 88-levels of HTML-FIXED-LN ({@code :149-211}), in the order the paragraphs write them ({@code :416-723}).
 */
class CBSTM03AIT {

    @TempDir
    Path work;

    private final List<String> log = new ArrayList<>();

    @BeforeEach
    void empty() {
        ProductDatabase.jdbc().execute("TRUNCATE accounts.acctdata, accounts.custdata, accounts.trxfl, cards.cardxref");
    }

    /**
     * One card, three transactions (positive, negative, zero; a description longer than the 49 characters of
     * ST-TRANDT), the account's balance negative. ST-LINE14 (:132-137) is TRAN-ID X(16), ' ', TRNX-DESC cut to X(49),
     * '$', Z(9).99-; the total (:429, :433-436) is the sum, 12.34 - 2.34 + 0. ST-NAME and ST-ADD3 are STRINGs
     * delimited by the first space of each part (:462-481): "New York" gives "New".
     */
    @Test
    void a_statement_in_text_and_in_html() throws IOException {
        trnx("0000000000000002", "0000000000000001", "PURCHASE", "12.34");
        trnx("0000000000000002", "0000000000000002", "REFUND", "-2.34");
        trnx("0000000000000002", "0000000000000003", "1234567890".repeat(10), "0.00");
        xref("0000000000000002", "1", "101");
        customer(1, "Ada", "Jane", "Lovelace", "1 Main St", "Suite 2", "New York", "NY", "USA", "10001", 7);
        account(101, "N", "-123.45");

        assertThat(run()).isZero();

        assertThat(lines(STMT, 80)).containsExactly(
                "*******************************START OF STATEMENT*******************************",
                pad("Ada Jane Lovelace", 80),
                pad("1 Main St", 80),
                pad("Suite 2", 80),
                pad("New NY USA 10001", 80),
                "-".repeat(80),
                pad(" ".repeat(33) + "Basic Details", 80),
                "-".repeat(80),
                pad("Account ID         :00000000101", 80),
                pad("Current Balance    :000000123.45-", 80),       // 9(9).99- (:113): sign after, trailing '-'
                pad("FICO Score         :007", 80),
                "-".repeat(80),
                pad(" ".repeat(30) + "TRANSACTION SUMMARY", 80),
                "-".repeat(80),
                "Tran ID         Tran Details                                         Tran Amount",
                "-".repeat(80),
                "0000000000000001 PURCHASE                                         $       12.34 ",
                "0000000000000002 REFUND                                           $        2.34-",
                "0000000000000003 1234567890123456789012345678901234567890123456789$         .00 ",
                "-".repeat(80),
                "Total EXP:                                                        $       10.00 ",
                "********************************END OF STATEMENT********************************");

        List<String> html = lines(HTML, 100);
        assertThat(html).hasSize(97);   // 22 (5100), 34 (5200), 3 x 11 (6000), 8 (4000): counted from :435-454, :506-723
        assertThat(html.get(7)).isEqualTo(pad("<table  align=\"center\" frame=\"box\" style=\"width:70%; font:12px Segoe UI,sans-serif;\">", 100));
        assertThat(html.get(10)).isEqualTo(pad("<h3>Statement for Account Number: 00000000101         </h3>", 100));   // HTML-L11 (:212-216)
        assertThat(html.get(22)).isEqualTo(pad("<p style=\"font-size:16px\">Ada Jane Lovelace  </p>", 100));       // (:560-568)
        assertThat(html.get(25)).isEqualTo(pad("<p>New NY USA 10001  </p>", 100));
        assertThat(html.get(36)).isEqualTo(pad("<p>Current Balance    : 000000123.45-</p>", 100));                // (:621-626)
        assertThat(html.get(64)).isEqualTo(pad("<p>       12.34 </p>", 100));                                     // (:711-716)
        assertThat(html.subList(89, 97)).containsExactly(pad("<tr>", 100),
                pad("<td colspan=\"3\" style=\"padding:0px 5px;background-color:#1d1d96b3;\">", 100),
                pad("<h3>End of Statement</h3>", 100), pad("</td>", 100), pad("</tr>", 100), pad("</table>", 100),
                pad("</body>", 100), pad("</html>", 100));
    }

    /**
     * Cards of the cross-reference with no transaction still get a statement (19 lines: :460-502 and :435-437), with a
     * zero total ("         .00 ", Z(9).99- of zero); the total is reset per card (:325), and the search of the table
     * stops at the first card number greater than the one of the cross-reference (:417-419).
     */
    @Test
    void every_card_of_the_cross_reference_gets_a_statement() throws IOException {
        trnx("0000000000000002", "0000000000000001", "FIRST", "1.00");
        trnx("0000000000000004", "0000000000000002", "SECOND", "-2.00");
        for (String card : List.of("0000000000000001", "0000000000000002", "0000000000000003", "0000000000000004")) {
            xref(card, "1", "101");
        }
        customer(1, "Ada", "", "Lovelace", "", "", "", "", "", "", 0);
        account(101, "Y", "0.00");

        assertThat(run()).isZero();

        List<String> stmt = lines(STMT, 80);
        assertThat(stmt).hasSize(19 + 20 + 19 + 20);
        assertThat(stmt.get(17)).isEqualTo("Total EXP:" + " ".repeat(56) + "$         .00 ");
        assertThat(stmt.get(19 + 16)).isEqualTo(pad("0000000000000001 FIRST", 66) + "$        1.00 ");
        assertThat(stmt.get(19 + 18)).isEqualTo("Total EXP:" + " ".repeat(56) + "$        1.00 ");
        assertThat(stmt.get(39 + 17)).isEqualTo("Total EXP:" + " ".repeat(56) + "$         .00 ");
        assertThat(stmt.get(58 + 18)).isEqualTo("Total EXP:" + " ".repeat(56) + "$        2.00-");
        assertThat(stmt.get(1)).isEqualTo(pad("Ada  Lovelace", 80));   // an empty middle name: two spaces (:462-469)
    }

    /** 2000-CUSTFILE-GET (:379-386): a customer that is not there, status 23, abends before anything is written. */
    @Test
    void a_missing_customer_abends() throws IOException {
        trnx("0000000000000002", "0000000000000001", "FIRST", "1.00");
        xref("0000000000000002", "1", "101");

        assertThatThrownBy(this::run).isInstanceOf(Abend.class);
        assertThat(log).containsSubsequence("ERROR READING CUSTFILE", "RETURN CODE: 23", "ABENDING PROGRAM");
        assertThat(lines(STMT, 80)).isEmpty();
        assertThat(lines(HTML, 100)).isEmpty();
    }

    /** 8100-TRNXFILE-OPEN (:744-754): the first READ of an empty transaction file answers 10, which is not accepted. */
    @Test
    void an_empty_transaction_file_abends() throws IOException {
        assertThatThrownBy(this::run).isInstanceOf(Abend.class);
        assertThat(log).containsSubsequence("ERROR READING TRNXFILE", "RETURN CODE: 10", "ABENDING PROGRAM");
    }

    // ---------------------------------------------------------------- set-up

    private static final String STMT = "STMTFILE";
    private static final String HTML = "HTMLFILE";

    private int run() {
        Map<String, Dataset> datasets = new LinkedHashMap<>();
        datasets.put(STMT, Dataset.file(STMT, work.resolve(STMT)));
        datasets.put(HTML, Dataset.file(HTML, work.resolve(HTML)));
        Platform platform = new Platform() {
            @Override
            public Abend abend(int code, int timing) {
                throw new Abend(Integer.toString(code), timing);
            }

            @Override
            public void waitCentiseconds(long centiseconds) {
            }
        };
        JobStep step = new JobStep("CBSTM03A", Optional.empty(), Clock.systemUTC(), new BufferedReader(new StringReader("")),
                datasets, log::add, platform, ProductDatabase.dataSource(), Responses.NONE);
        return new CBSTM03A().run(step);
    }

    private List<String> lines(String dd, int length) throws IOException {
        Path p = work.resolve(dd);
        List<String> out = new ArrayList<>();
        if (!Files.exists(p)) {
            return out;
        }
        String all = CodePage.CP037.decode(Files.readAllBytes(p));
        for (int i = 0; i < all.length(); i += length) {
            out.add(all.substring(i, i + length));
        }
        return out;
    }

    private static void trnx(String card, String id, String desc, String amount) {
        AccountFiles.trnxFile(ProductDatabase.dataSource(), "TRNXFILE").write(new TrnxRecord(card, id, "01", 1, pad("", 10),
                pad(desc, 100), new BigDecimal(amount), 1, pad("", 50), pad("", 50), pad("", 10), pad("", 26), pad("", 26)));
    }

    private static void xref(String card, String customerId, String accountId) {
        ProductDatabase.jdbc().update("INSERT INTO cards.cardxref (xref_card_num, xref_cust_id, xref_acct_id, filler_bytes)"
                + " VALUES (?, ?::numeric, ?::numeric, ?)", card, customerId, accountId, new byte[14]);
    }

    private static void customer(long id, String first, String middle, String last, String a1, String a2, String a3,
            String state, String country, String zip, int fico) {
        AccountFiles.custData(ProductDatabase.dataSource(), "CUSTFILE").write(new Customer(id, pad(first, 25), pad(middle, 25),
                pad(last, 25), pad(a1, 50), pad(a2, 50), pad(a3, 50), pad(state, 2), pad(country, 3), pad(zip, 10), pad("", 15),
                pad("", 15), 0, pad("", 20), pad("", 10), pad("", 10), "Y", fico));
    }

    private static void account(long id, String status, String balance) {
        AccountFiles.acctData(ProductDatabase.dataSource(), "ACCTFILE").write(new Account(id, status, new BigDecimal(balance),
                BigDecimal.ZERO.setScale(2), BigDecimal.ZERO.setScale(2), "2014-11-20", "2025-05-20", "2025-05-20",
                BigDecimal.ZERO.setScale(2), BigDecimal.ZERO.setScale(2), pad("", 10), pad("", 10)));
    }

    private static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }
}
