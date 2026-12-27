package com.tripdesk.tools;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import java.util.List;
import java.util.Map;

/** Video 3. The same two jobs, described badly. Used only for the comparison. */
public final class VagueTools {

    private VagueTools() {}

    public static List<Tool> all() {
        return List.of(tool("get_info", "Gets trip information."), tool("get_data", "Gets trip data."));
    }

    private static Tool tool(String name, String description) {
        return Tool.builder().name(name).description(description)
            .inputSchema(Tool.InputSchema.builder()
                .properties(Tool.InputSchema.Properties.builder()
                    .putAdditionalProperty("query", JsonValue.from(Map.of("type", "string")))
                    .build())
                .required(List.of("query"))
                .build())
            .build();
    }
}
