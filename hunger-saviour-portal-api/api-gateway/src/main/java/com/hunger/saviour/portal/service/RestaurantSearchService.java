package com.hunger.saviour.portal.service;

import com.hunger.saviour.portal.model.Restaurant;
import com.hunger.saviour.portal.model.RestaurantDocument;
import com.hunger.saviour.portal.repository.RestaurantRepository;
import com.hunger.saviour.portal.repository.RestaurantElasticsearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantSearchService {

    private final RestaurantRepository mysqlRepository;
    private final RestaurantElasticsearchRepository esRepository;

    // Index a restaurant when saved to MySQL
    public RestaurantDocument indexRestaurant(Restaurant restaurant) {
        RestaurantDocument doc = RestaurantDocument.builder()
            .id(restaurant.getRestaurantId())
            .restaurantName(restaurant.getRestaurantName())
            .location(restaurant.getLocation())
            .cuisineType(restaurant.getCuisineType())
            .rating(restaurant.getRating())
            .imageUrl(restaurant.getImageUrl())
            .build();
        return esRepository.save(doc);
    }

    // Delete from index when deleted from MySQL
    public void deleteFromIndex(String restaurantId) {
        esRepository.deleteById(restaurantId);
    }

    // Search by name
    public List<RestaurantDocument> searchByName(String name) {
        return esRepository.findByRestaurantNameContainingIgnoreCase(name);
    }

    // Search by location
    public List<RestaurantDocument> searchByLocation(String location) {
        return esRepository.findByLocationContaining(location);
    }

    // Search by minimum rating
    public List<RestaurantDocument> searchByRating(Double minRating) {
        return esRepository.findByRatingGreaterThanEqual(minRating);
    }

    // Combined search: name + location
    public List<RestaurantDocument> searchCombined(
        String name, String location, Double minRating) {

        return esRepository.findByRestaurantNameContainingIgnoreCaseAndLocationContaining(
            name, location);
    }

    // Initialize index with all existing data from MySQL
    public void initializeIndexFromMySQL() {
        List<Restaurant> allRestaurants = mysqlRepository.findAll();
        allRestaurants.stream()
            .map(this::indexRestaurant)
            .collect(Collectors.toList());
    }
}