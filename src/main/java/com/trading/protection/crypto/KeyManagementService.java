package com.trading.protection.crypto;

import com.trading.protection.config.PrivacyProperties;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 【職責】提供版本化 AES／HMAC 金鑰（Demo 級；正式應接 KMS／HSM／Vault）。
 * <p>【技巧】啟動時自 {@link PrivacyProperties} 載入 Base64 金鑰；以 version 字串索引。
 * <p>【概念】Ciphertext／Token 與 Key Version 分開管理，才能做 Key Rotation。
 * <p>【邊界】本實作不做自動資料遷移；僅標註 active version 供寫入使用。
 */
@Service
public class KeyManagementService {

    private static final String AES_ALG = "AES";
    private static final String HMAC_ALG = "HmacSHA256";

    private final PrivacyProperties properties;
    private final Map<String, SecretKey> aesKeys = new ConcurrentHashMap<>();
    private final Map<String, SecretKey> hmacKeys = new ConcurrentHashMap<>();

    public KeyManagementService(PrivacyProperties properties) {
        this.properties = properties;
        loadActiveKeys();
    }

    private void loadActiveKeys() {
        String version = properties.getActiveKeyVersion();
        byte[] aesRaw = Base64.getDecoder().decode(require(properties.getKeys().getAesBase64(), "privacy.keys.aes-base64"));
        byte[] hmacRaw = Base64.getDecoder().decode(require(properties.getKeys().getHmacBase64(), "privacy.keys.hmac-base64"));
        if (aesRaw.length != 32) {
            throw new IllegalStateException("AES key must be 256-bit (32 bytes after Base64 decode)");
        }
        aesKeys.put(version, new SecretKeySpec(aesRaw, AES_ALG));
        hmacKeys.put(version, new SecretKeySpec(hmacRaw, HMAC_ALG));
    }

    private static String require(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required config: " + name);
        }
        return value.trim();
    }

    /**
     * 【職責】回傳目前寫入應使用的金鑰版本。
     */
    public String activeVersion() {
        return properties.getActiveKeyVersion();
    }

    /**
     * 【職責】回傳租戶 ID（混入 HMAC 以隔離多租戶 Token）。
     */
    public String tenantId() {
        return properties.getTenantId();
    }

    /**
     * 【職責】依版本取得 AES 金鑰。
     */
    public SecretKey aesKey(String version) {
        SecretKey key = aesKeys.get(version);
        if (key == null) {
            throw new IllegalArgumentException("Unknown AES key version: " + version);
        }
        return key;
    }

    /**
     * 【職責】依版本取得 HMAC 金鑰。
     */
    public SecretKey hmacKey(String version) {
        SecretKey key = hmacKeys.get(version);
        if (key == null) {
            throw new IllegalArgumentException("Unknown HMAC key version: " + version);
        }
        return key;
    }
}
