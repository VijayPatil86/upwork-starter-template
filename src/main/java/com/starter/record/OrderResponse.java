package com.starter.record;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.starter.entity.Order;
import com.starter.entity.OrderStatus;

public record OrderResponse(
        UUID id,
        String customerName,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt,
        Instant updatedAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getCustomerName(), order.getStatus(),
                order.getTotal(), order.getCreatedAt(), order.getUpdatedAt());
    }
}
