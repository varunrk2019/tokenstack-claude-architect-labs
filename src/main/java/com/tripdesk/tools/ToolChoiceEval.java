package com.tripdesk.tools;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Tool;
import java.util.List;
import java.util.Map;

/** Video 3. Same questions, two sets of descriptions. Count how often Claude picks the right tool. */
public class ToolChoiceEval {

    /** A question, and which job it needs. */
    public record Case(String question, String job) {}

    public static final List<Case> CASES = List.of(
        new Case("Is BK-1042 confirmed?", "booking"),
        new Case("What trips do you have to Leh?", "search"),
        new Case("How much have I paid so far on BK-1043?", "booking"),
        new Case("I'd like to go to Goa in March. What's free?", "search"),
        new Case("My confirmation says BK-1042. Which trip is that?", "booking"),
        new Case("Anything under 20,000 rupees to Goa?", "search"),
        new Case("Has my Leh booking, BK-1043, gone through?", "booking"),
        new Case("I have a Goa booking already. What other Goa dates do you sell?", "search"),
        new Case("Look up BK-1042 for me.", "booking"),
        new Case("Is the 12 February Goa trip sold out?", "search"));

    /** toolForJob says which tool name counts as right for "booking" and for "search". */
    public static int score(AnthropicClient client, String model, List<Tool> tools, Map<String, String> toolForJob) {
        int right = 0;
        for (Case c : CASES) {
            MessageCreateParams.Builder request = MessageCreateParams.builder()
                .model(model)
                .maxTokens(4000L)
                .addUserMessage(c.question());
            tools.forEach(request::addTool);
            Message reply = client.messages().create(request.build());

            List<String> called = reply.content().stream()
                .flatMap(b -> b.toolUse().stream())
                .map(t -> t.name())
                .distinct()
                .toList();
            boolean ok = called.equals(List.of(toolForJob.get(c.job())));
            if (ok) right++;
            System.out.printf("  %s  %-62s %s%n", ok ? "ok  " : "MISS", c.question(), called);
        }
        return right;
    }
}
