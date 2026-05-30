package com.bitbucket.prreviewer.service;

import com.bitbucket.prreviewer.model.review.ReviewResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {
    
    private final BitbucketApiService bitbucketApiService;
    
    /**
     * Post review comments to Bitbucket PR
     */
    public void postReviewComments(String workspace, String repoSlug, Long prId, ReviewResult review) {
        log.info("Posting review comments for PR #{}", prId);
        
        // Build comprehensive review comment
        StringBuilder commentBuilder = new StringBuilder();
        commentBuilder.append("## 🤖 AI Code Review\n\n");
        
        // Add summary
        if (review.getSummary() != null && !review.getSummary().isEmpty()) {
            commentBuilder.append("### Summary\n");
            commentBuilder.append(review.getSummary()).append("\n\n");
        }
        
        // Add specific comments
        if (review.getComments() != null && !review.getComments().isEmpty()) {
            commentBuilder.append("### Detailed Feedback\n\n");
            
            for (ReviewResult.Comment comment : review.getComments()) {
                commentBuilder.append("#### ");
                
                // Add severity emoji
                switch (comment.getSeverity().toUpperCase()) {
                    case "ERROR":
                        commentBuilder.append("🔴 ");
                        break;
                    case "WARNING":
                        commentBuilder.append("⚠️ ");
                        break;
                    default:
                        commentBuilder.append("ℹ️ ");
                }
                
                commentBuilder.append(comment.getFileName());
                
                if (comment.getLineNumber() != null && comment.getLineNumber() > 0) {
                    commentBuilder.append(" (Line ").append(comment.getLineNumber()).append(")");
                }
                
                commentBuilder.append("\n");
                commentBuilder.append("**").append(comment.getSeverity()).append("**: ");
                commentBuilder.append(comment.getMessage()).append("\n");
                
                if (comment.getSuggestion() != null && !comment.getSuggestion().isEmpty()) {
                    commentBuilder.append("**Suggestion**: ").append(comment.getSuggestion()).append("\n");
                }
                
                commentBuilder.append("\n");
            }
        }
        
        // Add overall assessment
        if (review.getOverallAssessment() != null && !review.getOverallAssessment().isEmpty()) {
            commentBuilder.append("### Overall Assessment\n");
            commentBuilder.append(review.getOverallAssessment()).append("\n");
        }
        
        // Post the comment
        String finalComment = commentBuilder.toString();
        bitbucketApiService.postComment(workspace, repoSlug, prId, finalComment);
        
        log.info("Successfully posted review comment with {} specific feedback items", 
                review.getComments() != null ? review.getComments().size() : 0);
    }
}

// Made with Bob
