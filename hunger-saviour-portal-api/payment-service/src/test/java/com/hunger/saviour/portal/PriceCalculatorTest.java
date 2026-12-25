package com.hunger.saviour.portal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hunger.saviour.portal.service.PriceCalculator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;


class PriceCalculatorTest {

    private MockRestServiceServer server;
    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        calculator = new PriceCalculator(builder, new ObjectMapper());
        ReflectionTestUtils.setField(calculator, "restaurantServiceUrl", "http://restaurant");
    }

    @Test
    void shouldUseServerPriceNotBrowserPrice() {
        mockRestaurant();

        double total = calculator.calculateTotal(
                "[{\"restaurantId\":1,\"restaurantMenuId\":1,\"quantity\":2,\"price\":1}]");

        Assertions.assertEquals(278.0, total);
        server.verify();
    }

    @Test
    void shouldRejectUnknownMenuItem() {
        mockRestaurant();

        Assertions.assertThrows(ResponseStatusException.class, () -> calculator.calculateTotal(
                "[{\"restaurantId\":1,\"restaurantMenuId\":99,\"quantity\":1}]"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[]",
            "not json",
            "[{\"restaurantId\":1,\"restaurantMenuId\":1,\"quantity\":-1}]",
            "[{\"restaurantId\":1,\"restaurantMenuId\":1,\"quantity\":51}]"
    })
    void shouldRejectInvalidCart(String orderJson) {
        Assertions.assertThrows(ResponseStatusException.class,
                () -> calculator.calculateTotal(orderJson));
    }

    private void mockRestaurant() {
        server.expect(MockRestRequestMatchers.requestTo("http://restaurant/restaurants/1"))
                .andRespond(MockRestResponseCreators.withSuccess(
                        "{\"menuItems\":[{\"restaurantMenuId\":1,\"price\":139.0}]}",
                        MediaType.APPLICATION_JSON));
    }
}