package org.carddemo.batch.utility;

import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.utility.Records.UtilityException;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.compare.Comparators;
import org.carddemo.sharedcore.program.Dataset;

/**
 * DSNTIAUL, the sample unload program of DB2, as job TRANEXTR runs it ({@code RUN PROGRAM(DSNTIAUL) PLAN(DSNTIAUL)
 * PARMS('SQL')}, {@code legacy/app/app-transaction-type-db2/jcl/TRANEXTR.jcl:86-90, 117-121}): with PARMS('SQL') its
 * SYSIN holds SQL statements, each ended by a semicolon; the rows of the n-th SELECT are written to DD SYSRECnn
 * (SYSREC00 for the first), one fixed-length record per row, each column one after the other.
 *
 * <p>The statements are evaluated here, not passed to PostgreSQL: the CHAR semantics of DB2 keep the trailing blanks of
 * a fixed-length string through CONCAT ({@code CAST(TR_DESCRIPTION AS CHAR(50))} then {@code REPEAT('0',8)} puts the
 * zeros at offset 52, {@code TRANEXTR.jcl:76-81}), where PostgreSQL drops them when a {@code char(n)} becomes text, so
 * the same statement there would put the zeros right after the description (decision IJ5). What is understood is what
 * the job writes: {@code SELECT e, ... FROM CARDDEMO.table ORDER BY column [ASC|DESC], ...}, the expressions made of
 * columns, string literals, {@code CAST(e AS CHAR(n))}, {@code CONCAT(a, b)}, {@code a || b} and
 * {@code REPEAT(e, n)}. Each selected column must be a {@code CAST(... AS CHAR(n))}, a fixed-length string, never
 * null (the columns of both tables are NOT NULL, {@code ddl/TRNTYPE.ddl}, {@code ddl/TRNTYCAT.ddl}): a nullable column
 * would carry a null indicator, a varying one a length, which no statement of the legacy asks for. The rows are read
 * from the table of the destination that has the table's name (lower case) in the schema of its context
 * (migration V3, D14), and put in the order of ORDER BY with the comparator of the shared core: character data in
 * EBCDIC order, as DB2 for z/OS compares them. Records are written in code page 037 (decision S8).
 *
 * <p>SYSPUNCH, where DSNTIAUL writes the LOAD statements of the unloaded data, is DUMMY in both steps
 * ({@code :71}, {@code :101}): it must be DUMMY here. Return code 0; 12, with a line in the job log, for anything not
 * understood or a dataset that cannot be written.
 */
final class Dsntiaul {

    static final String NAME = "DSNTIAUL";

    /** The qualifier of the tables of the legacy ({@code ddl/*.ddl}). */
    private static final String QUALIFIER = "CARDDEMO";

    int run(UtilityStep step, String parms) {
        if (!parms.strip().equalsIgnoreCase("SQL")) {
            throw new UtilityException("DSNTIAUL is understood with PARMS('SQL') only, not '" + parms + "'");
        }
        Allocation punch = step.dd("SYSPUNCH").orElse(null);
        if (punch != null && punch.parts().stream().anyMatch(p -> p.dataset() != null)) {
            throw new UtilityException("SYSPUNCH is a dataset: the LOAD statements of DSNTIAUL are not written here");
        }
        List<String> statements = statements(String.join(" ", step.cards("SYSIN")));
        for (int n = 0; n < statements.size(); n++) {
            String dd = String.format("SYSREC%02d", n);
            Select select = new Parser(statements.get(n)).select();
            List<byte[]> records = unload(step, select);
            Allocation out = step.dd(dd).orElseThrow(() -> new UtilityException("DD " + dd + " is not in the step"));
            if (out.parts().size() != 1 || out.parts().get(0).dataset() == null
                    || out.parts().get(0).dataset().kind() != Dataset.Kind.FILE) {
                throw new UtilityException(dd + " is not one sequential dataset");
            }
            Allocation.Bound target = out.parts().get(0);
            int length = select.recordLength();
            if (target.lrecl() > 0 && target.lrecl() != length) {
                throw new UtilityException(dd + ": the rows are " + length + " bytes, the dataset has LRECL " + target.lrecl());
            }
            Records.writeFile(target.dataset().file(), records);
            target.dataset().allocate();
            step.log().line("DSNTIAUL: " + records.size() + " ROWS OF " + select.table() + " UNLOADED TO " + dd
                    + ", RECORDS OF " + length + " BYTES");
        }
        return 0;
    }

    /** The statements of the SQL text, each without its semicolon; a semicolon inside a literal does not end one. */
    static List<String> statements(String text) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (char c : text.toCharArray()) {
            if (c == '\'') {
                quoted = !quoted;
            }
            if (c == ';' && !quoted) {
                out.add(current.toString().strip());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (!current.toString().isBlank()) {
            throw new UtilityException("a statement is not ended by a semicolon: " + current.toString().strip());
        }
        return out.stream().filter(s -> !s.isBlank()).toList();
    }

    // --- evaluation

    private static List<byte[]> unload(UtilityStep step, Select select) {
        String table = destinationTable(step, select.table());
        List<String> columns = new ArrayList<>(select.columns());
        for (Order o : select.orderBy()) {
            if (!columns.contains(o.column())) {
                columns.add(o.column());
            }
        }
        String sql = "SELECT " + String.join(", ", columns.stream().map(c -> c.toLowerCase(Locale.ROOT)).toList())
                + " FROM " + table;
        List<Map<String, String>> rows = step.catalog().jdbc().query(sql, (rs, i) -> {
            ResultSetMetaData md = rs.getMetaData();
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 1; c <= md.getColumnCount(); c++) {
                String type = md.getColumnTypeName(c);
                if (!List.of("bpchar", "varchar", "text").contains(type)) {
                    throw new UtilityException("column " + columns.get(c - 1) + " is of type " + type + ": only character columns are understood");
                }
                String v = rs.getString(c);
                if (v == null) {
                    throw new UtilityException("column " + columns.get(c - 1) + " is null: a null indicator is not written here");
                }
                row.put(columns.get(c - 1), v);
            }
            return row;
        });
        Comparator<Map<String, String>> order = (a, b) -> 0;
        for (Order o : select.orderBy()) {
            Comparator<Map<String, String>> by = Comparator.comparing(r -> r.get(o.column()), Comparators.characters());
            order = order.thenComparing(o.descending() ? by.reversed() : by);
        }
        List<byte[]> records = new ArrayList<>();
        for (Map<String, String> row : rows.stream().sorted(order).toList()) {
            StringBuilder record = new StringBuilder();
            for (Expr e : select.expressions()) {
                record.append(e.value(row));
            }
            records.add(CodePage.CP037.encode(record.toString()));
        }
        return records;
    }

    /** {@code CARDDEMO.NAME}: the one table of the database named {@code name}, outside the schemas of the system. */
    private static String destinationTable(UtilityStep step, String qualified) {
        String[] parts = qualified.split("\\.");
        if (parts.length != 2 || !parts[0].equalsIgnoreCase(QUALIFIER)) {
            throw new UtilityException("table " + qualified + " is not a table of " + QUALIFIER);
        }
        List<String> found = step.catalog().jdbc().queryForList(
                "SELECT table_schema || '.' || table_name FROM information_schema.tables WHERE table_name = ?"
                        + " AND table_schema NOT IN ('pg_catalog', 'information_schema')",
                String.class, parts[1].toLowerCase(Locale.ROOT));
        if (found.size() != 1) {
            throw new UtilityException("table " + qualified + ": " + found.size() + " tables of that name in the database");
        }
        return found.get(0);
    }

    // --- the statements the job writes

    /** {@code SELECT expressions FROM table ORDER BY ...}. */
    record Select(List<Expr> expressions, String table, List<Order> orderBy) {

        /** The columns the expressions name, upper case, in order of first use. */
        List<String> columns() {
            List<String> out = new ArrayList<>();
            expressions.forEach(e -> e.columns(out));
            return out;
        }

        int recordLength() {
            return expressions.stream().mapToInt(e -> ((Expr.Cast) e).length()).sum();
        }
    }

    record Order(String column, boolean descending) {
    }

    /** An expression of character strings. */
    sealed interface Expr {

        String value(Map<String, String> row);

        default void columns(List<String> out) {
        }

        record Column(String name) implements Expr {
            public String value(Map<String, String> row) {
                return row.get(name);
            }

            public void columns(List<String> out) {
                if (!out.contains(name)) {
                    out.add(name);
                }
            }
        }

        record Literal(String text) implements Expr {
            public String value(Map<String, String> row) {
                return text;
            }
        }

        /** {@code CAST(e AS CHAR(n))}: the string cut or padded with blanks to n characters. */
        record Cast(Expr of, int length) implements Expr {
            public String value(Map<String, String> row) {
                String v = of.value(row);
                return v.length() >= length ? v.substring(0, length) : v + " ".repeat(length - v.length());
            }

            public void columns(List<String> out) {
                of.columns(out);
            }
        }

        /** {@code CONCAT(a, b)} or {@code a || b}: the two strings as they are, blanks included. */
        record Concat(Expr left, Expr right) implements Expr {
            public String value(Map<String, String> row) {
                return left.value(row) + right.value(row);
            }

            public void columns(List<String> out) {
                left.columns(out);
                right.columns(out);
            }
        }

        /** {@code REPEAT(e, n)}: the string n times. */
        record Repeat(Expr of, int times) implements Expr {
            public String value(Map<String, String> row) {
                return of.value(row).repeat(times);
            }

            public void columns(List<String> out) {
                of.columns(out);
            }
        }
    }

    /** A parser of the statements above; anything else is not understood. */
    static final class Parser {

        private final List<String> tokens = new ArrayList<>();
        private int at;

        Parser(String statement) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("'(?:[^']|'')*'|\\|\\||[A-Za-z_][A-Za-z0-9_.]*|\\d+|[(),]|\\S")
                    .matcher(statement);
            while (m.find()) {
                tokens.add(m.group());
            }
        }

        Select select() {
            expect("SELECT");
            List<Expr> expressions = new ArrayList<>();
            do {
                Expr e = expression();
                if (!(e instanceof Expr.Cast)) {
                    throw new UtilityException("a selected column is not a CAST(... AS CHAR(n)): only fixed-length columns are written here");
                }
                expressions.add(e);
            } while (accept(","));
            expect("FROM");
            String table = name();
            List<Order> order = new ArrayList<>();
            if (accept("ORDER")) {
                expect("BY");
                do {
                    String column = name();
                    boolean descending = accept("DESC");
                    if (!descending) {
                        accept("ASC");
                    }
                    order.add(new Order(column, descending));
                } while (accept(","));
            }
            if (at < tokens.size()) {
                throw new UtilityException("not understood after the statement: " + tokens.get(at));
            }
            return new Select(expressions, table, order);
        }

        private Expr expression() {
            Expr e = term();
            while (accept("||")) {
                e = new Expr.Concat(e, term());
            }
            return e;
        }

        private Expr term() {
            String t = next();
            if (t.startsWith("'")) {
                return new Expr.Literal(t.substring(1, t.length() - 1).replace("''", "'"));
            }
            switch (t.toUpperCase(Locale.ROOT)) {
                case "CAST" -> {
                    expect("(");
                    Expr of = expression();
                    expect("AS");
                    expect("CHAR");
                    expect("(");
                    int n = number();
                    expect(")");
                    expect(")");
                    return new Expr.Cast(of, n);
                }
                case "CONCAT" -> {
                    expect("(");
                    Expr a = expression();
                    expect(",");
                    Expr b = expression();
                    expect(")");
                    return new Expr.Concat(a, b);
                }
                case "REPEAT" -> {
                    expect("(");
                    Expr of = expression();
                    expect(",");
                    int n = number();
                    expect(")");
                    return new Expr.Repeat(of, n);
                }
                default -> {
                    if (!t.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                        throw new UtilityException("not understood in a SELECT: " + t);
                    }
                    return new Expr.Column(t.toUpperCase(Locale.ROOT));
                }
            }
        }

        private String name() {
            String t = next();
            if (!t.matches("[A-Za-z_][A-Za-z0-9_.]*")) {
                throw new UtilityException("a name was expected, not " + t);
            }
            return t.toUpperCase(Locale.ROOT);
        }

        private int number() {
            String t = next();
            if (!t.matches("\\d+")) {
                throw new UtilityException("a number was expected, not " + t);
            }
            return Integer.parseInt(t);
        }

        private String next() {
            if (at >= tokens.size()) {
                throw new UtilityException("the statement ends too soon");
            }
            return tokens.get(at++);
        }

        private boolean accept(String word) {
            if (at < tokens.size() && tokens.get(at).equalsIgnoreCase(word)) {
                at++;
                return true;
            }
            return false;
        }

        private void expect(String word) {
            if (!accept(word)) {
                throw new UtilityException("'" + word + "' was expected" + (at < tokens.size() ? ", not " + tokens.get(at) : ""));
            }
        }
    }
}
