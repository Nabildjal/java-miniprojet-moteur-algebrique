package fr.uvsq.mma.operators;

import java.util.function.Predicate;

import fr.uvsq.mma.model.Row;
import fr.uvsq.mma.model.Table;

/**
 * Opérateur SELECT - filtre les lignes selon un prédicat.
 * Approche fonctionnelle avec Predicate.
 */
public class Select implements Operator {
    private final Operator input;
    private final String columnName;
    private final String operator;
    private final String value;
    
    public Select(Operator input, String columnName, String operator, String value) {
        this.input = input;
        this.columnName = columnName;
        this.operator = operator;
        this.value = value;
    }
    
    @Override
    public Table execute() {
        Table inputTable = input.execute();
        
        // Vérifier que la colonne existe
        if (!inputTable.hasColumn(columnName)) {
            throw new IllegalArgumentException("Column '" + columnName + "' not found in table");
        }
        
        int columnIndex = inputTable.getColumnIndex(columnName);
        Predicate<Row> predicate = createPredicate(columnIndex);
        
        Table result = new Table("select_result", inputTable.getColumns());
        
        for (Row row : inputTable.getRows()) {
            if (predicate.test(row)) {
                result.addRow(row.getValues());
            }
        }
        
        return result;
    }
    
    private Predicate<Row> createPredicate(int columnIndex) {
        return row -> {
            String cellValue = row.getValue(columnIndex);
            
            switch (operator) {
                case "=":
                    return cellValue.equals(value);
                case "<":
                    return tryCompareNumbers(cellValue, value) < 0;
                case ">":
                    return tryCompareNumbers(cellValue, value) > 0;
                default:
                    throw new IllegalArgumentException("Unsupported operator: " + operator);
            }
        };
    }
    
    private int tryCompareNumbers(String a, String b) {
        try {
            double numA = Double.parseDouble(a);
            double numB = Double.parseDouble(b);
            return Double.compare(numA, numB);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cannot compare non-numeric values with < or >: " + a + " and " + b);
        }
    }
}