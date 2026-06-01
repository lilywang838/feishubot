package com.aoying.feishubot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "claude")
public class ClaudeProperties {
    private String apiKey;
    private String apiUrl;
    private String model;
    private int maxTokens;
    private String systemPrompt;
}
