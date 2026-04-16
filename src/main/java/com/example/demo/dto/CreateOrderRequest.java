package com.example.demo.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    private String userId;
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        private String itemId;
        private String itemName;
        private Integer quantity;
        private Double price;
    }
}
