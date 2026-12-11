package org.carddemo.batch.runner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.carddemo.batch.dataset.Allocation;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.dataset.GenerationDataGroup;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.utility.Iebgener;
import org.carddemo.batch.utility.ProgramLauncher;
import org.carddemo.batch.utility.Utility;
import org.carddemo.batch.utility.UtilityStep;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.BatchProgram;
import org.carddemo.sharedcore.program.Dataset;
import org.carddemo.sharedcore.program.JobStep;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Responses;

/**
 * One run of a job, step after step, with the rules of z/OS the jobs of the legacy rely on:
 *
 * <ul>
 *   <li><b>COND</b>: a step is bypassed (FLUSH) when a test of its COND is true for the return code of an earlier
 *       step that ran ({@code COND=(0,NE)}, {@code CREASTMT.JCL:56}; {@code COND=(4,LT)}, {@code TRANBKP.jcl:51}).
 *       After an abend or a JCL error every later step is bypassed: no step of the jobs says EVEN or ONLY.</li>
 *   <li><b>Allocation</b>, before the step: a dataset with DISP=SHR or OLD must exist, else the step does not run
 *       and the job ends (JCL error); DISP=NEW creates an empty dataset (an existing one is emptied, decision JR4);
 *       DISP=MOD creates it only if it does not exist. {@code DD DUMMY} is bound to no dataset. Generations are
 *       resolved by {@link GenerationDataGroup}.</li>
 *   <li><b>Dispositions</b>, after the step: the normal one if the step ended normally, else the abnormal one;
 *       DELETE removes the dataset ({@code DISP=(MOD,DELETE,DELETE)} of an IEFBR14 step deletes it whether it existed
 *       or not, {@code READACCT.jcl:22-28}).</li>
 *   <li><b>IMS</b>: a step that executes DFSRRC00, the region controller, runs the program its PARM names through
 *       its translation, without the PARM; the region type and the PSB are written in the job log ({@link ImsRegion},
 *       unit batch-jobs-ims-db2). The return code of the step is the program's.</li>
 *   <li><b>Programs</b>: a DD the job does not give the program is bound to a dataset that is not allocated (decision
 *       P1); a program with no translation ends the step with abend S806, as a load module that is not found. A DD of
 *       in-stream data other than SYSIN ({@code //STEP10R.DATEPARM DD *} of the job CORPT00C submits,
 *       {@code CORPT00C.cbl:114-121}) is a sequential file of its cards, 80 bytes each in code page 037, as z/OS gives a
 *       program in-stream data.</li>
 *   <li><b>The internal reader</b>: what a step that ran to its end wrote to {@code SYSOUT=(class,INTRDR)}
 *       ({@code INTRDRJ1.JCL:18}) is handed to the internal reader when the step ends, as JES reads it when the
 *       dataset is closed; after an abend it is not (not verified by execution).</li>
 * </ul>
 */
public final class JobRun {

    private final JobDefinition job;
    private final String runId;
    private final JobRunner runner;
    private final Catalog catalog;
    private final List<StepResult> results = new ArrayList<>();
    private final Map<String, GenerationDataGroup> groups = new HashMap<>();
    private boolean ended;

    JobRun(JobDefinition job, String runId, JobRunner runner) {
        this.job = job;
        this.runId = runId;
        this.runner = runner;
        this.catalog = runner.catalog();
    }

    public JobDefinition job() {
        return job;
    }

    /** Runs (or bypasses) step {@code index}; the steps must be run in order. */
    public StepResult step(int index) {
        if (index != results.size()) {
            throw new IllegalStateException(job.name() + ": step " + index + " out of order, " + results.size() + " run");
        }
        Step step = job.steps().get(index);
        StepResult result = execute(step);
        results.add(result);
        if (result.status() == StepResult.Status.ABENDED || result.status() == StepResult.Status.JCL_ERROR) {
            ended = true;
        }
        writeSpool(index, result);
        return result;
    }

    /** Bypasses the steps not run yet (after an abend) and returns the result of the job. */
    public JobResult finish() {
        while (results.size() < job.steps().size()) {
            step(results.size());
        }
        JobResult r = new JobResult(job.name(), runId, results);
        List<String> summary = new ArrayList<>();
        for (StepResult s : results) {
            summary.add(String.format("%-8s %-17s %-8s %s%s", job.name(), s.step(), s.program(), s.exitCode(),
                    s.message().isEmpty() ? "" : " " + s.message()));
        }
        summary.add(job.name() + " ENDED " + r.exitCode());
        write(folder().resolve("JOBLOG.txt"), summary);
        return r;
    }

    private StepResult execute(Step step) {
        String name = step.qualifiedName();
        if (ended) {
            return new StepResult(name, step.program(), StepResult.Status.FLUSHED, 0, "", List.of(),
                    "not run: an earlier step ended the job");
        }
        for (Step.Cond c : step.cond()) {
            for (StepResult earlier : results) {
                if (earlier.status() == StepResult.Status.RAN && c.bypasses(earlier.returnCode())) {
                    return new StepResult(name, step.program(), StepResult.Status.FLUSHED, 0, "", List.of(),
                            "COND=(" + c.code() + "," + c.op() + ") true for " + earlier.step() + " " + earlier.exitCode());
                }
            }
        }
        Map<String, Allocation> allocations = new LinkedHashMap<>();
        try {
            for (Dd dd : step.dds()) {
                allocations.put(dd.name(), allocate(step, dd));
            }
        } catch (JclError e) {
            return new StepResult(name, step.program(), StepResult.Status.JCL_ERROR, 0, "", List.of(), e.getMessage());
        }
        List<String> log = new ArrayList<>();
        StepResult result;
        try {
            // DFSRRC00: the IMS region controller runs the program its PARM names, without the PARM (ImsRegion)
            Optional<ImsRegion> region = ImsRegion.of(step);
            region.ifPresent(r -> log.add(r.logLine()));
            String programName = region.map(ImsRegion::program).orElse(step.program());
            Optional<String> parm = region.isPresent() ? Optional.empty() : step.parm();
            Optional<Utility> utility = region.isPresent() ? Optional.empty()
                    : Utility.of(step.program(), runner.ftp(), runner.region());
            if (utility.isPresent()) {
                ProgramLauncher programs = (p, programParm) -> Programs.batch(p)
                        .map(b -> OptionalInt.of(b.run(jobStep(step, p, programParm, allocations, log))))
                        .orElse(OptionalInt.empty());
                int rc = utility.get().run(new UtilityStep(name, allocations, catalog, log::add, programs));
                result = new StepResult(name, step.program(), StepResult.Status.RAN, rc, "", log, "");
            } else {
                Optional<BatchProgram> program = Programs.batch(programName);
                if (program.isEmpty()) {
                    result = new StepResult(name, step.program(), StepResult.Status.ABENDED, 0, "S806", log,
                            Programs.notTranslated(programName));
                } else {
                    int rc = program.get().run(jobStep(step, programName, parm, allocations, log));
                    result = new StepResult(name, step.program(), StepResult.Status.RAN, rc, "", log, "");
                }
            }
        } catch (Abend a) {
            String code = a.code().chars().allMatch(Character::isDigit) ? String.format("U%04d", Integer.parseInt(a.code())) : a.code();
            result = new StepResult(name, step.program(), StepResult.Status.ABENDED, 0, code, log, a.getMessage());
        } catch (RuntimeException e) {
            result = new StepResult(name, step.program(), StepResult.Status.ABENDED, 0, "EXCEPTION", log, String.valueOf(e));
        }
        dispose(allocations, result.status() == StepResult.Status.RAN);
        if (result.status() == StepResult.Status.RAN) {
            submit(name, allocations);
        }
        return result;
    }

    // --- allocation

    private Allocation allocate(Step step, Dd dd) {
        List<Allocation.Bound> parts = new ArrayList<>();
        for (Dd.Part part : dd.parts()) {
            Dataset d = switch (part) {
                case Dd.InStream s -> null;
                case Dd.Dummy s -> null;
                case Dd.Sysout s -> Dataset.file(dd.name(), folder().resolve(step.qualifiedName() + "." + dd.name() + ".txt"));
                case Dd.InternalReader s -> Dataset.file(dd.name(), folder().resolve(step.qualifiedName() + "." + dd.name() + ".INTRDR"));
                case Dd.DataSet s -> allocate(dd.name(), s);
            };
            parts.add(new Allocation.Bound(part, d));
        }
        return new Allocation(dd, parts);
    }

    private Dataset allocate(String ddName, Dd.DataSet s) {
        Dd.Status status = s.disp().status();
        if (s.generation().isPresent()) {
            int relative = s.generation().get();
            GenerationDataGroup group = groups.computeIfAbsent(s.dsn(), base -> new GenerationDataGroup(catalog, base));
            if (status == Dd.Status.NEW) {
                if (!group.exists(relative) || Files.exists(group.resolve(relative))) {
                    throw new JclError(s.written() + ": the generation cannot be created (it exists, or is not a new one)");
                }
                return Dataset.file(ddName, group.create(relative, s.disp().abnormal() != Dd.Action.DELETE));
            }
            if (!group.exists(relative) || !Files.exists(group.resolve(relative))) {
                throw new JclError(s.written() + ": DATA SET NOT FOUND");
            }
            return Dataset.file(ddName, group.resolve(relative));
        }
        Optional<Table> table = catalog.table(s.dsn());
        if (table.isPresent()) {
            if (status == Dd.Status.NEW) {
                throw new JclError(s.dsn() + ": a cluster is defined by IDCAMS, not by DISP=NEW");
            }
            if (!catalog.clusterDefined(s.dsn())) {
                throw new JclError(s.dsn() + ": DATA SET NOT FOUND");
            }
            return Dataset.table(ddName, table.get().qualifiedName(), true);
        }
        Path file = catalog.file(s.dsn());
        try {
            switch (status) {
                case NEW -> {
                    Files.createDirectories(file.getParent());
                    Files.write(file, new byte[0]);
                }
                case MOD -> {
                    if (!Files.exists(file)) {
                        Files.createDirectories(file.getParent());
                        Files.write(file, new byte[0]);
                    }
                }
                case SHR, OLD -> {
                    if (!Files.exists(file)) {
                        throw new JclError(s.dsn() + ": DATA SET NOT FOUND");
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Dataset.file(ddName, file);
    }

    // --- the program's launch contract

    private JobStep jobStep(Step step, String program, Optional<String> parm, Map<String, Allocation> allocations,
            List<String> log) {
        Map<String, Dataset> bound = new LinkedHashMap<>();
        for (Allocation a : allocations.values()) {
            if (a.parts().stream().allMatch(p -> p.dataset() != null)) {
                bound.put(a.dd().name(), a.dataset());
            } else if (!a.dd().name().equals("SYSIN") && a.parts().stream().allMatch(Allocation.Bound::inStream)) {
                bound.put(a.dd().name(), inStreamFile(step, a));
            }
        }
        String sysin = String.join("\n", allocations.containsKey("SYSIN") ? allocations.get("SYSIN").cards() : List.of());
        return new JobStep(program, parm, runner.clock(), new BufferedReader(new StringReader(sysin)),
                new StepDatasets(bound, folder().resolve(step.qualifiedName() + ".unbound")), log::add, runner.platform(),
                runner.database(), Responses.NONE);
    }

    /**
     * The datasets of a program: those of its DDs, and for any other DD name it declares a dataset that is not
     * allocated (decision P1), a file in the spool of the step if the program creates it with OPEN OUTPUT.
     */
    private static final class StepDatasets extends AbstractMap<String, Dataset> {

        private final Map<String, Dataset> bound;
        private final Path unbound;

        StepDatasets(Map<String, Dataset> bound, Path unbound) {
            this.bound = bound;
            this.unbound = unbound;
        }

        @Override
        public Dataset get(Object key) {
            String dd = (String) key;
            return bound.computeIfAbsent(dd, k -> {
                try {
                    Files.createDirectories(unbound);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                return Dataset.file(k, unbound.resolve(k));
            });
        }

        @Override
        public boolean containsKey(Object key) {
            return true;
        }

        @Override
        public Set<Entry<String, Dataset>> entrySet() {
            return bound.entrySet();
        }
    }

    /** In-stream data given to a program: a file of its cards in the spool of the step. */
    private Dataset inStreamFile(Step step, Allocation a) {
        Path file = folder().resolve(step.qualifiedName() + "." + a.dd().name() + ".instream");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, Iebgener.cards(a.cards()).stream().reduce(new byte[0], JobRun::concat));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return Dataset.file(a.dd().name(), file);
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] c = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }

    // --- the internal reader

    /** Hands what the step wrote to the internal reader, card by card, to the internal reader of the runner. */
    private void submit(String stepName, Map<String, Allocation> allocations) {
        for (Allocation a : allocations.values()) {
            for (Allocation.Bound b : a.parts()) {
                if (!(b.part() instanceof Dd.InternalReader r) || !Files.exists(b.dataset().file())) {
                    continue;
                }
                byte[] data;
                try {
                    data = Files.readAllBytes(b.dataset().file());
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
                List<String> cards = new ArrayList<>();
                for (int i = 0; i + r.lrecl() <= data.length; i += r.lrecl()) {
                    cards.add(CodePage.CP037.decode(Arrays.copyOfRange(data, i, i + r.lrecl())));
                }
                if (!cards.isEmpty()) {
                    String source = job.name() + "." + stepName + "." + a.dd().name();
                    runner.intrdr().ifPresent(i -> i.submit(source, cards));
                }
            }
        }
    }

    // --- dispositions

    private void dispose(Map<String, Allocation> allocations, boolean normalEnd) {
        for (Allocation a : allocations.values()) {
            for (Allocation.Bound b : a.parts()) {
                if (!(b.part() instanceof Dd.DataSet s)) {
                    continue;
                }
                Dd.Action action = normalEnd ? s.disp().normal() : s.disp().abnormal();
                if (s.generation().isPresent()) {
                    continue;                                   // the group's endStep, below
                }
                if (b.dataset().kind() == Dataset.Kind.TABLE) {
                    if (b.dataset().allocated()) {
                        catalog.clusterAllocated(s.dsn());
                    }
                    if (action == Dd.Action.DELETE) {
                        catalog.deleteCluster(s.dsn());
                    }
                } else if (action == Dd.Action.DELETE) {
                    try {
                        Files.deleteIfExists(b.dataset().file());
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
            }
        }
        groups.values().forEach(g -> g.endStep(normalEnd));
    }

    // --- spool

    /** The spool folder of this run: {@code <spool>/<job>/<run id>/}. */
    public Path folder() {
        return runner.spool().resolve(job.name()).resolve(runId);
    }

    private void writeSpool(int index, StepResult r) {
        write(folder().resolve(String.format("%02d-%s.SYSOUT.txt", index + 1, r.step())), r.log());
    }

    private static void write(Path file, List<String> lines) {
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A dataset of the step cannot be allocated. */
    private static final class JclError extends RuntimeException {

        JclError(String message) {
            super(message);
        }
    }
}
