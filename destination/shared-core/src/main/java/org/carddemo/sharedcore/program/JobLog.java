package org.carddemo.sharedcore.program;

/**
 * The job log of a step (SYSOUT): one call per line the program DISPLAYs, without the line end, with the
 * characters the line holds (a low-value byte is U+0000, as the reference runtime writes it).
 */
@FunctionalInterface
public interface JobLog {

    void line(String text);
}
