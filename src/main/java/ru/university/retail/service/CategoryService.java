package ru.university.retail.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Category;
import ru.university.retail.repository.CategoryRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    public List<Category> getAll() {
        log.info("Получение списка всех категорий");
        return repository.findAll();
    }

    public Category getById(Long id) {
        log.info("Получение категории id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    public Category create(Category category) {
        log.info("Создание категории: {}", category.getName());
        category.setId(null);
        return repository.save(category);
    }

    public Category update(Long id, Category updated) {
        log.info("Обновление категории id={}", id);
        Category existing = getById(id);
        existing.setName(updated.getName());
        return repository.save(existing);
    }

    public void delete(Long id) {
        log.info("Удаление категории id={}", id);
        Category existing = getById(id);
        repository.delete(existing);
    }
}
