package com.example.bankcards.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Converter(autoApply = false)
public class CardNumberEncryptor implements AttributeConverter<String, String> {

    private static EncryptionService encryptionService;

    public CardNumberEncryptor() {
    }

    @Autowired
    public CardNumberEncryptor(EncryptionService encryptionService) {
        CardNumberEncryptor.encryptionService = encryptionService;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return encryptionService == null ? attribute : encryptionService.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return encryptionService == null ? dbData : encryptionService.decrypt(dbData);
    }
}
