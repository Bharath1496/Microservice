package com.dyashin.apigatewayoauth.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;

import java.net.URI;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    /**
     * Main security configuration for the API Gateway.
     * Using Spring Security WebFlux with OAuth2 login (Google) for authentication.
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                // Disable CSRF since the gateway is stateless and primarily forwards requests.
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // Define which requests are allowed without authentication.
                .authorizeExchange(exchanges -> exchanges
                        // Allow unauthenticated access to Actuator endpoints for monitoring/health checks.
                        .pathMatchers("/actuator/**").permitAll()
                        // All other requests must be authenticated (OAuth2 login will be triggered if not logged in)
                        .anyExchange().authenticated()
                )

                // Enable OAuth2 login. Spring will automatically handle redirect to Google and callback.
                .oauth2Login(Customizer.withDefaults())

                // Configure logout behavior
                .logout(logout -> logout
                        // After logout, redirect the user back to the root page
                        .logoutSuccessHandler(oidcLogoutSuccessHandler())
                )
                .build();
    }

    /**
     * Redirects the user to the root path ("/") after successful logout.
     * This improves user experience by taking them back to the homepage instead of leaving them on a blank page.
     */
    private ServerLogoutSuccessHandler oidcLogoutSuccessHandler() {
        RedirectServerLogoutSuccessHandler successHandler = new RedirectServerLogoutSuccessHandler();
        successHandler.setLogoutSuccessUrl(URI.create("/"));
        return successHandler;
    }
}
