package org.carddemo.batch.dataset;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.carddemo.sharedcore.file.GenerationGroup;

/**
 * A generation data group as one job sees it. The relative generations are resolved against the generation that
 * was the latest when the job first referred to the group, and stay so until the job ends, as z/OS resolves them:
 * a step that reads {@code (+1)} after an earlier step of the same job created it reads that new generation
 * ({@code legacy/app/jcl/TRANREPT.jcl:33} then {@code :39}), and {@code (0)} keeps naming the generation that was
 * current when the job started. The new generation is catalogued at the normal end of the step that creates it
 * (its file stays) and, if that step ends abnormally, removed (DISP=(NEW,CATLG,DELETE)) or catalogued all the same
 * (DISP=(NEW,CATLG), {@code legacy/app/jcl/DEFGDGD.jcl:41}). Once a generation is catalogued, the limit of the group's
 * definition applies: the oldest generations beyond it are rolled off ({@link Catalog#rollOff}, the definitions of
 * {@code legacy/app/jcl/DEFGDGB.jcl}); a group with no definition has no limit (decision DJ3).
 */
public final class GenerationDataGroup implements GenerationGroup {

    private final Catalog catalog;
    private final String base;
    private final int current;
    private Path createdInStep;
    private boolean keepOnAbend;

    public GenerationDataGroup(Catalog catalog, String base) {
        this.catalog = catalog;
        this.base = base;
        this.current = catalog.latestGeneration(base);
    }

    @Override
    public Path resolve(int relative) {
        return catalog.generation(base, current + relative);
    }

    /** Whether the relative generation names one that can exist: (0) of an empty group does not. */
    public boolean exists(int relative) {
        return current + relative >= 1;
    }

    /** The step allocates a new generation: an empty file, removed if the step ends abnormally. */
    public Path create(int relative) {
        return create(relative, false);
    }

    /** The step allocates a new generation: an empty file, kept and catalogued on an abnormal end if {@code keep}. */
    public Path create(int relative, boolean keep) {
        Path p = resolve(relative);
        try {
            Files.createDirectories(p.getParent());
            Files.write(p, new byte[0]);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        createdInStep = p;
        keepOnAbend = keep;
        return p;
    }

    @Override
    public void endStep(boolean normalEnd) {
        if (createdInStep != null) {
            if (normalEnd || keepOnAbend) {
                catalog.rollOff(base);
            } else {
                try {
                    Files.deleteIfExists(createdInStep);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
        createdInStep = null;
    }
}
