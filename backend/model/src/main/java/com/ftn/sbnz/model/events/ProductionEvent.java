package com.ftn.sbnz.model.events;

import java.io.Serializable;
import java.util.Date;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("25h")
public class ProductionEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date timestamp;
    private Long machineId;

    public ProductionEvent() {
        this.timestamp = new Date();
    }

    public ProductionEvent(Long machineId) {
        this.timestamp = new Date();
        this.machineId = machineId;
    }

    public ProductionEvent(Date ts, Long machineId) {
        this.timestamp = ts;
        this.machineId = machineId;
    }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
}
