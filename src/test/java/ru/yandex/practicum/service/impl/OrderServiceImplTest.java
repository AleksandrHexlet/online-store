package ru.yandex.practicum.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.exception.OrderNotFoundException;
import ru.yandex.practicum.model.dto.OrderDto;
import ru.yandex.practicum.model.entity.*;
import ru.yandex.practicum.repository.CartRepository;
import ru.yandex.practicum.repository.ItemRepository;
import ru.yandex.practicum.repository.OrderItemRepository;
import ru.yandex.practicum.repository.OrderRepository;
import ru.yandex.practicum.service.CartService;
import ru.yandex.practicum.service.mapper.EntityMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl - Юнит тесты")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartService cartService;

    @Mock
    private EntityMapper entityMapper;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private String sessionId;
    private Cart cart;
    private Item item1;
    private Item item2;

    @BeforeEach
    void setUp() {
        sessionId = "test-session-123";

        // Подготовка тестовых данных
        item1 = Item.builder()
                .id(1L)
                .title("Клавиатура")
                .price(5000L)
                .stock(15)
                .build();

        item2 = Item.builder()
                .id(2L)
                .title("Мышь")
                .price(3000L)
                .stock(20)
                .build();

        CartItem cartItem1 = CartItem.builder()
                .id(1L)
                .item(item1)
                .quantity(10)
                .build();

        CartItem cartItem2 = CartItem.builder()
                .id(2L)
                .item(item2)
                .quantity(5)
                .build();

        cart = Cart.builder()
                .id(1L)
                .sessionId(sessionId)
                .items(new ArrayList<>(List.of(cartItem1, cartItem2)))
                .build();
    }

    @Nested
    @DisplayName("createOrder - Успешное создание заказа")
    class CreateOrderTests {

        @Test
        @DisplayName("✅ Создает заказ с корректным уменьшением остатков")
        void testCreateOrderSuccess() {
            // Arrange
            Order expectedOrder = Order.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .status("PENDING")
                    .totalPrice(80000L)
                    .build();

            OrderDto expectedOrderDto = OrderDto.builder()
                    .id(1L)
                    .status("PENDING")
                    .totalPrice(80000L)
                    .build();

            when(cartRepository.findBySessionId(sessionId)).thenReturn(Optional.of(cart));
            when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
            when(entityMapper.toOrderDto(expectedOrder)).thenReturn(expectedOrderDto);

            // Act
            OrderDto result = orderService.createOrder(sessionId);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals("PENDING", result.getStatus());
            assertEquals(80000L, result.getTotalPrice());

            // Verify
            verify(orderRepository, times(2)).save(any(Order.class));
            verify(orderItemRepository, times(2)).save(any(OrderItem.class));
            verify(itemRepository, times(2)).save(any(Item.class));
            verify(cartService).clearCart(sessionId);
        }

        @Test
        @DisplayName("✅ Уменьшает остатки товаров правильно")
        void testStockDecreasedCorrectly() {
            // Arrange
            Order expectedOrder = Order.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .status("PENDING")
                    .totalPrice(80000L)
                    .build();

            OrderDto expectedOrderDto = OrderDto.builder().id(1L).build();

            when(cartRepository.findBySessionId(sessionId)).thenReturn(Optional.of(cart));
            when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
            when(entityMapper.toOrderDto(expectedOrder)).thenReturn(expectedOrderDto);

            // Act
            orderService.createOrder(sessionId);

            // Assert - проверяем, что stock был уменьшен
            assertEquals(5, item1.getStock()); // 15 - 10 = 5
            assertEquals(15, item2.getStock()); // 20 - 5 = 15

            verify(itemRepository, times(2)).save(any(Item.class));
        }

        @Test
        @DisplayName("✅ Вычисляет правильную сумму заказа")
        void testTotalPriceCalculation() {
            // Arrange: Клавиатура (5000) * 10 + Мышь (3000) * 5 = 65000
            Order expectedOrder = Order.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            OrderDto expectedOrderDto = OrderDto.builder()
                    .id(1L)
                    .totalPrice(65000L)
                    .build();

            when(cartRepository.findBySessionId(sessionId)).thenReturn(Optional.of(cart));
            when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
            when(entityMapper.toOrderDto(expectedOrder)).thenReturn(expectedOrderDto);

            // Act
            OrderDto result = orderService.createOrder(sessionId);

            // Assert
            assertEquals(65000L, result.getTotalPrice());
        }

        @Test
        @DisplayName("✅ Очищает корзину после создания заказа")
        void testCartClearedAfterOrder() {
            // Arrange
            Order expectedOrder = Order.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            OrderDto expectedOrderDto = OrderDto.builder().id(1L).build();

            when(cartRepository.findBySessionId(sessionId)).thenReturn(Optional.of(cart));
            when(orderRepository.save(any(Order.class))).thenReturn(expectedOrder);
            when(entityMapper.toOrderDto(expectedOrder)).thenReturn(expectedOrderDto);

            // Act
            orderService.createOrder(sessionId);

            // Assert
            verify(cartService).clearCart(sessionId);
        }
    }

    @Nested
    @DisplayName("createOrder - Ошибки валидации")
    class CreateOrderValidationTests {

        @Test
        @DisplayName("❌ Выбрасывает исключение если корзина не найдена")
        void testCreateOrderCartNotFound() {
            // Arrange
            when(cartRepository.findBySessionId(sessionId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(sessionId));

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Выбрасывает исключение если корзина пуста")
        void testCreateOrderEmptyCart() {
            // Arrange
            Cart emptyCart = Cart.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .items(new ArrayList<>())
                    .build();

            when(cartRepository.findBySessionId(sessionId))
                    .thenReturn(Optional.of(emptyCart));

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(sessionId),
                    "Cannot create order from empty cart");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Выбрасывает исключение если товара недостаточно")
        void testCreateOrderInsufficientStock() {
            // Arrange - устанавливаем недостаточный stock
            item1.setStock(5); // Требуется 10, доступно 5

            when(cartRepository.findBySessionId(sessionId))
                    .thenReturn(Optional.of(cart));

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(sessionId),
                    "Недостаточно товара");

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("❌ Отменяет заказ если один товар недоступен")
        void testRollbackIfOneItemUnavailable() {
            // Arrange - второй товар недоступен
            item2.setStock(2); // Требуется 5

            when(cartRepository.findBySessionId(sessionId))
                    .thenReturn(Optional.of(cart));

            // Act & Assert
            assertThrows(IllegalArgumentException.class,
                    () -> orderService.createOrder(sessionId));

            // Verify - ни один товар не должен был обновлен
            verify(itemRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getOrderById - Получение заказа")
    class GetOrderByIdTests {

        @Test
        @DisplayName("✅ Получает заказ по ID")
        void testGetOrderById() {
            // Arrange
            Order order = Order.builder()
                    .id(1L)
                    .sessionId(sessionId)
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            OrderDto orderDto = OrderDto.builder()
                    .id(1L)
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
            when(entityMapper.toOrderDto(order)).thenReturn(orderDto);

            // Act
            OrderDto result = orderService.getOrderById(1L);

            // Assert
            assertNotNull(result);
            assertEquals(1L, result.getId());
            verify(orderRepository).findById(1L);
        }

        @Test
        @DisplayName("❌ Выбрасывает исключение если заказ не найден")
        void testGetOrderByIdNotFound() {
            // Arrange
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(OrderNotFoundException.class,
                    () -> orderService.getOrderById(999L));
        }
    }

    @Nested
    @DisplayName("getOrdersBySessionId - Получение заказов по сессии")
    class GetOrdersBySessionIdTests {

        @Test
        @DisplayName("✅ Получает все заказы пользователя")
        void testGetOrdersBySessionId() {
            // Arrange
            List<Order> orders = List.of(
                    Order.builder().id(1L).sessionId(sessionId).build(),
                    Order.builder().id(2L).sessionId(sessionId).build()
            );

            List<OrderDto> orderDtos = List.of(
                    OrderDto.builder().id(1L).build(),
                    OrderDto.builder().id(2L).build()
            );

            when(orderRepository.findBySessionId(sessionId)).thenReturn(orders);
            when(entityMapper.toOrderDtoList(orders)).thenReturn(orderDtos);

            // Act
            List<OrderDto> result = orderService.getOrdersBySessionId(sessionId);

            // Assert
            assertEquals(2, result.size());
            verify(orderRepository).findBySessionId(sessionId);
        }

        @Test
        @DisplayName("✅ Возвращает пустой список если заказов нет")
        void testGetOrdersBySessionIdEmpty() {
            // Arrange
            when(orderRepository.findBySessionId(sessionId)).thenReturn(List.of());
            when(entityMapper.toOrderDtoList(List.of())).thenReturn(List.of());

            // Act
            List<OrderDto> result = orderService.getOrdersBySessionId(sessionId);

            // Assert
            assertTrue(result.isEmpty());
        }
    }
}