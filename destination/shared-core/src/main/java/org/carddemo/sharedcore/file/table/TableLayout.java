package org.carddemo.sharedcore.file.table;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.springframework.jdbc.core.RowMapper;

/**
 * How one table of the loader ({@code data/tables.json}, migrations V2 and V4 of module loader) holds the records of
 * one keyed file (VSAM KSDS): its key, its alternate index if it has one, the columns of the record and how a record
 * maps to them, and the bytes without a column. A context writes one layout per file it owns and gets a
 * {@link KeyedTable} from it; the columns and keys are those of {@code data/tables.json} for the table.
 *
 * @param table         {@code schema.table}
 * @param key           the primary key (RECORD KEY of the KSDS)
 * @param keyOf         the key of a record
 * @param alternate     the non-unique alternate index, or null when the file has none (only CARDDATA, CARDXREF and
 *                      TRANSACT have one, each over a table with {@code ins_seq}: decision S11)
 * @param columns       the columns of the record, in record order; the key columns among them
 * @param mapper        a row selected with {@code columns} first, in that order, to a record
 * @param values        the values of a record for {@code columns}, in that order: text as the field decodes it
 *                      (written through {@link org.carddemo.sharedcore.codec.ColumnText}), numbers as they are
 * @param fillerOnWrite the bytes without a column ({@code filler_bytes}, decision D16, migration V4) of a record
 *                      written by WRITE, or null when the table has no such column (USRSEC holds its FILLER in a
 *                      field column). A REWRITE keeps the stored bytes (decision K4)
 */
public record TableLayout<K, R>(String table, TableKey<K> key, Function<R, K> keyOf, AlternateIndex<?, R> alternate,
        List<String> columns, RowMapper<R> mapper, Function<R, Object[]> values, byte[] fillerOnWrite) {

    /** The column of the bytes without a column (decision D16, migration V4). */
    public static final String FILLER = "filler_bytes";

    /** The insertion sequence of an alternate index (decision S11, migration V2). */
    public static final String SEQUENCE = "ins_seq";

    public TableLayout {
        columns = List.copyOf(columns);
        fillerOnWrite = fillerOnWrite == null ? null : fillerOnWrite.clone();
        List<String> needed = new ArrayList<>(key.columns());
        if (alternate != null) {
            needed.addAll(alternate.key().columns());
        }
        for (String c : needed) {
            if (!columns.contains(c)) {
                throw new IllegalArgumentException(table + ": the key column " + c + " is not among the columns");
            }
        }
    }

    /**
     * The alternate index of a file: a non-unique key over the same records, whose duplicates come in the order
     * they were inserted since the index was last rebuilt (decision S11: the column {@code ins_seq}).
     *
     * @param key   the alternate key (XREF-ACCT-ID, CARD-ACCT-ID, TRAN-PROC-TS)
     * @param keyOf the alternate key of a record
     */
    public record AlternateIndex<A, R>(TableKey<A> key, Function<R, A> keyOf) {
    }

    @Override
    public byte[] fillerOnWrite() {
        return fillerOnWrite == null ? null : fillerOnWrite.clone();
    }

    /**
     * A record of a table with the bytes it keeps without a column ({@code filler_bytes}, decision D16), in offset
     * order: what {@link #withFiller()} reads.
     */
    public record WithFiller<R>(R record, byte[] filler) {

        public WithFiller {
            filler = filler == null ? null : filler.clone();
        }

        @Override
        public byte[] filler() {
            return filler == null ? null : filler.clone();
        }
    }

    /**
     * The same table, each record read together with its FILLER bytes ({@code filler_bytes}, decision D16), for a
     * program that shows the whole record where the record type carries no FILLER: {@code DISPLAY CARD-XREF-RECORD}
     * ({@code legacy/app/cbl/CBACT03C.cbl:78}) shows the bytes of the FILLER as the file holds them. Only for a layout
     * whose FILLER is outside the record type ({@code fillerOnWrite} given); a layout that lists
     * {@link #FILLER} among its columns already reads it. A WRITE or REWRITE through it stores the FILLER it is given.
     */
    public TableLayout<K, WithFiller<R>> withFiller() {
        if (fillerOnWrite == null) {
            throw new IllegalStateException(table + ": its records carry no FILLER outside the record type");
        }
        List<String> withFiller = new ArrayList<>(columns);
        withFiller.add(FILLER);
        int fillerAt = withFiller.size();          // 1-based: right after the columns, before the insertion sequence
        RowMapper<R> recordOf = mapper;
        Function<R, Object[]> valuesOf = values;
        return new TableLayout<>(table, key, w -> keyOf.apply(w.record()), alternateWithFiller(alternate), withFiller,
                (rs, i) -> new WithFiller<>(recordOf.mapRow(rs, i), rs.getBytes(fillerAt)),
                w -> {
                    Object[] v = valuesOf.apply(w.record());
                    Object[] out = java.util.Arrays.copyOf(v, v.length + 1);
                    out[v.length] = w.filler();
                    return out;
                },
                null);
    }

    private static <A, R> AlternateIndex<A, WithFiller<R>> alternateWithFiller(AlternateIndex<A, R> index) {
        return index == null ? null : new AlternateIndex<>(index.key(), w -> index.keyOf().apply(w.record()));
    }

    /** What is selected for a record: the columns, then the insertion sequence when there is one. */
    String selectList() {
        return String.join(", ", columns) + (alternate == null ? "" : ", " + SEQUENCE);
    }

    /** The columns a REWRITE sets (all but the key), with their positions in {@code columns}. */
    List<Integer> nonKeyColumns() {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            if (!key.columns().contains(columns.get(i))) {
                out.add(i);
            }
        }
        return out;
    }
}
