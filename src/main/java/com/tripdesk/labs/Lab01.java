package com.tripdesk.labs;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.tripdesk.offline.StandIn;
import java.util.List;

/** Lab 1: one call to Claude, and the field most beginners never read: why it stopped. */
public class Lab01 {

    public static void main(String[] args) {
        boolean cutShort = List.of(args).contains("--short");
        long maxTokens = cutShort ? 10L : 2000L;

        try (StandIn standIn = new StandIn()) {
            if (cutShort) {
                standIn.then("max_tokens", "{\"type\":\"text\",\"text\":\"Goa in February is warm and\"}");
            } else {
                standIn.thenText("Goa in February is warm and dry, and busy at weekends.");
            }
            AnthropicClient client = Lab.client(args, standIn);

            Message reply = client.messages().create(MessageCreateParams.builder()
                .model(Lab.MODEL)
                .maxTokens(maxTokens)
                .addUserMessage("In one sentence, what is Goa like in February?")
                .build());

            StringBuilder text = new StringBuilder();
            reply.content().forEach(b -> b.text().ifPresent(t -> text.append(t.text())));

            System.out.println("reply:       " + (text.isEmpty() ? "(no text)" : text));
            System.out.println("stop reason: " + reply.stopReason().orElseThrow());
        }
    }
}
