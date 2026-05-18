package com.ftn.sbnz.model.events;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("24h")
public class MaintenanceDue extends ChainEvent {

    private static final long serialVersionUID = 1L;

    public MaintenanceDue() {}
    public MaintenanceDue(Long machineId) { super(machineId); }
}
