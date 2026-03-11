package com.devlearnidea.AICodeReviewAssistant_CoreEngine.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "constant")
public class Constant
{

    private String defaultTenant;
    private String tenantHeader;
    private String usernameHeader;
    private String correlationId;
    private String encryptionKey;
    private String exceptionSenderEmailAddress;

    public static String DEFAULT_TENANT;
    public static String TENANT_HEADER;
    public static String USERNAME_HEADER;
    public static String CORRELATION_ID_HEADER;
    public static String ENCRYPTION_KEY;
    public static String EXCEPTION_SENDER_EMAIL_ADDRESS;

    @PostConstruct
    public void init() {
        DEFAULT_TENANT = this.defaultTenant;
        TENANT_HEADER = this.tenantHeader;
        USERNAME_HEADER = this.usernameHeader;
        CORRELATION_ID_HEADER = this.correlationId;
        ENCRYPTION_KEY = this.encryptionKey;
        EXCEPTION_SENDER_EMAIL_ADDRESS = this.exceptionSenderEmailAddress;
    }
}