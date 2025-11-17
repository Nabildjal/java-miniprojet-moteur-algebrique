package fr.uvsq.mma.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import fr.uvsq.mma.model.Table;

/**
 * Lit les fichiers CSV et crée des objets Table.
 */
public class CsvReader {
    
    public Table readTable(String tableName, Path csvPath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            // Lire l'en-tête (première ligne)
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IOException("Empty CSV file: " + csvPath);
            }
            
            List<String> columns = parseCsvLine(headerLine);
            Table table = new Table(tableName, columns);
            
            // Lire les données
            String dataLine;
            while ((dataLine = reader.readLine()) != null) {
                List<String> values = parseCsvLine(dataLine);
                table.addRow(values);
            }
            
            return table;
        }
    }
    
    private List<String> parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        String[] parts = line.split(",");
        
        for (String part : parts) {
            // Nettoyer les espaces et guillemets
            String cleaned = part.trim();
            if (cleaned.startsWith("'") && cleaned.endsWith("'")) {
                cleaned = cleaned.substring(1, cleaned.length() - 1);
            }
            values.add(cleaned);
        }
        
        return values;
    }
}