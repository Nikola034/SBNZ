package com.ftn.sbnz.model.templates;

import java.io.Serializable;

public class ProductTemplateModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private String contextName;
    private double minTemp;
    private double maxTemp;
    private double minDebljina;
    private double maxDebljina;
    private double bojaPct;
    private String aditivTip;
    private double aditivPct;

    public ProductTemplateModel() {}

    public ProductTemplateModel(String contextName, double minTemp, double maxTemp,
                                double minDebljina, double maxDebljina,
                                double bojaPct, String aditivTip, double aditivPct) {
        this.contextName = contextName;
        this.minTemp = minTemp;
        this.maxTemp = maxTemp;
        this.minDebljina = minDebljina;
        this.maxDebljina = maxDebljina;
        this.bojaPct = bojaPct;
        this.aditivTip = aditivTip;
        this.aditivPct = aditivPct;
    }

    public String getContextName() { return contextName; }
    public void setContextName(String contextName) { this.contextName = contextName; }

    public double getMinTemp() { return minTemp; }
    public void setMinTemp(double minTemp) { this.minTemp = minTemp; }

    public double getMaxTemp() { return maxTemp; }
    public void setMaxTemp(double maxTemp) { this.maxTemp = maxTemp; }

    public double getMinDebljina() { return minDebljina; }
    public void setMinDebljina(double minDebljina) { this.minDebljina = minDebljina; }

    public double getMaxDebljina() { return maxDebljina; }
    public void setMaxDebljina(double maxDebljina) { this.maxDebljina = maxDebljina; }

    public double getBojaPct() { return bojaPct; }
    public void setBojaPct(double bojaPct) { this.bojaPct = bojaPct; }

    public String getAditivTip() { return aditivTip; }
    public void setAditivTip(String aditivTip) { this.aditivTip = aditivTip; }

    public double getAditivPct() { return aditivPct; }
    public void setAditivPct(double aditivPct) { this.aditivPct = aditivPct; }
}
