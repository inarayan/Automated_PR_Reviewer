package com.bitbucket.prreviewer.service;

import com.bitbucket.prreviewer.model.review.ReviewResult;
import com.bitbucket.prreviewer.model.webhook.PullRequestEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrReviewService {
    
    private final BitbucketApiService bitbucketApiService;
    private final ClaudeApiService claudeApiService;
    private final CommentService commentService;
    
    /**
     * Process a pull request event and perform review
     */
    public void processPullRequest(PullRequestEvent event) {
        try {
            log.info("Processing PR #{}: {}", 
                    event.getPullRequest().getId(), 
                    event.getPullRequest().getTitle());
            
            // Extract PR details
            String workspace = event.getRepository().getFullName().split("/")[0];
            String repoSlug = event.getRepository().getName();
            Long prId = event.getPullRequest().getId();
            String prTitle = event.getPullRequest().getTitle();
            String prDescription = event.getPullRequest().getDescription();
            
            // Fetch PR diff from Bitbucket
            log.info("Fetching PR diff...");
            String diff = bitbucketApiService.fetchPullRequestDiff(workspace, repoSlug, prId);
            
            if (diff == null || diff.isEmpty()) {
                log.warn("No diff found for PR #{}", prId);
                return;
            }
            
            // Send diff to Claude for review
            log.info("Requesting review from Claude...");
            ReviewResult review = claudeApiService.reviewPullRequest(diff, prTitle, prDescription);
            
            // Post review comments back to Bitbucket
            log.info("Posting review comments to Bitbucket...");
            commentService.postReviewComments(workspace, repoSlug, prId, review);
            
            log.info("Successfully completed review for PR #{}", prId);
            
        } catch (Exception e) {
            log.error("Error processing pull request: {}", e.getMessage(), e);
            // Don't rethrow - we don't want to fail the webhook
        }
    }
}

// Made with Bob
