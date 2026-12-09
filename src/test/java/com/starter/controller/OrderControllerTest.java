package com.starter.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.starter.entity.OrderStatus;
import com.starter.exception.OrderNotFoundException;
import com.starter.record.CreateOrderRequest;
import com.starter.record.OrderResponse;
import com.starter.service.OrderService;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.parse("2026-01-15T10:00:00Z");
        when(orderService.create(any(CreateOrderRequest.class))).thenReturn(
                new OrderResponse(id, "Acme Ltd", OrderStatus.NEW, new BigDecimal("250.00"), now, now));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerName": "Acme Ltd", "total": 250.00 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/" + id))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.customerName").value("Acme Ltd"));
    }

    @Test
    void create_invalidRequest_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerName": "", "total": -5 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("validation_failed"))
                .andExpect(jsonPath("$.fields.customerName").exists())
                .andExpect(jsonPath("$.fields.total").exists());
    }

    @Test
    void get_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(orderService.get(id)).thenThrow(new OrderNotFoundException(id));

        mockMvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("order_not_found"));
    }

    @Test
    void get_invalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/api/orders/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.id").value("invalid value"));
    }
}
