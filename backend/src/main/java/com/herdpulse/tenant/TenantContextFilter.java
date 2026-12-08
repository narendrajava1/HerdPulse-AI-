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
                resolver.resolve(jwt).ifPresent(TenantContext::set);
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
