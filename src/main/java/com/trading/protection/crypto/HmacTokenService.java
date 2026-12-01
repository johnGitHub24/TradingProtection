package com.trading.protection.crypto;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Locale;

/**
 * 【職責】HMAC-SHA-256 穩定假名化 Token（可比對、不可直接還原）。
 * <p>【技巧】輸入先正規化（trim／大小寫／去分隔符），再混入 tenant 隔離；輸出 URL-safe Base64。
 * <p>【概念】假名化 ≠ 匿名化；若仍能透過金鑰或其他資料重連個人，不得宣稱已完全匿名。
 */
@Service
public class HmacTokenService {

    private static final String HMAC_ALG = "HmacSHA256";

    /**
     * 【職責】對已正規化字串產生 HMAC Token。
     */
    public String generateToken(String normalizedValue, String tenantId, SecretKey hmacKey) {
        if (normalizedValue == null || normalizedValue.isBlank()) {
            throw new IllegalArgumentException("value required for HMAC token");
        }
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(hmacKey);
            String payload = tenantId + "|" + normalizedValue;
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("HMAC token generation failed", ex);
        }
    }

    /**
     * 【職責】Email 正規化（trim + 小寫）。
     */
    public String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 【職責】身分證／證件號正規化（去空白、大寫）。
     */
    public String normalizeNationalId(String nationalId) {
        if (nationalId == null) {
            return null;
        }
        return nationalId.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    /**
     * 【職責】電話正規化（僅保留數字；台灣手機補 886 可選簡化為去非數字）。
     */
    public String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        String digits = phone.replaceAll("\\D+", "");
        if (digits.startsWith("0") && digits.length() == 10) {
            return "886" + digits.substring(1);
        }
        return digits;
    }
}
