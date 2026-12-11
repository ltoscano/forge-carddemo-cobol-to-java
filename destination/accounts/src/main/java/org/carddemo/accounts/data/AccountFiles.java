package org.carddemo.accounts.data;

import java.util.Arrays;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.Customer;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.table.KeyedTable;
import org.carddemo.sharedcore.file.table.TableKey;
import org.carddemo.sharedcore.file.table.TableLayout;

/**
 * The three keyed files context accounts owns, as the programs of the context use them, on the tables of the loader
 * (migrations V2 and V4, {@code data/tables.json}), through the keyed table of the shared core ({@link KeyedTable}).
 *
 * <ul>
 *   <li>AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS, record {@code CVACT01Y:ACCOUNT-RECORD}, in {@code accounts.acctdata}: key
 *       ACCT-ID 9(11), no alternate index. Names in the programs: ACCTDAT online ({@code legacy/app/csd/CARDDEMO.CSD:1}),
 *       ACCTFILE in batch.</li>
 *   <li>AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS, record {@code CVCUS01Y:CUSTOMER-RECORD}, in {@code accounts.custdata}: key
 *       CUST-ID 9(09), no alternate index. Names: CUSTDAT online ({@code CARDDEMO.CSD:50}), CUSTFILE in batch.</li>
 *   <li>AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS, record {@code COSTM01:TRNX-RECORD} ({@link TrnxRecord}, decision D4), in
 *       {@code accounts.trxfl}: key TRNX-CARD-NUM + TRNX-ID, two character fields. Batch only (TRNXFILE of CBSTM03B);
 *       it is not defined to CICS.</li>
 * </ul>
 *
 * Without a barrier the file is used by a batch step; with one, by an online task, and it answers NOT_OPEN while the
 * batch window has closed it (decision S5). A record written by WRITE gets EBCDIC spaces in its FILLER, as every
 * record of the two samples has (decision K4); a REWRITE keeps the stored FILLER (D16). A record is written as it is: a
 * translated program stores a number with {@code Store} of the shared core before it puts it in a record, as its
 * COBOL moved it.
 */
public final class AccountFiles {

    /** Every record of both samples has spaces in its FILLER (checked by {@code AccountFilesIT}). */
    private static final byte EBCDIC_SPACE = 0x40;

    static final TableLayout<Long, Account> ACCT_DATA = new TableLayout<>("accounts.acctdata", TableKey.numeric("acct_id", 11),
            Account::accountId, null,
            List.of("acct_id", "acct_active_status", "acct_curr_bal", "acct_credit_limit", "acct_cash_credit_limit", "acct_open_date",
                    "acct_expiraion_date", "acct_reissue_date", "acct_curr_cyc_credit", "acct_curr_cyc_debit", "acct_addr_zip",
                    "acct_group_id"),
            (rs, i) -> new Account(rs.getLong(1), text(rs.getString(2)), rs.getBigDecimal(3), rs.getBigDecimal(4), rs.getBigDecimal(5),
                    text(rs.getString(6)), text(rs.getString(7)), text(rs.getString(8)), rs.getBigDecimal(9), rs.getBigDecimal(10),
                    text(rs.getString(11)), text(rs.getString(12))),
            a -> new Object[] {a.accountId(), a.activeStatus(), a.currentBalance(),
                    a.creditLimit(), a.cashCreditLimit(),
                    a.openDate(), a.expirationDate(), a.reissueDate(), a.currentCycleCredit(),
                    a.currentCycleDebit(), a.addressZip(), a.groupId()},
            spaces(178));

    static final TableLayout<Long, Customer> CUST_DATA = new TableLayout<>("accounts.custdata", TableKey.numeric("cust_id", 9),
            Customer::customerId, null,
            List.of("cust_id", "cust_first_name", "cust_middle_name", "cust_last_name", "cust_addr_line_1", "cust_addr_line_2",
                    "cust_addr_line_3", "cust_addr_state_cd", "cust_addr_country_cd", "cust_addr_zip", "cust_phone_num_1",
                    "cust_phone_num_2", "cust_ssn", "cust_govt_issued_id", "cust_dob_yyyy_mm_dd", "cust_eft_account_id",
                    "cust_pri_card_holder_ind", "cust_fico_credit_score"),
            (rs, i) -> new Customer(rs.getLong(1), text(rs.getString(2)), text(rs.getString(3)), text(rs.getString(4)),
                    text(rs.getString(5)), text(rs.getString(6)), text(rs.getString(7)), text(rs.getString(8)), text(rs.getString(9)),
                    text(rs.getString(10)), text(rs.getString(11)), text(rs.getString(12)), rs.getLong(13), text(rs.getString(14)),
                    text(rs.getString(15)), text(rs.getString(16)), text(rs.getString(17)), rs.getInt(18)),
            c -> new Object[] {c.customerId(), c.firstName(), c.middleName(), c.lastName(), c.addressLine1(), c.addressLine2(),
                    c.addressLine3(), c.stateCode(), c.countryCode(), c.addressZip(), c.phoneNumber1(), c.phoneNumber2(),
                    c.ssn(), c.governmentIssuedId(), c.dateOfBirth(), c.eftAccountId(),
                    c.primaryCardHolderIndicator(), c.ficoCreditScore()},
            spaces(168));

    static final TableLayout<TrnxRecord.Key, TrnxRecord> TRXFL = new TableLayout<>("accounts.trxfl",
            TableKey.of(TrnxRecord.Key.class, TrnxRecord.Key::parts, TableKey.Part.character("trnx_card_num", 16),
                    TableKey.Part.character("trnx_id", 16)),
            TrnxRecord::key, null,
            List.of("trnx_card_num", "trnx_id", "trnx_type_cd", "trnx_cat_cd", "trnx_source", "trnx_desc", "trnx_amt",
                    "trnx_merchant_id", "trnx_merchant_name", "trnx_merchant_city", "trnx_merchant_zip", "trnx_orig_ts", "trnx_proc_ts"),
            (rs, i) -> new TrnxRecord(text(rs.getString(1)), text(rs.getString(2)), text(rs.getString(3)), rs.getInt(4),
                    text(rs.getString(5)), text(rs.getString(6)), rs.getBigDecimal(7), rs.getLong(8), text(rs.getString(9)),
                    text(rs.getString(10)), text(rs.getString(11)), text(rs.getString(12)), text(rs.getString(13))),
            t -> new Object[] {t.cardNum(), t.id(), t.typeCd(), t.catCd(), t.source(),
                    t.desc(), t.amt(), t.merchantId(),
                    t.merchantName(), t.merchantCity(), t.merchantZip(), t.origTs(), t.procTs()},
            spaces(20));

    private AccountFiles() {
    }

    /** The account master for a batch step, under the DD name of the program (ACCTFILE). */
    public static KeyedFile<Long, Account> acctData(DataSource database, String ddName) {
        return new KeyedTable<>(database, ACCT_DATA, ddName, null);
    }

    /**
     * The account master for a batch step, each record with the bytes of its FILLER X(178) (decision D16), for a
     * program that shows the whole record (CBACT01C, {@code legacy/app/cbl/CBACT01C.cbl:151,166}).
     */
    public static KeyedFile<Long, TableLayout.WithFiller<Account>> acctDataWithFiller(DataSource database, String ddName) {
        return new KeyedTable<>(database, ACCT_DATA.withFiller(), ddName, null);
    }

    /** The account master for an online task (ACCTDAT). */
    public static KeyedFile<Long, Account> acctData(DataSource database, String fileName, FileBarrier barrier) {
        return new KeyedTable<>(database, ACCT_DATA, fileName, barrier);
    }

    /** The customer master for a batch step, under the DD name of the program (CUSTFILE). */
    public static KeyedFile<Long, Customer> custData(DataSource database, String ddName) {
        return new KeyedTable<>(database, CUST_DATA, ddName, null);
    }

    /**
     * The customer master for a batch step, each record with the bytes of its FILLER X(168) (decision D16), for a
     * program that shows the whole record (CBCUS01C, {@code legacy/app/cbl/CBCUS01C.cbl:78,96}).
     */
    public static KeyedFile<Long, TableLayout.WithFiller<Customer>> custDataWithFiller(DataSource database, String ddName) {
        return new KeyedTable<>(database, CUST_DATA.withFiller(), ddName, null);
    }

    /** The customer master for an online task (CUSTDAT). */
    public static KeyedFile<Long, Customer> custData(DataSource database, String fileName, FileBarrier barrier) {
        return new KeyedTable<>(database, CUST_DATA, fileName, barrier);
    }

    /** The statement work file for a batch step, under the DD name of the program (TRNXFILE). */
    public static KeyedFile<TrnxRecord.Key, TrnxRecord> trnxFile(DataSource database, String ddName) {
        return new KeyedTable<>(database, TRXFL, ddName, null);
    }

    /**
     * Every record of a file in key order from the first, as a sequential READ (ACCESS SEQUENTIAL, no START) reads
     * it: END_OF_FILE at the end, and at once on an empty file (decision K6).
     */
    public static <K, R> Browse<R> fromTheFirst(KeyedFile<K, R> file) {
        return KeyedTable.fromTheFirst(file);
    }


    private static String text(String column) {
        return ColumnText.fromColumn(column);
    }

    private static byte[] spaces(int n) {
        byte[] b = new byte[n];
        Arrays.fill(b, EBCDIC_SPACE);
        return b;
    }
}
