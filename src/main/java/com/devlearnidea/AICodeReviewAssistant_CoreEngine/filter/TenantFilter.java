package com.devlearnidea.AICodeReviewAssistant_CoreEngine.filter;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.config.TenantContextHolder;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.config.TenantHeaderRules;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.enums.TenantHeader;
import com.devlearnidea.AICodeReviewAssistant_CoreEngine.utils.TenantContext;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class TenantFilter implements Filter {
    private final TenantHeaderRules tenantHeaderRules;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();
        Set<TenantHeader> requiredHeaders = tenantHeaderRules.getRequiredHeadersFor(path);

        Map<TenantHeader, String> headerValues = extractHeaders(request);

        // Validate required headers
        for (TenantHeader required : requiredHeaders) {
            if (headerValues.get(required) == null) {
                log.warn("⚠️ Missing required header '{}' for endpoint {}", required.name(), path);
                response.setContentType("application/json");
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.getWriter().write("{\"error\":\"Missing required header: " + required.name() + "\"}");
                return;
            }
        }

        // Keep only TENANT_ID and USER_NAME
        String tenantId = headerValues.get(TenantHeader.TENANT_ID);
        String userName = headerValues.get(TenantHeader.USER_NAME);

        TenantContext ctx = new TenantContext(tenantId, userName);

        // Populate MDC with only tenantId and userName
        putIfNotNull(TenantHeader.TENANT_ID.name(), tenantId);
        putIfNotNull(TenantHeader.USER_NAME.name(), userName);

        TenantContextHolder.run(ctx, () -> {
            try {
                chain.doFilter(req, res);
            } catch (IOException | ServletException e) {
                log.error("Error during request processing", e);
                throw new RuntimeException(e);
            } finally {
                MDC.clear();
            }
        });
    }

    private Map<TenantHeader, String> extractHeaders(HttpServletRequest request) {
        Map<TenantHeader, String> headers = new EnumMap<>(TenantHeader.class);
        for (TenantHeader header : TenantHeader.values()) {
            headers.put(header, request.getHeader(header.name()));
        }
        return headers;
    }

    private void putIfNotNull(String key, String value) {
        if (value != null && !value.isEmpty()) {
            MDC.put(key, value);
        }
    }
}