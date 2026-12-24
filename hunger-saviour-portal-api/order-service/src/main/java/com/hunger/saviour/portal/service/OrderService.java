package com.hunger.saviour.portal.service;

import com.hunger.saviour.portal.entity.Order;

import java.util.List;

public interface OrderService {

    void processOrder(Order order);

    List<Order> getOrdersByUsername(String username);
}
