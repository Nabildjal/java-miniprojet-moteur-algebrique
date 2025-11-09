// src/test/java/com/uvsq/mma/engine/OperatorTest.java
package com.uvsq.mma.engine;

import com.uvsq.mma.model.Table;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test basique de l’interface Operator.
 */
class OperatorTest {

    @Test
    void testExecute() {
        Operator fakeOp = new Operator() {
            @Override
            public Table execute() {
                // utiliser le bon constructeur : colonnes, puis lignes (ici aucune ligne)
                return new Table(java.util.List.of("col1"), java.util.List.of());
            }

            @Override
            public String toString() {
                return "FakeOperator";
            }
        };

        Table t = fakeOp.execute();
        assertNotNull(t);
        assertEquals("FakeOperator", fakeOp.toString());
        // on peut aussi vérifier les colonnes
        assertEquals(java.util.List.of("col1"), t.getColumns());
    }
}
