package com.bitbucket.prreviewer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "anthropic")
public class ClaudeConfig {
    
    private String model = "claude-3-5-sonnet-20241022";
    private Integer maxTokens = 4096;
    
    private Api api = new Api();
    
    @Data
    public static class Api {
        private String key;
        private String baseUrl = "https://api.anthropic.com/v1";
    }
}

// Made with Bob
