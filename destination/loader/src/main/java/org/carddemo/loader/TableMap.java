package org.carddemo.loader;

import java.io.InputStream;
import java.util.List;

/**
 * Adapter, kept only for the callers that cannot change yet: the tests of {@code destination/parity-tests}
 * (protected) and the loader's {@code RoundTripIT} (the proof that nothing moved in the bytes). The map itself is
 * {@link org.carddemo.sharedcore.file.table.TableMap} of the shared core (issue #176, decision JRR1); these records
 * have the same components and every method converts to and from it: no parsing, no lookup of its own. New code uses
 * the shared core.
 */
public record TableMap(List<Table> tables) {

    /** A table and the record it holds; see {@link org.carddemo.sharedcore.file.table.TableMap.Table}. */
    public record Table(String entity, String schema, String table, String layout, int recordLength, String sample,
            List<String> keyColumns, List<Column> columns, List<Range> noColumn) {

        public String qualifiedName() {
            return toShared().qualifiedName();
        }

        public Column column(String name) {
            return Column.of(toShared().column(name));
        }

        /** The same table, as the shared core holds it. */
        public org.carddemo.sharedcore.file.table.TableMap.Table toShared() {
            return new org.carddemo.sharedcore.file.table.TableMap.Table(entity, schema, table, layout, recordLength, sample,
                    keyColumns, columns.stream().map(Column::toShared).toList(), noColumn.stream().map(Range::toShared).toList());
        }

        static Table of(org.carddemo.sharedcore.file.table.TableMap.Table t) {
            return new Table(t.entity(), t.schema(), t.table(), t.layout(), t.recordLength(), t.sample(), t.keyColumns(),
                    t.columns().stream().map(Column::of).toList(), t.noColumn().stream().map(Range::of).toList());
        }
    }

    /** A column; see {@link org.carddemo.sharedcore.file.table.TableMap.Column}. */
    public record Column(String column, String field, String type, int offset, int length, String kind, int digits,
            int scale, boolean signed, String sign) {

        public boolean bytes() {
            return toShared().bytes();
        }

        public boolean numeric() {
            return toShared().numeric();
        }

        org.carddemo.sharedcore.file.table.TableMap.Column toShared() {
            return new org.carddemo.sharedcore.file.table.TableMap.Column(column, field, type, offset, length, kind, digits,
                    scale, signed, sign);
        }

        static Column of(org.carddemo.sharedcore.file.table.TableMap.Column c) {
            return new Column(c.column(), c.field(), c.type(), c.offset(), c.length(), c.kind(), c.digits(), c.scale(),
                    c.signed(), c.sign());
        }
    }

    /** Bytes of the record that have no column (FILLER); see {@link org.carddemo.sharedcore.file.table.TableMap.Range}. */
    public record Range(int offset, int length, String field) {

        org.carddemo.sharedcore.file.table.TableMap.Range toShared() {
            return new org.carddemo.sharedcore.file.table.TableMap.Range(offset, length, field);
        }

        static Range of(org.carddemo.sharedcore.file.table.TableMap.Range r) {
            return new Range(r.offset(), r.length(), r.field());
        }
    }

    public static TableMap fromResource() {
        return of(org.carddemo.sharedcore.file.table.TableMap.fromResource());
    }

    static TableMap parse(InputStream in) {
        return of(org.carddemo.sharedcore.file.table.TableMap.parse(in));
    }

    public Table table(String qualifiedName) {
        return Table.of(toShared().table(qualifiedName));
    }

    /** The same map, as the shared core holds it. */
    public org.carddemo.sharedcore.file.table.TableMap toShared() {
        return new org.carddemo.sharedcore.file.table.TableMap(tables.stream().map(Table::toShared).toList());
    }

    static TableMap of(org.carddemo.sharedcore.file.table.TableMap map) {
        return new TableMap(map.tables().stream().map(Table::of).toList());
    }
}
