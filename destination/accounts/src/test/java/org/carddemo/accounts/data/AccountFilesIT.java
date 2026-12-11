package org.carddemo.accounts.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.sharedcore.batch.RecordLayout;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The three keyed files of accounts on the real database, as the programs of the context use them. Expected values
 * come from the samples ({@code legacy/app/data/ASCII/acctdata.txt} and {@code custdata.txt}, the same 50 records
 * each as the EBCDIC files loaded), from the copybooks {@code CVACT01Y.cpy}, {@code CVCUS01Y.cpy}, {@code COSTM01.CPY}
 * and from the decisions cited. Where no execution of the legacy can show the behaviour (VSAM and CICS do not run
 * here), the test name says {@code not_verified_by_execution}.
 */
class AccountFilesIT {

    /** acctdata.txt:1 */
    static final Account FIRST_ACCOUNT = new Account(1, "Y", new BigDecimal("194.00"), new BigDecimal("2020.00"),
            new BigDecimal("1020.00"), "2014-11-20", "2025-05-20", "2025-05-20", new BigDecimal("0.00"), new BigDecimal("0.00"),
            "A000000000", " ".repeat(10));
    /** custdata.txt:1 */
    static final Customer FIRST_CUSTOMER = new Customer(1, pad("Immanuel", 25), pad("Madeline", 25), pad("Kessler", 25),
            pad("618 Deshaun Route", 50), pad("Apt. 802", 50), pad("Altenwerthshire", 50), "NC", "USA", pad("12546", 10),
            pad("(908)119-8310", 15), pad("(373)693-8684", 15), 20973888, "00000000000049368437", "1961-06-08", "0053581756", "Y", 274);

    final TestDatabase.Barrier barrier = new TestDatabase.Barrier();

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadAccounts();
        TestDatabase.loadCustomers();
    }

    static String pad(String s, int n) {
        return s + " ".repeat(n - s.length());
    }

    static <R, K> List<K> keys(Browse<R> b, Function<R, K> key) {
        List<K> out = new ArrayList<>();
        FileResult<R> r;
        while ((r = b.next()).condition() == FileCondition.NORMAL) {
            out.add(key.apply(r.record().orElseThrow()));
        }
        assertThat(r.condition()).isEqualTo(FileCondition.END_OF_FILE);
        return out;
    }

    static Account account(long id, String balance) {
        return new Account(id, "Y", new BigDecimal(balance), new BigDecimal("100.00"), new BigDecimal("50.00"), "2020-01-01",
                "2030-01-01", "2030-01-01", new BigDecimal("0.00"), new BigDecimal("0.00"), pad("", 10), pad("", 10));
    }

    static TrnxRecord trnx(String card, String id) {
        return new TrnxRecord(card, id, "01", 1, pad("POS TERM", 10), pad("Purchase", 100), new BigDecimal("-12.34"), 800000001,
                pad("Shop", 50), pad("City", 50), pad("12345", 10), "2022-06-10 19:27:53.000000", "2022-06-10 19:27:53.000000");
    }

    // ---- account master: ACCTDAT online, ACCTFILE in batch

    /** COACTVWC.cbl:739-741 tests NORMAL and NOTFND on READ ACCTDAT; CBACT04C.cbl:436 FILE STATUS 23. */
    @Test
    void account_read_found_and_not_found() {
        KeyedFile<Long, Account> online = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTDAT", barrier);
        assertThat(online.read(1L)).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST_ACCOUNT));
        assertThat(online.read(51L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(online.read(99_999_999_999L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** Every account of the sample reads back with the values the shared core decodes from the EBCDIC record. */
    @Test
    void every_account_of_the_sample_reads_back_field_by_field() {
        RecordLayout layout = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");
        KeyedFile<Long, Account> batch = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE");
        List<byte[]> records = TestDatabase.records(TestDatabase.ACCTDATA, 300);
        assertThat(records).hasSize(50);
        for (byte[] r : records) {
            var v = layout.values(r);
            Account a = batch.read(((BigDecimal) v.get("ACCT-ID")).longValueExact()).record().orElseThrow();
            assertThat(a.currentBalance()).isEqualTo(v.get("ACCT-CURR-BAL")).hasScaleOf(2);
            assertThat(a.creditLimit()).isEqualTo(v.get("ACCT-CREDIT-LIMIT"));
            assertThat(a.cashCreditLimit()).isEqualTo(v.get("ACCT-CASH-CREDIT-LIMIT"));
            assertThat(a.currentCycleCredit()).isEqualTo(v.get("ACCT-CURR-CYC-CREDIT"));
            assertThat(a.currentCycleDebit()).isEqualTo(v.get("ACCT-CURR-CYC-DEBIT"));
            assertThat(a.openDate() + a.expirationDate() + a.reissueDate() + a.addressZip() + a.groupId() + a.activeStatus())
                    .isEqualTo("" + v.get("ACCT-OPEN-DATE") + v.get("ACCT-EXPIRAION-DATE") + v.get("ACCT-REISSUE-DATE")
                            + v.get("ACCT-ADDR-ZIP") + v.get("ACCT-GROUP-ID") + v.get("ACCT-ACTIVE-STATUS"));
        }
    }

    /** CBACT01C.cbl:29-33 (ACCESS SEQUENTIAL) reads from the first record; acctdata.txt is in key order, 1 to 50. */
    @Test
    void account_browse_from_the_first_is_in_key_order_and_an_empty_file_is_end_of_file_at_once() {
        KeyedFile<Long, Account> batch = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE");
        List<Long> keys = keys(AccountFiles.fromTheFirst(batch), Account::accountId);
        assertThat(keys).hasSize(50).startsWith(1L, 2L, 3L).endsWith(49L, 50L).isSorted();
        TestDatabase.empty();
        assertThat(AccountFiles.fromTheFirst(batch).next()).isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    /**
     * Decision S3: ACCT-ID is unsigned zoned 9(11), whose bytes grow with its value: key order is numeric order, not
     * the order of the digits as text would be if they were not of fixed length.
     */
    @Test
    void account_key_order_is_numeric_and_start_positions_on_the_next_key_not_verified_by_execution() {
        TestDatabase.empty();
        KeyedFile<Long, Account> batch = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE");
        for (long id : new long[] {100, 9, 99_999_999_999L, 10, 0}) {
            assertThat(batch.write(account(id, "1.00"))).isEqualTo(FileCondition.NORMAL);
        }
        assertThat(keys(AccountFiles.fromTheFirst(batch), Account::accountId)).containsExactly(0L, 9L, 10L, 100L, 99_999_999_999L);
        assertThat(batch.startBrowse(11L, StartMode.GREATER_OR_EQUAL).next().record().orElseThrow().accountId()).isEqualTo(100L);
        assertThat(batch.startBrowse(11L, StartMode.EQUAL).next()).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** No program writes the account master (only REWRITE); WRITE keeps the keyed-file contract: DUPLICATE_KEY, nothing changed. */
    @Test
    void account_write_of_an_existing_key_is_duplicate_and_a_new_one_has_spaces_in_its_filler() {
        KeyedFile<Long, Account> batch = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE");
        assertThat(batch.write(account(1, "5.00"))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(batch.read(1L).record()).contains(FIRST_ACCOUNT);
        assertThat(batch.write(account(51, "-5.00"))).isEqualTo(FileCondition.NORMAL);
        assertThat(batch.read(51L).record()).contains(account(51, "-5.00"));
        assertThat(TestDatabase.filler("acctdata", "acct_id", 51)).isEqualTo("40".repeat(178)).isEqualTo(TestDatabase.filler("acctdata", "acct_id", 1));
    }

    /** COACTUPC.cbl:3894-3896 READ UPDATE, :4066 REWRITE of ACCTDAT: REWRITE without a hold is INVALID_REQUEST; the FILLER stays (D16). */
    @Test
    void account_rewrite_needs_a_read_for_update_and_keeps_the_filler() {
        KeyedFile<Long, Account> online = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTDAT", barrier);
        TestDatabase.jdbc().update("UPDATE accounts.acctdata SET filler_bytes = decode(repeat('f1', 178), 'hex') WHERE acct_id = 1");
        Account changed = account(1, "-1234567890.12");
        assertThat(online.rewrite(changed)).isEqualTo(FileCondition.INVALID_REQUEST);
        assertThat(online.readForUpdate(1L)).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST_ACCOUNT));
        assertThat(online.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read(1L).record()).contains(changed);
        assertThat(TestDatabase.filler("acctdata", "acct_id", 1)).isEqualTo("f1".repeat(178));
        assertThat(online.readForUpdate(51L).condition()).isEqualTo(FileCondition.NOT_FOUND);
    }

    /** The account master has no alternate index (data/tables.json, ACCTFILE.jcl defines none): a path is refused. */
    @Test
    void the_masters_have_no_alternate_index() {
        assertThatThrownBy(() -> AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE").alternatePath("ACCTAIX", Long.class))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AccountFiles.custData(TestDatabase.dataSource(), "CUSTFILE").alternatePath("CUSTAIX", Long.class))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ---- customer master: CUSTDAT online, CUSTFILE in batch

    @Test
    void customer_read_found_and_not_found() {
        KeyedFile<Long, Customer> online = AccountFiles.custData(TestDatabase.dataSource(), "CUSTDAT", barrier);
        assertThat(online.read(1L)).isEqualTo(FileResult.of(FileCondition.NORMAL, FIRST_CUSTOMER));
        assertThat(online.read(51L)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** CBCUS01C.cbl:29-33 (ACCESS SEQUENTIAL): every customer in key order; custdata.txt:50 is customer 50, Aniya Alba Von. */
    @Test
    void customer_browse_from_the_first_is_in_key_order() {
        KeyedFile<Long, Customer> batch = AccountFiles.custData(TestDatabase.dataSource(), "CUSTFILE");
        assertThat(keys(AccountFiles.fromTheFirst(batch), Customer::customerId)).hasSize(50).startsWith(1L).endsWith(50L).isSorted();
        Customer last = batch.read(50L).record().orElseThrow();
        assertThat(last.firstName() + last.middleName() + last.lastName()).isEqualTo(pad("Aniya", 25) + pad("Alba", 25) + pad("Von", 25));
        assertThat(last.ssn()).isEqualTo(931248469L);
        assertThat(last.ficoCreditScore()).isEqualTo(623);
    }

    /** COACTUPC.cbl:3921-3923 READ UPDATE, :4086 REWRITE of CUSTDAT; the FILLER of the sample (EBCDIC spaces) stays; a duplicate WRITE changes nothing. */
    @Test
    void customer_rewrite_and_duplicate_write() {
        KeyedFile<Long, Customer> online = AccountFiles.custData(TestDatabase.dataSource(), "CUSTDAT", barrier);
        Customer changed = new Customer(1, pad("IMMANUEL", 25), pad("", 25), pad("KESSLER", 25), pad("1 Main St", 50), pad("", 50),
                pad("Springfield", 50), "IL", "USA", pad("62701", 10), pad("(217)555-0100", 15), pad("", 15), 123456789,
                pad("ID", 20), "1970-01-01", "0000000001", "N", 850);
        assertThat(online.write(changed)).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(online.read(1L).record()).contains(FIRST_CUSTOMER);
        assertThat(online.readForUpdate(1L).condition()).isEqualTo(FileCondition.NORMAL);
        assertThat(online.rewrite(changed)).isEqualTo(FileCondition.NORMAL);
        assertThat(online.read(1L).record()).contains(changed);
        assertThat(TestDatabase.filler("custdata", "cust_id", 1)).isEqualTo("40".repeat(168));
    }

    // ---- statement work file TRNXFILE (batch only)

    /**
     * CBSTM03B.CBL:31-35, 141: TRNX-FILE read sequentially in the order of TRNX-KEY, card number then transaction id,
     * both character fields in EBCDIC order (decision S3: letters before digits), as the SORT of CREASTMT.JCL
     * (FIELDS=(263,16,CH,A,1,16,CH,A)) leaves it.
     */
    @Test
    void statement_file_is_read_in_the_order_of_card_then_transaction_id_in_ebcdic_not_verified_by_execution() {
        KeyedFile<TrnxRecord.Key, TrnxRecord> file = AccountFiles.trnxFile(TestDatabase.dataSource(), "TRNXFILE");
        assertThat(AccountFiles.fromTheFirst(file).next()).as("empty file").isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
        for (String[] k : new String[][] {{"4000000000000002", "0000000000000002"}, {"4000000000000002", "A000000000000001"},
                {"4000000000000001", "0000000000000009"}, {"A000000000000001", "0000000000000001"}}) {
            assertThat(file.write(trnx(k[0], k[1]))).isEqualTo(FileCondition.NORMAL);
        }
        assertThat(keys(AccountFiles.fromTheFirst(file), t -> t.cardNum() + "/" + t.id())).containsExactly(
                "A000000000000001/0000000000000001", "4000000000000001/0000000000000009",
                "4000000000000002/A000000000000001", "4000000000000002/0000000000000002");
    }

    @Test
    void statement_file_read_by_key_and_duplicate_and_filler() {
        KeyedFile<TrnxRecord.Key, TrnxRecord> file = AccountFiles.trnxFile(TestDatabase.dataSource(), "TRNXFILE");
        TrnxRecord t = trnx("4000000000000001", "0000000000000009");
        assertThat(file.write(t)).isEqualTo(FileCondition.NORMAL);
        assertThat(file.write(trnx("4000000000000001", "0000000000000009"))).isEqualTo(FileCondition.DUPLICATE_KEY);
        assertThat(file.read(new TrnxRecord.Key("4000000000000001", "0000000000000009"))).isEqualTo(FileResult.of(FileCondition.NORMAL, t));
        assertThat(file.read(new TrnxRecord.Key("4000000000000001", "0000000000000008"))).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(TestDatabase.jdbc().queryForObject("SELECT encode(filler_bytes, 'hex') FROM accounts.trxfl", String.class))
                .isEqualTo("40".repeat(20));
    }

    // ---- the batch window (decision S5)

    @Test
    void online_files_closed_by_the_batch_window_answer_not_open_each_under_its_own_name() {
        KeyedFile<Long, Account> acct = AccountFiles.acctData(TestDatabase.dataSource(), "ACCTDAT", barrier);
        KeyedFile<Long, Customer> cust = AccountFiles.custData(TestDatabase.dataSource(), "CUSTDAT", barrier);
        barrier.close("ACCTDAT");
        assertThat(acct.read(1L)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(acct.readForUpdate(1L)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(cust.read(1L).condition()).isEqualTo(FileCondition.NORMAL);
        barrier.close("CUSTDAT");
        assertThat(cust.read(1L)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(AccountFiles.acctData(TestDatabase.dataSource(), "ACCTFILE").read(1L).condition())
                .as("batch does not see the barrier").isEqualTo(FileCondition.NORMAL);
        barrier.open("ACCTDAT");
        assertThat(acct.read(1L).condition()).isEqualTo(FileCondition.NORMAL);
    }
}
