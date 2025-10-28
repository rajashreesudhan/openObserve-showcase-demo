package com.example.order.controller;

import com.example.order.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final Map<String, Order> orders = new HashMap<>();

    @PostMapping
    public Map<String, Object> createOrder(@RequestBody Order order) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        order.setId(UUID.randomUUID().toString());
        orders.put(order.getId(), order);
        log.info("Order created successfully: {}", order);

        MDC.clear();
        return Map.of("status", "success", "orderId", order.getId(), "correlationId", correlationId);
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable String id) {
        MDC.put("correlationId", UUID.randomUUID().toString());
        log.info("Fetching order with id={}", id);

        Order order = orders.get(id);
        if (order == null) {
            log.warn("Order not found: {}", id);
            MDC.clear();
            return Map.of("status", "not_found");
        }

        log.info("Fetched order details: {}", order);
        MDC.clear();
        return Map.of("status", "ok", "order", order);
    }
}
