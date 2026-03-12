package com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PRAction {

    OPENED("opened", true),
    SYNCHRONIZE("synchronize", true),      // new commit pushed to PR
    READY_FOR_REVIEW("ready_for_review", true),
    CLOSED("closed", false),
    LABELED("labeled", false),
    ASSIGNED("assigned", false);

    private final String action;
    private final boolean reviewable;      // should this trigger AI review?

    // Check if a raw string action should trigger review
    public static boolean isReviewable(String action) {
        for (PRAction pr : values()) {
            if (pr.action.equals(action)) {
                return pr.reviewable;
            }
        }
        return false;
    }
}