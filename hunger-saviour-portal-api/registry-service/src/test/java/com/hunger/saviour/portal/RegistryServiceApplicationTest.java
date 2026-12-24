package com.hunger.saviour.portal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RegistryServiceApplicationTest {

    @Autowired
    public TestRestTemplate restTemplate;

    @Test
    void contextLoads() {
    }


    @Test
    void eurekaAppsEndpointReturnsApplicationsXml() {

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_XML));

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        "/eureka/apps",
                        HttpMethod.GET,
                        request,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(response.getHeaders().getContentType())
                .isNotNull();

        assertThat(response.getHeaders().getContentType().getType())
                .isEqualTo("application");

        assertThat(response.getHeaders().getContentType().getSubtype())
                .isEqualTo("xml");

        assertThat(response.getBody())
                .contains("<applications>");
    }


    @Test
    void shouldRegisterNewServiceInEurekaRegistry() {

        String instance = """
                {
                  "instance": {
                    "instanceId": "localhost:test-service:8081",
                    "hostName": "localhost",
                    "app": "TEST-SERVICE",
                    "ipAddr": "127.0.0.1",
                    "status": "UP",
                    "port": {
                      "$": 8081,
                      "@enabled": "true"
                    },
                    "securePort": {
                      "$": 443,
                      "@enabled": "false"
                    },
                    "dataCenterInfo": {
                      "@class": "com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo",
                      "name": "MyOwn"
                    }
                  }
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<String> request = new HttpEntity<>(instance, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "/eureka/apps/TEST-SERVICE",
                HttpMethod.POST,
                request,
                String.class
        );

        assertThat(response.getStatusCode().value())
                .isEqualTo(204);

        ResponseEntity<String> registryResponse =
                restTemplate.getForEntity(
                        "/eureka/apps/TEST-SERVICE",
                        String.class
                );

        assertThat(registryResponse.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(registryResponse.getBody())
                .contains("TEST-SERVICE")
                .contains("localhost:test-service:8081");
    }
}
