package org.carddemo.online;

import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import javax.sql.DataSource;
import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.program.Abend;
import org.carddemo.sharedcore.program.OnlineProgram;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;
import org.carddemo.sharedcore.uow.TaskUnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWork;
import org.carddemo.sharedcore.uow.UnitOfWorkPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * What the CICS region did around one task (decision I5): the transaction routed to its program by the CSD, the
 * XCTL of each reply carried out in the same task, one unit of work for the task (S13: a {@link TaskUnitOfWork} that
 * every program of the task receives, so that its SYNCPOINT commits and its SYNCPOINT ROLLBACK undoes; committed when
 * the task ends normally, rolled back to the last SYNCPOINT on an abend), the file states of the region given to every
 * program (S5: a file closed by the operator answers NOTOPEN at the command), and the messages the task put. The region
 * keeps nothing between tasks: the pseudo-conversation of a terminal is kept by {@link Terminals}.
 *
 * <p><b>Messages</b> (decisions S13, G8, GR3, QER1). The MQ work of a task (MQGET, MQPUT, MQPUT1) joins its unit of work
 * as the calls are made ({@link TaskUnitOfWork.Delivery}): a put outside syncpoint reaches its queue at once, and stays
 * there whatever the task does next ({@code COPAUA0C.cbl:753}); a put under syncpoint reaches it after the database
 * commit of the next SYNCPOINT or of the end of the task, and never if the task abends first
 * ({@code CODATE01.cbl:379}); the message that started the task is consumed or backed out the same way, and the region
 * tells whoever gave it ({@link Gets}). Every other message of the task (EXEC CICS WRITEQ TD: {@code CORPT00C.cbl:517},
 * {@code COPAUA0C.cbl:1001-1003}) is put after the final commit, all in one go, as before, and not at all if the task abends
 * (decision of unit online-gateway, kept). So the reply COPAUA0C puts before an EXEC CICS ABEND reaches its queue (it is
 * put outside syncpoint), and what it wrote to CSSL does not. If the broker refuses a message, it is lost and the failure
 * logged (G8), and the task ends as it would have (GR3).
 *
 * <p>What the region answers where the program has no say, as CICS does (IBM documentation, not verified by
 * execution: no CICS runs here):
 * <ul>
 *   <li>a transaction the CSD does not define: message DFHAC2001, no task;</li>
 *   <li>a transaction whose program is not installed (CDV1, whose COCRDSEC is not in the legacy, S7): abend APCT;</li>
 *   <li>an XCTL to a program that is not installed: PGMIDERR, which none of the XCTLs of CardDemo handles (no RESP,
 *       {@code COSGN00C.cbl:231-239}), so the task abends AEI0;</li>
 *   <li>a Java failure of a program (the analogue of a program check): abend ASRA, the cause in the log of the
 *       region, not on the terminal;</li>
 *   <li>an XCTL chain longer than {@value #MAX_PROGRAMS} programs: abend AICA (a runaway task).</li>
 * </ul>
 * LINK is not carried out here: a program that links resumes after the call, so the call happens inside its task
 * (P2, {@code COPAUS1C.cbl:248}); a reply that ends with LINK is a defect of the program, and so is START, which no
 * program of the legacy issues: both abend ASRA.
 */
public final class Region {

    private static final Logger LOG = LoggerFactory.getLogger(Region.class);

    /** The longest XCTL chain of one task before it is taken for a runaway (no program of CardDemo XCTLs more than twice). */
    static final int MAX_PROGRAMS = 16;

    /** Where the messages of a committed task go (their queues on the broker). */
    @FunctionalInterface
    public interface Queues {
        void put(List<Reply.Message> messages);
    }

    /**
     * What becomes of the message that started a task (MQGET of a program started by a trigger, decision QER1): told by
     * the unit of work of the task, as {@link TaskUnitOfWork.Delivery} says it.
     */
    public interface Gets {

        /** A task not started by a message: nothing to tell. */
        Gets NONE = new Gets() {
            @Override
            public void consumed(Task.MessageArrived message) {
            }

            @Override
            public void backedOut(Task.MessageArrived message) {
            }
        };

        /** The message is removed from its queue for good. */
        void consumed(Task.MessageArrived message);

        /** The get is undone: the message goes back on its queue. */
        void backedOut(Task.MessageArrived message);
    }

    /** One program that ran in the task, and how it left (empty when it abended or was not installed). */
    public record ProgramRun(String program, boolean installed, Optional<Reply.Transfer> transfer) {
    }

    /** How the task ended. */
    public enum EndKind { RETURN, ABEND, NOT_RECOGNIZED }

    /**
     * The end of a task: for RETURN, the transaction the next key runs (empty: the conversation ended) and the commarea
     * it receives (empty: none, EIBCALEN = 0); for ABEND, the code and the message of the region.
     */
    public record End(EndKind kind, Optional<String> nextTransactionId, Optional<Map<String, String>> nextCommarea,
            Optional<String> abendCode, Optional<String> message) {

        static End returned(Optional<String> next, Map<String, String> commarea) {
            return new End(EndKind.RETURN, next, next.isPresent() && !commarea.isEmpty() ? Optional.of(Map.copyOf(commarea)) : Optional.empty(),
                    Optional.empty(), Optional.empty());
        }
    }

    /** What a task did: the programs that ran, everything sent to the terminal in order, and its end. */
    public record Outcome(String transactionId, List<ProgramRun> programs, List<Reply.Send> sends, End end) {
    }

    private final Csd csd;
    private final Function<String, Optional<OnlineProgram>> programs;
    private final DataSource database;
    private final FileBarrier files;
    private final PlatformTransactionManager transactions;
    private final Queues queues;
    private final Clock clock;

    /**
     * @param programs the installed programs by name: {@link org.carddemo.sharedcore.program.Programs#online} in the
     *                 application
     * @param files    the file states of the region ({@link FileStates} in the application)
     */
    public Region(Csd csd, Function<String, Optional<OnlineProgram>> programs, DataSource database, FileBarrier files,
            Queues queues, Clock clock) {
        this.csd = csd;
        this.programs = programs;
        this.database = database;
        this.files = files;
        this.transactions = new DataSourceTransactionManager(database);
        this.queues = queues;
        this.clock = clock;
    }

    /** Whether a program of that name is installed. */
    public boolean installed(String program) {
        return programs.apply(program).isPresent();
    }

    /**
     * One task of a terminal: the transaction, the commarea the terminal kept for it (empty on first entry), and the
     * key pressed with the fields of the map.
     */
    public Outcome run(String transactionId, Optional<Map<String, String>> commarea, Task.KeyPressed key) {
        return task(transactionId, commarea, key, Gets.NONE);
    }

    /**
     * One task started by a message (the trigger of its queue, unit online-queue-edges): the transaction the trigger
     * names, no commarea, the message as the stimulus ({@code EXEC CICS RETRIEVE} gives the program the trigger of its
     * queue, MQGET the message itself: {@link org.carddemo.sharedcore.mq.Mqtm}, {@link org.carddemo.sharedcore.mq.MqCalls}).
     * {@code gets} is told whether the program consumed the message or backed it out; told nothing, the program never got
     * it.
     */
    public Outcome started(String transactionId, Task.MessageArrived message, Gets gets) {
        return task(transactionId, Optional.empty(), message, gets);
    }

    private Outcome task(String transactionId, Optional<Map<String, String>> commarea, Task.Stimulus stimulus, Gets gets) {
        Optional<Csd.TransactionDefinition> definition = csd.transaction(transactionId);
        if (definition.isEmpty()) {
            return new Outcome(transactionId, List.of(), List.of(), new End(EndKind.NOT_RECOGNIZED, Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.of("DFHAC2001 " + time() + " " + Cics.APPLID + " Transaction '" + transactionId
                            + "' is not recognized. Check that the transaction name is correct.")));
        }
        List<ProgramRun> runs = new ArrayList<>();
        List<Reply.Send> sends = new ArrayList<>();
        List<Reply.Message> messages = new ArrayList<>();
        TaskUnitOfWork unitOfWork = new TaskUnitOfWork(transactions, new Delivery(transactionId, gets));   // begins it
        HandingOver programsUnitOfWork = new HandingOver(unitOfWork);
        End end;
        try {
            end = programs(transactionId, definition.get().program(), commarea, stimulus, programsUnitOfWork, runs, sends, messages);
        } catch (RuntimeException | Error failure) {
            unitOfWork.abandon();
            throw failure;
        }
        if (end.kind() == EndKind.RETURN) {
            unitOfWork.end();
        } else {
            unitOfWork.abandon();                // back to the last SYNCPOINT of the task
        }
        // The messages the MQ calls handed to the unit of work are its own (QER1); the others (WRITEQ TD) go now, after
        // the commit only (S13), and not at all for a task that abended.
        List<Reply.Message> others = messages.stream().filter(m -> !programsUnitOfWork.handed.contains(m)).toList();
        if (end.kind() == EndKind.RETURN && !others.isEmpty()) {
            put(transactionId, others);
        }
        return new Outcome(transactionId, List.copyOf(runs), List.copyOf(sends), end);
    }

    /**
     * Puts messages on their queues; if the broker refuses them, they are lost, with no retry and no outbox (G8: no XA
     * manager between the database and the broker), and the task ends as it would have (GR3).
     */
    private void put(String transactionId, List<Reply.Message> messages) {
        try {
            queues.put(List.copyOf(messages));
        } catch (RuntimeException refused) {
            LOG.error("transaction {}: the broker refused its {} message(s) to queue(s) {}: they are lost",
                    transactionId, messages.size(), messages.stream().map(Reply.Message::queue).distinct().toList(), refused);
        }
    }

    /** What the unit of work of one task says is final (QER1): puts to the broker, gets to whoever gave the message. */
    private final class Delivery implements TaskUnitOfWork.Delivery {

        private final String transactionId;
        private final Gets gets;

        Delivery(String transactionId, Gets gets) {
            this.transactionId = transactionId;
            this.gets = gets;
        }

        @Override
        public void put(Reply.Message message) {
            Region.this.put(transactionId, List.of(message));
        }

        @Override
        public void consumed(Task.MessageArrived message) {
            gets.consumed(message);
        }

        @Override
        public void backedOut(Task.MessageArrived message) {
            gets.backedOut(message);
        }
    }

    /**
     * The unit of work the programs of a task receive: the task's, and a note of every message the MQ calls hand to it,
     * final or not (a put under syncpoint dropped by an abend must not be put from the reply either). By identity: the
     * same objects are in the replies of the programs ({@link org.carddemo.sharedcore.mq.MqCalls#messages()}).
     */
    private static final class HandingOver implements UnitOfWork {

        private final TaskUnitOfWork task;
        final Set<Reply.Message> handed = Collections.newSetFromMap(new IdentityHashMap<>());

        HandingOver(TaskUnitOfWork task) {
            this.task = task;
        }

        @Override
        public UnitOfWorkPolicy policy() {
            return task.policy();
        }

        @Override
        public void commit() {
            task.commit();
        }

        @Override
        public void rollback() {
            task.rollback();
        }

        @Override
        public void put(Reply.Message message, boolean underSyncpoint) {
            handed.add(message);
            task.put(message, underSyncpoint);
        }

        @Override
        public void got(Task.MessageArrived message, boolean underSyncpoint) {
            task.got(message, underSyncpoint);
        }
    }

    private End programs(String transactionId, String first, Optional<Map<String, String>> commarea, Task.Stimulus stimulus,
            UnitOfWork unitOfWork, List<ProgramRun> runs, List<Reply.Send> sends, List<Reply.Message> messages) {
        String name = first;
        Optional<Map<String, String>> received = commarea;
        while (true) {
            if (runs.size() == MAX_PROGRAMS) {
                return abend(transactionId, "AICA");
            }
            Optional<OnlineProgram> program = programs.apply(name);
            if (program.isEmpty()) {
                runs.add(new ProgramRun(name, false, Optional.empty()));
                return abend(transactionId, runs.size() == 1 ? "APCT" : "AEI0");
            }
            Reply reply;
            try {
                reply = program.get().handle(new Task(transactionId, received, stimulus, clock, database, files, unitOfWork,
                        Responses.NONE, Map.of()));
            } catch (Abend a) {
                runs.add(new ProgramRun(name, true, Optional.empty()));
                a.before().ifPresent(b -> sends.addAll(b.sends()));   // what it sent before EXEC CICS ABEND (PC8)
                return abend(transactionId, a.code());
            } catch (RuntimeException failure) {
                LOG.error("transaction {}: program {} failed", transactionId, name, failure);
                runs.add(new ProgramRun(name, true, Optional.empty()));
                return abend(transactionId, "ASRA");
            }
            runs.add(new ProgramRun(name, true, reply.transfer()));
            sends.addAll(reply.sends());
            messages.addAll(reply.messages());
            Reply.Transfer transfer = reply.transfer()
                    .orElse(new Reply.Transfer(Reply.Transfer.Kind.RETURN, Optional.empty(), Optional.empty()));
            switch (transfer.kind()) {
                case RETURN -> {
                    return End.returned(transfer.transactionId(), reply.commarea());
                }
                case XCTL -> {
                    name = transfer.program().orElseThrow(() -> new IllegalStateException(runs.getLast().program() + ": XCTL without a program"));
                    received = reply.commarea().isEmpty() ? Optional.empty() : Optional.of(new LinkedHashMap<>(reply.commarea()));
                }
                case LINK, START -> {
                    LOG.error("transaction {}: program {} ended with {}, which the region does not carry out", transactionId,
                            runs.getLast().program(), transfer.kind());
                    return abend(transactionId, "ASRA");
                }
            }
        }
    }

    private End abend(String transactionId, String code) {
        return new End(EndKind.ABEND, Optional.empty(), Optional.empty(), Optional.of(code), Optional.of("DFHAC2206 " + time() + " "
                + Cics.APPLID + " Transaction " + transactionId + " failed with abend " + code + ". Updates to local recoverable resources backed out."));
    }

    private String time() {
        return LocalTime.now(clock).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
