package org.carddemo.sharedcore.testing;

import java.util.HashSet;
import java.util.Set;
import org.carddemo.sharedcore.file.FileBarrier;

/**
 * The barrier of the batch window (decision S5) in memory, for tests: {@link #close} is CEMT SET FIL(name) CLO and
 * {@link #open} is CEMT SET FIL(name) OPE, as the jobs CLOSEFIL and OPENFIL issue them
 * ({@code legacy/app/jcl/CLOSEFIL.jcl:26-30}); every file starts open, and a file and its alternate index path close
 * separately, each by the name the programs use for it (CXACAIX and CCXREF, decision K10). Online access to a closed
 * file answers NOT_OPEN, the response the programs already handle. Use it wherever a test of a keyed file needs to
 * close one, rather than writing another (decision AR1); the product's barrier is the region's.
 *
 * <p>Not final: a test may keep a local name for it by extending it with no body.
 */
public class InMemoryFileBarrier implements FileBarrier {

    private final Set<String> closed = new HashSet<>();

    @Override
    public boolean isOpenForOnline(String fileName) {
        return !closed.contains(fileName);
    }

    @Override
    public void close(String fileName) {
        closed.add(fileName);
    }

    @Override
    public void open(String fileName) {
        closed.remove(fileName);
    }
}
