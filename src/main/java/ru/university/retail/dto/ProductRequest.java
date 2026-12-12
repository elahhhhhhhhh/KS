package ru.university.retail.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductRequest(
    @NotBlank(message = "Title cannot be blank") String title,
    @NotNull(message = "categoryId cannot be Null or Empty")
    Long categoryId,
    @NotNull(message = "supplierId cannot be Null or Empty")
    Long supplierId,
    @Min(value = 1, message = "price cannot be lower then 1")
    int price,
    @Min(value = 0, message = "stockQuantity cannot be lower then 0")
    int stockQuantity

) {

}
