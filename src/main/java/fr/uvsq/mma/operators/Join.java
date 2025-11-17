package fr.uvsq.mma.operators;

import java.util.ArrayList;
import java.util.List;

import fr.uvsq.mma.model.Row;
import fr.uvsq.mma.model.Table;

/**
 * Opérateur JOIN - effectue une équi-jointure entre deux tables.
 */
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
        
        // Vérifier que les colonnes de jointure existent
        if (!leftTable.hasColumn(leftColumn)) {
            throw new IllegalArgumentException("Left column '" + leftColumn + "' not found");
        }
        if (!rightTable.hasColumn(rightColumn)) {
            throw new IllegalArgumentException("Right column '" + rightColumn + "' not found");
        }
        
        int leftColumnIndex = leftTable.getColumnIndex(leftColumn);
        int rightColumnIndex = rightTable.getColumnIndex(rightColumn);
        
        // Créer les noms de colonnes pour la table résultat
        List<String> resultColumns = createResultColumns(leftTable, rightTable);
        Table result = new Table("join_result", resultColumns);
        
        // Effectuer la jointure nested loop
        for (Row leftRow : leftTable.getRows()) {
            String leftValue = leftRow.getValue(leftColumnIndex);
            
            for (Row rightRow : rightTable.getRows()) {
                String rightValue = rightRow.getValue(rightColumnIndex);
                
                if (leftValue.equals(rightValue)) {
                    // Fusionner les lignes
                    Row joinedRow = mergeRows(leftRow, rightRow, rightColumnIndex);
                    result.addRow(joinedRow.getValues());
                }
            }
        }
        
        return result;
    }
    
    private List<String> createResultColumns(Table leftTable, Table rightTable) {
        List<String> columns = new ArrayList<>();
        
        // Ajouter toutes les colonnes de la table gauche
        columns.addAll(leftTable.getColumns());
        
        // Ajouter les colonnes de la table droite (sauf la colonne de jointure)
        for (String rightColumn : rightTable.getColumns()) {
            if (!rightColumn.equals(rightColumn)) {
                columns.add(rightColumn);
            }
        }
        
        return columns;
    }
    
    private Row mergeRows(Row leftRow, Row rightRow, int skipColumnIndex) {
        List<String> mergedValues = new ArrayList<>();
        
        // Ajouter toutes les valeurs de la ligne gauche
        mergedValues.addAll(leftRow.getValues());
        
        // Ajouter les valeurs de la ligne droite (sauf la colonne de jointure dupliquée)
        for (int i = 0; i < rightRow.size(); i++) {
            if (i != skipColumnIndex) {
                mergedValues.add(rightRow.getValue(i));
            }
        }
        
        return new Row(mergedValues);
    }
}