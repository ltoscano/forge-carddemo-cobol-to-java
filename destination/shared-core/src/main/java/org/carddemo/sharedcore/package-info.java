/**
 * The shared core, the only code every context depends on: field codec ({@code codec}), comparators
 * ({@code compare}), record-file adapter ({@code file}), unit-of-work policy ({@code uow}), the compiler-option
 * profile ({@code profile}), the statements on the legacy DB2 tables and their SQLCA ({@code sql}). It knows no program, record or table of the application, with one exception: package
 * {@code online} holds what every online program needs, including the copybooks they all copy (COCOM01Y, COTTL01Y,
 * CSMSG01Y, CSDAT01Y, the symbolic maps); and package {@code mq} holds the MQ side of the three programs started by a
 * message (the six MQ copybooks and the MQ calls); and package {@code subprogram} holds the legacy subprograms that programs of several
 * contexts CALL (CSUTLDTC, with the CEEDAYS service it calls).
 */
package org.carddemo.sharedcore;
