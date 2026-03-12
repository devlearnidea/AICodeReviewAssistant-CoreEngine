package com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Branch {
        // sha = unique commit ID, used to post review comments on exact commit
        @JsonProperty("sha")
        private String sha;
    }