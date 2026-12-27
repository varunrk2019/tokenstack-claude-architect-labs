package com.tripdesk.context;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** Exact facts, kept outside the chat history, sent with every request. */
public class CaseFacts {

    private final Map<String, String> facts = new LinkedHashMap<>();

    public CaseFacts put(String key, String value) {
        facts.put(key, value);
        return this;
    }

    public String toPrompt() {
        return facts.entrySet().stream()
            .map(e -> e.getKey() + ": " + e.getValue())
            .collect(Collectors.joining("\n", "<case_facts>\n", "\n</case_facts>"));
    }
}
