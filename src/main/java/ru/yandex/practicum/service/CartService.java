package ru.yandex.practicum.service;

import ru.yandex.practicum.model.dto.CartDto;
import ru.yandex.practicum.model.entity.Cart;

public interface CartService {
    Cart getOrCreateCart(String sessionId);

    CartDto getCartDto(String sessionId);

    void addItemToCart(String cartCart, Long itemId, Integer quantity);

    void updateItemQuantity(String sessionId, Long itemId, Integer quantity);

    void incrementItemQuantity(String sessionId, Long itemId);

    void decrementItemQuantity(String sessionId, Long itemId);

    void removeItemFromCart(String sessionId, Long itemId);

    void clearCart(String sessionId);
}