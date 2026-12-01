# TradingProtection

FinTech **Privacy Layer** Demo：去識別化＋HMAC 假名化＋AES-256-GCM 加密＋遮罩／泛化＋解密稽核。

- 埠：**8098**
- 規格：[TradingProtection-SPEC.md](TradingProtection-SPEC.md)
- 驗證：`.\scripts\check.ps1`
- 本機：`.\gradlew.bat bootRun` → http://localhost:8098/（勿對 `*Application` 綠箭頭）

## 文件入口

| 文件 | 說明 |
|------|------|
| [TradingProtection-SPEC.md](TradingProtection-SPEC.md) | 權威規格 |
| [API規格書.md](API規格書.md) | API 契約 |
| [docs/名詞小辭典.md](docs/名詞小辭典.md) | 每詞白話＋API 使用範本 |
| [docs/architecture.md](docs/architecture.md) | 架構 |
| [docs/testing.md](docs/testing.md) | Case／Smoke |
| [docs/資料庫設計.md](docs/資料庫設計.md) | Schema |
| [docs/codeGraphic.html](docs/codeGraphic.html) | 架構圖（Tab） |
| [CLAUDE.md](CLAUDE.md) | 薄專案規則 |

## 快速驗證

```powershell
.\scripts\check.ps1
.\gradlew.bat bootRun
# 另開：.\docs\run-release-gate.ps1
```
