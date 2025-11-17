package fr.uvsq.mma;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BasicTest {
    @Test
    void testJUnitConfiguration() {
        assertTrue(true, "JUnit est configuré correctement");
        assertEquals(4, 2 + 2, "Les opérations basiques fonctionnent");
    }
}