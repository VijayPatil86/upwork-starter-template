package com.starter.service;

import java.time.Clock;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.starter.entity.Order;
import com.starter.entity.OrderStatus;
import com.starter.exception.OrderNotFoundException;
import com.starter.record.CreateOrderRequest;
import com.starter.record.OrderResponse;
import com.starter.record.PageResponse;
import com.starter.record.UpdateOrderRequest;
import com.starter.repository.OrderRepository;

/** Business logic for orders. Controllers stay thin; all rules live here. */
@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;
    private final Clock clock;

    public OrderService(OrderRepository orderRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest req) {
        Order saved = orderRepository.save(new Order(req.customerName(), req.total(), clock.instant()));
        log.info("ORDER_CREATE_OK id={}", saved.getId());
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(UUID id) {
        return OrderResponse.from(find(id));
    }

    /** Newest first. status is optional; page size is capped so one call can't load the whole table. */
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> list(OrderStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> result = (status == null)
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
        return PageResponse.from(result, OrderResponse::from);
    }

    @Transactional
    public OrderResponse update(UUID id, UpdateOrderRequest req) {
        Order order = find(id);
        order.update(req.customerName(), req.status(), req.total(), clock.instant());
        log.info("ORDER_UPDATE_OK id={} status={}", id, req.status());
        return OrderResponse.from(order);
    }

    @Transactional
    public void delete(UUID id) {
        orderRepository.delete(find(id));
        log.info("ORDER_DELETE_OK id={}", id);
    }

    private Order find(UUID id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}
