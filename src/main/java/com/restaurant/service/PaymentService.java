package com.restaurant.service;

import com.restaurant.domain.PaymentStatus;
import com.restaurant.model.Order;
import com.restaurant.model.Payment;
import com.restaurant.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(Order order, Payment payment) {
        BigDecimal expected = order.getTotalAmount();
        if (payment.getAmount() == null || expected == null || payment.getAmount().compareTo(expected) != 0) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setProcessedAt(OffsetDateTime.now());
            return paymentRepository.save(payment);
        }
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setProcessedAt(OffsetDateTime.now());
        return paymentRepository.save(payment);
    }
}