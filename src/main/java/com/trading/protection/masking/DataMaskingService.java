package com.trading.protection.masking;

import org.springframework.stereotype.Service;

/**
 * 【職責】畫面與日誌用資料遮罩（原始資料仍存在密文或其他受控位置）。
 * <p>【技巧】電話保留前後段；Email 保留本機前綴少量字元；姓名保留姓氏。
 * <p>【概念】遮罩降低展示風險，不取代加密或假名化。
 */
@Service
public class DataMaskingService {

    /**
     * 【職責】遮罩電話。
     */
    public String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "***";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 3);
    }

    /**
     * 【職責】遮罩 Email。
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@", 2);
        String name = parts[0];
        String masked = name.length() <= 2 ? "*" : name.substring(0, 2) + "***";
        return masked + "@" + parts[1];
    }

    /**
     * 【職責】遮罩姓名（保留第一個字元）。
     */
    public String maskName(String name) {
        if (name == null || name.isBlank()) {
            return "***";
        }
        String trimmed = name.trim();
        if (trimmed.length() == 1) {
            return "*";
        }
        return trimmed.charAt(0) + "*".repeat(Math.min(trimmed.length() - 1, 3));
    }

    /**
     * 【職責】遮罩證件號（僅顯示末四碼）。
     */
    public String maskNationalId(String nationalId) {
        if (nationalId == null || nationalId.length() < 4) {
            return "****";
        }
        return "****" + nationalId.substring(nationalId.length() - 4);
    }
}
