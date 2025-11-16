package com.restaurant.service;

import com.restaurant.model.MenuItem;
import com.restaurant.model.TaxRate;
import com.restaurant.repository.TaxRateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class TaxService {
    private final TaxRateRepository taxRateRepository;

    public TaxService(TaxRateRepository taxRateRepository) {
        this.taxRateRepository = taxRateRepository;
    }

    public BigDecimal taxForCategory(String category) {
        Optional<TaxRate> rateOpt = taxRateRepository.findFirstByCategoryAndActiveTrue(category)
                .or(() -> taxRateRepository.findFirstByCategory(category))
                .or(() -> taxRateRepository.findFirstByCategoryAndActiveTrue("*"))
                .or(() -> taxRateRepository.findFirstByCategory("*"));
        return rateOpt.map(TaxRate::getRatePercent).orElse(BigDecimal.ZERO);
    }

    public BigDecimal calculateTax(BigDecimal netAmount, List<MenuItem> items) {
        if (netAmount == null || netAmount.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        if (items == null || items.isEmpty()) return BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalPrice = items.stream().map(MenuItem::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalPrice.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        for (MenuItem item : items) {
            BigDecimal portion = item.getPrice().divide(totalPrice, 6, java.math.RoundingMode.HALF_UP);
            BigDecimal portionAmount = netAmount.multiply(portion);
            BigDecimal ratePct = taxForCategory(item.getCategory());
            BigDecimal tax = portionAmount.multiply(ratePct).divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
            totalTax = totalTax.add(tax);
        }
        return totalTax;
    }
}