package org.carddemo.transactiontypes.batch;

import java.math.BigDecimal;
import org.carddemo.sharedcore.batch.OpenMode;
import org.carddemo.sharedcore.batch.SequentialFile;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.uow.StepUnitOfWork;
import org.carddemo.transactiontypes.data.TransactionTypeTable;

/**
 * COBTUPDT, "Update Transaction type based on user input" ({@code legacy/app/app-transaction-type-db2/cbl/COBTUPDT.cbl}):
 * reads the update cards of INPFILE one by one and, by the first column, inserts (A), updates (U) or deletes (D) a row
 * of {@code CARDDEMO.TRANSACTION_TYPE}, or ignores a comment (*). Started by job MNTTRDB2, step STEP1, under
 * {@code IKJEFT01} with {@code DSN RUN PROGRAM(COBTUPDT) PLAN(CARDDEMO)} ({@code jcl/MNTTRDB2.jcl:21-30}).
 *
 * <p>Paragraph names are the COBOL ones. INPFILE is the {@link SequentialFile} of the shared core, fixed records of
 * the 53 bytes of the FD (decision TT7); the statements go through {@link TransactionTypeTable} on the
 * {@link ExecSql} of the step, in the step's unit of work ({@link StepUnitOfWork}, decision SQ1): the program never
 * commits, so the whole step is one unit of work, committed at its normal end.
 *
 * <p>Oddities of the source kept as they are:
 * <ul>
 *   <li>9999-ABEND does not abend ({@code :230-233}): it displays WS-RETURN-MSG, moves 4 to RETURN-CODE and the
 *       program goes on with the next card. RETURN-CODE is never set back to 0.</li>
 *   <li>WS-RETURN-MSG X(80) is never cleared, and STRING does not pad: a message shorter than the one before keeps
 *       the tail of the one before ({@code :123-127, 155-161, 181-183, 211-213}).</li>
 *   <li>A positive SQLCODE is displayed by no branch; for INSERT, +100 is not tested either ({@code :151-163}).</li>
 *   <li>The FILE STATUS is never tested after READ or CLOSE, and after OPEN it is only displayed
 *       ({@code :83-88, 101-106, 235}): a READ that fails without the AT END condition leaves WS-INPUT-REC as it was
 *       and the card is processed again; after an OPEN that fails no READ ever reaches the end, so the loop never
 *       ends, as the legacy's would not.</li>
 *   <li>0001-OPEN-FILES is not PERFORMed: control falls through it into 1001-READ-NEXT-RECORDS ({@code :82-99}).</li>
 * </ul>
 */
public final class COBTUPDT implements BatchProgram {

    /** SELECT TR-RECORD ASSIGN TO INPFILE ({@code COBTUPDT.cbl:31-34}). */
    static final String DD = "INPFILE";
    /** FD TR-RECORD: INPUT-TYPE X(1), INPUT-TR-NUMBER X(2), INPUT-TR-DESC X(50) ({@code COBTUPDT.cbl:39-46}). */
    static final int RECORD_LENGTH = 53;
    /** WS-RETURN-MSG PIC X(80) ({@code COBTUPDT.cbl:61}). */
    static final int RETURN_MSG_LENGTH = 80;
    /** WS-VAR-SQLCODE PIC ----9 ({@code COBTUPDT.cbl:65}). */
    static final String SQLCODE_PICTURE = "----9";

    @Override
    public String name() {
        return "COBTUPDT";
    }

    @Override
    public int run(JobStep step) {
        return StepUnitOfWork.run(step.database(),
                unitOfWork -> new Run(step, new TransactionTypeTable(ExecSql.of(step, unitOfWork))).procedure());
    }

    /** The WORKING-STORAGE of one execution. */
    private static final class Run {

        private final JobStep step;
        private final TransactionTypeTable table;
        private final SequentialFile trRecord;                          // TR-RECORD (SELECT, :31-34)

        private String lastrec = " ";                                   // LASTREC X(1) VALUE SPACES
        private String wsReturnMsg = Text.spaces(RETURN_MSG_LENGTH);    // WS-RETURN-MSG X(80) VALUE SPACES
        private String wsVarSqlcode;                                    // WS-VAR-SQLCODE ----9
        private String wsInfStatus = "  ";                              // WS-INF-STATUS X(2)
        private String wsInputRec = Text.spaces(RECORD_LENGTH);         // WS-INPUT-REC, 53 characters, VALUE SPACES
        private int returnCode;                                         // RETURN-CODE

        Run(JobStep step, TransactionTypeTable table) {
            this.step = step;
            this.table = table;
            this.trRecord = SequentialFile.fixed(step, DD, RECORD_LENGTH);
        }

        /** INPUT-REC-TYPE X(1). */
        private String inputRecType() {
            return wsInputRec.substring(0, 1);
        }

        /** INPUT-REC-NUMBER X(2). */
        private String inputRecNumber() {
            return wsInputRec.substring(1, 3);
        }

        /** INPUT-REC-DESC X(50). */
        private String inputRecDesc() {
            return wsInputRec.substring(3, RECORD_LENGTH);
        }

        /** PROCEDURE DIVISION: 0001-OPEN-FILES, falling through into 1001-READ-NEXT-RECORDS, which ends with STOP RUN. */
        int procedure() {
            openFiles0001();
            readNextRecords1001();
            return returnCode;                                          // STOP RUN (:99)
        }

        /** 0001-OPEN-FILES, {@code COBTUPDT.cbl:82-89}. */
        private void openFiles0001() {
            wsInfStatus = trRecord.open(OpenMode.INPUT);                // OPEN INPUT TR-RECORD
            if (wsInfStatus.equals("00")) {
                display("OPEN FILE OK");
            } else {
                display("OPEN FILE NOT OK");
            }
        }

        /** 1001-READ-NEXT-RECORDS, {@code COBTUPDT.cbl:91-99}, up to STOP RUN. */
        private void readNextRecords1001() {
            readRecords1002();
            while (!lastrec.equals("Y")) {
                treatRecord1003();
                readRecords1002();
            }
            closeStop2001();
        }

        /** 1002-READ-RECORDS, {@code COBTUPDT.cbl:100-107}. */
        private void readRecords1002() {
            wsInfStatus = trRecord.read();                              // READ TR-RECORD NEXT RECORD INTO WS-INPUT-REC
            trRecord.recordRead().ifPresent(r -> wsInputRec = Text.decode(r, CodePage.CP037));
            if (wsInfStatus.charAt(0) == '1') {                         // AT END: the status of class 1
                lastrec = "Y";
            }
            if (!lastrec.equals("Y")) {
                display("PROCESSING   " + wsInputRec);
            }
        }

        /** 1003-TREAT-RECORD, {@code COBTUPDT.cbl:109-130}. */
        private void treatRecord1003() {
            switch (inputRecType()) {
                case "A" -> {
                    display("ADDING RECORD");
                    insertDb10031();
                }
                case "U" -> {
                    display("UPDATING RECORD");
                    updateDb10032();
                }
                case "D" -> {
                    display("DELETING RECORD");
                    deleteDb10033();
                }
                case "*" -> display("IGNORING COMMENTED LINE");
                default -> {
                    wsReturnMsg = StringStatement.string()
                            .delimitedBySize("ERROR: TYPE NOT VALID")
                            .into(wsReturnMsg);
                    abend9999();
                }
            }
        }

        /** 10031-INSERT-DB, {@code COBTUPDT.cbl:132-164}. */
        private void insertDb10031() {
            int sqlcode = table.insert(inputRecNumber(), inputRecDesc()).sqlcode();   // INSERT ... VALUES (:INPUT-REC-NUMBER, :INPUT-REC-DESC)
            moveSqlcode(sqlcode);
            if (sqlcode == 0) {
                display("RECORD INSERTED SUCCESSFULLY");
            } else if (sqlcode < 0) {
                errorAccessing();
                abend9999();
            }
        }

        /** 10032-UPDATE-DB, {@code COBTUPDT.cbl:166-195}. */
        private void updateDb10032() {
            int sqlcode = table.update(inputRecNumber(), inputRecDesc()).sqlcode();   // UPDATE ... SET TR_DESCRIPTION = :INPUT-REC-DESC
            moveSqlcode(sqlcode);                                                       //   WHERE TR_TYPE = :INPUT-REC-NUMBER
            if (sqlcode == 0) {
                display("RECORD UPDATED SUCCESSFULLY");
            } else if (sqlcode == 100) {
                noRecordsFound();
                abend9999();
            } else if (sqlcode < 0) {
                errorAccessing();
                abend9999();
            }
        }

        /** 10033-DELETE-DB, {@code COBTUPDT.cbl:196-226}. */
        private void deleteDb10033() {
            int sqlcode = table.delete(inputRecNumber()).sqlcode();     // DELETE ... WHERE TR_TYPE = :INPUT-REC-NUMBER
            moveSqlcode(sqlcode);
            if (sqlcode == 0) {
                display("RECORD DELETED SUCCESSFULLY");
            } else if (sqlcode == 100) {
                noRecordsFound();
                abend9999();
            } else if (sqlcode < 0) {
                errorAccessing();
                abend9999();
            }
        }

        /** MOVE SQLCODE TO WS-VAR-SQLCODE ({@code :149, 176, 205}). */
        private void moveSqlcode(int sqlcode) {
            wsVarSqlcode = NumericEdit.format(BigDecimal.valueOf(sqlcode), SQLCODE_PICTURE);
        }

        /** STRING 'Error accessing:' ' TRANSACTION_TYPE table. SQLCODE:' WS-VAR-SQLCODE DELIMITED BY SIZE INTO WS-RETURN-MSG. */
        private void errorAccessing() {
            wsReturnMsg = StringStatement.string()
                    .delimitedBySize("Error accessing:", " TRANSACTION_TYPE table. SQLCODE:", wsVarSqlcode)
                    .into(wsReturnMsg);
        }

        /** STRING 'No records found.' DELIMITED BY SIZE INTO WS-RETURN-MSG ({@code :181-183, 211-213}). */
        private void noRecordsFound() {
            wsReturnMsg = StringStatement.string().delimitedBySize("No records found.").into(wsReturnMsg);
        }

        /** 9999-ABEND, {@code COBTUPDT.cbl:230-233}: no abend, the program goes on. */
        private void abend9999() {
            display(wsReturnMsg);
            returnCode = 4;
        }

        /** 2001-CLOSE-STOP, {@code COBTUPDT.cbl:234-236}: the status of the CLOSE is not tested. */
        private void closeStop2001() {
            wsInfStatus = trRecord.close();
        }

        private void display(String line) {
            step.log().line(line);
        }
    }
}
