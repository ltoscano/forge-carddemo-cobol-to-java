package org.carddemo.sharedcore.program;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Where the data of one DD name is kept: a table of {@code data/tables.json} (what was a keyed file) or a
 * sequential file in the legacy format (code page 037, packed and binary fields as on the mainframe): fixed-length
 * records, or variable-length records each preceded by its RDW, as z/OS writes them (decision P5). A generation
 * data group is resolved to one generation before the step, by whoever launches it. A dataset may be <em>not allocated</em>, as a DD whose dataset does not exist: an OPEN INPUT or I-O
 * of it answers {@link org.carddemo.sharedcore.file.FileCondition#NOT_OPEN} (FILE STATUS 35), and an OPEN OUTPUT
 * allocates it ({@link #allocate}). An OPEN OUTPUT also empties the dataset, allocated or not: the file adapter does
 * it, not this class ({@code SequentialFile} recreates the file; {@code IndexedFile} removes every record of the
 * table before it allocates it, decision T2R2). The program opens and reads the dataset through the file adapters of
 * the shared core; this class only says where it is and whether it exists.
 */
public final class Dataset {

    public enum Kind { TABLE, FILE }

    private final String ddName;
    private final Kind kind;
    private final String table;
    private final Path file;
    private boolean tableAllocated;

    private Dataset(String ddName, Kind kind, String table, Path file, boolean tableAllocated) {
        this.ddName = ddName;
        this.kind = kind;
        this.table = table;
        this.file = file;
        this.tableAllocated = tableAllocated;
    }

    /** A keyed file kept as a table ({@code schema.table}); {@code allocated} false for a dataset that does not exist. */
    public static Dataset table(String ddName, String qualifiedTable, boolean allocated) {
        return new Dataset(ddName, Kind.TABLE, qualifiedTable, null, allocated);
    }

    /** A sequential file; it is allocated when the file exists. */
    public static Dataset file(String ddName, Path path) {
        return new Dataset(ddName, Kind.FILE, null, path, false);
    }

    public String ddName() {
        return ddName;
    }

    public Kind kind() {
        return kind;
    }

    /** The table, {@code schema.table}; only for {@link Kind#TABLE}. */
    public String table() {
        if (kind != Kind.TABLE) {
            throw new IllegalStateException(ddName + " is a file, not a table");
        }
        return table;
    }

    /** The file; only for {@link Kind#FILE}. */
    public Path file() {
        if (kind != Kind.FILE) {
            throw new IllegalStateException(ddName + " is a table, not a file");
        }
        return file;
    }

    public boolean allocated() {
        return kind == Kind.FILE ? Files.exists(file) : tableAllocated;
    }

    /**
     * Marks the dataset as existing, at OPEN OUTPUT: a file that does not exist is created, empty; a table is only
     * marked allocated, and its rows are not touched here (the records of a table are removed by {@code IndexedFile}'s
     * OPEN OUTPUT before it calls this, decision T2R2, which overturns BF12). Allocating an allocated dataset changes
     * nothing.
     */
    public void allocate() {
        if (kind == Kind.TABLE) {
            tableAllocated = true;
        } else if (!Files.exists(file)) {
            try {
                Files.createFile(file);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    @Override
    public String toString() {
        return ddName + " -> " + (kind == Kind.TABLE ? "table " + table : "file " + file) + (allocated() ? "" : " (not allocated)");
    }
}
