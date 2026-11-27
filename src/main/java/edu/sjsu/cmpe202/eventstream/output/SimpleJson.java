package edu.sjsu.cmpe202.eventstream.output;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.Map;

public final class SimpleJson {
    private SimpleJson() {
    }

    public static String toJson(Object value) {
        StringBuilder result = new StringBuilder();
        append(value, result, 0);
        return result.toString();
    }

    private static void append(Object value, StringBuilder result, int indent) {
        if (value == null) {
            result.append("null");
        } else if (value instanceof String string) {
            appendString(string, result);
        } else if (value instanceof Map<?, ?> map) {
            appendMap(map, result, indent);
        } else if (value instanceof Iterable<?> items) {
            appendList(items, result, indent);
        } else if (value instanceof BigDecimal decimal) {
            result.append(decimal.toPlainString());
        } else if (value instanceof Number || value instanceof Boolean) {
            result.append(value);
        } else {
            throw new IllegalArgumentException("unsupported JSON value: " + value.getClass());
        }
    }

    private static void appendMap(Map<?, ?> map, StringBuilder result, int indent) {
        if (map.isEmpty()) {
            result.append("{}");
            return;
        }
        result.append("{\n");
        Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<?, ?> entry = iterator.next();
            spaces(result, indent + 2);
            appendString(entry.getKey().toString(), result);
            result.append(": ");
            append(entry.getValue(), result, indent + 2);
            if (iterator.hasNext()) {
                result.append(',');
            }
            result.append('\n');
        }
        spaces(result, indent);
        result.append('}');
    }

    private static void appendList(Iterable<?> items, StringBuilder result, int indent) {
        Iterator<?> iterator = items.iterator();
        if (!iterator.hasNext()) {
            result.append("[]");
            return;
        }
        result.append("[\n");
        while (iterator.hasNext()) {
            spaces(result, indent + 2);
            append(iterator.next(), result, indent + 2);
            if (iterator.hasNext()) {
                result.append(',');
            }
            result.append('\n');
        }
        spaces(result, indent);
        result.append(']');
    }

    private static void appendString(String value, StringBuilder result) {
        result.append('"');
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (character < 32) {
                        result.append(String.format("\\u%04x", (int) character));
                    } else {
                        result.append(character);
                    }
                }
            }
        }
        result.append('"');
    }

    private static void spaces(StringBuilder result, int count) {
        result.append(" ".repeat(count));
    }
}

