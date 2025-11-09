package com.uvsq.mma.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Table {
    private final List<String> columns;
    private final List<Row> rows;

    public Table(List<String> columns) {
        this.columns = new ArrayList<>(columns);
        this.rows = new ArrayList<>();
    }

    public Table(List<String> columns, List<Row> rows) {
        this.columns = new ArrayList<>(columns);
        this.rows = new ArrayList<>(rows);
    }

    public List<String> getColumns() {
        return Collections.unmodifiableList(columns);
    }

    public List<Row> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public void addRow(Row row) {
        rows.add(row);
    }

    public Table project(List<String> selectedColumns) {
        Table projected = new Table(selectedColumns);
        for (Row row : rows) {
            var newValues = selectedColumns.stream()
                    .collect(Collectors.toMap(c -> c, row::get));
            projected.addRow(new Row(newValues));
        }
        return projected;
    }

    public Table filter(Predicate<Row> predicate) {
        Table filtered = new Table(columns);
        rows.stream()
                .filter(predicate)
                .forEach(filtered::addRow);
        return filtered;
    }

    // ✅ Méthode join avec accolades conformes au style
    public Table join(Table right, String leftKey, String rightKey) {
        List<String> newColumns = new ArrayList<>(this.columns);
        newColumns.addAll(
                right.columns.stream()
                        .filter(c -> !c.equals(rightKey))
                        .collect(Collectors.toList())
        );

        Table result = new Table(newColumns);

        for (Row leftRow : this.rows) {
            for (Row rightRow : right.rows) {
                if (leftRow.get(leftKey).equals(rightRow.get(rightKey))) {
                    Map<String, String> merged = new java.util.LinkedHashMap<>(leftRow.getValues());
                    rightRow.getValues().forEach((k, v) -> {
                        if (!k.equals(rightKey)) {
                            merged.put(k, v);
                        }
                    });
                    result.addRow(new Row(merged));
                }
            }
        }
        return result;
    }

    // ✅ Méthode isEmpty
    public boolean isEmpty() {
        return rows == null || rows.isEmpty();
    }

    public int size() {
        return rows.size();
    }

    @Override
    public String toString() {
        return "Table{" +
                "columns=" + columns +
                ", rows=" + rows +
                '}';
    }
}
