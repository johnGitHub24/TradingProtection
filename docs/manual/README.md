# TradingProtection 操作手冊（EOS 機制 5）

> **佔位 HTML 不算完成。** 必須 `bootRun` 後跑 `.\docs\run-manual.ps1` 產出**真截圖**＋紅框標註。

## 產生

```powershell
.\gradlew.bat bootRun          # :8098 UP
.\docs\run-manual.ps1          # 首次加 -InstallDeps
# 或 .\docs\run-manual.ps1 -Headed
```

產出：`操作手冊.html`／`.md`／`shots/*.png`  
下次 `bootRun` 經 `processResources` 掛到 `/manual/`。

## 劇本

- `flows.mjs` — 步驟與 callout（sel 必須畫面上找得到）
- `build-manual.mjs` — Puppeteer 執行器（金樣結構＝公版 generic＋本倉 UI）

金樣對照：TradingWebSocket／PreTradeRiskEngine；完整度上限 FinTechDemo。
