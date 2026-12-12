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
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.SupplierRepository;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository repository;

    @InjectMocks
    private SupplierService service;

    @Test
    @DisplayName("getAll: должен возвращать список поставщиков")
    void getAll_ShouldReturnList() {
        List<Supplier> expected = List.of(Supplier.builder().id(1L).name("ООО Поставщик").build());
        when(repository.findAll()).thenReturn(expected);

        assertEquals(expected, service.getAll());
    }

    @Test
    @DisplayName("getById: должен выбрасывать ResourceNotFoundException если поставщик не найден")
    void getById_WhenNotFound_ShouldThrow() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    @DisplayName("create: должен сбрасывать id и сохранять поставщика")
    void create_ShouldResetIdAndSave() {
        Supplier input = Supplier.builder().id(10L).name("ООО Поставщик").build();
        Supplier saved = Supplier.builder().id(1L).name("ООО Поставщик").build();
        when(repository.save(input)).thenReturn(saved);

        Supplier result = service.create(input);

        assertNull(input.getId());
        assertEquals(saved, result);
    }

    @Test
    @DisplayName("update и delete: должен обновлять и удалять поставщика")
    void updateAndDelete_ShouldWork() {
        Supplier existing = Supplier.builder().id(1L).name("Старый").contactInfo("old").build();
        Supplier updated = Supplier.builder().name("Новый").contactInfo("new").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Supplier res = service.update(1L, updated);
        assertEquals("Новый", res.getName());
        assertEquals("new", res.getContactInfo());

        service.delete(1L);
        verify(repository).delete(existing);
    }
}
