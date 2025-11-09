package com.uvsq.mma.model;

import com.uvsq.mma.engine.Join;
import com.uvsq.mma.engine.Project;
import com.uvsq.mma.engine.Operator;
import com.uvsq.mma.engine.TableOperatorWrapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TableRowTest {

    @Test
    void testProjectAndJoin() {
        var row1 = new Row(Map.of("id", "1", "name", "Alice", "age", "22"));
        var row2 = new Row(Map.of("id", "2", "name", "Bob", "age", "30"));
        var leftTable = new Table(List.of("id", "name", "age"), List.of(row1, row2));

        // ✅ Projection
        Operator projectOp = new Project(new TableOperatorWrapper(leftTable), List.of("name", "age"));
        Table projected = projectOp.execute();

        assertEquals(List.of("name", "age"), projected.getColumns());
        assertEquals(2, projected.getRows().size());
        assertEquals("Alice", projected.getRows().get(0).get("name"));

        // ✅ Jointure
        var order1 = new Row(Map.of("order_id", "10", "user_id", "1", "amount", "100"));
        var orders = new Table(List.of("order_id", "user_id", "amount"), List.of(order1));

        Operator joinOp = new Join(
                new TableOperatorWrapper(leftTable),
                new TableOperatorWrapper(orders),
                "id",
                "user_id"
        );

        Table joined = joinOp.execute();

        assertFalse(joined.isEmpty());
        assertTrue(joined.getColumns().contains("amount"));
    }
}
