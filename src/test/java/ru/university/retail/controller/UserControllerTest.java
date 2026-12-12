package ru.university.retail.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import ru.university.retail.dto.UserDto;
import ru.university.retail.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService service;

    @InjectMocks
    private UserController controller;

    @Test
    @DisplayName("getAll: должен возвращать список пользователей")
    void getAll_ShouldReturnUsers() {
        List<UserDto> expected = List.of(new UserDto(1L, "cashier", null, Set.of("USER"), Set.of()));
        when(service.getUsers()).thenReturn(expected);

        assertEquals(expected, controller.getAll());
        verify(service).getUsers();
    }

    @Test
    @DisplayName("getById, create, update, delete: должны делегировать в UserService")
    void crud_ShouldDelegateToService() {
        UserDto dto = new UserDto(1L, "cashier", "pass", Set.of("USER"), Set.of());
        when(service.getUser(1L)).thenReturn(dto);
        when(service.create(dto)).thenReturn(dto);
        when(service.updateUser(1L, dto)).thenReturn(dto);

        assertEquals(dto, controller.getById(1L));
        assertEquals(dto, controller.create(dto));
        assertEquals(dto, controller.update(1L, dto));

        ResponseEntity<Void> del = controller.delete(1L);
        assertEquals(HttpStatus.NO_CONTENT, del.getStatusCode());
        verify(service).deleteUser(1L);
    }
}
