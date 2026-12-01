# TradingProtection — 架構

## 一句話

共用 Privacy Layer：加密解機密性、假名化降直接識別、遮罩降展示風險、泛化降精確識別；解密必稽核。

## 分層

| 層 | 職責 |
|----|------|
| Controller | HTTP／角色標頭轉換；不直呼 Repository |
| CustomerPrivacyService | 建立／查詢／Lookup／reveal 政策 |
| DeIdentificationService | AES＋HMAC＋遮罩＋泛化編排 |
| AesGcmCryptoService／HmacTokenService | 密碼學原語 |
| KeyManagementService | 版本化金鑰（Demo；正式接 KMS） |
| AuditService | 解密軌跡（無 PII） |
| JPA | `protected_customers`、`decrypt_audit_logs` |

## 資料流

1. API 收明文 PII（僅在記憶體短暫存在）  
2. 正規化 → HMAC Token（證件／Email）  
3. AES-GCM 加密姓名／電話／Email／（可選）地址  
4. 地址→縣市、出生→年齡帶  
5. 持久化密文＋Token＋keyVersion＋tenantId  
6. 回應預設遮罩；OFFICER reveal → 解密＋Audit  

## 角色 RBAC（X-Privacy-Role）

| 角色 | 能做 | 不能做 |
|------|------|--------|
| VIEWER | 遮罩檢視 | Lookup／Reveal（403） |
| OPERATOR | Lookup（Token 比對；回傳仍遮罩） | 解密明文 |
| OFFICER | Reveal 解密＋寫 Audit | — |

Lookup ≠ 解密；Reveal 才用 AES 還原。白話與畫面操作見 [`docs/名詞小辭典.md`](名詞小辭典.md)「角色 RBAC」、同埠 [`/docs/glossary.html#roles`](/docs/glossary.html#roles)。

## 非目標（本 Demo）

- 真實 Vault／HSM、自動 Key Rotation 資料遷移、完整 ABAC、重識別風險量化測試
