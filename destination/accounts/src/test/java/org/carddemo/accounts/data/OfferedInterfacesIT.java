package org.carddemo.accounts.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.AccountBalancePostings;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.api.Customers;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What other contexts read and post on the files of accounts, through the {@code api} package only, on the real
 * database. Expected values: the samples ({@code legacy/app/data/ASCII/acctdata.txt}, {@code custdata.txt}), the
 * statements of the programs cited, the pictures of {@code legacy/app/cpy/CVACT01Y.cpy} (S9(10)V99: ten integer
 * digits, two decimals) and the rule of the shared core for a result too large for its field without ON SIZE ERROR
 * (high-order digits lost, {@code Store.truncateHighOrder}, expected values executed with COBOL in the shared core's
 * vectors), and decisions S5 and S13.
 */
class OfferedInterfacesIT {

    final TestDatabase.Barrier barrier = new TestDatabase.Barrier();

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadAccounts();
        TestDatabase.loadCustomers();
    }

    static Account account(long id) {
        return Accounts.inBatch(TestDatabase.dataSource()).readByAccountId(id).record().orElseThrow();
    }

    /** Current balance, cycle credit, cycle debit of an account, as text with their scale. */
    static List<String> balances(long id) {
        Account a = account(id);
        return List.of(a.currentBalance().toPlainString(), a.currentCycleCredit().toPlainString(), a.currentCycleDebit().toPlainString());
    }

    static void setBalances(long id, String balance, String credit, String debit) {
        TestDatabase.jdbc().update("UPDATE accounts.acctdata SET acct_curr_bal = ?, acct_curr_cyc_credit = ?, acct_curr_cyc_debit = ?"
                + " WHERE acct_id = ?", new BigDecimal(balance), new BigDecimal(credit), new BigDecimal(debit), id);
    }

    // ---- Accounts, Customers

    /** COPAUA0C.cbl:525, CBTRN02C.cbl:395 and the others of the interface: READ by account id. */
    @Test
    void accounts_read_by_id_found_and_not_found() {
        Accounts accounts = Accounts.inBatch(TestDatabase.dataSource());
        assertThat(accounts.readByAccountId(1)).isEqualTo(FileResult.of(FileCondition.NORMAL, AccountFilesIT.FIRST_ACCOUNT));
        assertThat(accounts.readByAccountId(51)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
    }

    /** CBEXPORT.cbl:329: every account in account-id order, from the first; END_OF_FILE after the 50th (acctdata.txt:50). */
    @Test
    void accounts_browse_gives_every_account_in_key_order() {
        List<Long> ids = AccountFilesIT.keys(Accounts.inBatch(TestDatabase.dataSource()).browseByAccountId(), Account::accountId);
        assertThat(ids).hasSize(50).startsWith(1L).endsWith(50L).isSorted();
    }

    /** COPAUA0C.cbl:573, CBTRN01C, CBEXPORT.cbl:260: READ and browse of the customer master. */
    @Test
    void customers_read_by_id_and_browse() {
        Customers customers = Customers.inBatch(TestDatabase.dataSource());
        assertThat(customers.readByCustomerId(1)).isEqualTo(FileResult.of(FileCondition.NORMAL, AccountFilesIT.FIRST_CUSTOMER));
        assertThat(customers.readByCustomerId(0)).isEqualTo(FileResult.none(FileCondition.NOT_FOUND));
        assertThat(AccountFilesIT.keys(customers.browseByCustomerId(), Customer::customerId)).hasSize(50).startsWith(1L).endsWith(50L);
        TestDatabase.empty();
        assertThat(customers.browseByCustomerId().next()).as("an empty file").isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }

    // ---- AccountBalancePostings

    /** CBTRN02C.cbl:547-552: a positive amount goes to the balance and to the cycle credit. acctdata.txt:1 has balance 194.00. */
    @Test
    void post_transaction_positive_goes_to_the_cycle_credit() {
        AccountBalancePostings p = AccountBalancePostings.inBatch(TestDatabase.dataSource());
        assertThat(p.postTransaction(1, new BigDecimal("50.25"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(1)).containsExactly("244.25", "50.25", "0.00");
    }

    /** CBTRN02C.cbl:548-551: IF DALYTRAN-AMT >= 0: zero goes to the credit side (it changes nothing there). */
    @Test
    void post_transaction_negative_goes_to_the_cycle_debit_and_zero_to_the_credit() {
        AccountBalancePostings p = AccountBalancePostings.inBatch(TestDatabase.dataSource());
        setBalances(1, "194.00", "10.00", "-3.00");
        assertThat(p.postTransaction(1, new BigDecimal("-5.25"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(1)).containsExactly("188.75", "10.00", "-8.25");
        assertThat(p.postTransaction(1, new BigDecimal("0.00"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(1)).containsExactly("188.75", "10.00", "-8.25");
        Account a = account(1);
        assertThat(a.creditLimit()).isEqualTo(AccountFilesIT.FIRST_ACCOUNT.creditLimit());
        assertThat(a.groupId()).isEqualTo(AccountFilesIT.FIRST_ACCOUNT.groupId());
    }

    /**
     * ADD without ON SIZE ERROR into S9(10)V99: 9999999999.99 + 0.02 = 10000000000.01 keeps its ten low-order integer
     * digits, 0000000000.01. The same on the cycle credit; a negative sum keeps its sign.
     */
    @Test
    void post_transaction_loses_the_high_order_digits_as_cobol_does() {
        AccountBalancePostings p = AccountBalancePostings.inBatch(TestDatabase.dataSource());
        setBalances(2, "9999999999.99", "9999999999.99", "-9999999999.99");
        assertThat(p.postTransaction(2, new BigDecimal("0.02"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(2)).containsExactly("0.01", "0.01", "-9999999999.99");
        setBalances(2, "-9999999999.99", "0.00", "-9999999999.99");
        assertThat(p.postTransaction(2, new BigDecimal("-0.03"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(2)).containsExactly("-0.02", "0.00", "-0.02");
    }

    /** CBTRN02C.cbl:554-557: REWRITE INVALID KEY is the program's branch; here the account is not there and nothing is written. */
    @Test
    void posting_to_an_account_that_is_not_there_is_not_found() {
        AccountBalancePostings p = AccountBalancePostings.inBatch(TestDatabase.dataSource());
        assertThat(p.postTransaction(51, BigDecimal.ONE)).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(p.postInterestAndCloseCycle(51, BigDecimal.ONE)).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(p.postPayment(51, BigDecimal.ONE)).isEqualTo(FileCondition.NOT_FOUND);
        assertThat(TestDatabase.jdbc().queryForObject("SELECT count(*) FROM accounts.acctdata", Long.class)).isEqualTo(50L);
    }

    /** CBACT04C.cbl:352-354: interest added to the balance, cycle credit and debit set to zero. */
    @Test
    void post_interest_adds_to_the_balance_and_closes_the_cycle() {
        AccountBalancePostings p = AccountBalancePostings.inBatch(TestDatabase.dataSource());
        setBalances(1, "194.00", "50.25", "-8.25");
        assertThat(p.postInterestAndCloseCycle(1, new BigDecimal("12.34"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(1)).containsExactly("206.34", "0.00", "0.00");
        setBalances(1, "9999999999.99", "1.00", "1.00");
        assertThat(p.postInterestAndCloseCycle(1, new BigDecimal("1.01"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(1)).containsExactly("1.00", "0.00", "0.00");
    }

    /** COBIL00C.cbl:234: COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT; the cycle totals are not touched. */
    @Test
    void post_payment_subtracts_from_the_balance_only() {
        AccountBalancePostings p = AccountBalancePostings.online(TestDatabase.dataSource(), barrier);
        setBalances(3, "147.00", "20.00", "-7.00");
        assertThat(p.postPayment(3, new BigDecimal("147.00"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(3)).containsExactly("0.00", "20.00", "-7.00");
        assertThat(p.postPayment(3, new BigDecimal("0.01"))).isEqualTo(FileCondition.NORMAL);
        assertThat(balances(3)).containsExactly("-0.01", "20.00", "-7.00");
    }

    /** A posting keeps the FILLER bytes of the stored record (D16). */
    @Test
    void a_posting_keeps_the_filler_of_the_record() {
        TestDatabase.jdbc().update("UPDATE accounts.acctdata SET filler_bytes = decode(repeat('f0', 178), 'hex') WHERE acct_id = 4");
        AccountBalancePostings.inBatch(TestDatabase.dataSource()).postTransaction(4, BigDecimal.TEN);
        assertThat(TestDatabase.filler("acctdata", "acct_id", 4)).isEqualTo("f0".repeat(178));
    }

    /** Decision S13: online, a posting is part of the unit of work of the task: a rollback undoes it, a commit keeps it. */
    @Test
    void an_online_posting_belongs_to_the_unit_of_work_of_the_task() {
        TaskUnitOfWork task = TaskUnitOfWork.over(TestDatabase.dataSource());
        AccountBalancePostings p = AccountBalancePostings.online(TestDatabase.dataSource(), barrier);
        assertThat(p.postPayment(1, new BigDecimal("4.00"))).isEqualTo(FileCondition.NORMAL);
        task.rollback();
        assertThat(p.postPayment(1, new BigDecimal("10.00"))).isEqualTo(FileCondition.NORMAL);
        task.end();
        assertThat(balances(1).get(0)).isEqualTo("184.00");
    }

    // ---- the batch window (decision S5)

    @Test
    void online_access_answers_not_open_while_the_batch_window_has_closed_the_files() {
        Accounts accounts = Accounts.online(TestDatabase.dataSource(), barrier);
        Customers customers = Customers.online(TestDatabase.dataSource(), barrier);
        AccountBalancePostings postings = AccountBalancePostings.online(TestDatabase.dataSource(), barrier);
        barrier.close("ACCTDAT");
        assertThat(accounts.readByAccountId(1)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(accounts.browseByAccountId().next()).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(postings.postPayment(1, BigDecimal.ONE)).isEqualTo(FileCondition.NOT_OPEN);
        assertThat(balances(1).get(0)).isEqualTo("194.00");
        assertThat(customers.readByCustomerId(1).condition()).isEqualTo(FileCondition.NORMAL);
        barrier.close("CUSTDAT");
        assertThat(customers.readByCustomerId(1)).isEqualTo(FileResult.none(FileCondition.NOT_OPEN));
        assertThat(AccountBalancePostings.inBatch(TestDatabase.dataSource()).postTransaction(1, BigDecimal.ONE))
                .as("batch does not see the barrier").isEqualTo(FileCondition.NORMAL);
        barrier.open("ACCTDAT");
        assertThat(accounts.readByAccountId(1).condition()).isEqualTo(FileCondition.NORMAL);
    }
}
