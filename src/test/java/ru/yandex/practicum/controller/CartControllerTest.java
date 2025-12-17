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
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@ActiveProfiles("test")
//public class CartControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Test
//    public void testPostCart() throws Exception {
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        String sessionId = "test-session-456";
//
//        mockMvc.perform(post("/cart")
//                        .sessionAttr("sessionId", sessionId)
//                        .param("itemId", savedItem.getId().toString())
//                        .param("quantity", "1"))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    public void testGetCart() throws Exception {
//        String sessionId = "test-session-789";
//
//        mockMvc.perform(get("/cart")
//                        .sessionAttr("sessionId", sessionId))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.items").isArray());
//    }
//}
