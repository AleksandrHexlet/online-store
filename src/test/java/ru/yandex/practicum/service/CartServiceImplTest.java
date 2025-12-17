//package ru.yandex.practicum.service;
//
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import ru.yandex.practicum.model.dto.CartDto;
//import ru.yandex.practicum.model.entity.Cart;
//import ru.yandex.practicum.model.entity.Item;
//import ru.yandex.practicum.repository.CartRepository;
//import ru.yandex.practicum.repository.ItemRepository;
//import ru.yandex.practicum.service.impl.CartServiceImpl;
//
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@Slf4j
//@SpringBootTest
//@ActiveProfiles("test")
//public class CartServiceImplTest {
//
//    @Autowired
//    private CartService cartService;
//
//    @Autowired
//    private CartRepository cartRepository;
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Test
//    public void testAddItemToCart() {
//        String sessionId = UUID.randomUUID().toString();
//
//        // Создаём товар
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        // Добавляем товар в корзину
//        cartService.addItemToCart(sessionId, savedItem.getId(), 2);
//
//        // Проверяем
//        CartDto cartDto = cartService.getCartDto(sessionId);
//        assertFalse(cartDto.getItems().isEmpty(), "Cart should have items");
//        assertEquals(1, cartDto.getItems().size(), "Cart should have 1 unique item");
//        assertEquals(2, cartDto.getItems().get(0).getQuantity(), "Quantity should be 2");
//    }
//
//    @Test
//    public void testIncrementItemQuantity() {
//        String sessionId = UUID.randomUUID().toString();
//
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(500L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        // Добавляем товар (qty=1)
//        cartService.addItemToCart(sessionId, savedItem.getId(), 1);
//
//        // Увеличиваем на 1
//        cartService.incrementItemQuantity(sessionId, savedItem.getId());
//
//        CartDto cartDto = cartService.getCartDto(sessionId);
//        assertEquals(2, cartDto.getItems().get(0).getQuantity(), "Quantity should be 2 after increment");
//    }
//
//    @Test
//    public void testClearCart() {
//        String sessionId = UUID.randomUUID().toString();
//
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        cartService.addItemToCart(sessionId, savedItem.getId(), 1);
//        cartService.clearCart(sessionId);
//
//        CartDto cartDto = cartService.getCartDto(sessionId);
//        assertTrue(cartDto.getItems().isEmpty(), "Cart should be empty after clear");
//    }
//}
