package ru.yandex.practicum.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.exception.OrderNotFoundException;
import ru.yandex.practicum.model.dto.OrderDto;
import ru.yandex.practicum.model.entity.Cart;
import ru.yandex.practicum.model.entity.CartItem;
import ru.yandex.practicum.model.entity.Item;
import ru.yandex.practicum.model.entity.Order;
import ru.yandex.practicum.model.entity.OrderItem;
import ru.yandex.practicum.repository.CartRepository;
import ru.yandex.practicum.repository.ItemRepository;
import ru.yandex.practicum.repository.OrderItemRepository;
import ru.yandex.practicum.repository.OrderRepository;
import ru.yandex.practicum.service.CartService;
import ru.yandex.practicum.service.OrderService;
import ru.yandex.practicum.service.mapper.EntityMapper;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final EntityMapper entityMapper;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public OrderDto createOrder(String sessionId) {
        log.info("Creating order for sessionId: {}", sessionId);

        // Получаем корзину
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> {
                    log.error("Cart not found for sessionId: {}", sessionId);
                    return new IllegalArgumentException("Cart not found for sessionId: " + sessionId);
                });

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            log.error("Cannot create order from empty cart for sessionId: {}", sessionId);
            throw new IllegalArgumentException("Cannot create order from empty cart");
        }

        log.debug("Cart found with {} items for sessionId: {}", cart.getItems().size(), sessionId);

        // Создаем копию списка перед итерацией
        List<CartItem> cartItemsCopy = new ArrayList<>(cart.getItems());

        // Проверяем наличие товара ДО создания заказа
        log.debug("Validating stock availability for {} items", cartItemsCopy.size());
        for (CartItem cartItem : cartItemsCopy) {
            Item item = cartItem.getItem();
            if (item.getStock() < cartItem.getQuantity()) {
                log.warn("Insufficient stock for item: {} (required: {}, available: {})",
                        item.getTitle(), cartItem.getQuantity(), item.getStock());
                throw new IllegalArgumentException(
                        String.format("Недостаточно товара '%s'. Требуется: %d, доступно: %d",
                                item.getTitle(), cartItem.getQuantity(), item.getStock())
                );
            }
        }
        log.debug("Stock validation passed for all items");

        // Создаем заказ
        Order order = Order.builder()
                .sessionId(sessionId)
                .status("PENDING")
                .totalPrice(0L)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.debug("Order created with id: {}", savedOrder.getId());

        // Переносим товары из корзины в заказ и УМЕНЬШАЕМ ОСТАТКИ
        long totalPrice = 0L;
        for (CartItem cartItem : cartItemsCopy) {
            Item item = cartItem.getItem();
            int quantity = cartItem.getQuantity();

            // Создаем запись в заказе
            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .item(item)
                    .quantity(quantity)
                    .price(item.getPrice())
                    .build();
            orderItemRepository.save(orderItem);
            totalPrice += item.getPrice() * quantity;

            log.debug("OrderItem created: itemId={}, itemTitle='{}', quantity={}, price={}",
                    item.getId(), item.getTitle(), quantity, item.getPrice());

            // УМЕНЬШАЕМ ОСТАТОК ТОВАРА
            int newStock = item.getStock() - quantity;
            item.setStock(newStock);
            itemRepository.save(item);

            log.info("✅ Stock updated for item: id={}, title='{}', oldStock={}, quantity={}, newStock={}",
                    item.getId(), item.getTitle(), item.getStock() + quantity, quantity, newStock);
        }

        // Обновляем сумму заказа
        savedOrder.setTotalPrice(totalPrice);
        Order finalizedOrder = orderRepository.save(savedOrder);
        log.info("Order finalized with id: {}, total price: {}", finalizedOrder.getId(), totalPrice);

        // Очищаем корзину после успешного создания заказа
        try {
            cartService.clearCart(sessionId);
            log.debug("Cart cleared successfully for sessionId: {}", sessionId);
        } catch (Exception e) {
            log.warn("Warning: Could not clear cart after order creation: {}", e.getMessage());
            // Заказ создан успешно, даже если очистка не прошла
        }

        return entityMapper.toOrderDto(finalizedOrder);
    }

    @Override
    @Transactional
    public OrderDto getOrderById(Long id) {
        log.debug("Getting order by id: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Order not found with id: {}", id);
                    return new OrderNotFoundException("Order not found with id: " + id);
                });
        return entityMapper.toOrderDto(order);
    }

    @Override
    @Transactional
    public List<OrderDto> getOrdersBySessionId(String sessionId) {
        log.debug("Getting orders for sessionId: {}", sessionId);
        List<Order> orders = orderRepository.findBySessionId(sessionId);
        log.debug("Found {} orders for sessionId: {}", orders.size(), sessionId);
        return entityMapper.toOrderDtoList(orders);
    }
}