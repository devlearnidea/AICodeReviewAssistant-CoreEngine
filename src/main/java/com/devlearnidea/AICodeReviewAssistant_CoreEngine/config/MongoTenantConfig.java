package com.devlearnidea.AICodeReviewAssistant_CoreEngine.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ReadPreference;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Configuration
public class MongoTenantConfig
{
    @Value("${spring.data.mongodb.uri}")
    private String mongoUri;
    private final Map<String, MongoTemplate> tenantMongoTemplateCache = new ConcurrentHashMap<>();
    private MongoClient mongoClientInstance;

    /**
     * Shared MongoClient Bean — single connection pool reused
     */
    @Bean(name = "getMongoClient")
    public MongoClient mongoClient()
    {
        MongoClientSettings clientSettings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .applicationName("AI-CODE-ASSISTANT")
                .readPreference(ReadPreference.nearest())
                .applyToConnectionPoolSettings(builder -> builder
                        .maxSize(200)
                        .minSize(10)
                        .maxWaitTime(2, TimeUnit.MINUTES)
                        .maxConnectionIdleTime(15, TimeUnit.MINUTES)
                )
                .build();
        return this.mongoClientInstance = MongoClients.create(clientSettings);
    }

    /**
     * Shared MongoTemplate Bean for the default database
     */
    @Bean(name = "mongoTemplate")
    public MongoTemplate sharedMongoTemplate(MongoClient mongoClient)
    {
        String dbName = Objects.requireNonNull(Constant.DEFAULT_TENANT, "constant.default-tenant must be configured");
        return tenantMongoTemplateCache.computeIfAbsent(dbName, db -> new MongoTemplate(mongoClient, db));
    }

    /**
     * Utility method to create MongoTemplate for any tenant (on demand)
     * Still uses shared MongoClient
     */
    public MongoTemplate createMongoTemplateForTenant(String tenantId)
    {
        Objects.requireNonNull(mongoClientInstance, "MongoClient not yet initialized");
        Objects.requireNonNull(tenantId, "Tenant ID must not be null");
        return tenantMongoTemplateCache.computeIfAbsent(
                tenantId,
                id -> new MongoTemplate(mongoClientInstance, id)
        );
    }

    /**
     * Overloaded method with option for default tenant
     */
    public MongoTemplate mongodbDatabaseUsingTenantId(Boolean isDefaultTenant) {
        String tenantId = Boolean.TRUE.equals(isDefaultTenant)
                ? Constant.DEFAULT_TENANT
                : Objects.requireNonNull(TenantContextHolder.get().getTenantId(), "Tenant ID missing in context");
        return createMongoTemplateForTenant(tenantId);
    }
}