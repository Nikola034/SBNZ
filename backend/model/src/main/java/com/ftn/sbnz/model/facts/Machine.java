package com.ftn.sbnz.model.facts;

import java.io.Serializable;

import com.ftn.sbnz.model.enums.MachineStatus;
import com.ftn.sbnz.model.enums.MachineType;

public class Machine implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private MachineType type;
    private MachineStatus status;
    private double radnaSati;
    private boolean confectionMachine;
    private Long extruderId;

    public Machine() {}

    public Machine(Long id, String name, MachineType type, MachineStatus status,
                   double radnaSati, boolean confectionMachine, Long extruderId) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.status = status;
        this.radnaSati = radnaSati;
        this.confectionMachine = confectionMachine;
        this.extruderId = extruderId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public MachineType getType() { return type; }
    public void setType(MachineType type) { this.type = type; }

    public MachineStatus getStatus() { return status; }
    public void setStatus(MachineStatus status) { this.status = status; }

    public double getRadnaSati() { return radnaSati; }
    public void setRadnaSati(double radnaSati) { this.radnaSati = radnaSati; }

    public boolean isConfectionMachine() { return confectionMachine; }
    public void setConfectionMachine(boolean confectionMachine) { this.confectionMachine = confectionMachine; }

    public Long getExtruderId() { return extruderId; }
    public void setExtruderId(Long extruderId) { this.extruderId = extruderId; }
}
