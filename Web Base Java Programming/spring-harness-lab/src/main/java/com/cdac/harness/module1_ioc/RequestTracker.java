package com.cdac.harness.module1_ioc;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Prototype scope: Spring creates a brand-new instance every time this bean is requested.
 */
@Component
@Scope("prototype")
public class RequestTracker {

    private final String requestId = UUID.randomUUID().toString();

    public String getRequestId() {
        return requestId;
    }
}
