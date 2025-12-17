package ru.yandex.practicum.util;

public enum ItemSort {
    NO("No sorting"),
    ALPHA("By title (A-Z)"),
    PRICE("By price (low to high)");

    private final String description;

    ItemSort(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}