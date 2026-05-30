package com.bitbucket.prreviewer.model.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Actor {
    
    private String uuid;
    
    private String username;
    
    @JsonProperty("display_name")
    private String displayName;
    
    private String nickname;
    
    private String type;
    
    private Links links;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Links {
        private Link self;
        private Link html;
        private Link avatar;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Link {
        private String href;
    }
}

// Made with Bob
