package com.example.bankcards.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({EncryptionProperties.class, JwtProperties.class})
public class PropertiesConfig {
}
