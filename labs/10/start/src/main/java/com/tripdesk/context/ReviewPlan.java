package com.tripdesk.context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Random;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Where should people look? Decided from invoices that a person has already checked. */
public final class ReviewPlan {

    /** One checked invoice: its type, how sure Claude said it was (0 to 1), and whether it was right. */
    public record Checked(String type, double sure, boolean right) {}

    private ReviewPlan() {}

    public static double accuracy(List<Checked> all) {
        return all.stream().filter(Checked::right).count() / (double) all.size();
    }

    public static Map<String, Double> accuracyByType(List<Checked> all) {
        // TODO: one number for each type
        return Map.of("all", accuracy(all));
    }

    /** The lowest "sure" where this type was right often enough, there and at every level above. Empty: check them all. */
    public static OptionalDouble trustFrom(List<Checked> oneType, double target) {
        // TODO: start at the surest level and go down. Stop at the first level that was right too rarely.
        return OptionalDouble.of(0.9);
    }

    /** The same number from every type, picked at random, so a small group can't hide. */
    public static List<Checked> sample(List<Checked> all, int perType, long seed) {
        // TODO: the same number from every type
        List<Checked> shuffled = new ArrayList<>(all);
        Collections.shuffle(shuffled, new Random(seed));
        return shuffled.subList(0, Math.min(perType * byType(all).size(), shuffled.size()));
    }

    public static Map<String, List<Checked>> byType(List<Checked> all) {
        return all.stream().collect(Collectors.groupingBy(Checked::type, TreeMap::new, Collectors.toList()));
    }
}
