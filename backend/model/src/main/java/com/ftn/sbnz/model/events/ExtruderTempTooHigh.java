package com.ftn.sbnz.model.events;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("1h")
public class ExtruderTempTooHigh extends ChainEvent {

    private static final long serialVersionUID = 1L;

    private int zona;

    public ExtruderTempTooHigh() {}

    public ExtruderTempTooHigh(Long machineId, int zona) {
        super(machineId);
        this.zona = zona;
    }

    public int getZona() { return zona; }
    public void setZona(int zona) { this.zona = zona; }
}
