package com.trading.protection.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * CRYPTO-002 — HMAC Token 穩定假名化與正規化。
 */
class HmacTokenServiceTest {

    private HmacTokenService service;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        service = new HmacTokenService();
        byte[] raw = Base64.getDecoder().decode("m/WHCscct47fbiEbDjuMW5L0N0XtE00685vR1KmDiR4=");
        key = new SecretKeySpec(raw, "HmacSHA256");
    }

    @Test
    void generateToken_stableForSameNormalizedInput() {
        String a = service.generateToken("A123456789", "demo-tenant", key);
        String b = service.generateToken("A123456789", "demo-tenant", key);
        assertEquals(a, b);
    }

    @Test
    void generateToken_differsByTenant() {
        String a = service.generateToken("user@example.com", "tenant-a", key);
        String b = service.generateToken("user@example.com", "tenant-b", key);
        assertNotEquals(a, b);
    }

    @Test
    void normalizeEmail_lowercases() {
        assertEquals("user@example.com", service.normalizeEmail("  User@Example.COM "));
    }

    @Test
    void normalizePhone_taiwanMobileToE164ish() {
        assertEquals("886912345678", service.normalizePhone("0912-345-678"));
    }
}
