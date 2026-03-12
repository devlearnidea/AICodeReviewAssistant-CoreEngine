package com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Repository {
        // full_name = "username/repo-name" — needed for GitHub API calls
        @JsonProperty("full_name")
        private String fullName;
    }