package com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GitHubEventType {

    PULL_REQUEST("pull_request"),
    PUSH("push"),
    PULL_REQUEST_REVIEW("pull_request_review"),
    PULL_REQUEST_REVIEW_COMMENT("pull_request_review_comment"),
    PING("ping");                           // GitHub sends this when webhook is first registered

    private final String eventName;
    public boolean matches(String rawEvent) {
        return this.eventName.equals(rawEvent);
    }
}