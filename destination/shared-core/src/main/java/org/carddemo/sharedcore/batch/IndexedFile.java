package org.carddemo.sharedcore.batch;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import org.carddemo.sharedcore.file.Browse;
import org.carddemo.sharedcore.file.FileCondition;
import org.carddemo.sharedcore.file.FileResult;
import org.carddemo.sharedcore.file.KeyedFile;
import org.carddemo.sharedcore.file.StartMode;
import org.carddemo.sharedcore.program.JobStep;

/**
 * A {@code SELECT ... ORGANIZATION IS INDEXED} of a batch program (a VSAM KSDS, kept as a table: {@link KeyedFile}),
 * with the statements the programs use and the FILE STATUS each answers. Fourteen files of nine programs are
 * declared so ({@code legacy/app/cbl/CBACT01C.cbl:29-33}, {@code CBACT04C.cbl:28-51}, {@code CBTRN02C.cbl},
 * {@code CBSTM03B.CBL:31-53}, {@code CBEXPORT.cbl:35-69}, ...). Every statement is announced to the test hook
 * ({@link BatchFile}) with the verb of the source: OPEN, READ, START, WRITE, REWRITE, DELETE, CLOSE.
 *
 * <ul>
 *   <li>OPEN INPUT or I-O of a dataset that is not there: 35 ({@code references/cases/CBACT02C/no-cardfile});
 *       OUTPUT removes every record of the file, then allocates its dataset (decision T2R2, overturning BF12: {@code
 *       TRANFILE.jcl} STEP15 loads a record into the cluster before CBTRN02C opens it OUTPUT, and the recordings show
 *       it emptied; see {@link #open}).
 *       In SEQUENTIAL and DYNAMIC access the file is positioned before its first record.</li>
 *   <li>READ in SEQUENTIAL access, or READ NEXT in DYNAMIC: the next record in key order, 00, or 10 at the end
 *       ({@code CBACT02C.cbl:93-98}); 46 after the end or after a READ or START that failed.</li>
 *   <li>READ by key (RANDOM, DYNAMIC): 00 or 23 ({@code CBACT04C.cbl:373-378}), 02 on an alternate path with more
 *       records of the key. In DYNAMIC access it positions the file after the record read, so that READ NEXT goes
 *       on from there (observed on the reference runtime).</li>
 *   <li>START (key, EQUAL or GREATER_OR_EQUAL): 00, or 23 when no record qualifies.</li>
 *   <li>WRITE: 00, or 22 for a key that exists. In SEQUENTIAL access the standard asks 21 for a key not above the
 *       last one written; this class does not check it (no program of the legacy writes keys out of order: CBEXPORT
 *       writes EXPORT-SEQUENCE-NUM ascending, {@code CBEXPORT.cbl:301-542}).</li>
 *   <li>REWRITE: in SEQUENTIAL access of the record last read, 43 if none, 21 if the key changed (IBM; the
 *       reference runtime answers 22); in RANDOM and DYNAMIC access by the key of the record, 23 if it is not there
 *       (IBM; the reference runtime answers 21). DELETE: in SEQUENTIAL access of the record last read (43 if none),
 *       otherwise by key (23 if not there). A REWRITE or DELETE ends the "record last read".</li>
 *   <li>A statement the mode of the OPEN does not allow: 41, 42, 47, 48, 49 ({@link FileStatus}).</li>
 * </ul>
 *
 * What a READ returned, for its {@code INTO}, is {@link #recordRead()}.
 *
 * <p><b>A file of another context.</b> A program declares a file of its own context with {@link #of}, over the
 * keyed file its context builds on its table. A file that belongs to another context is reachable only through that
 * context's {@code api} (rule {@code context-api-only}), which offers browses and reads, not a {@link KeyedFile}; every
 * such file the legacy batch programs declare is opened INPUT. The program declares it from its DD name and what the
 * {@code api} offers: {@link #sequentialInput} for ACCESS SEQUENTIAL (CBSTM03B XREFFILE, CBEXPORT's five files), {@link
 * #randomInput(JobStep, String, Function)} for ACCESS RANDOM read by key (CBTRN01C XREFFILE and ACCTFILE, CBTRN02C
 * XREFFILE, CBACT04C XREFFILE by its alternate key, CBTRN03C CARDXREF), {@link #randomInput(JobStep, String)} for a
 * RANDOM file the program only opens and closes (CBTRN01C CUSTFILE and CARDFILE). For example:
 *
 * <pre>{@code
 * CardCrossReferences xrefs = CardCrossReferences.inBatch(step.database());
 * IndexedFile<Void, CardCrossReference> xrefFile = IndexedFile.sequentialInput(step, "XREFFILE", xrefs::browseByCardNumber);
 * IndexedFile<String, CardCrossReference> xrefByCard = IndexedFile.randomInput(step, "XREFFILE", xrefs::readByCardNumber);
 * }</pre>
 *
 * Such a file answers OPEN INPUT, READ (or READ by key) and CLOSE with the statuses, forced answers and announcements
 * listed above, from the same code; the DD name must be bound in the step ({@link JobStep#datasets()}), and its dataset
 * not allocated answers 35 as for any other file. Any other statement (OPEN OUTPUT, I-O or EXTEND, START, WRITE,
 * REWRITE, DELETE, and READ by key on a file declared without a reader) is a programming error: it throws {@link
 * IllegalStateException} naming the DD, before it is announced. No legacy program does it on a file of another context:
 * the updates across contexts (CBTRN02C and CBACT04C on ACCTFILE) go through {@code accounts.api.AccountBalancePostings}.
 *
 * @param <K> the key of the file (of the path, for an alternate path)
 * @param <R> the record
 */
public final class IndexedFile<K, R> extends BatchFile {

    private final KeyedFile<K, R> file;
    private final AccessMode access;
    private final Function<R, K> keyOf;
    private final boolean inputOnly;       // a file of another context, declared from its api: INPUT statements only
    private OpenMode mode;                 // null while closed
    private Browse<R> browse;              // the position of READ NEXT; null when there is none
    private FileResult<R> pending;         // the record START found, returned by the next READ NEXT
    private K lastRead;                    // the key of the record last read (sequential access)
    private R record;                      // what the last READ returned; null if none

    private IndexedFile(JobStep step, KeyedFile<K, R> file, AccessMode access, Function<R, K> keyOf, boolean inputOnly) {
        super(step, file.name());
        this.file = file;
        this.access = access;
        this.keyOf = keyOf;
        this.inputOnly = inputOnly;
    }

    /**
     * The file a program declares: {@code file} is the keyed file of its context built under the DD name
     * ({@code CardFiles.cardData(step.database(), "CARDFILE")}), {@code access} the ACCESS MODE of the SELECT,
     * {@code keyOf} the RECORD KEY of a record (for REWRITE by key).
     */
    public static <K, R> IndexedFile<K, R> of(JobStep step, KeyedFile<K, R> file, AccessMode access, Function<R, K> keyOf) {
        return new IndexedFile<>(step, file, access, keyOf, false);
    }

    /**
     * A file of another context with {@code ACCESS MODE IS SEQUENTIAL}, opened INPUT and read in key order: the SELECTs
     * of CBSTM03B XREFFILE ({@code legacy/app/cbl/CBSTM03B.CBL:37-41}, OPEN INPUT / READ / CLOSE at {@code :159-179}) and
     * of CBEXPORT CUSTFILE, ACCTFILE, XREFFILE, TRANSACT and CARDFILE ({@code CBEXPORT.cbl:35-63}). {@code fromTheFirst}
     * is the browse the other context's {@code api} offers ({@code CardCrossReferences::browseByCardNumber}); it is
     * called at each OPEN INPUT that is performed, and the browse is closed at the end of file and at CLOSE. OPEN INPUT
     * answers 00, or 35 when the dataset of the DD is not there, 41 when the file is open; READ answers 00 with the next
     * record, 10 at the end (at once on an empty file), 46 after the end ({@code CBACT02C.cbl:93-98}), 47 when the file
     * is not open; CLOSE 00, or 42 when it is not open. Forced answers and announcements as for every file ({@link
     * BatchFile}). The file has no key: READ by key, and every statement but OPEN INPUT, READ and CLOSE, is a programming
     * error.
     */
    public static <R> IndexedFile<Void, R> sequentialInput(JobStep step, String ddName, Supplier<Browse<R>> fromTheFirst) {
        return new IndexedFile<>(step, new ApiInput<>(ddName, Objects.requireNonNull(fromTheFirst, "fromTheFirst"), null),
                AccessMode.SEQUENTIAL, r -> null, true);
    }

    /**
     * A file of another context with {@code ACCESS MODE IS RANDOM}, opened INPUT and read by key: CBTRN01C XREFFILE and
     * ACCTFILE ({@code legacy/app/cbl/CBTRN01C.cbl:40-44, 52-56}, READ at {@code :229, 243}), CBTRN02C XREFFILE ({@code
     * CBTRN02C.cbl:383}), CBACT04C XREFFILE read by its alternate key ({@code CBACT04C.cbl:394}, READ ... KEY IS
     * FD-XREF-ACCT-ID), CBTRN03C CARDXREF. {@code reader} is the read the other context's {@code api} offers ({@code
     * CardCrossReferences::readByCardNumber}, {@code CardCrossReferences::readFirstByAccountId}). READ by key answers 00
     * with the record, 23 when the key is not there ({@code CBACT04C.cbl:373-378}), 02 on an alternate path with more
     * records of the key (the record is returned); 47 when the file is not open. OPEN INPUT and CLOSE answer as for
     * {@link #sequentialInput}. A READ without a key, and every statement but OPEN INPUT, READ by key and CLOSE, is a
     * programming error.
     */
    public static <K, R> IndexedFile<K, R> randomInput(JobStep step, String ddName, Function<K, FileResult<R>> reader) {
        return new IndexedFile<>(step, new ApiInput<>(ddName, null, Objects.requireNonNull(reader, "reader")),
                AccessMode.RANDOM, r -> null, true);
    }

    /**
     * A file of another context with {@code ACCESS MODE IS RANDOM} that the program only opens INPUT and closes, never
     * reads: CBTRN01C CUSTFILE and CARDFILE ({@code legacy/app/cbl/CBTRN01C.cbl:34-38, 46-50}, OPEN at {@code :273,
     * 309}, CLOSE at {@code :381, 417}). OPEN INPUT and CLOSE answer as for {@link #sequentialInput}, the 35 of a dataset
     * that is not there included; a READ, and every other statement, is a programming error.
     */
    public static <K, R> IndexedFile<K, R> randomInput(JobStep step, String ddName) {
        return new IndexedFile<>(step, new ApiInput<K, R>(ddName, null, null), AccessMode.RANDOM, r -> null, true);
    }

    /**
     * The record the last READ returned, for its {@code INTO}: empty when that READ returned none (end of file, not
     * found, not performed, or a forced success with nothing to read), and after any other statement.
     */
    public Optional<R> recordRead() {
        return Optional.ofNullable(record);
    }

    public boolean isOpen() {
        return mode != null;
    }

    /**
     * OPEN INPUT, OUTPUT, I-O or EXTEND. OPEN OUTPUT, when it is performed, removes every record of the file, then
     * allocates its dataset (decision T2R2, which overturns BF12): CBTRN02C opens the INDEXED TRANFILE OUTPUT ({@code
     * legacy/app/cbl/CBTRN02C.cbl:34-38, 254-256}) after {@code legacy/app/jcl/TRANFILE.jcl} STEP15 loaded the INIT
     * record into it, and the recordings of the reference runtime show the file holding only what the program wrote
     * ({@code references/cases/CBTRN02C/posttran-step15}). It is not performed, and removes nothing, when the file is
     * already open (41) or when a forced failure answers in its place (decision PC1); a forced success is performed.
     */
    public String open(OpenMode openMode) {
        if (openMode != OpenMode.INPUT) {
            refuseIfInputOnly("OPEN " + openMode.name().replace('_', '-'));
        }
        record = null;
        return statement("OPEN", forced -> {
            if (mode != null) {
                return FileStatus.ALREADY_OPEN;
            }
            if (openMode == OpenMode.OUTPUT) {
                removeEveryRecord();
                dataset().allocate();
            } else if (!dataset().allocated() && !forced) {
                return FileStatus.NOT_THERE;
            }
            mode = openMode;
            pending = null;
            lastRead = null;
            browse = access != AccessMode.RANDOM && (openMode == OpenMode.INPUT || openMode == OpenMode.I_O)
                    ? file.browseFromTheFirst() : null;
            return FileStatus.OK;
        });
    }

    /** READ (SEQUENTIAL access) or READ NEXT (DYNAMIC access): the next record in key order. */
    public String read() {
        requireAccess(AccessMode.RANDOM, "READ NEXT");
        record = null;
        return statement("READ", forced -> {
            if (mode != OpenMode.INPUT && mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_INPUT;
            }
            if (browse == null) {
                return FileStatus.NO_NEXT_RECORD;
            }
            FileResult<R> r = pending != null ? pending : browse.next();
            pending = null;
            return switch (r.condition()) {
                case NORMAL -> found(r.record().orElseThrow());
                case END_OF_FILE, NOT_FOUND -> {
                    endPosition();
                    yield FileStatus.END_OF_FILE;
                }
                default -> throw new IllegalStateException(ddName() + ": a sequential READ of a batch step answered " + r.condition());
            };
        });
    }

    /** READ by key (RANDOM or DYNAMIC access): the record whose key is {@code key}. */
    public String read(K key) {
        requireAccess(AccessMode.SEQUENTIAL, "READ by key");
        if (file instanceof ApiInput<K, R> api && api.reader == null) {
            refuseIfInputOnly("READ by key");
        }
        record = null;
        return statement("READ", forced -> {
            if (mode != OpenMode.INPUT && mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_INPUT;
            }
            FileResult<R> r = file.read(key);
            if (r.condition() != FileCondition.NORMAL && r.condition() != FileCondition.DUPLICATE_ALTERNATE_KEY) {
                if (access == AccessMode.DYNAMIC) {
                    endPosition();
                }
                return FileStatus.of(r.condition());
            }
            found(r.record().orElseThrow());
            if (access == AccessMode.DYNAMIC) {
                endPosition();
                browse = file.startBrowse(key, StartMode.GREATER_OR_EQUAL);
                browse.next();                  // the record just read: READ NEXT goes on after it
            }
            return FileStatus.of(r.condition());
        });
    }

    /** START KEY IS = / >= {@code key} (SEQUENTIAL or DYNAMIC access): positions READ NEXT on the first record that qualifies. */
    public String start(K key, StartMode startMode) {
        requireAccess(AccessMode.RANDOM, "START");
        refuseIfInputOnly("START");
        record = null;
        return statement("START", forced -> {
            if (mode != OpenMode.INPUT && mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_INPUT;
            }
            endPosition();
            Browse<R> b = file.startBrowse(key, startMode);
            FileResult<R> first = b.next();
            if (first.condition() != FileCondition.NORMAL) {
                b.close();
                return FileStatus.NOT_FOUND;
            }
            browse = b;
            pending = first;
            return FileStatus.OK;
        });
    }

    /** WRITE of a record. */
    public String write(R rec) {
        refuseIfInputOnly("WRITE");
        record = null;
        return statement("WRITE", forced -> {
            boolean allowed = mode == OpenMode.OUTPUT || mode == OpenMode.EXTEND
                    || mode == OpenMode.I_O && access != AccessMode.SEQUENTIAL;
            if (!allowed) {
                return FileStatus.NOT_OPEN_FOR_OUTPUT;
            }
            return FileStatus.of(file.write(rec));
        });
    }

    /** REWRITE of a record: the one last read (SEQUENTIAL access) or the one of its key (RANDOM, DYNAMIC). */
    public String rewrite(R rec) {
        refuseIfInputOnly("REWRITE");
        record = null;
        return statement("REWRITE", forced -> {
            if (mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_I_O;
            }
            K key;
            if (access == AccessMode.SEQUENTIAL) {
                if (lastRead == null) {
                    return FileStatus.NO_READ_BEFORE;
                }
                key = lastRead;
                lastRead = null;
            } else {
                key = keyOf.apply(rec);
            }
            if (file.readForUpdate(key).condition() != FileCondition.NORMAL) {
                return FileStatus.NOT_FOUND;
            }
            FileCondition c = file.rewrite(rec);
            if (c == FileCondition.INVALID_REQUEST) {
                return FileStatus.SEQUENCE_ERROR;   // the key of the record is not the key held
            }
            return FileStatus.of(c);
        });
    }

    /** DELETE (SEQUENTIAL access): the record last read. */
    public String delete() {
        if (access != AccessMode.SEQUENTIAL) {
            throw new IllegalStateException(ddName() + ": DELETE without a key is for SEQUENTIAL access; use delete(key)");
        }
        refuseIfInputOnly("DELETE");
        record = null;
        return statement("DELETE", forced -> {
            if (mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_I_O;
            }
            if (lastRead == null) {
                return FileStatus.NO_READ_BEFORE;
            }
            K key = lastRead;
            lastRead = null;
            return FileStatus.of(file.delete(key));
        });
    }

    /** DELETE by key (RANDOM or DYNAMIC access). */
    public String delete(K key) {
        requireAccess(AccessMode.SEQUENTIAL, "DELETE by key");
        refuseIfInputOnly("DELETE");
        record = null;
        return statement("DELETE", forced -> {
            if (mode != OpenMode.I_O) {
                return FileStatus.NOT_OPEN_FOR_I_O;
            }
            return FileStatus.of(file.delete(key));
        });
    }

    /** CLOSE. */
    public String close() {
        record = null;
        return statement("CLOSE", forced -> {
            if (mode == null) {
                return FileStatus.NOT_OPEN_ON_CLOSE;
            }
            endPosition();
            mode = null;
            lastRead = null;
            return FileStatus.OK;
        });
    }

    /**
     * Every record removed, in key order, by DELETE of its RECORD KEY (decision T2R2). The browse of the keyed file on a
     * table keeps only its position, not a cursor ({@code TableBrowse}, decision K11), so a record deleted after it was
     * returned does not change the next read.
     */
    private void removeEveryRecord() {
        try (Browse<R> all = file.browseFromTheFirst()) {
            for (FileResult<R> r = all.next(); r.condition() == FileCondition.NORMAL; r = all.next()) {
                K key = keyOf.apply(r.record().orElseThrow());
                if (file.delete(key) != FileCondition.NORMAL) {
                    throw new IllegalStateException(ddName() + ": OPEN OUTPUT could not remove the record of key " + key);
                }
            }
        }
    }

    private String found(R r) {
        record = r;
        lastRead = keyOf.apply(r);
        return FileStatus.OK;
    }

    private void endPosition() {
        if (browse != null) {
            browse.close();
        }
        browse = null;
        pending = null;
    }

    private void requireAccess(AccessMode not, String statement) {
        if (access == not) {
            throw new IllegalStateException(ddName() + ": " + statement + " is not a statement of ACCESS MODE " + access);
        }
    }

    /** A statement a file of another context does not offer: a programming error, thrown before it is announced. */
    private void refuseIfInputOnly(String statement) {
        if (inputOnly) {
            throw new IllegalStateException(ddName() + ": " + statement + " is not offered on a file of another context,"
                    + " declared INPUT from its api (IndexedFile.sequentialInput, IndexedFile.randomInput)");
        }
    }

    /**
     * The keyed file under a file of another context: the DD name, and the browse or the read its {@code api} offers.
     * {@link IndexedFile} refuses every other statement before it reaches this class; what is left here refuses too.
     */
    private static final class ApiInput<K, R> implements KeyedFile<K, R> {

        private final String ddName;
        private final Supplier<Browse<R>> fromTheFirst;    // null for RANDOM access
        private final Function<K, FileResult<R>> reader;   // null for SEQUENTIAL access, or a file only opened and closed

        ApiInput(String ddName, Supplier<Browse<R>> fromTheFirst, Function<K, FileResult<R>> reader) {
            this.ddName = Objects.requireNonNull(ddName, "ddName");
            this.fromTheFirst = fromTheFirst;
            this.reader = reader;
        }

        @Override
        public String name() {
            return ddName;
        }

        @Override
        public FileResult<R> read(K key) {
            if (reader == null) {
                throw refused("READ by key");
            }
            return reader.apply(key);
        }

        @Override
        public Browse<R> browseFromTheFirst() {
            if (fromTheFirst == null) {
                throw refused("READ");
            }
            return fromTheFirst.get();
        }

        @Override
        public FileResult<R> readForUpdate(K key) {
            throw refused("READ UPDATE");
        }

        @Override
        public FileCondition rewrite(R rec) {
            throw refused("REWRITE");
        }

        @Override
        public FileCondition deleteHeld() {
            throw refused("DELETE");
        }

        @Override
        public FileCondition delete(K key) {
            throw refused("DELETE");
        }

        @Override
        public FileCondition write(R rec) {
            throw refused("WRITE");
        }

        @Override
        public Browse<R> startBrowse(K key, StartMode mode) {
            throw refused("START");
        }

        @Override
        public <A> KeyedFile<A, R> alternatePath(String pathName, Class<A> keyType) {
            throw refused("an alternate path");
        }

        private IllegalStateException refused(String statement) {
            return new IllegalStateException(ddName + ": " + statement + " is not offered on a file of another context,"
                    + " declared INPUT from its api");
        }
    }
}
