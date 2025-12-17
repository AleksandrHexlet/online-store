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
//public class ItemControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    @Test
//    public void testGetItemById() throws Exception {
//        // Создаём товар
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        mockMvc.perform(get("/item/{id}", savedItem.getId()))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.id").value(savedItem.getId()))
//                .andExpect(jsonPath("$.title").value("Test Item"));
//    }
//
//    @Test
//    public void testGetNonExistentItem() throws Exception {
//        mockMvc.perform(get("/item/{id}", 99999L))
//                .andExpect(status().isNotFound());
//    }
//
//    @Test
//    public void testPostItemAction() throws Exception {
//        Item item = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/img/test.jpg")
//                .build();
//        Item savedItem = itemRepository.save(item);
//
//        String sessionId = "test-session-123";
//
//        mockMvc.perform(post("/item/{id}/plus", savedItem.getId())
//                        .sessionAttr("sessionId", sessionId))
//                .andExpect(status().isOk());
//    }
//}
