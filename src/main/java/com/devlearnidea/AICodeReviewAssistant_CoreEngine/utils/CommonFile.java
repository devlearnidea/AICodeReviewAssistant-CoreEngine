package com.devlearnidea.AICodeReviewAssistant_CoreEngine.utils;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.supportEntity.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.micrometer.common.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

@Component
@AllArgsConstructor
@Slf4j
public class CommonFile {
    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule()).disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public static String getCollectionName(Class<?> clazz)
    {
        if (clazz.isAnnotationPresent(Document.class)) {
            Document document = clazz.getAnnotation(Document.class);
            String collectionName = document.collection();
            if (collectionName.isEmpty()) {
                return convertClassName(clazz.getSimpleName());
            }
            return collectionName;
        }
        throw new IllegalArgumentException("Class " + clazz.getName() + " is not a MongoDB document.");
    }

    private static String convertClassName(String value)
    {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }

    public static <T> ResponseEntity<ApiResponse<T>> createResponse(int statusCode,
            ApiResponse.Status apiStatus,
            String message,
            T data)
    {
        return ResponseEntity.status(statusCode)
                .body(new ApiResponse<>(apiStatus, message, data));
    }

    public static Criteria createRegexCriteriaForSearch(List<String> fieldsToSearch, String searchString)
    {
        if (StringUtils.isBlank(searchString) || CollectionUtils.isEmpty(fieldsToSearch)) {
            return new Criteria(); // return empty criteria if inputs are invalid
        }

        final String trimmedSearch = searchString.trim();
        if (trimmedSearch.isEmpty()) {
            return new Criteria(); // return empty criteria if search string is blank
        }

        return new Criteria().orOperator(
                fieldsToSearch.stream()
                        .filter(Objects::nonNull)
                        .map(field -> createRegexMatch(field, trimmedSearch))
                        .filter(Objects::nonNull)
                        .toArray(Criteria[]::new)
        );
    }

    public static Sort getSortOrder(String sortField, Sort.Direction sortDirection, String defaultSortField,
            Sort.Direction defaultDirection)
    {
        String field = StringUtils.isNotBlank(sortField) ? sortField : defaultSortField;
        if (field == null) {
            field = CommonFieldName.ID;  // Default to _id if no valid field is provided
        }

        Sort.Direction direction = Objects.requireNonNullElse(sortDirection,
                Objects.requireNonNullElse(defaultDirection, Sort.Direction.ASC));
        // First apply sorting by the chosen field, then apply sorting by _id
        Sort.Order primaryOrder = new Sort.Order(direction, field);
        Sort.Order secondaryOrder = new Sort.Order(Sort.Direction.ASC, CommonFieldName.ID);  // Sort _id in ascending order

        return Sort.by(primaryOrder, secondaryOrder);
    }

    public static Criteria buildMongoAndCriteria(List<Criteria> criteriaList)
    {
        return criteriaList.isEmpty() ? new Criteria()
                : new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));
    }

    public static void addCriteriaIfNotBlank(List<Criteria> criteriaList, String fieldName, String value)
    {
        if (StringUtils.isNotBlank(value)) {
            criteriaList.add(Criteria.where(fieldName).is(value));
        }
    }

    public static void addCriteriaIfNotBlank(List<Criteria> criteriaList, String fieldName, Set<String> values)
    {
        if (!CollectionUtils.isEmpty(values)) {
            criteriaList.add(Criteria.where(fieldName).in(values));
        }
    }

    public static void addCriteriaIfNotNull(List<Criteria> criteriaList, String fieldName, Object value)
    {
        if (value != null) {
            criteriaList.add(Criteria.where(fieldName).is(value));
        }
    }

    public static String toDotSeparated(String... parts)
    {
        return String.join(".", parts);
    }

    public static void addCriteriaIfNotNullStartDate(List<Criteria> criteriaList, String fieldName, Instant value)
    {
        if (value != null) {
            criteriaList.add(Criteria.where(fieldName).gte(value));
        }
    }

    public static void addCriteriaIfNotNullForDate(List<Criteria> criteriaList, String fieldName, LocalDate value)
    {
        if (value != null) {
            ZoneId zone = ZoneOffset.UTC;
            Instant startOfDay = value.atStartOfDay(zone).toInstant();
            Instant endOfDay = value.plusDays(1).atStartOfDay(zone).toInstant();

            criteriaList.add(Criteria.where(fieldName).gte(startOfDay).lte(endOfDay));
        }
    }

    public static void addCriteriaIfNotNullEndDate(List<Criteria> criteriaList, String fieldName, Instant value)
    {
        if (value != null) {
            criteriaList.add(Criteria.where(fieldName).lte(value));
        }
    }

    public static Criteria createRegexMatch(String fieldName, String value)
    {
        if (StringUtils.isNotBlank(value)) {
            return Criteria.where(fieldName)
                    .regex(Pattern.compile(Pattern.quote(value), Pattern.CASE_INSENSITIVE));
        }
        return null;
    }

    public static <T> T parseJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("Failed to parse JSON to {}", clazz.getSimpleName(), e);
            return null;
        }
    }

    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("Failed to convert object to JSON", e);
            return null;
        }
    }
}