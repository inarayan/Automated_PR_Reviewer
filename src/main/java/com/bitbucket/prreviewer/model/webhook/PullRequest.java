package com.bitbucket.prreviewer.model.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PullRequest {
    
    private Long id;
    
    private String title;
    
    private String description;
    
    private String state;
    
    @JsonProperty("created_on")
    private String createdOn;
    
    @JsonProperty("updated_on")
    private String updatedOn;
    
    private Source source;
    
    private Destination destination;
    
    private Actor author;
    
    private Links links;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Source {
        private Branch branch;
        private Repository repository;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Destination {
        private Branch branch;
        private Repository repository;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Branch {
        private String name;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Links {
        private Link self;
        private Link html;
        private Link diff;
        private Link comments;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Link {
        private String href;
    }
}

// Made with Bob
