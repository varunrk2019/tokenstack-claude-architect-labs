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
        return byType(all).entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, e -> accuracy(e.getValue()), (a, b) -> a, TreeMap::new));
    }

    /** The lowest "sure" where this type was right often enough, there and at every level above. Empty: check them all. */
    public static OptionalDouble trustFrom(List<Checked> oneType, double target) {
        OptionalDouble trusted = OptionalDouble.empty();
        for (double level : oneType.stream().mapToDouble(c -> -c.sure()).distinct().sorted().map(d -> -d).toArray()) {
            if (accuracy(oneType.stream().filter(c -> c.sure() == level).toList()) < target) break;
            trusted = OptionalDouble.of(level);
        }
        return trusted;
    }

    /** The same number from every type, picked at random, so a small group can't hide. */
    public static List<Checked> sample(List<Checked> all, int perType, long seed) {
        List<Checked> picked = new ArrayList<>();
        byType(all).values().forEach(group -> {
            List<Checked> shuffled = new ArrayList<>(group);
            Collections.shuffle(shuffled, new Random(seed));
            picked.addAll(shuffled.subList(0, Math.min(perType, shuffled.size())));
        });
        return picked;
    }

    public static Map<String, List<Checked>> byType(List<Checked> all) {
        return all.stream().collect(Collectors.groupingBy(Checked::type, TreeMap::new, Collectors.toList()));
    }
}
