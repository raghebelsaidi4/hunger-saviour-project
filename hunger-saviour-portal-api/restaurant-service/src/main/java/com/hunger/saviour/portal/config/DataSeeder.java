package com.hunger.saviour.portal.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hunger.saviour.portal.entity.Restaurant;
import com.hunger.saviour.portal.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void run(String... args) throws Exception {
        if (restaurantRepository.count() > 0) {
            return;
        }
        try (InputStream input = new ClassPathResource("rest.json").getInputStream()) {
            List<Restaurant> restaurants =
                    objectMapper.readValue(input, new TypeReference<List<Restaurant>>() {});
            restaurantRepository.saveAll(restaurants);
        }
    }
}