
package com.hunger.saviour.portal.api;

import com.hunger.saviour.portal.dto.OrderDTO;
import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/orders")
@Slf4j
@RequiredArgsConstructor
public class OrderAPI {

    private final OrderService orderService;

    @GetMapping("/{username}")
    public List<OrderDTO> getOrdersByUsername(
            @PathVariable String username,
            @RequestHeader("X-Authenticated-User") String authenticatedUser) {

        if (!username.equals(authenticatedUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return orderService.getOrdersByUsername(username)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private OrderDTO convertToDTO(Order order) {
        return OrderDTO.builder()
                .orderId(order.getOrderId())
                .username(order.getUsername())
                .createdDate(order.getCreatedDate())
                .updatedDate(order.getUpdatedDate())
                .orderStatus(order.getOrderStatus())
                .totalPrice(order.getTotalPrice())
                .transactionId(order.getTransactionId())
                .orderJson(order.getOrder_json())
                .build();
    }
}
