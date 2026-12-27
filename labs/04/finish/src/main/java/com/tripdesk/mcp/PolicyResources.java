package com.tripdesk.mcp;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

/** Video 4. Data a person can attach, or Claude can read, without a search. */
@Component
public class PolicyResources {

    @McpResource(uri = "tripdesk://policies/refunds", name = "refund-policy",
        description = "TripDesk's refund rules, by days before departure", mimeType = "text/markdown")
    public String refunds() {
        return """
            # Refund rules
            - 30 days or more before departure: full refund
            - 7 to 29 days: half
            - Under 7 days: none
            """;
    }
}
