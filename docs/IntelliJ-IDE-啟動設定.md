# TradingProtection — IntelliJ 啟動

## 正確做法

1. **Open** 專案根目錄（含 `gradlew`／`settings.gradle` 那層）
2. Project SDK = **JDK 21**
3. Gradle Sync
4. Run 選單選 **`bootRun (Gradle)`** 或 **`TradingProtectionApplication`**（兩者皆為 Gradle `bootRun`）
5. 瀏覽器開 http://localhost:8098/

## 不要做

- **不要**對 `TradingProtectionApplication.java` 按綠箭頭（Windows 易 0xC0000005）

## 若 Run 下拉是空的

在專案根執行：

```powershell
.\scripts\fix-intellij-run.ps1
```

然後 **關閉並重新開啟** IntelliJ 專案，再看 Run 下拉。
