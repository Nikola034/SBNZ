package com.ftn.sbnz.service.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ftn.sbnz.model.events.DefectEvent;
import com.ftn.sbnz.model.events.ProductionEvent;
import com.ftn.sbnz.model.events.SensorReading;
import com.ftn.sbnz.model.facts.Action;
import com.ftn.sbnz.model.facts.ContextConfig;
import com.ftn.sbnz.model.facts.Machine;
import com.ftn.sbnz.model.facts.ProductContext;
import com.ftn.sbnz.service.dto.AdvanceTimeRequest;
import com.ftn.sbnz.service.dto.ContextRequest;
import com.ftn.sbnz.service.dto.DefectRequest;
import com.ftn.sbnz.service.dto.SensorReadingRequest;
import com.ftn.sbnz.service.services.ProductionSessionService;

@RestController
@RequestMapping("/api/production")
public class ProductionController {

    @Autowired
    private ProductionSessionService session;

    @GetMapping("/state")
    public Map<String, Object> getState() {
        Map<String, Object> out = new HashMap<>();
        out.put("activeContext", session.getActiveContext());
        out.put("contexts", session.getContexts());
        out.put("machines", session.getMachines());
        out.put("actions", session.getActions());
        out.put("now", session.now());
        return out;
    }

    @PostMapping("/context/activate")
    public ResponseEntity<List<Action>> activateContext(@RequestBody ContextRequest req) {
        ContextConfig cfg = req.getConfig();
        if (cfg == null) {
            cfg = presetConfig(req.getPreset() != null ? req.getPreset() : req.getName());
        }
        session.activateContext(req.getName(), cfg);
        return ResponseEntity.ok(session.getActions());
    }

    @PostMapping("/sensor")
    public Map<String, Object> insertSensor(@RequestBody SensorReadingRequest req) {
        SensorReading r = new SensorReading(req.getMachineId(), req.getParamName(),
                req.getValue(), req.getZona());
        int fired = session.insertSensorReading(r);
        Map<String, Object> out = new HashMap<>();
        out.put("rulesFired", fired);
        out.put("actions", session.getActions());
        return out;
    }

    @PostMapping("/defect")
    public Map<String, Object> insertDefect(@RequestBody DefectRequest req) {
        DefectEvent d = new DefectEvent(req.getMachineId(), req.getType());
        int fired = session.insertDefect(d);
        Map<String, Object> out = new HashMap<>();
        out.put("rulesFired", fired);
        out.put("actions", session.getActions());
        return out;
    }

    @PostMapping("/production-event")
    public Map<String, Object> insertProduction(@RequestBody DefectRequest req) {
        // Reuse machineId from DefectRequest body (samo machineId polje)
        ProductionEvent p = new ProductionEvent(req.getMachineId());
        int fired = session.insertProductionEvent(p);
        Map<String, Object> out = new HashMap<>();
        out.put("rulesFired", fired);
        out.put("actions", session.getActions());
        return out;
    }

    @PostMapping("/advance-time")
    public Map<String, Object> advanceTime(@RequestBody AdvanceTimeRequest req) {
        int fired = session.advancePseudoClock(req.getMinutes(), TimeUnit.MINUTES);
        Map<String, Object> out = new HashMap<>();
        out.put("rulesFired", fired);
        out.put("now", session.now());
        out.put("actions", session.getActions());
        return out;
    }

    @PostMapping("/reset")
    public Map<String, Object> reset() {
        session.reset();
        Map<String, Object> out = new HashMap<>();
        out.put("status", "ok");
        out.put("actions", session.getActions());
        return out;
    }

    @PostMapping("/clear-actions")
    public Map<String, Object> clearActions() {
        session.clearActions();
        Map<String, Object> out = new HashMap<>();
        out.put("status", "ok");
        return out;
    }

    @GetMapping("/machines")
    public List<Machine> machines() {
        return session.getMachines();
    }

    @GetMapping("/contexts")
    public List<ProductContext> contexts() {
        return session.getContexts();
    }

    private ContextConfig presetConfig(String preset) {
        if (preset == null) return ContextConfig.tregerKese();
        switch (preset) {
            case "DzakoviZaSmece": return ContextConfig.dzakoviZaSmece();
            case "TregerKese":     return ContextConfig.tregerKese();
            case "ObicniDzakovi":  return ContextConfig.obicniDzakovi();
            case "KeseZaZamrzivac":return ContextConfig.keseZaZamrzivac();
            case "Eco":            return ContextConfig.eco();
            case "Odrzavanje":     return ContextConfig.odrzavanje();
            default:               return ContextConfig.tregerKese();
        }
    }
}
