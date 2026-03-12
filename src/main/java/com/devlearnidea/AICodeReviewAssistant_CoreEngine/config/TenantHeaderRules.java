package com.devlearnidea.AICodeReviewAssistant_CoreEngine.config;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.TenantHeader;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class TenantHeaderRules {

    private final AntPathMatcher matcher = new AntPathMatcher();
    private final Map<String, Set<TenantHeader>> rules = new LinkedHashMap<>();

    public TenantHeaderRules(){
        rules.put("/core/actuator/**",          EnumSet.noneOf(TenantHeader.class));
        rules.put("/core/health/**",             EnumSet.noneOf(TenantHeader.class));
        rules.put("/core/webhook/github",        EnumSet.noneOf(TenantHeader.class));
    }

    public Set<TenantHeader> getRequiredHeadersFor(String path) {
        return rules.entrySet().stream()
                .filter(e -> matcher.match(e.getKey(), path))
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(EnumSet.of(TenantHeader.TENANT_ID, TenantHeader.USER_NAME)); // default — require both
    }
}