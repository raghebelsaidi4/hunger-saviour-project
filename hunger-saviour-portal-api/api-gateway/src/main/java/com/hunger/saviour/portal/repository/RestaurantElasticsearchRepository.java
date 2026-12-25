package com.hunger.saviour.portal.repository;

import com.hunger.saviour.portal.model.RestaurantDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import java.util.List;

public interface RestaurantElasticsearchRepository
    extends ElasticsearchRepository<RestaurantDocument, String> {

    // Search by restaurant name (case-insensitive)
    List<RestaurantDocument> findByRestaurantNameContainingIgnoreCase(String name);

    // Search by location
    List<RestaurantDocument> findByLocationContaining(String location);

    // Search by minimum rating
    List<RestaurantDocument> findByRatingGreaterThanEqual(Double minRating);

    // Combined search: name + location
    List<RestaurantDocument> findByRestaurantNameContainingIgnoreCaseAndLocationContaining(
        String name, String location);
}