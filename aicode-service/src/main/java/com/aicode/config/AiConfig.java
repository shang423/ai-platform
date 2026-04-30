package com.aicode.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 大模型配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    /** 当前使用的 AI 提供商: openai / tongyi / zhipu */
    private String provider = "openai";

    private ProviderConfig openai = new ProviderConfig();
    private ProviderConfig tongyi = new ProviderConfig();
    private ProviderConfig zhipu = new ProviderConfig();

    @Data
    public static class ProviderConfig {
        private String baseUrl;
        private String apiKey;
        private String model;
    }

    /** 获取当前提供商的 Base URL */
    public String getBaseUrl() {
        return switch (provider.toLowerCase()) {
            case "tongyi" -> tongyi.getBaseUrl();
            case "zhipu"  -> zhipu.getBaseUrl();
            default       -> openai.getBaseUrl();
        };
    }

    /** 获取当前提供商的 API Key */
    public String getApiKey() {
        return switch (provider.toLowerCase()) {
            case "tongyi" -> tongyi.getApiKey();
            case "zhipu"  -> zhipu.getApiKey();
            default       -> openai.getApiKey();
        };
    }

    /** 获取当前提供商的模型名 */
    public String getModel() {
        return switch (provider.toLowerCase()) {
            case "tongyi" -> tongyi.getModel();
            case "zhipu"  -> zhipu.getModel();
            default       -> openai.getModel();
        };
    }
}
