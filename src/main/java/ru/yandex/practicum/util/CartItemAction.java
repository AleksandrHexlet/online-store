package ru.yandex.practicum.util;

public enum CartItemAction {
    ADD("Add to cart"),
    REMOVE("Remove from cart"),
    UPDATE("Update quantity"),
    CLEAR("Clear cart");

    private final String description;

    CartItemAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}