package com.trading.protection.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * CRYPTO-001 — AES-256-GCM 加解密往返與完整性。
 */
class AesGcmCryptoServiceTest {

    private AesGcmCryptoService service;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        service = new AesGcmCryptoService();
        byte[] raw = Base64.getDecoder().decode("bpat/Gm/zB6ZmpgSMPoeRIhO4hZ+rVIAMixtZI0KD6I=");
        key = new SecretKeySpec(raw, "AES");
    }

    @Test
    void encryptDecrypt_roundTrip() {
        String cipher = service.encrypt("王小明", key);
        assertNotEquals("王小明", cipher);
        assertEquals("王小明", service.decrypt(cipher, key));
    }

    @Test
    void encrypt_producesDifferentCiphertexts() {
        String a = service.encrypt("same", key);
        String b = service.encrypt("same", key);
        assertNotEquals(a, b);
    }

    @Test
    void decrypt_rejectsTampered() {
        String cipher = service.encrypt("secret", key);
        char flip = cipher.charAt(cipher.length() - 2) == 'A' ? 'B' : 'A';
        String tampered = cipher.substring(0, cipher.length() - 2) + flip + cipher.substring(cipher.length() - 1);
        assertThrows(IllegalStateException.class, () -> service.decrypt(tampered, key));
    }
}
