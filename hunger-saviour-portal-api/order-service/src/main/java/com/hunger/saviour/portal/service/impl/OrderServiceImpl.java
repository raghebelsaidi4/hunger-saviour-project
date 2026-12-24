package com.hunger.saviour.portal.service.impl;

import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.repository.OrderRepository;
import com.hunger.saviour.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    public void processOrder(Order order) {
        this.orderRepository.save(order);
    }

    @Override
    public List<Order> getOrdersByUsername(String username) {
        return this.orderRepository.findByUsername(username);
    }
}
