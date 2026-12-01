package com.trading.protection.controller;

import com.trading.protection.dto.DecryptAuditDto;
import com.trading.protection.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 【職責】解密稽核查詢 API。
 */
@RestController
@RequestMapping("/api/v1/audit")
@Tag(name = "Privacy Audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * 【職責】列出最近解密稽核。
     */
    @GetMapping("/decrypts")
    @Operation(summary = "最近解密稽核（不含明文 PII）")
    public List<DecryptAuditDto> recentDecrypts() {
        return auditService.recent();
    }
}
