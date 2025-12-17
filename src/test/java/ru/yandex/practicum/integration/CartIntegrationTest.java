//package ru.yandex.practicum.integration;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.transaction.annotation.Transactional;
//import ru.yandex.practicum.model.entity.Item;
//import ru.yandex.practicum.repository.ItemRepository;
//import ru.yandex.practicum.service.CartService;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//@Transactional
//@ActiveProfiles("test")
//class CartIntegrationTest {
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Autowired
//    private CartService cartService;
//
//    @Test
//    void testMultipleItemsInCart() {
//        String sessionId = "multi-cart-session";
//
//        Item item1 = itemRepository.save(Item.builder().title("Item 1").price(500L).build());
//        Item item2 = itemRepository.save(Item.builder().title("Item 2").price(800L).build());
//
//        cartService.addItemToCart(sessionId, item1.getId(), 2);
//        cartService.addItemToCart(sessionId, item2.getId(), 1);
//
//        var cart = cartService.getCartDto(sessionId);
//        assertEquals(2, cart.getItems().size());
//        assertEquals(1800L, cart.getTotalSum());
//    }
//}
