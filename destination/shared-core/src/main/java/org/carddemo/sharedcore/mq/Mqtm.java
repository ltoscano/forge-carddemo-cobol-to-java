package org.carddemo.sharedcore.mq;

import java.util.Optional;
import org.carddemo.sharedcore.codec.Text;
import org.carddemo.sharedcore.online.Cics;
import org.carddemo.sharedcore.online.Dfhresp;
import org.carddemo.sharedcore.program.Responses;
import org.carddemo.sharedcore.program.Task;

/**
 * MQTM, the trigger message ({@code COPY CMQTML}: {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:89-90},
 * {@code COACCT01.cbl:89-90}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:163-164}), and the
 * {@code EXEC CICS RETRIEVE INTO(MQTM)} by which a program started by the trigger monitor gets it
 * ({@code CODATE01.cbl:140-144}, {@code COACCT01.cbl:191-195} with RESP and RESP2, {@code COPAUA0C.cbl:233-236} with
 * NOHANDLE). The fields the programs read: MQTM-QNAME (all three) and MQTM-TRIGGERDATA ({@code COPAUA0C.cbl:239}).
 *
 * <p>In the destination a queue-started task receives the message itself ({@link Task.MessageArrived}, decision M64), so
 * the trigger message it retrieves names the queue of that message; the trigger data (the user data of the process
 * definition, which is not under {@code legacy/}) stays blank unless a test gives it.
 */
public final class Mqtm {

    /** MQTM-QNAME PIC X(48): the queue whose trigger started the task. */
    public String qName = Text.spaces(48);
    /** MQTM-TRIGGERDATA PIC X(64): the trigger data of the process definition. */
    public String triggerData = Text.spaces(64);

    /**
     * What RETRIEVE answered: the EIBRESP (the program moves it to its RESP field, or tests EIBRESP after NOHANDLE), and
     * the forced answer of a test if any, whose detail carries RESP2 under the name the program gives it
     * ({@code RESP2}, {@code WS-CICS-RESP2-CD}).
     */
    public record Retrieved(int resp, Optional<Responses.Forced> forced) {
    }

    /**
     * EXEC CICS RETRIEVE INTO(MQTM), announced as {@code RETRIEVE} on {@code MQTM}. A task started by a message
     * retrieves the trigger of its queue: NORMAL, MQTM-QNAME set. A task started otherwise was not started with data:
     * INVREQ (IBM CICS reference as recalled, not verified by execution). A forced NORMAL is performed, then the
     * {@code MQTM-QNAME} and {@code MQTM-TRIGGERDATA} the test gives, if any, replace the ones retrieved; any other forced
     * answer leaves the area as it was.
     */
    public Retrieved retrieve(Task task) {
        Optional<Responses.Forced> forced = task.responses().at("RETRIEVE", "MQTM");
        int resp = forced.map(Cics::resp).orElse(task.stimulus() instanceof Task.MessageArrived ? Dfhresp.NORMAL : Dfhresp.INVREQ);
        if (resp == Dfhresp.NORMAL) {
            if (task.stimulus() instanceof Task.MessageArrived m && m.queue() != null) {
                qName = Text.move(m.queue(), 48);
            }
            String name = forced.map(f -> f.detail().get("MQTM-QNAME")).orElse(null);
            if (name != null) {
                qName = Text.move(name, 48);
            }
            String data = forced.map(f -> f.detail().get("MQTM-TRIGGERDATA")).orElse(null);
            if (data != null) {
                triggerData = Text.move(data, 64);
            }
        }
        return new Retrieved(resp, forced);
    }
}
