package org.carddemo.accounts.api;

import java.math.BigDecimal;
import javax.sql.DataSource;
import org.carddemo.accounts.data.AccountsOffered;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileCondition;

/**
 * The only writes of another context on the account master (interfaces.md, row 11; decision C3, refined by F14):
 * three operations, one per business meaning found in the programs, instead of a generic update. Each reads the
 * account for update, changes it as the COBOL does (amounts stored with {@code Store.move} into S9(10)V99: digits
 * beyond the picture are lost, as without ON SIZE ERROR), and rewrites it, in the unit of work of the caller.
 * Result: NORMAL, NOT_FOUND (the program's INVALID KEY or NOTFND branch), NOT_OPEN online while the file is closed.
 */
public interface AccountBalancePostings {

    /**
     * Posting of a daily transaction, CBTRN02C ({@code app/cbl/CBTRN02C.cbl:547-552}): the amount is added to the
     * current balance, and to the cycle credit if it is zero or positive, otherwise to the cycle debit (a negative
     * amount added: the debit grows negative).
     */
    FileCondition postTransaction(long accountId, BigDecimal amount);

    /**
     * Interest posting at the end of a cycle, CBACT04C ({@code app/cbl/CBACT04C.cbl:351-353}): the total interest of
     * the account is added to the current balance, and cycle credit and cycle debit are set to zero.
     */
    FileCondition postInterestAndCloseCycle(long accountId, BigDecimal totalInterest);

    /**
     * Bill payment, COBIL00C ({@code app/cbl/COBIL00C.cbl:234}, READ UPDATE at {@code :345}, REWRITE at {@code :379}):
     * the amount is subtracted from the current balance; the cycle totals are not changed.
     */
    FileCondition postPayment(long accountId, BigDecimal amount);

    /** For a batch step (ACCTFILE of CBTRN02C, CBACT04C): the file is always open; every rewrite is durable when made (F9). */
    static AccountBalancePostings inBatch(DataSource database) {
        return AccountsOffered.postings(database, null);
    }

    /**
     * For an online task (ACCTDAT of COBIL00C): NOT_OPEN while the batch window has closed ACCTDAT (decision S5); the
     * posting belongs to the unit of work of the task (S13).
     */
    static AccountBalancePostings online(DataSource database, FileBarrier barrier) {
        return AccountsOffered.postings(database, java.util.Objects.requireNonNull(barrier, "barrier"));
    }
}
