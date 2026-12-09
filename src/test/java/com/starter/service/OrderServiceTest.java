package com.starter.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.starter.entity.Order;
import com.starter.entity.OrderStatus;
import com.starter.exception.OrderNotFoundException;
import com.starter.record.CreateOrderRequest;
import com.starter.record.OrderResponse;
import com.starter.record.UpdateOrderRequest;
import com.starter.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void create_savesNewOrderWithStatusNewAndTimestamps() {
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse result = orderService.create(new CreateOrderRequest("Acme Ltd", new BigDecimal("250.00")));

        assertThat(result.customerName()).isEqualTo("Acme Ltd");
        assertThat(result.status()).isEqualTo(OrderStatus.NEW);
        assertThat(result.total()).isEqualByComparingTo("250.00");
        assertThat(result.createdAt()).isEqualTo(NOW);
        assertThat(result.updatedAt()).isEqualTo(NOW);
    }

    @Test
    void get_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.get(id)).isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void update_changesFieldsAndUpdatedAt() {
        UUID id = UUID.randomUUID();
        Order existing = new Order("Old Name", new BigDecimal("10.00"), Instant.parse("2026-01-01T00:00:00Z"));
        when(orderRepository.findById(id)).thenReturn(Optional.of(existing));

        OrderResponse result = orderService.update(id,
                new UpdateOrderRequest("New Name", OrderStatus.PAID, new BigDecimal("99.50")));

        assertThat(result.customerName()).isEqualTo("New Name");
        assertThat(result.status()).isEqualTo(OrderStatus.PAID);
        assertThat(result.total()).isEqualByComparingTo("99.50");
        assertThat(result.updatedAt()).isEqualTo(NOW);
        assertThat(result.createdAt()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    void list_capsPageSizeAndSortsNewestFirst() {
        Page<Order> empty = new PageImpl<>(java.util.List.of());
        when(orderRepository.findAll(any(Pageable.class))).thenReturn(empty);

        orderService.list(null, 0, 10_000);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findAll(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(OrderService.MAX_PAGE_SIZE);
        assertThat(captor.getValue().getSort().getOrderFor("createdAt").isDescending()).isTrue();
    }

    @Test
    void delete_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.delete(id)).isInstanceOf(OrderNotFoundException.class);
    }
}
