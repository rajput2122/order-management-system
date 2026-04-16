package com.example.demo.service;

import com.example.demo.InMemoryStore;
import com.example.demo.dto.CreateOrderRequest;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final InMemoryStore store;

    public Order createOrder(CreateOrderRequest request) {
        List<OrderItem> items = request.getItems().stream()
                .map(i -> OrderItem.builder()
                        .itemId(i.getItemId() != null ? i.getItemId() : UUID.randomUUID().toString())
                        .itemName(i.getItemName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .collect(Collectors.toList());

        Order order = new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setUserId(request.getUserId());
        order.setItems(items);
        order.setStatus(new AtomicReference<>(OrderStatus.BOOKED));
        order.setCreatedAt(Instant.now());

        return store.save(order);
    }

    public Order updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = store.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        // Lock-free CAS loop — handles concurrent update attempts safely
        OrderStatus current = order.getStatus().get();
        do {
            validateTransition(current, newStatus);
        } while (!order.getStatus().compareAndSet(current, newStatus)
                && (current = order.getStatus().get()) != null);

        return order;
    }

    // Only allow meaningful forward transitions
    private void validateTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case BOOKED    -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELED;
            case CONFIRMED -> next == OrderStatus.EXPIRED   || next == OrderStatus.CANCELED;
            default        -> false;
        };
        if (!valid) {
            throw new IllegalStateException(
                    "Invalid transition: " + current + " -> " + next);
        }
    }
}
