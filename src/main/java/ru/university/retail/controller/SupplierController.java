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
import ru.university.retail.model.Supplier;
import ru.university.retail.service.SupplierService;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Поставщики")
@RequestMapping("/api/suppliers")
public class SupplierController {
    private final SupplierService service;

    @Operation(summary = "Список поставщиков")
    @GetMapping
    public List<Supplier> getAll() {
        log.info("GET /api/suppliers");
        return service.getAll();
    }

    @Operation(summary = "Получить поставщика по id")
    @GetMapping("/{id}")
    public Supplier getById(@PathVariable Long id) {
        log.info("GET /api/suppliers/{}", id);
        return service.getById(id);
    }

    @Operation(summary = "Добавить поставщика")
    @PostMapping
    public Supplier create(@RequestBody Supplier supplier) {
        log.info("POST /api/suppliers: {}", supplier.getName());
        return service.create(supplier);
    }

    @Operation(summary = "Обновить поставщика")
    @PutMapping("/{id}")
    public Supplier update(@PathVariable Long id, @RequestBody Supplier supplier) {
        log.info("PUT /api/suppliers/{}", id);
        return service.update(id, supplier);
    }

    @Operation(summary = "Удалить поставщика")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/suppliers/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
