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
import ru.university.retail.model.Category;
import ru.university.retail.service.CategoryService;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Категории")
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService service;

    @Operation(summary = "Список категорий")
    @GetMapping
    public List<Category> getAll() {
        log.info("GET /api/categories");
        return service.getAll();
    }

    @Operation(summary = "Получить категорию по id")
    @GetMapping("/{id}")
    public Category getById(@PathVariable Long id) {
        log.info("GET /api/categories/{}", id);
        return service.getById(id);
    }

    @Operation(summary = "Добавить категорию")
    @PostMapping
    public Category create(@RequestBody Category category) {
        log.info("POST /api/categories: {}", category.getName());
        return service.create(category);
    }

    @Operation(summary = "Обновить категорию")
    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @RequestBody Category category) {
        log.info("PUT /api/categories/{}", id);
        return service.update(id, category);
    }

    @Operation(summary = "Удалить категорию")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/categories/{}", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
