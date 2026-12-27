package com.tripdesk.context;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Puts findings from several helpers together. Every value keeps its source and its date. */
public final class Findings {

    public record Finding(String topic, String value, String source, LocalDate date) {
        @Override public String toString() {
            return value + "  [" + source + ", " + date + "]";
        }
    }

    private Findings() {}

    public static List<String> report(List<Finding> all) {
        Map<String, List<Finding>> topics = new LinkedHashMap<>();
        all.forEach(f -> topics.computeIfAbsent(f.topic(), t -> new ArrayList<>()).add(f));
        List<String> lines = new ArrayList<>();
        topics.forEach((topic, found) -> {
            List<Finding> byDate = found.stream().sorted(Comparator.comparing(Finding::date)).toList();
            Finding oldest = byDate.getFirst();
            Finding newest = byDate.getLast();
            boolean agree = found.stream().map(Finding::value).distinct().count() == 1;
            boolean sameTime = ChronoUnit.DAYS.between(oldest.date(), newest.date()) <= 30;
            String label = agree ? "AGREED" : sameTime ? "CONFLICT, a person decides" : "CHANGED over time";
            lines.add(topic + ": " + label);
            byDate.forEach(f -> lines.add("   " + f));
        });
        return lines;
    }
}
