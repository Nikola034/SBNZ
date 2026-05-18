package com.ftn.sbnz.model.facts;

import java.io.Serializable;

public class ContextConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private double minTempExtruderZona;
    private double maxTempExtruderZona;

    private double minDebljinaFolije;
    private double maxDebljinaFolije;

    private double minTempZavarivanja;
    private double maxTempZavarivanja;

    private double minBrzinaKonfekcije;
    private double maxBrzinaKonfekcije;

    private double minNivoGranulat;

    private double minBojaPct;
    private double maxBojaPct;

    private String aditivTip;
    private double minAditivPct;
    private double maxAditivPct;

    private double maxRadniSatiServis;
    private double maxVibracije;
    private double maxTempLezajeva;

    private double maxSkartProcenat;

    public ContextConfig() {}

    public double getMinTempExtruderZona() { return minTempExtruderZona; }
    public void setMinTempExtruderZona(double v) { this.minTempExtruderZona = v; }

    public double getMaxTempExtruderZona() { return maxTempExtruderZona; }
    public void setMaxTempExtruderZona(double v) { this.maxTempExtruderZona = v; }

    public double getMinDebljinaFolije() { return minDebljinaFolije; }
    public void setMinDebljinaFolije(double v) { this.minDebljinaFolije = v; }

    public double getMaxDebljinaFolije() { return maxDebljinaFolije; }
    public void setMaxDebljinaFolije(double v) { this.maxDebljinaFolije = v; }

    public double getMinTempZavarivanja() { return minTempZavarivanja; }
    public void setMinTempZavarivanja(double v) { this.minTempZavarivanja = v; }

    public double getMaxTempZavarivanja() { return maxTempZavarivanja; }
    public void setMaxTempZavarivanja(double v) { this.maxTempZavarivanja = v; }

    public double getMinBrzinaKonfekcije() { return minBrzinaKonfekcije; }
    public void setMinBrzinaKonfekcije(double v) { this.minBrzinaKonfekcije = v; }

    public double getMaxBrzinaKonfekcije() { return maxBrzinaKonfekcije; }
    public void setMaxBrzinaKonfekcije(double v) { this.maxBrzinaKonfekcije = v; }

    public double getMinNivoGranulat() { return minNivoGranulat; }
    public void setMinNivoGranulat(double v) { this.minNivoGranulat = v; }

    public double getMinBojaPct() { return minBojaPct; }
    public void setMinBojaPct(double v) { this.minBojaPct = v; }

    public double getMaxBojaPct() { return maxBojaPct; }
    public void setMaxBojaPct(double v) { this.maxBojaPct = v; }

    public String getAditivTip() { return aditivTip; }
    public void setAditivTip(String v) { this.aditivTip = v; }

    public double getMinAditivPct() { return minAditivPct; }
    public void setMinAditivPct(double v) { this.minAditivPct = v; }

    public double getMaxAditivPct() { return maxAditivPct; }
    public void setMaxAditivPct(double v) { this.maxAditivPct = v; }

    public double getMaxRadniSatiServis() { return maxRadniSatiServis; }
    public void setMaxRadniSatiServis(double v) { this.maxRadniSatiServis = v; }

    public double getMaxVibracije() { return maxVibracije; }
    public void setMaxVibracije(double v) { this.maxVibracije = v; }

    public double getMaxTempLezajeva() { return maxTempLezajeva; }
    public void setMaxTempLezajeva(double v) { this.maxTempLezajeva = v; }

    public double getMaxSkartProcenat() { return maxSkartProcenat; }
    public void setMaxSkartProcenat(double v) { this.maxSkartProcenat = v; }

    public static ContextConfig dzakoviZaSmece() {
        ContextConfig c = new ContextConfig();
        c.setMinTempExtruderZona(180);
        c.setMaxTempExtruderZona(220);
        c.setMinDebljinaFolije(40);
        c.setMaxDebljinaFolije(60);
        c.setMinTempZavarivanja(140);
        c.setMaxTempZavarivanja(170);
        c.setMinBrzinaKonfekcije(60);
        c.setMaxBrzinaKonfekcije(120);
        c.setMinNivoGranulat(20);
        c.setMinBojaPct(2);
        c.setMaxBojaPct(5);
        c.setAditivTip("none");
        c.setMinAditivPct(0);
        c.setMaxAditivPct(0);
        c.setMaxRadniSatiServis(500);
        c.setMaxVibracije(4.0);
        c.setMaxTempLezajeva(80);
        c.setMaxSkartProcenat(3.0);
        return c;
    }

    public static ContextConfig tregerKese() {
        ContextConfig c = new ContextConfig();
        c.setMinTempExtruderZona(170);
        c.setMaxTempExtruderZona(200);
        c.setMinDebljinaFolije(8);
        c.setMaxDebljinaFolije(15);
        c.setMinTempZavarivanja(130);
        c.setMaxTempZavarivanja(155);
        c.setMinBrzinaKonfekcije(150);
        c.setMaxBrzinaKonfekcije(220);
        c.setMinNivoGranulat(15);
        c.setMinBojaPct(0);
        c.setMaxBojaPct(3);
        c.setAditivTip("anti-slip");
        c.setMinAditivPct(0.5);
        c.setMaxAditivPct(2);
        c.setMaxRadniSatiServis(400);
        c.setMaxVibracije(3.5);
        c.setMaxTempLezajeva(75);
        c.setMaxSkartProcenat(2.0);
        return c;
    }

    public static ContextConfig obicniDzakovi() {
        ContextConfig c = new ContextConfig();
        c.setMinTempExtruderZona(175);
        c.setMaxTempExtruderZona(210);
        c.setMinDebljinaFolije(20);
        c.setMaxDebljinaFolije(40);
        c.setMinTempZavarivanja(135);
        c.setMaxTempZavarivanja(165);
        c.setMinBrzinaKonfekcije(80);
        c.setMaxBrzinaKonfekcije(150);
        c.setMinNivoGranulat(20);
        c.setMinBojaPct(0);
        c.setMaxBojaPct(4);
        c.setAditivTip("none");
        c.setMinAditivPct(0);
        c.setMaxAditivPct(0);
        c.setMaxRadniSatiServis(450);
        c.setMaxVibracije(4.0);
        c.setMaxTempLezajeva(78);
        c.setMaxSkartProcenat(2.5);
        return c;
    }

    public static ContextConfig keseZaZamrzivac() {
        ContextConfig c = new ContextConfig();
        c.setMinTempExtruderZona(160);
        c.setMaxTempExtruderZona(190);
        c.setMinDebljinaFolije(15);
        c.setMaxDebljinaFolije(25);
        c.setMinTempZavarivanja(125);
        c.setMaxTempZavarivanja(150);
        c.setMinBrzinaKonfekcije(100);
        c.setMaxBrzinaKonfekcije(180);
        c.setMinNivoGranulat(18);
        c.setMinBojaPct(0);
        c.setMaxBojaPct(2);
        c.setAditivTip("anti-fog");
        c.setMinAditivPct(0.5);
        c.setMaxAditivPct(1.5);
        c.setMaxRadniSatiServis(450);
        c.setMaxVibracije(3.5);
        c.setMaxTempLezajeva(75);
        c.setMaxSkartProcenat(2.0);
        return c;
    }

    public static ContextConfig eco() {
        ContextConfig c = obicniDzakovi();
        c.setMinTempExtruderZona(c.getMinTempExtruderZona() - 10);
        c.setMaxTempExtruderZona(c.getMaxTempExtruderZona() - 10);
        c.setMaxBrzinaKonfekcije(c.getMaxBrzinaKonfekcije() * 0.85);
        c.setMaxSkartProcenat(c.getMaxSkartProcenat() + 0.5);
        return c;
    }

    public static ContextConfig odrzavanje() {
        ContextConfig c = new ContextConfig();
        c.setMinTempExtruderZona(0);
        c.setMaxTempExtruderZona(50);
        c.setMinDebljinaFolije(0);
        c.setMaxDebljinaFolije(1000);
        c.setMinTempZavarivanja(0);
        c.setMaxTempZavarivanja(50);
        c.setMinBrzinaKonfekcije(0);
        c.setMaxBrzinaKonfekcije(10);
        c.setMinNivoGranulat(0);
        c.setMaxRadniSatiServis(Double.MAX_VALUE);
        c.setMaxVibracije(2.0);
        c.setMaxTempLezajeva(60);
        c.setMaxSkartProcenat(100.0);
        return c;
    }
}
