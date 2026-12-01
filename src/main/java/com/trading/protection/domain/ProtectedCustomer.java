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
 * 【職責】受保護客戶實體：密文、HMAC Token、泛化欄位與金鑰版本分開存放。
 * <p>【技巧】JPA Entity 用 class + Lombok Getter／Setter；禁止 record／@Data。
 * <p>【概念】DB 不存明文 PII；身分證僅存 Token；日誌禁止寫原始 PII。
 */
@Entity
@Table(name = "protected_customers")
@Getter
@Setter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class ProtectedCustomer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** AES 密文：姓名。 */
    @Column(name = "name_cipher", nullable = false, length = 512)
    private String nameCipher;

    /** AES 密文：電話。 */
    @Column(name = "phone_cipher", nullable = false, length = 512)
    private String phoneCipher;

    /** AES 密文：Email。 */
    @Column(name = "email_cipher", nullable = false, length = 512)
    private String emailCipher;

    /** AES 密文：完整地址（可選）。 */
    @Column(name = "address_cipher", length = 1024)
    private String addressCipher;

    /** HMAC Token：身分證（不可逆查詢鍵）。 */
    @Column(name = "national_id_token", nullable = false, unique = true, length = 128)
    private String nationalIdToken;

    /** HMAC Token：Email（精確比對）。 */
    @Column(name = "email_token", nullable = false, unique = true, length = 128)
    private String emailToken;

    /** 泛化地址（縣市）。 */
    @Column(name = "address_generalized", length = 64)
    private String addressGeneralized;

    /** 年齡帶（例如 30-39）。 */
    @Column(name = "age_band", length = 16)
    private String ageBand;

    /** 寫入時使用的金鑰版本。 */
    @Column(name = "key_version", nullable = false, length = 16)
    private String keyVersion;

    @Column(name = "tenant_id", nullable = false, length = 64)
    private String tenantId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * 【職責】工廠方法建立受保護客戶列（供 Service 使用）。
     */
    public static ProtectedCustomer create(
            String nameCipher,
            String phoneCipher,
            String emailCipher,
            String addressCipher,
            String nationalIdToken,
            String emailToken,
            String addressGeneralized,
            String ageBand,
            String keyVersion,
            String tenantId
    ) {
        ProtectedCustomer row = new ProtectedCustomer();
        row.nameCipher = nameCipher;
        row.phoneCipher = phoneCipher;
        row.emailCipher = emailCipher;
        row.addressCipher = addressCipher;
        row.nationalIdToken = nationalIdToken;
        row.emailToken = emailToken;
        row.addressGeneralized = addressGeneralized;
        row.ageBand = ageBand;
        row.keyVersion = keyVersion;
        row.tenantId = tenantId;
        row.createdAt = Instant.now();
        return row;
    }
}
