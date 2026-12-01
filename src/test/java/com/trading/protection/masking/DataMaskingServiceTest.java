package com.trading.protection.masking;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * MASK-001 — 電話／Email／姓名遮罩。
 */
class DataMaskingServiceTest {

    private final DataMaskingService masking = new DataMaskingService();

    @Test
    void maskPhone_keepsPrefixSuffix() {
        assertEquals("091****678", masking.maskPhone("0912345678"));
    }

    @Test
    void maskEmail_hidesLocalPart() {
        assertEquals("us***@example.com", masking.maskEmail("user@example.com"));
    }

    @Test
    void maskName_keepsFirstChar() {
        String masked = masking.maskName("王小明");
        assertTrue(masked.startsWith("王"));
        assertTrue(masked.contains("*"));
    }
}
