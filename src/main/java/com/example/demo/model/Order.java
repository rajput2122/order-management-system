package com.example.demo.model;

import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Data
public class Order {
    private String orderId;
    private String userId;
    private List<OrderItem> items;
    private AtomicReference<OrderStatus> status;
    private Instant createdAt;
}
