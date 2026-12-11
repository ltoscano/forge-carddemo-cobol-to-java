/**
 * A file as a batch program sees it, and the paragraphs the batch programs repeat (issue #71, unit
 * {@code shared-batch-files}). What every translated batch program needs and would otherwise write again:
 *
 * <ul>
 *   <li>{@link org.carddemo.sharedcore.batch.IndexedFile} (a SELECT ... ORGANIZATION INDEXED, on a keyed file of
 *       the shared core) and {@link org.carddemo.sharedcore.batch.SequentialFile} (ORGANIZATION SEQUENTIAL, on a
 *       dataset in the legacy format): OPEN, READ, START, WRITE, REWRITE, DELETE, CLOSE, each answering the
 *       two-character FILE STATUS the program tests ({@link org.carddemo.sharedcore.batch.FileStatus}), each
 *       announced to {@link org.carddemo.sharedcore.program.JobStep#responses()} before it takes effect, a forced
 *       answer taken as the status.</li>
 *   <li>{@link org.carddemo.sharedcore.batch.RecordLayout}: a record of {@code data/layouts.json} as its bytes
 *       (cp037, FILLER included) and as the characters a DISPLAY of it shows, from the values of its fields.</li>
 *   <li>{@link org.carddemo.sharedcore.batch.BatchParagraphs}: 9910-DISPLAY-IO-STATUS, 9999-ABEND-PROGRAM and
 *       Z-GET-DB2-FORMAT-TIMESTAMP, written once because their text is the same in every program that has them.</li>
 * </ul>
 *
 * A program keeps its own paragraph names and its own WORKING-STORAGE (the status fields it tests, APPL-RESULT,
 * END-OF-FILE): these classes stand for the runtime of the files, not for the program.
 */
package org.carddemo.sharedcore.batch;
