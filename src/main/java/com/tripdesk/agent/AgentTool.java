package com.tripdesk.agent;

import com.anthropic.models.messages.Tool;
import java.util.Map;

/** One tool: what Claude sees (definition) and what our code does (run). */
public interface AgentTool {
    Tool definition();

    ToolOutcome run(Map<String, Object> input);

    default String name() {
        return definition().name();
    }
}
