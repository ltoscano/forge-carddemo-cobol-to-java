package org.carddemo.transactions.data;

import javax.sql.DataSource;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.api.Transactions;
import org.carddemo.sharedcore.file.KeyedFile;

/** The implementation of the {@code api} package: what other contexts read of the files of transactions. */
public final class TransactionsOffered {

    /** The DD name of the transaction master in CBEXPORT ({@code legacy/app/cbl/CBEXPORT.cbl:53}). */
    static final String CBEXPORT_DD = "TRANSACT";

    private TransactionsOffered() {
    }

    public static Transactions transactions(DataSource database) {
        KeyedFile<String, Transaction> file = TransactionFiles.transact(database, CBEXPORT_DD);
        return () -> TransactionFiles.fromTheFirst(file);
    }
}
