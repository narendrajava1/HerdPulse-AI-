package com.herdpulse.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantContextFilter extends OncePerRequestFilter {
    public static final String TENANT_HEADER = "X-Tenant-ID";

    private final CognitoJwtTenantResolver resolver;

    public TenantContextFilter(CognitoJwtTenantResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
                Jwt jwt = jwtAuthentication.getToken();
                var jwtTenant = resolver.resolve(jwt);
                if (jwtTenant.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN,
                            "JWT must contain a valid tenant_id claim");
                    return;
                }

                UUID jwtTenantId = jwtTenant.get();
                String tenantHeader = request.getHeader(TENANT_HEADER);
                if (tenantHeader != null && !tenantHeader.isBlank()) {
                    try {
                        UUID requestedTenantId = UUID.fromString(tenantHeader.trim());
                        if (!jwtTenantId.equals(requestedTenantId)) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                    "JWT tenant does not match requested tenant");
                            return;
                        }
                    } catch (IllegalArgumentException exception) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "X-Tenant-ID must be a valid UUID");
                        return;
                    }
                }

                TenantContext.set(jwtTenantId);
            } else {
                String tenantHeader = request.getHeader(TENANT_HEADER);
                if (tenantHeader != null && !tenantHeader.isBlank()) {
                    try {
                        TenantContext.set(UUID.fromString(tenantHeader.trim()));
                    } catch (IllegalArgumentException exception) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                                "X-Tenant-ID must be a valid UUID");
                        return;
                    }
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
