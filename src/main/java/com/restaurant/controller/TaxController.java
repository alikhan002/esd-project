package com.restaurant.controller;

import com.restaurant.model.TaxRate;
import com.restaurant.repository.TaxRateRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/taxes")
public class TaxController {
    private final TaxRateRepository taxRateRepository;

    public TaxController(TaxRateRepository taxRateRepository) {
        this.taxRateRepository = taxRateRepository;
    }

    @GetMapping
    public List<TaxRate> list() {
        return taxRateRepository.findAll();
    }

    @GetMapping("/{id}")
    public TaxRate get(@PathVariable Long id) {
        return taxRateRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaxRate create(@Valid @RequestBody TaxRate rate) {
        return taxRateRepository.save(rate);
    }

    @PutMapping("/{id}")
    public TaxRate update(@PathVariable Long id, @Valid @RequestBody TaxRate payload) {
        TaxRate r = taxRateRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        r.setCategory(payload.getCategory());
        r.setRatePercent(payload.getRatePercent());
        r.setActive(payload.isActive());
        return taxRateRepository.save(r);
    }
}