package com.hunger.saviour.portal.entity;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "restaurant_menus")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RestaurantMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="menu_id")
    private Integer restaurantMenuId;

    @JsonAlias("menuItem")
    @Column(name="item_name")
    private String itemName;

    @Column(name="description")
    private String description;

    @Column(name="menu_image_url")
    private String menuImageUrl;

    @Column(name="menu_type")
    private String menuType;

    @JsonAlias("menuItemPrice")
    @Column(name="price")
    private Double price;
}
