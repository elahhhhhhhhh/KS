package ru.university.retail.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SaleRequest(
    @NotNull(message = "storeId cannot be Null or Empty")
    Long storeId,
    @NotNull(message = "cashierId cannot be Null or Empty")
    Long cashierId,
    @NotEmpty(message = "items cannot be empty")
    @Valid
    List<Item> items
) {

    public record Item(
        @NotNull(message = "productId cannot be Null or Empty")
        Long productId,
        @Min(value = 1, message = "quantity cannot be lower then 1")
        int quantity
    ) {

    }
}
