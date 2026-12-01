package com.trading.protection.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * 【職責】AES-256-GCM 敏感欄位可逆加密／解密。
 * <p>【技巧】每次加密產生 96-bit 隨機 Nonce；輸出＝Nonce‖Ciphertext+Tag，再 Base64。
 * <p>【概念】加密解決機密性；需金鑰才能還原。GCM 同時提供完整性（Authentication Tag）。
 */
@Service
public class AesGcmCryptoService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int TAG_LENGTH_BYTES = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 【職責】加密明文，回傳 Base64（含前置 Nonce）。
     */
    public String encrypt(String plaintext, SecretKey key) {
        if (plaintext == null) {
            return null;
        }
        try {
            byte[] nonce = new byte[NONCE_LENGTH];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] result = new byte[nonce.length + ciphertext.length];
            System.arraycopy(nonce, 0, result, 0, nonce.length);
            System.arraycopy(ciphertext, 0, result, nonce.length, ciphertext.length);
            return Base64.getEncoder().encodeToString(result);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("AES-GCM encrypt failed", ex);
        }
    }

    /**
     * 【職責】解密 Base64 密文。
     */
    public String decrypt(String encrypted, SecretKey key) {
        if (encrypted == null || encrypted.isBlank()) {
            return null;
        }
        try {
            byte[] data = Base64.getDecoder().decode(encrypted);
            if (data.length < NONCE_LENGTH + TAG_LENGTH_BYTES) {
                throw new IllegalArgumentException("Invalid encrypted data");
            }
            byte[] nonce = Arrays.copyOfRange(data, 0, NONCE_LENGTH);
            byte[] ciphertext = Arrays.copyOfRange(data, NONCE_LENGTH, data.length);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            byte[] plaintext = cipher.doFinal(ciphertext);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("AES-GCM decrypt failed", ex);
        }
    }
}
