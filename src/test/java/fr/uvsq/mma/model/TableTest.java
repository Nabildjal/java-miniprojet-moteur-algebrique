package fr.uvsq.mma.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TableTest {
    private Table table;
    
    @BeforeEach
    void setUp() {
        List<String> columns = Arrays.asList("id", "name", "age");
        table = new Table("users", columns);
    }
    
    @Test
    void testTableCreation() {
        assertEquals("users", table.getName());
        assertEquals(3, table.getColumnCount());
        assertEquals(0, table.getRowCount());
    }
    
    @Test
    void testHasColumn() {
        assertTrue(table.hasColumn("name"));
        assertTrue(table.hasColumn("age"));
        assertFalse(table.hasColumn("invalid_column"));
    }
    
    @Test
    void testGetColumnIndex() {
        assertEquals(1, table.getColumnIndex("name"));
        assertEquals(2, table.getColumnIndex("age"));
    }
    
    @Test
    void testGetColumnIndexThrowsForInvalidColumn() {
        assertThrows(IllegalArgumentException.class, () -> {
            table.getColumnIndex("invalid_column");
        });
    }
    
    @Test
    void testAddValidRow() {
        table.addRow(Arrays.asList("1", "Alice", "25"));
        assertEquals(1, table.getRowCount());
        
        Row firstRow = table.getRows().get(0);
        assertEquals("Alice", firstRow.getValue(1));
    }
    
    @Test
    void testAddRowWithWrongSizeThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            table.addRow(Arrays.asList("1", "Alice")); // Manque age
        });
    }
    
    @Test
    void testAddMultipleRows() {
        table.addRow(Arrays.asList("1", "Alice", "25"));
        table.addRow(Arrays.asList("2", "Bob", "30"));
        
        assertEquals(2, table.getRowCount());
        assertEquals("Bob", table.getRows().get(1).getValue(1));
    }
}