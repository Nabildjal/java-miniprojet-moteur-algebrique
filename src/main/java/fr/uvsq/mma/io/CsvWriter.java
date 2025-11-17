package fr.uvsq.mma.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import fr.uvsq.mma.model.Row;
import fr.uvsq.mma.model.Table;

/**
 * Écrit les tables dans des fichiers CSV.
 */
public class CsvWriter {
    
    public void writeTable(Table table, Path outputPath) throws IOException {
        // Créer le dossier results s'il n'existe pas
        Path parentDir = outputPath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }
        
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            // Écrire l'en-tête
            List<String> columns = table.getColumns();
            writer.write(String.join(",", columns));
            writer.newLine();
            
            // Écrire les données
            for (Row row : table.getRows()) {
                writer.write(row.toString()); // Row.toString() retourne déjà les valeurs séparées par des virgules
                writer.newLine();
            }
        }
    }
}