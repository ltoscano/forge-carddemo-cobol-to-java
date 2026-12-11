package org.carddemo.sharedcore.file;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Test double of {@link KeyedFile}, in memory, for the unit tests of the core ONLY: it lives in the test sources of
 * shared-core so that no context can use it. The implementation on the real database is tested against the real
 * database, never against this double.
 */
final class InMemoryKeyedFile<K, R> implements KeyedFile<K, R> {

    private final String name;
    private final Function<R, K> keyOf;
    private final Comparator<K> order;
    private final BooleanSupplier open;
    private final TreeMap<K, R> records;
    private final Map<K, Long> sequence;
    private final Map<String, Function<R, ?>> paths = new HashMap<>();
    private long nextSequence;
    private K held;

    InMemoryKeyedFile(String name, Function<R, K> keyOf, Comparator<K> order, BooleanSupplier open) {
        this.name = name;
        this.keyOf = keyOf;
        this.order = order;
        this.open = open;
        this.records = new TreeMap<>(order);
        this.sequence = new TreeMap<>(order);
    }

    /** Declares a non-unique alternate path. */
    <A> void definePath(String pathName, Function<R, A> alternateKeyOf) {
        paths.put(pathName, alternateKeyOf);
    }

    /** BLDINDEX: the order of duplicates restarts from primary-key order (decision S11). */
    void rebuildIndexes() {
        nextSequence = 0;
        for (K k : records.keySet()) {
            sequence.put(k, nextSequence++);
        }
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public FileResult<R> read(K key) {
        if (!open.getAsBoolean()) {
            return FileResult.none(FileCondition.NOT_OPEN);
        }
        R r = records.get(key);
        return r == null ? FileResult.none(FileCondition.NOT_FOUND) : FileResult.of(FileCondition.NORMAL, r);
    }

    @Override
    public FileResult<R> readForUpdate(K key) {
        FileResult<R> r = read(key);
        held = r.condition() == FileCondition.NORMAL ? key : null;
        return r;
    }

    @Override
    public FileCondition rewrite(R record) {
        if (!open.getAsBoolean()) {
            return FileCondition.NOT_OPEN;
        }
        if (held == null || order.compare(held, keyOf.apply(record)) != 0) {
            return FileCondition.INVALID_REQUEST;
        }
        records.put(held, record);
        held = null;
        return FileCondition.NORMAL;
    }

    @Override
    public FileCondition deleteHeld() {
        if (held == null) {
            return FileCondition.INVALID_REQUEST;
        }
        records.remove(held);
        sequence.remove(held);
        held = null;
        return FileCondition.NORMAL;
    }

    @Override
    public FileCondition delete(K key) {
        if (!open.getAsBoolean()) {
            return FileCondition.NOT_OPEN;
        }
        sequence.remove(key);
        return records.remove(key) == null ? FileCondition.NOT_FOUND : FileCondition.NORMAL;
    }

    @Override
    public FileCondition write(R record) {
        if (!open.getAsBoolean()) {
            return FileCondition.NOT_OPEN;
        }
        K k = keyOf.apply(record);
        if (records.containsKey(k)) {
            return FileCondition.DUPLICATE_KEY;
        }
        records.put(k, record);
        sequence.put(k, nextSequence++);
        return FileCondition.NORMAL;
    }

    @Override
    public Browse<R> startBrowse(K key, StartMode mode) {
        return new ListBrowse<>(new ArrayList<>(records.values()), r -> order.compare(keyOf.apply(r), key), mode, open, false);
    }

    /** In key order from the first; END_OF_FILE at once on an empty file (decision K6). */
    @Override
    public Browse<R> browseFromTheFirst() {
        return new ListBrowse<>(new ArrayList<>(records.values()), r -> 0, StartMode.GREATER_OR_EQUAL, open, true);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <A> KeyedFile<A, R> alternatePath(String pathName, Class<A> keyType) {
        Function<R, A> alt = (Function<R, A>) paths.get(pathName);
        if (alt == null) {
            throw new IllegalArgumentException("no path " + pathName);
        }
        return new Path<>(alt);
    }

    /** A non-unique alternate path: ordered by (alternate key, insertion sequence since the last rebuild). */
    private final class Path<A> implements KeyedFile<A, R> {
        private final Function<R, A> alt;

        Path(Function<R, A> alt) {
            this.alt = alt;
        }

        @SuppressWarnings("unchecked")
        private int compareAlt(A a, A b) {
            return ((Comparator<A>) (Comparator<?>) order).compare(a, b);
        }

        private List<R> ordered() {
            List<R> all = new ArrayList<>(records.values());
            all.sort(Comparator.<R, A>comparing(alt, this::compareAlt).thenComparing(r -> sequence.get(keyOf.apply(r))));
            return all;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public FileResult<R> read(A key) {
            if (!open.getAsBoolean()) {
                return FileResult.none(FileCondition.NOT_OPEN);
            }
            List<R> same = ordered().stream().filter(r -> compareAlt(alt.apply(r), key) == 0).toList();
            if (same.isEmpty()) {
                return FileResult.none(FileCondition.NOT_FOUND);
            }
            return FileResult.of(same.size() > 1 ? FileCondition.DUPLICATE_ALTERNATE_KEY : FileCondition.NORMAL, same.get(0));
        }

        @Override
        public Browse<R> startBrowse(A key, StartMode mode) {
            return new ListBrowse<>(ordered(), r -> compareAlt(alt.apply(r), key), mode, open, false);
        }

        @Override
        public FileResult<R> readForUpdate(A key) {
            throw new UnsupportedOperationException("not needed by the core tests");
        }

        @Override
        public FileCondition rewrite(R record) {
            throw new UnsupportedOperationException("not needed by the core tests");
        }

        @Override
        public FileCondition deleteHeld() {
            throw new UnsupportedOperationException("not needed by the core tests");
        }

        @Override
        public FileCondition delete(A key) {
            throw new UnsupportedOperationException("not needed by the core tests");
        }

        @Override
        public FileCondition write(R record) {
            throw new UnsupportedOperationException("not needed by the core tests");
        }

        @Override
        public <B> KeyedFile<B, R> alternatePath(String pathName, Class<B> keyType) {
            throw new UnsupportedOperationException();
        }
    }

    /** A browse over records in order; reversing direction returns the record last returned again. */
    private static final class ListBrowse<R> implements Browse<R> {
        private final List<R> rows;
        private final BooleanSupplier open;
        private int index;
        private int last = -1;
        private boolean forward = true;

        private final boolean fromTheFirst;

        ListBrowse(List<R> rows, Function<R, Integer> compareToStart, StartMode mode, BooleanSupplier open, boolean fromTheFirst) {
            this.rows = rows;
            this.open = open;
            this.fromTheFirst = fromTheFirst;
            int i = 0;
            while (i < rows.size() && compareToStart.apply(rows.get(i)) < 0) {
                i++;
            }
            boolean found = i < rows.size() && (mode == StartMode.GREATER_OR_EQUAL || compareToStart.apply(rows.get(i)) == 0);
            this.index = found ? i : -2;
        }

        @Override
        public FileResult<R> next() {
            return step(true);
        }

        @Override
        public FileResult<R> previous() {
            return step(false);
        }

        private FileResult<R> step(boolean next) {
            if (!open.getAsBoolean()) {
                return FileResult.none(FileCondition.NOT_OPEN);
            }
            if (index == -2) {
                return FileResult.none(fromTheFirst ? FileCondition.END_OF_FILE : FileCondition.NOT_FOUND);
            }
            int i;
            if (last < 0) {
                i = index;
            } else if (next != forward) {
                i = last;
            } else {
                i = next ? last + 1 : last - 1;
            }
            forward = next;
            if (i < 0 || i >= rows.size()) {
                return FileResult.none(FileCondition.END_OF_FILE);
            }
            last = i;
            return FileResult.of(FileCondition.NORMAL, rows.get(i));
        }

        @Override
        public void close() {
        }
    }

    Optional<R> peek(K key) {
        return Optional.ofNullable(records.get(key));
    }
}
