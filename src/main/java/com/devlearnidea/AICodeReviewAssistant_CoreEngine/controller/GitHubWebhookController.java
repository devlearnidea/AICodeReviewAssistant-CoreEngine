package com.devlearnidea.AICodeReviewAssistant_CoreEngine.controller;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto.PullRequestEventDTO;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.GitHubEventType;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.service.WebHookService;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.webhook.WebhookVerificationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class GitHubWebhookController {

    private final WebhookVerificationFilter verificationService;
    private final WebHookService webhookService;
    private final ObjectMapper objectMapper;

    @PostMapping("/github")
    public ResponseEntity<String> handleGitHubWebhook(
            @RequestBody String rawPayload,
            @RequestHeader("X-Hub-Signature-256") String signature,
            @RequestHeader("X-GitHub-Event") String eventType,
            @RequestHeader("X-GitHub-Delivery") String deliveryId) {

        log.info("GitHub webhook received | event: {} | delivery: {}",
            eventType, deliveryId);

        // Step 1 — Verify signature
        if (!verificationService.isValidSignature(rawPayload, signature)) {
            log.warn("Invalid signature | delivery: {}", deliveryId);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body("Invalid signature");
        }

        // Step 2 — Only handle pull_request events
        if (!GitHubEventType.PULL_REQUEST.matches(eventType)) {
            log.info("Ignoring event type: {}", eventType);
            return ResponseEntity.ok("Event ignored: " + eventType);
        }

        // Step 3 — Parse raw JSON to DTO
        try {
            PullRequestEventDTO dto = objectMapper.readValue(rawPayload, PullRequestEventDTO.class);
            webhookService.handlePullRequestEvent(dto);

        } catch (Exception e) {
            log.error("Failed to parse webhook payload | delivery: {}", deliveryId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid payload");
        }

        // Step 5 — Return 200 immediately
        return ResponseEntity.ok("Webhook received");
    }
}