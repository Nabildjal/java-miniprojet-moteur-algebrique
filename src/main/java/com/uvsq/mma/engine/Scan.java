package com.uvsq.mma.engine;

import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Opérateur Scan : lit un fichier CSV et produit une Table.
 */
public class Scan extends Operator {

    private final String filePath;

    public Scan(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public Table execute() {
        try {
            // Lecture depuis le dossier resources si le fichier est intégré au projet
            InputStream resourceStream = getClass().getClassLoader().getResourceAsStream(filePath);

            if (resourceStream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(resourceStream))) {
                    return readCsv(reader);
                }
            }

            // Lecture depuis un fichier local (externe)
            Path localPath = Path.of(filePath);
            if (Files.exists(localPath)) {
                try (BufferedReader reader = Files.newBufferedReader(localPath)) {
                    return readCsv(reader);
                }
            }

            throw new IOException("Fichier introuvable : " + filePath);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV : " + filePath, e);
        }
    }

    /**
     * Lit le contenu du CSV et le transforme en Table.
     */
    private Table readCsv(BufferedReader reader) throws IOException {
        String headerLine = reader.readLine();
        if (headerLine == null) {
            throw new IOException("Fichier vide : " + filePath);
        }

        List<String> columns = Arrays.asList(headerLine.split(","));
        Table table = new Table(columns);

        String line;
        while ((line = reader.readLine()) != null) {
            String[] values = line.split(",");
            Map<String, String> rowValues = new LinkedHashMap<>();
            for (int i = 0; i < columns.size() && i < values.length; i++) {
                rowValues.put(columns.get(i), values[i]);
            }
            table.addRow(new Row(rowValues));
        }

        return table;
    }
}
