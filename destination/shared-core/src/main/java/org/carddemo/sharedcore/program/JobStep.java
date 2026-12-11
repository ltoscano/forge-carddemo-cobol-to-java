package org.carddemo.sharedcore.program;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.carddemo.sharedcore.codec.Text;

/**
 * What a job step gives the program: the launch contract of a batch program.
 *
 * @param program  the legacy program name
 * @param parm     the PARM of the EXEC statement, for a program with {@code PROCEDURE DIVISION USING} (the text
 *                 only; the program sees its length as the platform passes it); empty when the step has none
 * @param clock    the clock of the run: CURRENT-DATE, ACCEPT FROM DATE/TIME read it, nothing else
 * @param sysin    standard input (an in-stream {@code SYSIN DD *}, read by ACCEPT), one line per card; empty
 *                 reader when the step has none
 * @param datasets every DD name the program declares (SELECT ... ASSIGN TO), bound to where the destination
 *                 keeps that data; a DD the job does not provide is bound to a dataset that is not allocated
 * @param log      the job log: one line per DISPLAY
 * @param platform the services of the platform the program calls (CEE3ABD, MVSWAIT)
 * @param database the database that holds the tables of {@link Dataset.Kind#TABLE} datasets; the program writes
 *                 through it under the unit-of-work policy of the shared core (F9)
 * @param responses where the program announces each file open, read and write, SQL statement, DL/I call and CALL
 *                 whose answer it tests, and where a test may force that answer ({@link Responses#NONE} outside
 *                 tests; decision PC1)
 */
public record JobStep(String program, Optional<String> parm, Clock clock, BufferedReader sysin,
        Map<String, Dataset> datasets, JobLog log, Platform platform, DataSource database, Responses responses) {

    /** The dataset bound to a DD name; a DD name the program does not declare is a programming error. */
    public Dataset dataset(String ddName) {
        Dataset d = datasets.get(ddName);
        if (d == null) {
            throw new IllegalArgumentException(program + ": DD " + ddName + " is not bound in this step");
        }
        return d;
    }

    /**
     * {@code ACCEPT field FROM SYSIN}, into an alphanumeric field (or a group) of {@code length} characters: the next
     * card of {@link #sysin()}, cut or padded with spaces as a MOVE does; spaces when no card is left (decision CW1,
     * what the reference runtime does). Each call takes one card.
     */
    public String acceptFromSysin(int length) {
        try {
            String card = sysin.readLine();
            return card == null ? Text.spaces(length) : Text.move(card, length);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
