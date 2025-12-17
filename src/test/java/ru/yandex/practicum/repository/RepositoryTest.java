package ru.yandex.practicum.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;
import ru.yandex.practicum.model.entity.Cart;
import ru.yandex.practicum.model.entity.CartItem;
import ru.yandex.practicum.model.entity.Item;
import ru.yandex.practicum.model.entity.Order;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("Repository Tests")
class RepositoryTest {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Item item1;
    private Item item2;
    private Cart cart;

    @BeforeEach
    void setUp() {
        item1 = Item.builder()
                .title("Клавиатура")
                .description("Механическая клавиатура")
                .price(5000L)
                .stock(15)
                .imgPath("/images/keyboard.png")
                .build();

        item2 = Item.builder()
                .title("Мышь")
                .description("Беспроводная мышь")
                .price(3000L)
                .stock(20)
                .imgPath("/images/mouse.png")
                .build();

        itemRepository.save(item1);
        itemRepository.save(item2);

        cart = Cart.builder()
                .sessionId("test-session-123")
                .build();
        cartRepository.save(cart);
    }

    @Nested
    @DisplayName("ItemRepository Tests")
    class ItemRepositoryTests {

        @Test
        @DisplayName("✅ Сохраняет товар")
        void testSaveItem() {
            // Arrange
            Item newItem = Item.builder()
                    .title("Монитор")
                    .price(10000L)
                    .stock(5)
                    .build();

            // Act
            Item saved = itemRepository.save(newItem);

            // Assert
            assertNotNull(saved.getId());
            assertTrue(itemRepository.existsById(saved.getId()));
        }

        @Test
        @DisplayName("✅ Находит товар по ID")
        void testFindItemById() {
            // Act
            Optional<Item> found = itemRepository.findById(item1.getId());

            // Assert
            assertTrue(found.isPresent());
            assertEquals("Клавиатура", found.get().getTitle());
        }

        @Test
        @DisplayName("✅ Обновляет товар")
        void testUpdateItem() {
            // Arrange
            item1.setPrice(6000L);
            item1.setStock(10);

            // Act
            itemRepository.save(item1);

            // Assert
            Item updated = itemRepository.findById(item1.getId()).orElseThrow();
            assertEquals(6000L, updated.getPrice());
            assertEquals(10, updated.getStock());
        }

        @Test
        @DisplayName("✅ Удаляет товар")
        void testDeleteItem() {
            // Act
            long itemId = item1.getId();
            itemRepository.delete(item1);

            // Assert
            assertFalse(itemRepository.existsById(itemId));
        }

        @Test
        @DisplayName("✅ Получает все товары")
        void testFindAllItems() {
            // Act
            List<Item> items = itemRepository.findAll();

            // Assert
            assertEquals(2, items.size());
            assertTrue(items.stream().anyMatch(i -> i.getTitle().equals("Клавиатура")));
            assertTrue(items.stream().anyMatch(i -> i.getTitle().equals("Мышь")));
        }

        @Test
        @DisplayName("✅ Подсчитывает товары")
        void testCountItems() {
            // Act
            long count = itemRepository.count();

            // Assert
            assertEquals(2, count);
        }
    }

    @Nested
    @DisplayName("CartRepository Tests")
    class CartRepositoryTests {

        @Test
        @DisplayName("✅ Сохраняет корзину")
        void testSaveCart() {
            // Arrange
            Cart newCart = Cart.builder()
                    .sessionId("session-456")
                    .build();

            // Act
            Cart saved = cartRepository.save(newCart);

            // Assert
            assertNotNull(saved.getId());
            assertTrue(cartRepository.existsById(saved.getId()));
        }

        @Test
        @DisplayName("✅ Находит корзину по sessionId")
        void testFindCartBySessionId() {
            // Act
            Optional<Cart> found = cartRepository.findBySessionId("test-session-123");

            // Assert
            assertTrue(found.isPresent());
            assertEquals("test-session-123", found.get().getSessionId());
        }

        @Test
        @DisplayName("✅ Возвращает пустой Optional если корзина не найдена")
        void testFindCartBySessionIdNotFound() {
            // Act
            Optional<Cart> found = cartRepository.findBySessionId("non-existent-session");

            // Assert
            assertFalse(found.isPresent());
        }

        @Test
        @DisplayName("✅ Удаляет корзину")
        void testDeleteCart() {
            // Act
            long cartId = cart.getId();
            cartRepository.delete(cart);

            // Assert
            assertFalse(cartRepository.existsById(cartId));
        }
    }

    @Nested
    @DisplayName("CartItemRepository Tests")
    class CartItemRepositoryTests {

        @Test
        @DisplayName("✅ Сохраняет товар в корзине")
        void testSaveCartItem() {
            // Arrange
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .item(item1)
                    .quantity(5)
                    .build();

            // Act
            CartItem saved = cartItemRepository.save(cartItem);

            // Assert
            assertNotNull(saved.getId());
            assertEquals(5, saved.getQuantity());
        }

        @Test
        @DisplayName("✅ Находит товары в корзине")
        void testFindCartItems() {
            // Arrange
            CartItem cartItem1 = CartItem.builder()
                    .cart(cart)
                    .item(item1)
                    .quantity(5)
                    .build();

            CartItem cartItem2 = CartItem.builder()
                    .cart(cart)
                    .item(item2)
                    .quantity(3)
                    .build();

            cartItemRepository.saveAll(List.of(cartItem1, cartItem2));

            // Act
            List<CartItem> items = cartItemRepository.findAll();

            // Assert
            assertEquals(2, items.size());
        }

        @Test
        @DisplayName("✅ Удаляет товар из корзины")
        void testDeleteCartItem() {
            // Arrange
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .item(item1)
                    .quantity(5)
                    .build();

            cartItem = cartItemRepository.save(cartItem);
            long cartItemId = cartItem.getId();

            // Act
            cartItemRepository.delete(cartItem);

            // Assert
            assertFalse(cartItemRepository.existsById(cartItemId));
        }
    }

    @Nested
    @DisplayName("OrderRepository Tests")
    class OrderRepositoryTests {

        @Test
        @DisplayName("✅ Сохраняет заказ")
        void testSaveOrder() {
            // Arrange
            Order order = Order.builder()
                    .sessionId("test-session-123")
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            // Act
            Order saved = orderRepository.save(order);

            // Assert
            assertNotNull(saved.getId());
            assertTrue(orderRepository.existsById(saved.getId()));
        }

        @Test
        @DisplayName("✅ Находит заказы по sessionId")
        void testFindOrdersBySessionId() {
            // Arrange
            Order order1 = Order.builder()
                    .sessionId("test-session-123")
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            Order order2 = Order.builder()
                    .sessionId("test-session-123")
                    .status("COMPLETED")
                    .totalPrice(45000L)
                    .build();

            orderRepository.saveAll(List.of(order1, order2));

            // Act
            List<Order> orders = orderRepository.findBySessionId("test-session-123");

            // Assert
            assertEquals(2, orders.size());
        }

        @Test
        @DisplayName("✅ Возвращает пустой список если заказов нет")
        void testFindOrdersBySessionIdEmpty() {
            // Act
            List<Order> orders = orderRepository.findBySessionId("non-existent-session");

            // Assert
            assertTrue(orders.isEmpty());
        }

        @Test
        @DisplayName("✅ Обновляет заказ")
        void testUpdateOrder() {
            // Arrange
            Order order = Order.builder()
                    .sessionId("test-session-123")
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            order = orderRepository.save(order);
            order.setStatus("COMPLETED");

            // Act
            orderRepository.save(order);

            // Assert
            Order updated = orderRepository.findById(order.getId()).orElseThrow();
            assertEquals("COMPLETED", updated.getStatus());
        }

        @Test
        @DisplayName("✅ Удаляет заказ")
        void testDeleteOrder() {
            // Arrange
            Order order = Order.builder()
                    .sessionId("test-session-123")
                    .status("PENDING")
                    .totalPrice(65000L)
                    .build();

            order = orderRepository.save(order);
            long orderId = order.getId();

            // Act
            orderRepository.delete(order);

            // Assert
            assertFalse(orderRepository.existsById(orderId));
        }
    }

    @Nested
    @DisplayName("Транзакционность и целостность")
    class TransactionalTests {

        @Test
        @DisplayName("✅ Сохраняет корзину с товарами")
        void testCartWithItems() {
            // Arrange
            CartItem cartItem1 = CartItem.builder()
                    .cart(cart)
                    .item(item1)
                    .quantity(5)
                    .build();

            CartItem cartItem2 = CartItem.builder()
                    .cart(cart)
                    .item(item2)
                    .quantity(3)
                    .build();

            // Act
            cartItemRepository.saveAll(List.of(cartItem1, cartItem2));
            Cart savedCart = cartRepository.save(cart);

            // Assert
            assertNotNull(savedCart.getId());
            assertEquals(2, cartItemRepository.findAll().size());
        }

        @Test
        @DisplayName("✅ Поддерживает referential integrity")
        void testReferentialIntegrity() {
            // Arrange
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .item(item1)
                    .quantity(5)
                    .build();

            cartItemRepository.save(cartItem);

            // Act & Assert - удаление товара может вызвать ошибку
            // если нарушается целостность
            assertDoesNotThrow(() -> {
                itemRepository.delete(item1);
                itemRepository.flush();
            });
        }
    }
}