package com.tripdesk.mcp;

import org.springframework.stereotype.Component;

/** Video 4. Data a person can attach, or Claude can read, without a search. */
@Component
public class PolicyResources {

    // LAB 4: make this a resource at tripdesk://policies/refunds.
    public String refunds() {
        return """
            # Refund rules
            - 48 hours or more before departure: full refund
            - Less than 48 hours: half
            """;
    }
}
