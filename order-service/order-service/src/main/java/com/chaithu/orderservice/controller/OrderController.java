package com.chaithu.orderservice.controller;

import com.chaithu.basedomains.dto.Order;
import com.chaithu.basedomains.dto.OrderEvent;
import com.chaithu.basedomains.dto.OrderStatus;
import com.chaithu.orderservice.kafka.OrderProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderProducer orderProducer;

    public OrderController(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderEvent> placeOrder(@RequestBody Order order) {
        order.setOrderId(UUID.randomUUID().toString());

        OrderEvent orderEvent = new OrderEvent(
                "Order received and pending stock validation",
                OrderStatus.PENDING,
                order
        );

        orderProducer.sendMessage(orderEvent);

        return ResponseEntity.status(HttpStatus.CREATED).body(orderEvent);
    }
}
