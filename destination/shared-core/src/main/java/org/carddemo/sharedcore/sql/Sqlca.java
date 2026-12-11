package org.carddemo.sharedcore.sql;

/**
 * The SQL communication area a program reads after each statement ({@code EXEC SQL INCLUDE SQLCA}: there is no
 * copybook for it in {@code legacy/}, DB2's precompiler supplies it), with the three fields the programs of the legacy
 * read: SQLCODE ({@code legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1484-1567},
 * {@code COTRTLIC.cbl:1852-1880}, {@code COBTUPDT.cbl:149-160}), SQLSTATE
 * ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl:209, 237}) and SQLERRM ({@code COTRTUPC.cbl:1504,
 * 1574, 1614, 1645-1646, 1658}). Names and widths follow the DB2 for z/OS SQLCA: SQLSTATE is five characters,
 * SQLERRML the length of SQLERRMC (0 to 70, 0 meaning SQLERRMC is not pertinent), SQLERRMC message tokens, not a
 * sentence (see {@link #sqlerrmc()}). No program reads SQLERRD, SQLWARN or SQLERRP
 * ({@code grep -rni 'SQLERRD\|SQLWARN\|SQLERRP' legacy/} finds nothing), so they are not here.
 *
 * @param sqlcode  0 success; +100 no row (SELECT INTO, FETCH, an INSERT, UPDATE or DELETE that touched no row); a
 *                 positive value other than 100 a warning (the statement was performed); a negative value a failure
 *                 (the statement was not performed). The codes are listed in {@link SqlCodes}.
 * @param sqlstate DB2's SQLSTATE for that code (not PostgreSQL's where they differ: a delete refused by a foreign key
 *                 is 23504 in DB2, 23503 in PostgreSQL)
 * @param sqlerrmc the message tokens, at most 70 characters; empty when there are none
 */
public record Sqlca(int sqlcode, String sqlstate, String sqlerrmc) {

    /** The longest SQLERRMC of DB2 (VARCHAR(70)). */
    public static final int SQLERRMC_LENGTH = 70;

    /** The SQLCA after a successful statement. */
    public static final Sqlca SUCCESSFUL = new Sqlca(0, "00000", "");

    public Sqlca {
        if (sqlstate == null || sqlstate.length() != 5) {
            throw new IllegalArgumentException("SQLSTATE is five characters: " + sqlstate);
        }
        sqlerrmc = sqlerrmc == null ? "" : sqlerrmc;
        if (sqlerrmc.length() > SQLERRMC_LENGTH) {
            sqlerrmc = sqlerrmc.substring(0, SQLERRMC_LENGTH);
        }
    }

    /** SQLCODE {@code = ZERO}. */
    public boolean successful() {
        return sqlcode == 0;
    }

    /** SQLCODE {@code = +100}. */
    public boolean notFound() {
        return sqlcode == SqlCodes.NOT_FOUND;
    }

    /** SQLERRML: the length of {@link #sqlerrmc()}, 0 to 70. */
    public int sqlerrml() {
        return sqlerrmc.length();
    }

    /**
     * {@code SQLERRM OF SQLCA} as a COBOL program sees the group: in COBOL SQLERRM includes SQLERRML and SQLERRMC (IBM,
     * "Description of SQLCA fields", note 3), so it is 72 bytes, the halfword SQLERRML first. Here: two characters
     * whose code points are the high and low byte of SQLERRML, then SQLERRMC padded with spaces to 70. A program that
     * STRINGs {@code SQLERRM OF SQLCA} DELIMITED BY SIZE, as COTRTUPC does ({@code COTRTUPC.cbl:1504}), takes this.
     */
    public String sqlerrm() {
        int l = sqlerrml();
        return String.valueOf((char) (l >>> 8)) + (char) (l & 0xFF) + sqlerrmc + " ".repeat(SQLERRMC_LENGTH - l);
    }
}
