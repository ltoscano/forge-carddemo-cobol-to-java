package org.carddemo.batch.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.utility.Records.UtilityException;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.carddemo.sharedcore.program.Dataset;
import org.springframework.dao.DuplicateKeyException;

/**
 * IDCAMS (Access Method Services) with the commands of the jobs, read from SYSIN:
 *
 * <ul>
 *   <li>{@code REPRO INFILE(dd) OUTFILE(dd)}, or with their abbreviations {@code IFILE} and {@code OFILE} (IBM
 *       documentation of REPRO; {@code INTRDRJ1.JCL:11}): copies every record of the input to the output, in order: a cluster is
 *       read in key order (REPROC with {@code REPROCT.ctl}, {@code TRANREPT.jcl:23-33}, {@code PRTCATBL.jcl:29-39},
 *       {@code TRANBKP.jcl:23-33}) and written by key ({@code COMBTRAN.jcl:41-48}, {@code CREASTMT.JCL:56-61}). A
 *       record whose key is already in the output cluster is not copied: condition code 8, and the copy stops at the
 *       fourth such record with condition code 12 (IBM documentation of REPRO, not verified by execution; decision
 *       JR6). A record the table refuses for any other reason stops the copy with condition code 12 (decision AR2
 *       names one). A sequential output is written from its start.</li>
 *   <li>{@code DELETE name [CLUSTER|ALTERNATEINDEX|NONVSAM] [PURGE]}: a cluster loses its records and is no longer
 *       defined; an alternate index is no longer defined; any other dataset is removed. An entry that does not exist
 *       gives condition code 8 ({@code TRANBKP.jcl:40-45}, {@code CREASTMT.JCL:25-27}, {@code CBEXPORT.jcl:27}).</li>
 *   <li>{@code DEFINE CLUSTER (NAME(name) ...)}: defines the cluster again, empty, as the table of
 *       {@code tables.json}; KEYS and RECORDSIZE are not compared with the table (the EXPORT cluster's KEYS(4 28)
 *       differs from the table's key by decision D7). Defining a cluster that is defined gives condition code 12
 *       ({@code TRANBKP.jcl:54-67}, {@code CREASTMT.JCL:29-39}, {@code CBEXPORT.jcl:30-38}).</li>
 *   <li>{@code DEFINE ALTERNATEINDEX (NAME(aix) RELATE(cluster) ...)}, {@code DEFINE PATH (NAME(path)
 *       PATHENTRY(aix))}: define the alternate index of a cluster and the path over it (only those of
 *       {@code data/tables.json}; KEYS and the rest are not compared, the index is the table's alternate key).
 *       {@code BLDINDEX INDATASET(cluster) OUTDATASET(aix)} builds the index: the duplicates of its key in
 *       primary-key order (decision S11, {@code TRANIDX.jcl:52}). Defining what is defined, or building an index
 *       whose cluster or index is not defined, gives condition code 12 ({@code CARDFILE.jcl:80-112},
 *       {@code XREFFILE.jcl:69-102}, {@code TRANFILE.jcl:79-111}, {@code TRANIDX.jcl:22-54}).</li>
 *   <li>{@code DEFINE GENERATIONDATAGROUP (NAME(base) LIMIT(n) [SCRATCH|NOSCRATCH])}: defines the group with its
 *       limit; NOSCRATCH is the default. A group that is defined gives condition code 12, which
 *       {@code DEFGDGB.jcl:29} expects ({@code IF LASTCC=12 THEN SET MAXCC=0}). EMPTY is refused: no job writes it.</li>
 *   <li>{@code SET MAXCC|LASTCC = n} and {@code IF MAXCC|LASTCC op n THEN command} on one line
 *       ({@code TRANBKP.jcl:42}, {@code CBEXPORT.jcl:28}).</li>
 * </ul>
 *
 * The return code of the step is MAXCC at the end, the highest condition code of the commands unless a SET changed
 * it. The job log gets each command as read and its condition code, in words of this destination: the IDC messages of
 * z/OS are not reproduced (decision JR8).
 */
final class Idcams implements Utility {

    private static final Pattern SET = Pattern.compile("SET\\s+(MAXCC|LASTCC)\\s*=\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern IF = Pattern.compile(
            "IF\\s+(MAXCC|LASTCC)\\s*(EQ|NE|GT|GE|LT|LE|=|>=|<=|>|<)\\s*(\\d+)\\s+THEN\\s+(.+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAME = Pattern.compile("NAME\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    /** INFILE, or its abbreviation IFILE ({@code INTRDRJ1.JCL:11}, {@code INTRDRJ2.JCL:12}). */
    private static final Pattern INFILE = Pattern.compile("(?<![A-Z])I(?:N)?FILE\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    /** OUTFILE, or its abbreviation OFILE (same lines). */
    private static final Pattern OUTFILE = Pattern.compile("(?<![A-Z])O(?:UT)?FILE\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern RELATE = Pattern.compile("RELATE\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATHENTRY = Pattern.compile("PATHENTRY\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern INDATASET = Pattern.compile("INDATASET\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern OUTDATASET = Pattern.compile("OUTDATASET\\s*\\(\\s*([^)\\s]+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LIMIT = Pattern.compile("LIMIT\\s*\\(\\s*(\\d+)\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern SCRATCH = Pattern.compile("(?<![A-Z])(NO)?SCRATCH(?![A-Z])", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMPTY = Pattern.compile("(?<![A-Z])EMPTY(?![A-Z])", Pattern.CASE_INSENSITIVE);
    /** REPRO stops at the fourth record it cannot write (decision JR6). */
    static final int ERROR_LIMIT = 4;

    private int lastcc;
    private int maxcc;

    @Override
    public int run(UtilityStep step) {
        lastcc = 0;
        maxcc = 0;
        for (String command : commands(step.cards("SYSIN"))) {
            step.log().line(command);
            execute(command, step);
        }
        step.log().line("HIGHEST CONDITION CODE WAS " + maxcc);
        return maxcc;
    }

    /**
     * The commands of SYSIN: columns 2 to 72 of each card, comments removed, a line ending with {@code -} or
     * {@code +} continued on the next.
     */
    static List<String> commands(List<String> cards) {
        List<String> commands = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inComment = false;
        for (String card : cards) {
            String text = card.length() > 72 ? card.substring(0, 72) : card;
            text = text.isEmpty() ? "" : text.substring(1);
            StringBuilder kept = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                if (!inComment && text.startsWith("/*", i)) {
                    inComment = true;
                    i++;
                } else if (inComment && text.startsWith("*/", i)) {
                    inComment = false;
                    i++;
                } else if (!inComment) {
                    kept.append(text.charAt(i));
                }
            }
            String line = kept.toString().strip();
            boolean continued = line.endsWith("-") || line.endsWith("+");
            if (continued) {
                line = line.substring(0, line.length() - 1).strip();
            }
            if (!line.isEmpty()) {
                current.append(current.isEmpty() ? "" : " ").append(line);
            }
            if (!continued && !current.isEmpty()) {
                commands.add(current.toString());
                current.setLength(0);
            }
        }
        if (!current.isEmpty()) {
            commands.add(current.toString());
        }
        return commands;
    }

    private void execute(String command, UtilityStep step) {
        String verb = command.split("\\s+")[0].toUpperCase(Locale.ROOT);
        switch (verb) {
            case "SET" -> set(command, step);
            case "IF" -> conditional(command, step);
            default -> {
                int cc;
                try {
                    cc = switch (verb) {
                        case "REPRO" -> repro(command, step);
                        case "DELETE" -> delete(command, step);
                        case "DEFINE" -> define(command, step);
                        case "BLDINDEX" -> bldindex(command, step);
                        default -> fail(step, "command " + verb + " is not understood by this IDCAMS");
                    };
                } catch (UtilityException e) {
                    cc = fail(step, e.getMessage());
                }
                lastcc = cc;
                maxcc = Math.max(maxcc, cc);
                step.log().line("FUNCTION COMPLETED, CONDITION CODE WAS " + cc);
            }
        }
    }

    private static int fail(UtilityStep step, String message) {
        step.log().line("ERROR: " + message);
        return 12;
    }

    private void set(String command, UtilityStep step) {
        Matcher m = SET.matcher(command);
        if (!m.matches()) {
            lastcc = 12;
            maxcc = Math.max(maxcc, fail(step, "SET not understood: " + command));
            return;
        }
        int value = Integer.parseInt(m.group(2));
        if (m.group(1).equalsIgnoreCase("MAXCC")) {
            maxcc = value;
        } else {
            lastcc = value;
            maxcc = Math.max(maxcc, value);
        }
    }

    private void conditional(String command, UtilityStep step) {
        Matcher m = IF.matcher(command);
        if (!m.matches()) {
            lastcc = 12;
            maxcc = Math.max(maxcc, fail(step, "IF not understood: " + command));
            return;
        }
        int left = m.group(1).equalsIgnoreCase("MAXCC") ? maxcc : lastcc;
        int right = Integer.parseInt(m.group(3));
        boolean holds = switch (m.group(2).toUpperCase(Locale.ROOT)) {
            case "EQ", "=" -> left == right;
            case "NE" -> left != right;
            case "GT", ">" -> left > right;
            case "GE", ">=" -> left >= right;
            case "LT", "<" -> left < right;
            default -> left <= right;
        };
        if (holds) {
            execute(m.group(4).strip(), step);
        }
    }

    // --- REPRO

    private int repro(String command, UtilityStep step) {
        String in = group(INFILE, command, "INFILE");
        String out = group(OUTFILE, command, "OUTFILE");
        Allocation.Bound source = single(step, in);
        Allocation.Bound target = single(step, out);
        List<byte[]> records = Records.read(source, step.catalog());
        Dataset t = target.dataset();
        if (t.kind() == Dataset.Kind.FILE) {
            int n = Records.length(target, step.catalog());
            for (byte[] r : records) {
                if (r.length != n) {
                    throw new UtilityException(out + ": a record of " + r.length + " bytes does not fit LRECL " + n);
                }
            }
            Records.writeFile(t.file(), records);
            t.allocate();
            step.log().line("NUMBER OF RECORDS PROCESSED WAS " + records.size());
            return 0;
        }
        Table table = Records.table(t, step.catalog());
        TableRecords rows = new TableRecords(step.catalog().jdbc());
        int written = 0;
        int errors = 0;
        for (byte[] r : records) {
            if (r.length != table.recordLength()) {
                throw new UtilityException(out + ": a record of " + r.length + " bytes, the cluster holds records of " + table.recordLength());
            }
            try {
                rows.load(table, List.of(r));
                written++;
            } catch (DuplicateKeyException e) {
                errors++;
                step.log().line("DUPLICATE RECORD, NOT COPIED: record " + (written + errors) + " of " + in);
                if (errors == ERROR_LIMIT) {
                    step.log().line("NUMBER OF RECORDS PROCESSED WAS " + written + "; " + ERROR_LIMIT + " ERRORS, COPY ENDED");
                    return 12;
                }
            } catch (RuntimeException e) {
                step.log().line("NUMBER OF RECORDS PROCESSED WAS " + written);
                throw new UtilityException("record " + (written + errors + 1) + " of " + in + " refused by " + table.qualifiedName()
                        + ": " + e.getMessage());
            }
        }
        step.catalog().clusterAllocated(table.entity());
        step.log().line("NUMBER OF RECORDS PROCESSED WAS " + written);
        return errors > 0 ? 8 : 0;
    }

    private static Allocation.Bound single(UtilityStep step, String dd) {
        Allocation a = step.dd(dd).orElseThrow(() -> new UtilityException("DD " + dd + " is not in the step"));
        if (a.parts().size() != 1 || a.parts().get(0).dataset() == null) {
            throw new UtilityException("DD " + dd + " is not one dataset");
        }
        return a.parts().get(0);
    }

    private static String group(Pattern p, String command, String keyword) {
        Matcher m = p.matcher(command);
        if (!m.find()) {
            throw new UtilityException(keyword + " missing: only REPRO INFILE(dd) OUTFILE(dd) is understood");
        }
        return m.group(1).toUpperCase(Locale.ROOT);
    }

    // --- DELETE and DEFINE

    private static int delete(String command, UtilityStep step) {
        String[] words = command.split("\\s+");
        if (words.length < 2) {
            throw new UtilityException("DELETE without an entry name");
        }
        String name = words[1].replace("(", "").replace(")", "").toUpperCase(Locale.ROOT);
        Optional<String> type = words.length > 2 ? Optional.of(words[2].toUpperCase(Locale.ROOT)) : Optional.empty();
        Catalog c = step.catalog();
        if (c.isAlternateIndex(name)) {
            if (!c.alternateIndexDefined(name)) {
                return notFound(step, name);
            }
            c.deleteAlternateIndex(name);
        } else if (c.table(name).isPresent() && !name.endsWith(".PATH")) {
            if (!c.clusterDefined(name)) {
                return notFound(step, name);
            }
            c.deleteCluster(name);
        } else {
            if (type.filter(t -> t.equals("CLUSTER") || t.equals("ALTERNATEINDEX") || t.equals("AIX")).isPresent()
                    || !java.nio.file.Files.isRegularFile(c.file(name))) {
                return notFound(step, name);
            }
            try {
                java.nio.file.Files.delete(c.file(name));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }
        step.log().line("ENTRY " + name + " DELETED");
        return 0;
    }

    private static int notFound(UtilityStep step, String name) {
        step.log().line("ENTRY " + name + " NOT FOUND");
        return 8;
    }

    private static int define(String command, UtilityStep step) {
        String[] words = command.split("[\\s(]+");
        String type = words.length < 2 ? "" : words[1].toUpperCase(Locale.ROOT);
        return switch (type) {
            case "CLUSTER", "CL" -> defineCluster(command, step);
            case "ALTERNATEINDEX", "AIX" -> defineAlternateIndex(command, step);
            case "PATH" -> definePath(command, step);
            case "GENERATIONDATAGROUP", "GDG" -> defineGenerationGroup(command, step);
            default -> throw new UtilityException("DEFINE " + type + " is not understood by this IDCAMS");
        };
    }

    private static int defineCluster(String command, UtilityStep step) {
        String name = group(NAME, command, "NAME").toUpperCase(Locale.ROOT);
        Catalog c = step.catalog();
        if (c.table(name).isEmpty() || name.endsWith(".AIX") || name.endsWith(".PATH")) {
            throw new UtilityException("cluster " + name + " has no table in tables.json");
        }
        if (c.clusterDefined(name)) {
            throw new UtilityException("cluster " + name + " is already defined");
        }
        c.defineCluster(name);
        step.log().line("CLUSTER " + name + " DEFINED");
        return 0;
    }

    private static int defineAlternateIndex(String command, UtilityStep step) {
        String name = group(NAME, command, "NAME");
        String related = group(RELATE, command, "RELATE");
        Catalog c = step.catalog();
        if (!c.isAlternateIndex(name) || c.table(related).isEmpty() || !c.table(related).get().entity().equals(c.table(name).get().entity())
                || related.endsWith(".AIX") || related.endsWith(".PATH")) {
            throw new UtilityException("alternate index " + name + " of " + related + " has no table in tables.json");
        }
        if (!c.clusterDefined(related)) {
            throw new UtilityException("cluster " + related + " is not defined");
        }
        if (c.alternateIndexDefined(name)) {
            throw new UtilityException("alternate index " + name + " is already defined");
        }
        c.defineAlternateIndex(name);
        step.log().line("ALTERNATE INDEX " + name + " DEFINED");
        return 0;
    }

    private static int definePath(String command, UtilityStep step) {
        String name = group(NAME, command, "NAME");
        String entry = group(PATHENTRY, command, "PATHENTRY");
        Catalog c = step.catalog();
        if (!name.endsWith(".AIX.PATH") || !c.isAlternateIndex(entry) || c.table(name).isEmpty()
                || !c.table(name).get().entity().equals(c.table(entry).get().entity())) {
            throw new UtilityException("path " + name + " over " + entry + " is not a path over an alternate index of tables.json");
        }
        if (!c.alternateIndexDefined(entry)) {
            throw new UtilityException("alternate index " + entry + " is not defined");
        }
        if (c.pathDefined(name)) {
            throw new UtilityException("path " + name + " is already defined");
        }
        c.definePath(name);
        step.log().line("PATH " + name + " DEFINED");
        return 0;
    }

    private static int defineGenerationGroup(String command, UtilityStep step) {
        String base = group(NAME, command, "NAME");
        Matcher limit = LIMIT.matcher(command);
        if (!limit.find()) {
            throw new UtilityException("LIMIT missing in DEFINE GENERATIONDATAGROUP " + base);
        }
        int n = Integer.parseInt(limit.group(1));
        if (n < 1 || n > 255) {
            throw new UtilityException("LIMIT(" + n + ") of " + base + " is not from 1 to 255");
        }
        if (EMPTY.matcher(command).find()) {
            throw new UtilityException("EMPTY is not understood by this IDCAMS");
        }
        Matcher scratch = SCRATCH.matcher(command);
        boolean isScratch = scratch.find() && scratch.group(1) == null;
        if (!step.catalog().defineGenerationGroup(base, new Catalog.GroupDefinition(n, isScratch))) {
            throw new UtilityException("generation data group " + base + " is already defined");
        }
        step.log().line("GENERATION DATA GROUP " + base + " DEFINED, LIMIT " + n + (isScratch ? ", SCRATCH" : ", NOSCRATCH"));
        return 0;
    }

    private static int bldindex(String command, UtilityStep step) {
        String in = group(INDATASET, command, "INDATASET");
        String out = group(OUTDATASET, command, "OUTDATASET");
        Catalog c = step.catalog();
        if (c.table(in).isEmpty() || in.endsWith(".AIX") || in.endsWith(".PATH") || !c.isAlternateIndex(out)
                || !c.table(in).get().entity().equals(c.table(out).get().entity())) {
            throw new UtilityException(out + " is not an alternate index of " + in + " in tables.json");
        }
        if (!c.clusterDefined(in)) {
            throw new UtilityException("cluster " + in + " is not defined");
        }
        if (!c.alternateIndexDefined(out)) {
            throw new UtilityException("alternate index " + out + " is not defined");
        }
        int n = c.rebuildAlternateIndex(out);
        step.log().line("NUMBER OF RECORDS PROCESSED WAS " + n);
        step.log().line("ALTERNATE INDEX " + out + " BUILT");
        return 0;
    }
}
