package com.bitbucket.prreviewer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "bitbucket")
public class BitbucketConfig {
    
    private String username;
    private String appPassword;
    private String workspace;
    
    private Api api = new Api();
    
    @Data
    public static class Api {
        private String baseUrl = "https://api.bitbucket.org/2.0";
    }
}

// Made with Bob
