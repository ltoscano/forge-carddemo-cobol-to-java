package org.carddemo.sharedcore.mq;

import org.carddemo.sharedcore.codec.Text;

/**
 * MQOD, the object descriptor ({@code COPY CMQODV}: {@code legacy/app/app-vsam-mq/cbl/CODATE01.cbl:82-83},
 * {@code COACCT01.cbl:82-83}, {@code legacy/app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl:148-155}, twice there):
 * the fields the programs set before MQOPEN or MQPUT1. CODATE01 and COACCT01 set OBJECTQMGRNAME and OBJECTNAME
 * ({@code CODATE01.cbl:174-175}); COPAUA0C sets OBJECTTYPE and OBJECTNAME ({@code COPAUA0C.cbl:257-258, 741-742}). The
 * other fields (dynamic queue name, alternate user id, ...) keep the defaults of CMQODV and are read by none of them.
 * Initial values: those of MQOD in the IBM MQ reference (object type MQOT-Q, names blank).
 */
public final class Mqod {

    /** MQOD-OBJECTTYPE PIC S9(9) BINARY, VALUE MQOT-Q. */
    public int objectType = MqConstants.MQOT_Q;
    /** MQOD-OBJECTNAME PIC X(48), VALUE SPACES. */
    public String objectName = Text.spaces(48);
    /** MQOD-OBJECTQMGRNAME PIC X(48), VALUE SPACES. */
    public String objectQMgrName = Text.spaces(48);
}
