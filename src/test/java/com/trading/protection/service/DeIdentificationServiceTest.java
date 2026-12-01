package com.trading.protection.service;

import com.trading.protection.config.PrivacyProperties;
import com.trading.protection.crypto.AesGcmCryptoService;
import com.trading.protection.crypto.HmacTokenService;
import com.trading.protection.crypto.KeyManagementService;
import com.trading.protection.domain.ProtectedCustomer;
import com.trading.protection.dto.CreateCustomerRequest;
import com.trading.protection.masking.DataMaskingService;
import com.trading.protection.masking.GeneralizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * PRIV-001 — 去識別化：密文／Token／泛化欄位齊備。
 */
class DeIdentificationServiceTest {

    private DeIdentificationService service;

    @BeforeEach
    void setUp() {
        PrivacyProperties props = new PrivacyProperties();
        props.setActiveKeyVersion("v1");
        props.setTenantId("demo-tenant");
        props.getKeys().setAesBase64("bpat/Gm/zB6ZmpgSMPoeRIhO4hZ+rVIAMixtZI0KD6I=");
        props.getKeys().setHmacBase64("m/WHCscct47fbiEbDjuMW5L0N0XtE00685vR1KmDiR4=");
        KeyManagementService keys = new KeyManagementService(props);
        service = new DeIdentificationService(
                new AesGcmCryptoService(),
                new HmacTokenService(),
                keys,
                new DataMaskingService(),
                new GeneralizationService()
        );
    }

    @Test
    void protect_storesCipherAndTokensNotPlaintext() {
        CreateCustomerRequest req = new CreateCustomerRequest(
                "王小明",
                "A123456789",
                "0912-345-678",
                "Ming@Example.com",
                "台北市大安區仁愛路一段1號",
                LocalDate.of(1990, 1, 1)
        );
        ProtectedCustomer row = service.protect(req);
        assertNotNull(row.getNameCipher());
        assertNotEquals("王小明", row.getNameCipher());
        assertNotNull(row.getNationalIdToken());
        assertNotNull(row.getEmailToken());
        assertEquals("台北市", row.getAddressGeneralized());
        assertEquals("30-39", row.getAgeBand());
        assertEquals("v1", row.getKeyVersion());

        var masked = service.toView(row, false);
        assertFalse(masked.revealed());
        assertTrue(masked.name().startsWith("王"));
        assertTrue(masked.email().contains("***"));

        var revealed = service.toView(row, true);
        assertTrue(revealed.revealed());
        assertEquals("王小明", revealed.name());
        assertEquals("ming@example.com", revealed.email());
    }
}
