package com.ftn.sbnz.service.services;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.drools.template.ObjectDataCompiler;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.io.ResourceType;
import org.kie.api.runtime.KieSession;
import org.kie.internal.utils.KieHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ftn.sbnz.model.events.SensorReading;
import com.ftn.sbnz.model.facts.Action;
import com.ftn.sbnz.model.facts.ContextConfig;
import com.ftn.sbnz.model.facts.ProductContext;
import com.ftn.sbnz.model.templates.ProductTemplateModel;

/**
 * Kompilira DRT template iz kjar-a sa podacima koje korisnik posalje, dinamicki kreira KieSession
 * sa novim pravilima i vraca aktivirane akcije. Tako se nova vrsta proizvoda moze dodati
 * u sistem bez restartovanja.
 */
@Service
public class TemplateRuleService {

    @Autowired
    private ProductionSessionService productionSessionService;

    private String lastGeneratedDrl;
    private final Map<String, List<ProductTemplateModel>> savedTemplates = new HashMap<>();

    public synchronized String generateDrl(List<ProductTemplateModel> rows) {
        InputStream template = TemplateRuleService.class
                .getResourceAsStream("/templates/product-template.drt");
        if (template == null) {
            throw new IllegalStateException("Ne mogu da nadjem /templates/product-template.drt");
        }
        ObjectDataCompiler converter = new ObjectDataCompiler();
        String drl = converter.compile(rows, template);
        this.lastGeneratedDrl = drl;
        return drl;
    }

    public String getLastGeneratedDrl() {
        return lastGeneratedDrl;
    }

    public synchronized List<ProductTemplateModel> saveTemplate(String name, List<ProductTemplateModel> rows) {
        savedTemplates.put(name, rows);
        return rows;
    }

    public synchronized Map<String, List<ProductTemplateModel>> getSavedTemplates() {
        return savedTemplates;
    }

    /**
     * Aktivira generisana template-pravila u svezoj KieSession i odmah ih primeni
     * nad listom test SensorReading ocitanja kako bi se demonstriralo da rade.
     * Vraca akcije koje su pravila ispalila.
     */
    public synchronized List<Action> applyTemplateAndDemo(List<ProductTemplateModel> rows,
                                                          List<SensorReading> readings) {
        String drl = generateDrl(rows);

        KieHelper kieHelper = new KieHelper();
        kieHelper.addContent(drl, ResourceType.DRL);

        Results results = kieHelper.verify();
        if (results.hasMessages(Message.Level.ERROR)) {
            StringBuilder errors = new StringBuilder("Greske u kompajliranju template DRL-a:\n");
            for (Message m : results.getMessages(Message.Level.ERROR)) {
                errors.append(" - ").append(m.getText()).append('\n');
            }
            errors.append("\nGenerisani DRL:\n").append(drl);
            throw new IllegalStateException(errors.toString());
        }

        KieSession ks = kieHelper.build().newKieSession();
        try {
            // Aktiviraj kontekst (mora biti aktivan da bi pravila ispalila)
            for (ProductTemplateModel row : rows) {
                ContextConfig cfg = new ContextConfig();
                cfg.setMinTempExtruderZona(row.getMinTemp());
                cfg.setMaxTempExtruderZona(row.getMaxTemp());
                cfg.setMinDebljinaFolije(row.getMinDebljina());
                cfg.setMaxDebljinaFolije(row.getMaxDebljina());
                cfg.setMaxBojaPct(row.getBojaPct());
                cfg.setAditivTip(row.getAditivTip());
                cfg.setMaxAditivPct(row.getAditivPct());
                ks.insert(new ProductContext(row.getContextName(), true, cfg));
            }
            for (SensorReading r : readings) {
                ks.insert(r);
            }
            ks.fireAllRules();

            List<Action> out = new ArrayList<>();
            for (Object o : ks.getObjects(o -> o instanceof Action)) {
                out.add((Action) o);
            }
            out.sort((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()));
            return out;
        } finally {
            ks.dispose();
        }
    }
}
