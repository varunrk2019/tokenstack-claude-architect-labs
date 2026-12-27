package com.tripdesk.agent;

/** What goes back to Claude after a tool ran. */
public record ToolOutcome(String content, boolean isError) {
    public static ToolOutcome ok(String content) {
        return new ToolOutcome(content, false);
    }

    public static ToolOutcome error(String content) {
        return new ToolOutcome(content, true);
    }
}
