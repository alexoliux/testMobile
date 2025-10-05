package com.example.bankcards.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bankcards.config.EncryptionProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EncryptionServiceTest {

    private EncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        EncryptionProperties properties = new EncryptionProperties();
        properties.setSecret("test-secret-change-me-test-secret-change-me");
        properties.setSalt("test-salt-value");
        properties.setIterationCount(1024);
        properties.setKeyLength(256);
        encryptionService = new EncryptionService(properties);
        encryptionService.init();
    }

    @Test
    void encryptAndDecrypt_ShouldReturnOriginalValue() {
        String original = "4111111111111111";

        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertThat(encrypted).isNotEqualTo(original);
        assertThat(decrypted).isEqualTo(original);
    }

    @Test
    void encrypt_ShouldHandleNullInput() {
        assertThat(encryptionService.encrypt(null)).isNull();
        assertThat(encryptionService.decrypt(null)).isNull();
    }
}
