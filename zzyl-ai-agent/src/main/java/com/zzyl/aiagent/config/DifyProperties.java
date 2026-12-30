package com.zzyl.aiagent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Dify 智能体配置。
 * <p>
 * 在 Dify 里创建好「Agent / 聊天助手」并关联知识库后，
 * 把应用 API 密钥填到 dify.api-key，即可让智能咨询走 Dify。
 * </p>
 */
@Component
@ConfigurationProperties(prefix = "dify")
public class DifyProperties {

    private boolean enabled = false;
    private String baseUrl = "https://api.dify.ai";
    private String apiKey;

    /** 是否已具备调用 Dify 的条件 */
    public boolean isReady() {
        return enabled && StringUtils.hasText(apiKey);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
