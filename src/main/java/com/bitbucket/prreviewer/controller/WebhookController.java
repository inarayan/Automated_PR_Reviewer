package com.bitbucket.prreviewer.controller;

import com.bitbucket.prreviewer.model.webhook.PullRequestEvent;
import com.bitbucket.prreviewer.service.PrReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class WebhookController {
    
    private final PrReviewService prReviewService;
    


    /**
     * Endpoint to receive Bitbucket webhook notifications
     */
    @PostMapping("/bitbucket")
    public ResponseEntity<String> handleBitbucketWebhook(
            @RequestBody PullRequestEvent event,
            @RequestHeader(value = "X-Event-Key", required = false) String eventKey) {
        
        log.info("Received Bitbucket webhook event: {}", eventKey);
        
        try {
            // Only process pull request created and updated events
            if (eventKey != null && (eventKey.equals("pullrequest:created") || 
                                     eventKey.equals("pullrequest:updated"))) {
                
                log.info("Processing pull request event for PR #{}", 
                        event.getPullRequest() != null ? event.getPullRequest().getId() : "unknown");
                
                // Process the PR asynchronously to avoid blocking the webhook response
                new Thread(() -> prReviewService.processPullRequest(event)).start();
                
                return ResponseEntity.ok("Webhook received and processing started");
            } else {
                log.debug("Ignoring event type: {}", eventKey);
                return ResponseEntity.ok("Event type not processed");
            }
            
        } catch (Exception e) {
            log.error("Error handling webhook: {}", e.getMessage(), e);
            // Return 200 anyway to avoid webhook retries
            return ResponseEntity.ok("Webhook received but processing failed");
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Bitbucket PR Reviewer is running");
    }
}

// Made with Bob
