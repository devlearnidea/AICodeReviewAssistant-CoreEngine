package com.devlearnidea.AICodeReviewAssistant_CoreEngine.repository;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.config.MongoTenantConfig;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.config.TenantContextHolder;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.supportEntity.Audit;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public class GenericMongoRepository
{
    private final MongoTenantConfig mongoTenantConfig;

    public GenericMongoRepository(MongoTenantConfig mongoTenantConfig)
    {
        this.mongoTenantConfig = mongoTenantConfig;
    }

    public <T> List<T> find(Query query, Class<T> clazz, boolean isDefaultTenant, String collectionName)
    {

        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.find(query, clazz, collectionName);
    }

    public <T> T findOne(Query query, Class<T> clazz,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.findOne(query, clazz, collectionName);
    }

    public <T> T save(T entity,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.save(entity, collectionName);
    }

    public <T> void delete(Query query, Class<T> clazz,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        mongoTemplate.remove(query, clazz, collectionName);
    }

    public <T> Collection<T> insertAll(Collection<T> batchToSave,  Boolean isDefaultTenant, String collectionName)
    {
        Assert.notNull(batchToSave, "BatchToSave must not be null");
        Assert.notNull(collectionName, "CollectionName must not be null");

        if (batchToSave.isEmpty()) {
            return List.of(); // Return empty list if input is empty
        }

        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.insert(batchToSave, collectionName);
    }

    public long count(Query query,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.count(query, collectionName);
    }

    public boolean exists(Query query,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.exists(query, collectionName);
    }

    public <E, R> List<R> findDistinct(Query query,  Boolean isDefaultTenant, String field, String collectionName, Class<E> entityClazz, Class<R> resultClazz)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.findDistinct(query, field, collectionName, entityClazz, resultClazz);
    }

    public <T> List<T> aggregate(Aggregation aggregation, Class<T> clazz,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.aggregate(aggregation, collectionName, clazz).getMappedResults();
    }

    public <T> T aggregateUniqueResult(Aggregation aggregation, Class<T> clazz,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.aggregate(aggregation, collectionName, clazz).getUniqueMappedResult();
    }

    public <T> AggregationResults<T> aggregateForUniqueMapped(Aggregation aggregation, Class<T> clazz,  boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.aggregate(aggregation, collectionName, clazz);
    }

    public <T> void saveAll(List<T> documents,  Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);

        documents.parallelStream().forEach(document -> mongoTemplate.save(document, collectionName));
    }

    public UpdateResult updateMulti(Query query, Update update, 
            Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        update.set(Audit.Fields.lastModifiedBy, TenantContextHolder.get().getUserName())
                .set(Audit.Fields.lastModifiedDate, Instant.now());

        return mongoTemplate.updateMulti(query, update, collectionName);
    }

    public BulkWriteResult bulkWrite(List<UpdateOneModel<Document>> bulkOperations, 
            Boolean isDefaultTenant, String collectionName)
    {
        MongoTemplate mongoTemplate = mongoTenantConfig.mongodbDatabaseUsingTenantId(isDefaultTenant);
        return mongoTemplate.getCollection(collectionName).bulkWrite(bulkOperations);
    }
}
