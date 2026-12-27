package com.tripdesk.mcp;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

/** Video 4. Data a person can attach, or Claude can read, without a search. */
@Component
public class PolicyResources {

    @McpResource(uri = "tripdesk://policies/refunds", name = "refund-policy",
        description = "TripDesk's refund rules, by hours before departure", mimeType = "text/markdown")
    public String refunds() {
        return """
            # Refund rules
            - 48 hours or more before departure: full refund
            - Less than 48 hours: half
            """;
    }
}
