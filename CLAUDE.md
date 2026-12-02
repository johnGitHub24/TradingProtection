# TradingProtection — 專案規則（薄）

繼承：EngineeringOS eos-minimal @ **0.1.29**
公版：`EngineeringOS/eos-minimal/`
權威規格：[TradingProtection-SPEC.md](TradingProtection-SPEC.md)

## EOS 採用模式
- eos-adoption: demo-ready-full
- demo-presentation: on # docs/eos-demo.profile.json

## 與公版差異

- Backend port: **8098**
- Framework: Spring Boot 3.2 · Java 21 · JPA
- DB: H2（dev/test）／PostgreSQL（prod）
- optional-frontend: **yes**（同埠 Vue-free 靜態 `src/main/resources/static/`）
- 驗證入口：`.\scripts\check.ps1`（`gradlew check`＝unit + integration）
- 本機 Demo：IntelliJ／Gradle `bootRun`（**勿**對 `*Application` 綠箭頭）→ http://localhost:8098/
- **Demo-ready：** `bootRun` 後 `.\docs\run-release-gate.ps1`；UI Smoke `/test/runner.html`
- Docs standard：`knowledge/documentation.md`
- **機密＝`.env`：** `env.example`（進 git）＋`scripts/init-env.ps1`；`bootRun` 依賴 `initEnv` 自動產生；yml `${APP_CRYPTO_AES_KEY}`／`${APP_CRYPTO_HMAC_KEY}` 無預設；測試以 Gradle `environment` 注入假值（EOS `security.md` §機密與 `.env` SOP）
- 無 Spring Security 模組 → RBAC 以 `X-Privacy-Role` Demo 標頭；無獨立 `docs/驗證設計.md`（角色說明見 SPEC／architecture）

## 本專案專屬

- Domain: **資料保護 Privacy Layer** — 去識別化＋假名化（HMAC-SHA-256）＋敏感欄位加密（AES-256-GCM）＋遮罩／泛化＋解密 Audit
- Case：CRYPTO-001／002、MASK-001／002、PRIV-001～003（單元＋整合成對）、DASH-001
- hover 呼叫鏈：`static/code-trace.json`
- 架構：`docs/architecture.md`；DB：`docs/資料庫設計.md`；測試：`docs/testing.md`
- API：[API規格書.md](API規格書.md)
- **注意：** HMAC 假名化 ≠ 完全匿名化；Demo 金鑰不可用於正式環境

## 註解深度
- comment_verbosity: **detailed**
- 權威：`EngineeringOS/eos-minimal/knowledge/comments.md` §0／§3b（eos-minimal @ 0.1.29）
- 結構：【職責】【技巧】【概念】；簡單 getter 可併入類別說明

## Git Remote
- 帳號：`johnGitHub24`；一專案一 repo
- 規範：`EngineeringOS/eos-minimal/knowledge/專案上船-GitHub.md`

## 回寫
問題與公版改善建議 → `EngineeringOS/eos-minimal/feedback/SYNC_LOG.md`
