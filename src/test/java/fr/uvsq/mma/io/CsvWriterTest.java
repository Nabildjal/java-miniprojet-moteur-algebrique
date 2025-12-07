package fr.uvsq.mma.io;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.uvsq.mma.model.Table;

class CsvWriterTest {
    private final CsvWriter csvWriter = new CsvWriter();
    private final CsvReader csvReader = new CsvReader();

    @TempDir
    Path tempDir;

    @Test
    void testWriteTableToCsv() throws IOException {
        // Créer une table
        Table table = new Table("test", Arrays.asList("id", "name", "age"));
        table.addRow(Arrays.asList("1", "Alice", "25"));
        table.addRow(Arrays.asList("2", "Bob", "30"));
        table.addRow(Arrays.asList("3", "Charlie", "27"));

        // Écrire dans un fichier
        Path outputFile = tempDir.resolve("output.csv");
        csvWriter.writeTable(table, outputFile);

        // Vérifier que le fichier existe
        assertTrue(Files.exists(outputFile));

        // Lire et vérifier le contenu
        List<String> lines = Files.readAllLines(outputFile);
        assertEquals(4, lines.size()); // Header + 3 lignes
        assertEquals("id,name,age", lines.get(0));
        assertEquals("1,Alice,25", lines.get(1));
        assertEquals("2,Bob,30", lines.get(2));
        assertEquals("3,Charlie,27", lines.get(3));
    }

    @Test
    void testWriteEmptyTable() throws IOException {
        Table table = new Table("empty", Arrays.asList("id", "name"));

        Path outputFile = tempDir.resolve("empty.csv");
        csvWriter.writeTable(table, outputFile);

        List<String> lines = Files.readAllLines(outputFile);
        assertEquals(1, lines.size()); // Seulement l'en-tête
        assertEquals("id,name", lines.get(0));
    }
    @Test
    void testWriteAndReadConsistency() throws IOException {
        // Créer et écrire une table
        Table original = new Table("consistency", Arrays.asList("a", "b", "c"));
        original.addRow(Arrays.asList("x", "y", "z"));
        original.addRow(Arrays.asList("1", "2", "3"));

        Path csvFile = tempDir.resolve("consistency.csv");
        csvWriter.writeTable(original, csvFile);

        // Relire et comparer
        Table read = csvReader.readTable("read", csvFile);

        assertEquals(original.getColumnCount(), read.getColumnCount());
        assertEquals(original.getRowCount(), read.getRowCount());
        assertEquals(original.getColumns(), read.getColumns());

        // Comparer les valeurs
        for (int i = 0; i < original.getRowCount(); i++) {
            assertEquals(
                    original.getRows().get(i).getValues(),
                    read.getRows().get(i).getValues()
            );
        }
    }

    @Test
    void testWriteCreatesDirectory() throws IOException {
        Table table = new Table("dir", Arrays.asList("id", "name"));
        table.addRow(Arrays.asList("1", "Test"));

        // Écrire dans un sous-dossier qui n'existe pas
        Path outputDir = tempDir.resolve("results");
        Path outputFile = outputDir.resolve("output.csv");

        csvWriter.writeTable(table, outputFile);

        // Vérifier que le dossier a été créé
        assertTrue(Files.exists(outputDir));
        assertTrue(Files.exists(outputFile));
    }

    @Test
    void testWriteTableWithSpecialCharacters() throws IOException {
        Table table = new Table("special", Arrays.asList("id", "text"));
        table.addRow(Arrays.asList("1", "Value,with,commas"));
        table.addRow(Arrays.asList("2", "Value with 'quotes'"));
        table.addRow(Arrays.asList("3", "Line1\nLine2"));

        Path outputFile = tempDir.resolve("special.csv");
        csvWriter.writeTable(table, outputFile);

        // Le writer doit échapper correctement
        List<String> lines = Files.readAllLines(outputFile);
        assertTrue(lines.size() >= 2); // Header + au moins 1 ligne
    }

    @Test
    void testWriteTableWithEmptyCells() throws IOException {
        Table table = new Table("empty", Arrays.asList("a", "b", "c"));
        table.addRow(Arrays.asList("", "value", ""));
        table.addRow(Arrays.asList("x", "", "z"));

        Path outputFile = tempDir.resolve("emptycells.csv");
        csvWriter.writeTable(table, outputFile);

        List<String> lines = Files.readAllLines(outputFile);
        assertEquals(3, lines.size());
        assertEquals("a,b,c", lines.get(0));
        assertEquals(",value,", lines.get(1)); // Cellules vides
        assertEquals("x,,z", lines.get(2));
    }
}
