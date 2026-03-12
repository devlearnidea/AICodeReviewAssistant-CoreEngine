package com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PullRequestEventDTO
{
    @JsonProperty("action")
    private String action;

    @JsonProperty("number")
    private Integer prNumber;

    @JsonProperty("pull_request")
    private PullRequest pullRequest;

    @JsonProperty("repository")
    private Repository repository;

    @JsonProperty("sender")
    private Sender sender;
}