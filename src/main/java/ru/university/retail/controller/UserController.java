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
import ru.university.retail.dto.UserDto;
import ru.university.retail.service.UserService;

@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Кассиры и пользователи")
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;

    @Operation(summary = "Список пользователей")
    @GetMapping
    public List<UserDto> getAll() {
        log.info("GET /api/users");
        return service.getUsers();
    }

    @Operation(summary = "Получить пользователя по id")
    @GetMapping("/{id}")
    public UserDto getById(@PathVariable Long id) {
        log.info("GET /api/users/{}", id);
        return service.getUser(id);
    }

    @Operation(summary = "Создать пользователя")
    @PostMapping
    public UserDto create(@RequestBody UserDto user) {
        log.info("POST /api/users: {}", user.username());
        return service.create(user);
    }

    @Operation(summary = "Обновить пользователя")
    @PutMapping("/{id}")
    public UserDto update(@PathVariable Long id, @RequestBody UserDto user) {
        log.info("PUT /api/users/{}", id);
        return service.updateUser(id, user);
    }

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/users/{}", id);
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
