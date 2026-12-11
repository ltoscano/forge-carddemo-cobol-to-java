package org.carddemo.sharedcore.file;

/**
 * What was a keyed file (VSAM KSDS) with the semantics the programs rely on: every program of every context is
 * translated against these operations, so that they all behave the same way. The implementation on PostgreSQL is
 * written with the first context that needs it and tested against the real database
 * (suggested-destination-stack.md, section 4: every read in key order with an explicit ORDER BY, binary collation,
 * EBCDIC order where keys mix letters and digits).
 *
 * @param <K> the key (the primary key, or the alternate key of a path)
 * @param <R> the record
 */
public interface KeyedFile<K, R> {

    /** The file as the legacy names it (the DD name or the CICS file name), for messages and the barrier of S5. */
    String name();

    /** READ with the full key: NORMAL with the record, NOT_FOUND, NOT_OPEN; on a non-unique alternate path DUPLICATE_ALTERNATE_KEY when more records have the same key. */
    FileResult<R> read(K key);

    /** READ UPDATE: as read, and the record stays held for this unit of work until rewrite, delete or the end of the unit of work. */
    FileResult<R> readForUpdate(K key);

    /** REWRITE of the record held by readForUpdate; INVALID_REQUEST if none is held. */
    FileCondition rewrite(R record);

    /** DELETE of the record held by readForUpdate; INVALID_REQUEST if none is held. */
    FileCondition deleteHeld();

    /** DELETE by key: NORMAL or NOT_FOUND. */
    FileCondition delete(K key);

    /** WRITE: NORMAL, or DUPLICATE_KEY if the key exists (the file is not changed). */
    FileCondition write(R record);

    /** STARTBR / START: a browse positioned on the key with the given mode; NOT_FOUND is returned by the first next() if nothing qualifies. */
    Browse<R> startBrowse(K key, StartMode mode);

    /**
     * Every record in key order from the first, as a sequential READ reads it after OPEN (ACCESS SEQUENTIAL, no
     * START): END_OF_FILE at the end, and at once on an empty file (decision K6). Implemented by the keyed file on a
     * table; an implementation that has no such read refuses it.
     */
    default Browse<R> browseFromTheFirst() {
        throw new UnsupportedOperationException(name() + " cannot be read from its first record");
    }

    /** A non-unique alternate index path over the same records (three in the legacy: the AIX of CARDDATA, CARDXREF and TRANSACT). */
    <A> KeyedFile<A, R> alternatePath(String pathName, Class<A> keyType);
}
