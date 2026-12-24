package com.hunger.saviour.portal.proxy;

import com.hunger.saviour.portal.config.UserServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;
import java.net.URI;

@Component
public class WebFluxAuthenticationProxy {

    private final WebClient.Builder webClientBuilder;
    private final UserServiceProperties userServiceProperties;

    public WebFluxAuthenticationProxy(WebClient.Builder webClientBuilder, UserServiceProperties userServiceProperties) {
        this.webClientBuilder = webClientBuilder;
        this.userServiceProperties = userServiceProperties;
    }

//    public Mono<String> getToken(AuthRequestDTO authRequestDTO) {
//        return webClientBuilder
//                .build()
//                .post() // Use POST method
//                .uri("http://user-service/users/login")
//                .contentType(MediaType.APPLICATION_JSON) // Set content type
//                .bodyValue(authRequestDTO) // Add your request body object
//                .retrieve()
//                .bodyToMono(String.class)
//                .subscribeOn(Schedulers.boundedElastic());
//    }

    public Mono<Boolean> validateToken(String token) {

        URI uri = UriComponentsBuilder
                .fromUriString(userServiceProperties.getBaseUrl())
                .path("/users/validate")
                .queryParam("token", "{token}")
                .encode()
                .buildAndExpand(token)
                .toUri();

        return webClientBuilder
                .build()
                .get()
                .uri(uri)
                .retrieve()
                .bodyToMono(Boolean.class);
    }
}
