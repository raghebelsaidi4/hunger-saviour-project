package com.hunger.saviour.portal.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hunger.saviour.portal.exception.UnauthorizedException;
import com.hunger.saviour.portal.proxy.WebFluxAuthenticationProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final RouteValidator validator;
    private final WebFluxAuthenticationProxy authenticationProxy;

    public AuthenticationFilter(RouteValidator validator, WebFluxAuthenticationProxy authenticationProxy) {
        super(Config.class);
        this.validator = validator;
        this.authenticationProxy = authenticationProxy;
    }


    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            log.info("Received request {}",
                    exchange.getRequest().getMethod());

            if (validator.publicEndpoints.test(exchange.getRequest())) {

                List<String> authorizationHeaders =
                        exchange.getRequest()
                                .getHeaders()
                                .get(HttpHeaders.AUTHORIZATION);

                // Check Authorization header existence and uniqueness
                if (authorizationHeaders == null ||
                        authorizationHeaders.size() != 1) {
                    throw new UnauthorizedException(
                            "Missing or invalid authorization header"
                    );
                }

                String authHeader = authorizationHeaders.get(0);

                // Enforce Bearer authentication scheme
                if (authHeader == null ||
                        !authHeader.regionMatches(
                                true, 0, "Bearer ", 0, 7
                        )) {
                    throw new UnauthorizedException(
                            "Invalid authorization header format"
                    );
                }

                // Extract JWT
                String token = authHeader.substring(7).trim();

                // Reject empty or malformed token
                if (token.isEmpty() ||
                        token.chars().anyMatch(Character::isWhitespace)) {
                    throw new UnauthorizedException(
                            "Invalid or empty bearer token"
                    );
                }


                return validateToken(token)
                        .defaultIfEmpty(false)
                        .flatMap(valid -> {
                            if (Boolean.TRUE.equals(valid)) {
                                log.info("Valid token received");
                                String username = extractUsername(token);
                                return chain.filter(exchange.mutate()
                                        .request(r -> r.headers(h -> h.set("X-Authenticated-User", username)))
                                        .build());
                            }

                            log.info("Token validation failed");

                            ServerHttpResponse response = exchange.getResponse();
                            response.setStatusCode(HttpStatus.UNAUTHORIZED);

                            return response.setComplete();
                        })
                        .onErrorResume(error -> {

                            HttpStatus status = HttpStatus.SERVICE_UNAVAILABLE;

                            if (error instanceof WebClientResponseException exception) {

                                if (exception.getStatusCode() == HttpStatus.UNAUTHORIZED ||
                                        exception.getStatusCode() == HttpStatus.FORBIDDEN) {
                                    status = HttpStatus.UNAUTHORIZED;
                                }
                            }

                            log.error("Token validation service failed: {}",
                                    error.getClass().getSimpleName());

                            ServerHttpResponse response = exchange.getResponse();
                            response.setStatusCode(status);

                            return response.setComplete();
                        });
            }

            return chain.filter(exchange);
        };
    }


    private Mono<Boolean> validateToken(String token) {
        //log.info("Validating token : {}", token);
        return authenticationProxy.validateToken(token); // Adapt this based on your authentication response
    }

    private String extractUsername(String token) {
        try {
            byte[] payload = Base64.getUrlDecoder().decode(token.split("\\.")[1]);
            return new ObjectMapper().readTree(payload).get("sub").asText();
        } catch (IOException e) {
            throw new UnauthorizedException("Invalid token payload");
        }
    }

    public static class Config {
        // Empty class for configuration if needed
    }
}
