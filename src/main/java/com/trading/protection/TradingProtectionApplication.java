package com.trading.protection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 【職責】TradingProtection 啟動入口（Privacy Layer：去識別化／假名化／加密）。
 * <p>【技巧】Gradle {@code bootRun} 啟動；勿對本類綠箭頭（Windows 易 0xC0000005）。
 * <p>【概念】共用 Privacy Layer，而非各業務模組各自實作加密。
 */
@SpringBootApplication
public class TradingProtectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(TradingProtectionApplication.class, args);
    }
}
