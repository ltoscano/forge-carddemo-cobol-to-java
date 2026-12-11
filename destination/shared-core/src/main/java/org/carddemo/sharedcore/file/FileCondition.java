package org.carddemo.sharedcore.file;

/**
 * The outcome of an operation on a record file, one to one with the conditions the legacy programs test: the CICS
 * response (online) and the FILE STATUS (batch). A translated program tests these values where the COBOL tested
 * the response or the status, and nothing else.
 */
public enum FileCondition {
    /** DFHRESP(NORMAL) ({@code legacy/app/cbl/COACTVWC.cbl:739}); FILE STATUS '00' ({@code CBACT01C.cbl:245}). */
    NORMAL,
    /** DFHRESP(NOTFND) ({@code COACTVWC.cbl:741}); FILE STATUS '23' ({@code CBACT04C.cbl:436}). */
    NOT_FOUND,
    /** DFHRESP(DUPREC), the key exists on a write ({@code COCRDLIC.cbl:1158}); FILE STATUS '22'. */
    DUPLICATE_KEY,
    /**
     * DFHRESP(DUPKEY): the record is returned and more records with the same alternate key follow
     * ({@code COUSR01C.cbl:260}, {@code COBIL00C.cbl:533}); FILE STATUS '02'.
     */
    DUPLICATE_ALTERNATE_KEY,
    /** DFHRESP(ENDFILE) on a browse ({@code COUSR00C.cbl:634}); FILE STATUS '10' ({@code CBACT01C.cbl:180}). */
    END_OF_FILE,
    /**
     * DFHRESP(NOTOPEN); FILE STATUS '35'. Also the answer to online access while the batch window has closed the file
     * (decision S5: CLOSEFIL/OPENFIL become a barrier per file).
     */
    NOT_OPEN,
    /** DFHRESP(INVREQ): for example REWRITE or DELETE without a READ UPDATE before it. */
    INVALID_REQUEST
}
