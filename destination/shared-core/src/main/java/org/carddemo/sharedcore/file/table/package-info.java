/**
 * The keyed files of the legacy (VSAM KSDS) on the tables of the loader: the one implementation of
 * {@link org.carddemo.sharedcore.file.KeyedFile} and {@link org.carddemo.sharedcore.file.Browse} on PostgreSQL that
 * every context uses (decision M44). A context describes each table it owns in a {@link
 * org.carddemo.sharedcore.file.table.TableLayout} (columns, {@link org.carddemo.sharedcore.file.table.TableKey key},
 * alternate index, FILLER bytes) and builds a {@link org.carddemo.sharedcore.file.table.KeyedTable} under the name its
 * program uses for the file. Nothing here knows a table of the application.
 *
 * <p>Beside it, the raw-record view of any table, driven by the map of {@code data/tables.json} and not by a record
 * class: {@link org.carddemo.sharedcore.file.table.TableMap} (the map, packaged once here),
 * {@link org.carddemo.sharedcore.file.table.RecordCodec} (one fixed-length cp037 record to its column values and
 * back) and {@link org.carddemo.sharedcore.file.table.TableRecords} (a table unloaded as records in key order, records
 * loaded into a table): REPRO from and into a KSDS, and a SORT whose SORTIN is a KSDS (issue #176, decision JRR1).
 */
package org.carddemo.sharedcore.file.table;
