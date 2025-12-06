package fr.uvsq.mma.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Row {
    private final List<String> values;
    
    public Row(List<String> values) {
        this.values = new ArrayList<>(Objects.requireNonNull(values, "Values cannot be null"));
    }
    
    public String getValue(int index) {
        if (index < 0 || index >= values.size()) {
            throw new IllegalArgumentException("Invalid column index: " + index);
        }
        return values.get(index);
    }
    
    // CORRECTION : Retourne une copie modifiable
    public List<String> getValues() {
        return new ArrayList<>(values); // Copie modifiable
    }
    
    public int size() {
        return values.size();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) { return true;}
        if (o == null || getClass() != o.getClass()) { return false; }
        Row row = (Row) o;
        return Objects.equals(values, row.values);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(values);
    }
    
    @Override
    public String toString() {
        return String.join(",", values);
    }
}
