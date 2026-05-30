package com.bitbucket.prreviewer.model.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResult {
    
    private String summary;
    
    private List<Comment> comments;
    
    private String overallAssessment;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Comment {
        private String fileName;
        private Integer lineNumber;
        private String severity; // INFO, WARNING, ERROR
        private String message;
        private String suggestion;
    }
}

// Made with Bob
