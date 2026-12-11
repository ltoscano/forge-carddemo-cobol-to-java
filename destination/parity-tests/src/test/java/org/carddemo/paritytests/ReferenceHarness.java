package org.carddemo.paritytests;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.loader.TableMap.Table;
import org.carddemo.paritytests.ReferenceCase.DdFile;
import org.carddemo.paritytests.ReferenceCase.Range;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Responses;
import tools.jackson.databind.JsonNode;

/**
 * The harness of the reference cases (step 7, section 3 of the skill): the case's inputs are put where the launch
 * contract binds them, the program runs through the contract with the case's PARM, clock and standard input, and
 * what it did is compared with the recording: exit status, job log line by line, and every dataset the recording
 * has after the run (those written by the program; those it only reads must still hold their input), byte for
 * byte in the legacy format (tables through the unloader), leaving out only the volatile ranges of result.json; a
 * dataset that exists here and not in the recording is a difference too. Returns the differences; an empty list
 * is a pass.
 */
final class ReferenceHarness {

    private static final DateTimeFormatter COB_CURRENT_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

    private ReferenceHarness() {
    }

    /** What the run left: for the comparison, and for the proofs. */
    record Run(int exit, List<String> log, Map<String, Dataset> datasets) {
    }

    static List<String> check(ReferenceCase c, BatchProgram program) {
        return compare(c, run(c, program));
    }

    static Run run(ReferenceCase c, BatchProgram program) {
        Database.emptyAllTables();
        Path work;
        try {
            work = Files.createTempDirectory("case-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, Dataset> datasets = bind(c, work);
        List<String> log = new ArrayList<>();
        JobStep step = new JobStep(c.program(), c.parm(), clock(c), sysin(c), datasets, log::add, new HarnessPlatform(log::add),
                Database.dataSource(), Responses.NONE);
        int exit;
        try {
            exit = program.run(step);
        } catch (Abend a) {
            exit = HarnessPlatform.ABEND_EXIT;
        }
        return new Run(exit, log, datasets);
    }

    /**
     * Decision P1: a DD of an indexed file whose dataset has a table in tables.json is bound to that table, every other
     * DD to a sequential file. A DD that is among the inputs gets the bytes the recording started from (a table
     * through the loader); any other DD is bound to a dataset that is not allocated, as in the reference run.
     */
    static Map<String, Dataset> bind(ReferenceCase c, Path work) {
        Map<String, Dataset> out = new LinkedHashMap<>();
        for (DdFile f : c.files()) {
            Optional<Path> input = c.input(f.dd());
            Optional<Table> table = tableOf(f);
            if (table.isPresent() && !c.asIs(f.dd())) {
                if (input.isPresent()) {
                    try {
                        Database.loader().load(table.get(), input.get());
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
                out.put(f.dd(), Dataset.table(f.dd(), table.get().qualifiedName(), input.isPresent()));
            } else {
                Path p = work.resolve(f.dd());
                if (input.isPresent()) {
                    try {
                        Files.copy(input.get(), p);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
                out.put(f.dd(), Dataset.file(f.dd(), p));
            }
        }
        return out;
    }

    static Optional<Table> tableOf(DdFile f) {
        if (!"INDEXED".equals(f.organization()) || f.entity() == null) {
            return Optional.empty();
        }
        return Database.TABLES.tables().stream().filter(t -> t.entity().equals(f.entity())).findFirst();
    }

    private static Clock clock(ReferenceCase c) {
        return c.clock().map(s -> Clock.fixed(LocalDateTime.parse(s, COB_CURRENT_DATE).toInstant(ZoneOffset.UTC), ZoneOffset.UTC))
                .orElse(Clock.systemUTC());
    }

    private static BufferedReader sysin(ReferenceCase c) {
        try {
            String text = c.sysin().isPresent() ? new String(Files.readAllBytes(c.sysin().get()), StandardCharsets.ISO_8859_1) : "";
            return new BufferedReader(new StringReader(text));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static List<String> compare(ReferenceCase c, Run run) {
        List<String> diffs = new ArrayList<>();
        if (run.exit() != c.recordedExit()) {
            diffs.add("exit status: recorded " + c.recordedExit() + ", got " + run.exit());
        }
        List<String> want = c.recordedLog();
        List<String> got = run.log();
        for (int i = 0; i < Math.max(want.size(), got.size()); i++) {
            String w = i < want.size() ? want.get(i) : null;
            String g = i < got.size() ? got.get(i) : null;
            if (w == null || !w.equals(g)) {
                diffs.add("job log line " + (i + 1) + ": recorded " + show(w) + ", got " + show(g)
                        + (want.size() != got.size() ? " (recorded " + want.size() + " lines, got " + got.size() + ")" : ""));
                break;
            }
        }
        Map<String, JsonNode> recorded = c.recordedOutputs();
        for (DdFile f : c.files()) {
            Dataset d = run.datasets().get(f.dd());
            JsonNode r = recorded.get(f.dd());
            if (r == null) {
                if (d.allocated() && c.input(f.dd()).isEmpty()) {
                    diffs.add(f.dd() + ": the dataset exists after the run; in the recording it does not");
                }
                continue;
            }
            if (!d.allocated()) {
                diffs.add(f.dd() + ": the recording has the dataset after the run; here it was never allocated");
                continue;
            }
            // a dataset the program writes is compared with the recording; one it only reads must be left as it was
            // given (compared with its input: five cases of CBTRN03C were recorded on an earlier copy of their input,
            // which differs from the one on disk in two volatile bytes per record, tests/REPORT.md section 3)
            boolean written = r.path("written_by_the_program").asBoolean(false);
            Optional<Path> input = c.input(f.dd());
            byte[] expected = bytes(written || input.isEmpty() ? c.recordedOutput(f.dd()) : input.get());
            byte[] actual = contents(d);
            String diff = c.asIs(f.dd()) ? compareRecords(f.dd(), expected, actual) : compareBytes(f, c.volatileRanges(f.dd()), expected, actual);
            if (diff != null) {
                diffs.add(diff);
            }
        }
        return diffs;
    }

    /** What a dataset holds, in the legacy format: a file as it is, a table through the unloader, in key order. */
    static byte[] contents(Dataset d) {
        if (d.kind() == Dataset.Kind.FILE) {
            return bytes(d.file());
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            Database.loader().unload(Database.TABLES.table(d.table()), out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    private static String compareBytes(DdFile f, List<Range> vol, byte[] expected, byte[] actual) {
        int n = f.recordLength() > 0 ? f.recordLength() : Math.max(1, expected.length);
        byte[] e = masked(expected, n, vol);
        byte[] a = masked(actual, n, vol);
        int len = Math.min(e.length, a.length);
        for (int i = 0; i < len; i++) {
            if (e[i] != a[i]) {
                int rec = i / n;
                int off = i % n;
                return f.dd() + ": record " + (rec + 1) + ", offset " + off + " (layout " + f.layout() + "): recorded "
                        + hex(e, rec * n, n, off) + ", got " + hex(a, rec * n, n, off);
            }
        }
        if (e.length != a.length) {
            return f.dd() + ": recorded " + e.length + " bytes (" + e.length / n + " records), got " + a.length + " bytes (" + a.length / n
                    + " records); the first " + len + " bytes agree";
        }
        return null;
    }

    private static String compareRecords(String dd, byte[] expected, byte[] actual) {
        List<String> e = VariableRecords.ofRecording(expected);
        List<String> a;
        try {
            a = VariableRecords.ofDestination(actual);
        } catch (IllegalArgumentException x) {
            return dd + ": not a file of variable-length records with RDW: " + x.getMessage();
        }
        for (int i = 0; i < Math.min(e.size(), a.size()); i++) {
            if (!e.get(i).equals(a.get(i))) {
                return dd + ": record " + (i + 1) + " (variable length, compared as records): recorded " + show(e.get(i)) + " ("
                        + e.get(i).length() + " bytes), got " + show(a.get(i)) + " (" + a.get(i).length() + " bytes)";
            }
        }
        if (e.size() != a.size()) {
            return dd + ": recorded " + e.size() + " records, got " + a.size() + "; the first " + Math.min(e.size(), a.size()) + " agree";
        }
        return null;
    }

    private static byte[] masked(byte[] data, int n, List<Range> vol) {
        byte[] b = data.clone();
        for (Range v : vol) {
            for (int r = 0; r + v.offset() < b.length; r += n) {
                for (int i = 0; i < v.length() && r + v.offset() + i < b.length; i++) {
                    b[r + v.offset() + i] = 0;
                }
            }
        }
        return b;
    }

    /** Sixteen bytes around the first difference, in hexadecimal, with the offset of the first one shown. */
    private static String hex(byte[] b, int start, int n, int off) {
        int from = Math.max(0, off - 4);
        int to = Math.min(n, from + 16);
        int end = Math.min(b.length, start + to);
        if (start + from >= end) {
            return "(nothing)";
        }
        return "[" + from + "] " + HexFormat.of().formatHex(b, start + from, end);
    }

    private static String show(String s) {
        return s == null ? "(no line)" : "\"" + s.replace("\u0000", "\\0") + "\"";
    }

    static byte[] bytes(Path p) {
        try {
            return Files.readAllBytes(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
