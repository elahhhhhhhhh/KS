package ru.university.retail.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
    Long id,
    String storeAddress,
    String cashierName,
    LocalDateTime soldAt,
    int total,
    List<Item> items
) {

    public record Item(
        String productTitle,
        int quantity,
        int priceAtSaleTime
    ) {

    }
}
