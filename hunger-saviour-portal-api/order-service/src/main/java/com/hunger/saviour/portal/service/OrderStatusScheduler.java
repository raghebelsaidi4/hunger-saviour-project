package com.hunger.saviour.portal.service;

import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.entity.OrderStatus;
import com.hunger.saviour.portal.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class OrderStatusScheduler {

    private final OrderRepository orderRepository;

    @Scheduled(fixedDelay = 30_000) // every 30 seconds
    public void advanceOrders() {
        advance(OrderStatus.ORDER_APPROVED, OrderStatus.ORDER_DELIVERED);
        advance(OrderStatus.ORDER_PENDING, OrderStatus.ORDER_APPROVED);
    }

    private void advance(OrderStatus from, OrderStatus to) {
        LocalDateTime now = LocalDateTime.now();
        List<Order> orders =
                orderRepository.findByOrderStatusAndUpdatedDateBefore(from, now.minusMinutes(1));

        orders.forEach(order -> {
            order.setOrderStatus(to);
            order.setUpdatedDate(now);
        });
        orderRepository.saveAll(orders);
    }
}