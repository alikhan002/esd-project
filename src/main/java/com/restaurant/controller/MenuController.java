package com.restaurant.controller;

import com.restaurant.dto.MenuItemRequest;
import com.restaurant.model.MenuItem;
import com.restaurant.repository.MenuItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {
    private final MenuItemRepository menuItemRepository;

    public MenuController(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @GetMapping
    public List<MenuItem> listActive() {
        return menuItemRepository.findByActiveTrue();
    }

    @GetMapping("/{id}")
    public MenuItem getById(@PathVariable Long id) {
        return menuItemRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem create(@Valid @RequestBody MenuItemRequest req) {
        MenuItem mi = new MenuItem();
        mi.setName(req.getName());
        mi.setDescription(req.getDescription());
        mi.setPrice(req.getPrice());
        mi.setCategory(req.getCategory());
        mi.setActive(req.isActive());
        return menuItemRepository.save(mi);
    }

    @PutMapping("/{id}")
    public MenuItem update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest req) {
        MenuItem mi = menuItemRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        mi.setName(req.getName());
        mi.setDescription(req.getDescription());
        mi.setPrice(req.getPrice());
        mi.setCategory(req.getCategory());
        mi.setActive(req.isActive());
        return menuItemRepository.save(mi);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        MenuItem mi = menuItemRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        mi.setActive(false);
        menuItemRepository.save(mi);
    }
}