package org.carddemo.authorizations.online;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.authorizations.data.AuthFraudTable;
import org.carddemo.authorizations.data.DclAuthfrds;
import org.carddemo.sharedcore.codec.NumericEdit;
import org.carddemo.sharedcore.codec.StringStatement;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.codec.Usage;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.CicsTime;
import org.carddemo.sharedcore.online.Commarea;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses.Forced;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.sql.ExecSql;
import org.carddemo.sharedcore.sql.Sqlca;
import org.carddemo.sharedcore.sql.SqlCodes;

/**
 * COPAUS2C, "Mark Authorization Message Fraud" ({@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl}, 244
 * lines): a CICS program LINKed with a 272-byte commarea (COPAUS1C links to it). It records the authorization of the
 * commarea in the DB2 table CARDDEMO.AUTHFRDS with the fraud action of the caller (INSERT; on -803, the row exists, an
 * UPDATE of AUTH_FRAUD and FRAUD_RPT_DATE), and answers in the commarea: WS-FRD-UPDATE-STATUS, WS-FRD-ACT-MSG, and
 * PA-FRAUD-RPT-DATE set to today's date by FORMATTIME. It validates nothing and tests no key.
 *
 * <p>The two SQL statements are those of the context's data access ({@link AuthFraudTable}); ASKTIME and FORMATTIME are
 * {@link CicsTime}; the STRING of the error message is {@link StringStatement}. Paragraph names are the source's.
 */
public final class COPAUS2C implements OnlineProgram {

    /** WS-PGMNAME ({@code :33}). */
    static final String WS_PGMNAME = "COPAUS2C";

    /** Where ASKTIME and FORMATTIME are announced to the test hook: the commands have no resource, the scenarios name CICS. */
    static final String CICS = "CICS";

    // DFHCOMMAREA (:74-86): WS-ACCT-ID, WS-CUST-ID, WS-FRAUD-AUTH-RECORD (COPY CIPAUDTY), WS-FRAUD-STATUS-RECORD
    static final String WS_ACCT_ID = "WS-ACCT-ID";
    static final String WS_CUST_ID = "WS-CUST-ID";
    static final String PA_AUTH_DATE_9C = "PA-AUTH-DATE-9C";
    static final String PA_AUTH_TIME_9C = "PA-AUTH-TIME-9C";
    static final String PA_AUTH_ORIG_DATE = "PA-AUTH-ORIG-DATE";
    static final String PA_AUTH_ORIG_TIME = "PA-AUTH-ORIG-TIME";
    static final String PA_CARD_NUM = "PA-CARD-NUM";
    static final String PA_AUTH_TYPE = "PA-AUTH-TYPE";
    static final String PA_CARD_EXPIRY_DATE = "PA-CARD-EXPIRY-DATE";
    static final String PA_MESSAGE_TYPE = "PA-MESSAGE-TYPE";
    static final String PA_MESSAGE_SOURCE = "PA-MESSAGE-SOURCE";
    static final String PA_AUTH_ID_CODE = "PA-AUTH-ID-CODE";
    static final String PA_AUTH_RESP_CODE = "PA-AUTH-RESP-CODE";
    static final String PA_AUTH_RESP_REASON = "PA-AUTH-RESP-REASON";
    static final String PA_PROCESSING_CODE = "PA-PROCESSING-CODE";
    static final String PA_TRANSACTION_AMT = "PA-TRANSACTION-AMT";
    static final String PA_APPROVED_AMT = "PA-APPROVED-AMT";
    static final String PA_MERCHANT_CATAGORY_CODE = "PA-MERCHANT-CATAGORY-CODE";
    static final String PA_ACQR_COUNTRY_CODE = "PA-ACQR-COUNTRY-CODE";
    static final String PA_POS_ENTRY_MODE = "PA-POS-ENTRY-MODE";
    static final String PA_MERCHANT_ID = "PA-MERCHANT-ID";
    static final String PA_MERCHANT_NAME = "PA-MERCHANT-NAME";
    static final String PA_MERCHANT_CITY = "PA-MERCHANT-CITY";
    static final String PA_MERCHANT_STATE = "PA-MERCHANT-STATE";
    static final String PA_MERCHANT_ZIP = "PA-MERCHANT-ZIP";
    static final String PA_TRANSACTION_ID = "PA-TRANSACTION-ID";
    static final String PA_MATCH_STATUS = "PA-MATCH-STATUS";
    static final String PA_AUTH_FRAUD = "PA-AUTH-FRAUD";
    static final String PA_FRAUD_RPT_DATE = "PA-FRAUD-RPT-DATE";
    static final String WS_FRD_ACTION = "WS-FRD-ACTION";
    static final String WS_FRD_UPDATE_STATUS = "WS-FRD-UPDATE-STATUS";
    static final String WS_FRD_ACT_MSG = "WS-FRD-ACT-MSG";

    /** 88 WS-FRD-UPDT-SUCCESS VALUE 'S', 88 WS-FRD-UPDT-FAILED VALUE 'F' ({@code :84-85}). */
    static final String WS_FRD_UPDT_SUCCESS = "S";
    static final String WS_FRD_UPDT_FAILED = "F";

    /** LENGTH OF PA-MERCHANT-NAME ({@code :130}, {@code CIPAUDTY.cpy:40}). */
    static final int PA_MERCHANT_NAME_LENGTH = 22;

    /** DFHCOMMAREA, field by field in the order of the source; the FILLER X(17) of CIPAUDTY ({@code :54}) has no name. */
    static final Commarea.Layout DFHCOMMAREA = new Commarea.Layout(List.of(
            Commarea.Field.of(WS_ACCT_ID, "9(11)", Usage.DISPLAY),                      // :75
            Commarea.Field.of(WS_CUST_ID, "9(9)", Usage.DISPLAY),                       // :76
            Commarea.Field.of(PA_AUTH_DATE_9C, "S9(05)", Usage.COMP_3),                 // CIPAUDTY.cpy:20
            Commarea.Field.of(PA_AUTH_TIME_9C, "S9(09)", Usage.COMP_3),                 // :21
            Commarea.Field.alphanumeric(PA_AUTH_ORIG_DATE, 6),                          // :22
            Commarea.Field.alphanumeric(PA_AUTH_ORIG_TIME, 6),                          // :23
            Commarea.Field.alphanumeric(PA_CARD_NUM, 16),                               // :24
            Commarea.Field.alphanumeric(PA_AUTH_TYPE, 4),                               // :25
            Commarea.Field.alphanumeric(PA_CARD_EXPIRY_DATE, 4),                        // :26
            Commarea.Field.alphanumeric(PA_MESSAGE_TYPE, 6),                            // :27
            Commarea.Field.alphanumeric(PA_MESSAGE_SOURCE, 6),                          // :28
            Commarea.Field.alphanumeric(PA_AUTH_ID_CODE, 6),                            // :29
            Commarea.Field.alphanumeric(PA_AUTH_RESP_CODE, 2),                          // :30
            Commarea.Field.alphanumeric(PA_AUTH_RESP_REASON, 4),                        // :32
            Commarea.Field.of(PA_PROCESSING_CODE, "9(06)", Usage.DISPLAY),              // :33
            Commarea.Field.of(PA_TRANSACTION_AMT, "S9(10)V99", Usage.COMP_3),           // :34
            Commarea.Field.of(PA_APPROVED_AMT, "S9(10)V99", Usage.COMP_3),              // :35
            Commarea.Field.alphanumeric(PA_MERCHANT_CATAGORY_CODE, 4),                  // :36
            Commarea.Field.alphanumeric(PA_ACQR_COUNTRY_CODE, 3),                       // :37
            Commarea.Field.of(PA_POS_ENTRY_MODE, "9(02)", Usage.DISPLAY),               // :38
            Commarea.Field.alphanumeric(PA_MERCHANT_ID, 15),                            // :39
            Commarea.Field.alphanumeric(PA_MERCHANT_NAME, PA_MERCHANT_NAME_LENGTH),     // :40
            Commarea.Field.alphanumeric(PA_MERCHANT_CITY, 13),                          // :41
            Commarea.Field.alphanumeric(PA_MERCHANT_STATE, 2),                          // :42
            Commarea.Field.alphanumeric(PA_MERCHANT_ZIP, 9),                            // :43
            Commarea.Field.alphanumeric(PA_TRANSACTION_ID, 15),                         // :44
            Commarea.Field.alphanumeric(PA_MATCH_STATUS, 1),                            // :45
            Commarea.Field.alphanumeric(PA_AUTH_FRAUD, 1),                              // :50
            Commarea.Field.alphanumeric(PA_FRAUD_RPT_DATE, 8),                          // :53
            Commarea.Field.alphanumeric(WS_FRD_ACTION, 1),                              // COPAUS2C.cbl:80
            Commarea.Field.alphanumeric(WS_FRD_UPDATE_STATUS, 1),                       // :83
            Commarea.Field.alphanumeric(WS_FRD_ACT_MSG, 50)));                          // :86

    @Override
    public String name() {
        return WS_PGMNAME;
    }

    @Override
    public Reply handle(Task task) {
        return new Run(task).mainPara();
    }

    /** One task: the working storage of {@code :32-59} and the commarea it was given. */
    private static final class Run {
        private final Task task;
        private final Commarea dfhcommarea = DFHCOMMAREA.newArea();
        private final AuthFraudTable authfrds;
        /** CURRENT DATE of the two statements (AU7): the date of the task's clock. */
        private final LocalDate currentDate;

        // WS-VARIABLES (:32-59)
        private long wsAbsTime = 0;                          // S9(15) COMP-3 VALUE 0
        private String wsCurDate = Text.spaces(8);           // X(08) VALUE SPACES
        private String wsAuthTs;                             // WS-AUTH-TS, 23 characters
        private DclAuthfrds dclauthfrds;                     // EXEC SQL INCLUDE AUTHFRDS (:68-70)

        Run(Task task) {
            this.task = task;
            this.authfrds = new AuthFraudTable(ExecSql.of(task));
            this.currentDate = LocalDate.ofInstant(task.clock().instant(), task.clock().getZone());
            // DFHCOMMAREA is the caller's storage: without a commarea (EIBCALEN = 0) the LINKAGE SECTION has no
            // addressability, and the first MOVE to PA-FRAUD-RPT-DATE (:101) is a program check
            Map<String, String> received = task.commarea().orElseThrow(() -> new IllegalStateException(
                    WS_PGMNAME + " is entered with no commarea: DFHCOMMAREA has no addressability (:74, :101)"));
            dfhcommarea.receive(received);
        }

        /** MAIN-PARA ({@code :89-220}). */
        Reply mainPara() {
            // EXEC CICS ASKTIME NOHANDLE ABSTIME(WS-ABS-TIME) (:91-94)
            Optional<Forced> asktime = task.responses().at("ASKTIME", CICS);
            if (asktime.isEmpty() || Cics.resp(asktime.get()) == Dfhresp.NORMAL) {
                wsAbsTime = CicsTime.askTime(task.clock());
            }
            String forcedAbsTime = asktime.map(f -> f.detail().get("WS-ABS-TIME")).orElse(null);
            if (forcedAbsTime != null) {
                wsAbsTime = Long.parseLong(forcedAbsTime.strip());
            }
            // EXEC CICS FORMATTIME ABSTIME(WS-ABS-TIME) MMDDYY(WS-CUR-DATE) DATESEP NOHANDLE (:95-100)
            Optional<Forced> formattime = task.responses().at("FORMATTIME", CICS);
            if (formattime.isEmpty() || Cics.resp(formattime.get()) == Dfhresp.NORMAL) {
                wsCurDate = Text.move(CicsTime.formatTime(wsAbsTime).dateSep().mmddyy(), 8);
            }
            String forcedCurDate = formattime.map(f -> f.detail().get("WS-CUR-DATE")).orElse(null);
            if (forcedCurDate != null) {
                wsCurDate = Text.move(forcedCurDate, 8);
            }
            dfhcommarea.move(PA_FRAUD_RPT_DATE, wsCurDate);                              // :101

            String origDate = dfhcommarea.get(PA_AUTH_ORIG_DATE);
            String wsAuthYy = origDate.substring(0, 2);                                    // :103
            String wsAuthMm = origDate.substring(2, 4);                                    // :104
            String wsAuthDd = origDate.substring(4, 6);                                    // :105

            // COMPUTE WS-AUTH-TIME = 999999999 - PA-AUTH-TIME-9C (:107): into a PIC 9(09), the sign is lost and the
            // high-order digits are cut
            BigInteger diff = BigInteger.valueOf(999_999_999L)
                    .subtract(dfhcommarea.number(PA_AUTH_TIME_9C).toBigIntegerExact());
            String wsAuthTimeAn = String.format("%09d", diff.abs().mod(BigInteger.TEN.pow(9)));
            String wsAuthHh = wsAuthTimeAn.substring(0, 2);                                // :108
            String wsAuthMi = wsAuthTimeAn.substring(2, 4);                                // :109
            String wsAuthSs = wsAuthTimeAn.substring(4, 6);                                // :110
            String wsAuthSss = wsAuthTimeAn.substring(6, 9);                               // :111
            // WS-AUTH-TS (:38-51): YY-MM-DD HH.MI.SSsss000
            wsAuthTs = wsAuthYy + "-" + wsAuthMm + "-" + wsAuthDd + " " + wsAuthHh + "." + wsAuthMi + "." + wsAuthSs
                    + wsAuthSss + "000";

            // the host variables (:113-139)
            dclauthfrds = new DclAuthfrds(
                    dfhcommarea.get(PA_CARD_NUM),                                          // CARD-NUM
                    Text.move(wsAuthTs, 26),                                               // AUTH-TS X(26)
                    dfhcommarea.get(PA_AUTH_TYPE),
                    dfhcommarea.get(PA_CARD_EXPIRY_DATE),
                    dfhcommarea.get(PA_MESSAGE_TYPE),
                    dfhcommarea.get(PA_MESSAGE_SOURCE),
                    dfhcommarea.get(PA_AUTH_ID_CODE),
                    dfhcommarea.get(PA_AUTH_RESP_CODE),
                    dfhcommarea.get(PA_AUTH_RESP_REASON),
                    dfhcommarea.moveToAlphanumeric(PA_PROCESSING_CODE, 6),                 // 9(06) to X(6)
                    dfhcommarea.number(PA_TRANSACTION_AMT),                                // S9(10)V99 COMP-3, same picture
                    dfhcommarea.number(PA_APPROVED_AMT),
                    dfhcommarea.get(PA_MERCHANT_CATAGORY_CODE),
                    dfhcommarea.get(PA_ACQR_COUNTRY_CODE),
                    dfhcommarea.comparisonValue(PA_POS_ENTRY_MODE).intValueExact(),         // 9(02) to S9(4) COMP
                    dfhcommarea.get(PA_MERCHANT_ID),
                    PA_MERCHANT_NAME_LENGTH,                                               // :130 MERCHANT-NAME-LEN
                    dfhcommarea.get(PA_MERCHANT_NAME),                                     // :131 MERCHANT-NAME-TEXT
                    dfhcommarea.get(PA_MERCHANT_CITY),
                    dfhcommarea.get(PA_MERCHANT_STATE),
                    dfhcommarea.get(PA_MERCHANT_ZIP),
                    dfhcommarea.get(PA_TRANSACTION_ID),
                    dfhcommarea.get(PA_MATCH_STATUS),
                    dfhcommarea.get(WS_FRD_ACTION),                                        // :137 AUTH-FRAUD
                    dfhcommarea.moveToPacked(WS_ACCT_ID, 11),                              // :138 9(11) to S9(11) COMP-3
                    dfhcommarea.moveToPacked(WS_CUST_ID, 9));                              // :139 9(9) to S9(9) COMP-3

            // EXEC SQL INSERT INTO CARDDEMO.AUTHFRDS ... (:141-198)
            Sqlca sqlca = authfrds.insert(dclauthfrds, currentDate);
            if (sqlca.sqlcode() == 0) {                                                   // :199
                dfhcommarea.move(WS_FRD_UPDATE_STATUS, WS_FRD_UPDT_SUCCESS);
                dfhcommarea.move(WS_FRD_ACT_MSG, "ADD SUCCESS");
            } else if (sqlca.sqlcode() == SqlCodes.DUPLICATE_KEY) {                       // :203 -803
                fraudUpdate();
            } else {
                dfhcommarea.move(WS_FRD_UPDATE_STATUS, WS_FRD_UPDT_FAILED);               // :206
                dfhcommarea.move(WS_FRD_ACT_MSG, StringStatement.string()                // :211-214
                        .delimitedBySize(" SYSTEM ERROR DB2: CODE:", wsSqlcode(sqlca), ", STATE: ", wsSqlstate(sqlca))
                        .into(dfhcommarea.get(WS_FRD_ACT_MSG)));
            }
            // EXEC CICS RETURN (:218-219)
            return new Reply(List.of(), Optional.of(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(),
                    Optional.empty())), dfhcommarea.asMap(), List.of(), 0);
        }

        /** FRAUD-UPDATE ({@code :221-244}). */
        private void fraudUpdate() {
            Sqlca sqlca = authfrds.updateFraud(dclauthfrds.authFraud(), dclauthfrds.cardNum(), dclauthfrds.authTs(),
                    currentDate);
            if (sqlca.sqlcode() == 0) {                                                   // :230
                dfhcommarea.move(WS_FRD_UPDATE_STATUS, WS_FRD_UPDT_SUCCESS);
                dfhcommarea.move(WS_FRD_ACT_MSG, "UPDT SUCCESS");
            } else {
                dfhcommarea.move(WS_FRD_UPDATE_STATUS, WS_FRD_UPDT_FAILED);               // :234
                dfhcommarea.move(WS_FRD_ACT_MSG, StringStatement.string()                // :239-242
                        .delimitedBySize(" UPDT ERROR DB2: CODE:", wsSqlcode(sqlca), ", STATE: ", wsSqlstate(sqlca))
                        .into(dfhcommarea.get(WS_FRD_ACT_MSG)));
            }
        }
    }

    /** MOVE SQLCODE TO WS-SQLCODE, PIC +9(06) ({@code :55, :208, :236}). */
    static String wsSqlcode(Sqlca sqlca) {
        return NumericEdit.format(BigDecimal.valueOf(sqlca.sqlcode()), "+9(06)");
    }

    /**
     * MOVE SQLSTATE TO WS-SQLSTATE, PIC +9(09) ({@code :56, :209, :237}): SQLSTATE is PIC X(5), and an alphanumeric
     * field moved to a numeric-edited one is read as an unsigned integer of its digits ({@code 22007} gives
     * {@code +000022007}). Every SQLSTATE answered here for DB2 is made of digits ({@code SqlCodes}); one with a
     * letter is refused, because what the move gives then depends on the compiler (the author of the scenarios says
     * so too: {@code tests/scenarios/COPAUS2C/codex-answer.md:5}) and no run covers it.
     */
    static String wsSqlstate(Sqlca sqlca) {
        String s = sqlca.sqlstate();
        if (!s.chars().allMatch(c -> c >= '0' && c <= '9')) {
            throw new IllegalStateException("SQLSTATE " + s + " is not made of digits: its MOVE to WS-SQLSTATE +9(09) is not covered");
        }
        return NumericEdit.format(new BigDecimal(s), "+9(09)");
    }
}
