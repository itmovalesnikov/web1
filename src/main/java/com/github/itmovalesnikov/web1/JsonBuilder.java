package com.github.itmovalesnikov.web1;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.List;

public class JsonBuilder {
    private final Map<String, Object> map;

    public JsonBuilder() {
        this.map = new TreeMap<>();
    }

    public JsonBuilder add(String key, Object value) {
        map.put(key, value);
        return this;
    }

    public String build() {
        return map.entrySet().stream()
                .map(entry -> "\"" + escape(entry.getKey()) + "\":" + formatValue(entry.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }

    private String formatValue(Object value) {
        if (value == null)
            return "null";
        if (value instanceof Number || value instanceof Boolean)
            return value.toString();
        if (value instanceof String)
            return "\"" + escape((String) value) + "\"";
        if (value instanceof JsonBuilder)
            return ((JsonBuilder) value).build();
        if (value instanceof List<?>)
            return formatList((List<?>) value);
        return "\"" + escape(value.toString()) + "\"";
    }

    private String formatList(List<?> list) {
        return list.stream()
                .map(this::formatValue)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
