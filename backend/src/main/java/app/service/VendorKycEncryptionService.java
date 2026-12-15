package app.service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class VendorKycEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public VendorKycEncryptionService(
            @Value("${vendor.kyc.encryption-key}") String encryptionKey) {

        byte[] keyBytes = Base64.getDecoder().decode(encryptionKey);

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "Vendor KYC encryption key must be 32 bytes (Base64 encoded)");
        }

        this.secretKey = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Value to encrypt cannot be empty");
        }

        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] encrypted = cipher.doFinal(
                    value.getBytes(StandardCharsets.UTF_8));

            byte[] combined = new byte[iv.length + encrypted.length];

            
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            return Base64.getEncoder().encodeToString(combined);

        } catch (Exception exception) {
            throw new IllegalStateException("Unable to encrypt KYC value", exception);
        }
        
        
        
        
        
    }
    
    
    
    public String decrypt(String encryptedValue) {

        if (encryptedValue == null || encryptedValue.isBlank()) {
            throw new IllegalArgumentException(
                    "Encrypted value cannot be empty");
        }

        try {
            byte[] combined = Base64.getDecoder().decode(encryptedValue);

            if (combined.length <= IV_LENGTH) {
                throw new IllegalArgumentException(
                        "Invalid encrypted value");
            }

            byte[] iv = new byte[IV_LENGTH];

            byte[] encrypted = new byte[combined.length - IV_LENGTH];

            System.arraycopy(combined, 0, iv, 0, IV_LENGTH);

            System.arraycopy(
                    combined, IV_LENGTH,
                    encrypted, 0, encrypted.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    new GCMParameterSpec(TAG_LENGTH, iv));

            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted, StandardCharsets.UTF_8);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to decrypt KYC value", exception);
        }
    }
}

