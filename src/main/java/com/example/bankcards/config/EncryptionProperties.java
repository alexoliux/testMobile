package com.example.bankcards.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "security.encryption")
public class EncryptionProperties {

    @NotBlank
    private String secret;

    @NotBlank
    private String salt;

    @Min(1)
    private int iterationCount = 65_536;

    @Min(16)
    private int keyLength = 256;
}
