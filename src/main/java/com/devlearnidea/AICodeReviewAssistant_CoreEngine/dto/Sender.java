package com.devlearnidea.AICodeReviewAssistant_CoreEngine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
    public class Sender {
        // login = GitHub username of who opened the PR
        @JsonProperty("login")
        private String login;
    }