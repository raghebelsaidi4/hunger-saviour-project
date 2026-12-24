package com.hunger.saviour.portal.repository;

import com.hunger.saviour.portal.entity.Order;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends MongoRepository<Order, UUID> {

    List<Order> findByUsername(String username);

}