package com.edumanage.security;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class TenantPrincipal {
    public UUID tenantId(Jwt jwt) {
        String value = jwt.getClaimAsString("tenant_id");
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Authenticated token has no tenant_id claim");
        }
        return UUID.fromString(value);
    }
}
