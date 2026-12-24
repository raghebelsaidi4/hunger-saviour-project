package com.hunger.saviour.portal.proxy;

import com.hunger.saviour.portal.config.UserServiceProperties;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebFluxAuthenticationProxyTest {

    private MockWebServer mockWebServer;
    private WebFluxAuthenticationProxy authenticationProxy;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        WebClient.Builder webClientBuilder = WebClient.builder();

        UserServiceProperties userServiceProperties =
                new UserServiceProperties();

        userServiceProperties.setBaseUrl(
                mockWebServer.url("/").toString().replaceAll("/$", "")
        );

        authenticationProxy = new WebFluxAuthenticationProxy(
                webClientBuilder,
                userServiceProperties
        );
    }

    @AfterEach
    void tearDown() throws IOException {
        if (mockWebServer != null) {
            mockWebServer.shutdown();
        }
    }

    @Test
    void shouldReturnTrueWhenTokenIsValid() throws InterruptedException {

        // Arrange
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setHeader("Content-Type", "application/json")
                        .setBody("true")
        );

        // Act & Assert
        StepVerifier.create(
                        authenticationProxy.validateToken("valid-token")
                )
                .expectNext(true)
                .verifyComplete();

        var recordedRequest = mockWebServer.takeRequest();

        assertEquals("GET", recordedRequest.getMethod());
        assertEquals(
                "/users/validate?token=valid-token",
                recordedRequest.getPath()
        );
    }

    @Test
    void shouldReturnFalseWhenTokenIsInvalid() {

        // Arrange
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setHeader("Content-Type", "application/json")
                        .setBody("false")
        );

        // Act & Assert
        StepVerifier.create(
                        authenticationProxy.validateToken("invalid-token")
                )
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldThrowUnauthorizedWhenUserServiceReturns401() {

        // Arrange
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(401)
        );

        // Act & Assert
        StepVerifier.create(
                        authenticationProxy.validateToken("invalid-token")
                )
                .expectError(WebClientResponseException.Unauthorized.class)
                .verify();
    }

    @Test
    void shouldThrowInternalServerErrorWhenUserServiceReturns500() {

        // Arrange
        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(500)
        );

        // Act & Assert
        StepVerifier.create(
                        authenticationProxy.validateToken("valid-token")
                )
                .expectError(WebClientResponseException.InternalServerError.class)
                .verify();
    }

    @Test
    void shouldThrowWebClientRequestExceptionWhenConnectionFails() throws IOException {

        // Arrange
        mockWebServer.shutdown();

        // Act & Assert
        StepVerifier.create(
                        authenticationProxy.validateToken("valid-token")
                )
                .expectError(WebClientRequestException.class)
                .verify();
    }
}
