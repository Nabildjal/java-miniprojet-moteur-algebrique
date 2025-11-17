package fr.uvsq.mma.model;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RowTest {
    
    @Test
    void testRowCreation() {
        List<String> values = Arrays.asList("1", "Alice", "25");
        Row row = new Row(values);
        
        assertEquals(3, row.size());
        assertEquals("Alice", row.getValue(1));
    }
    
    @Test
    void testRowGetValues() {
        List<String> values = Arrays.asList("1", "Alice");
        Row row = new Row(values);
        
        List<String> returnedValues = row.getValues();
        assertEquals(2, returnedValues.size());
        assertEquals("Alice", returnedValues.get(1));
    }
    
    @Test
    void testRowToString() {
        List<String> values = Arrays.asList("1", "Alice", "25");
        Row row = new Row(values);
        
        assertEquals("1,Alice,25", row.toString());
    }
    
    @Test
    void testRowGetValueThrowsForInvalidIndex() {
        List<String> values = Arrays.asList("1", "Alice");
        Row row = new Row(values);
        
        assertThrows(IllegalArgumentException.class, () -> {
            row.getValue(5); // Index invalide
        });
    }
    
    @Test
    void testRowEquality() {
        Row row1 = new Row(Arrays.asList("1", "Alice"));
        Row row2 = new Row(Arrays.asList("1", "Alice"));
        Row row3 = new Row(Arrays.asList("2", "Bob"));
        
        assertEquals(row1, row2);
        assertNotEquals(row1, row3);
    }
}