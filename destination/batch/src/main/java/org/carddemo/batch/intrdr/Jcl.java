package org.carddemo.batch.intrdr;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.Step;

/**
 * The statements of one job read by the internal reader, as the cards say them: the JOB statement's name, each EXEC
 * with its DD statements. Only the JCL the jobs submitted in the legacy write is read ({@code CORPT00C.cbl:82-125},
 * {@code legacy/app/jcl/INTRDRJ2.JCL}): JOB, JCLLIB, EXEC (PGM= or a procedure), DD with DSN, DISP, SYSOUT, DCB, DUMMY
 * and in-stream data ({@code *} or {@code DATA}, ending at {@code /*} or at the next {@code //} card), continuation
 * after a comma, comments ({@code //*}, and the text after the operands). Columns 72-80 of a statement are not read
 * (continuation column and sequence number). Anything else (SET, IF, INCLUDE, OUTPUT, a symbolic parameter on a
 * procedure call, a data card outside in-stream data) makes the job unreadable: it is reported, never guessed.
 * UNIT, SPACE, VOL, REGION, DYNAMNBR, TIME, BLKSIZE and the accounting of the JOB statement are read past, as
 * {@code org.carddemo.batch.jcl.Jobs} leaves them out (decision JR1).
 */
final class Jcl {

    /** One EXEC statement and the DD statements that follow it. */
    record Exec(String name, Optional<String> program, Optional<String> procedure, Optional<String> parm,
            List<Step.Cond> cond, List<DdStatement> dds) {
    }

    /**
     * One DD statement: {@code procStep} is set for an override of a procedure's DD ({@code //STEP05R.SYMNAMES DD *});
     * a concatenation is one statement with several parts.
     */
    record DdStatement(Optional<String> procStep, String name, List<Dd.Part> parts) {

        Dd dd() {
            return new Dd(name, parts);
        }
    }

    /** The job as read: its name, its EXEC statements, or why it could not be read. */
    record Job(String name, List<Exec> execs, Optional<String> error) {
    }

    private static final Set<String> IGNORED_DD = Set.of("UNIT", "SPACE", "VOL", "LABEL", "BLKSIZE");
    private static final Set<String> IGNORED_EXEC = Set.of("REGION", "DYNAMNBR", "TIME", "ACCT");
    private static final Pattern GENERATION = Pattern.compile("(.+)\\(([+-]?\\d+)\\)");
    private static final Pattern COND = Pattern.compile("\\(?(\\d+),(GT|GE|EQ|NE|LT|LE)\\)?");
    private static final Pattern LRECL = Pattern.compile("(?:^|,|\\()LRECL=(\\d+)");

    private Jcl() {
    }

    /** Reads the cards of one job, from its JOB statement up to (not including) what ended it. */
    static Job read(List<String> cards) {
        String jobName = "";
        List<Exec> execs = new ArrayList<>();
        Exec current = null;
        List<DdStatement> dds = null;
        int i = 0;
        try {
            while (i < cards.size()) {
                String card = cards.get(i);
                if (card.startsWith("//*") || (card.startsWith("/*") && !card.startsWith("//"))) {
                    i++;                         // a comment; a delimiter or JES2 statement outside in-stream data
                    continue;
                }
                if (!card.startsWith("//")) {
                    throw new Unreadable("a data card outside in-stream data: '" + card.stripTrailing() + "'");
                }
                // the statement and its continuations
                Statement st = Statement.of(card);
                i++;
                while (st.operands.endsWith(",") && i < cards.size() && isContinuation(cards.get(i))) {
                    st = st.continued(cards.get(i));
                    i++;
                }
                switch (st.operation) {
                    case "JOB" -> {
                        if (!jobName.isEmpty() || st.name.isEmpty()) {
                            throw new Unreadable("a JOB statement where none is expected");
                        }
                        jobName = st.name;
                    }
                    case "JCLLIB" -> {
                        // the procedure library: the procedures are those of Jobs.procedures() (JR1)
                    }
                    case "EXEC" -> {
                        if (current != null) {
                            execs.add(withDds(current, dds));
                        }
                        current = exec(st);
                        dds = new ArrayList<>();
                    }
                    case "DD" -> {
                        if (current == null) {
                            throw new Unreadable("DD " + st.name + " before the first EXEC");
                        }
                        DdParse dd = dd(st);
                        List<Dd.Part> parts = new ArrayList<>(dd.parts);
                        if (dd.inStream) {
                            List<String> data = new ArrayList<>();
                            while (i < cards.size() && !endsData(cards.get(i), dd.dataOnly)) {
                                data.add(cards.get(i));
                                i++;
                            }
                            if (i < cards.size() && cards.get(i).startsWith("/*")) {
                                i++;             // the delimiter
                            }
                            parts.add(new Dd.InStream(data));
                        }
                        if (st.name.isEmpty()) {
                            if (dds.isEmpty()) {
                                throw new Unreadable("an unnamed DD that follows no DD");
                            }
                            DdStatement last = dds.remove(dds.size() - 1);
                            List<Dd.Part> all = new ArrayList<>(last.parts());
                            all.addAll(parts);
                            dds.add(new DdStatement(last.procStep(), last.name(), all));
                        } else {
                            int dot = st.name.indexOf('.');
                            dds.add(dot < 0 ? new DdStatement(Optional.empty(), st.name, parts)
                                    : new DdStatement(Optional.of(st.name.substring(0, dot)), st.name.substring(dot + 1), parts));
                        }
                    }
                    case "" -> throw new Unreadable("a null statement inside the job");
                    default -> throw new Unreadable("statement " + st.operation + " is not read by this internal reader");
                }
            }
            if (current != null) {
                execs.add(withDds(current, dds));
            }
            if (jobName.isEmpty()) {
                throw new Unreadable("no JOB statement");
            }
            return new Job(jobName, List.copyOf(execs), Optional.empty());
        } catch (Unreadable e) {
            return new Job(jobName, List.copyOf(execs), Optional.of(e.getMessage()));
        }
    }

    /** {@code //name JOB ...}: the card that starts a job. */
    static boolean isJobCard(String card) {
        if (!card.startsWith("//") || card.startsWith("//*")) {
            return false;
        }
        Statement st = Statement.of(card);
        return st.operation.equals("JOB") && !st.name.isEmpty();
    }

    /** {@code //} followed by blanks: the null statement, which ends a job. */
    static boolean isNullStatement(String card) {
        return card.startsWith("//") && card.substring(2, Math.min(card.length(), 71)).isBlank();
    }

    /** {@code /*EOF}: the JES2 statement that ends the job and submits it. */
    static boolean isEof(String card) {
        return card.startsWith("/*EOF") && (card.length() == 5 || card.charAt(5) == ' ');
    }

    private static boolean isContinuation(String card) {
        return card.startsWith("// ") && !isNullStatement(card);
    }

    private static boolean endsData(String card, boolean dataOnly) {
        return card.startsWith("/*") || (!dataOnly && card.startsWith("//"));
    }

    private static Exec withDds(Exec e, List<DdStatement> dds) {
        return new Exec(e.name(), e.program(), e.procedure(), e.parm(), e.cond(), List.copyOf(dds));
    }

    private static Exec exec(Statement st) {
        Optional<String> program = Optional.empty();
        Optional<String> procedure = Optional.empty();
        Optional<String> parm = Optional.empty();
        List<Step.Cond> cond = new ArrayList<>();
        List<String> operands = split(st.operands);
        for (int k = 0; k < operands.size(); k++) {
            String op = operands.get(k);
            int eq = op.indexOf('=');
            String key = eq < 0 ? "" : op.substring(0, eq).toUpperCase(Locale.ROOT);
            String value = eq < 0 ? op : op.substring(eq + 1);
            if (k == 0 && eq < 0) {
                procedure = Optional.of(value.toUpperCase(Locale.ROOT));
            } else if (key.equals("PGM")) {
                program = Optional.of(value.toUpperCase(Locale.ROOT));
            } else if (key.equals("PROC")) {
                procedure = Optional.of(value.toUpperCase(Locale.ROOT));
            } else if (key.equals("PARM")) {
                parm = Optional.of(unquote(value));
            } else if (key.equals("COND")) {
                Matcher m = COND.matcher(value.toUpperCase(Locale.ROOT));
                while (m.find()) {
                    cond.add(new Step.Cond(Integer.parseInt(m.group(1)), Step.Cond.Op.valueOf(m.group(2))));
                }
                if (cond.isEmpty()) {
                    throw new Unreadable("COND=" + value + " is not read by this internal reader");
                }
            } else if (!IGNORED_EXEC.contains(key)) {
                throw new Unreadable("EXEC " + (key.isEmpty() ? op : key + "=") + " is not read by this internal reader");
            }
        }
        if (program.isPresent() == procedure.isPresent()) {
            throw new Unreadable("EXEC " + st.name + " names neither one program nor one procedure");
        }
        return new Exec(st.name, program, procedure, parm, cond, List.of());
    }

    /** What a DD statement says, before its in-stream data is read. */
    private record DdParse(List<Dd.Part> parts, boolean inStream, boolean dataOnly) {
    }

    private static DdParse dd(Statement st) {
        String dsn = null;
        String disp = null;
        String sysout = null;
        String dcb = null;
        boolean dummy = false;
        boolean inStream = false;
        boolean dataOnly = false;
        for (String op : split(st.operands)) {
            int eq = op.indexOf('=');
            String key = eq < 0 ? op.toUpperCase(Locale.ROOT) : op.substring(0, eq).toUpperCase(Locale.ROOT);
            String value = eq < 0 ? "" : op.substring(eq + 1);
            switch (key) {
                case "*" -> inStream = true;
                case "DATA" -> {
                    inStream = true;
                    dataOnly = true;
                }
                case "DUMMY" -> dummy = true;
                case "DSN", "DSNAME" -> dsn = value.toUpperCase(Locale.ROOT);
                case "DISP" -> disp = value.toUpperCase(Locale.ROOT);
                case "SYSOUT" -> sysout = value.toUpperCase(Locale.ROOT);
                case "DCB" -> dcb = value.toUpperCase(Locale.ROOT);
                default -> {
                    if (!IGNORED_DD.contains(key)) {
                        throw new Unreadable("DD " + st.name + ": " + key + " is not read by this internal reader");
                    }
                }
            }
        }
        int kinds = (dsn != null ? 1 : 0) + (sysout != null ? 1 : 0) + (dummy ? 1 : 0) + (inStream ? 1 : 0);
        if (kinds != 1) {
            throw new Unreadable("DD " + st.name + " is not one of a dataset, SYSOUT, DUMMY or in-stream data");
        }
        List<Dd.Part> parts = new ArrayList<>();
        if (dsn != null) {
            Matcher g = GENERATION.matcher(dsn);
            parts.add(g.matches()
                    ? new Dd.DataSet(g.group(1), Optional.of(Integer.parseInt(g.group(2))), disp(disp), "", 0)
                    : new Dd.DataSet(dsn, Optional.empty(), disp(disp), "", 0));
        } else if (sysout != null) {
            List<String> sub = sysout.startsWith("(") ? split(sysout.substring(1, sysout.length() - 1)) : List.of(sysout);
            if (sub.size() == 2 && sub.get(1).equals("INTRDR")) {
                Matcher l = LRECL.matcher(dcb == null ? "" : dcb);
                parts.add(new Dd.InternalReader(sub.get(0), l.find() ? Integer.parseInt(l.group(1)) : 80));
            } else if (sub.size() == 1) {
                parts.add(new Dd.Sysout());
            } else {
                throw new Unreadable("DD " + st.name + ": SYSOUT=" + sysout + " is not read by this internal reader");
            }
        } else if (dummy) {
            parts.add(new Dd.Dummy());
        }
        return new DdParse(parts, inStream, dataOnly);
    }

    /** {@code DISP=status} or {@code DISP=(status,normal,abnormal)}, with the defaults of JCL. */
    static Dd.Disp disp(String disp) {
        if (disp == null) {
            return Dd.Disp.of(Dd.Status.NEW);
        }
        List<String> sub = disp.startsWith("(") ? split(disp.substring(1, disp.length() - 1)) : List.of(disp);
        try {
            Dd.Status status = sub.get(0).isEmpty() ? Dd.Status.NEW : Dd.Status.valueOf(sub.get(0));
            Dd.Disp d = Dd.Disp.of(status);
            Dd.Action normal = sub.size() > 1 && !sub.get(1).isEmpty() ? Dd.Action.valueOf(sub.get(1)) : d.normal();
            Dd.Action abnormal = sub.size() > 2 && !sub.get(2).isEmpty() ? Dd.Action.valueOf(sub.get(2)) : normal;
            return new Dd.Disp(status, normal, abnormal);
        } catch (IllegalArgumentException e) {
            throw new Unreadable("DISP=" + disp + " is not read by this internal reader");
        }
    }

    /** Splits operands at the commas that are outside parentheses and quotes. */
    static List<String> split(String operands) {
        List<String> out = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        int depth = 0;
        boolean quoted = false;
        for (char c : operands.toCharArray()) {
            if (c == '\'') {
                quoted = !quoted;
            } else if (!quoted && c == '(') {
                depth++;
            } else if (!quoted && c == ')') {
                depth--;
            } else if (!quoted && depth == 0 && c == ',') {
                out.add(b.toString());
                b.setLength(0);
                continue;
            }
            b.append(c);
        }
        if (!b.isEmpty() || !out.isEmpty()) {
            out.add(b.toString());
        }
        return out;
    }

    private static String unquote(String value) {
        return value.startsWith("'") && value.endsWith("'") && value.length() >= 2
                ? value.substring(1, value.length() - 1).replace("''", "'") : value;
    }

    /** The name, operation and operand fields of a statement (columns 3-71). */
    private static final class Statement {

        final String name;
        final String operation;
        final String operands;

        private Statement(String name, String operation, String operands) {
            this.name = name;
            this.operation = operation;
            this.operands = operands;
        }

        static Statement of(String card) {
            String text = card.substring(2, Math.min(card.length(), 71));
            int p = 0;
            while (p < text.length() && text.charAt(p) != ' ') {
                p++;
            }
            String name = text.substring(0, p).toUpperCase(Locale.ROOT);
            while (p < text.length() && text.charAt(p) == ' ') {
                p++;
            }
            int o = p;
            while (p < text.length() && text.charAt(p) != ' ') {
                p++;
            }
            String operation = text.substring(o, p).toUpperCase(Locale.ROOT);
            while (p < text.length() && text.charAt(p) == ' ') {
                p++;
            }
            return new Statement(name, operation, field(text.substring(p)));
        }

        /** The same statement with the operands of a continuation card ({@code //} then blanks then operands). */
        Statement continued(String card) {
            String text = card.substring(2, Math.min(card.length(), 71)).stripLeading();
            return new Statement(name, operation, operands + field(text));
        }

        /** The operand field: up to the first blank outside quotes; what follows is a comment. */
        private static String field(String text) {
            boolean quoted = false;
            for (int k = 0; k < text.length(); k++) {
                char c = text.charAt(k);
                if (c == '\'') {
                    quoted = !quoted;
                } else if (c == ' ' && !quoted) {
                    return text.substring(0, k);
                }
            }
            return text;
        }
    }

    /** The cards of the job cannot be read by this internal reader. */
    static final class Unreadable extends RuntimeException {

        Unreadable(String message) {
            super(message);
        }
    }
}
