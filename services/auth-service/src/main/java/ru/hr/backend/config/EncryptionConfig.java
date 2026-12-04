package ru.hr.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Configuration
public class EncryptionConfig {

    @Bean
    public SecretKey temporaryPasswordSecretKey() throws NoSuchAlgorithmException {
        String encodedKey = System.getenv("TEMP_PASSWORD_SECRET_KEY");

        if (encodedKey == null || encodedKey.isBlank()) {
            throw new IllegalStateException(
                    "Не задан ключ шифрования TEMP_PASSWORD_SECRET_KEY"
            );
        }

        byte[] decodedKey = Base64.getDecoder().decode(encodedKey);

        return new javax.crypto.spec.SecretKeySpec(decodedKey, "AES");
    }
}
