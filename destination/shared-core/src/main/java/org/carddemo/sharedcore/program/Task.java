package org.carddemo.sharedcore.program;

import org.carddemo.sharedcore.file.FileBarrier;
import org.carddemo.sharedcore.uow.UnitOfWork;
import java.time.Clock;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;

/**
 * What an online task receives: the interaction contract, input side. Every name is a name of the legacy: map and
 * field names as in the BMS map without the I/O/L/F/A suffix, commarea fields as in the copybook that describes
 * the commarea, transaction ids as in the CSD. Values are text as the legacy field holds it (its length, its
 * padding); a field that holds bytes which are not text, one cp037 character per byte
 * ({@link org.carddemo.sharedcore.online.Commarea}, decision PS1R1).
 *
 * @param transactionId the transaction that started the task (EIBTRNID)
 * @param commarea      the commarea received, by field; empty on first entry (EIBCALEN = 0)
 * @param stimulus      the key pressed on a map, the message that started the task, or the call
 * @param clock         the clock of the task (ASKTIME, FORMATTIME, CURRENT-DATE)
 * @param database      the database that holds the tables of the files and of the legacy SQL tables
 * @param files         the state of the region's files (decision S5): a program gives it to every file it opens, so
 *                      that a file closed for the batch window answers NOTOPEN at the command
 *                      ({@link FileBarrier#ALWAYS_OPEN} where no region runs the task)
 * @param unitOfWork    the unit of work of the task (decision S13): the program calls it where its COBOL issues
 *                      SYNCPOINT or SYNCPOINT ROLLBACK, and nowhere else; whoever runs the task begins and ends it
 * @param responses     where the program announces each command whose answer it tests, and where a test may force
 *                      that answer ({@link Responses#NONE} outside tests; decision PC1)
 * @param state         working storage a called program keeps from an earlier call of the same caller, by field name,
 *                      to be set before this call: empty except in a test that starts a called program from a state
 *                      it reached earlier ({@code given.state}); the program sets those fields of the storage its
 *                      instance keeps, then runs (decision PC4)
 */
public record Task(String transactionId, Optional<Map<String, String>> commarea, Stimulus stimulus, Clock clock,
        DataSource database, FileBarrier files, UnitOfWork unitOfWork, Responses responses, Map<String, String> state) {

    /** What started the task. */
    public sealed interface Stimulus permits KeyPressed, MessageArrived, Called {
    }

    /**
     * A key pressed on a terminal (EIBAID) and the map received with it: the fields the user typed or left, by name.
     * {@code map} is empty when the task starts without a map to receive (a transaction typed on a clear screen).
     */
    public record KeyPressed(Aid aid, Optional<String> map, Map<String, String> fields) implements Stimulus {
    }

    /**
     * A message got from a queue (MQGET of a program started by a trigger). {@code descriptor} is what the message
     * descriptor of the MQGET holds that the program reads, by the name of its field: {@code MQMD-MSGID},
     * {@code MQMD-CORRELID}, {@code MQMD-REPLYTOQ} ({@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:313-315}); a field
     * that is not there is as MQ leaves it when the sender set nothing (decision M64).
     */
    public record MessageArrived(String queue, String body, Map<String, String> descriptor) implements Stimulus {

        /** A message whose descriptor carries nothing the program reads. */
        public MessageArrived(String queue, String body) {
            this(queue, body, Map.of());
        }
    }

    /**
     * A LINK or CALL from another program: the input is the commarea (or the USING parameters, by field). A LINK is
     * carried out inside the caller's task ({@code org.carddemo.sharedcore.online.Cics#link}, decision PS1R1).
     */
    public record Called() implements Stimulus {
    }
}
