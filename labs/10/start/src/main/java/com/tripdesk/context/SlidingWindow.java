package com.tripdesk.context;

import java.util.List;

/** Keep the last few questions with everything that belongs to them. */
public final class SlidingWindow {

    /** kind: "user" for a typed question, "assistant", "thinking", "tool_call", or "tool_result". */
    public record Turn(String kind, String text) {}

    private SlidingWindow() {}

    public static List<Turn> lastQuestions(List<Turn> history, int questions) {
        // TODO: while a tool's result is still on its way to Claude, don't cut at all. Return the history as it is.
        // TODO: this can start in the middle of a tool call. Start at a typed question instead.
        // TODO: leave out the "thinking" turns, because we cut the history they were written for.
        return history.subList(Math.max(0, history.size() - questions * 4), history.size());
    }
}
