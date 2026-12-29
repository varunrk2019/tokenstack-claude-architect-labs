package com.tripdesk.context;

import java.util.List;

/** Keep the last few questions with everything that belongs to them. */
public final class SlidingWindow {

    /** kind: "user" for a typed question, "assistant", "thinking", "tool_call", or "tool_result". */
    public record Turn(String kind, String text) {}

    private SlidingWindow() {}

    public static List<Turn> lastQuestions(List<Turn> history, int questions) {
        // Claude is still waiting for a tool's result. Its message must go back whole, thinking included. Cut later.
        if (!history.isEmpty() && history.getLast().kind().startsWith("tool_")) {
            return history;
        }
        int seen = 0;
        int start = 0;
        for (int i = history.size() - 1; i >= 0; i--) {
            if (history.get(i).kind().equals("user") && ++seen == questions) {
                start = i;   // a typed question, so no tool result loses its call
                break;
            }
        }
        // Thinking belongs to the history it was written for. We cut that history, so we leave the old thinking out.
        return history.subList(start, history.size()).stream().filter(t -> !t.kind().equals("thinking")).toList();
    }
}
