package fr.uvsq.mma.operators;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.uvsq.mma.model.Table;

class JoinTest {
    private Table usersTable;
    private Table ordersTable;
    private Table productsTable;

    @BeforeEach
    void setUp() {
        // Table users
        usersTable = new Table("users", Arrays.asList("id", "name"));
        usersTable.addRow(Arrays.asList("1", "Alice"));
        usersTable.addRow(Arrays.asList("2", "Bob"));
        usersTable.addRow(Arrays.asList("3", "Charlie"));

        // Table orders
        ordersTable = new Table("orders", Arrays.asList("order_id", "user_id", "amount"));
        ordersTable.addRow(Arrays.asList("101", "1", "50"));
        ordersTable.addRow(Arrays.asList("102", "2", "75"));
        ordersTable.addRow(Arrays.asList("103", "1", "25"));
        ordersTable.addRow(Arrays.asList("104", "3", "100"));

        // Table products (pour test colonnes dupliquées)
        productsTable = new Table("products", Arrays.asList("id", "name", "price"));
        productsTable.addRow(Arrays.asList("1", "Laptop", "999"));
        productsTable.addRow(Arrays.asList("2", "Phone", "499"));
    }

    @Test
    void testJoinBasic() {
        Scan usersScan = new Scan(usersTable);
        Scan ordersScan = new Scan(ordersTable);
        Join join = new Join(usersScan, ordersScan, "id", "user_id");

        Table result = join.execute();
        assertEquals(4, result.getRowCount());
        assertEquals(4, result.getColumnCount()); // id, name, order_id, amount
    }

    @Test
    void testJoinNoMatches() {
        Table table1 = new Table("t1", Arrays.asList("id", "val"));
        table1.addRow(Arrays.asList("1", "A"));

        Table table2 = new Table("t2", Arrays.asList("id", "val"));
        table2.addRow(Arrays.asList("999", "Z"));

        Scan scan1 = new Scan(table1);
        Scan scan2 = new Scan(table2);
        Join join = new Join(scan1, scan2, "id", "id");

        Table result = join.execute();
        assertEquals(0, result.getRowCount());
    }
    @Test
    void testJoinMultipleMatches() {
        // Alice a 2 commandes
        Scan usersScan = new Scan(usersTable);
        Scan ordersScan = new Scan(ordersTable);
        Join join = new Join(usersScan, ordersScan, "id", "user_id");

        Table result = join.execute();

        // Compter combien de lignes pour Alice
        long aliceCount = result.getRows().stream()
                .filter(row -> row.getValue(1).equals("Alice"))
                .count();

        assertEquals(2, aliceCount); // Alice a 2 commandes
    }

    @Test
    void testJoinEmptyLeftTable() {
        Table emptyTable = new Table("empty", Arrays.asList("id", "name"));
        Table normalTable = new Table("normal", Arrays.asList("id", "value"));
        normalTable.addRow(Arrays.asList("1", "test"));

        Scan emptyScan = new Scan(emptyTable);
        Scan normalScan = new Scan(normalTable);
        Join join = new Join(emptyScan, normalScan, "id", "id");

        Table result = join.execute();
        assertEquals(0, result.getRowCount());
    }

    @Test
    void testJoinEmptyRightTable() {
        Table normalTable = new Table("normal", Arrays.asList("id", "name"));
        normalTable.addRow(Arrays.asList("1", "test"));
        Table emptyTable = new Table("empty", Arrays.asList("id", "value"));

        Scan normalScan = new Scan(normalTable);
        Scan emptyScan = new Scan(emptyTable);
        Join join = new Join(normalScan, emptyScan, "id", "id");

        Table result = join.execute();
        assertEquals(0, result.getRowCount());
    }

    @Test
    void testJoinInvalidColumnThrowsException() {
        Scan scan1 = new Scan(usersTable);
        Scan scan2 = new Scan(ordersTable);
        Join join = new Join(scan1, scan2, "invalid", "user_id");

        assertThrows(IllegalArgumentException.class, join::execute);
    }

    @Test
    void testJoinWithCaseInsensitiveColumnNames() {
        // Test avec majuscules/minuscules différentes
        Table table1 = new Table("t1", Arrays.asList("ID", "Name"));
        table1.addRow(Arrays.asList("1", "Alice"));

        Table table2 = new Table("t2", Arrays.asList("id", "value"));
        table2.addRow(Arrays.asList("1", "Test"));

        Scan scan1 = new Scan(table1);
        Scan scan2 = new Scan(table2);
        Join join = new Join(scan1, scan2, "ID", "id");

        // Ne doit pas lancer d'exception
        assertDoesNotThrow(join::execute);
    }

    @Test
    void testJoinResultStructure() {
        Scan usersScan = new Scan(usersTable);
        Scan ordersScan = new Scan(ordersTable);
        Join join = new Join(usersScan, ordersScan, "id", "user_id");

        Table result = join.execute();
        List<String> columns = result.getColumns();

        // Vérifier la structure des colonnes
        assertTrue(columns.contains("id"));
        assertTrue(columns.contains("name"));
        assertTrue(columns.contains("order_id"));
        assertTrue(columns.contains("amount"));
        assertEquals(4, columns.size());
    }
}