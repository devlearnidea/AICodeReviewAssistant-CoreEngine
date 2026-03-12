package com.devlearnidea.AICodeReviewAssistant_CoreEngine.repository;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.config.MongoTenantConfig;
import org.springframework.stereotype.Repository;

@Repository
public class WebhookEventRepository extends GenericMongoRepository
{
    public WebhookEventRepository(MongoTenantConfig mongoTenantConfig){super(mongoTenantConfig);}
}
