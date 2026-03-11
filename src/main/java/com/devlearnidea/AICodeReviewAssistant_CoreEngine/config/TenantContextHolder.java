package com.devlearnidea.AICodeReviewAssistant_CoreEngine.config;

import com.devlearnidea.AICodeReviewAssistant_CoreEngine.utils.TenantContext;

public final class TenantContextHolder
{
    public static final ScopedValue<TenantContext> CONTEXT = ScopedValue.newInstance();

    private TenantContextHolder() {}

    public static TenantContext get()
    {
        return CONTEXT.isBound() ? CONTEXT.get() : null;
    }

    public static void run(TenantContext context, Runnable action)
    {
        ScopedValue.where(CONTEXT, context).run(action);
    }
}