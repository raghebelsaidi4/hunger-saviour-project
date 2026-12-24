package com.hunger.saviour.portal;

import com.hunger.saviour.portal.proxy.WebFluxAuthenticationProxy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.http.HttpHeaders;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class HungerSaviourApiGatewayTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private WebFluxAuthenticationProxy authenticationProxy;

    @Test
    void shouldHandleUnauthorizedExceptionFromGatewayFilter() {

        webTestClient
                .get()
                .uri("/restaurants/test")
                .exchange()
                .expectStatus()
                .isUnauthorized()
                .expectBody()
                .jsonPath("$.errorMessage")
                .isEqualTo("Missing or invalid authorization header")
                .jsonPath("$.statusCodeDescription")
                .isEqualTo("Unauthorized")
                .jsonPath("$.timeStamp")
                .exists();
    }

    @Test
    void shouldRouteAuthenticatedRequestToOrderService() {

        when(authenticationProxy.validateToken("test-token"))
                .thenReturn(Mono.just(true));

        webTestClient
                .get()
                .uri("/orders/testUser")
                .header(HttpHeaders.AUTHORIZATION, "Bearer test-token")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .json("[]");
    }
}