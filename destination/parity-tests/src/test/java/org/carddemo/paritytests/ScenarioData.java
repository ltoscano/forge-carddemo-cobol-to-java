package org.carddemo.paritytests;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.loader.TableMap.Table;
import org.carddemo.paritytests.MethodData.Key;
import org.carddemo.paritytests.MethodData.Store;
import org.carddemo.paritytests.Records.Field;
import org.carddemo.paritytests.Records.Layout;
import org.carddemo.sharedcore.codec.CodePage;
import tools.jackson.databind.JsonNode;

/**
 * The data of a scenario: where a store it names is kept in the destination, the records it gives (built through the
 * codec from the legacy sample when the key exists there, otherwise from an empty record), and the records found
 * after the run. The hierarchical database is the segment tables of its data access ({@link ScenarioSegments}). A
 * store with no place in the destination (a file without a field layout) cannot be set up: the scenario says so
 * (decision P9).
 */
final class ScenarioData {

    private ScenarioData() {
    }

    /**
     * Where a store is: a table of a keyed file, a legacy SQL table, a sequential file of a batch step, or the segment
     * tables of the hierarchical database.
     */
    sealed interface Place permits KeyedTable, SqlTable, SeqFile, Segments {
    }

    record KeyedTable(Store store, Table table, Layout layout) implements Place {
    }

    record SqlTable(Store store, String qualifiedName) implements Place {
    }

    record SeqFile(Store store, String dd, Layout layout) implements Place {
    }

    /** The hierarchical database DBPAUTP0: the segment a row names is in the row ({@link ScenarioSegments}). */
    record Segments(Store store) implements Place {
    }

    /** The place of a store, or the reason it has none. */
    static Object place(String storeName, String program, Optional<List<ReferenceCase.DdFile>> batchFiles) {
        if (storeName == null) {
            return "a data row names no store";
        }
        Optional<ReferenceCase.DdFile> dd = batchFiles.flatMap(fs -> fs.stream().filter(f -> f.dd().equals(storeName)).findFirst());
        Optional<Store> st = dd.isPresent() && dd.get().entity() != null
                ? MethodData.stores().stream().filter(s -> s.entity().equals(dd.get().entity())).findFirst()
                : storeName.equals(ScenarioSegments.DATABASE_DD)
                ? MethodData.stores().stream().filter(s -> "hierarchical".equals(s.kind())).findFirst()
                : MethodData.store(storeName, program);
        if (st.isEmpty()) {
            return "store " + storeName + " is not a store the destination knows for " + program;
        }
        Store s = st.get();
        if ("hierarchical".equals(s.kind())) {
            return new Segments(s);
        }
        if ("table".equals(s.kind())) {
            return sqlTable(s).<Object>map(t -> new SqlTable(s, t)).orElse("SQL table " + s.entity() + " not found in the database");
        }
        Optional<Table> t = MethodData.table(s);
        if (t.isPresent()) {
            return new KeyedTable(s, t.get(), Records.layout(t.get().layout()));
        }
        if (s.layout() == null || "text".equals(s.layout())) {
            return "store " + storeName + " has no field layout (" + s.layout() + "): its records cannot be built from fields";
        }
        if (batchFiles.isEmpty()) {
            return "store " + storeName + " is a sequential file, which an online program does not use";
        }
        String ddName = dd.map(ReferenceCase.DdFile::dd).orElseGet(() -> batchFiles.get().stream()
                .filter(f -> s.entity().equals(f.entity()) || s.names().contains(f.dd())).map(ReferenceCase.DdFile::dd).findFirst().orElse(null));
        if (ddName == null) {
            return "store " + storeName + " is not a file of " + program;
        }
        return new SeqFile(s, ddName, Records.layout(s.layout()));
    }

    private static Optional<String> sqlTable(Store s) {
        String name = s.entity().replace("table ", "");
        String t = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        List<String> schemas = Database.jdbc().queryForList(
                "SELECT table_schema FROM information_schema.tables WHERE table_name = ? AND table_schema NOT IN ('pg_catalog', 'information_schema')",
                String.class, t);
        return schemas.size() == 1 ? Optional.of(schemas.get(0) + "." + t) : Optional.empty();
    }

    /** A record of a row of the scenario: the sample's record with that key, or an empty one; then the fields given. */
    static byte[] record(Layout layout, Store store, String key, Map<String, JsonNode> fields) {
        return record(layout, store, key, fields, Optional.empty());
    }

    /**
     * The record with that key as an earlier scenario of the chain left it in the table, if there is one: a row a
     * scenario gives after another changes the fields it names and keeps the others. Built from the sample instead,
     * it gave back to every other field the value of the sample, so "another user changed this one field" changed
     * many, and a program that compared none of them but one still passed (adversarial review, COACTUPC break 1).
     */
    static Optional<byte[]> stored(KeyedTable t, String key) {
        if (key == null || t.store().keys().isEmpty()) {
            return Optional.empty();
        }
        return records(t).stream().filter(r -> keyMatches(t.layout(), r, t.store().keys().get(0), key)).findFirst();
    }

    static byte[] record(Layout layout, Store store, String key, Map<String, JsonNode> fields, Optional<byte[]> stored) {
        Optional<byte[]> sample = stored.isPresent() ? stored.map(byte[]::clone)
                : Optional.ofNullable(key).flatMap(k -> sampleRecord(layout, store, k));
        byte[] base = sample.orElseGet(() -> Records.blank(layout));
        if (sample.isEmpty()) {
            setKey(layout, store, base, key);
        }
        for (Map.Entry<String, JsonNode> f : fields.entrySet()) {
            Field field = layout.field(f.getKey()).orElseThrow(() -> new SetUpException("field " + f.getKey() + " is not in layout " + layout.name()));
            if (!f.getValue().isNull()) {
                try {
                    Records.set(base, field, f.getValue().asString());
                } catch (RuntimeException e) {
                    throw new SetUpException("value " + f.getValue() + " of field " + f.getKey() + ": " + e.getMessage());
                }
            }
        }
        return base;
    }

    private static Optional<byte[]> sampleRecord(Layout layout, Store store, String key) {
        int n = layout.length();
        if (store.sample() == null || store.keys().isEmpty()) {
            return Optional.empty();
        }
        byte[] all = ReferenceHarness.bytes(Env.legacy().resolve(store.sample()));
        for (int i = 0; i + n <= all.length; i += n) {
            byte[] r = Arrays.copyOfRange(all, i, i + n);
            if (keyMatches(layout, r, store.keys().get(0), key)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    /** The field that is exactly the range of a key, if there is one. */
    static Optional<Field> keyField(Layout layout, Key k) {
        return layout.fields().stream().filter(f -> f.offset() == k.offset() && f.length() == k.length() && !"group".equals(f.kind())).findFirst();
    }

    /** A key of a record equals the key of the scenario: by value for a numeric key field, otherwise as text. */
    static boolean keyMatches(Layout layout, byte[] record, Key k, String key) {
        Optional<Field> f = keyField(layout, k);
        if (f.isPresent() && f.get().numeric() && k.offset() + k.length() <= record.length) {
            try {
                return compareField(f.get(), record, key).isEmpty();
            } catch (RuntimeException e) {
                return false;
            }
        }
        return keyMatches(record, k, key);
    }

    /** Sets the primary key of a new record from the key of the scenario: through its field, or as text. */
    static void setKey(Layout layout, Store store, byte[] record, String key) {
        if (key == null || store.keys().isEmpty()) {
            return;
        }
        Key k = store.keys().get(0);
        Optional<Field> f = keyField(layout, k);
        if (f.isPresent()) {
            Records.set(record, f.get(), key);
        } else if (layout.fields().stream().noneMatch(x -> x.offset() >= k.offset() && x.offset() < k.offset() + k.length()
                && (x.kind().equals("packed") || x.kind().equals("binary") || x.kind().equals("comp5")))) {
            System.arraycopy(Records.text(key, k.length()), 0, record, k.offset(), k.length());
        }
    }

    /** The key of a record, as text, equals the key of the scenario (as written, or without separators). */
    static boolean keyMatches(byte[] record, Key k, String key) {
        if (k.offset() + k.length() > record.length) {
            return false;
        }
        String have = CodePage.CP037.decode(Arrays.copyOfRange(record, k.offset(), k.offset() + k.length()));
        return have.equals(key) || have.equals(Records.pad(key, k.length())) || have.replaceAll("[^A-Za-z0-9]", "").equals(key.replaceAll("[^A-Za-z0-9]", ""));
    }

    /** The records of a keyed table, in key order, through the unloader. */
    static List<byte[]> records(KeyedTable t) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            Database.loader().unload(t.table(), out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return split(out.toByteArray(), t.table().recordLength());
    }

    static List<byte[]> split(byte[] data, int n) {
        List<byte[]> out = new ArrayList<>();
        for (int i = 0; i + n <= data.length; i += n) {
            out.add(Arrays.copyOfRange(data, i, i + n));
        }
        return out;
    }

    /** The record of a keyed table with a key (primary first, then alternate), if any. */
    static Optional<byte[]> find(KeyedTable t, String key) {
        for (Key k : t.store().keys()) {
            for (byte[] r : records(t)) {
                if (keyMatches(t.layout(), r, k, key)) {
                    return Optional.of(r);
                }
            }
        }
        return Optional.empty();
    }

    /** Loads records into a keyed table (it must be empty of those keys). */
    static void load(KeyedTable t, List<byte[]> records) {
        try {
            Path tmp = Files.createTempFile("scenario-", ".dat");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            records.forEach(out::writeBytes);
            Files.write(tmp, out.toByteArray());
            Database.loader().load(t.table(), tmp);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (RuntimeException e) {
            throw new SetUpException("records of " + t.table().qualifiedName() + " cannot be loaded: " + e.getMessage());
        }
    }

    /**
     * Puts records into a keyed table that already holds rows (a scenario that follows another, PC2): a record whose
     * primary key is already there replaces it, the others are added.
     */
    static void replace(KeyedTable t, List<byte[]> records) {
        Key k = t.store().keys().get(0);
        List<byte[]> all = new ArrayList<>(records(t));
        for (byte[] r : records) {
            all.removeIf(x -> Arrays.equals(Arrays.copyOfRange(x, k.offset(), k.offset() + k.length()),
                    Arrays.copyOfRange(r, k.offset(), k.offset() + k.length())));
            all.add(r);
        }
        Database.jdbc().execute("TRUNCATE " + t.table().qualifiedName());
        load(t, all);
    }

    /** Removes the record with that key from a keyed table, if there is one (a row {@code absent} after another scenario). */
    static void remove(KeyedTable t, String key) {
        List<byte[]> all = new ArrayList<>(records(t));
        if (all.removeIf(r -> keyMatches(t.layout(), r, t.store().keys().get(0), key))) {
            Database.jdbc().execute("TRUNCATE " + t.table().qualifiedName());
            load(t, all);
        }
    }

    /** Inserts a row in a legacy SQL table, columns named after the fields (lower case, hyphens as underscores). */
    static void insert(SqlTable t, Map<String, JsonNode> fields) {
        List<String> cols = new ArrayList<>();
        List<Object> vals = new ArrayList<>();
        List<String> casts = new ArrayList<>();
        String[] st = t.qualifiedName().split("\\.");
        for (Map.Entry<String, JsonNode> f : fields.entrySet()) {
            String c = column(f.getKey());
            List<String> type = Database.jdbc().queryForList("SELECT format_type(atttypid, atttypmod) FROM pg_attribute WHERE attrelid = CAST(? AS regclass) AND attname = ? AND attnum > 0",
                    String.class, t.qualifiedName(), c);
            if (type.isEmpty()) {
                throw new SetUpException("field " + f.getKey() + " is not a column of " + t.qualifiedName());
            }
            cols.add(c);
            vals.add(f.getValue().isNull() ? null : f.getValue().asString());
            casts.add("CAST(? AS " + type.get(0) + ")");
        }
        try {
            Database.jdbc().update("INSERT INTO " + t.qualifiedName() + " (" + String.join(", ", cols) + ") VALUES (" + String.join(", ", casts) + ")", vals.toArray());
        } catch (RuntimeException e) {
            throw new SetUpException("row of " + t.qualifiedName() + " cannot be inserted: " + e.getMessage());
        }
    }

    /** INSERT, or, when a row with the same primary key exists, that row with the fields replaced (for the stand-in). */
    static void upsert(SqlTable t, Map<String, JsonNode> fields) {
        String[] st = t.qualifiedName().split("\\.");
        List<String> pk = primaryKey(t);
        Map<String, JsonNode> byCol = new java.util.LinkedHashMap<>();
        fields.forEach((k, v) -> byCol.put(column(k), v));
        if (!pk.isEmpty() && byCol.keySet().containsAll(pk)) {
            String where = String.join(" AND ", pk.stream().map(c -> c + " = CAST(? AS text)::" + typeOf(st, c)).toList());
            Object[] keys = pk.stream().map(c -> byCol.get(c).asString()).toArray();
            List<Map<String, Object>> rows = Database.jdbc().queryForList("SELECT * FROM " + t.qualifiedName() + " WHERE " + where, keys);
            if (!rows.isEmpty()) {
                Map<String, JsonNode> merged = new java.util.LinkedHashMap<>();
                rows.get(0).forEach((c, v) -> { if (v != null) merged.put(c, tools.jackson.databind.node.JsonNodeFactory.instance.stringNode(v.toString())); });
                merged.putAll(byCol);
                Database.jdbc().update("DELETE FROM " + t.qualifiedName() + " WHERE " + where, keys);
                insert(t, merged);
                return;
            }
        }
        insert(t, fields);
    }

    private static String typeOf(String[] st, String c) {
        return Database.jdbc().queryForObject("SELECT format_type(atttypid, atttypmod) FROM pg_attribute WHERE attrelid = CAST(? AS regclass) AND attname = ? AND attnum > 0",
                String.class, st[0] + "." + st[1], c);
    }

    /** The primary key columns of a SQL table. */
    static List<String> primaryKey(SqlTable t) {
        return Database.jdbc().queryForList("SELECT a.attname FROM pg_index i JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = ANY(i.indkey) "
                + "WHERE i.indrelid = CAST(? AS regclass) AND i.indisprimary", String.class, t.qualifiedName());
    }

    /**
     * The fields of a row with its key: a scenario gives the key of a SQL row in {@code key} (a value, for a one-column
     * key; or an object of columns) and not always among the fields.
     */
    static Map<String, JsonNode> withKey(SqlTable t, JsonNode key, Map<String, JsonNode> fields) {
        Map<String, JsonNode> out = new java.util.LinkedHashMap<>(fields);
        java.util.Set<String> cols = new java.util.HashSet<>();
        fields.keySet().forEach(f -> cols.add(column(f)));
        if (key != null && key.isObject()) {
            Json.fields(key).forEach((k, v) -> { if (!cols.contains(column(k))) out.put(k, v); });
        } else if (key != null && key.isValueNode() && !key.isNull()) {
            List<String> pk = primaryKey(t);
            if (pk.size() == 1 && !cols.contains(pk.get(0))) {
                out.put(pk.get(0), key);
            }
        }
        return out;
    }

    static String column(String field) {
        String c = field.toLowerCase().replace('-', '_');
        return c.startsWith("dcl_") ? c.substring(4) : c;
    }

    /** A value read from a record, compared with the value of a scenario as the field holds it. */
    static Optional<String> compareField(Field f, byte[] record, String expected) {
        Object got = Records.get(record, f);
        if (f.numeric()) {
            BigDecimal want;
            try {
                want = Records.number(f, expected);
            } catch (RuntimeException e) {
                return Optional.of(f.name() + ": the scenario's value " + expected + " is not a number of the field");
            }
            return got instanceof BigDecimal g && g.compareTo(want) == 0 ? Optional.empty()
                    : Optional.of(f.name() + ": expected " + want.toPlainString() + ", got " + (got instanceof BigDecimal g ? g.toPlainString() : got));
        }
        String want = Records.pad(expected, f.length());
        return want.equals(got) ? Optional.empty() : Optional.of(f.name() + ": expected \"" + want + "\", got \"" + got + "\"");
    }

    /** A scenario that asks for what the harness cannot set up, found while setting it up. */
    static final class SetUpException extends RuntimeException {
        SetUpException(String message) {
            super(message);
        }
    }
}
