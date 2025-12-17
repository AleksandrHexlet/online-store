package ru.yandex.practicum.service.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.model.dto.*;
import ru.yandex.practicum.model.entity.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class EntityMapper {

    public ItemDto toItemDto(Item item) {
        if (item == null) {
            return null;
        }

        log.debug("Converting Item to ItemDto, itemId: {}", item.getId());
        return ItemDto.builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .price(item.getPrice())
                .imgPath(item.getImgPath())
                .stock(item.getStock())
                .build();
    }

    public List<ItemDto> toItemDtoList(List<Item> items) {
        if (items == null) {
            return Collections.emptyList();
        }

        log.debug("Converting Item list to ItemDto list, size: {}", items.size());
        return items.stream()
                .map(this::toItemDto)
                .collect(Collectors.toList());
    }

    public CartItemDto toCartItemDto(CartItem cartItem) {
        if (cartItem == null) {
            return null;
        }

        log.debug("Converting CartItem to CartItemDto, cartItemId: {}", cartItem.getId());
        Item item = cartItem.getItem();
        return CartItemDto.builder()
                .id(cartItem.getId())
                .itemId(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imgPath(item.getImgPath())
                .price(item.getPrice())
                .quantity(cartItem.getQuantity())
                .build();
    }

    public CartDto toCartDto(Cart cart) {
        if (cart == null) {
            return null;
        }

        log.debug("Converting Cart to CartDto, cartId: {}", cart.getId());
        List<CartItemDto> items = (cart.getItems() != null)
                ? cart.getItems().stream()
                .map(this::toCartItemDto)
                .collect(Collectors.toList())
                : Collections.emptyList();

        Long totalSum = items.stream()
                .mapToLong(ci -> ci.getPrice() * ci.getQuantity())
                .sum();

        return CartDto.builder()
                .id(cart.getId())
                .sessionId(cart.getSessionId())
                .items(items)
                .totalSum(totalSum)
                .build();
    }

    public OrderItemDto toOrderItemDto(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }

        log.debug("Converting OrderItem to OrderItemDto, orderItemId: {}", orderItem.getId());
        Item item = orderItem.getItem();
        return OrderItemDto.builder()
                .id(orderItem.getId())
                .itemId(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imgPath(item.getImgPath())
                .price(orderItem.getPrice())
                .quantity(orderItem.getQuantity())
                .build();
    }

    public OrderDto toOrderDto(Order order) {
        if (order == null) {
            return null;
        }

        log.debug("Converting Order to OrderDto, orderId: {}", order.getId());
        List<OrderItemDto> items = (order.getItems() != null)
                ? order.getItems().stream()
                .map(this::toOrderItemDto)
                .collect(Collectors.toList())
                : Collections.emptyList();

        return OrderDto.builder()
                .id(order.getId())
                .sessionId(order.getSessionId())
                .items(items)
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public List<OrderDto> toOrderDtoList(List<Order> orders) {
        if (orders == null) {
            return Collections.emptyList();
        }

        log.debug("Converting Order list to OrderDto list, size: {}", orders.size());
        return orders.stream()
                .map(this::toOrderDto)
                .collect(Collectors.toList());
    }
}