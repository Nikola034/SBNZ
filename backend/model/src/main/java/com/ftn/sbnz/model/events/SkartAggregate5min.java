package com.ftn.sbnz.model.events;

import java.io.Serializable;
import java.util.Date;

import org.kie.api.definition.type.Expires;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

@Role(Role.Type.EVENT)
@Timestamp("timestamp")
@Expires("1h")
public class SkartAggregate5min implements Serializable {

    private static final long serialVersionUID = 1L;

    private Date timestamp;
    private Long machineId;
    private double procenat;
    private long defectCount;
    private long totalCount;

    public SkartAggregate5min() {
        this.timestamp = new Date();
    }

    public SkartAggregate5min(Long machineId, double procenat, long defectCount, long totalCount) {
        this.timestamp = new Date();
        this.machineId = machineId;
        this.procenat = procenat;
        this.defectCount = defectCount;
        this.totalCount = totalCount;
    }

    public SkartAggregate5min(Date ts, Long machineId, double procenat, long defectCount, long totalCount) {
        this.timestamp = ts;
        this.machineId = machineId;
        this.procenat = procenat;
        this.defectCount = defectCount;
        this.totalCount = totalCount;
    }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    public double getProcenat() { return procenat; }
    public void setProcenat(double procenat) { this.procenat = procenat; }

    public long getDefectCount() { return defectCount; }
    public void setDefectCount(long defectCount) { this.defectCount = defectCount; }

    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long totalCount) { this.totalCount = totalCount; }
}
