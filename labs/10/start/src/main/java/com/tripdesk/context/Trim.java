package com.tripdesk.context;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Keep the fields the task needs, drop the rest before Claude sees them. */
public final class Trim {

    private Trim() {}

    public static Map<String, Object> keep(Map<String, Object> record, List<String> fields) {
        // TODO: return only these fields
        return record;
    }
}
