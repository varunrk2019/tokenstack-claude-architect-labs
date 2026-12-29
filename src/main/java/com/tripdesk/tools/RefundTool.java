package com.tripdesk.tools;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;
import com.tripdesk.agent.AgentTool;
import com.tripdesk.agent.ToolOutcome;
import java.util.List;
import java.util.Map;

/** Video 3. A rule of the business is not a fault, so the error says who can decide. */
public class RefundTool implements AgentTool {

    static final int LIMIT_RUPEES = 20_000;   // the same rule as lab 6

    @Override
    public Tool definition() {
        return Tool.builder()
            .name("refund_booking")
            .description("""
                Refunds money for one booking. Use it only after get_booking has confirmed the booking.
                It can refund up to 20,000 rupees. Larger refunds need a person.""")
            .inputSchema(Tool.InputSchema.builder()
                .properties(Tool.InputSchema.Properties.builder()
                    .putAdditionalProperty("booking_id", JsonValue.from(Map.of(
                        "type", "string", "description", "BK- and four digits, for example BK-1042")))
                    .putAdditionalProperty("amount_rupees", JsonValue.from(Map.of(
                        "type", "integer", "description", "Whole rupees, no commas, for example 8200")))
                    .build())
                .required(List.of("booking_id", "amount_rupees"))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .build())
            .strict(true)
            .build();
    }

    @Override
    public ToolOutcome run(Map<String, Object> input) {
        int amount = ((Number) input.get("amount_rupees")).intValue();
        if (amount > LIMIT_RUPEES) {
            return ToolError.notAllowed(
                "Refunds above 20,000 rupees need a person. This one is " + amount + ".",
                "Tell the customer a colleague will decide, and hand the case over.").toOutcome();
        }
        return ToolOutcome.ok("{\"refunded_rupees\":" + amount + "}");
    }
}
