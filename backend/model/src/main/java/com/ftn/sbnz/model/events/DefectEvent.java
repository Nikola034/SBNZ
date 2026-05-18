package com.ftn.sbnz.model.events;

import java.io.Serializable;
import java.util.Date;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

import com.ftn.sbnz.model.enums.DefectType;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("25h")
public class DefectEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date timestamp;
    private Long machineId;
    private DefectType type;

    public DefectEvent() {
        this.timestamp = new Date();
    }

    public DefectEvent(Long machineId, DefectType type) {
        this.timestamp = new Date();
        this.machineId = machineId;
        this.type = type;
    }

    public DefectEvent(Date ts, Long machineId, DefectType type) {
        this.timestamp = ts;
        this.machineId = machineId;
        this.type = type;
    }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public DefectType getType() { return type; }
    public void setType(DefectType type) { this.type = type; }
}
