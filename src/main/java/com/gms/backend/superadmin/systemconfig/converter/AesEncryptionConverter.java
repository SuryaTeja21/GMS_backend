package com.gms.backend.superadmin.systemconfig.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AesEncryptionConverter implements AttributeConverter<String, String> {

    private static final String PREFIX = "ENC(";
    private static final String SUFFIX = ")";

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null || attribute.isEmpty() || "••••••••".equals(attribute)) {
            return attribute;
        }
        // If it is already encrypted, do not re-encrypt it
        if (attribute.startsWith(PREFIX) && attribute.endsWith(SUFFIX)) {
            return attribute;
        }
        try {
            String encrypted = EncryptionUtil.encrypt(attribute);
            return PREFIX + encrypted + SUFFIX;
        } catch (Exception e) {
            // Fallback: return plaintext if encryption fails to avoid crashing database writes
            return attribute;
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return dbData;
        }
        // If it starts with ENC( and ends with ), decrypt it
        if (dbData.startsWith(PREFIX) && dbData.endsWith(SUFFIX)) {
            try {
                String encryptedContent = dbData.substring(PREFIX.length(), dbData.length() - SUFFIX.length());
                return EncryptionUtil.decrypt(encryptedContent);
            } catch (Exception e) {
                // Fallback: return raw encrypted string if decryption fails (e.g. key mismatch)
                return dbData;
            }
        }
        // Return plaintext as-is (graceful handling of existing database records)
        return dbData;
    }
}
