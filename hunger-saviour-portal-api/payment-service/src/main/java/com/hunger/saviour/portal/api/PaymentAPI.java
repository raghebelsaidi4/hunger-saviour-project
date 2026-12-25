package com.hunger.saviour.portal.api;

import com.hunger.saviour.portal.dto.OrderDTO;
import com.hunger.saviour.portal.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentAPI {

    private final PaymentService paymentService;

    @PostMapping
    public void createPayment(
            @RequestBody OrderDTO orderDTO,
            @RequestHeader("X-Authenticated-User") String authenticatedUser) {

        orderDTO.setUsername(authenticatedUser);
        log.info("Entered into PaymentAPI with data : {}", orderDTO);
        this.paymentService.processPayment(orderDTO);
    }
}
