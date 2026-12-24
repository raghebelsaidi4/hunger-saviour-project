package com.hunger.saviour.portal.repository;

import com.hunger.saviour.portal.entity.RestaurantMenu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantMenuRepository extends JpaRepository<RestaurantMenu,Integer> {
}
