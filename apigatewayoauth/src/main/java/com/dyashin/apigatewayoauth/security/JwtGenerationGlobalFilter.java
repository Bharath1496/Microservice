package com.dyashin.apigatewayoauth.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.dyashin.apigatewayoauth.util.JwtUtilGateway;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Global filter for generating JWT tokens after a successful OAuth2 login.
 *
 * This filter intercepts requests passing through the API Gateway,
 * checks if the user is authenticated via OAuth2, and injects a JWT
 * into the request headers for downstream microservices.
 */
@Component
@Order(2) // Determines the order of execution among other global filters
@Slf4j
public class JwtGenerationGlobalFilter implements GlobalFilter {

    private final JwtUtilGateway jwtUtil;

    public JwtGenerationGlobalFilter(JwtUtilGateway jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.getPrincipal()
                // Only process authenticated OAuth2 users
                .filter(principal -> principal instanceof OAuth2AuthenticationToken)
                .cast(OAuth2AuthenticationToken.class)
                .flatMap(auth -> {
                    // Extract user details from OAuth2 principal
                    String email = auth.getPrincipal().getAttribute("email");
                    String name = auth.getPrincipal().getAttribute("name");

                    log.info("Generating JWT for user: {} ({})", name, email);

                    // Generate a JWT (for now hardcoded role 'user'; can be enhanced dynamically)
                    String token = jwtUtil.generateToken(name, "user");

                    // Optionally log the token for debugging (avoid in production)
                    System.out.println(token);

                    // Inject JWT into the request headers for downstream services
                    ServerWebExchange mutatedExchange = exchange.mutate()
                            .request(r -> r.headers(headers -> headers.setBearerAuth(token)))
                            .build();

                    // Continue the filter chain with the modified request
                    return chain.filter(mutatedExchange);
                })
                // If user is unauthenticated, continue the chain without modification
                .switchIfEmpty(chain.filter(exchange));
    }
}
