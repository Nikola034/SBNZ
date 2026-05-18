package com.ftn.sbnz.model.events;

import java.io.Serializable;
import java.util.Date;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("1h")
public abstract class ChainEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date timestamp;
    private Long machineId;

    public ChainEvent() {
        this.timestamp = new Date();
    }

    public ChainEvent(Long machineId) {
        this.timestamp = new Date();
        this.machineId = machineId;
    }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{machineId=" + machineId + ", ts=" + timestamp + "}";
    }
}
