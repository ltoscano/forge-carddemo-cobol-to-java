package org.carddemo.authorizations.data;

/**
 * The DL/I status codes the data access of DBPAUTP0 answers (the PCB status of a CALL 'CBLTDLI', DIBSTAT of an
 * EXEC DLI), as the programs test them ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl:80-91},
 * {@code CBPAUP0C.cbl:227-237}, {@code PAUDBLOD.CBL:253-262}, {@code DBUNLDGS.CBL:232-256}). Meanings from IBM's IMS
 * documentation (DL/I status codes); not verified by execution: there is no IMS here.
 */
public final class DliStatus {

    private DliStatus() {
    }

    /** Two blanks: the call succeeded. */
    public static final String OK = "  ";
    /** GE: the segment asked for was not found (GU, GNP, or the parent of an ISRT). */
    public static final String NOT_FOUND = "GE";
    /** GB: a GN reached the end of the database. */
    public static final String END_OF_DATABASE = "GB";
    /** GP: a GNP with no parentage established (no successful GU or GN before it). */
    public static final String NO_PARENTAGE = "GP";
    /** II: an ISRT of a segment whose sequence field exists already under the same parent. */
    public static final String DUPLICATE = "II";
    /** DJ: a REPL or DLET not immediately preceded by a successful get of that segment on the PCB. */
    public static final String NO_PRECEDING_GET = "DJ";
    /** DA: a REPL or DLET whose I/O area has a sequence field other than the one of the segment got. */
    public static final String KEY_CHANGED = "DA";
    /** AM: a call the processing option of the PCB does not allow (ISRT, REPL, DLET with PROCOPT G). */
    public static final String NOT_ALLOWED_BY_PROCOPT = "AM";
    /** TC: EXEC DLI SCHD while a PSB is scheduled already in the task. */
    public static final String ALREADY_SCHEDULED = "TC";
    /** TE: EXEC DLI SCHD of a PSB that cannot be scheduled (here: one the database does not define). */
    public static final String CANNOT_SCHEDULE = "TE";
    /** TH: a DL/I call while no PSB is scheduled (after TERM or a syncpoint). */
    public static final String NOT_SCHEDULED = "TH";

    // The other statuses IBM lists as returned in DIBSTAT to a program that uses EXEC DLI commands
    // ({@link CommandInterface#RETURNABLE}). The data access never answers them by itself: they reach a program only
    // when a test forces them. Meanings quoted from IBM's topic "Specifying the DL/I interface block (DIB)".

    /** BA: "Data was unavailable." */
    public static final String DATA_UNAVAILABLE = "BA";
    /** BC: "A deadlock was detected." */
    public static final String DEADLOCK = "BC";
    /** FH: "The DEDB was inaccessible." */
    public static final String DEDB_INACCESSIBLE = "FH";
    /** FW: "More buffer space is required than normally allowed." */
    public static final String MORE_BUFFER_SPACE = "FW";
    /** GA: an unqualified GN or GNP returned a segment at a higher level than the last one returned. */
    public static final String HIGHER_LEVEL = "GA";
    /** GD: an ISRT without SEGMENT options for all levels above the segment inserted. */
    public static final String NO_PATH_FOR_INSERT = "GD";
    /** GG: a get with PROCOPT GOT or GON reached a segment with an invalid pointer. */
    public static final String INVALID_POINTER = "GG";
    /** GK: an unqualified GN or GNP returned a segment of another type at the same level. */
    public static final String OTHER_SEGMENT_TYPE = "GK";
    /** LB: a LOAD of a segment that exists already. */
    public static final String LOAD_DUPLICATE = "LB";
    /** NI: an ISRT or REPL that needs a duplicate entry in a secondary index that does not allow one. */
    public static final String DUPLICATE_INDEX_ENTRY = "NI";
    /** TG: "The program tried to terminate a PSB when one was not scheduled." */
    public static final String TERM_NOT_SCHEDULED = "TG";
}
