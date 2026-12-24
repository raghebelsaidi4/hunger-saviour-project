package com.hunger.saviour.portal.service.impl;

import com.hunger.saviour.portal.dto.RestaurantDTO;
import com.hunger.saviour.portal.entity.Restaurant;
import com.hunger.saviour.portal.service.RestaurantService;
import com.hunger.saviour.portal.repository.RestaurantRepository;
import com.hunger.saviour.portal.utility.RestaurantMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    public RestaurantDTO createRestaurant(RestaurantDTO restaurantDTO) {
        Restaurant restaurant = RestaurantMapper.INSTANCE.DTOtoEntity(restaurantDTO);
        this.restaurantRepository.save(restaurant);
        return RestaurantMapper.INSTANCE.entityToDTO(restaurant);
    }

    @Override
    public Page<RestaurantDTO> getRestaurants(int offset, int pagesize) {
        Page<Restaurant> restaurantEntityPage = this.restaurantRepository.findAll(PageRequest.of(offset, pagesize));
        return restaurantEntityPage.map(RestaurantMapper.INSTANCE::entityToDTO);
    }

    @Override
    public RestaurantDTO getRestaurantById(Integer restaurantId) {
        return RestaurantMapper.INSTANCE.entityToDTOWithMenus(this.restaurantRepository.findById(restaurantId).get());
    }
}
