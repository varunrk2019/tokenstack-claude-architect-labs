package com.tripdesk;

import static org.junit.jupiter.api.Assertions.*;

import com.tripdesk.context.*;
import com.tripdesk.context.Findings.Finding;
import com.tripdesk.context.ReviewPlan.Checked;
import com.tripdesk.context.SlidingWindow.Turn;
import com.tripdesk.labs.Lab10;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Lab10Test {

    @Test
    void theWindowStartsAtAQuestionSoNoToolResultLosesItsCall() {
        List<Turn> window = SlidingWindow.lastQuestions(Lab10.longChat(), 3);
        assertEquals("user", window.getFirst().kind());
        assertEquals("Question 8 about my trip", window.getFirst().text());
    }

    @Test
    void oldThinkingIsLeftOutButNothingIsCutDuringAToolCall() {
        List<Turn> chat = Lab10.longChat();
        assertTrue(SlidingWindow.lastQuestions(chat, 3).stream().noneMatch(t -> t.kind().equals("thinking")));
        List<Turn> waiting = chat.subList(0, chat.size() - 1);   // the last tool result is in, the answer isn't
        assertEquals(waiting, SlidingWindow.lastQuestions(waiting, 3));
    }

    @Test
    void trimKeepsOnlyTheFieldsWeNeed() {
        assertEquals(Map.of("status", "CANCELLED"), Trim.keep(Map.of("status", "CANCELLED", "agentNotes", "long"), List.of("status")));
    }

    @Test
    void aGoodAverageDoesNotHideAWeakGroup() {
        Map<String, Double> byType = ReviewPlan.accuracyByType(Lab10.checkedInvoices());
        assertEquals(0.96, ReviewPlan.accuracy(Lab10.checkedInvoices()), 0.0001);
        assertEquals(0.99, byType.get("printed"), 0.0001);
        assertEquals(0.69, byType.get("handwritten"), 0.0001);
    }

    @Test
    void trustIsDecidedForEachType() {
        Map<String, List<Checked>> types = ReviewPlan.byType(Lab10.checkedInvoices());
        assertEquals(0.95, ReviewPlan.trustFrom(types.get("printed"), 0.98).orElseThrow());
        assertTrue(ReviewPlan.trustFrom(types.get("handwritten"), 0.98).isEmpty());
    }

    @Test
    void theSampleHasTheSameNumberFromEveryType() {
        Map<String, List<Checked>> sample = ReviewPlan.byType(ReviewPlan.sample(Lab10.checkedInvoices(), 25, 7));
        assertEquals(25, sample.get("printed").size());
        assertEquals(25, sample.get("handwritten").size());
    }

    @Test
    void anOldValueIsNotAConflictAndNothingIsDropped() {
        List<String> report = Findings.report(Lab10.findings());
        assertTrue(report.contains("Room price: CHANGED over time"));
        assertTrue(report.contains("Free cancellation: CONFLICT, a person decides"));
        for (Finding f : Lab10.findings()) {
            assertTrue(report.stream().anyMatch(l -> l.contains(f.value()) && l.contains(f.source()) && l.contains(f.date().toString())));
        }
    }

    @Test
    void afterACrashOnlyUnfinishedJobsRun(@TempDir Path folder) {
        new Manifest(folder, "a", "b").finished("a", "found it");
        assertEquals(List.of("b"), new Manifest(folder, "a", "b").stillToDo());
    }
}
