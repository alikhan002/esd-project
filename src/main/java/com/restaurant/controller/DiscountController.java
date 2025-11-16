package com.restaurant.controller;

import com.restaurant.model.Discount;
import com.restaurant.repository.DiscountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/discounts")
public class DiscountController {
    private final DiscountRepository discountRepository;

    public DiscountController(DiscountRepository discountRepository) {
        this.discountRepository = discountRepository;
    }

    @GetMapping
    public List<Discount> list() {
        return discountRepository.findAll();
    }

    @GetMapping("/{id}")
    public Discount get(@PathVariable Long id) {
        return discountRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Discount create(@Valid @RequestBody Discount discount) {
        return discountRepository.save(discount);
    }

    @PutMapping("/{id}")
    public Discount update(@PathVariable Long id, @Valid @RequestBody Discount payload) {
        Discount d = discountRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        d.setCode(payload.getCode());
        d.setDescription(payload.getDescription());
        d.setType(payload.getType());
        d.setValue(payload.getValue());
        d.setActive(payload.isActive());
        d.setStartDate(payload.getStartDate());
        d.setEndDate(payload.getEndDate());
        return discountRepository.save(d);
    }
}