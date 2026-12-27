package com.tripdesk.extract;

import com.anthropic.client.AnthropicClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.batches.BatchCreateParams;
import com.anthropic.models.messages.batches.MessageBatch;
import com.anthropic.models.messages.batches.MessageBatchIndividualResponse;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Video 9. Thousands of invoices overnight, at half the price. */
public class InvoiceBatch {

    public record Results(Map<String, String> done, Set<String> sendAgain) {}

    private final AnthropicClient client;
    private final String model;

    public InvoiceBatch(AnthropicClient client, String model) {
        this.client = client;
        this.model = model;
    }

    /** Key: our own invoice ID. Value: the invoice text. */
    public String submit(Map<String, String> invoices) {
        BatchCreateParams.Builder batch = BatchCreateParams.builder();
        invoices.forEach((id, text) -> batch.addRequest(BatchCreateParams.Request.builder()
            .customId(id)
            .params(BatchCreateParams.Request.Params.builder()
                .model(model)
                .maxTokens(16000L)
                .system(InvoiceReader.RULES)
                .outputConfig(InvoiceReader.jsonInOurShape())
                .addUserMessage("Read this invoice.\n\n<invoice>\n" + text + "\n</invoice>")
                .build())
            .build()));
        return client.messages().batches().create(batch.build()).id();
    }

    public boolean finished(String batchId) {
        return client.messages().batches().retrieve(batchId)
            .processingStatus().equals(MessageBatch.ProcessingStatus.ENDED);
    }

    public Results collect(String batchId) {
        Map<String, String> done = new LinkedHashMap<>();
        Set<String> sendAgain = new LinkedHashSet<>();
        try (StreamResponse<MessageBatchIndividualResponse> results =
                 client.messages().batches().resultsStreaming(batchId)) {
            results.stream().forEach(r -> {
                Message message = r.result().succeeded().map(ok -> ok.message()).orElse(null);
                if (message != null && message.stopReason().filter(StopReason.END_TURN::equals).isPresent()) {
                    StringBuilder text = new StringBuilder();
                    message.content().forEach(b -> b.text().ifPresent(t -> text.append(t.text())));
                    done.put(r.customId(), text.toString());   // match by our ID, never by position
                } else {
                    sendAgain.add(r.customId());               // errored, expired, cut off or refused
                }
            });
        }
        return new Results(done, sendAgain);
    }
}
