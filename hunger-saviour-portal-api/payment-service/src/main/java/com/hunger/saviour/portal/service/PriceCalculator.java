package com.hunger.saviour.portal.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PriceCalculator {

    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${restaurant-service.url:http://localhost:9090}")
    private String restaurantServiceUrl;

    // Prices come from restaurant-service; prices sent by the browser are ignored.
    public double calculateTotal(String orderJson) {
        JsonNode items = parse(orderJson);
        if (!items.isArray() || items.isEmpty()) {
            throw badRequest("Cart is empty");
        }

        double total = 0;
        for (JsonNode item : items) {
            int restaurantId = item.path("restaurantId").asInt();
            int menuId = item.path("restaurantMenuId").asInt();
            int quantity = item.path("quantity").asInt();
            if (quantity < 1 || quantity > 50) {
                throw badRequest("Invalid quantity");
            }
            total += findPrice(restaurantId, menuId) * quantity;
        }
        return total;
    }

    private double findPrice(int restaurantId, int menuId) {
        JsonNode restaurant = restClientBuilder.build()
                .get()
                .uri(restaurantServiceUrl + "/restaurants/{id}", restaurantId)
                .retrieve()
                .body(JsonNode.class);

        if (restaurant != null) {
            for (JsonNode menu : restaurant.path("menuItems")) {
                if (menu.path("restaurantMenuId").asInt() == menuId && menu.hasNonNull("price")) {
                    return menu.get("price").asDouble();
                }
            }
        }
        throw badRequest("Unknown menu item");
    }

    private JsonNode parse(String orderJson) {
        if (orderJson == null) {
            throw badRequest("Cart is empty");
        }
        try {
            return objectMapper.readTree(orderJson);
        } catch (JsonProcessingException e) {
            throw badRequest("Invalid cart data");
        }
    }

    private ResponseStatusException badRequest(String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, reason);
    }
}