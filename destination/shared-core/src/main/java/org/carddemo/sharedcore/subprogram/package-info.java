/**
 * The legacy subprograms that programs of several contexts CALL, kept apart from the contracts of
 * {@code org.carddemo.sharedcore.program} (issue #160, unit {@code shared-date-routines}, decisions AUPR1 and NW13-1):
 *
 * <ul>
 *   <li>{@link org.carddemo.sharedcore.subprogram.Csutldtc}: CSUTLDTC ({@code legacy/app/cbl/CSUTLDTC.cbl}), the date
 *       check called by CORPT00C ({@code CORPT00C.cbl:392}), COTRN02C ({@code COTRN02C.cbl:393}) and, through the
 *       copybook CSUTLDPY ({@code CSUTLDPY.cpy:293}), COACTUPC; with the Language Environment service CEEDAYS it
 *       calls, beside it. Moved here from {@code transactions} unchanged.</li>
 * </ul>
 */
package org.carddemo.sharedcore.subprogram;
