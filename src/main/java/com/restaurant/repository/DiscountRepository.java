package com.restaurant.repository;

import com.restaurant.model.Discount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface DiscountRepository extends JpaRepository<Discount, Long> {
    Optional<Discount> findByCodeAndActiveTrue(String code);
    Optional<Discount> findByCodeAndActiveTrueAndStartDateBeforeAndEndDateAfter(String code, OffsetDateTime start, OffsetDateTime end);
}