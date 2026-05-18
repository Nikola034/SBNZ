package com.ftn.sbnz.service.dto;

import com.ftn.sbnz.model.enums.DefectType;

public class DefectRequest {
    private Long machineId;
    private DefectType type;

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public DefectType getType() { return type; }
    public void setType(DefectType type) { this.type = type; }
}
