package com.bitbucket.prreviewer.model.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PullRequestEvent {
    
    @JsonProperty("pullrequest")
    private PullRequest pullRequest;
    
    private Repository repository;
    
    private Actor actor;
}

// Made with Bob
