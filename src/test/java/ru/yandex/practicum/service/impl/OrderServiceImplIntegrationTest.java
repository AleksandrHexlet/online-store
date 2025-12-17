package ru.yandex.practicum.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.model.dto.OrderDto;
import ru.yandex.practicum.model.entity.*;
import ru.yandex.practicum.repository.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("OrderServiceImpl - Интеграционные тесты")
class OrderServiceImplIntegrationTest {

    @Autowired
    private OrderServiceImpl orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    private String sessionId;
    private Item item1;
    private Item item2;
    private Cart cart;

    @BeforeEach
    void setUp() {
        sessionId = "integration-test-" + System.currentTimeMillis();

        // Создание тестовых товаров
        item1 = Item.builder()
                .title("Клавиатура Механическая")
                .description("Качественная клавиатура")
                .price(5000L)
                .stock(15)
                .imgPath("/images/keyboard.png")
                .build();

        item2 = Item.builder()
                .title("Мышь Беспроводная")
                .description("Удобная мышь")
                .price(3000L)
                .stock(20)
                .imgPath("/images/mouse.png")
                .build();

        item1 = itemRepository.save(item1);
        item2 = itemRepository.save(item2);

        // Создание корзины
        cart = Cart.builder()
                .sessionId(sessionId)
                .items(new ArrayList<>())
                .build();
        cart = cartRepository.save(cart);

        // Добавление товаров в корзину
        CartItem cartItem1 = CartItem.builder()
                .cart(cart)
                .item(item1)
                .quantity(10)
                .build();

        CartItem cartItem2 = CartItem.builder()
                .cart(cart)
                .item(item2)
                .quantity(5)
                .build();

        cartItem1 = cartItemRepository.save(cartItem1);
        cartItem2 = cartItemRepository.save(cartItem2);

        cart.getItems().add(cartItem1);
        cart.getItems().add(cartItem2);
        cart = cartRepository.save(cart);
    }

    @Test
    @DisplayName("✅ Интеграция: Создает заказ и уменьшает остатки")
    void testCreateOrderIntegration() {
        // Arrange
        long itemsCountBefore = itemRepository.count();

        // Act
        OrderDto orderDto = orderService.createOrder(sessionId);

        // Assert
        assertNotNull(orderDto);
        assertNotNull(orderDto.getId());
        assertEquals("PENDING", orderDto.getStatus());

        // Verify остатки товаров
        Item updatedItem1 = itemRepository.findById(item1.getId()).orElseThrow();
        Item updatedItem2 = itemRepository.findById(item2.getId()).orElseThrow();

        assertEquals(5, updatedItem1.getStock()); // 15 - 10
        assertEquals(15, updatedItem2.getStock()); // 20 - 5

        // Verify заказ создан
        assertEquals(1, orderRepository.count());

        // Verify товары в БД не изменились
        assertEquals(itemsCountBefore, itemRepository.count());
    }

    @Test
    @DisplayName("✅ Интеграция: Вычисляет правильную сумму заказа")
    void testOrderTotalPriceIntegration() {
        // Arrange: 5000 * 10 + 3000 * 5 = 65000

        // Act
        OrderDto orderDto = orderService.createOrder(sessionId);

        // Assert
        assertEquals(65000L, orderDto.getTotalPrice());

        // Verify в БД
        Order order = orderRepository.findById(orderDto.getId()).orElseThrow();
        assertEquals(65000L, order.getTotalPrice());
    }

    @Test
    @DisplayName("✅ Интеграция: Очищает корзину после заказа")
    void testCartClearedAfterOrderIntegration() {
        // Arrange
        assertEquals(2, cart.getItems().size());

        // Act
        orderService.createOrder(sessionId);

        // Assert - корзина должна быть очищена
        Cart clearedCart = cartRepository.findBySessionId(sessionId).orElseThrow();
        assertTrue(clearedCart.getItems().isEmpty());
    }

    @Test
    @DisplayName("✅ Интеграция: Создает запись OrderItem для каждого товара")
    void testOrderItemsCreatedIntegration() {
        // Arrange
        long orderItemsCountBefore = orderItemRepository.count();

        // Act
        OrderDto orderDto = orderService.createOrder(sessionId);

        // Assert
        long orderItemsCountAfter = orderItemRepository.count();
        assertEquals(orderItemsCountBefore + 2, orderItemsCountAfter);

        // Verify OrderItems
        Order order = orderRepository.findById(orderDto.getId()).orElseThrow();
        List<OrderItem> orderItems = orderItemRepository.findAll().stream()
                .filter(oi -> oi.getOrder().getId().equals(order.getId()))
                .toList();

        assertEquals(2, orderItems.size());

        // Verify данные в OrderItems
        OrderItem oi1 = orderItems.stream()
                .filter(oi -> oi.getItem().getId().equals(item1.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(10, oi1.getQuantity());
        assertEquals(5000L, oi1.getPrice());
    }

    @Test
    @DisplayName("❌ Интеграция: Не создает заказ если товара недостаточно")
    void testInsufficientStockIntegration() {
        // Arrange - устанавливаем недостаточный stock
        item1.setStock(5); // Требуется 10
        itemRepository.save(item1);

        long ordersCountBefore = orderRepository.count();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(sessionId));

        // Verify - заказ не создан
        assertEquals(ordersCountBefore, orderRepository.count());

        // Verify - корзина НЕ очищена при ошибке
        Cart notClearedCart = cartRepository.findBySessionId(sessionId).orElseThrow();
        assertEquals(2, notClearedCart.getItems().size());
    }

    @Test
    @DisplayName("✅ Интеграция: Получает заказ по ID")
    void testGetOrderByIdIntegration() {
        // Arrange
        OrderDto createdOrder = orderService.createOrder(sessionId);

        // Act
        OrderDto retrievedOrder = orderService.getOrderById(createdOrder.getId());

        // Assert
        assertNotNull(retrievedOrder);
        assertEquals(createdOrder.getId(), retrievedOrder.getId());
        assertEquals("PENDING", retrievedOrder.getStatus());
    }

    @Test
    @DisplayName("✅ Интеграция: Получает заказы по sessionId")
    void testGetOrdersBySessionIdIntegration() {
        // Arrange
        OrderDto order1 = orderService.createOrder(sessionId);

        // Создаем новую корзину для второго заказа
        String sessionId2 = "session-2-" + System.currentTimeMillis();
        Cart cart2 = Cart.builder()
                .sessionId(sessionId2)
                .items(new ArrayList<>(List.of(
                        CartItem.builder()
                                .item(item1)
                                .quantity(1)
                                .build()
                )))
                .build();
        cart2 = cartRepository.save(cart2);
        for (CartItem item : cart2.getItems()) {
            item.setCart(cart2);
            cartItemRepository.save(item);
        }

        OrderDto order2 = orderService.createOrder(sessionId2);

        // Act
        List<OrderDto> orders = orderService.getOrdersBySessionId(sessionId);

        // Assert
        assertEquals(1, orders.size());
        assertEquals(order1.getId(), orders.get(0).getId());
    }

    @Test
    @DisplayName("✅ Интеграция: Обновления товаров видны сразу")
    void testStockUpdatesImmediatelyIntegration() {
        // Arrange
        int stockBefore = item1.getStock();

        // Act
        orderService.createOrder(sessionId);

        // Assert - проверяем напрямую из БД
        Item freshItem = itemRepository.findById(item1.getId()).orElseThrow();
        assertEquals(stockBefore - 10, freshItem.getStock());
    }

    @Test
    @DisplayName("✅ Интеграция: Множественные заказы не влияют друг на друга")
    void testMultipleOrdersIsolationIntegration() {
        // Arrange
        String sessionId1 = "session-1-" + System.currentTimeMillis();
        String sessionId2 = "session-2-" + System.currentTimeMillis();

        // Создаем две корзины
        Cart cart1 = createCartForSession(sessionId1, item1, 5);
        Cart cart2 = createCartForSession(sessionId2, item1, 3);

        int stockBefore = item1.getStock();

        // Act
        orderService.createOrder(sessionId1);
        orderService.createOrder(sessionId2);

        // Assert
        Item finalItem = itemRepository.findById(item1.getId()).orElseThrow();
        assertEquals(stockBefore - 8, finalItem.getStock()); // 5 + 3
    }

    // Вспомогательный метод
    private Cart createCartForSession(String sessionId, Item item, int quantity) {
        Cart cart = Cart.builder()
                .sessionId(sessionId)
                .items(new ArrayList<>())
                .build();
        cart = cartRepository.save(cart);

        CartItem cartItem = CartItem.builder()
                .cart(cart)
                .item(item)
                .quantity(quantity)
                .build();
        cartItem = cartItemRepository.save(cartItem);

        cart.getItems().add(cartItem);
        return cartRepository.save(cart);
    }
}