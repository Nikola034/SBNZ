package com.ftn.sbnz.service.dto;

import com.ftn.sbnz.model.facts.ContextConfig;

public class ContextRequest {
    private String name;
    private String preset;
    private ContextConfig config;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPreset() { return preset; }
    public void setPreset(String preset) { this.preset = preset; }

    public ContextConfig getConfig() { return config; }
    public void setConfig(ContextConfig config) { this.config = config; }
}
