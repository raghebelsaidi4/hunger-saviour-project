package com.hunger.saviour.portal.service;

import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.entity.OrderStatus;
import com.hunger.saviour.portal.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderStatusSchedulerTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderStatusScheduler scheduler;

    @Test
    void shouldMoveEachOrderOneStepForward() {
        Order pending = Order.builder().orderStatus(OrderStatus.ORDER_PENDING).build();
        Order approved = Order.builder().orderStatus(OrderStatus.ORDER_APPROVED).build();

        when(orderRepository.findByOrderStatusAndUpdatedDateBefore(eq(OrderStatus.ORDER_PENDING), any()))
                .thenReturn(List.of(pending));
        when(orderRepository.findByOrderStatusAndUpdatedDateBefore(eq(OrderStatus.ORDER_APPROVED), any()))
                .thenReturn(List.of(approved));

        scheduler.advanceOrders();

        assertEquals(OrderStatus.ORDER_APPROVED, pending.getOrderStatus());
        assertEquals(OrderStatus.ORDER_DELIVERED, approved.getOrderStatus());
        verify(orderRepository).saveAll(List.of(pending));
        verify(orderRepository).saveAll(List.of(approved));
    }
}