package com.ftn.sbnz.model.events;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("1h")
public class ExcessiveVibration extends ChainEvent {

    private static final long serialVersionUID = 1L;

    public ExcessiveVibration() {}
    public ExcessiveVibration(Long machineId) { super(machineId); }
}
