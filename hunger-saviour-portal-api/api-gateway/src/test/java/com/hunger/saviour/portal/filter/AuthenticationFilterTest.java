
package com.hunger.saviour.portal.filter;

import com.hunger.saviour.portal.exception.UnauthorizedException;
import com.hunger.saviour.portal.proxy.WebFluxAuthenticationProxy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.ConnectException;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthenticationFilterTest {

    private RouteValidator routeValidator;
    private WebFluxAuthenticationProxy authenticationProxy;
    private AuthenticationFilter authenticationFilter;

    @BeforeEach
    void setUp() {
        routeValidator = new RouteValidator();
        authenticationProxy = mock(WebFluxAuthenticationProxy.class);

        authenticationFilter = new AuthenticationFilter(
                routeValidator,
                authenticationProxy
        );
    }

    // ==========================================
    // Successful Authentication Tests
    // ==========================================

    @Test
    void shouldAllowRequestWhenTokenIsValid() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.just(true));

        when(chain.filter(any()))
                .thenReturn(Mono.empty());

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verify(chain, times(1))
                .filter(exchange);
    }

    @Test
    void shouldAllowPublicEndpointWithoutAuthorizationHeader() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/users/login").build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        when(chain.filter(any()))
                .thenReturn(Mono.empty());

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        verify(chain, times(1))
                .filter(exchange);

        verifyNoInteractions(authenticationProxy);
    }

    // ==========================================
    // Invalid Authorization Header Tests
    // ==========================================

    @Test
    void shouldThrowUnauthorizedExceptionWhenAuthorizationHeaderIsMissing() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1").build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Throwable throwable = catchThrowable(
                () -> filter.filter(exchange, chain)
        );

        // Assert
        assertThat(throwable)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Missing or invalid authorization header");

        verifyNoInteractions(authenticationProxy);
        verifyNoInteractions(chain);
    }

    @Test
    void shouldRejectRequestWhenBearerPrefixIsMissing() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Throwable throwable = catchThrowable(
                () -> filter.filter(exchange, chain)
        );

        // Assert
        assertThat(throwable)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid authorization header format");

        verifyNoInteractions(authenticationProxy);
        verifyNoInteractions(chain);
    }

    @Test
    void shouldRejectRequestWhenAuthorizationHeaderIsEmpty() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Throwable throwable = catchThrowable(
                () -> filter.filter(exchange, chain)
        );

        // Assert
        assertThat(throwable)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid authorization header format");

        verifyNoInteractions(authenticationProxy);
        verifyNoInteractions(chain);
    }

    @Test
    void shouldRejectRequestWhenMultipleAuthorizationHeadersExist() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer first-token",
                                "Bearer second-token"
                        )
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Throwable throwable = catchThrowable(
                () -> filter.filter(exchange, chain)
        );

        // Assert
        assertThat(throwable)
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Missing or invalid authorization header");

        verifyNoInteractions(authenticationProxy);
        verifyNoInteractions(chain);
    }

    // ==========================================
    // Invalid Token Tests
    // ==========================================

    @Test
    void shouldReturnUnauthorizedWhenTokenIsInvalid() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        when(authenticationProxy.validateToken("invalid-token"))
                .thenReturn(Mono.just(false));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        verify(authenticationProxy, times(1))
                .validateToken("invalid-token");

        verify(chain, never())
                .filter(any());
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenValidationReturnsEmpty() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.empty());

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verifyNoInteractions(chain);
    }

    // ==========================================
    // Authentication Service Error Tests
    // ==========================================

    @Test
    void shouldReturnUnauthorizedWhenTokenValidationServiceReturns401() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        WebClientResponseException exception =
                WebClientResponseException.create(
                        401,
                        "Unauthorized",
                        null,
                        null,
                        null
                );

        when(authenticationProxy.validateToken("invalid-token"))
                .thenReturn(Mono.error(exception));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        verify(authenticationProxy, times(1))
                .validateToken("invalid-token");

        verifyNoInteractions(chain);
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenValidationServiceReturns403() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        WebClientResponseException exception =
                WebClientResponseException.create(
                        403,
                        "Forbidden",
                        null,
                        null,
                        null
                );

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.error(exception));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verifyNoInteractions(chain);
    }

    @Test
    void shouldReturnServiceUnavailableWhenTokenValidationServiceReturns503() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        WebClientResponseException exception =
                WebClientResponseException.create(
                        503,
                        "Service Unavailable",
                        null,
                        null,
                        null
                );

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.error(exception));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verifyNoInteractions(chain);
    }

    // ==========================================
    // Network Error Tests
    // ==========================================

    @Test
    void shouldReturnServiceUnavailableWhenConnectionFails() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        ConnectException exception =
                new ConnectException("Connection refused");

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.error(exception));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verifyNoInteractions(chain);
    }

    @Test
    void shouldReturnServiceUnavailableWhenTokenValidationTimesOut() {

        // Arrange
        MockServerHttpRequest request =
                MockServerHttpRequest.get("/restaurants/1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer valid-token")
                        .build();

        MockServerWebExchange exchange =
                MockServerWebExchange.from(request);

        GatewayFilterChain chain = mock(GatewayFilterChain.class);

        TimeoutException exception =
                new TimeoutException("Request timed out");

        when(authenticationProxy.validateToken("valid-token"))
                .thenReturn(Mono.error(exception));

        GatewayFilter filter = authenticationFilter.apply(
                new AuthenticationFilter.Config()
        );

        // Act
        Mono<Void> result = filter.filter(exchange, chain);

        // Assert
        StepVerifier.create(result)
                .verifyComplete();

        assertThat(exchange.getResponse().getStatusCode())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        verify(authenticationProxy, times(1))
                .validateToken("valid-token");

        verifyNoInteractions(chain);
    }
}
