package org.carddemo.sharedcore.compare;

/** How a part of a key or of a sort field compares (decision S3: by field type, not one order for everything). */
public enum KeyType {
    /** Character data (keys, CH sort fields): EBCDIC cp037 byte order, shorter value padded with spaces. */
    CHARACTER,
    /** Zoned or packed numeric data (ZD/PD sort fields, numeric keys): by value, sign included. */
    NUMERIC
}
