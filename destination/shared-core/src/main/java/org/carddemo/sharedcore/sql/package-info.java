/**
 * The {@code EXEC SQL} of the programs on the legacy DB2 tables (issue #102, decisions TTR1 and NW4-1 of
 * decision-log.md): one statement at a time with DB2's statement atomicity inside the unit of work of the runtime, and
 * the SQLCA the programs read.
 *
 * <ul>
 *   <li>{@link org.carddemo.sharedcore.sql.ExecSql}: SELECT INTO, INSERT, UPDATE, DELETE and DECLARE CURSOR of one
 *       program run; the rule of -911.</li>
 *   <li>{@link org.carddemo.sharedcore.sql.SqlCursor}: OPEN, FETCH, CLOSE of a declared cursor.</li>
 *   <li>{@link org.carddemo.sharedcore.sql.Sqlca}: SQLCODE, SQLSTATE, SQLERRM (SQLERRML, SQLERRMC).</li>
 *   <li>{@link org.carddemo.sharedcore.sql.SqlCodes}: the one table from PostgreSQL's SQLSTATE to DB2's SQLCODE, and
 *       from SQLCODE to DB2's SQLSTATE.</li>
 * </ul>
 *
 * <p><b>How a data unit runs a statement and reads its SQLCODE.</b> The program makes one {@code ExecSql} per run:
 * {@code ExecSql.of(task)} for an online task (its unit of work is the task's, S13), or, for a batch step on DB2
 * data, {@code StepUnitOfWork.run(step.database(), uow -> { ExecSql sql = ExecSql.of(step, uow); ... return rc; })}
 * ({@link org.carddemo.sharedcore.uow.StepUnitOfWork}, policy BATCH_STEP_RECOVERABLE, F9). The data unit of the
 * context offers its operations in its {@code api} package and runs each with that {@code ExecSql}, passing the table
 * as the source names it (the resource of the test hook) and PostgreSQL SQL on the table of the loader:
 * <pre>{@code
 * Sqlca r = sql.update("CARDDEMO.TRANSACTION_TYPE",
 *         "UPDATE transaction_types.transaction_type SET tr_description = ? WHERE tr_type = ?", description, type);
 * if (r.sqlcode() == 0) ... else if (r.notFound()) ... else if (r.sqlcode() == SqlCodes.DEADLOCK_OR_TIMEOUT) ...
 * }</pre>
 * The program reads {@code sqlcode()}, {@code sqlstate()} and {@code sqlerrm()} (the 72-character group, as
 * {@code SQLERRM OF SQLCA}) of the result or of {@code sql.sqlca()}, where its COBOL reads them. After a failure the
 * unit of work is as it was before the statement and the program goes on; after -911 the work since the last commit
 * is undone and a new unit of work is open. Nothing here commits: commits stay where the COBOL issues them, through
 * {@link org.carddemo.sharedcore.uow.UnitOfWork}.
 */
package org.carddemo.sharedcore.sql;
