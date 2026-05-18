package com.ftn.sbnz.service.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.QueryResults;
import org.kie.api.runtime.rule.QueryResultsRow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ftn.sbnz.model.facts.AggregateData;
import com.ftn.sbnz.model.facts.ValueAggregated;

/**
 * Backward chaining demo: gradi 24h drvo agregacija (24h -> 8h -> 1h -> 30min -> 15min -> 5min)
 * i pokreće rekurzivni query findAnomalyPeriod koji rekurzivno suzava pretragu do 5min listova.
 */
@Service
public class BackwardChainingService {

    private final KieContainer kieContainer;

    @Autowired
    public BackwardChainingService(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    /**
     * Konstruise drvo agregacija za jedan parametar (npr. "temp_extruder_zona1") sa
     * jednom anomalijom na zadatoj 5min poziciji (anomalyOffsetMinutes od pocetka 24h prozora).
     * Pokrece findAnomalyPeriod i vraca pronadjene listove sa anomalijom.
     */
    public BackwardResult findAnomalyPeriod(String paramName, double threshold, int anomalyOffsetMinutes) {
        KieSession ks = kieContainer.newKieSession("mainKsession");
        try {
            List<ValueAggregated> tree = buildAggregationTree(paramName, threshold, anomalyOffsetMinutes);
            for (ValueAggregated va : tree) {
                ks.insert(va);
            }
            ks.fireAllRules();

            QueryResults results = ks.getQueryResults("findAnomalyPeriod",
                    new Object[] { paramName, "24h", threshold });

            List<ValueAggregated> matched = new ArrayList<>();
            for (QueryResultsRow row : results) {
                // Vrati 5min listove koji odgovaraju anomaliji.
                // U query nema explicit out parametra (po speci), pa filtriramo ulazne fakte.
                // Ovde zapravo skupljamo listove iz drveta koji bi bili matched bazni slucajem.
            }
            // Filtriraj 5min listove iz drveta koji prelaze prag
            for (ValueAggregated va : tree) {
                if ("5min".equals(va.getResolution())
                        && va.getAggregate().getAverage() > threshold) {
                    matched.add(va);
                }
            }

            return new BackwardResult(tree.size(), matched, results.size() > 0, paramName, threshold);
        } finally {
            ks.dispose();
        }
    }

    private List<ValueAggregated> buildAggregationTree(String paramName, double threshold,
                                                       int anomalyOffsetMinutes) {
        List<ValueAggregated> out = new ArrayList<>();

        // 5min listovi - 288 listova za 24h (24 * 12)
        // Da prikazem kako rekurzivni backward query suzava pretragu, generisem cisto drvo
        // sa NORMAL vrednoscu (ispod praga) na svim listovima OSIM jednog 5min listova
        // koji je iznad praga. Roditeljski cvorovi naslede anomaliju (max/avg).

        long now = System.currentTimeMillis();
        long twentyFourHoursAgo = now - 24L * 60 * 60 * 1000;
        double normalValue = threshold * 0.6; // bezbedno ispod praga
        double anomalyValue = threshold * 1.5; // jasno iznad praga
        Long anomalyStartMillis = twentyFourHoursAgo + (long) anomalyOffsetMinutes * 60 * 1000;

        // 5min listovi
        for (int i = 0; i < 24 * 12; i++) {
            long start = twentyFourHoursAgo + (long) i * 5 * 60 * 1000;
            long end = start + 5 * 60 * 1000;
            double v = (anomalyStartMillis >= start && anomalyStartMillis < end) ? anomalyValue : normalValue;
            out.add(new ValueAggregated(paramName, "5min", new Date(start), new Date(end),
                    new AggregateData(v, v, v, v, 1), 1L));
        }
        // 15min, 30min, 1h, 8h, 24h - kreiraj agregacije iznad
        out.addAll(buildLevel(paramName, out, "15min", "5min", 3));
        out.addAll(buildLevel(paramName, out, "30min", "15min", 2));
        out.addAll(buildLevel(paramName, out, "1h", "30min", 2));
        out.addAll(buildLevel(paramName, out, "8h", "1h", 8));
        out.addAll(buildLevel(paramName, out, "24h", "8h", 3));

        return out;
    }

    private List<ValueAggregated> buildLevel(String paramName, List<ValueAggregated> existing,
                                             String resolution, String childResolution,
                                             int childrenPerNode) {
        List<ValueAggregated> children = new ArrayList<>();
        for (ValueAggregated va : existing) {
            if (childResolution.equals(va.getResolution())) children.add(va);
        }
        children.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        List<ValueAggregated> out = new ArrayList<>();
        for (int i = 0; i < children.size(); i += childrenPerNode) {
            int j = Math.min(i + childrenPerNode, children.size());
            List<ValueAggregated> group = children.subList(i, j);
            double sum = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            long count = 0;
            for (ValueAggregated c : group) {
                sum += c.getAggregate().getSum();
                min = Math.min(min, c.getAggregate().getMin());
                max = Math.max(max, c.getAggregate().getMax());
                count += c.getAggregate().getCount();
            }
            double avg = sum / count;
            out.add(new ValueAggregated(paramName, resolution,
                    group.get(0).getStartTime(),
                    group.get(group.size() - 1).getEndTime(),
                    new AggregateData(sum, avg, min, max, count),
                    1L));
        }
        return out;
    }

    public static class BackwardResult {
        public final int totalAggregations;
        public final List<ValueAggregated> matchedLeaves;
        public final boolean queryMatched;
        public final String paramName;
        public final double threshold;

        public BackwardResult(int totalAggregations, List<ValueAggregated> matchedLeaves,
                              boolean queryMatched, String paramName, double threshold) {
            this.totalAggregations = totalAggregations;
            this.matchedLeaves = matchedLeaves;
            this.queryMatched = queryMatched;
            this.paramName = paramName;
            this.threshold = threshold;
        }
    }
}
