package com.ftn.sbnz.model.events;

import java.io.Serializable;
import java.util.Date;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("25h")
public class SensorReading implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date timestamp;
    private Long machineId;
    private String paramName;
    private double value;
    private int zona;

    public SensorReading() {
        this.timestamp = new Date();
    }

    public SensorReading(Long machineId, String paramName, double value, int zona) {
        this.timestamp = new Date();
        this.machineId = machineId;
        this.paramName = paramName;
        this.value = value;
        this.zona = zona;
    }

    public SensorReading(Date ts, Long machineId, String paramName, double value, int zona) {
        this.timestamp = ts;
        this.machineId = machineId;
        this.paramName = paramName;
        this.value = value;
        this.zona = zona;
    }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public int getZona() { return zona; }
    public void setZona(int zona) { this.zona = zona; }
}
