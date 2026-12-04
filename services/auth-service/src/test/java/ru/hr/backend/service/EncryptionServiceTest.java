package ru.hr.backend.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестирование EncryptionService")
class EncryptionServiceTest {
    private EncryptionService createService() {
        SecretKey key = new SecretKeySpec(new byte[16], "AES");
        return new EncryptionService(key);
    }
    @Test
    void encryptDecrypt_ValidText_ReturnsOriginalText() {
        // Arrange
        EncryptionService service = createService(); String source = "Temporary123!";
        // Act
        String encrypted = service.encrypt(source); String decrypted = service.decrypt(encrypted);
        // Assert
        assertNotEquals(source, encrypted); assertEquals(source, decrypted);
    }
    @Test
    void encrypt_SameTextTwice_UsesDifferentIv() {
        EncryptionService service = createService();
        assertNotEquals(service.encrypt("same"), service.encrypt("same"));
    }
    @Test
    void decrypt_InvalidCiphertext_ThrowsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> createService().decrypt("not-base64!!!"));
    }
}
