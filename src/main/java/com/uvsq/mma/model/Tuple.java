package com.uvsq.mma.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Représente une ligne (tuple) d'une table.
 */
public class Tuple {

    private final Map<String, String> values;

    public Tuple(Map<String, String> values) {
        this.values = new HashMap<>(values);
    }

    public String getValue(String column) {
        return values.get(column);
    }

    public Map<String, String> getValues() {
        return new HashMap<>(values);
    }

    /** Crée un nouveau tuple contenant uniquement certaines colonnes (pour PROJECT). */
    public Tuple project(List<String> columns) {
        Map<String, String> projected = new HashMap<>();
        for (String col : columns) {
            projected.put(col, values.get(col));
        }
        return new Tuple(projected);
    }

    /** Crée un tuple fusionné avec un autre (pour JOIN). */
    public Tuple join(Tuple other) {
        Map<String, String> merged = new HashMap<>(this.values);
        merged.putAll(other.values);
        return new Tuple(merged);
    }

    /** Sérialise le tuple au format CSV. */
    public String toCsv(List<String> columns) {
        return columns.stream()
                .map(col -> values.getOrDefault(col, ""))
                .collect(Collectors.joining(","));
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
