package org.carddemo.sharedcore.file;

/**
 * Decision S5: the jobs that closed and reopened the online files around the batch window
 * ({@code legacy/app/jcl/CLOSEFIL.jcl:26-30}, OPENFIL) set and clear a flag per file. While a file is closed, online
 * access to it answers {@link FileCondition#NOT_OPEN}, the response the programs already handle.
 */
public interface FileBarrier {

    /**
     * A barrier that never closes: for a task outside a region (a test of one program, the parity harness), where no
     * job closes a file. Closing or opening through it is refused.
     */
    FileBarrier ALWAYS_OPEN = new FileBarrier() {
        @Override
        public boolean isOpenForOnline(String fileName) {
            return true;
        }

        @Override
        public void close(String fileName) {
            throw new UnsupportedOperationException("no region: this barrier cannot be closed");
        }

        @Override
        public void open(String fileName) {
            throw new UnsupportedOperationException("no region: this barrier cannot be opened");
        }
    };


    boolean isOpenForOnline(String fileName);

    /** CEMT SET FIL(name) CLO. */
    void close(String fileName);

    /** CEMT SET FIL(name) OPE. */
    void open(String fileName);
}
