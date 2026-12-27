package com.tripdesk;

import static org.assertj.core.api.Assertions.assertThat;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.tripdesk.extract.InvoiceBatch;
import com.tripdesk.extract.InvoiceReader;
import com.tripdesk.extract.InvoiceReader.Outcome;
import com.tripdesk.offline.StandIn;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class Lab09Test {

    private final StandIn claude = new StandIn();
    private final AnthropicClient client = AnthropicOkHttpClient.builder().apiKey("offline").baseUrl(claude.url()).build();

    @AfterEach
    void stop() {
        claude.close();
    }

    private Outcome read() {
        return new InvoiceReader(client, "claude-sonnet-5-6").read("THE INVOICE TEXT");
    }

    private static String invoice(String date, long line, long total, boolean conflict) {
        return """
            {"supplierName":"Sea Breeze","invoiceDate":%s,"category":"HOTEL","categoryDetail":null,
             "lines":[{"description":"Room","amountPaise":%d}],"statedTotalPaise":%d,"conflictDetected":%b}"""
            .formatted(date == null ? "null" : "\"" + date + "\"", line, total, conflict);
    }

    @Test
    void aWrongSumIsSentBackWithTheInvoiceAndTheExactProblem() {
        claude.thenText(invoice("2027-01-12", 12_000, 120_000, false)).thenText(invoice("2027-01-12", 120_000, 120_000, false));
        Outcome out = read();
        assertThat(out.route()).isEqualTo("ACCEPT");
        assertThat(out.attempts()).isEqualTo(2);
        String second = claude.requests().get(1).get("messages").toString();
        assertThat(second).contains("THE INVOICE TEXT", "12000", "120000");
    }

    @Test
    void aMissingDateGoesToAPersonAndIsNotAskedAgain() {
        claude.thenText(invoice(null, 120_000, 120_000, false));
        assertThat(read().route()).isEqualTo("PERSON");
        assertThat(claude.requests()).hasSize(1);
    }

    @Test
    void anInvoiceThatDisagreesWithItselfGoesToAPerson() {
        claude.thenText(invoice("2027-01-12", 120_000, 130_000, true));
        assertThat(read().route()).isEqualTo("PERSON");
        assertThat(claude.requests()).hasSize(1);
    }

    @Test
    void itStopsAskingAfterThreeTries() {
        for (int i = 0; i < 5; i++) claude.thenText(invoice("2027-01-12", 1, 120_000, false));
        assertThat(read().route()).isEqualTo("PERSON");
        assertThat(claude.requests()).hasSize(3);
    }

    @Test
    void theSchemaLetsClaudeSayThatADateIsMissing() {
        claude.thenText(invoice("2027-01-12", 120_000, 120_000, false));
        read();
        JsonNode schema = claude.requests().get(0).get("output_config").get("format").get("schema");
        assertThat(schema.get("properties").get("invoiceDate").toString()).contains("null");
    }

    @Test
    void batchAnswersAreMatchedByIdAndUnusableOnesGoAgain() {
        claude.batchResults(String.join("\n",
            answer("INV-B", "end_turn", "text of B"), answer("INV-A", "refusal", "half an ans"),
            "{\"custom_id\":\"INV-C\",\"result\":{\"type\":\"expired\"}}"));
        InvoiceBatch.Results r = new InvoiceBatch(client, "claude-sonnet-5-6").collect("msgbatch_standin");
        assertThat(r.done()).isEqualTo(Map.of("INV-B", "text of B"));
        assertThat(r.sendAgain()).containsExactlyInAnyOrder("INV-A", "INV-C");
    }

    private static String answer(String id, String stop, String text) {
        return """
            {"custom_id":"%s","result":{"type":"succeeded","message":{"id":"m","type":"message","role":"assistant",\
            "model":"x","content":[{"type":"text","text":"%s"}],"stop_reason":"%s","stop_sequence":null,\
            "usage":{"input_tokens":0,"output_tokens":0}}}}""".formatted(id, text, stop);
    }
}
