
package com.hunger.saviour.portal.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hunger.saviour.portal.dto.OrderDTO;
import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.entity.OrderStatus;
import com.hunger.saviour.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceKafkaListener {

    private final ObjectMapper objectMapper;
    private final OrderService orderService;

    @KafkaListener(topics = "orders", groupId = "orders-group-1")
    public void pullOrderDetailsFromOrdersTopic(String orderJson) {
        try {
            OrderDTO orderDTO =
                    objectMapper.readValue(orderJson, OrderDTO.class);

            LocalDateTime now = LocalDateTime.now();

            Order order = Order.builder()
                    .orderId(
                            orderDTO.getOrderId() != null
                                    ? orderDTO.getOrderId()
                                    : UUID.randomUUID()
                    )
                    .username(orderDTO.getUsername())
                    .order_json(orderDTO.getOrderJson())
                    .orderStatus(OrderStatus.ORDER_PENDING)
                    .transactionId(orderDTO.getTransactionId())
                    .totalPrice(orderDTO.getTotalPrice())
                    .createdDate(now)
                    .updatedDate(now)
                    .build();

            orderService.processOrder(order);

            log.info(
                    "Order processed successfully. Order ID: {}, Transaction ID: {}",
                    order.getOrderId(),
                    order.getTransactionId()
            );

        } catch (Exception e) {
            log.error("Error while processing order message from Kafka", e);
        }
    }
}
