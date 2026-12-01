package com.trading.protection.dto;

/**
 * 【職責】以 Email 或身分證明文查詢（內部會轉 HMAC Token 比對）。
 */
public record LookupRequest(
        String email,
        String nationalId
) {
}
