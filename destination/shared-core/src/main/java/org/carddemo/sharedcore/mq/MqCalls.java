package org.carddemo.sharedcore.mq;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.carddemo.sharedcore.program.Reply;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * The MQ calls of a task started by a message: {@code CALL 'MQOPEN'}, {@code 'MQGET'}, {@code 'MQPUT'}, {@code 'MQPUT1'},
 * {@code 'MQCLOSE'}, for the three programs that make them (CODATE01, COACCT01, COPAUA0C: {@code issues/common.json};
 * {@code legacy/app/app-vsam-mq/cbl/COACCT01.cbl:233, 352, 479, 557}, {@code
 * legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:262, 400, 758, 956}), over the interaction contract of the
 * shared core (decision M64): the message got is the one that started the task ({@link Task.MessageArrived}), the
 * messages put are given back in the {@link Reply} ({@link #messages()}). No queue manager runs inside the task: the
 * queues, their wait and conversion belong to whoever delivers the messages (unit {@code online-queue-edges}, decision
 * I7). Their syncpoint belongs to the task's unit of work (decision QER1): each message got or put is handed to
 * {@link Task#unitOfWork()} as the call is made, with whether the program asked for it under syncpoint (MQGMO-SYNCPOINT,
 * MQPMO-SYNCPOINT; neither option set counts as under syncpoint, the default of MQ on z/OS); what is final, and when,
 * is the unit of work's to say. Written by the pathfinder CODATE01 (#10, decisions CD1, CD3, CD4) and moved here by
 * issue #108.
 *
 * <p>What a call answers when no test forces it:
 * <ul>
 *   <li>MQOPEN: OK, with a new handle for the queue named in MQOD-OBJECTNAME.</li>
 *   <li>MQGET on the queue of the message that started the task: that message, once (its body, and the descriptor it
 *       carries; a field it does not carry is left as CMQMDV leaves it), or MQRC-TRUNCATED-MSG-FAILED if it is longer
 *       than the buffer (the message stays); after it, or on another queue, or with no message (a trigger on an empty
 *       queue): MQRC-NO-MSG-AVAILABLE. One task, one message (CD3): whoever delivers starts one task per message.</li>
 *   <li>MQPUT: OK; the message (the first buffer-length characters of the buffer, on the queue of the handle without its
 *       trailing blanks, with the descriptor as it stands) joins {@link #messages()}. A handle never opened: MQCC-FAILED,
 *       MQRC-HOBJ-ERROR.</li>
 *   <li>MQPUT1: open, put one message, close, in one call: OK, the message joins {@link #messages()} on the queue named
 *       in MQOD-OBJECTNAME. No handle is left.</li>
 *   <li>MQCLOSE: OK, the handle becomes unusable. With no queue manager behind a handle there is nothing that can fail:
 *       closing a handle already closed answers OK too (IBM MQ would answer MQRC-HOBJ-ERROR; CD4).</li>
 * </ul>
 * A message the queue manager would give a new message id (MQMD-MSGID left at MQMI-NONE) keeps it: the id is assigned
 * by whoever delivers, as the rest of the queue's work.
 *
 * <p><b>How a test forces a call.</b> Every call is announced to {@link Task#responses()} in the two spellings the frozen
 * scenarios use: its verb on the queue ({@code MQOPEN} on {@code CARD.DEMO.ERROR}, as in CODATE01 and COACCT01; the
 * queue of the handle, or of MQOD for MQOPEN and MQPUT1), and {@code CALL} on the verb ({@code CALL} on {@code MQOPEN},
 * as in COPAUA0C). Both are asked at every call, so that the occurrences of each spelling count every call; if a test
 * forces both for the same call, the verb on the queue wins (it names more). A forced completion code {@code 0} is
 * performed, with its effects; any other is not, and a failed put is not a message put (decisions PC1, CD1). The reason
 * code a test forces is read under the name the program gives its reason parameter ({@code reasonField}), as a number or
 * as the name of an {@code MQRC-*} constant (issue #141); the fields of
 * the message descriptor ({@code MQMD-...}) a test gives are what the call leaves in the descriptor; other names of the
 * detail (the buffer, the data length, under the program's names) are left to the program ({@link Answer#detail()}).
 */
public final class MqCalls {

    /** What a call answered: completion code, reason code, and what a test forced besides (empty: nothing). */
    public record Answer(int compCode, int reason, Map<String, String> detail) {
    }

    /** MQOPEN and MQCLOSE: the answer and the object handle the call leaves. */
    public record Handled(Answer answer, int hobj) {
    }

    /** MQGET: the answer, the characters written at the start of the buffer ({@code null}: none), the data length. */
    public record Got(Answer answer, String data, int dataLength) {
    }

    private final Task task;
    private final String reasonField;
    private final Map<Integer, String> queues = new HashMap<>();
    private final Set<Integer> open = new HashSet<>();
    private final List<Reply.Message> put = new ArrayList<>();
    private int nextHandle = 1;
    private boolean messageGot;

    /**
     * @param reasonField the name the program gives the reason-code parameter of its calls ({@code MQ-REASON-CODE} in
     *                    CODATE01 and COACCT01, {@code WS-REASON} in COPAUA0C): the name under which a test forces it
     */
    public MqCalls(Task task, String reasonField) {
        this.task = task;
        this.reasonField = reasonField;
    }

    /** The messages put so far, in order. */
    public List<Reply.Message> messages() {
        return List.copyOf(put);
    }

    /** CALL 'MQOPEN' USING hconn, MQOD, options, hobj, compcode, reason. */
    public Handled mqopen(int hconn, Mqod od, int options) {
        String queue = od.objectName.stripTrailing();
        Optional<Responses.Forced> forced = forced("MQOPEN", queue);
        Answer a = answer(forced, MqConstants.MQCC_OK, MqConstants.MQRC_NONE);
        if (a.compCode() != MqConstants.MQCC_OK) {
            return new Handled(a, MqConstants.MQHO_UNUSABLE_HOBJ);
        }
        int hobj = nextHandle++;
        queues.put(hobj, queue);
        open.add(hobj);
        return new Handled(a, hobj);
    }

    /** CALL 'MQGET' USING hconn, hobj, MQMD, MQGMO, buffer-length, buffer, data-length, compcode, reason. */
    public Got mqget(int hconn, int hobj, Mqmd md, Mqgmo gmo, int bufferLength) {
        String queue = queues.getOrDefault(hobj, "");
        Optional<Responses.Forced> forced = forced("MQGET", queue);
        Task.MessageArrived m = task.stimulus() instanceof Task.MessageArrived x && x.body() != null && x.queue() != null
                && !messageGot && x.queue().stripTrailing().equals(queue) && open.contains(hobj) ? x : null;
        int cc = m == null ? MqConstants.MQCC_FAILED : m.body().length() > bufferLength ? MqConstants.MQCC_WARNING : MqConstants.MQCC_OK;
        int rc = m == null ? MqConstants.MQRC_NO_MSG_AVAILABLE : cc == MqConstants.MQCC_WARNING ? MqConstants.MQRC_TRUNCATED_MSG_FAILED
                : MqConstants.MQRC_NONE;
        Answer a = answer(forced, cc, rc);
        String data = null;
        int dataLength = 0;
        boolean performed = forced.isEmpty() ? m != null : a.compCode() == MqConstants.MQCC_OK;
        if (performed && m != null) {
            md.set(received(m.descriptor()));
            data = m.body().length() > bufferLength ? m.body().substring(0, bufferLength) : m.body();
            dataLength = m.body().length();
            messageGot = forced.isPresent() || cc == MqConstants.MQCC_OK;
            if (messageGot && task.unitOfWork() != null) {
                task.unitOfWork().got(m, underSyncpoint(gmo == null ? 0 : gmo.options, MqConstants.MQGMO_NO_SYNCPOINT));
            }
        }
        md.set(a.detail());
        return new Got(a, data, dataLength);
    }

    /** CALL 'MQPUT' USING hconn, hobj, MQMD, MQPMO, buffer-length, buffer, compcode, reason. */
    public Answer mqput(int hconn, int hobj, Mqmd md, Mqpmo pmo, int bufferLength, String buffer) {
        String queue = queues.get(hobj);
        Optional<Responses.Forced> forced = forced("MQPUT", queue == null ? "" : queue);
        Answer a = answer(forced, queue == null ? MqConstants.MQCC_FAILED : MqConstants.MQCC_OK,
                queue == null ? MqConstants.MQRC_HOBJ_ERROR : MqConstants.MQRC_NONE);
        if (a.compCode() == MqConstants.MQCC_OK && queue != null) {
            put(new Reply.Message(queue, buffer.substring(0, Math.min(bufferLength, buffer.length())), md.descriptor()), pmo);
        }
        md.set(a.detail());
        return a;
    }

    /**
     * CALL 'MQPUT1' USING hconn, MQOD, MQMD, MQPMO, buffer-length, buffer, compcode, reason
     * ({@code COPAUA0C.cbl:758-766}): open the queue named in MQOD-OBJECTNAME, put one message, close it, in one call.
     */
    public Answer mqput1(int hconn, Mqod od, Mqmd md, Mqpmo pmo, int bufferLength, String buffer) {
        String queue = od.objectName.stripTrailing();
        Optional<Responses.Forced> forced = forced("MQPUT1", queue);
        Answer a = answer(forced, MqConstants.MQCC_OK, MqConstants.MQRC_NONE);
        if (a.compCode() == MqConstants.MQCC_OK) {
            put(new Reply.Message(queue, buffer.substring(0, Math.min(bufferLength, buffer.length())), md.descriptor()), pmo);
        }
        md.set(a.detail());
        return a;
    }

    /** CALL 'MQCLOSE' USING hconn, hobj, options, compcode, reason. */
    public Handled mqclose(int hconn, int hobj, int options) {
        Optional<Responses.Forced> forced = forced("MQCLOSE", queues.getOrDefault(hobj, ""));
        Answer a = answer(forced, MqConstants.MQCC_OK, MqConstants.MQRC_NONE);
        if (a.compCode() != MqConstants.MQCC_OK) {
            return new Handled(a, hobj);
        }
        open.remove(hobj);
        return new Handled(a, MqConstants.MQHO_UNUSABLE_HOBJ);
    }

    /** A message put: given back in {@link #messages()}, and handed to the task's unit of work (QER1). */
    private void put(Reply.Message message, Mqpmo pmo) {
        put.add(message);
        if (task.unitOfWork() != null) {
            task.unitOfWork().put(message, underSyncpoint(pmo == null ? 0 : pmo.options, MqConstants.MQPMO_NO_SYNCPOINT));
        }
    }

    /**
     * Whether a get or put is under syncpoint: unless the program asked NO-SYNCPOINT. Neither SYNCPOINT nor NO-SYNCPOINT
     * set is under syncpoint, as MQ does on z/OS (IBM MQ reference, MQGMO and MQPMO options); the three programs set one
     * of the two every time ({@code CODATE01.cbl:296, 379}; {@code COPAUA0C.cbl:389, 753}).
     */
    private static boolean underSyncpoint(int options, int noSyncpoint) {
        return (options & noSyncpoint) == 0;
    }

    /**
     * Announces one call in both spellings and returns what a test forces for it: the verb on the queue first, else
     * {@code CALL} on the verb. Both are always asked, so that each spelling counts the occurrences of every call.
     */
    private Optional<Responses.Forced> forced(String verb, String queue) {
        Optional<Responses.Forced> onQueue = task.responses().at(verb, queue);
        Optional<Responses.Forced> onCall = task.responses().at("CALL", verb);
        return onQueue.isPresent() ? onQueue : onCall;
    }

    /** The descriptor of a message received: the fields it carries; the identity fields it does not carry, as CMQMDV leaves them. */
    private static Map<String, String> received(Map<String, String> descriptor) {
        Map<String, String> out = new HashMap<>();
        out.put(Mqmd.MQMD_MSGID, MqConstants.MQMI_NONE);
        out.put(Mqmd.MQMD_CORRELID, MqConstants.MQCI_NONE);
        out.put(Mqmd.MQMD_REPLYTOQ, "");
        out.putAll(descriptor);
        return out;
    }

    /** The answer of a call: the forced one if a test forces it, else what the call gives. */
    private Answer answer(Optional<Responses.Forced> forced, int cc, int rc) {
        if (forced.isEmpty()) {
            return new Answer(cc, rc, Map.of());
        }
        Responses.Forced f = forced.get();
        int fcc = compCode(f.response());
        String reason = f.detail().get(reasonField);
        int frc = reason != null ? reasonCode(reason) : fcc == MqConstants.MQCC_OK ? MqConstants.MQRC_NONE : rc;
        return new Answer(fcc, frc, f.detail());
    }

    /**
     * A reason code as a test gives it, under {@code reasonField}: a number ({@code 2033}, as the scenarios of CODATE01 and
     * COPAUA0C give it), or the name of an {@code MQRC-*} constant of {@link MqConstants} written as {@link #compCode}
     * reads {@code MQCC-*} ({@code MQRC-NO-MSG-AVAILABLE}, as the scenarios of COACCT01 give it, the name
     * {@code legacy/app/app-vsam-mq/cbl/COACCT01.cbl:377} tests). Anything else is refused with a message that names the
     * field and the value.
     */
    private int reasonCode(String reason) {
        String r = reason.strip().toUpperCase(Locale.ROOT).replace('_', '-');
        switch (r) {
            case "MQRC-NONE":
                return MqConstants.MQRC_NONE;
            case "MQRC-HOBJ-ERROR":
                return MqConstants.MQRC_HOBJ_ERROR;
            case "MQRC-NO-MSG-AVAILABLE":
                return MqConstants.MQRC_NO_MSG_AVAILABLE;
            case "MQRC-TRUNCATED-MSG-FAILED":
                return MqConstants.MQRC_TRUNCATED_MSG_FAILED;
            default:
                try {
                    return Integer.parseInt(r.replaceFirst("^\\+", ""));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("forced reason code " + reasonField + " = \"" + reason
                            + "\": neither a number nor an MQRC name known to MqConstants (MQRC-NONE, MQRC-HOBJ-ERROR,"
                            + " MQRC-NO-MSG-AVAILABLE, MQRC-TRUNCATED-MSG-FAILED)", e);
                }
        }
    }

    /** A completion code as a test gives it: a number, or MQCC-OK, MQCC-WARNING, MQCC-FAILED. */
    private static int compCode(String response) {
        String r = response.strip().toUpperCase(Locale.ROOT).replace('_', '-');
        return switch (r) {
            case "MQCC-OK" -> MqConstants.MQCC_OK;
            case "MQCC-WARNING" -> MqConstants.MQCC_WARNING;
            case "MQCC-FAILED" -> MqConstants.MQCC_FAILED;
            default -> Integer.parseInt(r.replaceFirst("^\\+", ""));
        };
    }
}
