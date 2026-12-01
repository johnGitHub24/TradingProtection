package com.trading.protection.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * 【職責】建立客戶請求（含明文 PII；僅在 Privacy Layer 短暫存在）。
 */
public record CreateCustomerRequest(
        @NotBlank String name,
        @NotBlank String nationalId,
        @NotBlank String phone,
        @NotBlank @Email String email,
        String address,
        @NotNull LocalDate birthDate
) {
}
