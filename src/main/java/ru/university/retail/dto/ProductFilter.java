package ru.university.retail.dto;

// параметры фильтра каталога, все необязательные
public record ProductFilter(
        Long category,
        Long supplier,
        Boolean lowStock) {
}
