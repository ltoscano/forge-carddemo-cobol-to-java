package org.carddemo.sharedcore.batch;

/**
 * The mode of an OPEN statement: {@code OPEN INPUT} ({@code legacy/app/cbl/CBACT02C.cbl:120}), {@code OPEN OUTPUT}
 * ({@code CBACT01C.cbl:336}), {@code OPEN I-O} ({@code CBACT04C.cbl:291}) and {@code OPEN EXTEND} (no program of
 * the legacy uses it).
 */
public enum OpenMode { INPUT, OUTPUT, I_O, EXTEND }
