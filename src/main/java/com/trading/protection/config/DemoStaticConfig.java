package com.trading.protection.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 【職責】同埠 Demo 靜態目錄 URL → 實際 HTML（Spring 不會自動解析目錄 index）。
 * <p>【技巧】只用 {@code addRedirectViewController}；<b>禁止</b>自訂 {@code ResourceHandler}
 * 覆蓋 {@code /docs/**}／{@code /blueprint/**}（會蓋掉 Boot 預設 {@code classpath:/static/} 導致 404）。
 * <p>【概念】與 TradingWebSocket／公版 {@code DemoStaticConfig.java.template} 同契約。
 * <p>【邊界】只做路徑導向；檔案須在 {@code src/main/resources/static/}（改完須 processResources＋重啟 bootRun）。
 */
@Configuration
public class DemoStaticConfig implements WebMvcConfigurer {

    /**
     * 將藍圖／文件目錄 URL 導向實際 HTML。
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/blueprint", "/blueprint/index.html");
        registry.addRedirectViewController("/blueprint/", "/blueprint/index.html");
        registry.addRedirectViewController("/docs", "/docs/architecture.html");
        registry.addRedirectViewController("/docs/", "/docs/architecture.html");
        registry.addRedirectViewController("/docs/reports/unit", "/docs/reports/unit/index.html");
        registry.addRedirectViewController("/docs/reports/unit/", "/docs/reports/unit/index.html");
        registry.addRedirectViewController("/docs/reports/integration", "/docs/reports/integration/index.html");
        registry.addRedirectViewController("/docs/reports/integration/", "/docs/reports/integration/index.html");
        registry.addRedirectViewController("/manual", "/manual/%E6%93%8D%E4%BD%9C%E6%89%8B%E5%86%8A.html");
        registry.addRedirectViewController("/manual/", "/manual/%E6%93%8D%E4%BD%9C%E6%89%8B%E5%86%8A.html");
    }
}
