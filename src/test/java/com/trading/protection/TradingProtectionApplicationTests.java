package com.trading.protection;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 應用上下文啟動煙霧（整合標籤）。
 */
@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class TradingProtectionApplicationTests {

    @Test
    void contextLoads() {
        // Spring context boots with privacy keys
    }
}
