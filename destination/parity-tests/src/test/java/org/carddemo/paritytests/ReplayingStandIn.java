package org.carddemo.paritytests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import tools.jackson.databind.JsonNode;

/**
 * A stand-in that is not a translation: it replays the recording of one case through the launch contract, to prove
 * the harness (green when faithful; red when one thing is changed). It writes every dataset the recording marks as
 * written by the program, the recorded job log, and returns the recorded exit status; the lines the stubs printed
 * become the platform calls that printed them. Kept in the test sources, never registered for ServiceLoader.
 */
final class ReplayingStandIn implements BatchProgram {

    private static final Pattern ABEND = Pattern.compile("CEE3ABD \\(stub\\): ABEND CODE ([+-]\\d+) TIMING ([+-]\\d+)");
    private static final Pattern WAIT = Pattern.compile("MVSWAIT \\(stub\\): WAIT OF ([+-]\\d+) CENTISECONDS, NOT PERFORMED");

    /** One change to the replay, for the negative proofs. */
    sealed interface Change permits None, OutputByte, LogLine, ExitStatus {
    }

    record None() implements Change {
    }

    /** Byte {@code offset} of record {@code record} (from 1) of the output of {@code dd} set to {@code value}. */
    record OutputByte(String dd, int record, int offset, int value) implements Change {
    }

    /** Line {@code line} (from 1) of the job log replaced by {@code text}. */
    record LogLine(int line, String text) implements Change {
    }

    record ExitStatus(int exit) implements Change {
    }

    private final ReferenceCase c;
    private final Change change;

    ReplayingStandIn(ReferenceCase c, Change change) {
        this.c = c;
        this.change = change;
    }

    @Override
    public String name() {
        return c.program();
    }

    @Override
    public int run(JobStep step) {
        for (Map.Entry<String, JsonNode> o : c.recordedOutputs().entrySet()) {
            if (!o.getValue().path("written_by_the_program").asBoolean(false)) {
                continue;
            }
            String dd = o.getKey();
            byte[] data = ReferenceHarness.bytes(c.recordedOutput(dd));
            if (c.asIs(dd)) {
                data = VariableRecords.recordingAsDestination(data);
            }
            if (change instanceof OutputByte b && b.dd().equals(dd)) {
                data = data.clone();
                data[(b.record() - 1) * c.file(dd).recordLength() + b.offset()] = (byte) b.value();
            }
            write(step.dataset(dd), data);
        }
        // the negative proof of a dataset the program only reads: the stand-in changes it
        if (change instanceof OutputByte b && !c.recordedOutputs().get(b.dd()).path("written_by_the_program").asBoolean(false)) {
            byte[] data = ReferenceHarness.bytes(c.input(b.dd()).orElseThrow()).clone();
            data[(b.record() - 1) * c.file(b.dd()).recordLength() + b.offset()] = (byte) b.value();
            write(step.dataset(b.dd()), data);
        }
        List<String> log = c.recordedLog();
        for (int i = 0; i < log.size(); i++) {
            String line = change instanceof LogLine l && l.line() == i + 1 ? l.text() : log.get(i);
            Matcher a = ABEND.matcher(line);
            Matcher w = WAIT.matcher(line);
            if (a.matches()) {
                throw step.platform().abend(Integer.parseInt(a.group(1)), Integer.parseInt(a.group(2)));
            } else if (w.matches()) {
                step.platform().waitCentiseconds(Long.parseLong(w.group(1)));
            } else {
                step.log().line(line);
            }
        }
        return change instanceof ExitStatus e ? e.exit() : c.recordedExit();
    }

    /** OPEN OUTPUT and WRITE, as a translation would do through the file adapters: here directly. */
    private static void write(Dataset d, byte[] data) {
        d.allocate();
        try {
            if (d.kind() == Dataset.Kind.FILE) {
                Files.write(d.file(), data);
            } else {
                Database.jdbc().execute("TRUNCATE " + d.table());
                Path tmp = Files.createTempFile("standin-", ".dat");
                Files.write(tmp, data);
                Database.loader().load(Database.TABLES.table(d.table()), tmp);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
