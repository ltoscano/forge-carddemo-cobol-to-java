package org.carddemo.sharedcore.batch;

/**
 * The {@code ACCESS MODE} clause of an indexed file's SELECT: SEQUENTIAL reads in key order and writes
 * ({@code legacy/app/cbl/CBACT02C.cbl:31}), RANDOM reads, writes, rewrites and deletes by key
 * ({@code CBACT04C.cbl:43}), DYNAMIC does both (no batch program of the legacy uses it).
 */
public enum AccessMode { SEQUENTIAL, RANDOM, DYNAMIC }
