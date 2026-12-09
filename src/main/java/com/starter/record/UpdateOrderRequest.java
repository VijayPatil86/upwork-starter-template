package com.starter.record;

import java.math.BigDecimal;

import com.starter.entity.OrderStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Full update (PUT): every field is required. */
public record UpdateOrderRequest(
        @NotBlank(message = "customerName is required")
        @Size(max = 100, message = "customerName must be at most 100 characters")
        String customerName,

        @NotNull(message = "status is required")
        OrderStatus status,

        @NotNull(message = "total is required")
        @DecimalMin(value = "0.01", message = "total must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "total must have at most 2 decimal places")
        BigDecimal total) {

    public UpdateOrderRequest {
        if (customerName != null) {
            customerName = customerName.strip();
        }
    }
}
