package com.hunger.saviour.portal.controller;

import com.hunger.saviour.portal.service.RestaurantSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class RestaurantSearchController {

    private final RestaurantSearchService searchService;

    @GetMapping("/restaurants/name/{name}")
    public ResponseEntity<List<RestaurantDocument>> searchByName(@PathVariable String name) {
        return ResponseEntity.ok(searchService.searchByName(name));
    }

    @GetMapping("/restaurants/location/{location}")
    public ResponseEntity<List<RestaurantDocument>> searchByLocation(@PathVariable String location) {
        return ResponseEntity.ok(searchService.searchByLocation(location));
    }

    @GetMapping("/restaurants/rating/{minRating}")
    public ResponseEntity<List<RestaurantDocument>> searchByMinRating(@PathVariable Double minRating) {
        return ResponseEntity.ok(searchService.searchByRating(minRating));
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantDocument>> searchCombined(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Double minRating) {

        return ResponseEntity.ok(searchService.searchCombined(name, location, minRating));
    }

    @PostMapping("/index/initialize")
    public ResponseEntity<String> initializeIndex() {
        searchService.initializeIndexFromMySQL();
        return ResponseEntity.ok("Index initialized successfully");
    }
}