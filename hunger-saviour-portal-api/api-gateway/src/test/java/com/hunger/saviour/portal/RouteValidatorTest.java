package com.hunger.saviour.portal;

import com.hunger.saviour.portal.filter.RouteValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequest;

import static org.assertj.core.api.Assertions.assertThat;

class RouteValidatorTest {

    private RouteValidator routeValidator;

    @BeforeEach
    void setUp() {
        routeValidator = new RouteValidator();
    }

    @Test
    void shouldReturnFalseForLoginEndpoint() {
        ServerHttpRequest request =
                MockServerHttpRequest.get("/users/login").build();

        assertThat(routeValidator.publicEndpoints.test(request)).isFalse();
    }

    @Test
    void shouldReturnFalseForSignupEndpoint() {
        ServerHttpRequest request =
                MockServerHttpRequest.get("/users/signup").build();

        assertThat(routeValidator.publicEndpoints.test(request)).isFalse();
    }

    @Test
    void shouldReturnTrueForProtectedEndpoint() {
        ServerHttpRequest request =
                MockServerHttpRequest.get("/users/profile").build();

        assertThat(routeValidator.publicEndpoints.test(request)).isTrue();
    }

    @Test
    void shouldReturnTrueForRestaurantEndpoint() {
        ServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1").build();

        assertThat(routeValidator.publicEndpoints.test(request)).isTrue();
    }

    @Test
    void shouldReturnTrueForLoginHistoryEndpoint() {
        ServerHttpRequest request =
                MockServerHttpRequest.get("/users/login-history").build();

        assertThat(routeValidator.publicEndpoints.test(request)).isTrue();
    }
}
