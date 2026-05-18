package com.ftn.sbnz.model.facts;

import java.io.Serializable;
import java.util.Date;

public class ValueAggregated implements Serializable {

    private static final long serialVersionUID = 1L;

    private String paramName;
    private String resolution;
    private Date startTime;
    private Date endTime;
    private AggregateData aggregate;
    private Long machineId;

    public ValueAggregated() {}

    public ValueAggregated(String paramName, String resolution, Date startTime, Date endTime,
                           AggregateData aggregate, Long machineId) {
        this.paramName = paramName;
        this.resolution = resolution;
        this.startTime = startTime;
        this.endTime = endTime;
        this.aggregate = aggregate;
        this.machineId = machineId;
    }

    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }

    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }

    public AggregateData getAggregate() { return aggregate; }
    public void setAggregate(AggregateData aggregate) { this.aggregate = aggregate; }

    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }

    @Override
    public String toString() {
        return "ValueAggregated{" + paramName + "/" + resolution +
                " avg=" + (aggregate != null ? aggregate.getAverage() : "?") +
                " from=" + startTime + " to=" + endTime + "}";
    }
}
