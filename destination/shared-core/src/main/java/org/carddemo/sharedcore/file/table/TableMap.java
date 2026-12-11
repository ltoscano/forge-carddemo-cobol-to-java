package org.carddemo.sharedcore.file.table;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The map of the tables of the keyed files (VSAM KSDS): for every table the record it holds (its length, the sample
 * file of the legacy it is loaded from, its key) and for every column the field of the copybook it comes from, with
 * offset, length and storage. It is {@code data/tables.json}, written by schema.py together with the migration that
 * creates the tables, and packaged unchanged, once, as the resource {@value #RESOURCE} of the shared core: table and
 * record cannot drift apart (decision D17). {@link RecordCodec} turns one record into the values of its columns and
 * back, {@link TableRecords} unloads a table as records in key order and loads records into it: what IDCAMS REPRO
 * from and into a KSDS does ({@code legacy/app/proc/REPROC.prc:21-28}, {@code legacy/app/jcl/COMBTRAN.jcl:44-48}).
 *
 * <p>The same format holds the segments of the IMS database DBPAUTP0 (resource {@code /dbpautp0.json} of the loader,
 * decision IMS7), which {@link #parse} reads too. Moved from the loader (issue #176, decision JRR1).
 */
public record TableMap(List<Table> tables) {

    /** Where the copy of {@code data/tables.json} is packaged. */
    public static final String RESOURCE = "/org/carddemo/sharedcore/file/table/tables.json";

    /** A table and the record it holds. */
    public record Table(String entity, String schema, String table, String layout, int recordLength, String sample,
            List<String> keyColumns, List<Column> columns, List<Range> noColumn) {

        public String qualifiedName() {
            return schema + "." + table;
        }

        public Column column(String name) {
            return columns.stream().filter(c -> c.column().equals(name)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(qualifiedName() + " has no column " + name));
        }
    }

    /** A column: the field, where it is in the record, how it is stored ({@code kind}), and its SQL type. */
    public record Column(String column, String field, String type, int offset, int length, String kind, int digits,
            int scale, boolean signed, String sign) {

        public boolean bytes() {
            return type.startsWith("bytea");
        }

        public boolean numeric() {
            return type.startsWith("numeric");
        }
    }

    /** Bytes of the record that have no column (FILLER). */
    public record Range(int offset, int length, String field) {
    }

    /** The map of {@code data/tables.json}, from the copy packaged in the shared core. */
    public static TableMap fromResource() {
        try (InputStream in = TableMap.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("resource " + RESOURCE + " not found");
            }
            return parse(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A map in the format of {@code data/tables.json}: {@code tables.json} itself, or the segments of DBPAUTP0. */
    public static TableMap parse(InputStream in) {
        JsonNode root = JsonMapper.shared().readTree(in);
        List<Table> tables = new ArrayList<>();
        for (JsonNode t : root.get("tables").values()) {
            List<String> keys = t.get("key_columns").values().stream().map(JsonNode::asString).toList();
            List<Column> columns = t.get("columns").values().stream().map(c -> new Column(c.get("column").asString(),
                    c.get("field").asString(), c.get("type").asString(), c.get("offset").asInt(), c.get("length").asInt(),
                    c.get("kind").asString(), c.path("digits").asInt(0), c.path("scale").asInt(0),
                    c.path("signed").asBoolean(false), c.path("sign").isMissingNode() ? null : c.get("sign").asString()))
                    .toList();
            List<Range> fillers = t.get("no_column").values().stream()
                    .map(r -> new Range(r.get("offset").asInt(), r.get("length").asInt(), r.get("field").asString())).toList();
            JsonNode sample = t.get("sample");
            tables.add(new Table(t.get("entity").asString(), t.get("schema").asString(), t.get("table").asString(),
                    t.get("layout").asString(), t.get("record_length").asInt(),
                    sample == null || sample.isNull() ? null : sample.asString(), keys, columns, fillers));
        }
        return new TableMap(List.copyOf(tables));
    }

    public Table table(String qualifiedName) {
        return tables.stream().filter(t -> t.qualifiedName().equals(qualifiedName)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no table " + qualifiedName + " in tables.json"));
    }
}
