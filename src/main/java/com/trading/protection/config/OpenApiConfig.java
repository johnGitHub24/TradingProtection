package com.trading.protection.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 【職責】OpenAPI／Swagger 基本資訊。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tradingProtectionOpenApi() {
        return new OpenAPI().info(new Info()
                .title("TradingProtection API")
                .description("Privacy Layer：去識別化／假名化／AES-GCM 加密")
                .version("0.1.0"));
    }
}
