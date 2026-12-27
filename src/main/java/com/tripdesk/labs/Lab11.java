package com.tripdesk.labs;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeSet;

/** Lab 11: 30 practice questions, all our own. None is from the exam. No model is called. */
public class Lab11 {

    public record Question(String topic, String round, String title, String question, List<String> options, int right,
                           String why, List<String> whyNot, int video) {}

    public static List<Question> load() throws IOException {
        try (InputStream in = Lab11.class.getResourceAsStream("/quiz.json")) {
            return List.of(new ObjectMapper().readValue(in, Question[].class));
        }
    }

    public static void main(String[] args) throws IOException {
        String round = args.length == 2 && args[0].equals("--round") ? args[1] : "";
        System.out.println("Our own practice questions. Not from the exam. Unofficial. Type a, b, c or d, or q to stop.");
        ask(load().stream().filter(q -> q.topic().startsWith(round)).toList(), new Scanner(System.in));
    }

    /** Returns right answers for each round. */
    public static Map<String, int[]> ask(List<Question> questions, Scanner in) {
        Map<String, int[]> score = new LinkedHashMap<>();
        TreeSet<Integer> again = new TreeSet<>();
        int n = 0;
        for (Question q : questions) {
            System.out.printf("%n%d of %d, %s%n%s%n", ++n, questions.size(), q.round(), q.question());
            for (int i = 0; i < 4; i++) System.out.println("  " + (char) ('a' + i) + ") " + q.options().get(i));
            int answer = read(in);
            if (answer < 0) break;
            boolean right = answer == q.right();
            System.out.println(right ? "Right. " + q.why() : "It's " + (char) ('a' + q.right()) + ". " + q.why());
            for (int i = 0; i < 4; i++) {
                if (i != q.right()) System.out.println("  Not " + (char) ('a' + i) + ": " + q.whyNot().get(i));
            }
            int[] s = score.computeIfAbsent(q.round(), r -> new int[2]);
            s[1]++;
            if (right) s[0]++; else again.add(q.video());
        }
        System.out.println();
        score.forEach((r, s) -> System.out.printf("%-20s %d of %d%n", r, s[0], s[1]));
        if (!again.isEmpty()) System.out.println("Watch again: videos " + again.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("This isn't an exam score. It shows you where to look next.");
        return score;
    }

    private static int read(Scanner in) {
        while (in.hasNextLine()) {
            String line = in.nextLine().trim().toLowerCase();
            if (line.equals("q")) return -1;
            if (line.matches("[abcd]")) return line.charAt(0) - 'a';
            System.out.println("a, b, c, d or q?");
        }
        return -1;
    }
}
