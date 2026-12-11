package org.carddemo.batch.intrdr;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.JobDefinition;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.runner.Intrdr;
import org.carddemo.batch.runner.JobResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The internal reader of the system (unit batch-internal-reader, decision I9): it reads card images as jobs and runs
 * the jobs it recognises. The cards come from the transient-data queue {@code JOBS}, where CORPT00C writes the job of
 * the report the user asked for ({@code CORPT00C.cbl:462-535}, {@link JobsQueue}), and from a step that writes to
 * {@code SYSOUT=(class,INTRDR)} ({@code legacy/app/jcl/INTRDRJ1.JCL:17-18}, through {@link Intrdr}).
 *
 * <p><b>The cards of one job</b> ({@link Deck}): a job starts at its JOB statement and ends at {@code /*EOF}, at a null
 * statement ({@code //}), at the next JOB statement, or at the end of the data (the dataset closed when its step ends;
 * the queue {@code JOBS} is never closed, so a job on it waits for one of the others). Cards before a JOB statement
 * belong to no job: they are rejected together.
 *
 * <p><b>Recognised</b> means defined by this runner, never guessed:
 * <ul>
 *   <li>every step calls a procedure of {@link Jobs#procedures()} ({@code //STEP10 EXEC PROC=TRANREPT},
 *       {@code CORPT00C.cbl:92}): the job runs under the name of its JOB statement with the steps of the procedure,
 *       each named {@code <exec step>.<procedure step>}, and the DD statements of the job that override a DD of a
 *       procedure step ({@code //STEP05R.SYMNAMES DD *}, {@code //STEP10R.DATEPARM DD *}, {@code CORPT00C.cbl:100-121})
 *       replace it: the dates the user typed reach SORT and CBTRN03C that way;</li>
 *   <li>every step runs a program: the JOB statement names a job of {@link Jobs#all()} (INTRDRJ2) and the cards have
 *       its steps, in order, with the same programs, PARM, COND and DD statements (names, kinds, dispositions). The
 *       dataset names and the in-stream data are those of the cards; the record formats and lengths are the
 *       definition's (z/OS takes them from the catalog).</li>
 * </ul>
 * Anything else (an unknown procedure or job, a step or DD that differs, an override of a step the procedure does not
 * have, a statement {@link Jcl} does not read, a job with no step) is rejected: written to the spool as
 * {@code <spool>/<job>/rejected-<time>-<n>/JOBLOG.txt} with its reason and its cards, logged, and not run.
 *
 * <p><b>Run</b>: one initiator, one job at a time in the order the jobs were read, apart from the job that submitted
 * them (a job read from a step's INTRDR output may run while the rest of that job runs, as on z/OS). A job is
 * submitted once: what happens to the cards it came from is the reader's business ({@link JobsQueue} consumes them
 * when the job is read, before it runs).
 */
public final class InternalReader implements Intrdr, AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(InternalReader.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    /**
     * One job read by the internal reader.
     *
     * @param source     where its cards came from ({@code queue JOBS}, {@code INTRDRJ1.STEP01.SYSUT2})
     * @param job        the name of its JOB statement; empty if it had none
     * @param cards      its cards, as read
     * @param definition the job that runs, once recognised and bound; empty when rejected
     * @param rejection  why it was rejected; empty when it runs
     * @param result     how the job ended; failed with the rejection for a rejected job
     */
    public record Submission(String source, String job, List<String> cards, Optional<JobDefinition> definition,
            Optional<String> rejection, CompletableFuture<JobResult> result) {

        public Submission {
            cards = List.copyOf(cards);
        }
    }

    private final Function<JobDefinition, JobResult> launcher;
    private final Path spool;
    private final ExecutorService initiator;
    private final List<Consumer<Submission>> listeners = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final Object idle = new Object();
    private int running;

    /**
     * @param launcher runs a job to its end ({@code BatchJobs.launch}, a Spring Batch job like every other)
     * @param spool    where a rejected job is reported
     */
    public InternalReader(Function<JobDefinition, JobResult> launcher, Path spool) {
        this.launcher = launcher;
        this.spool = spool;
        this.initiator = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "intrdr-initiator");
            t.setDaemon(true);
            return t;
        });
    }

    /** Tells {@code listener} of every job read from now on, when it is read (before it runs). */
    public void addListener(Consumer<Submission> listener) {
        listeners.add(listener);
    }

    /** A new stream of cards, read one at a time. */
    public Deck deck(String source) {
        return new Deck(source);
    }

    /** Reads every card of {@code cards}, then the end of the data. */
    public List<Submission> read(String source, List<String> cards) {
        Deck deck = deck(source);
        List<Submission> out = new ArrayList<>();
        for (String card : cards) {
            out.addAll(deck.card(card));
        }
        out.addAll(deck.close());
        return out;
    }

    /** What a step wrote to {@code SYSOUT=(class,INTRDR)}, its dataset closed at the end of the step. */
    @Override
    public void submit(String source, List<String> cards) {
        read(source, cards);
    }

    /** Waits until no job read is waiting or running, or {@code timeout} has passed; true if none is. */
    public boolean awaitIdle(Duration timeout) throws InterruptedException {
        long end = System.nanoTime() + timeout.toNanos();
        synchronized (idle) {
            while (running > 0) {
                long left = end - System.nanoTime();
                if (left <= 0) {
                    return false;
                }
                TimeUnit.NANOSECONDS.timedWait(idle, left);
            }
            return true;
        }
    }

    @Override
    public void close() {
        initiator.shutdownNow();
    }

    /** The cards of a stream, split into jobs. */
    public final class Deck {

        private final String source;
        private List<String> cards;          // the job being read; null when none
        private final List<String> stray = new ArrayList<>();

        private Deck(String source) {
            this.source = source;
        }

        /** Reads one card; returns the jobs it ended (none, the job before it, or stray cards). */
        public List<Submission> card(String card) {
            Objects.requireNonNull(card);
            List<Submission> out = new ArrayList<>();
            if (Jcl.isJobCard(card)) {
                out.addAll(close());
                cards = new ArrayList<>();
                cards.add(card);
            } else if (Jcl.isEof(card) || Jcl.isNullStatement(card)) {
                out.addAll(close());
            } else if (cards != null) {
                cards.add(card);
            } else {
                stray.add(card);
            }
            return out;
        }

        /** The end of the data: the job being read, and any stray cards, are read as they are. */
        public List<Submission> close() {
            List<Submission> out = new ArrayList<>();
            if (!stray.isEmpty()) {
                out.add(reject(source, "", List.copyOf(stray), "cards before a JOB statement"));
                stray.clear();
            }
            if (cards != null) {
                out.add(submitted(source, List.copyOf(cards)));
                cards = null;
            }
            return out;
        }
    }

    // --- recognition

    private Submission submitted(String source, List<String> cards) {
        Jcl.Job read = Jcl.read(cards);
        if (read.error().isPresent()) {
            return reject(source, read.name(), cards, read.error().get());
        }
        JobDefinition definition;
        try {
            definition = recognise(read, source);
        } catch (Jcl.Unreadable e) {
            return reject(source, read.name(), cards, e.getMessage());
        }
        CompletableFuture<JobResult> result = new CompletableFuture<>();
        Submission s = new Submission(source, read.name(), cards, Optional.of(definition), Optional.empty(), result);
        synchronized (idle) {
            running++;
        }
        LOG.info("internal reader: job {} read from {}, {} step(s)", definition.name(), source, definition.steps().size());
        tell(s);
        initiator.execute(() -> {
            try {
                result.complete(launcher.apply(definition));
            } catch (RuntimeException | Error e) {
                LOG.error("internal reader: job {} could not be run", definition.name(), e);
                result.completeExceptionally(e);
            } finally {
                synchronized (idle) {
                    running--;
                    idle.notifyAll();
                }
            }
        });
        return s;
    }

    static JobDefinition recognise(Jcl.Job job, String source) {
        if (job.execs().isEmpty()) {
            throw new Jcl.Unreadable("no EXEC statement");
        }
        boolean procedures = job.execs().stream().allMatch(e -> e.procedure().isPresent());
        boolean programs = job.execs().stream().allMatch(e -> e.program().isPresent());
        String from = "read by the internal reader from " + source;
        if (procedures) {
            List<Step> steps = new ArrayList<>();
            for (Jcl.Exec e : job.execs()) {
                steps.addAll(expand(e));
            }
            return new JobDefinition(job.name(), from, steps);
        }
        if (programs) {
            JobDefinition defined = Jobs.named(job.name())
                    .orElseThrow(() -> new Jcl.Unreadable("job " + job.name() + " is not a job this runner defines"));
            return new JobDefinition(defined.name(), defined.source() + ", " + from, bind(defined, job));
        }
        throw new Jcl.Unreadable("steps that call procedures and steps that run programs in one job: no such job is defined");
    }

    /** The steps of the procedure an EXEC calls, with the overrides of its DD statements. */
    private static List<Step> expand(Jcl.Exec e) {
        String name = e.procedure().orElseThrow();
        JobDefinition procedure = Jobs.procedure(name)
                .orElseThrow(() -> new Jcl.Unreadable("procedure " + name + " is not a procedure this runner defines"));
        List<Step> steps = new ArrayList<>(procedure.steps());
        for (Jcl.DdStatement o : e.dds()) {
            String procStep = o.procStep().orElseThrow(() -> new Jcl.Unreadable(
                    "DD " + o.name() + " after EXEC " + e.name() + " overrides no step of procedure " + name));
            int at = -1;
            for (int k = 0; k < steps.size(); k++) {
                if (steps.get(k).name().equals(procStep) && steps.get(k).procStep().isEmpty()) {
                    at = k;
                }
            }
            if (at < 0) {
                throw new Jcl.Unreadable("DD " + procStep + "." + o.name() + ": procedure " + name + " has no step " + procStep);
            }
            Step s = steps.get(at);
            List<Dd> dds = new ArrayList<>(s.dds());
            Optional<Dd> old = s.dd(o.name());
            Dd replaced = old.map(d -> bindAttributes(d, o.dd())).orElse(o.dd());
            if (old.isPresent()) {
                dds.set(dds.indexOf(old.get()), replaced);
            } else {
                dds.add(replaced);
            }
            steps.set(at, new Step(s.name(), s.procStep(), s.program(), s.parm(), s.cond(), dds, s.source()));
        }
        List<Step> out = new ArrayList<>();
        for (Step s : steps) {
            Optional<String> inProcedure = e.name().isEmpty() ? s.procStep() : Optional.of(s.qualifiedName());
            out.add(new Step(e.name().isEmpty() ? s.name() : e.name(), inProcedure, s.program(), s.parm(), s.cond(),
                    s.dds(), s.source()));
        }
        return out;
    }

    /** An overriding dataset keeps the record format and length of the DD it overrides; anything else is taken whole. */
    private static Dd bindAttributes(Dd old, Dd override) {
        if (old.parts().size() == 1 && old.parts().get(0) instanceof Dd.DataSet o && override.parts().size() == 1
                && override.parts().get(0) instanceof Dd.DataSet n) {
            return new Dd(old.name(), List.of(new Dd.DataSet(n.dsn(), n.generation(), n.disp(), o.recfm(), o.lrecl())));
        }
        return override;
    }

    /** The steps of the definition with the dataset names and in-stream data of the cards, once they are seen to match. */
    private static List<Step> bind(JobDefinition defined, Jcl.Job job) {
        List<Jcl.Exec> execs = job.execs();
        if (execs.size() != defined.steps().size()) {
            throw differs(defined, "the cards have " + execs.size() + " step(s), the job " + defined.steps().size());
        }
        List<Step> out = new ArrayList<>();
        for (int k = 0; k < execs.size(); k++) {
            Jcl.Exec e = execs.get(k);
            Step s = defined.steps().get(k);
            if (!e.name().equals(s.name()) || !e.program().orElseThrow().equals(s.program()) || !e.parm().equals(s.parm())
                    || !e.cond().equals(s.cond())) {
                throw differs(defined, "step " + (k + 1) + " is " + e.name() + " " + e.program().orElseThrow()
                        + ", the job has " + s.name() + " " + s.program() + " (or PARM or COND differ)");
            }
            List<Jcl.DdStatement> dds = e.dds().stream().filter(d -> !d.name().equals("STEPLIB")).toList();
            if (dds.size() != s.dds().size()) {
                throw differs(defined, "step " + s.name() + " of the cards has " + dds.size() + " DD statement(s), the job's "
                        + s.dds().size());
            }
            List<Dd> bound = new ArrayList<>();
            for (int d = 0; d < dds.size(); d++) {
                bound.add(bind(defined, s, s.dds().get(d), dds.get(d)));
            }
            out.add(new Step(s.name(), s.procStep(), s.program(), s.parm(), s.cond(), bound, s.source()));
        }
        return out;
    }

    private static Dd bind(JobDefinition defined, Step s, Dd def, Jcl.DdStatement read) {
        String where = "step " + s.name() + " DD " + def.name();
        if (read.procStep().isPresent() || !read.name().equals(def.name()) || read.parts().size() != def.parts().size()) {
            throw differs(defined, "step " + s.name() + " has DD " + read.procStep().map(p -> p + ".").orElse("") + read.name()
                    + " where the job has " + def.name());
        }
        List<Dd.Part> parts = new ArrayList<>();
        for (int p = 0; p < def.parts().size(); p++) {
            Dd.Part d = def.parts().get(p);
            Dd.Part r = read.parts().get(p);
            Dd.Part b = switch (d) {
                case Dd.DataSet o when r instanceof Dd.DataSet n && n.disp().equals(o.disp()) ->
                        new Dd.DataSet(n.dsn(), n.generation(), o.disp(), o.recfm(), o.lrecl());
                case Dd.InStream o when r instanceof Dd.InStream n -> n;
                case Dd.Sysout o when r instanceof Dd.Sysout -> o;
                case Dd.Dummy o when r instanceof Dd.Dummy -> o;
                case Dd.InternalReader o when r instanceof Dd.InternalReader n && n.equals(o) -> o;
                default -> throw differs(defined, where + " is " + kind(r) + ", the job has " + kind(d));
            };
            parts.add(b);
        }
        return new Dd(def.name(), parts);
    }

    private static String kind(Dd.Part p) {
        return switch (p) {
            case Dd.DataSet d -> "dataset " + d.written() + " DISP=(" + d.disp().status() + "," + d.disp().normal() + ","
                    + d.disp().abnormal() + ")";
            case Dd.InStream d -> "in-stream data";
            case Dd.Sysout d -> "SYSOUT";
            case Dd.Dummy d -> "DUMMY";
            case Dd.InternalReader d -> "SYSOUT=(" + d.sysoutClass() + ",INTRDR) LRECL " + d.lrecl();
        };
    }

    private static Jcl.Unreadable differs(JobDefinition defined, String what) {
        return new Jcl.Unreadable("job " + defined.name() + " differs from the job this runner defines ("
                + defined.source() + "): " + what);
    }

    // --- reporting

    private Submission reject(String source, String job, List<String> cards, String reason) {
        Submission s = new Submission(source, job, cards, Optional.empty(), Optional.of(reason),
                CompletableFuture.failedFuture(new IllegalStateException("rejected: " + reason)));
        LOG.warn("internal reader: job {} read from {} REJECTED: {}", job.isEmpty() ? "(no JOB statement)" : job, source, reason);
        List<String> log = new ArrayList<>();
        log.add((job.isEmpty() ? "(no JOB statement)" : job) + " REJECTED BY THE INTERNAL READER: " + reason);
        log.add("read from " + source);
        log.addAll(cards);
        Path file = spool.resolve(job.isEmpty() ? "INTRDR" : job)
                .resolve("rejected-" + LocalDateTime.now().format(STAMP) + "-" + sequence.incrementAndGet()).resolve("JOBLOG.txt");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, log, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        tell(s);
        return s;
    }

    private void tell(Submission s) {
        for (Consumer<Submission> l : listeners) {
            try {
                l.accept(s);
            } catch (RuntimeException e) {
                LOG.warn("internal reader: a listener failed", e);
            }
        }
    }
}
