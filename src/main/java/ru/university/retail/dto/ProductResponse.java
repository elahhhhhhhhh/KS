package ru.university.retail.dto;

import java.time.LocalDate;

public record ProductResponse(
    Long id,
    String title,
    String categoryName,
    String supplierName,
    int price,
    int stockQuantity,
    LocalDate lastRestockedAt
) {

}
