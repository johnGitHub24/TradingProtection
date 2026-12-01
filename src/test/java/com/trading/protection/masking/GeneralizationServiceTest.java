package com.trading.protection.masking;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * MASK-002 — 地址／年齡帶泛化。
 */
class GeneralizationServiceTest {

    private final GeneralizationService generalization = new GeneralizationService();

    @Test
    void generalizeAddress_keepsCity() {
        assertEquals("台北市", generalization.generalizeAddress("台北市大安區仁愛路一段1號"));
    }

    @Test
    void generalizeAgeBand_decades() {
        assertEquals("30-39", generalization.generalizeAgeBand(
                LocalDate.of(1990, 5, 1),
                LocalDate.of(2026, 1, 1)
        ));
    }
}
