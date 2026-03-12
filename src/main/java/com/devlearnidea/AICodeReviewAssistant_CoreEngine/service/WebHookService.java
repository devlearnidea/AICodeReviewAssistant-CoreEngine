package com.devlearnidea.AICodeReviewAssistant_CoreEngine.service;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto.PullRequestEventDTO;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.PRAction;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.WebhookStatus;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.model.WebhookEvent;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.repository.WebhookEventRepository;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.utils.CommonFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
@Service
public class WebHookService
{
    private final WebhookEventRepository webhookEventRepository;

    public void handlePullRequestEvent(PullRequestEventDTO dto) {

        String action = dto.getAction();
        log.info("Handling PR event | action: {} | PR#{} | repo: {}",
                action, dto.getPrNumber(), dto.getRepository().getFullName());

        // If action is not reviewable — save as IGNORED and stop
        // No point running AI review on PR closed/labeled/assigned events
        if (!PRAction.isReviewable(action)) {
            log.info("Ignoring non-reviewable PR action: {}", action);
            saveEvent(dto, WebhookStatus.IGNORED);
            return;
        }

        // Save to MongoDB with RECEIVED status first
        // Why save before review? — if app crashes mid-review, we have a record
        WebhookEvent event = saveEvent(dto, WebhookStatus.RECEIVED);

        // Trigger AI review asynchronously
        // Why async? — GitHub expects 200 response within 10 seconds
        // AI review can take 30+ seconds — we can't make GitHub wait
        triggerAsyncReview(event);
    }

    private WebhookEvent saveEvent(PullRequestEventDTO dto, WebhookStatus status) {
        WebhookEvent event = new WebhookEvent();
        event.setAction(dto.getAction());
        event.setPrNumber(dto.getPrNumber());
        event.setPrTitle(dto.getPullRequest().getTitle());
        event.setRepoFullName(dto.getRepository().getFullName());
        event.setSenderLogin(dto.getSender().getLogin());
        event.setDiffUrl(dto.getPullRequest().getDiffUrl());
        event.setHeadSha(dto.getPullRequest().getHead().getSha());
        event.setStatus(status);
        event.setReceivedAt(LocalDateTime.now());

        WebhookEvent saved = webhookEventRepository.save(event, true, CommonFile.getCollectionName(WebhookEvent.class));
        log.info("Saved WebhookEvent | id: {} | status: {}", saved.getId(), status);
        return saved;
    }

    // @Async = runs in a separate thread
    // Main thread returns 200 to GitHub immediately
    // This method runs in background thread pool
    @Async
    public void triggerAsyncReview(WebhookEvent event) {
        log.info("Async review triggered | eventId: {} | PR#{} | repo: {}",
                event.getId(), event.getPrNumber(), event.getRepoFullName());

        // Update status to PROCESSING
        event.setStatus(WebhookStatus.AI_PROCESSING);
        webhookEventRepository.save(event, true, CommonFile.getCollectionName(WebhookEvent.class));

        // Next step → fetch diff → send to OpenAI → post comments
        // We build this next week!
        log.info("Ready for AI review | eventId: {}", event.getId());
    }
}
