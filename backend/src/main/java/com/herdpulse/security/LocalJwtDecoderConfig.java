package com.herdpulse.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Local development validates JWT signatures against the local OIDC JWK set
 * without pinning the issuer. The local identity provider derives the issuer
 * from the request host, so the same token is addressed as localhost from the
 * host and as identity:8080 from inside Compose.
 */
@Configuration
@Profile("local")
public class LocalJwtDecoderConfig {

    @Bean
    JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri) {
        return NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }
}
