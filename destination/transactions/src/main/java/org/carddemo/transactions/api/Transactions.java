package org.carddemo.transactions.api;

import javax.sql.DataSource;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.transactions.data.TransactionsOffered;

/**
 * Reading the transaction master (AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS, owned by context transactions) for context
 * export-import (bounded-contexts/interfaces.md, row 9). Read only. Results carry the condition the program tests.
 */
public interface Transactions {

    /**
     * Every transaction in transaction-id order (EBCDIC, decision S3), from the first, as the sequential READ of
     * CBEXPORT reads it ({@code app/cbl/CBEXPORT.cbl:53-56}, {@code :448}): END_OF_FILE at the end, and at once on an
     * empty file (decision K6).
     */
    Browse<Transaction> browseByTransactionId();

    /**
     * For a batch step (CBEXPORT, DD name TRANSACT): the file is always open (the batch window concerns online
     * access only).
     */
    static Transactions inBatch(DataSource database) {
        return TransactionsOffered.transactions(database);
    }
}
