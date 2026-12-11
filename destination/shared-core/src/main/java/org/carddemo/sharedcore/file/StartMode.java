package org.carddemo.sharedcore.file;

/**
 * How a browse or a positioned read finds its first record: STARTBR/START with GTEQ or with EQUAL. Each translated
 * program states the mode its COBOL statement uses; there is no default here, because the defaults of CICS and of
 * batch START differ and must be read from the statement and the vendor manual.
 */
public enum StartMode { EQUAL, GREATER_OR_EQUAL }
