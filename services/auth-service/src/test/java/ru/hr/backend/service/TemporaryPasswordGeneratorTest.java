package ru.hr.backend.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemporaryPasswordGeneratorTest {
    @Test
    void generate_DefaultSettings_ReturnsTwelveCharacters() {

        TemporaryPasswordGenerator generator = new TemporaryPasswordGenerator();

        String password = generator.generate();

        assertNotNull(password); assertEquals(12, password.length());
    }
    @Test
    void generate_RepeatedCalls_ReturnsDifferentValues() {
        TemporaryPasswordGenerator generator = new TemporaryPasswordGenerator();
        assertNotEquals(generator.generate(), generator.generate());
    }
}
