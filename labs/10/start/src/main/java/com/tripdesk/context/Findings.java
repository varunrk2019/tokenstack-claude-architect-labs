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
        // TODO: this keeps the last value and loses the others. Keep every value with its source and date.
        // TODO: same time, different value: "CONFLICT, a person decides". Months apart: "CHANGED over time".
        Map<String, Finding> last = new LinkedHashMap<>();
        all.forEach(x -> last.put(x.topic(), x));
        return new ArrayList<>(last.values().stream().map(x -> x.topic() + ": " + x.value()).toList());
    }
}
