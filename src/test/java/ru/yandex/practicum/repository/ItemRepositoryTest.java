//package ru.yandex.practicum.repository;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.test.context.ActiveProfiles;
//import ru.yandex.practicum.model.entity.Item;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ActiveProfiles("test")
//class ItemRepositoryTest {
//
//    @Autowired
//    private ItemRepository itemRepository;
//
//    private Item testItem;
//
//    @BeforeEach
//    void setUp() {
//        testItem = Item.builder()
//                .title("Test Item")
//                .description("Test Description")
//                .price(1000L)
//                .imgPath("/images/test.jpg")
//                .build();
//        itemRepository.save(testItem);
//    }
//
//    @Test
//    void testFindById() {
//        Optional<Item> found = itemRepository.findById(testItem.getId());
//        assertTrue(found.isPresent());
//        assertEquals(testItem.getTitle(), found.get().getTitle());
//    }
//
//    @Test
//    void testSearchByTitle() {
//        List<Item> results = itemRepository.searchByTitleOrDescription("Test");
//        assertFalse(results.isEmpty());
//        assertTrue(results.stream().anyMatch(i -> i.getId().equals(testItem.getId())));
//    }
//
//    @Test
//    void testFindAll() {
//        List<Item> all = itemRepository.findAll();
//        assertFalse(all.isEmpty());
//    }
//}
