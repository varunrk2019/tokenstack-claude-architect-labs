package com.tripdesk.extract;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.JsonOutputFormat;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Video 9. Read, check, and ask again only when asking again can help. */
public class InvoiceReader {

    public record Outcome(SupplierInvoice invoice, String route, List<String> reasons, int attempts) {}

    private static final int MAX_ATTEMPTS = 3;

    /** Two hard cases, solved, each with its reason. */
    static final String RULES = """
        You read supplier invoices for a travel company. Copy what is printed. Never guess a value.
        Amounts are in paise: 4,500 rupees is 450000.

        <example>
        Invoice: "Room 3N @ 4.5k, bf incl. Paid by UPI"
        Lines: one, "Room 3 nights", 1350000.
        Why: 3 x 4,500 = 13,500 rupees. "bf incl" is breakfast at no charge, so it isn't a line.
        Date: null. Why: none is printed. The day it was paid isn't the invoice date.
        </example>
        <example>
        Invoice: "Taxi 1,200 + Scuba 6,000. Grand total 7,000"
        Lines: Taxi 120000, Scuba 600000. Stated total 700000. Conflict: true.
        Why: the lines add up to 7,200. Report both numbers. Don't correct the hotel's sum.
        </example>""";

    private static final ObjectMapper JSON = new ObjectMapper();

    private final AnthropicClient client;
    private final String model;

    public InvoiceReader(AnthropicClient client, String model) {
        this.client = client;
        this.model = model;
    }

    public Outcome read(String invoiceText) {
        String prompt = "Read this invoice.\n\n<invoice>\n" + invoiceText + "\n</invoice>";
        SupplierInvoice last = null;
        List<String> problems = List.of();

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String answer = ask(prompt);
            last = parse(answer);
            InvoiceCheck check = InvoiceCheck.of(last);
            problems = check.fixable();

            if (problems.isEmpty()) {
                if (!check.missing().isEmpty()) return new Outcome(last, "PERSON", check.missing(), attempt);
                if (last.conflictDetected()) {
                    return new Outcome(last, "PERSON", List.of("The invoice disagrees with itself."), attempt);
                }
                return new Outcome(last, "ACCEPT", List.of(), attempt);
            }
            System.out.println("   try " + attempt + ": " + String.join(" ", problems));
            prompt = """
                Read this invoice again.

                <invoice>
                %s
                </invoice>

                Your last answer was:
                %s

                It failed these checks:
                - %s""".formatted(invoiceText, answer, String.join("\n- ", problems));
        }
        return new Outcome(last, "PERSON", problems, MAX_ATTEMPTS);
    }

    private String ask(String prompt) {
        Message reply = client.messages().create(MessageCreateParams.builder()
            .model(model)
            .maxTokens(16000L)
            .system(RULES)
            .outputConfig(jsonInOurShape())
            .addUserMessage(prompt)
            .build());

        StopReason stop = reply.stopReason().orElse(null);
        if (!StopReason.END_TURN.equals(stop)) {
            throw new IllegalStateException("No usable answer: " + stop);   // cut off, refused, or the schema didn't hold
        }
        return reply.content().stream()
            .flatMap(block -> block.text().stream())
            .map(text -> text.text())
            .collect(Collectors.joining());
    }

    static OutputConfig jsonInOurShape() {
        return OutputConfig.builder().format(JsonOutputFormat.builder().schema(schema()).build()).build();
    }

    private static SupplierInvoice parse(String json) {
        try {
            return JSON.readValue(json, SupplierInvoice.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Not the JSON we asked for", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static JsonOutputFormat.Schema schema() {
        try (InputStream file = InvoiceReader.class.getResourceAsStream("/invoice.schema.json")) {
            var schema = JsonOutputFormat.Schema.builder();
            ((Map<String, Object>) JSON.readValue(file, Map.class))
                .forEach((key, value) -> schema.putAdditionalProperty(key, JsonValue.from(value)));
            return schema.build();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
