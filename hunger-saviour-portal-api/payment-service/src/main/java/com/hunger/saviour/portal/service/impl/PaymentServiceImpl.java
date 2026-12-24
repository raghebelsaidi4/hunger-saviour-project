package com.hunger.saviour.portal.service.impl;

import com.hunger.saviour.portal.dto.OrderDTO;
import com.hunger.saviour.portal.entity.Payment;
import com.hunger.saviour.portal.entity.PaymentStatus;
import com.hunger.saviour.portal.kafka.PaymentServiceKafkaPublisher;
import com.hunger.saviour.portal.repository.PaymentRepository;
import com.hunger.saviour.portal.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentServiceKafkaPublisher paymentServiceKafkaPublisher;

    @Override
    public void processPayment(OrderDTO orderDTO) {
        Payment payment = Payment.builder()
                .paymentStatus(PaymentStatus.PAYMENT_SUCCESS)
                .transactionId(orderDTO.getTransactionId())
                .username(orderDTO.getUsername())
                .txnDateAndTime(LocalDateTime.now())
                .build();
        this.paymentRepository.save(payment);
        this.paymentServiceKafkaPublisher.publishOrderDetailsToOrdersTopic(orderDTO);
    }
}
