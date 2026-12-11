package org.carddemo.batch.utility;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.carddemo.sharedcore.program.Dataset;

/**
 * The records of a dataset as a utility reads and writes them: a sequential file of fixed-length records (RECFM F or
 * FB, the only formats the utility steps of the jobs read or write), or a cluster, whose records are its table's
 * rows in key order ({@link TableRecords}, decision JRR1).
 */
final class Records {

    private Records() {
    }

    /** The record length of a part: the table's for a cluster, the LRECL the job gives for a file. */
    static int length(Allocation.Bound part, Catalog catalog) {
        Dataset d = part.dataset();
        if (d.kind() == Dataset.Kind.TABLE) {
            return table(d, catalog).recordLength();
        }
        if (part.lrecl() <= 0) {
            throw new UtilityException(d.ddName() + ": no record length known for " + d);
        }
        if (!part.recfm().toUpperCase(Locale.ROOT).startsWith("F")) {
            throw new UtilityException(d.ddName() + ": record format " + part.recfm() + " is not read or written by these utilities");
        }
        return part.lrecl();
    }

    static Table table(Dataset d, Catalog catalog) {
        return catalog.tables().table(d.table());
    }

    /** Every record of the part, in order: the file's in file order, the cluster's in key order. */
    static List<byte[]> read(Allocation.Bound part, Catalog catalog) {
        Dataset d = part.dataset();
        if (d.kind() == Dataset.Kind.TABLE) {
            Table t = table(d, catalog);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try {
                new TableRecords(catalog.jdbc()).unload(t, out);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return split(out.toByteArray(), t.recordLength(), d.ddName());
        }
        try {
            return split(Files.readAllBytes(d.file()), length(part, catalog), d.ddName());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static List<byte[]> split(byte[] data, int n, String dd) {
        if (data.length % n != 0) {
            throw new UtilityException(dd + ": " + data.length + " bytes is not a whole number of records of " + n);
        }
        List<byte[]> records = new ArrayList<>();
        for (int i = 0; i < data.length; i += n) {
            records.add(Arrays.copyOfRange(data, i, i + n));
        }
        return records;
    }

    /** Writes the records to a sequential file, from its start. */
    static void writeFile(Path file, List<byte[]> records) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        records.forEach(out::writeBytes);
        try {
            Files.write(file, out.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** An error of a utility statement: the utility ends with its error return code and this message. */
    static final class UtilityException extends RuntimeException {

        UtilityException(String message) {
            super(message);
        }
    }
}
