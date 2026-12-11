package org.carddemo.accounts.data;

import java.math.BigDecimal;
import java.util.function.UnaryOperator;
import javax.sql.DataSource;
import org.carddemo.accounts.api.Account;
import org.carddemo.accounts.api.AccountBalancePostings;
import org.carddemo.accounts.api.Accounts;
import org.carddemo.accounts.api.Customer;
import org.carddemo.accounts.api.Customers;
import org.carddemo.sharedcore.codec.FieldType;
import org.carddemo.sharedcore.codec.Store;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.profile.CompilerProfile;

/** The implementations of the {@code api} package: what other contexts read and post on the files of accounts. */
public final class AccountsOffered {

    /** Names of the online files ({@code legacy/app/csd/CARDDEMO.CSD:1, 50}): the barrier of S5 closes them one by one. */
    static final String ACCTDAT = "ACCTDAT";
    static final String CUSTDAT = "CUSTDAT";
    /** DD names of the batch steps (CBACT04C, CBTRN01C, CBTRN02C, CBEXPORT: {@code SELECT ... ASSIGN TO ACCTFILE / CUSTFILE}). */
    static final String ACCTFILE = "ACCTFILE";
    static final String CUSTFILE = "CUSTFILE";

    /** ACCT-CURR-BAL, ACCT-CURR-CYC-CREDIT, ACCT-CURR-CYC-DEBIT: PIC S9(10)V99 ({@code legacy/app/cpy/CVACT01Y.cpy:7, 13-14}). */
    static final FieldType S9_10_V99 = FieldType.of("S9(10)V99", Usage.DISPLAY);

    private AccountsOffered() {
    }

    private static KeyedFile<Long, Account> acctData(DataSource database, FileBarrier barrierOrNull) {
        return barrierOrNull == null ? AccountFiles.acctData(database, ACCTFILE) : AccountFiles.acctData(database, ACCTDAT, barrierOrNull);
    }

    public static Accounts accounts(DataSource database, FileBarrier barrierOrNull) {
        KeyedFile<Long, Account> file = acctData(database, barrierOrNull);
        return new Accounts() {
            @Override
            public FileResult<Account> readByAccountId(long accountId) {
                return file.read(accountId);
            }

            @Override
            public Browse<Account> browseByAccountId() {
                return AccountFiles.fromTheFirst(file);
            }
        };
    }

    public static Customers customers(DataSource database, FileBarrier barrierOrNull) {
        KeyedFile<Long, Customer> file = barrierOrNull == null
                ? AccountFiles.custData(database, CUSTFILE) : AccountFiles.custData(database, CUSTDAT, barrierOrNull);
        return new Customers() {
            @Override
            public FileResult<Customer> readByCustomerId(long customerId) {
                return file.read(customerId);
            }

            @Override
            public Browse<Customer> browseByCustomerId() {
                return AccountFiles.fromTheFirst(file);
            }
        };
    }

    public static AccountBalancePostings postings(DataSource database, FileBarrier barrierOrNull) {
        KeyedFile<Long, Account> file = acctData(database, barrierOrNull);
        return new AccountBalancePostings() {

            /** CBTRN02C 2800-UPDATE-ACCOUNT-REC ({@code legacy/app/cbl/CBTRN02C.cbl:545-552}). */
            @Override
            public FileCondition postTransaction(long accountId, BigDecimal amount) {
                return post(file, accountId, a -> {
                    // ADD DALYTRAN-AMT TO ACCT-CURR-BAL
                    BigDecimal currBal = add(a.currentBalance(), amount);
                    BigDecimal cycCredit = a.currentCycleCredit();
                    BigDecimal cycDebit = a.currentCycleDebit();
                    // IF DALYTRAN-AMT >= 0 ADD DALYTRAN-AMT TO ACCT-CURR-CYC-CREDIT ELSE ADD ... TO ACCT-CURR-CYC-DEBIT
                    if (amount.signum() >= 0) {
                        cycCredit = add(cycCredit, amount);
                    } else {
                        cycDebit = add(cycDebit, amount);
                    }
                    return with(a, currBal, cycCredit, cycDebit);
                });
            }

            /** CBACT04C 1050-UPDATE-ACCOUNT ({@code legacy/app/cbl/CBACT04C.cbl:350-354}). */
            @Override
            public FileCondition postInterestAndCloseCycle(long accountId, BigDecimal totalInterest) {
                return post(file, accountId, a -> {
                    // ADD WS-TOTAL-INT TO ACCT-CURR-BAL; MOVE 0 TO ACCT-CURR-CYC-CREDIT; MOVE 0 TO ACCT-CURR-CYC-DEBIT
                    BigDecimal zero = store(BigDecimal.ZERO);
                    return with(a, add(a.currentBalance(), totalInterest), zero, zero);
                });
            }

            /** COBIL00C ({@code legacy/app/cbl/COBIL00C.cbl:234}): COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT. */
            @Override
            public FileCondition postPayment(long accountId, BigDecimal amount) {
                return post(file, accountId, a -> with(a, store(a.currentBalance().subtract(amount)), a.currentCycleCredit(),
                        a.currentCycleDebit()));
            }
        };
    }

    /**
     * READ (UPDATE), the change, REWRITE. A condition other than NORMAL on the read is the answer (NOT_FOUND: the
     * INVALID KEY or NOTFND branch of the program; NOT_OPEN online while the batch window has closed ACCTDAT), and
     * nothing is written.
     */
    private static FileCondition post(KeyedFile<Long, Account> file, long accountId, UnaryOperator<Account> change) {
        FileResult<Account> read = file.readForUpdate(accountId);
        if (read.condition() != FileCondition.NORMAL) {
            return read.condition();
        }
        return file.rewrite(change.apply(read.record().orElseThrow()));
    }

    /** ADD a TO b, no ROUNDED, no ON SIZE ERROR: what S9(10)V99 holds of the exact sum. */
    private static BigDecimal add(BigDecimal field, BigDecimal amount) {
        return store(field.add(amount));
    }

    private static BigDecimal store(BigDecimal exact) {
        return Store.move(exact, S9_10_V99, CompilerProfile.PROVISIONAL);
    }

    private static Account with(Account a, BigDecimal currentBalance, BigDecimal currentCycleCredit, BigDecimal currentCycleDebit) {
        return new Account(a.accountId(), a.activeStatus(), currentBalance, a.creditLimit(), a.cashCreditLimit(), a.openDate(),
                a.expirationDate(), a.reissueDate(), currentCycleCredit, currentCycleDebit, a.addressZip(), a.groupId());
    }
}
