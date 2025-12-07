package fr.uvsq.mma.io;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.uvsq.mma.model.Table;

class CsvReaderTest {
    private final CsvReader csvReader = new CsvReader();

    @TempDir
    Path tempDir;

    @Test
    void testReadValidCsv() throws IOException {
        // Créer un fichier CSV de test
        String csvContent = "id,name,age\n1,Alice,25\n2,Bob,30\n3,Charlie,27";
        Path csvFile = tempDir.resolve("test.csv");
        Files.writeString(csvFile, csvContent);

        // Lire le CSV
        Table table = csvReader.readTable("users", csvFile);

        // Vérifications
        assertEquals("users", table.getName());
        assertEquals(3, table.getColumnCount());
        assertEquals(3, table.getRowCount());
        assertEquals("Alice", table.getRows().get(0).getValue(1));
        assertEquals("30", table.getRows().get(1).getValue(2));
    }

    @Test
    void testReadCsvWithQuotes() throws IOException {
        String csvContent = "id,name,age\n1,'Alice Smith',25\n2,'Bob Johnson',30";
        Path csvFile = tempDir.resolve("quotes.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("quoted", csvFile);

        assertEquals(2, table.getRowCount());
        assertEquals("Alice Smith", table.getRows().get(0).getValue(1)); // Sans quotes
        assertEquals("Bob Johnson", table.getRows().get(1).getValue(1));
    }

    @Test
    void testReadCsvWithSpaces() throws IOException {
        String csvContent = "id, name , age \n1, Alice , 25 \n2, Bob , 30 ";
        Path csvFile = tempDir.resolve("spaces.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("spaced", csvFile);

        assertEquals(2, table.getRowCount());
        assertEquals("Alice", table.getRows().get(0).getValue(1)); // Espaces trimmed
        assertEquals("25", table.getRows().get(0).getValue(2));
    }

    @Test
    void testReadEmptyCsvThrowsException() throws IOException {
        Path emptyFile = tempDir.resolve("empty.csv");
        Files.writeString(emptyFile, "");

        assertThrows(IOException.class, () -> {
            csvReader.readTable("empty", emptyFile);
        });
    }
    @Test
    void testReadCsvOnlyHeader() throws IOException {
        String csvContent = "id,name,age";
        Path csvFile = tempDir.resolve("header.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("header", csvFile);

        assertEquals(3, table.getColumnCount());
        assertEquals(0, table.getRowCount());
        assertEquals("id", table.getColumns().get(0));
        assertEquals("name", table.getColumns().get(1));
        assertEquals("age", table.getColumns().get(2));
    }

    @Test
    void testReadCsvWithNormalValues() throws IOException {
        String csvContent = "id,name,age\n1,Alice,25\n2,Bob,30\n3,Charlie,27";
        Path csvFile = tempDir.resolve("normal.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("normal", csvFile);

        assertEquals(3, table.getRowCount());
        assertEquals("Alice", table.getRows().get(0).getValue(1));
        assertEquals("30", table.getRows().get(1).getValue(2));
    }



    @Test
    void testReadCsvWithSpecialCharacters() throws IOException {
        String csvContent = "id,name,city\n1,André,Paris\n2,Maria,São Paulo\n3,Ivan,Москва";
        Path csvFile = tempDir.resolve("special.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("special", csvFile);

        assertEquals(3, table.getRowCount());
        assertEquals("André", table.getRows().get(0).getValue(1));
        assertEquals("São Paulo", table.getRows().get(1).getValue(2));
    }

    @Test
    void testReadCsvWithTrailingNewline() throws IOException {
        String csvContent = "id,name,age\n1,Alice,25\n2,Bob,30\n";
        Path csvFile = tempDir.resolve("trailing.csv");
        Files.writeString(csvFile, csvContent);

        Table table = csvReader.readTable("trailing", csvFile);

        assertEquals(2, table.getRowCount()); // Ignore la ligne vide
    }
}
