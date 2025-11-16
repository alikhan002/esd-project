package com.restaurant.service;

import com.restaurant.domain.OrderStatus;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Payment;
import com.restaurant.repository.MenuItemRepository;
import com.restaurant.repository.OrderItemRepository;
import com.restaurant.repository.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final PricingService pricingService;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, MenuItemRepository menuItemRepository, PricingService pricingService, PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.menuItemRepository = menuItemRepository;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
    }

    @Transactional
    public Order createOrder(String customerName) {
        Order order = new Order();
        order.setCustomerName(customerName);
        Order saved = orderRepository.save(order);
        pricingService.recalculate(saved);
        return orderRepository.save(saved);
    }

    @Transactional
    public Optional<Order> addItem(Long orderId, Long menuItemId, Integer quantity) {
        Optional<Order> opt = orderRepository.findById(orderId);
        if (opt.isEmpty()) return Optional.empty();
        Order order = opt.get();
        Optional<MenuItem> mi = menuItemRepository.findById(menuItemId);
        if (mi.isEmpty()) return Optional.of(order);
        MenuItem item = mi.get();
        OrderItem oi = new OrderItem();
        oi.setOrder(order);
        oi.setMenuItem(item);
        oi.setQuantity(quantity);
        oi.setUnitPrice(item.getPrice());
        order.getItems().add(oi);
        orderItemRepository.save(oi);
        pricingService.recalculate(order);
        return Optional.of(orderRepository.save(order));
    }

    @Transactional
    public Optional<Order> applyDiscount(Long orderId, String discountCode) {
        Optional<Order> opt = orderRepository.findById(orderId);
        if (opt.isEmpty()) return Optional.empty();
        Order order = opt.get();
        order.setDiscountCode(discountCode);
        pricingService.recalculate(order);
        return Optional.of(orderRepository.save(order));
    }

    @Transactional
    public Optional<Order> recalculate(Long orderId) {
        Optional<Order> opt = orderRepository.findById(orderId);
        if (opt.isEmpty()) return Optional.empty();
        Order order = opt.get();
        pricingService.recalculate(order);
        return Optional.of(orderRepository.save(order));
    }

    @Transactional
    public Optional<Payment> processPayment(Long orderId, Payment payment) {
        Optional<Order> opt = orderRepository.findById(orderId);
        if (opt.isEmpty()) return Optional.empty();
        Order order = opt.get();
        pricingService.recalculate(order);
        BigDecimal total = order.getTotalAmount();
        payment.setOrder(order);
        payment.setAmount(total);
        Payment saved = paymentService.processPayment(order, payment);
        if (saved.getStatus().name().equals("SUCCESS")) {
            order.setStatus(OrderStatus.PAID);
            order.setPayment(saved);
            orderRepository.save(order);
        }
        return Optional.of(saved);
    }
}