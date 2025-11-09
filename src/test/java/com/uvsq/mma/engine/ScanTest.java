package com.uvsq.mma.engine;

import com.uvsq.mma.model.Table;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ScanTest {

    @Test
    void testExecuteReadsCsvCorrectly() throws IOException {
        // 🔹 On utilise le bon chemin vers le fichier CSV de test
        Scan scan = new Scan("testdata/users.csv");







        Table table = scan.execute();

        assertNotNull(table);
        assertFalse(table.getRows().isEmpty());
        assertEquals("id", table.getColumns().get(0));  // par exemple
    }
}
