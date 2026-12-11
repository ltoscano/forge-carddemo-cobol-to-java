package org.carddemo.transactions.data;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.ColumnText;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.table.KeyedTable;
import org.carddemo.sharedcore.file.table.TableKey;
import org.carddemo.sharedcore.file.table.TableLayout;
import org.carddemo.sharedcore.file.table.TableLayout.AlternateIndex;
import org.carddemo.transactions.api.Transaction;

/**
 * The five keyed files context transactions owns, as its programs use them, on the tables of the loader
 * ({@code data/tables.json}, migrations V2 and V4), through the keyed table of the shared core ({@link KeyedTable}).
 *
 * <ul>
 *   <li>AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS, record {@code CVTRA05Y:TRAN-RECORD}, in {@code transactions.transact}:
 *       key TRAN-ID; alternate index AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX on TRAN-PROC-TS ({@code legacy/app/jcl/TRANIDX.jcl},
 *       no program reads through it). Names: TRANSACT online ({@code legacy/app/csd/CARDDEMO.CSD:76}) and in
 *       CBEXPORT, TRANFILE in CBTRN01C and CBTRN02C.</li>
 *   <li>AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS, {@code CVTRA01Y:TRAN-CAT-BAL-RECORD}, {@code transactions.tcatbalf}: key
 *       TRAN-CAT-KEY (account 9(11), type X(2), category 9(4)). Name TCATBALF (CBACT04C, CBTRN02C).</li>
 *   <li>AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS, {@code CVTRA02Y:DIS-GROUP-RECORD}, {@code transactions.discgrp}: key
 *       DIS-GROUP-KEY (group X(10), type X(2), category 9(4)). Name DISCGRP (CBACT04C).</li>
 *   <li>AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS, {@code CVTRA03Y:TRAN-TYPE-RECORD}, {@code transactions.trantype}: key
 *       TRAN-TYPE. Name TRANTYPE (CBTRN03C).</li>
 *   <li>AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS, {@code CVTRA04Y:TRAN-CAT-RECORD}, {@code transactions.trancatg}: key
 *       TRAN-CAT-KEY (type X(2), category 9(4)). Name TRANCATG (CBTRN03C).</li>
 * </ul>
 *
 * <p>Every record carries its FILLER, and the {@code filler_bytes} column is one of the columns of the layout: a
 * WRITE or REWRITE stores the FILLER the program holds, as the program writes its whole record (no fixed
 * {@code fillerOnWrite}). The keys compare by field type (decision S3: EBCDIC for X, by value for 9) through
 * {@link TableKey}. Only TRANSACT is a CICS file: without a barrier a file is used by a batch step; with one, by an
 * online task, and it answers NOT_OPEN while the batch window has closed TRANSACT ({@code legacy/app/jcl/CLOSEFIL.jcl:26},
 * decision S5). The sequential files of the context (DALYTRAN, DALYREJS, SYSTRAN, TRANREPT, TRANSACT.DALY, DATEPARM)
 * are datasets of the job step, read and written through {@link org.carddemo.sharedcore.batch.SequentialFile}: they
 * have no table.
 */
public final class TransactionFiles {

    /** The CICS file name of the transaction master ({@code legacy/app/csd/CARDDEMO.CSD:76}). */
    public static final String TRANSACT = "TRANSACT";

    static final TableLayout<String, Transaction> TRAN_RECORD = new TableLayout<>("transactions.transact",
            TableKey.character("tran_id", 16), Transaction::transactionId,
            new AlternateIndex<>(TableKey.character("tran_proc_ts", 26), Transaction::processingTimestamp),
            List.of("tran_id", "tran_type_cd", "tran_cat_cd", "tran_source", "tran_desc", "tran_amt", "tran_merchant_id",
                    "tran_merchant_name", "tran_merchant_city", "tran_merchant_zip", "tran_card_num", "tran_orig_ts",
                    "tran_proc_ts", TableLayout.FILLER),
            (rs, i) -> new Transaction(text(rs, 1), text(rs, 2), integerOrNull(rs, 3), text(rs, 4), text(rs, 5),
                    rs.getBigDecimal(6), longOrNull(rs, 7), text(rs, 8), text(rs, 9), text(rs, 10), text(rs, 11),
                    text(rs, 12), text(rs, 13), filler(rs, 14)),
            t -> new Object[] {t.transactionId(), t.typeCode(), t.categoryCode(), t.source(), t.description(), t.amount(),
                    t.merchantId(), t.merchantName(), t.merchantCity(), t.merchantZip(), t.cardNumber(), t.originTimestamp(),
                    t.processingTimestamp(), fillerBytes(t.filler(), Transaction.FILLER_LENGTH)},
            null);

    static final TableLayout<TranCatBalRecord.Key, TranCatBalRecord> TRAN_CAT_BAL_RECORD = new TableLayout<>("transactions.tcatbalf",
            TableKey.of(TranCatBalRecord.Key.class, k -> List.of(k.trancatAcctId(), k.trancatTypeCd(), k.trancatCd()),
                    TableKey.Part.numeric("trancat_acct_id", 11), TableKey.Part.character("trancat_type_cd", 2),
                    TableKey.Part.numeric("trancat_cd", 4)),
            TranCatBalRecord::key, null,
            List.of("trancat_acct_id", "trancat_type_cd", "trancat_cd", "tran_cat_bal", TableLayout.FILLER),
            (rs, i) -> new TranCatBalRecord(new TranCatBalRecord.Key(rs.getLong(1), text(rs, 2), rs.getInt(3)),
                    rs.getBigDecimal(4), filler(rs, 5)),
            r -> new Object[] {r.key().trancatAcctId(), r.key().trancatTypeCd(), r.key().trancatCd(), r.tranCatBal(),
                    fillerBytes(r.filler(), TranCatBalRecord.FILLER_LENGTH)},
            null);

    static final TableLayout<DisGroupRecord.Key, DisGroupRecord> DIS_GROUP_RECORD = new TableLayout<>("transactions.discgrp",
            TableKey.of(DisGroupRecord.Key.class, k -> List.of(k.disAcctGroupId(), k.disTranTypeCd(), k.disTranCatCd()),
                    TableKey.Part.character("dis_acct_group_id", 10), TableKey.Part.character("dis_tran_type_cd", 2),
                    TableKey.Part.numeric("dis_tran_cat_cd", 4)),
            DisGroupRecord::key, null,
            List.of("dis_acct_group_id", "dis_tran_type_cd", "dis_tran_cat_cd", "dis_int_rate", TableLayout.FILLER),
            (rs, i) -> new DisGroupRecord(new DisGroupRecord.Key(text(rs, 1), text(rs, 2), rs.getInt(3)),
                    rs.getBigDecimal(4), filler(rs, 5)),
            r -> new Object[] {r.key().disAcctGroupId(), r.key().disTranTypeCd(), r.key().disTranCatCd(), r.disIntRate(),
                    fillerBytes(r.filler(), DisGroupRecord.FILLER_LENGTH)},
            null);

    static final TableLayout<String, TranTypeRecord> TRAN_TYPE_RECORD = new TableLayout<>("transactions.trantype",
            TableKey.character("tran_type", 2), TranTypeRecord::tranType, null,
            List.of("tran_type", "tran_type_desc", TableLayout.FILLER),
            (rs, i) -> new TranTypeRecord(text(rs, 1), text(rs, 2), filler(rs, 3)),
            r -> new Object[] {r.tranType(), r.tranTypeDesc(), fillerBytes(r.filler(), TranTypeRecord.FILLER_LENGTH)},
            null);

    static final TableLayout<TranCatRecord.Key, TranCatRecord> TRAN_CAT_RECORD = new TableLayout<>("transactions.trancatg",
            TableKey.of(TranCatRecord.Key.class, k -> List.of(k.tranTypeCd(), k.tranCatCd()),
                    TableKey.Part.character("tran_type_cd", 2), TableKey.Part.numeric("tran_cat_cd", 4)),
            TranCatRecord::key, null,
            List.of("tran_type_cd", "tran_cat_cd", "tran_cat_type_desc", TableLayout.FILLER),
            (rs, i) -> new TranCatRecord(new TranCatRecord.Key(text(rs, 1), rs.getInt(2)), text(rs, 3), filler(rs, 4)),
            r -> new Object[] {r.key().tranTypeCd(), r.key().tranCatCd(), r.tranCatTypeDesc(),
                    fillerBytes(r.filler(), TranCatRecord.FILLER_LENGTH)},
            null);

    private TransactionFiles() {
    }

    /** The transaction master for a batch step, under the DD name of the program (TRANFILE, TRANSACT). */
    public static KeyedFile<String, Transaction> transact(DataSource database, String ddName) {
        return new KeyedTable<>(database, TRAN_RECORD, ddName, null);
    }

    /** The transaction master for an online task, under its CICS file name ({@link #TRANSACT}). */
    public static KeyedFile<String, Transaction> transact(DataSource database, String fileName, FileBarrier barrier) {
        return new KeyedTable<>(database, TRAN_RECORD, fileName, java.util.Objects.requireNonNull(barrier, "barrier"));
    }

    /** The transaction category balances for a batch step (TCATBALF). */
    public static KeyedFile<TranCatBalRecord.Key, TranCatBalRecord> tranCatBal(DataSource database, String ddName) {
        return new KeyedTable<>(database, TRAN_CAT_BAL_RECORD, ddName, null);
    }

    /** The disclosure groups for a batch step (DISCGRP). */
    public static KeyedFile<DisGroupRecord.Key, DisGroupRecord> disGroup(DataSource database, String ddName) {
        return new KeyedTable<>(database, DIS_GROUP_RECORD, ddName, null);
    }

    /** The transaction types for a batch step (TRANTYPE). */
    public static KeyedFile<String, TranTypeRecord> tranType(DataSource database, String ddName) {
        return new KeyedTable<>(database, TRAN_TYPE_RECORD, ddName, null);
    }

    /** The transaction categories for a batch step (TRANCATG). */
    public static KeyedFile<TranCatRecord.Key, TranCatRecord> tranCat(DataSource database, String ddName) {
        return new KeyedTable<>(database, TRAN_CAT_RECORD, ddName, null);
    }

    /**
     * Every record of a file in key order from the first, as a sequential READ (ACCESS SEQUENTIAL, no START) reads
     * it: END_OF_FILE at the end, and at once on an empty file (decision K6).
     */
    public static <K, R> Browse<R> fromTheFirst(KeyedFile<K, R> file) {
        return KeyedTable.fromTheFirst(file);
    }

    private static String text(ResultSet rs, int column) throws SQLException {
        return ColumnText.fromColumn(rs.getString(column));
    }

    /** A numeric field that may be LOW-VALUES (NULL, decision D15): only the three of TRAN-RECORD. */
    private static Integer integerOrNull(ResultSet rs, int column) throws SQLException {
        BigDecimal v = rs.getBigDecimal(column);
        return v == null ? null : v.intValueExact();
    }

    private static Long longOrNull(ResultSet rs, int column) throws SQLException {
        BigDecimal v = rs.getBigDecimal(column);
        return v == null ? null : v.longValueExact();
    }

    /** The FILLER bytes of a row as cp037 characters, one per byte. */
    private static String filler(ResultSet rs, int column) throws SQLException {
        return CodePage.CP037.decode(rs.getBytes(column));
    }

    /**
     * The FILLER of a record as the bytes the column keeps: exactly its length, because the record has a fixed length
     * and the unloader gives the bytes back as they are (decision D16).
     */
    static byte[] fillerBytes(String filler, int length) {
        if (filler == null || filler.length() != length) {
            throw new IllegalArgumentException("FILLER has " + length + " characters, not "
                    + (filler == null ? "none" : String.valueOf(filler.length())));
        }
        return CodePage.CP037.encode(filler);
    }
}
