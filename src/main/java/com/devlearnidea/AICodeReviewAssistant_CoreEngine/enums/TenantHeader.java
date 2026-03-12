package com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum TenantHeader
{
    TENANT_ID("x-tenant-id",true),
    USER_NAME("x-user",true);

    private final String key;
    private final boolean value;
}
