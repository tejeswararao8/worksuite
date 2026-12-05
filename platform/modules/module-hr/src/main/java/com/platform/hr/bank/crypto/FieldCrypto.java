package com.platform.hr.bank.crypto;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES-256-GCM encryption for individual sensitive columns (bank account number, IBAN).
 * Stored format: "enc:v1:" + base64(12-byte IV || ciphertext+tag).
 * Values without the prefix are treated as legacy plain text, so existing rows keep working
 * and are encrypted the next time they are saved.
 */
@Slf4j
@Component
public class FieldCrypto {

    static final String PREFIX = "enc:v1:";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Static so the JPA AttributeConverter (instantiated by Hibernate) can reach it. */
    private static volatile SecretKeySpec key;

    public FieldCrypto(@Value("${platform.security.field-encryption-key:}") String base64Key) {
        configure(base64Key);
    }

    static void configure(String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            key = null;
            log.warn("platform.security.field-encryption-key (FIELD_ENCRYPTION_KEY) is not set: "
                    + "bank account numbers will be stored WITHOUT encryption");
            return;
        }
        byte[] raw = Base64.getDecoder().decode(base64Key.trim());
        if (raw.length != 32) {
            throw new IllegalStateException("FIELD_ENCRYPTION_KEY must be a base64-encoded 32-byte key");
        }
        key = new SecretKeySpec(raw, "AES");
    }

    static boolean enabled() {
        return key != null;
    }

    static String encrypt(String plain) {
        if (plain == null || key == null || plain.startsWith(PREFIX)) return plain;
        try {
            byte[] iv = new byte[IV_BYTES];
            RANDOM.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            return PREFIX + Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + ct.length).put(iv).put(ct).array());
        } catch (Exception e) {
            throw new IllegalStateException("Field encryption failed", e);
        }
    }

    static String decrypt(String stored) {
        if (stored == null || !stored.startsWith(PREFIX)) return stored; // legacy plain text
        if (key == null) {
            throw new IllegalStateException("Encrypted bank data found but FIELD_ENCRYPTION_KEY is not configured");
        }
        try {
            byte[] all = Base64.getDecoder().decode(stored.substring(PREFIX.length()));
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, IV_BYTES));
            return new String(c.doFinal(all, IV_BYTES, all.length - IV_BYTES), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Field decryption failed (wrong FIELD_ENCRYPTION_KEY?)", e);
        }
    }
}
