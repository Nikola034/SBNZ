package com.ftn.sbnz.service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ftn.sbnz.service.dto.BackwardRequest;
import com.ftn.sbnz.service.services.BackwardChainingService;
import com.ftn.sbnz.service.services.BackwardChainingService.BackwardResult;

@RestController
@RequestMapping("/api/backward")
public class BackwardController {

    @Autowired
    private BackwardChainingService backwardService;

    @PostMapping("/find-anomaly")
    public BackwardResult findAnomaly(@RequestBody BackwardRequest req) {
        return backwardService.findAnomalyPeriod(
                req.getParamName(),
                req.getThreshold(),
                req.getAnomalyOffsetMinutes());
    }
}
