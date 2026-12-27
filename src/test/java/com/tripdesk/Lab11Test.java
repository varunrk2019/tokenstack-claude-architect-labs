package com.tripdesk;

import static org.junit.jupiter.api.Assertions.*;

import com.tripdesk.labs.Lab11;
import com.tripdesk.labs.Lab11.Question;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class Lab11Test {

    @Test
    void theFirstThirtyHaveTheSameMixAsTheExam() throws IOException {
        Map<Character, Long> mix = Lab11.load().stream().limit(30).collect(Collectors.groupingBy(q -> q.topic().charAt(0), Collectors.counting()));
        assertEquals(Map.of('1', 8L, '2', 5L, '3', 6L, '4', 6L, '5', 5L), mix);
    }

    @Test
    void everyWrongAnswerHasAReasonAndTheRightOneHasNone() throws IOException {
        for (Question q : Lab11.load()) {
            assertEquals(4, q.options().stream().distinct().count(), q.title());
            assertEquals(4, q.whyNot().size(), q.title());
            assertFalse(q.why().isBlank(), q.title());
            for (int i = 0; i < 4; i++) assertEquals(i == q.right(), q.whyNot().get(i).isEmpty(), q.title());
        }
    }

    @Test
    void youCannotGuessByPositionOrByLength() throws IOException {
        List<Question> all = Lab11.load();
        Map<Integer, Long> places = all.stream().collect(Collectors.groupingBy(Question::right, Collectors.counting()));
        assertTrue(places.values().stream().allMatch(n -> n >= 5 && n <= all.size() / 3), places.toString());
        long longest = all.stream().filter(q -> q.options().stream().mapToInt(String::length).max().orElseThrow()
            == q.options().get(q.right()).length()).count();
        assertTrue(longest <= all.size() / 2, longest + " right answers are the longest one");
    }

    @Test
    void theScoreIsCounted() throws IOException {
        List<Question> all = Lab11.load();
        String right = all.stream().map(q -> "abcd".substring(q.right(), q.right() + 1)).collect(Collectors.joining("\n"));
        assertTrue(Lab11.ask(all, new Scanner(right)).values().stream().allMatch(s -> s[0] == s[1]));
        String wrong = all.stream().map(q -> q.right() == 0 ? "b" : "a").collect(Collectors.joining("\n"));
        assertTrue(Lab11.ask(all, new Scanner(wrong)).values().stream().allMatch(s -> s[0] == 0));
    }
}
