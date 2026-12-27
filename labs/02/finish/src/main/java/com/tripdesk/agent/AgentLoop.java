package com.tripdesk.agent;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageParam;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.ToolUseBlock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Video 2. The agent loop, written by hand. */
public class AgentLoop {

    public record Result(String text, String stoppedBecause, int turns) {}

    private final AnthropicClient client;
    private final String model;
    private final Map<String, AgentTool> tools = new LinkedHashMap<>();
    private final int maxTurns;

    public AgentLoop(AnthropicClient client, String model, List<AgentTool> tools, int maxTurns) {
        this.client = client;
        this.model = model;
        tools.forEach(t -> this.tools.put(t.name(), t));
        this.maxTurns = maxTurns;
    }

    public Result run(String system, String userMessage) {
        MessageCreateParams.Builder request = MessageCreateParams.builder()
            .model(model)
            .maxTokens(16000L)
            .system(system)
            .addUserMessage(userMessage);
        tools.values().forEach(t -> request.addTool(t.definition()));

        for (int turn = 1; turn <= maxTurns; turn++) {
            Message reply = client.messages().create(request.build());
            StopReason stop = reply.stopReason().orElseThrow();
            System.out.println("turn " + turn + ": stop reason = " + stop);

            if (stop.equals(StopReason.END_TURN)) {
                return new Result(textOf(reply), "end_turn", turn);
            }
            if (!stop.equals(StopReason.TOOL_USE)) {
                // max_tokens, refusal and the rest: not finished, so say which one it was
                return new Result(textOf(reply), stop.toString(), turn);
            }

            request.addMessage(reply);                       // 1. keep what Claude said
            request.addMessage(toolResults(reply));          // 2. answer every tool call
        }
        return new Result("", "turn_limit", maxTurns);
    }

    private MessageParam toolResults(Message reply) {
        List<ContentBlockParam> results = new ArrayList<>();
        for (ContentBlock block : reply.content()) {
            block.toolUse().ifPresent(call -> {
                ToolOutcome out = runOne(call);
                results.add(ContentBlockParam.ofToolResult(ToolResultBlockParam.builder()
                    .toolUseId(call.id())
                    .content(out.content())
                    .isError(out.isError())
                    .build()));
            });
        }
        return MessageParam.ofUserOfContentBlockParams(results);
    }

    @SuppressWarnings("unchecked")
    private ToolOutcome runOne(ToolUseBlock call) {
        System.out.println("        tool: " + call.name() + " " + call._input());
        AgentTool tool = tools.get(call.name());
        if (tool == null) {
            return ToolOutcome.error("Unknown tool: " + call.name());
        }
        try {
            return tool.run(call._input().convert(Map.class));
        } catch (RuntimeException e) {
            return ToolOutcome.error("Tool failed: " + e.getMessage());
        }
    }

    static String textOf(Message m) {
        StringBuilder sb = new StringBuilder();
        m.content().forEach(b -> b.text().ifPresent(t -> sb.append(t.text())));
        return sb.toString();
    }
}
