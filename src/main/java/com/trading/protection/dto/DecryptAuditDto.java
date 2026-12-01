package com.trading.protection.dto;

import java.time.Instant;

/**
 * 【職責】解密稽核紀錄 API 回應。
 */
public record DecryptAuditDto(
        Long id,
        Long customerId,
        String actor,
        String privacyRole,
        String fields,
        Instant occurredAt
) {
}
