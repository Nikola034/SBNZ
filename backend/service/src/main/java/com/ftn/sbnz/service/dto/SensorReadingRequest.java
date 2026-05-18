package com.ftn.sbnz.service.dto;

public class SensorReadingRequest {
    private Long machineId;
    private String paramName;
    private double value;
    private int zona;

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public int getZona() { return zona; }
    public void setZona(int zona) { this.zona = zona; }
}
