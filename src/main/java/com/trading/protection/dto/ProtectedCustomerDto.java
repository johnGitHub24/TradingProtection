package com.trading.protection.dto;

/**
 * 【職責】對外回傳的受保護客戶視圖（遮罩或依權限解密後欄位）。
 * <p>【概念】預設為去識別化視圖；{@code revealed=true} 僅 OFFICER。
 */
public record ProtectedCustomerDto(
        Long id,
        String name,
        String phone,
        String email,
        String nationalIdHint,
        String addressGeneralized,
        String ageBand,
        String emailToken,
        String nationalIdToken,
        String keyVersion,
        boolean revealed
) {
}
