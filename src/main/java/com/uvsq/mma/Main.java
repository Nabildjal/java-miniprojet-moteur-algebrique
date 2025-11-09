package com.uvsq.mma;

import com.uvsq.mma.io.CsvUtils;
import com.uvsq.mma.model.Row;
import com.uvsq.mma.model.Table;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Classe principale pour exécuter le mini moteur algébrique.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("=== TD4 Mini Moteur Algébrique ===");

        // Définition des colonnes
        List<String> columns = List.of("id", "nom", "age");
        Table table = new Table(columns);

        // ✅ Création correcte des lignes avec des objets Row
        table.addRow(new Row(Map.of("id", "1", "nom", "Alice", "age", "22")));
        table.addRow(new Row(Map.of("id", "2", "nom", "Bob", "age", "25")));

        // Sauvegarde au format CSV
        File outFile = new File("results/output.csv");
        CsvUtils.writeTableToCsv(table, outFile);

        System.out.println("✅ Table écrite dans : " + outFile.getAbsolutePath());
    }
}
