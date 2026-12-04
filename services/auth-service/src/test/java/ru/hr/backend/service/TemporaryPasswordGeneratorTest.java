package ru.hr.backend.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemporaryPasswordGeneratorTest {
    @Test
    void generate_DefaultSettings_ReturnsTwelveCharacters() {
        // Arrange
        TemporaryPasswordGenerator generator = new TemporaryPasswordGenerator();
        // Act
        String password = generator.generate();
        // Assert
        assertNotNull(password); assertEquals(12, password.length());
    }
    @Test
    void generate_RepeatedCalls_ReturnsDifferentValues() {
        TemporaryPasswordGenerator generator = new TemporaryPasswordGenerator();
        assertNotEquals(generator.generate(), generator.generate());
    }
}
