package com.trading.protection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * 【職責】記錄誰在何時對哪一筆客戶執行了解密（Audit Trail）。
 * <p>【技巧】只存 customerId／actor／role／fields，不寫明文 PII。
 * <p>【概念】金融正式上線必備：解密行為可追溯。
 */
@Entity
@Table(name = "decrypt_audit_logs")
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class DecryptAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "actor", nullable = false, length = 64)
    private String actor;

    @Column(name = "privacy_role", nullable = false, length = 32)
    private String privacyRole;

    /** 解密欄位清單，逗號分隔（name,phone,email…）。 */
    @Column(name = "fields", nullable = false, length = 128)
    private String fields;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public static DecryptAuditLog of(Long customerId, String actor, String role, String fields) {
        DecryptAuditLog log = new DecryptAuditLog();
        log.customerId = customerId;
        log.actor = actor;
        log.privacyRole = role;
        log.fields = fields;
        log.occurredAt = Instant.now();
        return log;
    }
}
