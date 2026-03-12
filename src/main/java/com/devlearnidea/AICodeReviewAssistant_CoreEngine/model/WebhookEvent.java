package com.devlearnidea.AICodeReviewAssistant_CoreEngine.model;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.WebhookStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Document
public class WebhookEvent {
    @Id
    private UUID id;
    private String action;
    private Integer prNumber;
    private String prTitle;
    private String repoFullName;
    private String senderLogin;
    private String diffUrl;
    private String headSha;
    private WebhookStatus status;
    private String reviewResult;
    private LocalDateTime receivedAt;
    private LocalDateTime reviewedAt;
}