package fr.uvsq.mma.operators;

import java.util.ArrayList;
import java.util.List;

import fr.uvsq.mma.model.Row;
import fr.uvsq.mma.model.Table;

/**
 * Opérateur PROJECT - sélectionne des colonnes spécifiques.
 */
public class Project implements Operator {
    private final Operator input;
    private final List<String> columns;
    
    public Project(Operator input, List<String> columns) {
        this.input = input;
        this.columns = new ArrayList<>(columns);
    }
    
    @Override
    public Table execute() {
        Table inputTable = input.execute();
        
        // Vérifier que toutes les colonnes demandées existent
        for (String column : columns) {
            if (!inputTable.hasColumn(column)) {
                throw new IllegalArgumentException("Column '" + column + "' not found in table");
            }
        }
        
        // Créer la table résultat avec les colonnes sélectionnées
        Table result = new Table("project_result", columns);
        
        // Pour chaque ligne, extraire seulement les colonnes demandées
        for (Row inputRow : inputTable.getRows()) {
            List<String> projectedValues = new ArrayList<>();
            
            for (String column : columns) {
                int columnIndex = inputTable.getColumnIndex(column);
                projectedValues.add(inputRow.getValue(columnIndex));
            }
            
            result.addRow(projectedValues);
        }
        
        return result;
    }
}