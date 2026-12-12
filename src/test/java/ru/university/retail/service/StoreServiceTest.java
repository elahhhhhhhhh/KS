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
import ru.university.retail.model.Store;
import ru.university.retail.repository.StoreRepository;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private StoreRepository repository;

    @InjectMocks
    private StoreService service;

    @Test
    @DisplayName("getAll: должен возвращать список магазинов")
    void getAll_ShouldReturnList() {
        List<Store> expected = List.of(Store.builder().id(1L).address("ул. Мира, 1").build());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.getAll());
    }

    @Test
    @DisplayName("getById: должен выбрасывать ResourceNotFoundException если магазин не найден")
    void getById_WhenNotFound_ShouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    @DisplayName("create: должен сбрасывать id и сохранять магазин")
    void create_ShouldResetIdAndSave() {
        Store input = Store.builder().id(10L).address("ул. Мира, 1").build();
        Store saved = Store.builder().id(1L).address("ул. Мира, 1").build();
        when(repository.save(input)).thenReturn(saved);

        Store result = service.create(input);

        assertNull(input.getId());
        assertEquals(saved, result);
    }

    @Test
    @DisplayName("update и delete: должен обновлять и удалять магазин")
    void updateAndDelete_ShouldWork() {
        Store existing = Store.builder().id(1L).address("Старый адрес").build();
        Store updated = Store.builder().address("Новый адрес").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Store res = service.update(1L, updated);
        assertEquals("Новый адрес", res.getAddress());

        service.delete(1L);
        verify(repository).delete(existing);
    }
}
