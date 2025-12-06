package fr.uvsq.mma.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Table {
    private final String name;
    private final List<String> columns;
    private final List<Row> rows;
    
    public Table(String name, List<String> columns) {
        this.name = Objects.requireNonNull(name, "Table name cannot be null");
        this.columns = new ArrayList<>(Objects.requireNonNull(columns, "Columns cannot be null"));
        this.rows = new ArrayList<>();
    }
    
    public void addRow(Row row) {
        if (row.size() != columns.size()) {
            throw new IllegalArgumentException(
                String.format("Row size (%d) must match number of columns (%d)", 
                    row.size(), columns.size()));
        }
        rows.add(row);
    }
    
    public void addRow(List<String> values) {
        addRow(new Row(values));
    }
    
    
    public List<Row> getRows() {
        return new ArrayList<>(rows); 
    }
    
    public String getName() { return name; }
    public List<String> getColumns() { return Collections.unmodifiableList(columns); }
    
    public int getColumnIndex(String columnName) {
    for (int i = 0; i < columns.size(); i++) {
        if (columns.get(i).equalsIgnoreCase(columnName)) {
            return i;
        }
    }
    throw new IllegalArgumentException("Column not found: " + columnName);
}
    
    public boolean hasColumn(String columnName) {
    for (String col : columns) {
        if (col.equalsIgnoreCase(columnName)) {
            return true;
        }
    }
    return false;
}
    
    public int getRowCount() {
        return rows.size();
    }
    
    public int getColumnCount() {
        return columns.size();
    }
    
    @Override
    public String toString() {
        return String.format("Table{name='%s', columns=%s, rows=%d}", 
            name, columns, rows.size());
    }
}