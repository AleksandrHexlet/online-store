package ru.yandex.practicum.service;

import ru.yandex.practicum.model.dto.OrderDto;

import java.util.List;

public interface OrderService {
    OrderDto createOrder(String sessionId);

    OrderDto getOrderById(Long id);

    List<OrderDto> getOrdersBySessionId(String sessionId);
}