package com.uvsq.mma.io;

import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utilitaire pour écrire une table au format CSV.
 */
public final class CsvUtils {

    private CsvUtils() {
        // Classe utilitaire, pas d'instanciation
    }

    /**
     * Écrit une table dans un fichier CSV.
     *
     * @param table   table à écrire
     * @param outFile fichier de sortie
     */
    public static void writeTableToCsv(Table table, File outFile) throws IOException {
        // Crée le dossier parent si nécessaire
        File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outFile))) {
            // Écrire les en-têtes
            writer.write(String.join(",", table.getColumns()));
            writer.newLine();

            // Écrire les lignes
            for (Row row : table.getRows()) {
                List<String> values = table.getColumns().stream()
                        .map(col -> {
                            Map<String, String> vals = row.getValues();
                            String v = vals.get(col);
                            return v == null ? "" : v;
                        })
                        .collect(Collectors.toList());
                writer.write(String.join(",", values));
                writer.newLine();
            }
        }
    }
}
