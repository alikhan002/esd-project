package com.restaurant.service;

import com.restaurant.domain.DiscountType;
import com.restaurant.model.Discount;
import com.restaurant.repository.DiscountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class DiscountService {
    private final DiscountRepository discountRepository;

    public DiscountService(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    public Optional<Discount> findActiveByCode(String code) {
        if (code == null || code.isBlank()) return Optional.empty();
        OffsetDateTime now = OffsetDateTime.now();
        return discountRepository.findByCodeAndActiveTrueAndStartDateBeforeAndEndDateAfter(code, now, now)
                .or(() -> discountRepository.findByCodeAndActiveTrue(code));
    }

    public BigDecimal calculateDiscountAmount(BigDecimal amount, Discount discount) {
        if (discount == null || amount == null) return BigDecimal.ZERO;
        if (discount.getType() == DiscountType.PERCENTAGE) {
            BigDecimal pct = discount.getValue().divide(BigDecimal.valueOf(100));
            BigDecimal v = amount.multiply(pct);
            if (v.compareTo(amount) > 0) return amount;
            return v;
        }
        BigDecimal v = discount.getValue();
        if (v.compareTo(amount) > 0) return amount;
        return v;
    }
}