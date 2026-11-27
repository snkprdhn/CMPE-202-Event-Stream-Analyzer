package edu.sjsu.cmpe202.eventstream.input;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ParsedFields {
    private final Map<String, String> values;

    public ParsedFields(Map<String, String> values) {
        this.values = Map.copyOf(new LinkedHashMap<>(values));
    }

    public boolean contains(String key) {
        return values.containsKey(key);
    }

    public String get(String key) {
        return values.get(key);
    }
}

