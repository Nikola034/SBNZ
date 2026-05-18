package com.ftn.sbnz.service.dto;

import java.util.List;

import com.ftn.sbnz.model.templates.ProductTemplateModel;
import com.ftn.sbnz.service.dto.SensorReadingRequest;

public class TemplateApplyRequest {
    private List<ProductTemplateModel> rows;
    private List<SensorReadingRequest> readings;

    public List<ProductTemplateModel> getRows() { return rows; }
    public void setRows(List<ProductTemplateModel> rows) { this.rows = rows; }

    public List<SensorReadingRequest> getReadings() { return readings; }
    public void setReadings(List<SensorReadingRequest> readings) { this.readings = readings; }
}
