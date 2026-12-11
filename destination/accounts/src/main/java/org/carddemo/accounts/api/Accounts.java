package org.carddemo.accounts.api;

import javax.sql.DataSource;
import org.carddemo.accounts.data.AccountsOffered;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileResult;

/** Reading the account master (AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS) for authorizations, export-import, transactions (interfaces.md, rows 2, 5, 10). */
public interface Accounts {

    /**
     * READ by account id: COPAUA0C ({@code app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:525}), COPAUS0C
     * ({@code COPAUS0C.cbl:869}), CBACT04C ({@code app/cbl/CBACT04C.cbl:373}), CBTRN02C ({@code CBTRN02C.cbl:395}),
     * COBIL00C ({@code COBIL00C.cbl:345}, to show the balance). NORMAL or NOT_FOUND (NOT_OPEN online while closed).
     */
    FileResult<Account> readByAccountId(long accountId);

    /** Every account in account-id order, from the first: CBEXPORT ({@code CBEXPORT.cbl:329}). */
    Browse<Account> browseByAccountId();

    /** For a batch step (ACCTFILE of CBACT04C, CBTRN01C, CBTRN02C, CBEXPORT): the file is always open. */
    static Accounts inBatch(DataSource database) {
        return AccountsOffered.accounts(database, null);
    }

    /** For an online task: ACCTDAT answers NOT_OPEN while the batch window has closed it (decision S5, {@code legacy/app/jcl/CLOSEFIL.jcl}). */
    static Accounts online(DataSource database, FileBarrier barrier) {
        return AccountsOffered.accounts(database, java.util.Objects.requireNonNull(barrier, "barrier"));
    }
}
