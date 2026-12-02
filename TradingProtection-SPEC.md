# TradingProtection — 規格書

> FinTech 共用 **Privacy Layer**：去識別化（De-identification）＋假名化（Pseudonymization）＋敏感欄位加密（Encryption）＋遮罩／泛化＋解密稽核。  
> 繼承 EngineeringOS eos-minimal @ 0.1.29；埠 **8098**。

## 1. 目標

- 不以「只做資料加密」為終點，而是一層可給多業務模組共用的資料保護方案。
- 示範：身分證／Email → HMAC Token；姓名／電話／Email → AES-256-GCM；地址／年齡 → 泛化；畫面 → 遮罩；解密 → Audit。
- **假名化 ≠ 匿名化**：若仍能透過金鑰或其他資料重連個人，不得宣稱完全匿名。

## 2. 架構摘要

```
PII → Privacy Processing Layer → Protected Data → DB / API / Logs
         ├ HMAC-SHA-256（穩定比對）
         ├ AES-256-GCM（可逆密文）
         ├ Data Masking（展示）
         └ Generalization（縣市／年齡帶）
```

## 3. 欄位政策

| 欄位 | 處理 |
|------|------|
| 身分證 | 僅存 HMAC Token（正規化後） |
| 姓名 | AES-GCM 密文；顯示遮罩或依 OFFICER 解密 |
| 電話 | AES-GCM；遮罩顯示 |
| Email | AES-GCM ＋ HMAC Token 供精確比對 |
| 地址 | 泛化縣市；完整地址可選密文 |
| 出生日期 | 僅存年齡帶 |
| Log | 禁止原始 PII |

## 4. 角色（Demo RBAC）

標頭 `X-Privacy-Role`：`VIEWER`｜`OPERATOR`｜`OFFICER`  
- VIEWER：遮罩視圖  
- OPERATOR：可 Token Lookup  
- OFFICER：可 `reveal=true` 解密並寫 Audit（`X-Actor`）

## 5. API（摘要）

- `POST /api/v1/customers` — 建立  
- `GET /api/v1/customers/{id}?reveal=` — 查詢  
- `GET /api/v1/customers/lookup?email=&nationalId=` — Token 查找  
- `GET /api/v1/audit/decrypts` — 稽核  

詳見 [API規格書.md](API規格書.md)。

## 6. 金鑰

- 本機：金鑰來自 `.env`（`APP_CRYPTO_AES_KEY`／`APP_CRYPTO_HMAC_KEY`；範本 `env.example`，`.\scripts\init-env.ps1` 或 `bootRun` 的 `initEnv` 產生隨機值）；yml 無預設值，缺值即啟動失敗（EOS `security.md` §機密與 `.env` SOP；舊版入庫的 Demo 金鑰視同外洩，已移除）  
- 正式：KMS／HSM／Vault、Key Rotation、多租戶 Token 隔離（本倉示範 version＋tenant 欄位）

## 7. 驗證

- Gate：`.\scripts\check.ps1`  
- Demo-ready：`bootRun` → `.\docs\run-release-gate.ps1`  
- Case：`docs/testing.md`
