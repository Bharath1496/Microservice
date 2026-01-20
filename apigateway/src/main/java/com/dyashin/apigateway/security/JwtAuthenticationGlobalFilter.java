package com.dyashin.apigateway.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.dyashin.apigateway.util.JwtUtilGateway;

import reactor.core.publisher.Mono;

/**
 * Global filter for JWT authentication in the API Gateway.
 *
 * Since Spring Cloud Gateway uses WebFlux (reactive and non-blocking),
 * we use a GlobalFilter to handle authentication for all requests.
 */
@Component
@Order(1) // Execute before other filters (e.g., JWT generation)
public  class JwtAuthenticationGlobalFilter implements GlobalFilter {

    private final JwtUtilGateway jwtUtil;
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationGlobalFilter.class);

    public JwtAuthenticationGlobalFilter(JwtUtilGateway jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // Skip authentication for public endpoints like /auth/**
        if (path.startsWith("/auth")) {
            return chain.filter(exchange);
        }

        // Extract the Authorization header
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        // Validate JWT token
        if (!jwtUtil.validateToken(token)) {
            return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
        }

        // Extract user info from the token
        String username = jwtUtil.extractUsername(token);
        String roles = jwtUtil.extractRole(token); // assuming this returns a comma-separated string

        log.info("Authenticated user: {} with roles: {}", username, roles);

        // Forward username and roles to downstream services via custom headers
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(r -> r.headers(headers -> {
                    headers.add("X-User-Name", username);
                    headers.add("X-User-Roles", roles);
                }))
                .build();

        return chain.filter(mutatedExchange);
    }

    /**
     * Helper method to handle authentication errors.
     * Sets the HTTP status and completes the response without forwarding.
     */
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        log.error("Authentication failed. Status: {} | Message: {}", status, message);
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}
