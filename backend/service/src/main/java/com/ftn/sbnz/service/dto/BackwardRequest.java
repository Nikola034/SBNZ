package com.ftn.sbnz.service.dto;

public class BackwardRequest {
    private String paramName = "temp_extruder_zona1";
    private double threshold = 220.0;
    private int anomalyOffsetMinutes = 925;

    public String getParamName() { return paramName; }
    public void setParamName(String paramName) { this.paramName = paramName; }

    public double getThreshold() { return threshold; }
    public void setThreshold(double threshold) { this.threshold = threshold; }

    public int getAnomalyOffsetMinutes() { return anomalyOffsetMinutes; }
    public void setAnomalyOffsetMinutes(int anomalyOffsetMinutes) {
        this.anomalyOffsetMinutes = anomalyOffsetMinutes;
    }
}
