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

import ru.university.retail.model.Supplier;
import ru.university.retail.service.SupplierService;

@ExtendWith(MockitoExtension.class)
class SupplierControllerTest {

    @Mock
    private SupplierService service;

    @InjectMocks
    private SupplierController controller;

    @Test
    @DisplayName("getAll: должен возвращать список поставщиков")
    void getAll_ShouldReturnSuppliers() {
        List<Supplier> expected = List.of(Supplier.builder().id(1L).name("ООО Поставщик").build());
        when(service.getAll()).thenReturn(expected);

        assertEquals(expected, controller.getAll());
        verify(service).getAll();
    }

    @Test
    @DisplayName("getById, create, update, delete: должны делегировать в SupplierService")
    void crud_ShouldDelegateToService() {
        Supplier supplier = Supplier.builder().id(1L).name("ООО Поставщик").build();
        when(service.getById(1L)).thenReturn(supplier);
        when(service.create(supplier)).thenReturn(supplier);
        when(service.update(1L, supplier)).thenReturn(supplier);

        assertEquals(supplier, controller.getById(1L));
        assertEquals(supplier, controller.create(supplier));
        assertEquals(supplier, controller.update(1L, supplier));

        ResponseEntity<Void> del = controller.delete(1L);
        assertEquals(HttpStatus.NO_CONTENT, del.getStatusCode());
        verify(service).delete(1L);
    }
}
