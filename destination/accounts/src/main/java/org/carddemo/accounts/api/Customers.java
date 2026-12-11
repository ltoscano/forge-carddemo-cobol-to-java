package org.carddemo.accounts.api;

import javax.sql.DataSource;
import org.carddemo.accounts.data.AccountsOffered;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.FileResult;

/**
 * Reading the customer master (AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS) for authorizations and export-import (interfaces.md,
 * rows 3, 6), and for transactions: CBTRN01C reads CUSTFILE by key ({@code app/cbl/CBTRN01C.cbl:34}).
 */
public interface Customers {

    /** READ by customer id: COPAUA0C ({@code app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:573}), COPAUS0C ({@code COPAUS0C.cbl:920}). */
    FileResult<Customer> readByCustomerId(long customerId);

    /** Every customer in customer-id order, from the first: CBEXPORT ({@code app/cbl/CBEXPORT.cbl:260}). */
    Browse<Customer> browseByCustomerId();

    /** For a batch step (CUSTFILE of CBTRN01C, CBEXPORT): the file is always open. */
    static Customers inBatch(DataSource database) {
        return AccountsOffered.customers(database, null);
    }

    /** For an online task: CUSTDAT answers NOT_OPEN while the batch window has closed it (decision S5). */
    static Customers online(DataSource database, FileBarrier barrier) {
        return AccountsOffered.customers(database, java.util.Objects.requireNonNull(barrier, "barrier"));
    }
}
