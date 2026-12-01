package com.trading.protection.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 【職責】綁定 {@code privacy.*} 金鑰與租戶設定（Demo 用；正式應接 KMS／Vault）。
 * <p>【技巧】AES／HMAC 金鑰以 Base64 注入；{@code active-key-version} 支援輪替標記。
 * <p>【概念】金鑰不得寫死在程式碼；本檔僅承載設定結構，實際密值來自環境／yml（Demo-only）。
 */
@ConfigurationProperties(prefix = "privacy")
public class PrivacyProperties {

    /** 目前寫入資料使用的金鑰版本（例如 v1）。 */
    private String activeKeyVersion = "v1";

    /** 多租戶隔離字串，會混入 HMAC 輸入。 */
    private String tenantId = "demo-tenant";

    private final Keys keys = new Keys();

    public String getActiveKeyVersion() {
        return activeKeyVersion;
    }

    public void setActiveKeyVersion(String activeKeyVersion) {
        this.activeKeyVersion = activeKeyVersion;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Keys getKeys() {
        return keys;
    }

    /**
     * 【職責】版本化金鑰集合（AES／HMAC 分開）。
     */
    public static class Keys {
        /** Base64 AES-256 key（32 bytes）。 */
        private String aesBase64;
        /** Base64 HMAC-SHA-256 key。 */
        private String hmacBase64;

        public String getAesBase64() {
            return aesBase64;
        }

        public void setAesBase64(String aesBase64) {
            this.aesBase64 = aesBase64;
        }

        public String getHmacBase64() {
            return hmacBase64;
        }

        public void setHmacBase64(String hmacBase64) {
            this.hmacBase64 = hmacBase64;
        }
    }
}
