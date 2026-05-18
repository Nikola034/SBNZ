package com.ftn.sbnz.model.events;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("1h")
public class GranulatLow extends ChainEvent {

    private static final long serialVersionUID = 1L;

    private double level;

    public GranulatLow() {}

    public GranulatLow(Long machineId, double level) {
        super(machineId);
        this.level = level;
    }

    public double getLevel() { return level; }
    public void setLevel(double level) { this.level = level; }
}
