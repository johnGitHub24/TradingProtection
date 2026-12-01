package com.trading.protection.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 【職責】啟用 Privacy 設定綁定與相關 Bean 掃描入口。
 * <p>【技巧】透過 {@link EnableConfigurationProperties} 掛上 {@link PrivacyProperties}。
 * <p>【概念】Privacy Layer 設定與業務模組解耦，便於日後換成 KMS。
 */
@Configuration
@EnableConfigurationProperties(PrivacyProperties.class)
public class PrivacyConfig {
}
