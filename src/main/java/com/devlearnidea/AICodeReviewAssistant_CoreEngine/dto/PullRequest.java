package com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PullRequest {
        @JsonProperty("title")
        private String title;

        @JsonProperty("diff_url")
        private String diffUrl;

        @JsonProperty("head")
        private Branch head;
    }