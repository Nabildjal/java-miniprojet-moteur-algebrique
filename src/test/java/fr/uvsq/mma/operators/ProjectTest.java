package fr.uvsq.mma.operators;

import fr.uvsq.mma.model.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {
    private Table testTable;

    @BeforeEach
    void setUp() {
        testTable = new Table("test", Arrays.asList("id", "name", "age", "city"));
        testTable.addRow(Arrays.asList("1", "Alice", "25", "Paris"));
        testTable.addRow(Arrays.asList("2", "Bob", "30", "Lyon"));
    }

    @Test
    void testProjectSingleColumn() {
        Scan scan = new Scan(testTable);
        Project project = new Project(scan, Arrays.asList("name"));
        Table result = project.execute();

        assertEquals(1, result.getColumnCount());
        assertEquals("name", result.getColumns().get(0));
        assertEquals(2, result.getRowCount());
    }

    @Test
    void testProjectMultipleColumns() {
        Scan scan = new Scan(testTable);
        Project project = new Project(scan, Arrays.asList("name", "age"));
        Table result = project.execute();

        assertEquals(2, result.getColumnCount());
        assertEquals("Alice", result.getRows().get(0).getValue(0));
        assertEquals("25", result.getRows().get(0).getValue(1));
    }

    @Test
    void testProjectInvalidColumnThrowsException() {
        Scan scan = new Scan(testTable);
        Project project = new Project(scan, Arrays.asList("invalid"));

        assertThrows(IllegalArgumentException.class, project::execute);
    }
}