package ru.university.retail.dto;

public record LoginResponse(
        boolean isLogged,
        String roles
) {
}
