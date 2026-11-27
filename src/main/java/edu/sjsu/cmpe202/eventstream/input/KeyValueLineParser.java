package edu.sjsu.cmpe202.eventstream.input;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class KeyValueLineParser implements LineParser {
    @Override
    public Optional<ParsedFields> parse(String line) {
        if (line == null || line.isBlank() || Character.isWhitespace(line.charAt(0))) {
            return Optional.empty();
        }

        Map<String, String> fields = new LinkedHashMap<>();
        int index = 0;

        while (index < line.length()) {
            int keyStart = index;
            while (index < line.length() && line.charAt(index) != '='
                    && !Character.isWhitespace(line.charAt(index))) {
                index++;
            }
            if (keyStart == index || index >= line.length() || line.charAt(index) != '=') {
                return Optional.empty();
            }

            String key = line.substring(keyStart, index++);
            if (fields.containsKey(key) || index >= line.length()) {
                return Optional.empty();
            }

            String value;
            if (line.charAt(index) == '"') {
                int valueStart = ++index;
                while (index < line.length() && line.charAt(index) != '"') {
                    index++;
                }
                if (index >= line.length()) {
                    return Optional.empty();
                }
                value = line.substring(valueStart, index++);
                if (index < line.length() && !Character.isWhitespace(line.charAt(index))) {
                    return Optional.empty();
                }
            } else {
                int valueStart = index;
                while (index < line.length() && !Character.isWhitespace(line.charAt(index))) {
                    index++;
                }
                if (valueStart == index) {
                    return Optional.empty();
                }
                value = line.substring(valueStart, index);
            }

            fields.put(key, value);
            while (index < line.length() && Character.isWhitespace(line.charAt(index))) {
                index++;
            }
        }

        if (fields.isEmpty() || !"ts".equals(fields.keySet().iterator().next())
                || fields.get("ts").isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ParsedFields(fields));
    }
}

