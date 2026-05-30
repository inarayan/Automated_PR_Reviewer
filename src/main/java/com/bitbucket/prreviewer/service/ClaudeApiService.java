package com.bitbucket.prreviewer.service;

import com.bitbucket.prreviewer.config.ClaudeConfig;
import com.bitbucket.prreviewer.model.review.ReviewResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaudeApiService {
    
    private final WebClient.Builder webClientBuilder;
    private final ClaudeConfig claudeConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Review a pull request diff using Claude API
     */
    public ReviewResult reviewPullRequest(String diff, String prTitle, String prDescription) {
        log.info("Sending PR diff to Claude for review");
        
        String prompt = buildReviewPrompt(diff, prTitle, prDescription);
        
        try {
            String requestBody = buildClaudeRequest(prompt);
            
            String response = webClientBuilder.build()
                    .post()
                    .uri(claudeConfig.getApi().getBaseUrl() + "/messages")
                    .header("x-api-key", claudeConfig.getApi().getKey())
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            log.debug("Received response from Claude API");
            return parseClaudeResponse(response);
            
        } catch (Exception e) {
            log.error("Error calling Claude API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get review from Claude API", e);
        }
    }
    
    private String buildReviewPrompt(String diff, String prTitle, String prDescription) {
        return String.format("""
                You are an expert code reviewer. Please review the following pull request and provide detailed feedback.
                
                Pull Request Title: %s
                
                Pull Request Description: %s
                
                Diff:
                ```
                %s
                ```
                
                Please provide:
                1. A summary of the changes
                2. Specific comments on code quality, potential bugs, security issues, and best practices
                3. An overall assessment
                
                Format your response as JSON with the following structure:
                {
                  "summary": "Brief summary of changes",
                  "comments": [
                    {
                      "fileName": "path/to/file",
                      "lineNumber": 10,
                      "severity": "WARNING",
                      "message": "Issue description",
                      "suggestion": "How to fix it"
                    }
                  ],
                  "overallAssessment": "Overall review conclusion"
                }
                """, 
                prTitle != null ? prTitle : "No title provided",
                prDescription != null ? prDescription : "No description provided",
                diff);
    }
    
    private String buildClaudeRequest(String prompt) throws Exception {
        Map<String, Object> request = Map.of(
            "model", claudeConfig.getModel(),
            "max_tokens", claudeConfig.getMaxTokens(),
            "messages", List.of(
                Map.of(
                    "role", "user",
                    "content", prompt
                )
            )
        );
        
        return objectMapper.writeValueAsString(request);
    }
    
    private ReviewResult parseClaudeResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("content").get(0).path("text");
            String reviewText = content.asText();
            
            // Extract JSON from the response (Claude might wrap it in markdown)
            String jsonText = extractJson(reviewText);
            
            JsonNode reviewJson = objectMapper.readTree(jsonText);
            
            ReviewResult result = new ReviewResult();
            result.setSummary(reviewJson.path("summary").asText());
            result.setOverallAssessment(reviewJson.path("overallAssessment").asText());
            
            List<ReviewResult.Comment> comments = new ArrayList<>();
            JsonNode commentsNode = reviewJson.path("comments");
            if (commentsNode.isArray()) {
                for (JsonNode commentNode : commentsNode) {
                    ReviewResult.Comment comment = ReviewResult.Comment.builder()
                            .fileName(commentNode.path("fileName").asText())
                            .lineNumber(commentNode.path("lineNumber").asInt(0))
                            .severity(commentNode.path("severity").asText("INFO"))
                            .message(commentNode.path("message").asText())
                            .suggestion(commentNode.path("suggestion").asText())
                            .build();
                    comments.add(comment);
                }
            }
            result.setComments(comments);
            
            log.info("Successfully parsed Claude response with {} comments", comments.size());
            return result;
            
        } catch (Exception e) {
            log.error("Error parsing Claude response: {}", e.getMessage(), e);
            // Return a basic result if parsing fails
            return ReviewResult.builder()
                    .summary("Review completed but response parsing failed")
                    .overallAssessment("Unable to parse detailed review")
                    .comments(new ArrayList<>())
                    .build();
        }
    }
    
    private String extractJson(String text) {
        // Try to extract JSON from markdown code blocks
        int jsonStart = text.indexOf("{");
        int jsonEnd = text.lastIndexOf("}");
        
        if (jsonStart >= 0 && jsonEnd > jsonStart) {
            return text.substring(jsonStart, jsonEnd + 1);
        }
        
        return text;
    }
}

// Made with Bob
