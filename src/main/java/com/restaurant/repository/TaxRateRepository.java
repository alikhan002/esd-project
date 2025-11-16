package com.restaurant.repository;

import com.restaurant.model.TaxRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {
    Optional<TaxRate> findFirstByCategoryAndActiveTrue(String category);
    Optional<TaxRate> findFirstByCategory(String category);
}