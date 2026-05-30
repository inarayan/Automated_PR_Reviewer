package com.bitbucket.prreviewer.service;

import com.bitbucket.prreviewer.config.BitbucketConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class BitbucketApiService {
    
    private final WebClient.Builder webClientBuilder;
    private final BitbucketConfig bitbucketConfig;
    private final RestTemplate restTemplate;
    
    /**
     * Fetch the diff for a pull request
     */
    public String fetchPullRequestDiff(String workspace, String repoSlug, Long prId) {
        log.info("Fetching PR diff for workspace: {}, repo: {}, PR: {}", workspace, repoSlug, prId);
        
        String url = String.format("%s/repositories/%s/%s/pullrequests/%d/diff",
                bitbucketConfig.getApi().getBaseUrl(),
                workspace,
                repoSlug,
                prId);
        
        log.debug("Fetching diff from URL: {}", url);
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", getBasicAuthHeader());
            headers.set("Accept", "application/json");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );
            
            String diff = response.getBody();
            
            log.debug("Successfully fetched PR diff, size: {} bytes", diff != null ? diff.length() : 0);
            
            if (diff != null && !diff.isEmpty()) {
                log.info("Diff content preview (first 200 chars): {}",
                    diff.substring(0, Math.min(200, diff.length())));
            } else {
                log.warn("Received empty or null diff response");
            }
            
            return diff;
        } catch (Exception e) {
            log.error("Error fetching PR diff: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch PR diff from Bitbucket", e);
        }
    }
    
    /**
     * Post a comment on a pull request
     */
    public void postComment(String workspace, String repoSlug, Long prId, String comment) {
        log.info("Posting comment to PR: {}/{}/{}", workspace, repoSlug, prId);
        
        String url = String.format("%s/repositories/%s/%s/pullrequests/%d/comments",
                bitbucketConfig.getApi().getBaseUrl(),
                workspace,
                repoSlug,
                prId);
        
        String requestBody = String.format("{\"content\": {\"raw\": \"%s\"}}", 
                escapeJson(comment));
        
        try {
            webClientBuilder.build()
                    .post()
                    .uri(url)
                    .header("Authorization", getBasicAuthHeader())
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            log.info("Successfully posted comment to PR");
        } catch (Exception e) {
            log.error("Error posting comment to PR: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to post comment to Bitbucket PR", e);
        }
    }
    
    private String getBasicAuthHeader() {
        String auth = bitbucketConfig.getUsername() + ":" + bitbucketConfig.getAppPassword();
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encodedAuth;
    }
    
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}

// Made with Bob
