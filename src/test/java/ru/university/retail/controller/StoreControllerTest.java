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

import ru.university.retail.model.Store;
import ru.university.retail.service.StoreService;

@ExtendWith(MockitoExtension.class)
class StoreControllerTest {

    @Mock
    private StoreService service;

    @InjectMocks
    private StoreController controller;

    @Test
    @DisplayName("getAll: должен возвращать список магазинов")
    void getAll_ShouldReturnStores() {
        List<Store> expected = List.of(Store.builder().id(1L).address("ул. Мира, 10").build());
        when(service.getAll()).thenReturn(expected);

        assertEquals(expected, controller.getAll());
        verify(service).getAll();
    }

    @Test
    @DisplayName("getById, create, update, delete: должны делегировать в StoreService")
    void crud_ShouldDelegateToService() {
        Store store = Store.builder().id(1L).address("ул. Мира, 10").build();
        when(service.getById(1L)).thenReturn(store);
        when(service.create(store)).thenReturn(store);
        when(service.update(1L, store)).thenReturn(store);

        assertEquals(store, controller.getById(1L));
        assertEquals(store, controller.create(store));
        assertEquals(store, controller.update(1L, store));

        ResponseEntity<Void> del = controller.delete(1L);
        assertEquals(HttpStatus.NO_CONTENT, del.getStatusCode());
        verify(service).delete(1L);
    }
}
