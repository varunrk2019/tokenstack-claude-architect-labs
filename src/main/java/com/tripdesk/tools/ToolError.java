package com.tripdesk.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tripdesk.agent.ToolOutcome;

/** Video 3. An error Claude can act on: what kind, whether to retry, what happened, what to do next. */
public record ToolError(Category errorCategory, boolean isRetryable, String message, String nextStep) {

    public enum Category { TRANSIENT, VALIDATION, BUSINESS, PERMISSION }

    private static final ObjectMapper JSON = new ObjectMapper();

    public static ToolError badInput(String message, String nextStep) {
        return new ToolError(Category.VALIDATION, false, message, nextStep);
    }

    public static ToolError tryAgain(String message, String nextStep) {
        return new ToolError(Category.TRANSIENT, true, message, nextStep);
    }

    public static ToolError notAllowed(String message, String nextStep) {
        return new ToolError(Category.BUSINESS, false, message, nextStep);
    }

    public ToolOutcome toOutcome() {
        try {
            return ToolOutcome.error(JSON.writeValueAsString(this));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
