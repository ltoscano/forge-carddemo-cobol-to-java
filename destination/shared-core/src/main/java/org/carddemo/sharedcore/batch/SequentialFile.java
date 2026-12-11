package org.carddemo.sharedcore.batch;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Optional;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;

/**
 * A {@code SELECT ... ORGANIZATION IS SEQUENTIAL} of a batch program, on a dataset kept as a file in the legacy
 * format ({@link Dataset.Kind#FILE}, decision P5): fixed-length records one after the other, or variable-length
 * records ({@code RECORDING MODE IS V}, {@code legacy/app/cbl/CBACT01C.cbl:80-85}) each preceded by its RDW (two
 * bytes big-endian, the record length plus 4, then two zero bytes), as z/OS writes them. Records are bytes in the
 * code page of the data (cp037); {@link RecordLayout} turns them into field values and back. Fourteen files of six
 * programs are declared so ({@code CBACT01C.cbl:35-48}, {@code CBIMPORT.cbl:43-71}, {@code CBTRN02C.cbl},
 * {@code CBTRN03C.cbl}, {@code PAUDBLOD.CBL}, {@code PAUDBUNL.CBL}, ...). Every statement is announced to the test
 * hook ({@link BatchFile}) with the verb of the source: OPEN, READ, WRITE, CLOSE.
 *
 * <ul>
 *   <li>OPEN INPUT or EXTEND of a dataset that is not there: 35; OUTPUT creates it, or empties it.</li>
 *   <li>READ: 00 with the next record ({@link #recordRead()}), 10 at the end ({@code CBTRN02C.cbl:347-351}), 46 after the
 *       end.</li>
 *   <li>WRITE: 00 ({@code CBACT01C.cbl:243-245}); a variable-length record outside the sizes of its FD: 44, not
 *       written. A record is on the file once written, before CLOSE, as every write of decision F9.</li>
 *   <li>A statement the mode of the OPEN does not allow: 41, 42, 47, 48 ({@link FileStatus}). OPEN I-O and REWRITE
 *       of a sequential file are not provided: no program of the legacy uses them.</li>
 * </ul>
 *
 * Values observed on the reference runtime (GnuCOBOL 3.2) with the probe in
 * {@code shared-core/src/test/resources/batch/file-status-probe/}.
 */
public final class SequentialFile extends BatchFile {

    private final int minLength;
    private final int maxLength;
    private final boolean variable;
    private OpenMode mode;
    private InputStream in;
    private OutputStream out;
    private boolean atEnd;
    private byte[] record;

    private SequentialFile(JobStep step, String ddName, int minLength, int maxLength, boolean variable) {
        super(step, ddName);
        if (minLength < 1 || maxLength < minLength) {
            throw new IllegalArgumentException(ddName + ": record sizes " + minLength + " to " + maxLength);
        }
        this.minLength = minLength;
        this.maxLength = maxLength;
        this.variable = variable;
    }

    /** Fixed-length records of {@code recordLength} bytes (the length of the FD record). */
    public static SequentialFile fixed(JobStep step, String ddName, int recordLength) {
        return new SequentialFile(step, ddName, recordLength, recordLength, false);
    }

    /** Variable-length records of {@code minLength} to {@code maxLength} bytes ({@code RECORD IS VARYING IN SIZE FROM .. TO ..}). */
    public static SequentialFile variable(JobStep step, String ddName, int minLength, int maxLength) {
        return new SequentialFile(step, ddName, minLength, maxLength, true);
    }

    /**
     * The bytes of the record the last READ returned, for its {@code INTO}: empty when that READ returned none (end of
     * file, not performed, or a forced success with nothing to read), and after any other statement.
     */
    public Optional<byte[]> recordRead() {
        return Optional.ofNullable(record).map(byte[]::clone);
    }

    public boolean isOpen() {
        return mode != null;
    }

    /** OPEN INPUT, OUTPUT or EXTEND. */
    public String open(OpenMode openMode) {
        if (openMode == OpenMode.I_O) {
            throw new UnsupportedOperationException(ddName() + ": OPEN I-O of a sequential file is not used by the legacy");
        }
        record = null;
        return statement("OPEN", forced -> {
            if (mode != null) {
                return FileStatus.ALREADY_OPEN;
            }
            Dataset d = dataset();
            try {
                if (openMode == OpenMode.OUTPUT) {
                    d.allocate();
                    out = new BufferedOutputStream(Files.newOutputStream(d.file(), StandardOpenOption.TRUNCATE_EXISTING));
                } else if (!d.allocated()) {
                    if (!forced) {
                        return FileStatus.NOT_THERE;
                    }
                    // forced to succeed on a dataset that is not there: read as an empty file, not created;
                    // extended, it is created
                    if (openMode == OpenMode.INPUT) {
                        in = InputStream.nullInputStream();
                    } else {
                        d.allocate();
                        openExisting(d, openMode);
                    }
                } else {
                    openExisting(d, openMode);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(ddName() + ": OPEN " + openMode, e);
            }
            mode = openMode;
            atEnd = false;
            return FileStatus.OK;
        });
    }

    private void openExisting(Dataset d, OpenMode openMode) throws IOException {
        if (openMode == OpenMode.INPUT) {
            in = new BufferedInputStream(Files.newInputStream(d.file()));
        } else {
            out = new BufferedOutputStream(Files.newOutputStream(d.file(), StandardOpenOption.APPEND));
        }
    }

    /** READ (AT END): the next record. */
    public String read() {
        record = null;
        return statement("READ", forced -> {
            if (mode != OpenMode.INPUT) {
                return FileStatus.NOT_OPEN_FOR_INPUT;
            }
            if (atEnd) {
                return FileStatus.NO_NEXT_RECORD;
            }
            try {
                byte[] r = variable ? readVariable() : readBytes(maxLength, true);
                if (r == null) {
                    atEnd = true;
                    return FileStatus.END_OF_FILE;
                }
                record = r;
                return FileStatus.OK;
            } catch (IOException e) {
                throw new UncheckedIOException(ddName() + ": READ", e);
            }
        });
    }

    private byte[] readVariable() throws IOException {
        byte[] rdw = readBytes(4, true);
        if (rdw == null) {
            return null;
        }
        int length = ((rdw[0] & 0xff) << 8 | (rdw[1] & 0xff)) - 4;
        if (length < 0) {
            throw new IllegalStateException(ddName() + ": a record descriptor word with length " + (length + 4));
        }
        return readBytes(length, false);
    }

    /** {@code n} bytes, or null at the end of the file when {@code endAllowed}; a record cut by the end is a data error. */
    private byte[] readBytes(int n, boolean endAllowed) throws IOException {
        byte[] b = in.readNBytes(n);
        if (b.length == 0 && endAllowed && n > 0) {
            return null;
        }
        if (b.length != n) {
            throw new IllegalStateException(ddName() + ": the file ends inside a record (" + b.length + " of " + n + " bytes)");
        }
        return b;
    }

    /** WRITE of a record: the bytes of the FD record (fixed length) or of the record and its length (variable). */
    public String write(byte[] rec) {
        if (!variable && rec.length != maxLength) {
            throw new IllegalArgumentException(ddName() + ": a record of " + rec.length + " bytes for records of " + maxLength);
        }
        byte[] data = Arrays.copyOf(rec, rec.length);
        record = null;
        return statement("WRITE", forced -> {
            if (mode != OpenMode.OUTPUT && mode != OpenMode.EXTEND) {
                return FileStatus.NOT_OPEN_FOR_OUTPUT;
            }
            if (data.length < minLength || data.length > maxLength) {
                return FileStatus.BOUNDARY_VIOLATION;
            }
            try {
                if (variable) {
                    int n = data.length + 4;
                    out.write(new byte[] {(byte) (n >> 8), (byte) n, 0, 0});
                }
                out.write(data);
                out.flush();                    // on the file when written, as the writes of F9: an abend after it leaves it there
            } catch (IOException e) {
                throw new UncheckedIOException(ddName() + ": WRITE", e);
            }
            return FileStatus.OK;
        });
    }

    /** CLOSE. */
    public String close() {
        record = null;
        return statement("CLOSE", forced -> {
            if (mode == null) {
                return FileStatus.NOT_OPEN_ON_CLOSE;
            }
            try {
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException e) {
                throw new UncheckedIOException(ddName() + ": CLOSE", e);
            } finally {
                in = null;
                out = null;
                mode = null;
            }
            return FileStatus.OK;
        });
    }
}
