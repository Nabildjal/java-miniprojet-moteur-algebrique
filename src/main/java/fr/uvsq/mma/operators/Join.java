package fr.uvsq.mma.operators;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import fr.uvsq.mma.model.Row;
import fr.uvsq.mma.model.Table;


public class Join implements Operator {
    private final Operator left;
    private final Operator right;
    private final String leftColumn;
    private final String rightColumn;
    
    public Join(Operator left, Operator right, String leftColumn, String rightColumn) {
        this.left = left;
        this.right = right;
        this.leftColumn = leftColumn;
        this.rightColumn = rightColumn;
    }
    
    @Override
    public Table execute() {
        Table leftTable = left.execute();
        Table rightTable = right.execute();
        
        
        if (!leftTable.hasColumn(leftColumn)) {
            throw new IllegalArgumentException("Left column '" + leftColumn + "' not found");
        }
        if (!rightTable.hasColumn(rightColumn)) {
            throw new IllegalArgumentException("Right column '" + rightColumn + "' not found");
        }
        
        int leftColumnIndex = leftTable.getColumnIndex(leftColumn);
        int rightColumnIndex = rightTable.getColumnIndex(rightColumn);
        
        
        List<String> resultColumns = createResultColumns(leftTable, rightTable);
        Table result = new Table("join_result", resultColumns);
        

        for (Row leftRow : leftTable.getRows()) {
            String leftValue = leftRow.getValue(leftColumnIndex);
            
            for (Row rightRow : rightTable.getRows()) {
                String rightValue = rightRow.getValue(rightColumnIndex);
                
                if (leftValue.equals(rightValue)) {
                    
                    Row joinedRow = mergeRows(leftRow, rightRow, rightColumnIndex);
                    result.addRow(joinedRow.getValues());
                }
            }
        }
        
        return result;
    }
    
   private List<String> createResultColumns(Table leftTable, Table rightTable) {
    List<String> columns = new ArrayList<>();
    Set<String> columnNames = new HashSet<>();
    
    
    for (String leftCol : leftTable.getColumns()) {
        String colName = leftCol;
        if (rightTable.hasColumn(leftCol)) {
            colName = "left." + leftCol;
        }
        columns.add(colName);
        columnNames.add(colName.toLowerCase());
    }
    
    
    for (String rightCol : rightTable.getColumns()) {
        if (!rightCol.equals(rightColumn)) {
            String colName = rightCol;
            
            if (leftTable.hasColumn(rightCol)) {
                colName = "right." + rightCol; 
            }
            columns.add(colName);
        }
    }
    
    return columns;
}
    
    private Row mergeRows(Row leftRow, Row rightRow, int skipColumnIndex) {
    List<String> mergedValues = new ArrayList<>();
    

    for (int i = 0; i < leftRow.size(); i++) {
        mergedValues.add(leftRow.getValue(i));
    }
    

    for (int i = 0; i < rightRow.size(); i++) {
        if (i != skipColumnIndex) {
            mergedValues.add(rightRow.getValue(i));
        }
    }
    
    return new Row(mergedValues);
}
}
