package org.carddemo.sharedcore.file;

import java.nio.file.Path;

/**
 * A generation data group (GDG): versioned files of one base name ({@code AWS.M2.CARDDEMO.TRANSACT.BKUP(+1)}). In a
 * job step, (0) is the latest catalogued generation, (-1) the one before, (+1) the new one the step creates; the new
 * generation becomes (0) when the step ends normally and is removed when it abends (DISP=(NEW,CATLG,DELETE)), and
 * the oldest generation beyond the limit of the base is rolled off.
 */
public interface GenerationGroup {

    /** The file of a relative generation: 0, -1, ... for existing generations; +1 for the one being created. */
    Path resolve(int relative);

    /** End of step: catalogue the new generation (normal end) or remove it (abend). */
    void endStep(boolean normalEnd);
}
