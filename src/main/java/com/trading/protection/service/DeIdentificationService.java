package com.trading.protection.service;

import com.trading.protection.crypto.AesGcmCryptoService;
import com.trading.protection.crypto.HmacTokenService;
import com.trading.protection.crypto.KeyManagementService;
import com.trading.protection.domain.ProtectedCustomer;
import com.trading.protection.dto.CreateCustomerRequest;
import com.trading.protection.masking.DataMaskingService;
import com.trading.protection.masking.GeneralizationService;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDate;

/**
 * 【職責】Privacy Processing Layer：將明文 PII 轉為密文＋Token＋泛化欄位。
 * <p>【技巧】AES 可逆欄位與 HMAC 查詢 Token 分開產生；同一 active key version 寫入。
 * <p>【概念】去識別化 ≠ 加密；假名化／遮罩／泛化各自降低不同風險面。
 */
@Service
public class DeIdentificationService {

    private final AesGcmCryptoService aes;
    private final HmacTokenService hmac;
    private final KeyManagementService keys;
    private final DataMaskingService masking;
    private final GeneralizationService generalization;

    public DeIdentificationService(
            AesGcmCryptoService aes,
            HmacTokenService hmac,
            KeyManagementService keys,
            DataMaskingService masking,
            GeneralizationService generalization
    ) {
        this.aes = aes;
        this.hmac = hmac;
        this.keys = keys;
        this.masking = masking;
        this.generalization = generalization;
    }

    /**
     * 【職責】將建立請求轉成可持久化的受保護實體（不含 save）。
     */
    public ProtectedCustomer protect(CreateCustomerRequest request) {
        String version = keys.activeVersion();
        SecretKey aesKey = keys.aesKey(version);
        SecretKey hmacKey = keys.hmacKey(version);
        String tenant = keys.tenantId();

        String nationalNorm = hmac.normalizeNationalId(request.nationalId());
        String emailNorm = hmac.normalizeEmail(request.email());
        String phoneNorm = hmac.normalizePhone(request.phone());

        String nationalToken = hmac.generateToken(nationalNorm, tenant, hmacKey);
        String emailToken = hmac.generateToken(emailNorm, tenant, hmacKey);

        String nameCipher = aes.encrypt(request.name().trim(), aesKey);
        String phoneCipher = aes.encrypt(phoneNorm, aesKey);
        String emailCipher = aes.encrypt(emailNorm, aesKey);
        String addressCipher = request.address() == null || request.address().isBlank()
                ? null
                : aes.encrypt(request.address().trim(), aesKey);

        String addressGen = generalization.generalizeAddress(request.address());
        String ageBand = generalization.generalizeAgeBand(request.birthDate(), LocalDate.now());

        return ProtectedCustomer.create(
                nameCipher,
                phoneCipher,
                emailCipher,
                addressCipher,
                nationalToken,
                emailToken,
                addressGen,
                ageBand,
                version,
                tenant
        );
    }

    /**
     * 【職責】依權限組裝 DTO：預設遮罩；reveal 時解密並由呼叫端寫 Audit。
     */
    public RevealedView toView(ProtectedCustomer row, boolean reveal) {
        SecretKey aesKey = keys.aesKey(row.getKeyVersion());
        String namePlain = aes.decrypt(row.getNameCipher(), aesKey);
        String phonePlain = aes.decrypt(row.getPhoneCipher(), aesKey);
        String emailPlain = aes.decrypt(row.getEmailCipher(), aesKey);

        if (reveal) {
            return new RevealedView(
                    namePlain,
                    phonePlain,
                    emailPlain,
                    "REVEALED",
                    true
            );
        }
        return new RevealedView(
                masking.maskName(namePlain),
                masking.maskPhone(phonePlain),
                masking.maskEmail(emailPlain),
                "****",
                false
        );
    }

    /**
     * 【職責】為查詢產生 Email Token。
     */
    public String emailTokenOf(String email) {
        String version = keys.activeVersion();
        return hmac.generateToken(
                hmac.normalizeEmail(email),
                keys.tenantId(),
                keys.hmacKey(version)
        );
    }

    /**
     * 【職責】為查詢產生身分證 Token。
     */
    public String nationalIdTokenOf(String nationalId) {
        String version = keys.activeVersion();
        return hmac.generateToken(
                hmac.normalizeNationalId(nationalId),
                keys.tenantId(),
                keys.hmacKey(version)
        );
    }

    /**
     * 解密／遮罩後的暫存視圖（不外洩給 Controller 以外）。
     */
    public record RevealedView(
            String name,
            String phone,
            String email,
            String nationalIdHint,
            boolean revealed
    ) {
    }
}
