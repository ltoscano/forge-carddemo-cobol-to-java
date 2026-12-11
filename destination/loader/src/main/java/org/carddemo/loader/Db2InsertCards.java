package org.carddemo.loader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The rows the DB2 control cards of the legacy insert (decision I3), loaded into the tables migration V3 created
 * from the DDL (decision D14).
 *
 * <p>Job {@code app/app-transaction-type-db2/jcl/CREADB21.jcl} creates the database, then runs DSNTEP4 on
 * {@code DB2LTTYP} (step 20, line 72: the transaction types) and on {@code DB2LTCAT} (step 30, line 84: their
 * categories), in that order: the categories refer to the types by a foreign key. Each card is one
 * {@code INSERT INTO <table> (<columns>) SELECT <literals> FROM ... UNION ALL ...} statement followed by
 * {@code COMMIT}. The card is read from the legacy tree and inserted as one statement, so a card is loaded whole or
 * not at all, as DSNTEP4 runs it. The rest of the job (database, table spaces, grants, plans) is platform work and
 * has no counterpart here.
 *
 * <p>As for the keyed files (decision D17), a table that already holds rows is reported and left as it is.
 */
public final class Db2InsertCards {

    /** A control card and the table of V3 that holds the DB2 table it names. */
    record Card(String file, String db2Table, String table) {
    }

    /** In the order of CREADB21.jcl (lines 72 and 84); table names as in V3__legacy_sql_tables.sql (lines 46, 56). */
    static final List<Card> CARDS = List.of(
            new Card("app/app-transaction-type-db2/ctl/DB2LTTYP.ctl", "CARDDEMO.TRANSACTION_TYPE",
                    "transaction_types.transaction_type"),
            new Card("app/app-transaction-type-db2/ctl/DB2LTCAT.ctl", "CARDDEMO.TRANSACTION_TYPE_CATEGORY",
                    "transaction_types.transaction_type_category"));

    private static final Pattern COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);
    private static final Pattern INSERT = Pattern.compile("INSERT\\s+INTO\\s+([A-Z0-9_.]+)\\s*\\(([^)]*)\\)",
            Pattern.CASE_INSENSITIVE);
    private static final String LITERAL = "'(?:[^']|'')*'";
    /** A select of literals only: {@code SELECT 'a','b' FROM}. */
    private static final Pattern ROW = Pattern.compile("\\bSELECT\\s+(" + LITERAL + "(?:\\s*,\\s*" + LITERAL + ")*)\\s+FROM\\b",
            Pattern.CASE_INSENSITIVE);
    /** Any select but {@code SELECT *} (the WITH DMY AS (SELECT * FROM SYSIBM.SYSDUMMY1) of DB2LTCAT, line 19). */
    private static final Pattern ANY_SELECT = Pattern.compile("\\bSELECT\\s+(?!\\*)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ONE_LITERAL = Pattern.compile(LITERAL);

    /** The statement of a card: its DB2 table, its columns, and its rows of literals. */
    record Statement(String db2Table, List<String> columns, List<List<String>> rows) {
    }

    private final JdbcTemplate jdbc;

    public Db2InsertCards(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Loads every card whose table is empty, in job order; prints one line per card, as the keyed files do. */
    public void load(Path legacy) throws IOException {
        for (Card card : CARDS) {
            long held = count(card.table());
            if (held > 0) {
                System.out.println("loader: " + card.table() + ": already holds " + held + " rows, left as it is");
                continue;
            }
            Statement s = parse(Files.readString(legacy.resolve(card.file()), StandardCharsets.US_ASCII));
            if (!s.db2Table().equalsIgnoreCase(card.db2Table())) {
                throw new IllegalStateException(card.file() + " inserts into " + s.db2Table() + ", not " + card.db2Table());
            }
            int n = insert(card.table(), s);
            System.out.println("loader: " + card.table() + ": " + n + " rows from " + card.file());
        }
    }

    long count(String table) {
        Long n = jdbc.queryForObject("SELECT count(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }

    /** One multi-row INSERT: one statement, as the card's INSERT ... SELECT ... UNION ALL is one. */
    private int insert(String table, Statement s) {
        List<String> tuples = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        for (List<String> row : s.rows()) {
            tuples.add("(" + String.join(", ", row.stream().map(v -> "?").toList()) + ")");
            values.addAll(row);
        }
        List<String> columns = s.columns().stream().map(c -> c.toLowerCase(Locale.ROOT)).toList();
        return jdbc.update("INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES "
                + String.join(", ", tuples), values.toArray());
    }

    /**
     * Reads the INSERT of a card. Every {@code SELECT} of the card but {@code SELECT *} must be a row of literals
     * with as many values as the column list: anything else stops the load rather than lose a row.
     */
    static Statement parse(String card) {
        String text = COMMENT.matcher(card).replaceAll(" ");
        Matcher insert = INSERT.matcher(text);
        if (!insert.find()) {
            throw new IllegalArgumentException("no INSERT INTO <table> (<columns>) in the card");
        }
        List<String> columns = Arrays.stream(insert.group(2).split(",")).map(String::strip).toList();
        String rest = text.substring(insert.end());
        List<List<String>> rows = new ArrayList<>();
        Matcher row = ROW.matcher(rest);
        while (row.find()) {
            List<String> values = new ArrayList<>();
            Matcher literal = ONE_LITERAL.matcher(row.group(1));
            while (literal.find()) {
                String quoted = literal.group();
                values.add(quoted.substring(1, quoted.length() - 1).replace("''", "'"));
            }
            if (values.size() != columns.size()) {
                throw new IllegalArgumentException("row " + values + " has " + values.size() + " values for "
                        + columns.size() + " columns " + columns);
            }
            rows.add(List.copyOf(values));
        }
        long selects = ANY_SELECT.matcher(rest).results().count();
        if (rows.isEmpty() || selects != rows.size()) {
            throw new IllegalArgumentException(selects + " SELECT in the card, " + rows.size() + " of them rows of literals");
        }
        return new Statement(insert.group(1), columns, List.copyOf(rows));
    }
}
