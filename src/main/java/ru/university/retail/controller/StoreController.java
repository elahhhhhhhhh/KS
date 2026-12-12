package ru.university.retail.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.model.Store;
import ru.university.retail.service.StoreService;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Магазины")
@RequestMapping("/api/stores")
public class StoreController {
    private final StoreService service;

    @Operation(summary = "Список магазинов")
    @GetMapping
    public List<Store> getAll() {
        log.info("GET /api/stores");
        return service.getAll();
    }

    @Operation(summary = "Получить магазин по id")
    @GetMapping("/{id}")
    public Store getById(@PathVariable Long id) {
        log.info("GET /api/stores/{}", id);
        return service.getById(id);
    }

    @Operation(summary = "Добавить магазин")
    @PostMapping
    public Store create(@RequestBody Store store) {
        log.info("POST /api/stores: {}", store.getAddress());
        return service.create(store);
    }

    @Operation(summary = "Обновить магазин")
    @PutMapping("/{id}")
    public Store update(@PathVariable Long id, @RequestBody Store store) {
        log.info("PUT /api/stores/{}", id);
        return service.update(id, store);
    }

    @Operation(summary = "Удалить магазин")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/stores/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
