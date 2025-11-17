package fr.uvsq.mma.operators;

import fr.uvsq.mma.model.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class SelectTest {
    private Table testTable;
    
    @BeforeEach
    void setUp() {
        testTable = new Table("users", Arrays.asList("id", "name", "age"));
        testTable.addRow(Arrays.asList("1", "Alice", "22"));
        testTable.addRow(Arrays.asList("2", "Bob", "30"));
        testTable.addRow(Arrays.asList("3", "Charlie", "22"));
        testTable.addRow(Arrays.asList("4", "David", "19"));
    }
    
    @Test
    void testSelectWithEquals() {
        Scan scan = new Scan(testTable);
        Select select = new Select(scan, "age", "=", "22");
        
        Table result = select.execute();
        
        assertEquals(2, result.getRowCount()); // Alice et Charlie ont 22 ans
        assertEquals("Alice", result.getRows().get(0).getValue(1));
        assertEquals("Charlie", result.getRows().get(1).getValue(1));
    }
    
    @Test
    void testSelectWithLessThan() {
        Scan scan = new Scan(testTable);
        Select select = new Select(scan, "age", "<", "25");
        
        Table result = select.execute();
        
        assertEquals(3, result.getRowCount()); // Alice(22), Charlie(22), David(19)
    }
    
    @Test
    void testSelectWithGreaterThan() {
        Scan scan = new Scan(testTable);
        Select select = new Select(scan, "age", ">", "25");
        
        Table result = select.execute();
        
        assertEquals(1, result.getRowCount()); // Seulement Bob(30)
    }
    
    @Test
    void testSelectWithInvalidColumnThrowsException() {
        Scan scan = new Scan(testTable);
        Select select = new Select(scan, "invalid_column", "=", "22");
        
        assertThrows(IllegalArgumentException.class, select::execute);
    }
}