package org.carddemo.sharedcore.batch;

import java.util.Optional;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Responses.Forced;

/**
 * What every file of a batch program has, whatever its organization: the DD name it is assigned to
 * ({@code SELECT ... ASSIGN TO CARDFILE}, {@code legacy/app/cbl/CBACT02C.cbl:29}), the FILE STATUS of its last
 * statement, and the way each statement meets the test hook of the step ({@link JobStep#responses()}, decision PC1):
 * announced as {@code (verb, DD name)} before it takes effect; a forced answer of class 0 ({@link
 * FileStatus#successful}) is performed, with its effects, and the forced value is the status; any other forced
 * answer is not performed and is the status. This is what CBACT02C did on its own before this class
 * ({@code CBACT02C.cbl:93-98} tests the status that follows).
 */
public abstract sealed class BatchFile permits IndexedFile, SequentialFile {

    /** What a statement does when it is performed; {@code forced} says it is performed because a test forced success. */
    @FunctionalInterface
    protected interface Statement {
        String perform(boolean forced);
    }

    private final JobStep step;
    private final String ddName;
    private String status = "  ";

    BatchFile(JobStep step, String ddName) {
        this.step = step;
        this.ddName = ddName;
    }

    /** The DD name, as the SELECT assigns it; the resource under which the statements are announced. */
    public final String ddName() {
        return ddName;
    }

    /** The FILE STATUS after the last statement: two characters, spaces before the first one. */
    public final String status() {
        return status;
    }

    /** The dataset of the DD in this step. */
    protected final Dataset dataset() {
        return step.dataset(ddName);
    }

    /** Runs one statement through the test hook and keeps its status. */
    protected final String statement(String verb, Statement statement) {
        Optional<Forced> forced = step.responses().at(verb, ddName);
        if (forced.isEmpty()) {
            status = statement.perform(false);
            return status;
        }
        String answer = FileStatus.of(forced.get());
        if (FileStatus.successful(answer)) {
            statement.perform(true);
        }
        status = answer;
        return status;
    }
}
