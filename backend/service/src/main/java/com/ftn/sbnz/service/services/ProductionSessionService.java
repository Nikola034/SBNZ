package com.ftn.sbnz.service.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.FactHandle;
import org.kie.api.time.SessionPseudoClock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ftn.sbnz.model.enums.MachineStatus;
import com.ftn.sbnz.model.enums.MachineType;
import com.ftn.sbnz.model.events.ChainEvent;
import com.ftn.sbnz.model.events.DefectEvent;
import com.ftn.sbnz.model.events.ProductionEvent;
import com.ftn.sbnz.model.events.SensorReading;
import com.ftn.sbnz.model.events.SkartAggregate5min;
import com.ftn.sbnz.model.facts.Action;
import com.ftn.sbnz.model.facts.ContextConfig;
import com.ftn.sbnz.model.facts.Machine;
import com.ftn.sbnz.model.facts.ProductContext;

/**
 * Drzi jednu dugozivucu KieSession (pseudo-clock) i izlaze API za:
 *  - aktivaciju konteksta proizvodnje
 *  - registrovanje masina
 *  - ubacivanje senzorskih ocitanja, defekata, proizvedenih komada
 *  - vracanje liste izvrsenih akcija (Action fact-ova) iz radne memorije
 */
@Service
public class ProductionSessionService {

    private final KieContainer kieContainer;

    private KieSession kieSession;
    private final Map<String, ProductContext> contextHandles = new HashMap<>();
    private final Map<String, FactHandle> contextFactHandles = new HashMap<>();
    private final Map<Long, FactHandle> machineFactHandles = new HashMap<>();

    @Autowired
    public ProductionSessionService(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    @PostConstruct
    public synchronized void init() {
        // pseudo-clock kao default u kmodule.xml
        kieSession = kieContainer.newKieSession("mainKsession");
        seedDefaults();
        kieSession.fireAllRules();
    }

    public synchronized void reset() {
        if (kieSession != null) {
            kieSession.dispose();
        }
        contextHandles.clear();
        contextFactHandles.clear();
        machineFactHandles.clear();
        kieSession = kieContainer.newKieSession("mainKsession");
        seedDefaults();
        kieSession.fireAllRules();
    }

    private void seedDefaults() {
        registerMachineInternal(new Machine(1L, "Ekstruder #1", MachineType.EXTRUDER, MachineStatus.ON, 200, false, null));
        registerMachineInternal(new Machine(2L, "Ekstruder #2", MachineType.EXTRUDER, MachineStatus.ON, 320, false, null));
        registerMachineInternal(new Machine(10L, "Rolovanje dzakova", MachineType.ROLOVANJE_DZAKOVA_ZA_SMECE, MachineStatus.ON, 180, true, 1L));
        registerMachineInternal(new Machine(20L, "Treger kese A", MachineType.TREGER_KESE, MachineStatus.ON, 220, true, 1L));
        registerMachineInternal(new Machine(21L, "Treger kese B", MachineType.TREGER_KESE, MachineStatus.ON, 260, true, 2L));
        registerMachineInternal(new Machine(30L, "Obicni dzakovi", MachineType.OBICNI_DZAKOVI, MachineStatus.ON, 150, true, 2L));
        registerMachineInternal(new Machine(40L, "Kese za zamrzivac", MachineType.KESE_ZA_ZAMRZIVAC, MachineStatus.ON, 90, true, 1L));

        // Default kontekst: Treger kese (anti-slip, tanja folija)
        ProductContext c = new ProductContext("TregerKese", true, ContextConfig.tregerKese());
        contextHandles.put(c.getName(), c);
        contextFactHandles.put(c.getName(), kieSession.insert(c));
    }

    public synchronized void activateContext(String name, ContextConfig config) {
        // Deaktiviraj sve trenutno aktivne kontekste
        for (ProductContext existing : contextHandles.values()) {
            if (existing.isActive()) {
                existing.setActive(false);
                FactHandle fh = contextFactHandles.get(existing.getName());
                if (fh != null) kieSession.update(fh, existing);
            }
        }
        ProductContext ctx = contextHandles.get(name);
        if (ctx == null) {
            ctx = new ProductContext(name, true, config);
            contextHandles.put(name, ctx);
            contextFactHandles.put(name, kieSession.insert(ctx));
        } else {
            ctx.setActive(true);
            if (config != null) ctx.setConfig(config);
            FactHandle fh = contextFactHandles.get(name);
            kieSession.update(fh, ctx);
        }
        kieSession.fireAllRules();
    }

    public synchronized List<ProductContext> getContexts() {
        return new ArrayList<>(contextHandles.values());
    }

    public synchronized ProductContext getActiveContext() {
        return contextHandles.values().stream()
                .filter(ProductContext::isActive)
                .findFirst().orElse(null);
    }

    public synchronized List<Machine> getMachines() {
        List<Machine> out = new ArrayList<>();
        for (FactHandle fh : machineFactHandles.values()) {
            Object o = kieSession.getObject(fh);
            if (o instanceof Machine) out.add((Machine) o);
        }
        return out;
    }

    private void registerMachineInternal(Machine m) {
        machineFactHandles.put(m.getId(), kieSession.insert(m));
    }

    public synchronized void registerMachine(Machine m) {
        FactHandle existing = machineFactHandles.get(m.getId());
        if (existing != null) kieSession.delete(existing);
        machineFactHandles.put(m.getId(), kieSession.insert(m));
        kieSession.fireAllRules();
    }

    public synchronized int insertSensorReading(SensorReading r) {
        r.setTimestamp(now());
        kieSession.insert(r);
        return (int) kieSession.fireAllRules();
    }

    public synchronized int insertDefect(DefectEvent d) {
        d.setTimestamp(now());
        kieSession.insert(d);
        return (int) kieSession.fireAllRules();
    }

    public synchronized int insertProductionEvent(ProductionEvent p) {
        p.setTimestamp(now());
        kieSession.insert(p);
        return (int) kieSession.fireAllRules();
    }

    public synchronized int advancePseudoClock(long amount, TimeUnit unit) {
        SessionPseudoClock clock = kieSession.getSessionClock();
        clock.advanceTime(amount, unit);
        return (int) kieSession.fireAllRules();
    }

    public synchronized Date now() {
        SessionPseudoClock clock = kieSession.getSessionClock();
        return new Date(clock.getCurrentTime());
    }

    public synchronized List<Action> getActions() {
        List<Action> out = new ArrayList<>();
        for (Object o : kieSession.getObjects(o -> o instanceof Action)) {
            out.add((Action) o);
        }
        out.sort((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()));
        return out;
    }

    /**
     * "Soft reset" radne memorije: brise sve Action-e, sve ChainEvent markere
     * (ExtruderTempTooHigh, GranulatLow, ...) i sva senzorska/defekt/produkciona ocitanja
     * iz prethodnih scenarija. Ostavlja Machine i ProductContext fact-ove netaknute.
     *
     * Ovo je potrebno jer pravila koriste 'not (ExtruderTempTooHigh(...))' kao guard
     * koji sprecava ponovljeno paljenje istog alarma; bez brisanja markera, nova
     * ocitavanja ne bi pucala posle "Ocisti akcije".
     */
    public synchronized void clearActions() {
        // 1. Brisi sve Action fact-ove
        for (Object o : new ArrayList<>(kieSession.getObjects(o -> o instanceof Action))) {
            FactHandle fh = kieSession.getFactHandle(o);
            if (fh != null) kieSession.delete(fh);
        }
        // 2. Brisi sve ChainEvent markere (ExtruderTempTooHigh, GranulatLow, ...)
        //    Bez ovoga, pravila sa 'not (Marker(...))' guardom ne mogu da pucaju ponovo.
        for (Object o : new ArrayList<>(kieSession.getObjects(o -> o instanceof ChainEvent))) {
            FactHandle fh = kieSession.getFactHandle(o);
            if (fh != null) kieSession.delete(fh);
        }
        // 3. Brisi i input evente (SensorReading, DefectEvent, ProductionEvent, SkartAggregate5min)
        //    da staro stanje ne bi automatski regenerisalo iste akcije po fireAllRules().
        for (Object o : new ArrayList<>(kieSession.getObjects(
                o -> o instanceof SensorReading
                  || o instanceof DefectEvent
                  || o instanceof ProductionEvent
                  || o instanceof SkartAggregate5min))) {
            FactHandle fh = kieSession.getFactHandle(o);
            if (fh != null) kieSession.delete(fh);
        }
        kieSession.fireAllRules();
    }

    public KieSession getKieSession() {
        return kieSession;
    }
}
