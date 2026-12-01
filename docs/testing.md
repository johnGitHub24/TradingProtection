# TradingProtection — 測試設計

驗證入口：`.\scripts\check.ps1`（unit + integration）  
真開埠 ≠ check：`bootRun` 後跑 L0／L1／Release（見下方 Runtime Smoke）。

## Case 一覽（單元 ↔ 整合成對）

| Case ID | 單元 | 整合／UI | 重點 |
|---------|------|----------|------|
| CRYPTO-001 | `AesGcmCryptoServiceTest` | （密碼學單元為主） | AES-GCM 往返／竄改拒收 |
| CRYPTO-002 | `HmacTokenServiceTest` | （同上） | Token 穩定／租戶隔離／正規化 |
| MASK-001 | `DataMaskingServiceTest` | — | 電話／Email／姓名遮罩 |
| MASK-002 | `GeneralizationServiceTest` | — | 縣市／年齡帶 |
| PRIV-001 | `DeIdentificationServiceTest` | `CustomerPrivacyIntegrationTest`＋UI | 建立→密文＋Token＋泛化＋遮罩 |
| PRIV-002 | `CustomerPrivacyServiceTest` | 同上＋UI | OFFICER reveal＋Audit |
| PRIV-003 | `CustomerPrivacyServiceTest`（forbidden） | IT＋UI | VIEWER reveal／lookup 403 |
| DASH-001 | `CodeTraceMapTest`（反射＋中文字典） | UI Smoke hover tip | `code-trace.json`：一動作一 `data-trace`；tip＝入口→Controller→Service 中文 |

## Performance

N/A（無 SLA／熱路徑宣告）

## Runtime Smoke（Demo-ready）

1. `.\scripts\check.ps1`  
2. `.\gradlew.bat bootRun` → :8098  
3. `.\docs\run-l0-smoke.ps1`  
4. `.\docs\run-smoke-l1.ps1`／`run-api-smoke.ps1`  
5. `.\docs\run-ui-smoke.ps1`（`/test/runner.html`）  
6. `.\docs\run-release-gate.ps1`
