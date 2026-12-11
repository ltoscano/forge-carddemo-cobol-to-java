package org.carddemo.sharedcore.file;

/**
 * A browse started by {@link KeyedFile#startBrowse}: STARTBR, READNEXT, READPREV, ENDBR (online) or START and READ
 * NEXT (batch). Records come in the order of the key ({@link org.carddemo.sharedcore.compare.Comparators}); on an
 * alternate path, duplicates come in the order decided by S11. Changing direction returns the record last returned
 * again (CICS: READPREV after READNEXT), as {@code legacy/app/cbl/COCRDLIC.cbl:1294-1322} relies on when paging
 * back. The position survives between interactions only if the caller keeps the last key and starts again.
 */
public interface Browse<R> extends AutoCloseable {

    /** READNEXT: the next record, or END_OF_FILE. */
    FileResult<R> next();

    /** READPREV: the previous record, or END_OF_FILE. */
    FileResult<R> previous();

    /** ENDBR. */
    @Override
    void close();
}
