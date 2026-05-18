package com.ftn.sbnz.model.facts;

import java.io.Serializable;

public class ProductContext implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private boolean active;
    private ContextConfig config;

    public ProductContext() {}

    public ProductContext(String name, boolean active, ContextConfig config) {
        this.name = name;
        this.active = active;
        this.config = config;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public ContextConfig getConfig() { return config; }
    public void setConfig(ContextConfig config) { this.config = config; }
}
