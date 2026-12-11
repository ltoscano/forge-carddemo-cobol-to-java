package org.carddemo.transactions.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.transactions.api.Transaction;
import org.carddemo.transactions.api.Transactions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * What context export-import reads of the files of transactions, through the {@code api} package only, on the real
 * database: CBEXPORT reads the transaction master in key order from the first ({@code CBEXPORT.cbl:53-56}, {@code :448}).
 */
class OfferedInterfacesIT {

    @BeforeEach
    void load() {
        TestDatabase.empty();
        TestDatabase.loadTransact(TestDatabase.DALYTRAN);
        TestDatabase.loadTransact(TestDatabase.TRANSACT_INIT);
    }

    /**
     * The 300 transactions of dailytran.txt and the LOW-VALUES record of the master's sample: the latter first, as
     * X'00' is the lowest byte, then the sample in file order (it is in key order).
     */
    @Test
    void browse_by_transaction_id_gives_every_record_in_key_order() {
        List<Transaction> all = TransactionFilesIT.all(Transactions.inBatch(TestDatabase.dataSource()).browseByTransactionId());
        assertThat(all).hasSize(301);
        assertThat(all.get(0).transactionId()).isEqualTo("\0".repeat(16));
        assertThat(all.get(0).amount()).isNull();
        assertThat(all.get(1)).isEqualTo(TransactionFilesIT.FIRST);
        assertThat(all.subList(1, 301).stream().map(Transaction::transactionId)).containsExactlyElementsOf(
                TestDatabase.records(TestDatabase.DALYTRAN, 350).stream().map(r -> TestDatabase.text(r, 0, 16)).toList());
    }

    /** Decision K6: an empty file is end of file at the first read, as a sequential READ (FILE STATUS 10). */
    @Test
    void an_empty_master_is_end_of_file_at_once() {
        TestDatabase.empty();
        assertThat(Transactions.inBatch(TestDatabase.dataSource()).browseByTransactionId().next())
                .isEqualTo(FileResult.none(FileCondition.END_OF_FILE));
    }
}
