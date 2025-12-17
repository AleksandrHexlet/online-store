//package ru.yandex.practicum.controller;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.web.servlet.MockMvc;
//import ru.yandex.practicum.model.entity.Item;
//import ru.yandex.practicum.repository.ItemRepository;
//import ru.yandex.practicum.service.CartService;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@ActiveProfiles("test")
//public class PurchaseControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Autowired
//    private CartService cartService;
//
//    @Test
//    public void testBuy() throws Exception {
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        String sessionId = "test-session-purchase";
//
//        // Добавляем товар в корзину
//        cartService.addItemToCart(sessionId, savedItem.getId(), 1);
//
//        // Совершаем покупку
//        mockMvc.perform(post("/buy")
//                        .sessionAttr("sessionId", sessionId))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    public void testBuyEmptyCart() throws Exception {
//        String sessionId = "test-session-empty";
//
//        mockMvc.perform(post("/buy")
//                        .sessionAttr("sessionId", sessionId))
//                .andExpect(status().isBadRequest());
//    }
//}
