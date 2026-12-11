package org.carddemo.sharedcore.file;

/**
 * A sequential file as the batch programs use it: records read in order to END_OF_FILE, or written in order. The
 * bytes of each record are fixed by its layout (fixed-length records, byte for byte, padding and filler included).
 */
public interface SequentialFile<R> extends AutoCloseable {

    /** READ ... AT END: NORMAL with the record, or END_OF_FILE. */
    FileResult<R> readNext();

    /** WRITE. */
    void write(R record);

    @Override
    void close();
}
