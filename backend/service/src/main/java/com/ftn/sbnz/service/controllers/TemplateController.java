package com.ftn.sbnz.service.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ftn.sbnz.model.events.SensorReading;
import com.ftn.sbnz.model.facts.Action;
import com.ftn.sbnz.model.templates.ProductTemplateModel;
import com.ftn.sbnz.service.dto.SensorReadingRequest;
import com.ftn.sbnz.service.dto.TemplateApplyRequest;
import com.ftn.sbnz.service.services.TemplateRuleService;

@RestController
@RequestMapping("/api/templates")
public class TemplateController {

    @Autowired
    private TemplateRuleService templateService;

    @PostMapping("/preview-drl")
    public Map<String, Object> previewDrl(@RequestBody List<ProductTemplateModel> rows) {
        String drl = templateService.generateDrl(rows);
        Map<String, Object> out = new HashMap<>();
        out.put("drl", drl);
        return out;
    }

    @PostMapping("/apply")
    public Map<String, Object> apply(@RequestBody TemplateApplyRequest req) {
        List<SensorReading> readings = new ArrayList<>();
        if (req.getReadings() != null) {
            for (SensorReadingRequest r : req.getReadings()) {
                readings.add(new SensorReading(r.getMachineId(), r.getParamName(),
                        r.getValue(), r.getZona()));
            }
        }
        List<Action> actions = templateService.applyTemplateAndDemo(req.getRows(), readings);
        Map<String, Object> out = new HashMap<>();
        out.put("actions", actions);
        out.put("drl", templateService.getLastGeneratedDrl());
        return out;
    }

    @GetMapping("/saved")
    public Map<String, List<ProductTemplateModel>> saved() {
        return templateService.getSavedTemplates();
    }

    @PostMapping("/save/{name}")
    public List<ProductTemplateModel> save(@org.springframework.web.bind.annotation.PathVariable("name") String name,
                                            @RequestBody List<ProductTemplateModel> rows) {
        return templateService.saveTemplate(name, rows);
    }
}
