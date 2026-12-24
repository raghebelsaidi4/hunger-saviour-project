package com.hunger.saviour.portal.service;

import com.hunger.saviour.portal.dto.RestaurantDTO;
import org.springframework.data.domain.Page;


public interface RestaurantService {
    public RestaurantDTO createRestaurant(RestaurantDTO restaurantDTO);
    public Page<RestaurantDTO> getRestaurants(int offset, int pagesize);
    public RestaurantDTO getRestaurantById(Integer restaurantId);

}
