package com.restaurant.controller;

import com.restaurant.domain.PaymentStatus;
import com.restaurant.dto.AddItemRequest;
import com.restaurant.dto.ApplyDiscountRequest;
import com.restaurant.dto.CreateOrderRequest;
import com.restaurant.dto.PaymentRequest;
import com.restaurant.dto.OrderItemRequest;
import com.restaurant.model.Order;
import com.restaurant.model.Payment;
import com.restaurant.repository.OrderRepository;
import com.restaurant.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public List<Order> list() {
        return orderRepository.findAll();
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody CreateOrderRequest req) {
        Order order = orderService.createOrder(req.getCustomerName());
        if (req.getItems() != null) {
            for (OrderItemRequest item : req.getItems()) {
                order = orderService.addItem(order.getId(), item.getMenuItemId(), item.getQuantity())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            }
        }
        if (req.getDiscountCode() != null && !req.getDiscountCode().isBlank()) {
            order = orderService.applyDiscount(order.getId(), req.getDiscountCode())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        }
        return order;
    }

    @PostMapping("/{id}/items")
    public Order addItem(@PathVariable Long id, @Valid @RequestBody AddItemRequest req) {
        return orderService.addItem(id, req.getMenuItemId(), req.getQuantity())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{id}/discount")
    public Order applyDiscount(@PathVariable Long id, @Valid @RequestBody ApplyDiscountRequest req) {
        return orderService.applyDiscount(id, req.getDiscountCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{id}/recalculate")
    public Order recalc(@PathVariable Long id) {
        return orderService.recalculate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{id}/pay")
    public Payment pay(@PathVariable Long id, @Valid @RequestBody PaymentRequest req) {
        Payment p = new Payment();
        p.setMethod(req.getMethod());
        Payment saved = orderService.processPayment(id, p)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (saved.getStatus() == PaymentStatus.FAILED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return saved;
    }
}