package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Category;
import ru.university.retail.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryService service;

    @Test
    @DisplayName("getAll: должен возвращать список категорий")
    void getAll_ShouldReturnList() {
        List<Category> expected = List.of(Category.builder().id(1L).name("Посуда").build());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.getAll());
    }

    @Test
    @DisplayName("getById: должен выбрасывать ResourceNotFoundException если категория не найдена")
    void getById_WhenNotFound_ShouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    @DisplayName("create: должен сбрасывать id и сохранять категорию")
    void create_ShouldResetIdAndSave() {
        Category input = Category.builder().id(10L).name("Посуда").build();
        Category saved = Category.builder().id(1L).name("Посуда").build();
        when(repository.save(input)).thenReturn(saved);

        Category result = service.create(input);

        assertNull(input.getId());
        assertEquals(saved, result);
    }

    @Test
    @DisplayName("update и delete: должен обновлять и удалять категорию")
    void updateAndDelete_ShouldWork() {
        Category existing = Category.builder().id(1L).name("Старое").build();
        Category updated = Category.builder().name("Новое").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Category res = service.update(1L, updated);
        assertEquals("Новое", res.getName());

        service.delete(1L);
        verify(repository).delete(existing);
    }
}
