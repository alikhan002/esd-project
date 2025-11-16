package com.restaurant.service;

import com.restaurant.model.Discount;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PricingService {
    private final DiscountService discountService;
    private final TaxService taxService;

    public PricingService(DiscountService discountService, TaxService taxService) {
        this.discountService = discountService;
        this.taxService = taxService;
    }

    public void recalculate(Order order) {
        BigDecimal subtotal = BigDecimal.ZERO;
        List<MenuItem> itemsForTax = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            BigDecimal line = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            item.setLineTotal(line);
            subtotal = subtotal.add(line);
            itemsForTax.add(item.getMenuItem());
        }
        order.setSubtotal(subtotal);
        Discount discount = discountService.findActiveByCode(order.getDiscountCode()).orElse(null);
        BigDecimal discountAmount = discountService.calculateDiscountAmount(subtotal, discount);
        order.setDiscountAmount(discountAmount);
        BigDecimal net = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxService.calculateTax(net, itemsForTax);
        order.setTaxAmount(taxAmount);
        order.setTotalAmount(net.add(taxAmount));
    }
}