package com.devlearnidea.AICodeReviewAssistant_CoreEngine.supportEntity;

import java.io.Serializable;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T>
        implements Serializable
{
    private Status status;
    private String message;
    private T response;

    public static enum Status
    {
        SUCCESS,
        FAILED,
        EXCEPTION,
        FAILURE,
        ERROR,
        USER_DEFINED_ERROR,
        CUSTOM_EXCEPTION;
    }
}