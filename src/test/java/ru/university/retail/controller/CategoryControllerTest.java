package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ru.university.retail.model.Category;
import ru.university.retail.service.CategoryService;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService service;

    @InjectMocks
    private CategoryController controller;

    @Test
    @DisplayName("getAll: должен возвращать список категорий")
    void getAll_ShouldReturnCategories() {
        List<Category> expected = List.of(Category.builder().id(1L).name("Посуда").build());
        when(service.getAll()).thenReturn(expected);

        assertEquals(expected, controller.getAll());
        verify(service).getAll();
    }

    @Test
    @DisplayName("getById, create, update, delete: должны делегировать в CategoryService")
    void crud_ShouldDelegateToService() {
        Category cat = Category.builder().id(1L).name("Посуда").build();
        when(service.getById(1L)).thenReturn(cat);
        when(service.create(cat)).thenReturn(cat);
        when(service.update(1L, cat)).thenReturn(cat);

        assertEquals(cat, controller.getById(1L));
        assertEquals(cat, controller.create(cat));
        assertEquals(cat, controller.update(1L, cat));

        ResponseEntity<Void> del = controller.delete(1L);
        assertEquals(HttpStatus.NO_CONTENT, del.getStatusCode());
        verify(service).delete(1L);
    }
}
