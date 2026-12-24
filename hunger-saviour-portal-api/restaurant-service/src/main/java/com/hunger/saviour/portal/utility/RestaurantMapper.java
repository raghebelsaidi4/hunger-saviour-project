package com.hunger.saviour.portal.utility;

import com.hunger.saviour.portal.dto.RestaurantDTO;
import com.hunger.saviour.portal.entity.Restaurant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface RestaurantMapper {
    RestaurantMapper INSTANCE = Mappers.getMapper(RestaurantMapper.class);

    RestaurantDTO entityToDTO(Restaurant restaurant);

    @Mapping(source = "menus", target="menuItems")
    RestaurantDTO entityToDTOWithMenus(Restaurant restaurant);

    Restaurant DTOtoEntity(RestaurantDTO restaurantDTO);
}
