package com.ftn.sbnz.model.facts;

import java.io.Serializable;
import java.util.Date;

import com.ftn.sbnz.model.enums.ActionType;

public class Action implements Serializable {

    private static final long serialVersionUID = 1L;

    private ActionType type;
    private String message;
    private Date timestamp;
    private Long machineId;
    private int zona;

    public Action() {
        this.timestamp = new Date();
    }

    public Action(ActionType type, String message, Long machineId, int zona) {
        this.type = type;
        this.message = message;
        this.machineId = machineId;
        this.zona = zona;
        this.timestamp = new Date();
    }

    public ActionType getType() { return type; }
    public void setType(ActionType type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public int getZona() { return zona; }
    public void setZona(int zona) { this.zona = zona; }

    @Override
    public String toString() {
        return "[" + type + "] machine=" + machineId + " zona=" + zona + " msg=" + message;
    }
}
