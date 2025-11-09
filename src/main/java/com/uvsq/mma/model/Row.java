package com.uvsq.mma.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Row {
    private final Map<String, String> values;

    public Row(Map<String, String> values) {
        this.values = new HashMap<>(values);
    }

    public String get(String column) {
        return values.get(column);
    }

    public Map<String, String> getValues() {
        return Collections.unmodifiableMap(values);
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
